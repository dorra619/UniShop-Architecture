package tn.unishop.rest.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.unishop.rest.domain.Commande;
import tn.unishop.rest.domain.LigneCommande;
import tn.unishop.rest.dto.CommandeRequestDTO;
import tn.unishop.rest.dto.CommandeResponseDTO;
import tn.unishop.rest.exception.RegleMetierException;
import tn.unishop.rest.exception.RessourceIntrouvableException;
import tn.unishop.rest.repository.CommandeRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests unitaires des règles métier conservées de l'application d'origine. */
class CommandeServiceTest {
    private CommandeRepository repository;
    private CommandeService service;

    @BeforeEach
    void setUp() {
        repository = mock(CommandeRepository.class);
        service = new CommandeService(repository);
    }

    private static CommandeRequestDTO req(int quantite) {
        return new CommandeRequestDTO(1, "Client Test", "client@example.com", quantite);
    }

    @Test
    void commandeNominaleDecrementeLeStockEtCalculeLeTotal() {
        when(repository.findPrixEtStockForUpdate(1)).thenReturn(Optional.of(
                new CommandeRepository.PrixEtStock(new BigDecimal("49.90"), 10)));
        when(repository.insererClient("Client Test", "client@example.com")).thenReturn(3);
        when(repository.insererCommande(3, new BigDecimal("149.70"))).thenReturn(9);
        when(repository.decrementerStock(1, 3)).thenReturn(1);
        when(repository.findById(9)).thenReturn(Optional.of(new Commande(9, 3,
                LocalDateTime.now(), "EN_ATTENTE", new BigDecimal("149.70"),
                List.of(new LigneCommande(9, 1, 3, new BigDecimal("49.90"))))));

        CommandeResponseDTO r = service.passerCommande(req(3));

        assertEquals(9, r.id());
        assertEquals(new BigDecimal("149.70"), r.montantTotal());
        assertEquals("EN_ATTENTE", r.statut());
        assertEquals(1, r.lignes().size());
        verify(repository).insererLigne(9, 1, 3, new BigDecimal("49.90"));
        verify(repository).decrementerStock(1, 3);
    }

    @Test
    void stockInsuffisantBloqueLaCommande() {
        when(repository.findPrixEtStockForUpdate(1)).thenReturn(Optional.of(
                new CommandeRepository.PrixEtStock(new BigDecimal("49.90"), 2)));

        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> service.passerCommande(req(3)));
        assertEquals("Stock insuffisant pour la quantité demandée.", e.getMessage());
        verify(repository, never()).insererClient(anyString(), anyString());
        verify(repository, never()).insererCommande(anyInt(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void produitInexistantDonneException404() {
        when(repository.findPrixEtStockForUpdate(1)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class, () -> service.passerCommande(req(1)));
    }

    @Test
    void quantiteNulleOuNegativeRejetee() {
        assertThrows(RegleMetierException.class, () -> service.passerCommande(req(0)));
        verify(repository, never()).findPrixEtStockForUpdate(anyInt());
    }
}

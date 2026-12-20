package tn.unishop.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** DTO de sortie d'une commande créée (confirmation). */
public record CommandeResponseDTO(int id, String nomClient, BigDecimal montantTotal,
                                  String statut, LocalDateTime dateCommande,
                                  List<LigneCommandeDTO> lignes) {
}

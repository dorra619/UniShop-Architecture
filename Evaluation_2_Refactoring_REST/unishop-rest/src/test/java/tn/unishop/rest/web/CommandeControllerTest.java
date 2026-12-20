package tn.unishop.rest.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import tn.unishop.rest.dto.CommandeResponseDTO;
import tn.unishop.rest.exception.GestionnaireErreurs;
import tn.unishop.rest.service.CommandeService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests de validation et de codes HTTP sur l'endpoint POST /api/commandes. */
class CommandeControllerTest {
    private CommandeService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(CommandeService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new CommandeController(service))
                .setValidator(validator)
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    private static final String JSON_VALIDE = """
            {"produitId":1,"nom":"Client Test","email":"client@example.com","quantite":2}
            """;

    @Test
    void commandeValideRetourne201EtLocation() throws Exception {
        when(service.passerCommande(any())).thenReturn(new CommandeResponseDTO(
                7, "Client Test", new BigDecimal("3798.00"), "EN_ATTENTE",
                LocalDateTime.of(2026, 12, 17, 12, 0), List.of()));
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/commandes/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
    }

    @Test
    void emailInvalideRetourne400AvecViolations() throws Exception {
        String json = JSON_VALIDE.replace("client@example.com", "pas-un-email");
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ECHEC"))
                .andExpect(jsonPath("$.violations.email").exists());
    }

    @Test
    void quantiteZeroRetourne400() throws Exception {
        String json = JSON_VALIDE.replace("\"quantite\":2", "\"quantite\":0");
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations.quantite").exists());
    }
}

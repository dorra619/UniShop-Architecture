package tn.unishop.rest.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentation OpenAPI générée automatiquement depuis les contrôleurs. */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI uniShopAPI() {
        return new OpenAPI().info(new Info()
                .title("UniShop REST API")
                .version("2.0.0")
                .description("API issue du refactoring de l'application UniShop Servlets/JSP. "
                        + "Règles métier conservées : catalogue, recherche, commande et stock."));
    }
}

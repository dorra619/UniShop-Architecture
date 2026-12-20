package tn.unishop.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Point d'entrée de l'API REST UniShop (issue du refactoring de l'application Servlets/JSP). */
@SpringBootApplication
public class UniShopRestApplication {
    public static void main(String[] args) {
        SpringApplication.run(UniShopRestApplication.class, args);
    }
}

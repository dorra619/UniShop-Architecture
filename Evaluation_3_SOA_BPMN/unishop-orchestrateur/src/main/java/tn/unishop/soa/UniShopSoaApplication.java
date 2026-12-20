package tn.unishop.soa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Application Spring Boot hébergeant le moteur BPMN Camunda de l'évaluation 3. */
@SpringBootApplication
public class UniShopSoaApplication {
    public static void main(String[] args) {
        SpringApplication.run(UniShopSoaApplication.class, args);
    }
}

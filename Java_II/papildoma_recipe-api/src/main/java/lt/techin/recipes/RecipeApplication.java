package lt.techin.recipes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts Spring: scans lt.techin.recipes and its sub-packages, starts the web server on 8080. */
@SpringBootApplication
public class RecipeApplication {
    public static void main(String[] args) {
        SpringApplication.run(RecipeApplication.class, args);
    }
}

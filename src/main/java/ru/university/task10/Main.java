
package ru.university.task10;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import ru.university.task10.controller.CmdController;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    Scanner scanner() {
        return new Scanner(System.in, StandardCharsets.UTF_8);
    }

    @Bean
    @ConditionalOnProperty(
            name = "app.console.enabled",
            havingValue = "true"
    )
    CommandLineRunner console(CmdController controller) {
        return args -> controller.run();
    }
}

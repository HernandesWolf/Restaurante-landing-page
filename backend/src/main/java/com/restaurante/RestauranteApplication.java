package com.restaurante;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Excluímos o usuário padrão do Spring Security: o login é feito pela nossa tabela "usuario" + JWT.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class RestauranteApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestauranteApplication.class, args);
    }
}

package com.awesomepizza.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Awesome Pizza API")
                        .version("1.0")
                        .description("Sistema di gestione ordini per la pizzeria Awesome Pizza. " +
                                "Permette la creazione, il tracking e la gestione del ciclo di vita degli ordini."));
    }
}

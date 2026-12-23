package com.ada.movieflix.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI movieflixOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movieflix API")
                        .description("API para gerenciamento e análise de filmes, usuários e avaliações.")
                        .version("1.0.0"));
    }
}

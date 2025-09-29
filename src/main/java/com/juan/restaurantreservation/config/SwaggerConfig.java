package com.juan.restaurantreservation.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI restaurantReservationAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Reservation API")
                        .description("API for user management, restaurants and reservations")
                        .version("v1.0")
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")))
                .externalDocs(new ExternalDocumentation()
                        .description("Complete Doc")
                        .url("https://github.com/tu-repo"));
    }
}

package com.flexisaf.booklending.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookLendingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Book Lending Operations API")
                        .version("1.0")
                        .description("REST API for managing school library book lending operations"));
    }
}

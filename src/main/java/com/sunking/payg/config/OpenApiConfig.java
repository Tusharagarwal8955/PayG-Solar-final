package com.sunking.payg.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        final String securitySchemeName = "basicAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("PAYG Solar System API")
                        .version("1.0.0")
                        .description("""
                                Pay-As-You-Go Solar System Backend — customers, devices, payments, locking.

                                **Auth:** HTTP Basic. Use **Authorize** in Swagger with users from README (`admin` / `agent`).
                                """)
                        .contact(new Contact()
                                .name("Sun King Engineering")
                                .email("engineering@sunking.com")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")));
    }

}

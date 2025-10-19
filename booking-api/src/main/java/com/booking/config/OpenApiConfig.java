package com.booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookingOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8080");
        localServer.setDescription("Local Development Server");

        Contact contact = new Contact();
        contact.setName("Booking API Support");
        contact.setEmail("support@booking-api.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");

        Info info = new Info()
                .title("Booking Web API")
                .version("1.0.0")
                .contact(contact)
                .description("A comprehensive booking management system built with Java 25, Spring Boot, C++, and MySQL. " +
                        "This API provides endpoints for managing customers and bookings, with high-performance " +
                        "backend operations powered by C++ for dynamic pricing, availability validation, and " +
                        "confirmation code generation.")
                .termsOfService("https://booking-api.com/terms")
                .license(mitLicense);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }
}

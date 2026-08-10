/**
 * Punto de entrada de la aplicación Spring Boot.
 * Sirve el front-end estático (classpath:/static) y expone la API REST en /api/**.
 */
package com.multi.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MultiEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiEcommerceApplication.class, args);
    }
}

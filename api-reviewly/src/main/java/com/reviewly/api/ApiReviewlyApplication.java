package com.reviewly.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de arranque de la API REST del proyecto Reviewly.
 *
 * La aplicacion expone los servicios que consumen el front-end web y la
 * aplicacion movil descritos en las historias de usuario H-01 a H-07.
 */
@SpringBootApplication
public class ApiReviewlyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiReviewlyApplication.class, args);
    }
}

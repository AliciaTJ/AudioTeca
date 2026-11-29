package com.multimedia.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

	/**
	 * Angular se ejecuta en el puerto 4200 y Spring Boot en el 8080. Como son
	 * orígenes diferentes, el navegador puede bloquear las peticiones si Spring
	 * Boot no permite el acceso desde Angular. configurar CORS en Spring Boot.
	 */
	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/api/**").allowedOrigins("http://localhost:4200", "http://192.168.0.215:9000",
						"http://192.168.1.128:4200", "http://192.168.0.215:4200", "http://localhost:4200")
						.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
			}
		};
	}
}
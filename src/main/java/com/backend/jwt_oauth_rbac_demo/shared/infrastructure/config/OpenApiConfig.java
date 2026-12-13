package com.backend.jwt_oauth_rbac_demo.shared.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Configuración de la documentación OpenAPI (Swagger UI).
 *
 * Declara el esquema de seguridad {@code bearerAuth} para que Swagger UI muestre
 * el botón "Authorize" y permita enviar el token de acceso JWT en el encabezado
 * {@code Authorization: Bearer <token>}. El requisito de seguridad se aplica de
 * forma global; los endpoints públicos lo anulan con {@code @SecurityRequirements}.
 */
@Configuration
public class OpenApiConfig {

	/**
	 * Nombre del esquema de seguridad referenciado por las anotaciones
	 * {@code @SecurityRequirement(name = ...)}.
	 */
	public static final String BEARER_SCHEME = "bearerAuth";

	@Bean
	public OpenAPI sessionOpenAPI() {
		SecurityScheme bearer = new SecurityScheme()
			.type(SecurityScheme.Type.HTTP)
			.scheme("bearer")
			.bearerFormat("JWT")
			.description(
				"Token de acceso emitido por POST /auth/signin. "
					+ "Pegar solo el valor del token, sin el prefijo 'Bearer '."
			);

		return new OpenAPI()
			.info(new Info()
				.title("jwt-oauth-rbac-demo API")
				.version("0.0.1-SNAPSHOT")
				.description(
					"API stateless con JWT propio del backend. "
						+ "Flujo recomendado: POST /seed/account crea una cuenta de prueba, "
						+ "POST /auth/signin devuelve el token de acceso, se pega en Authorize "
						+ "y a partir de ahí se consultan o revocan sesiones en /session/**."
				))
			.components(new Components().addSecuritySchemes(BEARER_SCHEME, bearer))
			.addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
	}
}

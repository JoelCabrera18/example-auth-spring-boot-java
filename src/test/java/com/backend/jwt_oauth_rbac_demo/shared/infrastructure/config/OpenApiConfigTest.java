package com.backend.jwt_oauth_rbac_demo.shared.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;

@DisplayName("OpenApiConfig")
class OpenApiConfigTest {

	private final OpenAPI openAPI = new OpenApiConfig().sessionOpenAPI();

	@Nested
	@DisplayName("sessionOpenAPI")
	class SessionOpenAPI {

		@Test
		@DisplayName("registra el esquema bearerAuth como HTTP bearer con formato JWT")
		void registersBearerAuthScheme() {
			SecurityScheme scheme = openAPI.getComponents()
				.getSecuritySchemes()
				.get(OpenApiConfig.BEARER_SCHEME);

			assertThat(scheme).isNotNull();
			assertThat(scheme.getType()).isEqualTo(SecurityScheme.Type.HTTP);
			assertThat(scheme.getScheme()).isEqualTo("bearer");
			assertThat(scheme.getBearerFormat()).isEqualTo("JWT");
		}

		@Test
		@DisplayName("aplica el requisito de seguridad global a bearerAuth")
		void appliesGlobalSecurityRequirement() {
			assertThat(openAPI.getSecurity())
				.isNotEmpty()
				.allSatisfy(requirement ->
					assertThat(requirement).containsKey(OpenApiConfig.BEARER_SCHEME)
				);
		}

		@Test
		@DisplayName("expone el título y la versión de la API")
		void exposesApiInfo() {
			assertThat(openAPI.getInfo().getTitle()).isEqualTo("jwt-oauth-rbac-demo API");
			assertThat(openAPI.getInfo().getVersion()).isEqualTo("0.0.1-SNAPSHOT");
		}
	}
}

package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionRevokeCommand;
import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionResult;
import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionService;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.shared.infrastructure.config.OpenApiConfig;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST de sesión.
 *
 * Expone consultas y revocación de sesión a través de HTTP, delegando en
 * {@link SessionService}. No depende del flujo de inicio de sesión.
 */
@Tag(name = "Sesión", description = "Consulta y revocación de sesiones. Requiere token Bearer válido.")
@SecurityRequirement(name = OpenApiConfig.BEARER_SCHEME)
@RestController
@RequestMapping("/session")
public class SessionController {

	private final SessionService sessionService;

	public SessionController(SessionService sessionService) {
		this.sessionService = sessionService;
	}

	@Operation(
		summary = "Consultar sesión",
		description = "Devuelve el estado de la sesión indicada si pertenece al usuario autenticado."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Sesión encontrada"),
		@ApiResponse(
			responseCode = "401",
			description = "Token ausente, inválido o expirado",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		),
		@ApiResponse(
			responseCode = "403",
			description = "La sesión pertenece a otro usuario",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		),
		@ApiResponse(
			responseCode = "404",
			description = "Sesión no encontrada",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		)
	})
	@GetMapping("/{sessionCode}")
	public ResponseEntity<SessionResult> findOne(
		@Parameter(description = "Código de la sesión", example = "3f8b6c1e-1c2a-4b3c-9d4e-5f6a7b8c9d0e")
		@PathVariable String sessionCode,
		Authentication authentication
	) {
		SessionResult result = sessionService.findOne(
			new SessionCommand(Code.of(sessionCode), Code.of(authentication.getName()))
		);
		return ResponseEntity.ok(result);
	}

	@Operation(
		summary = "Revocar sesión",
		description = "Cierra la sesión indicada usando el refresh token como prueba de posesión."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Sesión revocada"),
		@ApiResponse(
			responseCode = "400",
			description = "Cuerpo de la solicitud inválido",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		),
		@ApiResponse(
			responseCode = "401",
			description = "Token ausente, inválido o expirado",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		),
		@ApiResponse(
			responseCode = "404",
			description = "Sesión no encontrada",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		),
		@ApiResponse(
			responseCode = "409",
			description = "La sesión no está activa o el refresh token no coincide",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		)
	})
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
		required = true,
		content = @Content(
			mediaType = "application/json",
			schema = @Schema(implementation = SessionRevokeRequest.class),
			examples = @ExampleObject(
				name = "Refresh token de la sesión",
				value = """
					{
					  "refreshToken": "valor-opaco-entregado-por-auth-signin"
					}
					"""
			)
		)
	)
	@DeleteMapping("/{sessionCode}")
	public ResponseEntity<SessionResult> revoke(
		@Parameter(description = "Código de la sesión", example = "3f8b6c1e-1c2a-4b3c-9d4e-5f6a7b8c9d0e")
		@PathVariable String sessionCode,
		@RequestBody SessionRevokeRequest request
	) {
		SessionResult result = sessionService.revoke(
			new SessionRevokeCommand(Code.of(sessionCode), new RefreshToken(request.refreshToken()))
		);
		return ResponseEntity.ok(result);
	}

	/**
	 * Cuerpo de la solicitud de revocación de sesión.
	 */
	public record SessionRevokeRequest(String refreshToken) {}
}

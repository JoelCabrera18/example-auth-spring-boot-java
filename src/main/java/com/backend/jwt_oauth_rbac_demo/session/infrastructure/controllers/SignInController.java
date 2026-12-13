package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.jwt_oauth_rbac_demo.session.application.signin.SignInCommand;
import com.backend.jwt_oauth_rbac_demo.session.application.signin.SignInResult;
import com.backend.jwt_oauth_rbac_demo.session.application.signin.SignInService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST de inicio de sesión.
 *
 * Expone el flujo de autenticación (email + contraseña) a través de HTTP,
 * delegando en {@link SignInService}.
 */
@Tag(name = "Autenticación", description = "Inicio de sesión local con correo y contraseña. Endpoint público.")
@SecurityRequirements
@RestController
@RequestMapping("/auth")
public class SignInController {

	private final SignInService signInService;

	public SignInController(SignInService signInService) {
		this.signInService = signInService;
	}

	@Operation(
		summary = "Iniciar sesión",
		description = "Valida el correo y la contraseña, crea la sesión y emite el access token JWT y el refresh token opaco. "
			+ "El cuerpo usa value objects del dominio, por eso email y password viajan como objetos con la propiedad 'value'."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Sesión iniciada y tokens emitidos"),
		@ApiResponse(
			responseCode = "400",
			description = "Cuerpo de la solicitud inválido",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		),
		@ApiResponse(
			responseCode = "401",
			description = "Credenciales inválidas",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		)
	})
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
		required = true,
		content = @Content(
			mediaType = "application/json",
			schema = @Schema(implementation = SignInCommand.class),
			examples = @ExampleObject(
				name = "Cuenta de seed",
				summary = "Credenciales creadas por POST /seed/account",
				value = """
					{
					  "email": { "value": "usuario1@ejemplo.com" },
					  "password": { "value": "Password123!" }
					}
					"""
			)
		)
	)
	@PostMapping("/signin")
	public ResponseEntity<SignInResult> signIn(@RequestBody SignInCommand command) {
		SignInResult result = signInService.execute(command);
		return ResponseEntity.ok(result);
	}
}

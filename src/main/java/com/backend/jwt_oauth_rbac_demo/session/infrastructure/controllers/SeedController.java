package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import java.util.List;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.jwt_oauth_rbac_demo.session.application.session.SeedService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST para operaciones de seed (siembra de datos de prueba).
 *
 * Expone un endpoint para crear cuentas de usuario con sus credenciales
 * asociadas, sin depender del flujo de inicio de sesión.
 */
@Tag(name = "Seed", description = "Datos de prueba para desarrollo. Endpoint público.")
@SecurityRequirements
@RestController
@RequestMapping("/seed")
public class SeedController {

	private final SeedService seedService;

	public SeedController(SeedService seedService) {
		this.seedService = seedService;
	}

	/**
	 * Crea cuentas de sesión con sus credenciales asociadas.
	 *
	 * @param request contiene la cantidad de cuentas a crear (campo "count")
	 * @return lista de códigos de persona y credencial creados
	 */
	@Operation(
		summary = "Crear cuentas de prueba",
		description = "Crea N personas con sus credenciales. Todas usan la contraseña Password123! "
			+ "y los correos usuario1@ejemplo.com, usuario2@ejemplo.com, etc."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Cuentas creadas"),
		@ApiResponse(
			responseCode = "400",
			description = "Cuerpo de la solicitud inválido",
			content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
		)
	})
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
		required = true,
		content = @Content(
			mediaType = "application/json",
			schema = @Schema(implementation = SeedRequest.class),
			examples = @ExampleObject(
				name = "Una cuenta",
				value = """
					{
					  "count": 1
					}
					"""
			)
		)
	)
	@PostMapping("/account")
	public ResponseEntity<List<SeedService.SeedResult>> seedAccounts(@RequestBody SeedRequest request) {
		int count = request != null && request.count() != null ? request.count() : 1;
		List<SeedService.SeedResult> results = seedService.seedAccounts(count);
		return ResponseEntity.ok(results);
	}

	/**
	 * Cuerpo de la solicitud para crear cuentas de sesión.
	 */
	public record SeedRequest(Integer count) {}

	/**
	 * Resultado de creación de una cuenta en el seed.
	 */
	public record SeedResult(

		String personCode,
		String credentialCode

	) {
		public SeedResult {
			if (personCode == null) {
				throw new IllegalArgumentException("El código de persona no puede ser nulo");
			}
			if (credentialCode == null) {
				throw new IllegalArgumentException("El código de credencial no puede ser nulo");
			}
		}
	}
}

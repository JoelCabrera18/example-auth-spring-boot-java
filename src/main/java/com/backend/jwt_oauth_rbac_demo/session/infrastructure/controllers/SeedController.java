package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.jwt_oauth_rbac_demo.session.application.session.SeedService;

/**
 * Controlador REST para operaciones de seed (siembra de datos de prueba).
 *
 * Expone un endpoint para crear cuentas de usuario con sus credenciales
 * asociadas, sin depender del flujo de inicio de sesión.
 */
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

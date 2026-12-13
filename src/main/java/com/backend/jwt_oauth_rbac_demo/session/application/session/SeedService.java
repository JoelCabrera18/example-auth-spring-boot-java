package com.backend.jwt_oauth_rbac_demo.session.application.session;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.CreatePersonUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreatePersonCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreatePersonResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Servicio de aplicación para sembrar datos de prueba (seed).
 *
 * Crea cuentas de usuario con sus credenciales asociadas. No depende del
 * flujo de inicio de sesión ni del caso de uso de creación de sesión.
 */
@Service
public class SeedService {

	private final CreatePersonUseCase createPersonUseCase;

	public SeedService(CreatePersonUseCase createPersonUseCase) {
		if (createPersonUseCase == null) {
			throw new IllegalArgumentException("The create person use case cannot be null");
		}
		this.createPersonUseCase = createPersonUseCase;
	}

	/**
	 * Crea varias cuentas de sesión con sus credenciales asociadas.
	 *
	 * @param count cantidad de cuentas a crear
	 * @return lista de códigos de persona y credencial creados
	 */
	public List<SeedResult> seedAccounts(int count) {
		if (count <= 0) {
			throw new IllegalArgumentException("El número de cuentas debe ser mayor a cero");
		}

		List<SeedResult> results = new ArrayList<>();

		for (int i = 1; i <= count; i++) {
			CreatePersonCommand command = new CreatePersonCommand(
				Code.of(UUID.randomUUID().toString()),
				Code.of(UUID.randomUUID().toString()),
				"Persona " + i,
				"Apellido " + i,
				"usuario" + i + "@ejemplo.com",
				"Password123!",
				"ACTIVE"
			);

			CreatePersonResult result = createPersonUseCase.execute(command);

			results.add(new SeedResult(
				command.firstName() + " " + command.lastName(),
				result.personCode().value(),
				result.credentialCode().value()
			));
		}

		return results;
	}

	/**
	 * Resultado de creación de una cuenta en el seed.
	 */
	public record SeedResult(

		String person,
		String personCode,
		String credentialCode

	) {
		public SeedResult {
			if (person == null || person.isBlank()) {
				throw new IllegalArgumentException("El nombre de la persona no puede ser nulo ni vacío");
			}
			if (personCode == null || personCode.isBlank()) {
				throw new IllegalArgumentException("El código de persona no puede ser nulo ni vacío");
			}
			if (credentialCode == null || credentialCode.isBlank()) {
				throw new IllegalArgumentException("El código de credencial no puede ser nulo ni vacío");
			}
		}
	}
}

package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Resultado de la creación de persona y credencial.
 */
public record CreatePersonResult(

	Code personCode,
	Code credentialCode

) {

	public CreatePersonResult {
		if (personCode == null) {
			throw new IllegalArgumentException("El código de persona no puede ser nulo");
		}
		if (credentialCode == null) {
			throw new IllegalArgumentException("El código de credencial no puede ser nulo");
		}
	}
}

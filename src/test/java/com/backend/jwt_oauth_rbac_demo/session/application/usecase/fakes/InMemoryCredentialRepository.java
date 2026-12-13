package com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;

/**
 * Implementación en memoria de {@link CredentialRepository} para pruebas de unidad.
 */
public class InMemoryCredentialRepository extends CredentialRepository {

	private final Map<Code, Credential> byCode = new HashMap<>();
	private final Map<Email, Credential> byEmail = new HashMap<>();

	public void add(Credential credential) {
		byCode.put(credential.getCredentialCode(), credential);
		byEmail.put(credential.getEmail(), credential);
	}

	@Override
	public Optional<Credential> findById(Long credentialId) {
		return byCode.values().stream()
			.filter(c -> credentialId.equals(c.getCredentialId()))
			.findFirst();
	}

	@Override
	public Optional<Credential> findByCode(Code credentialCode) {
		return Optional.ofNullable(byCode.get(credentialCode));
	}

	@Override
	public Optional<Credential> findByEmail(Email email) {
		return Optional.ofNullable(byEmail.get(email));
	}

	@Override
	public Credential create(Credential credential) {
		byCode.put(credential.getCredentialCode(), credential);
		byEmail.put(credential.getEmail(), credential);
		return credential;
	}
}

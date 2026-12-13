package com.backend.jwt_oauth_rbac_demo.session.domain.repository;

import java.util.Optional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;

/**
 * Puerto de salida: lectura de la entidad de apoyo Credential.
 */
public abstract class CredentialRepository {

	public abstract Optional<Credential> findById(Long credentialId);

	public abstract Optional<Credential> findByCode(Code credentialCode);

	public abstract Optional<Credential> findByEmail(Email email);

	public abstract Credential create(Credential credential);
}

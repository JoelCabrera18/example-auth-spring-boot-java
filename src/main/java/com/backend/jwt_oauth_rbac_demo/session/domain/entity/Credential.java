package com.backend.jwt_oauth_rbac_demo.session.domain.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.CredentialAuthenticatedEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialAuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialPersonRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidCredentialsException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PasswordRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Password;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PasswordHash;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

/**
 * Entidad de apoyo con los datos de autenticación de una persona.
 *
 * Es la entidad que valida la contraseña. El passwordHash puede ser nulo para
 * credenciales federadas; en ese caso la autenticación local no aplica.
 */
@Getter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "credentialCode")
@ToString(exclude = { "domainEvents", "passwordHash" })
public class Credential {

	Long credentialId;
	Code credentialCode;
	Long personId;
	Email email;
	PasswordHash passwordHash;
	AuthenticationType authenticationType;
	boolean enabled;
	Instant lastAuthenticatedAt;

	private final List<Object> domainEvents = new ArrayList<>();

	private Credential(
		Long credentialId,
		Code credentialCode,
		Long personId,
		Email email,
		PasswordHash passwordHash,
		AuthenticationType authenticationType,
		boolean enabled,
		Instant lastAuthenticatedAt
	) {
		if (credentialCode == null) {
			throw new CredentialCodeRequiredException("El código de la credencial no puede ser nulo");
		}
		if (personId == null) {
			throw new CredentialPersonRequiredException("La credencial requiere el identificador de la persona");
		}
		if (email == null) {
			throw new CredentialEmailRequiredException("El correo de la credencial no puede ser nulo");
		}
		if (authenticationType == null) {
			throw new CredentialAuthenticationTypeRequiredException("El tipo de autenticación de la credencial no puede ser nulo");
		}
		this.credentialId = credentialId;
		this.credentialCode = credentialCode;
		this.personId = personId;
		this.email = email;
		this.passwordHash = passwordHash;
		this.authenticationType = authenticationType;
		this.enabled = enabled;
		this.lastAuthenticatedAt = lastAuthenticatedAt;
	}

	/**
	 * Reconstruye una credencial existente desde la persistencia.
	 */
	public static Credential reconstitute(
		Long credentialId,
		Code credentialCode,
		Long personId,
		Email email,
		PasswordHash passwordHash,
		AuthenticationType authenticationType,
		boolean enabled,
		Instant lastAuthenticatedAt
	) {
		if (credentialId == null) {
			throw new CredentialIdRequiredException("El id de la credencial es obligatorio al reconstituir desde la base de datos");
		}
		return new Credential(credentialId, credentialCode, personId, email, passwordHash, authenticationType, enabled, lastAuthenticatedAt);
	}

	/**
	 * Crea una credencial nueva.
	 *
	 * El identificador de persistencia aún no existe: se asigna al guardar.
	 */
	public static Credential create(
		Code credentialCode,
		Long personId,
		Email email,
		PasswordHash passwordHash,
		AuthenticationType authenticationType,
		boolean enabled,
		Instant lastAuthenticatedAt
	) {
		return new Credential(null, credentialCode, personId, email, passwordHash, authenticationType, enabled, lastAuthenticatedAt);
	}

	/**
	 * Autenticación local: verifica la contraseña contra el hash almacenado.
	 * Todos los fallos lanzan la misma excepción para no revelar cuál falló.
	 */
	public void authenticate(Password password, HashPort hashPort) {
		if (!this.enabled) {
			throw new InvalidCredentialsException("La credencial está deshabilitada");
		}
		if (!this.authenticationType.isLocal()) {
			throw new InvalidCredentialsException("Solo las credenciales locales se autentican con contraseña");
		}
		if (this.passwordHash == null) {
			throw new InvalidCredentialsException("La credencial no tiene contraseña configurada");
		}
		if (password == null) {
			throw new PasswordRequiredException("La contraseña no puede ser nula");
		}
		if (hashPort == null) {
			throw new IllegalArgumentException("The hash port cannot be null");
		}
		if (!hashPort.matches(password.value(), this.passwordHash.value())) {
			throw new InvalidCredentialsException("Contraseña inválida");
		}
		this.lastAuthenticatedAt = Instant.now();
		this.domainEvents.add(new CredentialAuthenticatedEvent(this.credentialCode.value(), this.email.value(), this.authenticationType));
	}

	/**
	 * Autenticación delegated en un proveedor externo. Reservado para el login
	 * federado; la identidad ya fue validada por el proveedor.
	 */
	public void authenticateViaProvider() {
		if (!this.enabled) {
			throw new InvalidCredentialsException("La credencial está deshabilitada");
		}
		if (this.authenticationType.isLocal()) {
			throw new InvalidCredentialsException("Solo las credenciales federadas se autentican vía proveedor");
		}
		this.lastAuthenticatedAt = Instant.now();
		this.domainEvents.add(new CredentialAuthenticatedEvent(this.credentialCode.value(), this.email.value(), this.authenticationType));
	}

	public List<Object> domainEvents() {
		return List.copyOf(this.domainEvents);
	}

	public void clearDomainEvents() {
		this.domainEvents.clear();
	}

	/**
	 * Proyección plana para los adaptadores. No incluye el hash de contraseña.
	 */
	public Map<String, Object> toPrimitives() {
		Map<String, Object> primitives = new HashMap<>();
		primitives.put("credentialId", this.credentialId);
		primitives.put("credentialCode", this.credentialCode.value());
		primitives.put("personId", this.personId);
		primitives.put("email", this.email.value());
		primitives.put("authenticationType", this.authenticationType.name());
		primitives.put("enabled", this.enabled);
		primitives.put("lastAuthenticatedAt", this.lastAuthenticatedAt != null ? this.lastAuthenticatedAt.toString() : null);
		return primitives;
	}
}

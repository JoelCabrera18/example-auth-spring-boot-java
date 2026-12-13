package com.backend.jwt_oauth_rbac_demo.auth.domain.entity;

import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.Role;
import com.backend.jwt_oauth_rbac_demo.auth.domain.event.UserAuthenticatedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.event.UserProfileCreatedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.event.UserProfilePasswordChangedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.InvalidCredentialsException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfileAuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfileCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfileEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfileIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfilePersonRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfileRoleRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PasswordHash;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "userProfileId")
@ToString(exclude = "domainEvents")
public class UserProfile {

	Long userProfileId;
	Code userProfileCode;
	Email email;
	PasswordHash passwordHash;
	Person person;
	AuthenticationType authenticationType;
	Role role;
	Instant lastLoginAt;
	Instant updatedAt;

	private final List<Object> domainEvents = new ArrayList<>();

	private UserProfile(
		Long userProfileId,
		Code userProfileCode,
		Email email,
		PasswordHash passwordHash,
		Person person,
		AuthenticationType authenticationType,
		Role role
	) {
		if (userProfileCode == null) {
			throw new UserProfileCodeRequiredException("El code del perfil de usuario no puede ser nulo");
		}
		if (email == null) {
			throw new UserProfileEmailRequiredException("El correo no puede ser nulo");
		}
		if (person == null) {
			throw new UserProfilePersonRequiredException("La persona no puede ser nula");
		}
		if (authenticationType == null) {
			throw new UserProfileAuthenticationTypeRequiredException("El tipo de autenticación no puede ser nulo");
		}
		if (role == null) {
			throw new UserProfileRoleRequiredException("El rol no puede ser nulo");
		}
		this.userProfileId = userProfileId;
		this.userProfileCode = userProfileCode;
		this.email = email;
		this.passwordHash = passwordHash;
		this.person = person;
		this.authenticationType = authenticationType;
		this.role = role;
		this.updatedAt = Instant.now();

		this.domainEvents.add(new UserProfileCreatedEvent(this.userProfileCode.value(), this.email.value(), this.authenticationType, this.role));
	}

	/**
	 * Crea un nuevo perfil de usuario local durante el signup.
	 * El userProfileId es null porque aún no se ha persistido; se asignará después.
	 * El userProfileCode es obligatorio (UUID del backend).
	 * Requiere passwordHash porque es autenticación local.
	 */
	public static UserProfile createLocal(
		Code userProfileCode,
		Email email,
		PasswordHash passwordHash,
		Person person,
		Role role
	) {
		if (passwordHash == null) {
			throw new UserProfileEmailRequiredException("Un usuario local requiere hash de contraseña");
		}
		UserProfile profile = new UserProfile(null, userProfileCode, email, passwordHash, person, AuthenticationType.LOCAL, role);
		return profile;
	}

	/**
	 * Crea un nuevo perfil de usuario social (Google/Microsoft) durante el signup.
	 * El userProfileId es null porque aún no se ha persistido.
	 * No requiere passwordHash porque la autenticación la hace el proveedor externo.
	 */
	public static UserProfile createSocial(
		Code userProfileCode,
		Email email,
		Person person,
		AuthenticationType authenticationType,
		Role role
	) {
		if (authenticationType == null || authenticationType.isLocal()) {
			throw new UserProfileAuthenticationTypeRequiredException("Un usuario social requiere un proveedor externo (Google/Microsoft)");
		}
		return new UserProfile(null, userProfileCode, email, null, person, authenticationType, role);
	}

	/**
	 * Reconstitúye un perfil de usuario ya existente desde la base de datos.
	 * El userProfileId es obligatorio porque se necesita para armar relaciones (foreign keys).
	 * Tanto userProfileId como userProfileCode ya están asignados.
	 */
	public static UserProfile reconstitute(
		Long userProfileId,
		Code userProfileCode,
		Email email,
		PasswordHash passwordHash,
		Person person,
		AuthenticationType authenticationType,
		Role role
	) {
		if (userProfileId == null) {
			throw new UserProfileIdRequiredException("El id del perfil de usuario es obligatorio al reconstitutir desde la base de datos");
		}
		return new UserProfile(userProfileId, userProfileCode, email, passwordHash, person, authenticationType, role);
	}

	public void authenticate(String plainPassword, HashPort hashPort) {
		if (plainPassword == null || plainPassword.isBlank()) {
			throw new InvalidCredentialsException("La contraseña no puede estar vacía");
		}
		if (this.authenticationType != AuthenticationType.LOCAL) {
			throw new InvalidCredentialsException("Solo los usuarios locales pueden autenticarse con contraseña");
		}
		if (this.passwordHash == null) {
			throw new InvalidCredentialsException("No hay contraseña configurada para este perfil");
		}
		if (!hashPort.matches(plainPassword, this.passwordHash.value())) {
			throw new InvalidCredentialsException("Contraseña inválida");
		}
		this.lastLoginAt = Instant.now();
		this.updatedAt = Instant.now();
		this.domainEvents.add(new UserAuthenticatedEvent(this.userProfileCode.value(), this.email.value()));
	}

	public void authenticateViaProvider() {
		if (this.authenticationType == AuthenticationType.LOCAL) {
			throw new InvalidCredentialsException("Solo los usuarios federados (Google/Microsoft) pueden autenticarse vía proveedor");
		}
		this.lastLoginAt = Instant.now();
		this.updatedAt = Instant.now();
		this.domainEvents.add(new UserAuthenticatedEvent(this.userProfileCode.value(), this.email.value()));
	}

	public void rotatePassword(PasswordHash newPasswordHash) {
		if (newPasswordHash == null) {
			throw new UserProfileEmailRequiredException("El nuevo hash de contraseña no puede ser nulo");
		}
		if (this.authenticationType == AuthenticationType.LOCAL) {
			this.passwordHash = newPasswordHash;
			this.domainEvents.add(new UserProfilePasswordChangedEvent(this.userProfileCode.value()));
		} else {
			throw new UserProfileAuthenticationTypeRequiredException("Solo se puede rotar contraseña en usuarios locales");
		}
	}

	public void changeRole(Role newRole) {
		if (newRole == null) {
			throw new UserProfileRoleRequiredException("El rol no puede ser nulo");
		}
		this.role = newRole;
	}

	public List<Object> domainEvents() {
		return List.copyOf(domainEvents);
	}

	public void clearDomainEvents() {
		this.domainEvents.clear();
	}

	public Map<String, Object> toPrimitives() {
		Map<String, Object> primitives = new HashMap<>();
		primitives.put("userProfileId", this.userProfileId);
		primitives.put("userProfileCode", this.userProfileCode != null ? this.userProfileCode.value() : null);
		primitives.put("email", this.email != null ? this.email.value() : null);
		primitives.put("passwordHash", this.passwordHash != null ? this.passwordHash.value() : null);
		primitives.put("personId", this.person != null ? this.person.getPersonId() : null);
		primitives.put("authenticationType", this.authenticationType != null ? this.authenticationType.name() : null);
		primitives.put("role", this.role != null ? this.role.name() : null);
		primitives.put("lastLoginAt", this.lastLoginAt != null ? this.lastLoginAt.toString() : null);
		primitives.put("updatedAt", this.updatedAt != null ? this.updatedAt.toString() : null);
		return primitives;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		UserProfile that = (UserProfile) o;
		return Objects.equals(userProfileId, that.userProfileId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userProfileId);
	}
}

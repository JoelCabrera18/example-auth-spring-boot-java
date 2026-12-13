package com.backend.jwt_oauth_rbac_demo.auth.domain.entity;

import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityAuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityFirstNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityLastNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentitySubjectIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityUserProfileRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PhotoUrl;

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
@EqualsAndHashCode(of = "userExternalIdentityId")
@ToString(exclude = "domainEvents")
public class UserExternalIdentity {

	Long userExternalIdentityId;
	Code userExternalIdentityCode;
	AuthenticationType authenticationType;
	String subjectId;
	Email email;
	Name firstName;
	Name lastName;
	PhotoUrl photo;
	boolean emailVerified;
	UserProfile userProfile;
	Instant linkedAt;
	Instant updatedAt;

	private final List<Object> domainEvents = new ArrayList<>();

	private UserExternalIdentity(
		Long userExternalIdentityId,
		Code userExternalIdentityCode,
		AuthenticationType authenticationType,
		String subjectId,
		Email email,
		Name firstName,
		Name lastName,
		PhotoUrl photo,
		boolean emailVerified,
		UserProfile userProfile
	) {
		if (userExternalIdentityCode == null) {
			throw new UserExternalIdentityCodeRequiredException("El code de identidad externa no puede ser nulo");
		}
		if (authenticationType == null) {
			throw new UserExternalIdentityAuthenticationTypeRequiredException("El tipo de autenticación no puede ser nulo");
		}
		if (subjectId == null || subjectId.isBlank()) {
			throw new UserExternalIdentitySubjectIdRequiredException("El identificador del sujeto no puede ser nulo ni vacío");
		}
		if (email == null) {
			throw new UserExternalIdentityEmailRequiredException("El correo no puede ser nulo");
		}
		if (firstName == null) {
			throw new UserExternalIdentityFirstNameRequiredException("El nombre no puede ser nulo");
		}
		if (lastName == null) {
			throw new UserExternalIdentityLastNameRequiredException("El apellido no puede ser nulo");
		}
		if (userProfile == null) {
			throw new UserExternalIdentityUserProfileRequiredException("El perfil de usuario no puede ser nulo");
		}
		this.userExternalIdentityId = userExternalIdentityId;
		this.userExternalIdentityCode = userExternalIdentityCode;
		this.authenticationType = authenticationType;
		this.subjectId = subjectId;
		this.email = email;
		this.firstName = firstName;
		this.lastName = lastName;
		this.photo = photo;
		this.emailVerified = emailVerified;
		this.userProfile = userProfile;
		this.linkedAt = Instant.now();
		this.updatedAt = Instant.now();
	}

	/**
	 * Crea una nueva identidad externa durante el signup con proveedor social.
	 * El userExternalIdentityId es null porque aún no se ha persistido;
	 * se asignará después de la inserción en BD.
	 * Vincula la identidad externa directamente al UserProfile (autenticación federada).
	 */
	public static UserExternalIdentity create(
		Code userExternalIdentityCode,
		AuthenticationType authenticationType,
		String subjectId,
		Email email,
		Name firstName,
		Name lastName,
		PhotoUrl photo,
		boolean emailVerified,
		UserProfile userProfile
	) {
		UserExternalIdentity identity = new UserExternalIdentity(null, userExternalIdentityCode, authenticationType, subjectId, email, firstName, lastName, photo, emailVerified, userProfile);
		return identity;
	}

	/**
	 * Reconstitúye una identidad externa ya existente desde la base de datos.
	 * El userExternalIdentityId es obligatorio porque se necesita para armar relaciones (foreign keys).
	 * Tanto userExternalIdentityId como userExternalIdentityCode ya están asignados.
	 */
	public static UserExternalIdentity reconstitute(
		Long userExternalIdentityId,
		Code userExternalIdentityCode,
		AuthenticationType authenticationType,
		String subjectId,
		Email email,
		Name firstName,
		Name lastName,
		PhotoUrl photo,
		boolean emailVerified,
		UserProfile userProfile
	) {
		if (userExternalIdentityId == null) {
			throw new UserExternalIdentityIdRequiredException("El id de la identidad externa es obligatorio al reconstitutir desde la base de datos");
		}
		return new UserExternalIdentity(userExternalIdentityId, userExternalIdentityCode, authenticationType, subjectId, email, firstName, lastName, photo, emailVerified, userProfile);
	}

	public void linkToUserProfile(UserProfile userProfile) {
		if (userProfile == null) {
			throw new UserExternalIdentityUserProfileRequiredException("El perfil de usuario no puede ser nulo");
		}
		this.userProfile = userProfile;
		this.updatedAt = Instant.now();
	}

	public List<Object> domainEvents() {
		return List.copyOf(domainEvents);
	}

	public void clearDomainEvents() {
		this.domainEvents.clear();
	}

	public Map<String, Object> toPrimitives() {
		Map<String, Object> primitives = new HashMap<>();
		primitives.put("userExternalIdentityId", this.userExternalIdentityId);
		primitives.put("userExternalIdentityCode", this.userExternalIdentityCode != null ? this.userExternalIdentityCode.value() : null);
		primitives.put("authenticationType", this.authenticationType != null ? this.authenticationType.name() : null);
		primitives.put("subjectId", this.subjectId);
		primitives.put("email", this.email != null ? this.email.value() : null);
		primitives.put("firstName", this.firstName != null ? this.firstName.value() : null);
		primitives.put("lastName", this.lastName != null ? this.lastName.value() : null);
		primitives.put("photo", this.photo != null ? this.photo.value() : null);
		primitives.put("emailVerified", this.emailVerified);
		primitives.put("userProfileId", this.userProfile != null ? this.userProfile.getUserProfileId() : null);
		primitives.put("linkedAt", this.linkedAt != null ? this.linkedAt.toString() : null);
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
		UserExternalIdentity that = (UserExternalIdentity) o;
		return Objects.equals(userExternalIdentityId, that.userExternalIdentityId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userExternalIdentityId);
	}
}

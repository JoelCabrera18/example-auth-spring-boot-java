package com.backend.jwt_oauth_rbac_demo.auth.domain.entity;

import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.Role;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityAuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityFirstNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityLastNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentitySubjectIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserExternalIdentityUserProfileRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PasswordHash;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PhotoUrl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserExternalIdentity entity (rich domain model)")
class UserExternalIdentityTest {

	@Test
	@DisplayName("debe crear una identidad externa vinculada a un UserProfile mediante create()")
	void shouldCreateUserExternalIdentityViaCreate() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		UserExternalIdentity identity = UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			PhotoUrl.of("https://ejemplo.com/foto.jpg"),
			true,
			userProfile
		);
		assertNotNull(identity);
		assertNull(identity.getUserExternalIdentityId()); // aún no persistido
		assertNotNull(identity.getUserExternalIdentityCode());
		assertEquals(AuthenticationType.GOOGLE, identity.getAuthenticationType());
		assertEquals("google-subject-123", identity.getSubjectId());
		assertEquals("juan@ejemplo.com", identity.getEmail().value());
		assertEquals("Juan", identity.getFirstName().value());
		assertEquals("Pérez", identity.getLastName().value());
		assertEquals("https://ejemplo.com/foto.jpg", identity.getPhoto().value());
		assertTrue(identity.isEmailVerified());
		assertSame(userProfile, identity.getUserProfile());
		assertNotNull(identity.getLinkedAt());
		assertNotNull(identity.getUpdatedAt());
	}

	@Test
	@DisplayName("debe permitir userExternalIdentityId nulo (opcional hasta persistir)")
	void shouldAllowNullUserExternalIdentityId() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		UserExternalIdentity identity = UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			userProfile
		);
		assertNull(identity.getUserExternalIdentityId());
		assertNotNull(identity);
	}

	@Test
	@DisplayName("debe rechazar userExternalIdentityCode nulo")
	void shouldRejectNullUserExternalIdentityCode() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertThrows(UserExternalIdentityCodeRequiredException.class, () -> UserExternalIdentity.create(
			null,
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			userProfile
		));
	}

	@Test
	@DisplayName("debe rechazar authenticationType nulo")
	void shouldRejectNullAuthenticationType() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertThrows(UserExternalIdentityAuthenticationTypeRequiredException.class, () -> UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			null,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			userProfile
		));
	}

	@Test
	@DisplayName("debe rechazar subjectId nulo")
	void shouldRejectNullSubjectId() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertThrows(UserExternalIdentitySubjectIdRequiredException.class, () -> UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			null,
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			userProfile
		));
	}

	@Test
	@DisplayName("debe rechazar email nulo")
	void shouldRejectNullEmail() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertThrows(UserExternalIdentityEmailRequiredException.class, () -> UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			null,
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			userProfile
		));
	}

	@Test
	@DisplayName("debe rechazar firstName nulo")
	void shouldRejectNullFirstName() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertThrows(UserExternalIdentityFirstNameRequiredException.class, () -> UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			null,
			Name.of("Pérez"),
			null,
			true,
			userProfile
		));
	}

	@Test
	@DisplayName("debe rechazar lastName nulo")
	void shouldRejectNullLastName() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertThrows(UserExternalIdentityLastNameRequiredException.class, () -> UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			null,
			null,
			true,
			userProfile
		));
	}

	@Test
	@DisplayName("debe rechazar userProfile nulo")
	void shouldRejectNullUserProfile() {
		assertThrows(UserExternalIdentityUserProfileRequiredException.class, () -> UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			null
		));
	}

	@Test
	@DisplayName("debe vincular a un UserProfile y actualizar updatedAt")
	void shouldLinkToUserProfileAndUpdateUpdatedAt() {
		Person person1 = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile1 = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person1,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		Person person2 = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Ana"),
			Name.of("García"),
			Email.of("ana@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile2 = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("ana@ejemplo.com"),
			person2,
			AuthenticationType.MICROSOFT,
			Role.USER
		);
		UserExternalIdentity identity = UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			true,
			userProfile1
		);

		identity.linkToUserProfile(userProfile2);

		assertSame(userProfile2, identity.getUserProfile());
		assertNotNull(identity.getUpdatedAt());
	}

	@Test
	@DisplayName("debe ser igual por identidad (userExternalIdentityId)")
	void shouldBeEqualByIdentity() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("a@b.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("a@b.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		Code code1 = Code.of(UUID.randomUUID().toString());
		Code code2 = Code.of(UUID.randomUUID().toString());
		UserExternalIdentity e1 = UserExternalIdentity.create(
			code1,
			AuthenticationType.GOOGLE,
			"sub-1",
			Email.of("a@b.com"),
			Name.of("X"),
			Name.of("Y"),
			null,
			true,
			userProfile
		);
		UserExternalIdentity e2 = UserExternalIdentity.create(
			code2,
			AuthenticationType.MICROSOFT,
			"sub-2",
			Email.of("z@w.com"),
			Name.of("A"),
			Name.of("B"),
			null,
			true,
			userProfile
		);
		assertEquals(e1, e2);
	}

	@Test
	@DisplayName("debe serializar a primitivos mediante toPrimitives()")
	void shouldSerializeToPrimitives() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile userProfile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		UserExternalIdentity identity = UserExternalIdentity.create(
			Code.of(UUID.randomUUID().toString()),
			AuthenticationType.GOOGLE,
			"google-subject-123",
			Email.of("juan@ejemplo.com"),
			Name.of("Juan"),
			Name.of("Pérez"),
			PhotoUrl.of("https://ejemplo.com/foto.jpg"),
			true,
			userProfile
		);

		Map<String, Object> primitives = identity.toPrimitives();

		assertNull(primitives.get("userExternalIdentityId")); // aún no persistido
		assertNotNull(primitives.get("userExternalIdentityCode"));
		assertEquals("GOOGLE", primitives.get("authenticationType"));
		assertEquals("google-subject-123", primitives.get("subjectId"));
		assertEquals("juan@ejemplo.com", primitives.get("email"));
		assertEquals("Juan", primitives.get("firstName"));
		assertEquals("Pérez", primitives.get("lastName"));
		assertEquals("https://ejemplo.com/foto.jpg", primitives.get("photo"));
		assertEquals(true, primitives.get("emailVerified"));
		assertNull(primitives.get("userProfileId")); // aún no persistido
	}

	@Test
	@DisplayName("debe limpiar los eventos de dominio")
	void shouldClearDomainEvents() {
		Person person = Person.create(Code.of(UUID.randomUUID().toString()), Name.of("Juan"), Name.of("Pérez"), Email.of("a@b.com"), null, null, "disponible");
		UserProfile userProfile = UserProfile.createSocial(Code.of(UUID.randomUUID().toString()), Email.of("a@b.com"), person, AuthenticationType.GOOGLE, Role.USER);
		UserExternalIdentity identity = UserExternalIdentity.create(Code.of(UUID.randomUUID().toString()), AuthenticationType.GOOGLE, "sub-1", Email.of("a@b.com"), Name.of("X"), Name.of("Y"), null, true, userProfile);
		assertTrue(identity.domainEvents().isEmpty());
		identity.clearDomainEvents();
		assertTrue(identity.domainEvents().isEmpty());
	}
}

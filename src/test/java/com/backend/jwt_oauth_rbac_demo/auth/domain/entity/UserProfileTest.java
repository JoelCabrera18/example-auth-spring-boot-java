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
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfilePersonRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.UserProfileRoleRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PasswordHash;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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

@DisplayName("UserProfile entity (rich domain model)")
class UserProfileTest {

	@Test
	@DisplayName("debe crear un perfil de usuario local mediante createLocal() en signup")
	void shouldCreateLocalUserProfileOnSignup() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("$2a$10$abcdefghijklmnopqrstuv"),
			person,
			Role.USER
		);
		assertNotNull(profile);
		assertNull(profile.getUserProfileId()); // aún no persistido
		assertNotNull(profile.getUserProfileCode());
		assertEquals("juan@ejemplo.com", profile.getEmail().value());
		assertEquals("$2a$10$abcdefghijklmnopqrstuv", profile.getPasswordHash().value());
		assertSame(person, profile.getPerson());
		assertEquals(AuthenticationType.LOCAL, profile.getAuthenticationType());
		assertEquals(Role.USER, profile.getRole());
		assertEquals(1, profile.domainEvents().size());
		assertInstanceOf(UserProfileCreatedEvent.class, profile.domainEvents().get(0));
	}

	@Test
	@DisplayName("debe crear un perfil de usuario social sin contraseña mediante createSocial() en signup")
	void shouldCreateSocialUserProfileOnSignup() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		assertNull(profile.getPasswordHash());
		assertEquals(AuthenticationType.GOOGLE, profile.getAuthenticationType());
		assertEquals(Role.USER, profile.getRole());
		assertNotNull(profile);
	}

	@Test
	@DisplayName("debe permitir userProfileId nulo en createLocal() (opcional hasta persistir)")
	void shouldAllowNullUserProfileIdOnCreate() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash"),
			person,
			Role.USER
		);
		assertNull(profile.getUserProfileId());
		assertNotNull(profile);
	}

	@Test
	@DisplayName("debe rechazar userProfileCode nulo en createLocal()")
	void shouldRejectNullUserProfileCodeOnCreateLocal() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		assertThrows(UserProfileCodeRequiredException.class, () -> UserProfile.createLocal(
			null,
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash"),
			person,
			Role.USER
		));
	}

	@Test
	@DisplayName("debe rechazar email nulo en createLocal()")
	void shouldRejectNullEmailOnCreateLocal() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		assertThrows(UserProfileEmailRequiredException.class, () -> UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			null,
			PasswordHash.of("hash"),
			person,
			Role.USER
		));
	}

	@Test
	@DisplayName("debe rechazar person nulo en createLocal()")
	void shouldRejectNullPersonOnCreateLocal() {
		assertThrows(UserProfilePersonRequiredException.class, () -> UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash"),
			null,
			Role.USER
		));
	}

	@Test
	@DisplayName("debe rechazar authenticationType nulo en reconstitute()")
	void shouldRejectNullAuthenticationTypeOnReconstitute() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		assertThrows(UserProfileAuthenticationTypeRequiredException.class, () -> UserProfile.reconstitute(
			1L,
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash"),
			person,
			null,
			Role.USER
		));
	}

	@Test
	@DisplayName("debe rechazar role nulo en createLocal()")
	void shouldRejectNullRoleOnCreateLocal() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		assertThrows(UserProfileRoleRequiredException.class, () -> UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash"),
			person,
			null
		));
	}

	@Test
	@DisplayName("debe rotar la contraseña y emitir evento")
	void shouldRotatePasswordAndEmitEvent() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash-viejo"),
			person,
			Role.USER
		);
		profile.clearDomainEvents();

		profile.rotatePassword(PasswordHash.of("hash-nuevo"));

		assertEquals("hash-nuevo", profile.getPasswordHash().value());
		List<Object> events = profile.domainEvents();
		assertEquals(1, events.size());
		assertInstanceOf(UserProfilePasswordChangedEvent.class, events.get(0));
	}

	@Test
	@DisplayName("debe cambiar el rol")
	void shouldChangeRole() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash"),
			person,
			Role.USER
		);

		profile.changeRole(Role.ADMIN);

		assertEquals(Role.ADMIN, profile.getRole());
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
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("$2a$10$abcdefghijklmnopqrstuv"),
			person,
			Role.USER
		);

		Map<String, Object> primitives = profile.toPrimitives();

		assertNull(primitives.get("userProfileId")); // aún no persistido
		assertNotNull(primitives.get("userProfileCode"));
		assertEquals("juan@ejemplo.com", primitives.get("email"));
		assertEquals("LOCAL", primitives.get("authenticationType"));
		assertEquals("USER", primitives.get("role"));
	}

	@Test
	@DisplayName("debe reconstituirse desde BD con userProfileId y userProfileCode")
	void shouldReconstituteFromDatabase() {
		Person person = Person.reconstitute(
			1L,
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.reconstitute(
			1L,
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("$2a$10$abcdefghijklmnopqrstuv"),
			person,
			AuthenticationType.LOCAL,
			Role.USER
		);
		assertNotNull(profile);
		assertEquals(1L, profile.getUserProfileId());
		assertNotNull(profile.getUserProfileCode());
		assertEquals("juan@ejemplo.com", profile.getEmail().value());
		assertEquals("$2a$10$abcdefghijklmnopqrstuv", profile.getPasswordHash().value());
		assertSame(person, profile.getPerson());
		assertEquals(AuthenticationType.LOCAL, profile.getAuthenticationType());
		assertEquals(Role.USER, profile.getRole());
	}

	@Test
	@DisplayName("debe limpiar los eventos de dominio")
	void shouldClearDomainEvents() {
		Person person = Person.create(Code.of(UUID.randomUUID().toString()), Name.of("Juan"), Name.of("Pérez"), Email.of("a@b.com"), null, null, "disponible");
		UserProfile profile = UserProfile.createLocal(Code.of(UUID.randomUUID().toString()), Email.of("a@b.com"), PasswordHash.of("hash"), person, Role.USER);
		assertFalse(profile.domainEvents().isEmpty());
		profile.clearDomainEvents();
		assertTrue(profile.domainEvents().isEmpty());
	}

	@Test
	@DisplayName("debe autenticar con éxito cuando la contraseña coincide")
	void shouldAuthenticateSuccessfullyWhenPasswordMatches() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash:mi-clave"),
			person,
			Role.USER
		);
		profile.clearDomainEvents();

		HashPort port = new HashPort() {
			@Override
			public String hash(String plainText) {
				return "hash:" + plainText;
			}

			@Override
			public boolean matches(String plainText, String hash) {
				return ("hash:" + plainText).equals(hash);
			}
		};

		profile.authenticate("mi-clave", port);

		assertTrue(profile.domainEvents().size() > 0);
		assertInstanceOf(UserAuthenticatedEvent.class, profile.domainEvents().get(profile.domainEvents().size() - 1));
	}

	@Test
	@DisplayName("debe rechazar autenticación cuando la contraseña no coincide")
	void shouldRejectAuthenticationWhenPasswordDoesNotMatch() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash:clave-correcta"),
			person,
			Role.USER
		);

		HashPort port = new HashPort() {
			@Override
			public String hash(String plainText) {
				return "hash:" + plainText;
			}

			@Override
			public boolean matches(String plainText, String hash) {
				return ("hash:" + plainText).equals(hash);
			}
		};

		assertThrows(InvalidCredentialsException.class, () -> profile.authenticate("clave-incorrecta", port));
	}

	@Test
	@DisplayName("debe rechazar autenticación en usuario social (no local)")
	void shouldRejectAuthenticationForSocialUser() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);

		HashPort port = new HashPort() {
			@Override
			public String hash(String plainText) {
				return "hash:" + plainText;
			}

			@Override
			public boolean matches(String plainText, String hash) {
				return ("hash:" + plainText).equals(hash);
			}
		};

		assertThrows(InvalidCredentialsException.class, () -> profile.authenticate("cualquiera", port));
	}

	@Test
	@DisplayName("debe rechazar autenticación cuando no hay contraseña configurada")
	void shouldRejectAuthenticationWhenNoPasswordConfigured() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.reconstitute(
			1L,
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			null,
			person,
			AuthenticationType.LOCAL,
			Role.USER
		);

		HashPort port = new HashPort() {
			@Override
			public String hash(String plainText) {
				return "hash:" + plainText;
			}

			@Override
			public boolean matches(String plainText, String hash) {
				return ("hash:" + plainText).equals(hash);
			}
		};

		assertThrows(InvalidCredentialsException.class, () -> profile.authenticate("cualquiera", port));
	}

	@Test
	@DisplayName("debe autenticar vía proveedor externo cuando es social (Google/Microsoft)")
	void shouldAuthenticateViaProviderWhenSocialUser() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.GOOGLE,
			Role.USER
		);
		profile.clearDomainEvents();

		profile.authenticateViaProvider();

		assertEquals(1, profile.domainEvents().size());
		assertInstanceOf(UserAuthenticatedEvent.class, profile.domainEvents().get(0));
		UserAuthenticatedEvent evt = (UserAuthenticatedEvent) profile.domainEvents().get(0);
		assertNotNull(evt.getProfileId());
		assertEquals("juan@ejemplo.com", evt.getEmail());
	}

	@Test
	@DisplayName("debe rechazar autenticación vía proveedor en usuario local")
	void shouldRejectAuthenticateViaProviderWhenLocalUser() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createLocal(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			PasswordHash.of("hash:clave"),
			person,
			Role.USER
		);

		assertThrows(InvalidCredentialsException.class, () -> profile.authenticateViaProvider());
	}

	@Test
	@DisplayName("debe autenticar vía proveedor externo cuando es Microsoft")
	void shouldAuthenticateViaProviderWhenMicrosoftUser() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			null,
			null,
			"disponible"
		);
		UserProfile profile = UserProfile.createSocial(
			Code.of(UUID.randomUUID().toString()),
			Email.of("juan@ejemplo.com"),
			person,
			AuthenticationType.MICROSOFT,
			Role.USER
		);
		profile.clearDomainEvents();

		profile.authenticateViaProvider();

		assertEquals(1, profile.domainEvents().size());
		assertInstanceOf(UserAuthenticatedEvent.class, profile.domainEvents().get(0));
		UserAuthenticatedEvent evt = (UserAuthenticatedEvent) profile.domainEvents().get(0);
		assertNotNull(evt.getProfileId());
		assertEquals("juan@ejemplo.com", evt.getEmail());
	}
}

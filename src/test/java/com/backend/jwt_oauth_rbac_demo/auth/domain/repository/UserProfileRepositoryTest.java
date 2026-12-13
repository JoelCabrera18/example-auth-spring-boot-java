package com.backend.jwt_oauth_rbac_demo.auth.domain.repository;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.UserProfile;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserProfileRepository port")
class UserProfileRepositoryTest {

	@Test
	@DisplayName("es una clase abstracta (no se puede instanciar directamente)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(UserProfileRepository.class.getModifiers()));
	}

	@Test
	@DisplayName("tiene el metodo existsByEmail abstracto")
	void hasExistsByEmailMethod() throws Exception {
		Method method = UserProfileRepository.class.getDeclaredMethod("existsByEmail", Email.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(boolean.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo findByEmail abstracto que devuelve UserProfile")
	void hasFindByEmailMethod() throws Exception {
		Method method = UserProfileRepository.class.getDeclaredMethod("findByEmail", Email.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(UserProfile.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo findById abstracto que devuelve UserProfile")
	void hasFindByIdMethod() throws Exception {
		Method method = UserProfileRepository.class.getDeclaredMethod("findById", String.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(UserProfile.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo create abstracto que devuelve UserProfile")
	void hasCreateMethod() throws Exception {
		Method method = UserProfileRepository.class.getDeclaredMethod("create", UserProfile.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(UserProfile.class, method.getReturnType());
	}

	@Test
	@DisplayName("UserProfileRepository esta en el paquete repository del dominio")
	void isInDomainRepositoryPackage() {
		assertEquals("com.backend.jwt_oauth_rbac_demo.auth.domain.repository", UserProfileRepository.class.getPackageName());
	}
}

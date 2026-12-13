package com.backend.jwt_oauth_rbac_demo.auth.domain.repository;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.UserExternalIdentity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("UserExternalIdentityRepository port")
class UserExternalIdentityRepositoryTest {

	@Test
	@DisplayName("es una clase abstracta (no se puede instanciar directamente)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(UserExternalIdentityRepository.class.getModifiers()));
	}

	@Test
	@DisplayName("tiene el metodo findByProviderAndSubjectId abstracto que devuelve UserExternalIdentity")
	void hasFindByProviderAndSubjectIdMethod() throws Exception {
		Method method = UserExternalIdentityRepository.class.getDeclaredMethod("findByProviderAndSubjectId", String.class, String.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(UserExternalIdentity.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo linkIdentityToProfile abstracto que devuelve void")
	void hasLinkIdentityToProfileMethod() throws Exception {
		Method method = UserExternalIdentityRepository.class.getDeclaredMethod("linkIdentityToProfile", UserExternalIdentity.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(void.class, method.getReturnType());
	}

	@Test
	@DisplayName("UserExternalIdentityRepository esta en el paquete repository del dominio")
	void isInDomainRepositoryPackage() {
		assertEquals("com.backend.jwt_oauth_rbac_demo.auth.domain.repository", UserExternalIdentityRepository.class.getPackageName());
	}
}

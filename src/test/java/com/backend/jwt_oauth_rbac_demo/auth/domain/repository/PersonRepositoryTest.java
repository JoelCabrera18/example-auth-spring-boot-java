package com.backend.jwt_oauth_rbac_demo.auth.domain.repository;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PersonRepository port")
class PersonRepositoryTest {

	@Test
	@DisplayName("es una clase abstracta (no se puede instanciar directamente)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(PersonRepository.class.getModifiers()));
	}

	@Test
	@DisplayName("tiene el metodo existsByEmail abstracto")
	void hasExistsByEmailMethod() throws Exception {
		Method method = PersonRepository.class.getDeclaredMethod("existsByEmail", Email.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(boolean.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo findByEmail abstracto que devuelve Person")
	void hasFindByEmailMethod() throws Exception {
		Method method = PersonRepository.class.getDeclaredMethod("findByEmail", Email.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(Person.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo create abstracto que devuelve Person")
	void hasCreateMethod() throws Exception {
		Method method = PersonRepository.class.getDeclaredMethod("create", Person.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(Person.class, method.getReturnType());
	}

	@Test
	@DisplayName("PersonRepository esta en el paquete repository del dominio")
	void isInDomainRepositoryPackage() {
		assertEquals("com.backend.jwt_oauth_rbac_demo.auth.domain.repository", PersonRepository.class.getPackageName());
	}
}

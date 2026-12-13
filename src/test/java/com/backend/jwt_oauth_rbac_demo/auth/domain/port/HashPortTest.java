package com.backend.jwt_oauth_rbac_demo.auth.domain.port;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("HashPort contract")
class HashPortTest {

	@Test
	@DisplayName("es una clase abstracta (no se puede instanciar directamente)")
	void isAbstractClass() {
		assertTrue(java.lang.reflect.Modifier.isAbstract(HashPort.class.getModifiers()));
	}

	@Test
	@DisplayName("tiene el metodo hash(String) abstracto")
	void hasHashMethod() throws Exception {
		var method = HashPort.class.getDeclaredMethod("hash", String.class);
		assertTrue(java.lang.reflect.Modifier.isAbstract(method.getModifiers()));
		assertEquals(String.class, method.getReturnType());
	}

	@Test
	@DisplayName("tiene el metodo matches(String, String) abstracto")
	void hasMatchesMethod() throws Exception {
		var method = HashPort.class.getDeclaredMethod("matches", String.class, String.class);
		assertTrue(java.lang.reflect.Modifier.isAbstract(method.getModifiers()));
		assertEquals(boolean.class, method.getReturnType());
	}

	@Test
	@DisplayName("una implementacion concreta puede hashear y validar")
	void concreteImplementationCanHashAndMatch() {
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
		assertNotNull(port);
		String hash = port.hash("mi-clave");
		assertEquals("hash:mi-clave", hash);
		assertTrue(port.matches("mi-clave", hash));
		assertFalse(port.matches("otra-clave", hash));
	}
}

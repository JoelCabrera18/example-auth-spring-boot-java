package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.AuthenticateWithPasswordCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.AuthenticateWithPasswordResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("AuthenticateWithPasswordUseCase contract")
class AuthenticateWithPasswordUseCaseTest {

	@Test
	@DisplayName("is an abstract class (cannot be instantiated directly)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(AuthenticateWithPasswordUseCase.class.getModifiers()));
	}

	@Test
	@DisplayName("has the execute abstract method")
	void hasExecuteMethod() throws Exception {
		Method method = AuthenticateWithPasswordUseCase.class.getDeclaredMethod(
			"execute", AuthenticateWithPasswordCommand.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(AuthenticateWithPasswordResult.class, method.getReturnType());
	}

	@Test
	@DisplayName("AuthenticateWithPasswordCommand has email and password")
	void commandHasEmailAndPassword() throws Exception {
		assertNotNull(AuthenticateWithPasswordCommand.class.getDeclaredField("email"));
		assertNotNull(AuthenticateWithPasswordCommand.class.getDeclaredField("password"));
	}

	@Test
	@DisplayName("AuthenticateWithPasswordResult has userProfile")
	void resultHasUserProfile() throws Exception {
		assertNotNull(AuthenticateWithPasswordResult.class.getDeclaredField("userProfile"));
	}
}

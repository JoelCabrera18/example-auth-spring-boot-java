package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.CreateUserProfileCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.CreateUserProfileResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CreateUserProfileUseCase contract")
class CreateUserProfileUseCaseTest {

	@Test
	@DisplayName("is an abstract class (cannot be instantiated directly)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(CreateUserProfileUseCase.class.getModifiers()));
	}

	@Test
	@DisplayName("has the execute abstract method")
	void hasExecuteMethod() throws Exception {
		Method method = CreateUserProfileUseCase.class.getDeclaredMethod(
			"execute", CreateUserProfileCommand.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(CreateUserProfileResult.class, method.getReturnType());
	}

	@Test
	@DisplayName("CreateUserProfileCommand has all fields")
	void commandHasAllFields() throws Exception {
		assertNotNull(CreateUserProfileCommand.class.getDeclaredField("id"));
		assertNotNull(CreateUserProfileCommand.class.getDeclaredField("email"));
		assertNotNull(CreateUserProfileCommand.class.getDeclaredField("passwordHash"));
		assertNotNull(CreateUserProfileCommand.class.getDeclaredField("personId"));
		assertNotNull(CreateUserProfileCommand.class.getDeclaredField("authenticationType"));
		assertNotNull(CreateUserProfileCommand.class.getDeclaredField("role"));
	}

	@Test
	@DisplayName("CreateUserProfileResult has userProfile")
	void resultHasUserProfile() throws Exception {
		assertNotNull(CreateUserProfileResult.class.getDeclaredField("userProfile"));
	}
}

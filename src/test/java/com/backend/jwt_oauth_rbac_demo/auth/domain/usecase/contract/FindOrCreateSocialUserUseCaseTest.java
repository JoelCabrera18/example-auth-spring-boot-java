package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.FindOrCreateSocialUserCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.FindOrCreateSocialUserResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("FindOrCreateSocialUserUseCase contract")
class FindOrCreateSocialUserUseCaseTest {

	@Test
	@DisplayName("is an abstract class (cannot be instantiated directly)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(FindOrCreateSocialUserUseCase.class.getModifiers()));
	}

	@Test
	@DisplayName("has the execute abstract method")
	void hasExecuteMethod() throws Exception {
		Method method = FindOrCreateSocialUserUseCase.class.getDeclaredMethod(
			"execute", FindOrCreateSocialUserCommand.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(FindOrCreateSocialUserResult.class, method.getReturnType());
	}

	@Test
	@DisplayName("FindOrCreateSocialUserCommand has all fields")
	void commandHasAllFields() throws Exception {
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("provider"));
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("subjectId"));
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("email"));
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("firstName"));
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("lastName"));
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("photo"));
		assertNotNull(FindOrCreateSocialUserCommand.class.getDeclaredField("emailVerified"));
	}

	@Test
	@DisplayName("FindOrCreateSocialUserResult has userProfile")
	void resultHasUserProfile() throws Exception {
		assertNotNull(FindOrCreateSocialUserResult.class.getDeclaredField("userProfile"));
	}
}

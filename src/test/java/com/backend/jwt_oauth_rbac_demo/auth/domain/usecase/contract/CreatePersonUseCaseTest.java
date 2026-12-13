package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.CreatePersonCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.CreatePersonResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CreatePersonUseCase contract")
class CreatePersonUseCaseTest {

	@Test
	@DisplayName("is an abstract class (cannot be instantiated directly)")
	void isAbstractClass() {
		assertTrue(Modifier.isAbstract(CreatePersonUseCase.class.getModifiers()));
	}

	@Test
	@DisplayName("has the execute abstract method")
	void hasExecuteMethod() throws Exception {
		Method method = CreatePersonUseCase.class.getDeclaredMethod(
			"execute", CreatePersonCommand.class);
		assertTrue(Modifier.isAbstract(method.getModifiers()));
		assertEquals(CreatePersonResult.class, method.getReturnType());
	}

	@Test
	@DisplayName("CreatePersonCommand has all fields")
	void commandHasAllFields() throws Exception {
		assertNotNull(CreatePersonCommand.class.getDeclaredField("id"));
		assertNotNull(CreatePersonCommand.class.getDeclaredField("firstName"));
		assertNotNull(CreatePersonCommand.class.getDeclaredField("lastName"));
		assertNotNull(CreatePersonCommand.class.getDeclaredField("email"));
		assertNotNull(CreatePersonCommand.class.getDeclaredField("birthDate"));
		assertNotNull(CreatePersonCommand.class.getDeclaredField("photo"));
		assertNotNull(CreatePersonCommand.class.getDeclaredField("availabilityState"));
	}

	@Test
	@DisplayName("CreatePersonResult has person")
	void resultHasPerson() throws Exception {
		assertNotNull(CreatePersonResult.class.getDeclaredField("person"));
	}
}

package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.CreatePersonCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.CreatePersonResult;

public abstract class CreatePersonUseCase {

	public abstract CreatePersonResult execute(CreatePersonCommand command);
}

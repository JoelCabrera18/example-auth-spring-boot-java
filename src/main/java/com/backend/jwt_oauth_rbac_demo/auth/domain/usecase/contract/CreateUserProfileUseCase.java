package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.CreateUserProfileCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.CreateUserProfileResult;

public abstract class CreateUserProfileUseCase {

	public abstract CreateUserProfileResult execute(CreateUserProfileCommand command);
}

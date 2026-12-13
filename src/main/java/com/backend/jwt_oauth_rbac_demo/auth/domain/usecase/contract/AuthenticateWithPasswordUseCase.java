package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.AuthenticateWithPasswordCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.AuthenticateWithPasswordResult;

public abstract class AuthenticateWithPasswordUseCase {

	public abstract AuthenticateWithPasswordResult execute(AuthenticateWithPasswordCommand command);
}

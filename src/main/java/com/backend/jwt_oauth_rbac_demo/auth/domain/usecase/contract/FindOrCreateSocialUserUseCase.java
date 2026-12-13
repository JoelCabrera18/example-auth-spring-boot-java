package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command.FindOrCreateSocialUserCommand;
import com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result.FindOrCreateSocialUserResult;

public abstract class FindOrCreateSocialUserUseCase {

	public abstract FindOrCreateSocialUserResult execute(FindOrCreateSocialUserCommand command);
}

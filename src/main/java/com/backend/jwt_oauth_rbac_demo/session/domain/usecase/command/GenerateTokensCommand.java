package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

public record GenerateTokensCommand(

	Code sessionCode

) {

	public GenerateTokensCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("The session code cannot be null");
		}
	}
}

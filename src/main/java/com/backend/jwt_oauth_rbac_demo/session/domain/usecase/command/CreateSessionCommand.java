package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

public record CreateSessionCommand(

	Code personCode,
	Code credentialCode

) {

	public CreateSessionCommand {
		if (personCode == null) {
			throw new IllegalArgumentException("The person code cannot be null");
		}
		if (credentialCode == null) {
			throw new IllegalArgumentException("The credential code cannot be null");
		}
	}
}

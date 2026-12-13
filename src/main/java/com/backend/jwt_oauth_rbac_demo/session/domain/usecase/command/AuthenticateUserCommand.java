package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Password;

public record AuthenticateUserCommand(

	Email email,
	Password password

) {

	public AuthenticateUserCommand {
		if (email == null) {
			throw new IllegalArgumentException("The email cannot be null");
		}
		if (password == null) {
			throw new IllegalArgumentException("The password cannot be null");
		}
	}
}

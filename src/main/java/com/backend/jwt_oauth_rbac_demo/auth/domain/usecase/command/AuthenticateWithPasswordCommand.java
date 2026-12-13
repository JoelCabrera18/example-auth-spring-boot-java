package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Password;

public record AuthenticateWithPasswordCommand(

	Email email,
	Password password

) {

	public AuthenticateWithPasswordCommand {
		if (email == null) {
			throw new IllegalArgumentException("The email cannot be null");
		}
		if (password == null) {
			throw new IllegalArgumentException("The password cannot be null");
		}
	}
}

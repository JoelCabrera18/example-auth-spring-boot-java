package com.backend.jwt_oauth_rbac_demo.session.application.signin;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Password;

public record SignInCommand(

	Email email,
	Password password

) {

	public SignInCommand {
		if (email == null) {
			throw new IllegalArgumentException("The email cannot be null");
		}
		if (password == null) {
			throw new IllegalArgumentException("The password cannot be null");
		}
	}
}

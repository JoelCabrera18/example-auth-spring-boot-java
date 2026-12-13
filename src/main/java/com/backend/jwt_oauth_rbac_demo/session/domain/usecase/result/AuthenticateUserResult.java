package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;

public record AuthenticateUserResult(

	Person person,
	Credential credential

) {

	public AuthenticateUserResult {
		if (person == null) {
			throw new IllegalArgumentException("The person cannot be null");
		}
		if (credential == null) {
			throw new IllegalArgumentException("The credential cannot be null");
		}
	}
}

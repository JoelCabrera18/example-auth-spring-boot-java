package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;

public record CreateSessionResult(

	Session session

) {

	public CreateSessionResult {
		if (session == null) {
			throw new IllegalArgumentException("The session cannot be null");
		}
	}
}

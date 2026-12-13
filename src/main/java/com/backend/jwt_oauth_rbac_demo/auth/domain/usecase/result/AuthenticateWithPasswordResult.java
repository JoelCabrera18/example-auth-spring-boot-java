package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.UserProfile;

public record AuthenticateWithPasswordResult(

	UserProfile userProfile

) {

	public AuthenticateWithPasswordResult {
		if (userProfile == null) {
			throw new IllegalArgumentException("The user profile cannot be null");
		}
	}
}

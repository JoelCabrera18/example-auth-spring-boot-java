package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.Person;

public record CreatePersonResult(

	Person person

) {

	public CreatePersonResult {
		if (person == null) {
			throw new IllegalArgumentException("The person cannot be null");
		}
	}
}

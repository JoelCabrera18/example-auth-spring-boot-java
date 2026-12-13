package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.Role;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PasswordHash;

public record CreateUserProfileCommand(

	String id,
	Email email,
	PasswordHash passwordHash,
	String personId,
	AuthenticationType authenticationType,
	Role role

) {

	public CreateUserProfileCommand {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("The id cannot be null or empty");
		}
		if (email == null) {
			throw new IllegalArgumentException("The email cannot be null");
		}
		if (personId == null || personId.isBlank()) {
			throw new IllegalArgumentException("The person id cannot be null or empty");
		}
		if (authenticationType == null) {
			throw new IllegalArgumentException("The authentication type cannot be null");
		}
		if (role == null) {
			throw new IllegalArgumentException("The role cannot be null");
		}
	}
}

package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PhotoUrl;

public record FindOrCreateSocialUserCommand(

	String provider,
	String subjectId,
	Email email,
	Name firstName,
	Name lastName,
	PhotoUrl photo,
	boolean emailVerified

) {

	public FindOrCreateSocialUserCommand {
		if (provider == null || provider.isBlank()) {
			throw new IllegalArgumentException("The provider cannot be null or empty");
		}
		if (subjectId == null || subjectId.isBlank()) {
			throw new IllegalArgumentException("The subject id cannot be null or empty");
		}
		if (email == null) {
			throw new IllegalArgumentException("The email cannot be null");
		}
		if (firstName == null) {
			throw new IllegalArgumentException("The first name cannot be null");
		}
		if (lastName == null) {
			throw new IllegalArgumentException("The last name cannot be null");
		}
		if (!emailVerified) {
			throw new IllegalArgumentException("The email must be verified");
		}
	}
}

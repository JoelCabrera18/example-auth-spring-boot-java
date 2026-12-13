package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

public record RevokeSessionResult(

	Code sessionCode,
	SessionStatus status,
	Instant revokedAt

) {

	public RevokeSessionResult {
		if (sessionCode == null) {
			throw new IllegalArgumentException("The session code cannot be null");
		}
		if (status == null) {
			throw new IllegalArgumentException("The session status cannot be null");
		}
		if (revokedAt == null) {
			throw new IllegalArgumentException("The revocation date cannot be null");
		}
	}
}

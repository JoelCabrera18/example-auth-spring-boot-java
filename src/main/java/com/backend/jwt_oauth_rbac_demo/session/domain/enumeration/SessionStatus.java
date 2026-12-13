package com.backend.jwt_oauth_rbac_demo.session.domain.enumeration;

/**
 * Estados del ciclo de vida de una sesión.
 */
public enum SessionStatus {

	ACTIVE,
	REVOKED,
	EXPIRED;

	public boolean isActive() {
		return this == ACTIVE;
	}

	public boolean isTerminal() {
		return this == REVOKED || this == EXPIRED;
	}

	/**
	 * Solo una sesión activa puede transicionar, y únicamente a un estado terminal.
	 */
	public boolean canTransitionTo(SessionStatus next) {
		return isActive() && next != null && next.isTerminal();
	}
}

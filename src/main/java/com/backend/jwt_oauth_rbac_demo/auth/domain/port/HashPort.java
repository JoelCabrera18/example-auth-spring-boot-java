package com.backend.jwt_oauth_rbac_demo.auth.domain.port;

public abstract class HashPort {

	public abstract String hash(String plainText);

	public abstract boolean matches(String plainText, String hash);
}

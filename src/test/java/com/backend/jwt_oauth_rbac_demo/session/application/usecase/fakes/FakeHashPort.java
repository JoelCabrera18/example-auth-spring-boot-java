package com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;

/**
 * Puerto de hash falso para pruebas de unidad. Permite configurar el resultado
 * de {@link #matches(String, String)} y registrar el último texto plano hasheado.
 */
public class FakeHashPort extends HashPort {

	private boolean matchResult = true;
	private String lastPlainText;
	private String lastHash;

	public void setMatchResult(boolean matchResult) {
		this.matchResult = matchResult;
	}

	public String lastPlainText() {
		return lastPlainText;
	}

	public String lastHash() {
		return lastHash;
	}

	@Override
	public String hash(String plainText) {
		this.lastPlainText = plainText;
		this.lastHash = "hash:" + plainText;
		return this.lastHash;
	}

	@Override
	public boolean matches(String plainText, String hash) {
		this.lastPlainText = plainText;
		this.lastHash = hash;
		return matchResult;
	}
}

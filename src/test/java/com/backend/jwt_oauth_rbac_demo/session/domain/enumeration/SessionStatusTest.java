package com.backend.jwt_oauth_rbac_demo.session.domain.enumeration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("SessionStatus")
class SessionStatusTest {

	@Nested
	@DisplayName("isActive")
	class IsActive {

		@Test
		@DisplayName("devuelve true solo para ACTIVE")
		void returnsTrueOnlyForActive() {
			assertThat(SessionStatus.ACTIVE.isActive()).isTrue();
			assertThat(SessionStatus.REVOKED.isActive()).isFalse();
			assertThat(SessionStatus.EXPIRED.isActive()).isFalse();
		}
	}

	@Nested
	@DisplayName("isTerminal")
	class IsTerminal {

		@Test
		@DisplayName("devuelve true para REVOKED y EXPIRED")
		void returnsTrueForRevokedAndExpired() {
			assertThat(SessionStatus.REVOKED.isTerminal()).isTrue();
			assertThat(SessionStatus.EXPIRED.isTerminal()).isTrue();
		}

		@Test
		@DisplayName("devuelve false para ACTIVE")
		void returnsFalseForActive() {
			assertThat(SessionStatus.ACTIVE.isTerminal()).isFalse();
		}
	}

	@Nested
	@DisplayName("canTransitionTo")
	class CanTransitionTo {

		@Test
		@DisplayName("permite transitar de ACTIVE a un estado terminal")
		void allowsActiveToTerminal() {
			assertThat(SessionStatus.ACTIVE.canTransitionTo(SessionStatus.REVOKED)).isTrue();
			assertThat(SessionStatus.ACTIVE.canTransitionTo(SessionStatus.EXPIRED)).isTrue();
		}

		@Test
		@DisplayName("no permite transitar de ACTIVE a ACTIVE")
		void disallowsActiveToActive() {
			assertThat(SessionStatus.ACTIVE.canTransitionTo(SessionStatus.ACTIVE)).isFalse();
		}

		@Test
		@DisplayName("no permite transitar desde un estado terminal")
		void disallowsFromTerminal() {
			assertThat(SessionStatus.REVOKED.canTransitionTo(SessionStatus.EXPIRED)).isFalse();
			assertThat(SessionStatus.EXPIRED.canTransitionTo(SessionStatus.REVOKED)).isFalse();
		}

		@Test
		@DisplayName("no permite transitar a nulo")
		void disallowsToNull() {
			assertThat(SessionStatus.ACTIVE.canTransitionTo(null)).isFalse();
		}
	}

	@Nested
	@DisplayName("valores")
	class Values {

		@Test
		@DisplayName("existe ACTIVE, REVOKED y EXPIRED")
		void hasExpectedValues() {
			assertThat(SessionStatus.values()).containsExactly(SessionStatus.ACTIVE,
				SessionStatus.REVOKED, SessionStatus.EXPIRED);
		}
	}
}

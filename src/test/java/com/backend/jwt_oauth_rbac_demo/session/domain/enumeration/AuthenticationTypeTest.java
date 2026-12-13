package com.backend.jwt_oauth_rbac_demo.session.domain.enumeration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("AuthenticationType")
class AuthenticationTypeTest {

	@Nested
	@DisplayName("isLocal")
	class IsLocal {

		@Test
		@DisplayName("devuelve true solo para LOCAL")
		void returnsTrueOnlyForLocal() {
			assertThat(AuthenticationType.LOCAL.isLocal()).isTrue();
			assertThat(AuthenticationType.GOOGLE.isLocal()).isFalse();
			assertThat(AuthenticationType.MICROSOFT.isLocal()).isFalse();
		}
	}

	@Nested
	@DisplayName("isSocial")
	class IsSocial {

		@Test
		@DisplayName("devuelve true para GOOGLE y MICROSOFT")
		void returnsTrueForGoogleAndMicrosoft() {
			assertThat(AuthenticationType.GOOGLE.isSocial()).isTrue();
			assertThat(AuthenticationType.MICROSOFT.isSocial()).isTrue();
		}

		@Test
		@DisplayName("devuelve false para LOCAL")
		void returnsFalseForLocal() {
			assertThat(AuthenticationType.LOCAL.isSocial()).isFalse();
		}
	}

	@Nested
	@DisplayName("isOAuth")
	class IsOAuth {

		@Test
		@DisplayName("devuelve true para GOOGLE y MICROSOFT")
		void returnsTrueForGoogleAndMicrosoft() {
			assertThat(AuthenticationType.GOOGLE.isOAuth()).isTrue();
			assertThat(AuthenticationType.MICROSOFT.isOAuth()).isTrue();
		}

		@Test
		@DisplayName("devuelve false para LOCAL")
		void returnsFalseForLocal() {
			assertThat(AuthenticationType.LOCAL.isOAuth()).isFalse();
		}
	}

	@Nested
	@DisplayName("valores")
	class Values {

		@Test
		@DisplayName("existe LOCAL, GOOGLE y MICROSOFT")
		void hasExpectedValues() {
			assertThat(AuthenticationType.values()).containsExactly(AuthenticationType.LOCAL,
				AuthenticationType.GOOGLE, AuthenticationType.MICROSOFT);
		}
	}
}

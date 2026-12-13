package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidPhotoUrlException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PhotoUrlRequiredException;

@DisplayName("PhotoUrl")
class PhotoUrlTest {

	private static final int MAX_LENGTH = 500;

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta URL con esquema http")
		void acceptsHttpScheme() {
			PhotoUrl url = PhotoUrl.of("http://ejemplo.com/foto.jpg");

			assertThat(url.value()).isEqualTo("http://ejemplo.com/foto.jpg");
		}

		@Test
		@DisplayName("acepta URL con esquema https")
		void acceptsHttpsScheme() {
			PhotoUrl url = PhotoUrl.of("https://ejemplo.com/foto.png");

			assertThat(url.value()).isEqualTo("https://ejemplo.com/foto.png");
		}

		@Test
		@DisplayName("acepta URL de exactamente 500 caracteres")
		void acceptsMaxLength() {
			String path = "a".repeat(MAX_LENGTH - "https://ejemplo.com/".length());
			String value = "https://ejemplo.com/" + path;
			PhotoUrl url = PhotoUrl.of(value);

			assertThat(url.value()).isEqualTo(value);
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> PhotoUrl.of(null))
				.isInstanceOf(PhotoUrlRequiredException.class)
				.hasMessage("La URL de la foto no puede ser nula ni vacía");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> PhotoUrl.of("   "))
				.isInstanceOf(PhotoUrlRequiredException.class)
				.hasMessage("La URL de la foto no puede ser nula ni vacía");
		}

		@Test
		@DisplayName("rechaza URL mayor a 500 caracteres")
		void rejectsOverMaxLength() {
			String tooLong = "https://ejemplo.com/" + "a".repeat(MAX_LENGTH + 1);

			assertThatThrownBy(() -> PhotoUrl.of(tooLong))
				.isInstanceOf(InvalidPhotoUrlException.class)
				.hasMessage("La URL de la foto no puede superar " + MAX_LENGTH + " caracteres");
		}

		@Test
		@DisplayName("rechaza esquema inválido")
		void rejectsInvalidScheme() {
			assertThatThrownBy(() -> PhotoUrl.of("ftp://ejemplo.com/foto.jpg"))
				.isInstanceOf(InvalidPhotoUrlException.class)
				.hasMessage("La URL de la foto debe usar el esquema http o https");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("devuelve el valor de la URL")
		void returnsValue() {
			PhotoUrl url = PhotoUrl.of("https://ejemplo.com/foto.jpg");

			assertThat(url.toString()).isEqualTo("https://ejemplo.com/foto.jpg");
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos URLs iguales son iguales")
		void sameValueAreEqual() {
			PhotoUrl first = PhotoUrl.of("https://ejemplo.com/foto.jpg");
			PhotoUrl second = PhotoUrl.of("https://ejemplo.com/foto.jpg");

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("URLs distintas son diferentes")
		void differentValuesAreNotEqual() {
			PhotoUrl first = PhotoUrl.of("https://ejemplo.com/a.jpg");
			PhotoUrl second = PhotoUrl.of("https://ejemplo.com/b.jpg");

			assertThat(first).isNotEqualTo(second);
		}
	}
}

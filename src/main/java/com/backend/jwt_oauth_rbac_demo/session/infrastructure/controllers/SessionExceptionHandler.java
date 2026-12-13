package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialPersonMismatchException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.DomainException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidAccessTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidCredentialsException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidRefreshTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionAccessDeniedException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionInvalidExpirationException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionInvalidStateException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensAlreadyBoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensRequiredException;

/**
 * Traduce las excepciones del contexto Session a respuestas HTTP.
 *
 * Sin este manejador, cualquier excepción de dominio sale como 500 y el
 * cliente no puede distinguir credenciales inválidas de un conflicto de estado
 * o de un recurso inexistente.
 */
@RestControllerAdvice
public class SessionExceptionHandler {

	@ExceptionHandler({
		InvalidCredentialsException.class,
		InvalidAccessTokenException.class,
		InvalidRefreshTokenException.class
	})
	public ResponseEntity<ProblemDetail> handleUnauthorized(DomainException exception) {
		return problem(HttpStatus.UNAUTHORIZED, exception);
	}

	@ExceptionHandler(SessionAccessDeniedException.class)
	public ResponseEntity<ProblemDetail> handleForbidden(SessionAccessDeniedException exception) {
		return problem(HttpStatus.FORBIDDEN, exception);
	}

	@ExceptionHandler({
		PersonNotFoundException.class,
		CredentialNotFoundException.class,
		SessionNotFoundException.class
	})
	public ResponseEntity<ProblemDetail> handleNotFound(DomainException exception) {
		return problem(HttpStatus.NOT_FOUND, exception);
	}

	@ExceptionHandler({
		SessionNotActiveException.class,
		SessionTokensRequiredException.class,
		SessionTokensAlreadyBoundException.class,
		SessionInvalidStateException.class,
		SessionInvalidExpirationException.class,
		CredentialPersonMismatchException.class
	})
	public ResponseEntity<ProblemDetail> handleConflict(DomainException exception) {
		return problem(HttpStatus.CONFLICT, exception);
	}

	@ExceptionHandler(DomainException.class)
	public ResponseEntity<ProblemDetail> handleDomain(DomainException exception) {
		return problem(HttpStatus.BAD_REQUEST, exception);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ProblemDetail> handleIllegalArgument(IllegalArgumentException exception) {
		return problem(HttpStatus.BAD_REQUEST, exception);
	}

	private static ResponseEntity<ProblemDetail> problem(HttpStatus status, Exception exception) {
		ProblemDetail body = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
		return ResponseEntity.status(status).body(body);
	}
}

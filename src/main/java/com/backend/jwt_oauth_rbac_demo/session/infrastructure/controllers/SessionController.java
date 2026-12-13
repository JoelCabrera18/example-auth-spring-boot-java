package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionRevokeCommand;
import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionResult;
import com.backend.jwt_oauth_rbac_demo.session.application.session.SessionService;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

/**
 * Controlador REST de sesión.
 *
 * Expone consultas y revocación de sesión a través de HTTP, delegando en
 * {@link SessionService}. No depende del flujo de inicio de sesión.
 */
@RestController
@RequestMapping("/session")
public class SessionController {

	private final SessionService sessionService;

	public SessionController(SessionService sessionService) {
		this.sessionService = sessionService;
	}

	@GetMapping("/{sessionCode}")
	public ResponseEntity<SessionResult> findOne(
		@PathVariable String sessionCode,
		Authentication authentication
	) {
		SessionResult result = sessionService.findOne(
			new SessionCommand(Code.of(sessionCode), Code.of(authentication.getName()))
		);
		return ResponseEntity.ok(result);
	}

	@DeleteMapping("/{sessionCode}")
	public ResponseEntity<SessionResult> revoke(
		@PathVariable String sessionCode,
		@RequestBody SessionRevokeRequest request
	) {
		SessionResult result = sessionService.revoke(
			new SessionRevokeCommand(Code.of(sessionCode), new RefreshToken(request.refreshToken()))
		);
		return ResponseEntity.ok(result);
	}

	/**
	 * Cuerpo de la solicitud de revocación de sesión.
	 */
	public record SessionRevokeRequest(String refreshToken) {}
}

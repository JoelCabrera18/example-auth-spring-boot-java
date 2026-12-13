package com.backend.jwt_oauth_rbac_demo.session.infrastructure.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.jwt_oauth_rbac_demo.session.application.signin.SignInCommand;
import com.backend.jwt_oauth_rbac_demo.session.application.signin.SignInResult;
import com.backend.jwt_oauth_rbac_demo.session.application.signin.SignInService;

/**
 * Controlador REST de inicio de sesión.
 *
 * Expone el flujo de autenticación (email + contraseña) a través de HTTP,
 * delegando en {@link SignInService}.
 */
@RestController
@RequestMapping("/auth")
public class SignInController {

	private final SignInService signInService;

	public SignInController(SignInService signInService) {
		this.signInService = signInService;
	}

	@PostMapping("/signin")
	public ResponseEntity<SignInResult> signIn(@RequestBody SignInCommand command) {
		SignInResult result = signInService.execute(command);
		return ResponseEntity.ok(result);
	}
}

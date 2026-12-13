package com.backend.jwt_oauth_rbac_demo;

import org.springframework.boot.SpringApplication;

public class TestJwtOauthRbacDemoApplication {

	public static void main(String[] args) {
		SpringApplication.from(JwtOauthRbacDemoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

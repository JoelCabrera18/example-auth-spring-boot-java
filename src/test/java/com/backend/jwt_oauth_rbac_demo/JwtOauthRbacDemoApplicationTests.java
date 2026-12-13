package com.backend.jwt_oauth_rbac_demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=clave-secreta-de-prueba-que-es-bastante-larga-para-hmac-sha256")
class JwtOauthRbacDemoApplicationTests {

	@Test
	void contextLoads() {
	}

}

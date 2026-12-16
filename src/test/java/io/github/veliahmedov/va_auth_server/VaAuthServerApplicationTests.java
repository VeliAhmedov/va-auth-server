package io.github.veliahmedov.va_auth_server;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

import java.time.Duration;

@SpringBootTest
class VaAuthServerApplicationTests {

	@Autowired
	private RegisteredClientRepository clients;

	@Test
	void contextLoads() {
	}

	@Test
	void spaRefreshTokensRotateWithoutChangingDefaultLifetimes() {
		RegisteredClient spa = clients.findByClientId("demo-spa");

		Assertions.assertNotNull(spa);
		Assertions.assertFalse(spa.getTokenSettings().isReuseRefreshTokens());
		Assertions.assertEquals(Duration.ofMinutes(5), spa.getTokenSettings().getAccessTokenTimeToLive());
		Assertions.assertEquals(Duration.ofMinutes(60), spa.getTokenSettings().getRefreshTokenTimeToLive());
	}

}

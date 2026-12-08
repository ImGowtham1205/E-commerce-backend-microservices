package com.example.authservice.config;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com.example.authservice.configuration.OidcConfig;

@TestConfiguration
public class TestOidcConfig {
	
	@Bean
	OidcConfig oidcConfig() {
		OidcConfig oidcConfig = mock(OidcConfig.class);
		@SuppressWarnings("unchecked")
		OAuth2UserService<OidcUserRequest, OidcUser> service = mock(OAuth2UserService.class);
		when(oidcConfig.oidcUserService()).thenReturn(service);
		return oidcConfig;
	}
	
}

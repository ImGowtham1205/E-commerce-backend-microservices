package com.example.authservice.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com.example.authservice.oauth.ProcessOAuth2UsersService;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class OidcConfig {
	
	private final ProcessOAuth2UsersService OAuth2UserService;
	
	@Bean
    public OAuth2UserService<OidcUserRequest, OidcUser> oidcUserService() {

        OidcUserService delegate = new OidcUserService();

        return userRequest -> {

            OidcUser oidcUser = delegate.loadUser(userRequest);

            String email = oidcUser.getEmail();
            String name = oidcUser.getFullName();
            String provider = userRequest.getClientRegistration().getRegistrationId().toUpperCase();
            String providerid = oidcUser.getSubject();
            
            OAuth2UserService.processOAuthUsers(email, name, provider, providerid);
            
            return oidcUser;
        };
    } 
	
}

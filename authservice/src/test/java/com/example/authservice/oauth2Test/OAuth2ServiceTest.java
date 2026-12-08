package com.example.authservice.oauth2Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;

import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.ProcessOAuth2UsersService;

@ExtendWith(MockitoExtension.class)
class OAuth2ServiceTest {
	
	@Mock private ProcessOAuth2UsersService processService;
	@Mock private OAuth2User OAuth2User;
	@Spy @InjectMocks OAuth2Service service;
	
	@Test
	void oauth2LoadUserTest() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class, RETURNS_DEEP_STUBS);
		
        doReturn(OAuth2User).when(service).fetchUser(request);
		when(request.getClientRegistration().getRegistrationId()).thenReturn("provider");
		when(OAuth2User.getAttribute("email")).thenReturn("dummy@gmail.com");
		when(OAuth2User.getAttribute("name")).thenReturn("Test");
		when(OAuth2User.getName()).thenReturn("ProviderID");
		doNothing().when(processService).processOAuthUsers(anyString(), anyString(), anyString(), anyString());
		
		var result = service.loadUser(request);
		assertSame(OAuth2User, result);
		verify(processService, times(1)).processOAuthUsers(anyString(), anyString(), anyString(), anyString());
	}

}

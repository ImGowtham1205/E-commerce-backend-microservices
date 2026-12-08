package com.example.authservice.oauth2Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.authservice.dto.UserRequest;
import com.example.authservice.model.AdminOAuthProviders;
import com.example.authservice.model.Admins;
import com.example.authservice.model.OAuthProviders;
import com.example.authservice.model.Users;
import com.example.authservice.oauth.ProcessOAuth2UsersService;
import com.example.authservice.repository.AdminOAuthProvidersRepo;
import com.example.authservice.repository.OAuthProvidersRepo;
import com.example.authservice.service.MailService;
import com.example.authservice.service.UsersService;

@ExtendWith(MockitoExtension.class)
class ProcessOAuth2UsersServiceTest {
	
	 @Mock private UsersService userService;
	 @Mock private OAuthProvidersRepo OAuthRepo;
	 @Mock private MailService mailService;
	 @Mock private AdminOAuthProvidersRepo adminOAuthProviderRepo;
	 @InjectMocks private ProcessOAuth2UsersService processService;
	 
	 private String email;
	 private String provider;
	 private String providerId;
	 private String name;
	 private Users savedUser;
	 private OAuthProviders OAuthProvider;
	 private Admins savedAdmin;
	 private AdminOAuthProviders adminOAuthProvider;
	 
	 @BeforeEach
	 void setUp() {
		 email = "dummy@gmail.com";
		 provider = "provider";
		 providerId = "providerID";
		 name = "Test";
		 
		 savedUser = new Users();
		 savedUser.setEmail(email);
		 savedUser.setName(name);
		 savedUser.setId(1L);
		 
		 OAuthProvider = new OAuthProviders();
		 OAuthProvider.setProvider(provider);
		 OAuthProvider.setProviderid(providerId);
		 
		 savedAdmin = new Admins();
		 savedAdmin.setEmail(email);
		 savedAdmin.setAdminName(name);
		 savedAdmin.setId(1L);
		 
		 adminOAuthProvider = new AdminOAuthProviders();
		 OAuthProvider.setProvider(provider);
		 OAuthProvider.setProviderid(providerId);		 
	 }
	 
	@Test
	void newUserCreatedByOAuth2LoginTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		when(userService.getAdminEntity(anyString())).thenReturn(null);
		when(userService.saveUser(any(Users.class))).thenReturn(savedUser);
		when(OAuthRepo.save(any(OAuthProviders.class))).thenReturn(OAuthProvider);
		doNothing().when(mailService).accountCreationMail(any(UserRequest.class));
		
		processService.processOAuthUsers(email, name, provider, providerId);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(userService, times(1)).saveUser(any(Users.class));
		verify(OAuthRepo, times(1)).save(any(OAuthProviders.class));
		verify(mailService, times(1)).accountCreationMail(any(UserRequest.class));
	}
	
	@Test
	void existingUserOAuth2LoginByExistingProviderTest() {
		when(userService.getUserEntity(anyString())).thenReturn(savedUser);
		when(userService.getAdminEntity(anyString())).thenReturn(null);
		when(userService.saveUser(any(Users.class))).thenReturn(savedUser);
		when(OAuthRepo.findByProviderAndProviderid(anyString(), anyString())).thenReturn(OAuthProvider);
		
		processService.processOAuthUsers(email, name, provider, providerId);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(userService, times(1)).saveUser(any(Users.class));
		verify(OAuthRepo, times(1)).findByProviderAndProviderid(anyString(), anyString());
	}
	
	@Test
	void existingUserOAuth2LoginByNewExistingProviderTest() {
		when(userService.getUserEntity(anyString())).thenReturn(savedUser);
		when(userService.getAdminEntity(anyString())).thenReturn(null);
		when(userService.saveUser(any(Users.class))).thenReturn(savedUser);
		when(OAuthRepo.findByProviderAndProviderid(anyString(), anyString())).thenReturn(null);
		when(OAuthRepo.save(any(OAuthProviders.class))).thenReturn(OAuthProvider);
		
		processService.processOAuthUsers(email, name, provider, providerId);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(userService, times(1)).saveUser(any(Users.class));
		verify(OAuthRepo, times(1)).findByProviderAndProviderid(anyString(), anyString());
		verify(OAuthRepo, times(1)).save(any(OAuthProviders.class));
	}
	
	@Test
	void existingAdminOAuth2LoginByExistingProviderTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		when(userService.getAdminEntity(anyString())).thenReturn(savedAdmin);
		when(userService.saveAdmin(any(Admins.class))).thenReturn(savedAdmin);
		when(adminOAuthProviderRepo.findByProviderAndProviderid(anyString(), anyString())).thenReturn(adminOAuthProvider);
		
		processService.processOAuthUsers(email, name, provider, providerId);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(userService, times(1)).saveAdmin(any(Admins.class));
		verify(adminOAuthProviderRepo, times(1)).findByProviderAndProviderid(anyString(), anyString());
	}
	
	@Test
	void existingAdminOAuth2LoginByNewExistingProviderTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		when(userService.getAdminEntity(anyString())).thenReturn(savedAdmin);
		when(userService.saveAdmin(any(Admins.class))).thenReturn(savedAdmin);
		when(adminOAuthProviderRepo.findByProviderAndProviderid(anyString(), anyString())).thenReturn(null);
		when(adminOAuthProviderRepo.save(any(AdminOAuthProviders.class))).thenReturn(adminOAuthProvider);
		
		processService.processOAuthUsers(email, name, provider, providerId);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(userService, times(1)).saveAdmin(any(Admins.class));
		verify(adminOAuthProviderRepo, times(1)).findByProviderAndProviderid(anyString(), anyString());
		verify(adminOAuthProviderRepo, times(1)).findByProviderAndProviderid(anyString(), anyString());
	}
	
}

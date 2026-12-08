package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.authservice.model.AdminPasswordResetOtp;
import com.example.authservice.model.Admins;
import com.example.authservice.model.PasswordResetOtp;
import com.example.authservice.model.Users;
import com.example.authservice.repository.AdminPasswordResetOtpRepo;
import com.example.authservice.repository.PasswordResetOtpRepo;
import com.example.authservice.service.PasswordOtpService;

@ExtendWith(MockitoExtension.class)
class PasswordOtpServiceTest {
	
	@Mock private PasswordResetOtpRepo passwordResetRepo;
    @Mock private AdminPasswordResetOtpRepo adminPasswordResetRepo;
    @InjectMocks private PasswordOtpService passwordOtpService;
	
    private PasswordResetOtp pro;
    private AdminPasswordResetOtp apro;
    private String otp;
    private Users user;
    private Admins admin;
    
	@BeforeEach
	void init() {
		otp = "698745";
		
		pro = new PasswordResetOtp();
		pro.setOtp(otp);
		pro.setStatus("unused");
		
		apro = new AdminPasswordResetOtp();
		apro.setOtp(otp);
		apro.setStatus("unused");
		
		user = new Users();
	    user.setEmail("dummy@gmail.com");
	    admin = new Admins();
	    admin.setEmail("dummy@gmail.com");
	}
	
	@Test
	void findByUserOtpTest() {
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(pro);
		PasswordResetOtp result = passwordOtpService.findByUserOtp(otp);
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
		assertEquals(result.getOtp(), otp);
	}
	
	@Test
	void findByUserOtpGetNullTest() {
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(null);
		PasswordResetOtp result = passwordOtpService.findByUserOtp(otp);
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
		assertNull(result);
	}
	
	@Test
	void findByAdminOtpTest() {
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(apro);
		AdminPasswordResetOtp result = passwordOtpService.findAdminByOtp(otp);
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
		assertEquals(result.getOtp(), otp);
	}
	
	@Test
	void findByAdminOtpGetNullTest() {
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(null);
		AdminPasswordResetOtp result = passwordOtpService.findAdminByOtp(otp);
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
		assertNull(result);
	}
	
	@Test
	void saveUserPasswordOtpTest() {
		when(passwordResetRepo.save(any(PasswordResetOtp.class))).thenReturn(pro);
		passwordOtpService.savePasswordOtp(pro);
		verify(passwordResetRepo, times(1)).save(any(PasswordResetOtp.class));
	}
	
	@Test
	void saveAdminPasswordOtpTest() {
		when(adminPasswordResetRepo.save(any(AdminPasswordResetOtp.class))).thenReturn(apro);
		passwordOtpService.saveAdminPasswordOtp(apro);
		verify(adminPasswordResetRepo, times(1)).save(any(AdminPasswordResetOtp.class));
	}
	
	@Test
	void findByUserTest() {
		when(passwordResetRepo.findByUser(any(Users.class))).thenReturn(pro);
		passwordOtpService.getUser(user);
		verify(passwordResetRepo, times(1)).findByUser(any(Users.class));
	}
	
	@Test
	void findByUserNullTest() {
		when(passwordResetRepo.findByUser(any(Users.class))).thenReturn(null);
		var result = passwordOtpService.getUser(user);
		verify(passwordResetRepo, times(1)).findByUser(any(Users.class));
		assertNull(result);
	}
	
	@Test
	void findByAdminTest() {
		when(adminPasswordResetRepo.findByAdmin(any(Admins.class))).thenReturn(apro);
		passwordOtpService.getAdmin(admin);
		verify(adminPasswordResetRepo, times(1)).findByAdmin(any(Admins.class));
	}
	
	@Test
	void findByAdminNullTest() {
		when(adminPasswordResetRepo.findByAdmin(any(Admins.class))).thenReturn(null);
		var result = passwordOtpService.getAdmin(admin);
		verify(adminPasswordResetRepo, times(1)).findByAdmin(any(Admins.class));
		assertNull(result);
	}
	
	@Test
	void checkUserOtpSuccessTest() {
		pro.setExpiryTime(LocalDateTime.now().plusMinutes(15));
		pro.setUser(user);
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(pro);
		assertEquals(pro, passwordOtpService.checkOtp(otp));
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void checkUserOtpNotFoundTest() {
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(null);
		var result = passwordOtpService.checkOtp(otp);
		assertNull(result);
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void userOtpExpiredTest() {
		pro.setUser(user);
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(pro);
		pro.setExpiryTime(LocalDateTime.now().minusMinutes(5));
		var result = passwordOtpService.checkOtp(otp);
		assertNull(result);
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void userOtpUsedTest() {
		pro.setUser(user);
		pro.setStatus("used");
		pro.setExpiryTime(LocalDateTime.now().plusMinutes(15));
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(pro);
		var result = passwordOtpService.checkOtp(otp);
		assertNull(result);
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void userOtpMisMatchTest() {
		pro.setUser(user);
		pro.setOtp("888888");
		pro.setStatus("unused");
		pro.setExpiryTime(LocalDateTime.now().plusMinutes(15));
		when(passwordResetRepo.findByOtp(anyString())).thenReturn(pro);
		var result = passwordOtpService.checkOtp(otp);
		assertNull(result);
		verify(passwordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void checkAdminOtpSuccessTest() {
		apro.setExpiryTime(LocalDateTime.now().plusMinutes(15));
		apro.setAdmin(admin);
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(apro);
		assertEquals(apro, passwordOtpService.checkAdminOtp(otp));
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void checkAdminOtpNotFoundTest() {
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(null);
		var result = passwordOtpService.checkAdminOtp(otp);
		assertNull(result);
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void adminOtpExpiredTest() {
		apro.setAdmin(admin);
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(apro);
		apro.setExpiryTime(LocalDateTime.now().minusMinutes(5));
		var result = passwordOtpService.checkAdminOtp(otp);
		assertNull(result);
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void adminOtpUsedTest() {
		apro.setAdmin(admin);
		apro.setStatus("used");
		apro.setExpiryTime(LocalDateTime.now().plusMinutes(15));
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(apro);
		var result = passwordOtpService.checkAdminOtp(otp);
		assertNull(result);
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
	}
	
	@Test
	void adminOtpMisMatchTest() {
		apro.setAdmin(admin);
		apro.setOtp("888888");
		apro.setStatus("unused");
		apro.setExpiryTime(LocalDateTime.now().plusMinutes(15));
		when(adminPasswordResetRepo.findByOtp(anyString())).thenReturn(apro);
		var result = passwordOtpService.checkAdminOtp(otp);
		assertNull(result);
		verify(adminPasswordResetRepo, times(1)).findByOtp(anyString());
	}
	
}

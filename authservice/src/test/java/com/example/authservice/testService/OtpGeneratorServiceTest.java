package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.SecureRandom;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.authservice.service.OtpGeneratorService;

@ExtendWith(MockitoExtension.class)
class OtpGeneratorServiceTest {
	
	@Mock private SecureRandom secureRandom;
	@InjectMocks private OtpGeneratorService otpService;
	
	@Test
	void generateOtpMatchTest() {
		when(secureRandom.nextInt(1000000)).thenReturn(365412);
		String otp = otpService.generateOtp();
		assertEquals(otp, "365412");
		verify(secureRandom, times(1)).nextInt(1000000);
	}
	
	@Test
	void generateOtpMisMatchTest() {
		when(secureRandom.nextInt(1000000)).thenReturn(365412);
		String otp = otpService.generateOtp();
		assertNotEquals(otp, "36541");
		verify(secureRandom, times(1)).nextInt(1000000);
	}
	
}

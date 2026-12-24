package com.example.MailService.EventListener;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.MailService.dto.AdminForgotPasswordRequest;
import com.example.MailService.dto.AdminRequest;
import com.example.MailService.dto.OrderRequest;
import com.example.MailService.dto.PaymentVerificationFailedRequest;
import com.example.MailService.dto.UserForgotPasswordRequest;
import com.example.MailService.dto.UserRequest;
import com.example.MailService.service.MailService;

@SpringBootTest(properties = { "spring.kafka.bootstrap-servers = ${spring.embedded.kafka.brokers}",
		"spring.kafka.consumer.auto-offset-reset = earliest",
		"spring.kafka.producer.value-serializer = org.springframework.kafka.support.serializer.JacksonJsonSerializer",
		"spring.kafka.consumer.properties.spring.json.type.mapping = userForgotPasswordRequest:com.example.MailService.dto.UserForgotPasswordRequest,UserRequest:com.example.MailService.dto.UserRequest,AdminRequest:com.example.MailService.dto.AdminRequest,AdminForgotPasswordRequest:com.example.MailService.dto.AdminForgotPasswordRequest,orderRequest:com.example.MailService.dto.OrderRequest,PaymentVerificationFailedRequest:com.example.MailService.dto.PaymentVerificationFailedRequest",
		"eureka.client.enabled = false",
		"app.kafka.replicas = 1" })

@EmbeddedKafka(partitions = 3, topics = { "user.created", "user.forgot-password", "user.deleted", "admin.deleted",
		"admin.created", "admin.forgot-password", "order.created", "order.cancelled", "payment.verification-failed" })
class MailEventKafkaListenerTest {

	@MockitoBean private MailService mailService;
	@Autowired KafkaTemplate<Long, Object> kafkaTemplate;

	@Test
	void consumesUserCreatedEvent() {
		UserRequest req = new UserRequest();
		req.setEmail("test@gmail.com");
		req.setName("Test");
		kafkaTemplate.send("user.created", req);
		verify(mailService, timeout(10000)).accountCreationMail(req);
	}
	
	@Test
	void consumesUserForgotPasswordEvent() {
		UserRequest user = new UserRequest();
		user.setEmail("test@gmail.com");
		user.setName("Test");
		
		UserForgotPasswordRequest req = new UserForgotPasswordRequest();
		req.setUser(user);
		req.setOtp("654125");
		
		kafkaTemplate.send("user.forgot-password", req);
		verify(mailService, timeout(10000)).forgotPasswordMail(user, "654125");
	}
	
	
	@Test
	void consumesUserDeletedEvent() {
		UserRequest user = new UserRequest();
		user.setEmail("test@gmail.com");
		user.setName("Test");
		
		kafkaTemplate.send("user.deleted", user);
		verify(mailService, timeout(10000)).userAccountDeletionMail(user);
	}
	
	@Test
	void consumesAdminDeletedEvent() {
		AdminRequest req = new AdminRequest();
		req.setEmail("test@gmail.com");
		req.setName("Test");
		
		kafkaTemplate.send("admin.deleted", req);
		verify(mailService, timeout(10000)).adminAccountDeletionMail(req);
	}
	
	@Test
	void consumesAdminCreatedEvent() {
		AdminRequest req = new AdminRequest();
		req.setEmail("test@gmail.com");
		req.setName("Test");
		
		kafkaTemplate.send("admin.created", req);
		verify(mailService, timeout(10000)).adminAccountCreationMail(req);
	}
	
	@Test
	void consumesAdminForgotPasswordEvent() {
		AdminRequest admin = new AdminRequest();
		admin.setEmail("test@gmail.com");
		admin.setName("Test");
		
		AdminForgotPasswordRequest req = new AdminForgotPasswordRequest();
		req.setAdmin(admin);
		req.setOtp("654125");
		
		kafkaTemplate.send("admin.forgot-password", req);
		verify(mailService, timeout(10000)).forgotPasswordMail(admin, "654125");
	}
	
	@Test
	void consumeOrderCreatedEvent() {
		OrderRequest request = 
				new OrderRequest("test@gmail.com", "Test", 0L, LocalDate.now(), 100L, "Test address", "Test product");
		
		kafkaTemplate.send("order.created", request);
		verify(mailService, timeout(10000)).orderConfirmationMail(request);
	}
	
	@Test
	void consumeOrderCancelledEvent() {
		OrderRequest request = 
				new OrderRequest("test@gmail.com", "Test", 0L, LocalDate.now(), 100L, "Test address", "Test product");
		
		kafkaTemplate.send("order.cancelled", request);
		verify(mailService, timeout(10000)).orderCancellationMail(request);
	}
	
	@Test
	void consumepaymentVerificationFailedEvent() {
		PaymentVerificationFailedRequest request = 
				new PaymentVerificationFailedRequest(0L, "test@gmail.com", "Test", "RazorPayOrderId", "RazorPayPaymentId", 0L);
		
		kafkaTemplate.send("payment.verification-failed", request);
		verify(mailService, timeout(10000)).paymentVerificationFailedMail(request);
	}
	
}

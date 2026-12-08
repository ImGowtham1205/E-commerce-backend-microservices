package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import com.example.authservice.dto.AdminForgotPasswordRequest;
import com.example.authservice.dto.AdminRequest;
import com.example.authservice.dto.UserForgotPasswordRequest;
import com.example.authservice.dto.UserRequest;
import com.example.authservice.service.MailService;

@ExtendWith(MockitoExtension.class)
class MailServiceTest {
	
	@Mock private KafkaTemplate<Long, Object> kafkaTemplate;
	@InjectMocks private MailService mailService;
	
	private UserRequest user;
	private AdminRequest admin;
	
	@BeforeEach
	void setUp() {
		user = new UserRequest();
		user.setId(1L);
		user.setEmail("dummy@gmail.com");
		
		admin = new AdminRequest();
		admin.setId(1L);
		admin.setEmail("dummy@gmail.com");
	}
	
	@Test
	void userCreatedEventFailedToSentToBrokerTest() {
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("user.created"), anyLong(), any(UserRequest.class))).thenReturn(future);
		assertDoesNotThrow(() -> mailService.accountCreationMail(user));
	}
	
	@Test
	void userCreatedEventSentToBrokerSuccessTest() {
		var metaData = new RecordMetadata(new TopicPartition("user.created", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("User.created", 1L, user), metaData);
		when(kafkaTemplate.send(eq("user.created"), anyLong(), any(UserRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> mailService.accountCreationMail(user));
	}
	
	@Test
	void adminCreatedEventFailedToSentToBrokerTest() {
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("admin.created"), anyLong(), any(AdminRequest.class))).thenReturn(future);
		assertDoesNotThrow(() -> mailService.accountCreationMail(admin));
	}
	
	@Test
	void adminCreatedEventSentToBrokerSuccessTest() {
		var metaData = new RecordMetadata(new TopicPartition("admin.created", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("admin.created", 1L, admin), metaData);
		when(kafkaTemplate.send(eq("admin.created"), anyLong(), any(AdminRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> mailService.accountCreationMail(admin));
	}
	
	@Test
	void userDeletedEventFailedToSentToBrokerTest() {
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("user.deleted"), anyLong(), any(UserRequest.class))).thenReturn(future);
		assertDoesNotThrow(() -> mailService.userAccountDeletionMail(user));
	}
	
	@Test
	void userDeletedEventSentToBrokerSuccessTest() {
		var metaData = new RecordMetadata(new TopicPartition("user.deleted", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("User.created", 1L, user), metaData);
		when(kafkaTemplate.send(eq("user.deleted"), anyLong(), any(UserRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> mailService.userAccountDeletionMail(user));
	}
	
	@Test
	void adminDeletedEventFailedToSentToBrokerTest() {
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("admin.deleted"), anyLong(), any(AdminRequest.class))).thenReturn(future);
		assertDoesNotThrow(() -> mailService.adminAccountDeletionMail(admin));
	}
	
	@Test
	void adminDeletedEventSentToBrokerSuccessTest() {
		var metaData = new RecordMetadata(new TopicPartition("admin.created", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("admin.deleted", 1L, admin), metaData);
		when(kafkaTemplate.send(eq("admin.deleted"), anyLong(), any(AdminRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> mailService.adminAccountDeletionMail(admin));
	}
	
	@Test
	void userForgotPasswordEventFailedToSentToBrokerTest() {
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("user.forgot-password"),anyLong(), any(UserForgotPasswordRequest.class)))
			.thenReturn(future);
		assertDoesNotThrow(() -> mailService.forgotPasswordMail(user, "666666"));
	}
	
	@Test
	void userForgotPasswordSentToBrokerSuccessTest() {
		var metaData = new RecordMetadata(new TopicPartition("user.forgot-password", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("user.forgot-password", 1L, user), metaData);
		when(kafkaTemplate.send(eq("user.forgot-password"), anyLong(), any(UserForgotPasswordRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> mailService.forgotPasswordMail(user, "666666"));
	}
	
	@Test
	void adminForgotPasswordEventFailedToSentToBrokerTest() {
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("admin.forgot-password"), anyLong(), any(AdminForgotPasswordRequest.class)))
			.thenReturn(future);
		assertDoesNotThrow(() -> mailService.forgotPasswordMail(admin, "654565"));
	}
	
	@Test
	void adminForgotPasswordSentToBrokerSuccessTest() {
		var metaData = new RecordMetadata(new TopicPartition("admin.forgot-password", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("admin.forgot-password", 1L, admin), metaData);
		when(kafkaTemplate.send(eq("admin.forgot-password"), anyLong(), any(AdminForgotPasswordRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> mailService.forgotPasswordMail(admin, "64122"));
	}
	
}

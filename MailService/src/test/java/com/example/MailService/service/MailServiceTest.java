package com.example.MailService.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.example.MailService.dto.AdminRequest;
import com.example.MailService.dto.OrderRequest;
import com.example.MailService.dto.PaymentVerificationFailedRequest;
import com.example.MailService.dto.UserRequest;

@ExtendWith(MockitoExtension.class)
class MailServiceTest {

    @Mock private JavaMailSender mailSender;
    @InjectMocks private MailService mailService;

    private SimpleMailMessage captureSentMessage() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return captor.getValue();
    }

    @Test
    void accountCreationMail_sendsExpectedEmail() {
        UserRequest user = new UserRequest(1L, "alice@example.com", "Alice");

        mailService.accountCreationMail(user);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "alice@example.com" }, msg.getTo());
        assertEquals("Welcome to AzCart – Your Account Has Been Created Successfully 🎉", msg.getSubject());
        assertTrue(msg.getText().contains("Dear Alice,"));
    }

    @Test
    void forgotPasswordMail_forUser_includesOtp() {
        UserRequest user = new UserRequest(1L, "alice@example.com", "Alice");

        mailService.forgotPasswordMail(user, "123456");

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "alice@example.com" }, msg.getTo());
        assertEquals("AZCART – Reset Your Password", msg.getSubject());
        assertTrue(msg.getText().contains("123456"));
    }

    @Test
    void forgotPasswordMail_forAdmin_includesOtp() {
        AdminRequest admin = new AdminRequest(2L, "admin@example.com", "Bob");

        mailService.forgotPasswordMail(admin, "654321");

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "admin@example.com" }, msg.getTo());
        assertTrue(msg.getText().contains("654321"));
    }

    @Test
    void userAccountDeletionMail_sendsExpectedEmail() {
        UserRequest user = new UserRequest(1L, "alice@example.com", "Alice");

        mailService.userAccountDeletionMail(user);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "alice@example.com" }, msg.getTo());
        assertEquals("Confirmation of Account Deletion", msg.getSubject());
        assertTrue(msg.getText().contains("Alice"));
    }

    @Test
    void adminAccountDeletionMail_sendsExpectedEmail() {
        AdminRequest admin = new AdminRequest(2L, "admin@example.com", "Bob");

        mailService.adminAccountDeletionMail(admin);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "admin@example.com" }, msg.getTo());
        assertEquals("Admin Account Deletion Notification", msg.getSubject());
        assertTrue(msg.getText().contains("Bob"));
    }

    @Test
    void adminAccountCreationMail_sendsExpectedEmail() {
        AdminRequest admin = new AdminRequest(2L, "admin@example.com", "Bob");

        mailService.adminAccountCreationMail(admin);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "admin@example.com" }, msg.getTo());
        assertEquals("Welcome to AzCart Admin Panel – Account Created Successfully 🎉", msg.getSubject());
        assertTrue(msg.getText().contains("Bob"));
    }

    @Test
    void orderConfirmationMail_sendsOrderDetails() {
        OrderRequest order = new OrderRequest(
                "alice@example.com", "Alice", 101L, LocalDate.of(2026, 12, 24), 499L, "123 Main St", "Keyboard");

        mailService.orderConfirmationMail(order);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "alice@example.com" }, msg.getTo());
        assertTrue(msg.getText().contains("101"));
        assertTrue(msg.getText().contains("Keyboard"));
        assertTrue(msg.getText().contains("499"));
    }

    @Test
    void orderCancellationMail_sendsCancellationDetails() {
        OrderRequest order = new OrderRequest(
                "alice@example.com", "Alice", 101L, LocalDate.of(2026, 12, 24), 499L, "123 Main St", "Keyboard");

        mailService.orderCancellationMail(order);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "alice@example.com" }, msg.getTo());
        assertTrue(msg.getSubject().contains("Order Cancelled"));
        assertTrue(msg.getText().contains("101"));
    }

    @Test
    void paymentVerificationFailedMail_sendsPaymentDetails() {
        PaymentVerificationFailedRequest req = new PaymentVerificationFailedRequest(
                1L, "alice@example.com", "Alice", "order_xyz", "pay_abc", 499.0);

        mailService.paymentVerificationFailedMail(req);

        SimpleMailMessage msg = captureSentMessage();
        assertArrayEquals(new String[] { "alice@example.com" }, msg.getTo());
        assertTrue(msg.getText().contains("order_xyz"));
        assertTrue(msg.getText().contains("pay_abc"));
    }
}

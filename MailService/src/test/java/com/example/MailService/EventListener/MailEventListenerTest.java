package com.example.MailService.EventListener;

import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.MailService.dto.AdminForgotPasswordRequest;
import com.example.MailService.dto.AdminRequest;
import com.example.MailService.dto.OrderRequest;
import com.example.MailService.dto.PaymentVerificationFailedRequest;
import com.example.MailService.dto.UserForgotPasswordRequest;
import com.example.MailService.dto.UserRequest;
import com.example.MailService.service.MailService;

@ExtendWith(MockitoExtension.class)
class MailEventListenerTest {

    @Mock private MailService mailService;
    @InjectMocks private MailEventListener listener;

    @Test
    void sendUserCreationMail_delegatesToService() {
        UserRequest user = new UserRequest(1L, "alice@example.com", "Alice");
        listener.sendUserCreationMail(user);
        verify(mailService).accountCreationMail(user);
    }

    @Test
    void sendForgotPasswordMailForUser_delegatesToService() {
        UserRequest user = new UserRequest(1L, "alice@example.com", "Alice");
        UserForgotPasswordRequest req = new UserForgotPasswordRequest(user, "123456");
        listener.sendForgotPasswordMailForUser(req);
        verify(mailService).forgotPasswordMail(user, "123456");
    }

    @Test
    void userAccountDeletionMail_delegatesToService() {
        UserRequest user = new UserRequest(1L, "alice@example.com", "Alice");
        listener.userAccountDeletionMail(user);
        verify(mailService).userAccountDeletionMail(user);
    }

    @Test
    void adminAccountDeletionMail_delegatesToService() {
        AdminRequest admin = new AdminRequest(2L, "admin@example.com", "Bob");
        listener.adminAccountDeletionMail(admin);
        verify(mailService).adminAccountDeletionMail(admin);
    }

    @Test
    void sendAdminCreationMail_delegatesToService() {
        AdminRequest admin = new AdminRequest(2L, "admin@example.com", "Bob");
        listener.sendAdminCreationMail(admin);
        verify(mailService).adminAccountCreationMail(admin);
    }

    @Test
    void sendForgotPasswordMailForAdmin_delegatesToService() {
        AdminRequest admin = new AdminRequest(2L, "admin@example.com", "Bob");
        AdminForgotPasswordRequest req = new AdminForgotPasswordRequest("654321", admin);
        listener.sendForgotPasswordMailForAdmin(req);
        verify(mailService).forgotPasswordMail(admin, "654321");
    }

    @Test
    void orderConfirmationMail_delegatesToService() {
        OrderRequest order = new OrderRequest(
                "alice@example.com", "Alice", 101L, LocalDate.of(2026, 12, 24), 499L, "123 Main St", "Keyboard");
        listener.orderConfirmationMail(order);
        verify(mailService).orderConfirmationMail(order);
    }

    @Test
    void orderCancellationMail_delegatesToService() {
        OrderRequest order = new OrderRequest(
                "alice@example.com", "Alice", 101L, LocalDate.of(2026, 12, 24), 499L, "123 Main St", "Keyboard");
        listener.orderCancellationMail(order);
        verify(mailService).orderCancellationMail(order);
    }

    @Test
    void paymentVerificationFailMail_delegatesToService() {
        PaymentVerificationFailedRequest req = new PaymentVerificationFailedRequest(
                1L, "alice@example.com", "Alice", "order_xyz", "pay_abc", 499.0);
        listener.paymentVerificationFailMail(req);
        verify(mailService).paymentVerificationFailedMail(req);
    }
}

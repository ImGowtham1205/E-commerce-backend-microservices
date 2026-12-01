package com.example.authservice.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class AccountDeletedEventListener {
	
	private final MailService mailService;
	
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onUserDeleted(AccountEvents.UserDeleted event) {
		mailService.userAccountDeletionMail(event.user());
	}
	
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onAdminDeleted(AccountEvents.AdminDeleted event) {
		mailService.adminAccountDeletionMail(event.admin());
	}
	
}

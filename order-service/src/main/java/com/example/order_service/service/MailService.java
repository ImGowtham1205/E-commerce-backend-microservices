package com.example.order_service.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.PaymentVerificationFailedRequest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class MailService {
	
	private final KafkaTemplate<Long, Object> kafkaTemplate;
	
	public void orderConfirmationMail(OrderRequest orderRequest) {
		kafkaTemplate.send("order.created", orderRequest.getOrderId(), orderRequest)
			.whenComplete((result,ex) -> {
				if(ex != null)
					log.error("Failed To Send Order Created Event For Email : " + orderRequest.getEmail()
						+ " To MailService : " + ex.getMessage());
				else
					log.info("Order Created Event is Acutally Delivered For Email : " 
							+orderRequest.getEmail() + " To MailService Partition : " + result.getRecordMetadata().partition());
		});
		
	}
	
	public void orderCancellationMail(OrderRequest orderRequest) {
		kafkaTemplate.send("order.cancelled",orderRequest.getOrderId(),orderRequest)
			.whenComplete((result,ex) -> {
				if(ex != null)
					log.error("Failed To Send Order Cancelled Event For Email : "+orderRequest.getEmail()
						+" To MailService : " + ex.getMessage());
				else
					log.info("Order Cancelled Event is Acutally Delivered For Email : "+orderRequest.getEmail()
							+" To MailService Partition : " + result.getRecordMetadata().partition());
		});
		
	}
	
	public void paymentVerificationFailedMail(PaymentVerificationFailedRequest paymentVerificationFailedRequest) {
		kafkaTemplate.send("payment.verification-failed", paymentVerificationFailedRequest.getUserId(), 
				paymentVerificationFailedRequest) .whenComplete((result,ex) -> {
					if(ex != null)
						log.error("Failed To Send Payment Verification Failed Event For Email : " + paymentVerificationFailedRequest.getEmail()
							+ " To MailService : " + ex.getMessage());
					else
						log.info("Payment Verification Failed Event is Acutally Delivered For Email : " 
								+ paymentVerificationFailedRequest.getEmail() + " To MailService Partition : " + 
									result.getRecordMetadata().partition());
				});
	}
	
}
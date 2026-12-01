package com.example.order_service.service;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.PaymentVerificationFailedRequest;
import com.example.order_service.dto.Products;
import com.example.order_service.dto.UpdateStockRequest;
import com.example.order_service.dto.UserCache;
import com.example.order_service.jwt.JwtService;
import com.example.order_service.model.Orders;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

	private final OrderService orderService;
	private final ProductMicroServiceCall productService;
	private final RazorpayClient client;
	private final MailService mailService;
	private final JwtService jwtService;
	
	@Value("${razorpay.client.secret}")
	private String clientSecret;
	
	public Map<String, String> createOrder(long productId, String email, long userId) throws RazorpayException {

		try {
			
			log.info("Creating Razorpay order for product: {} by user: {}", productId, email);
			
			Products product = productService.fetchProductById(productId);
			if(product == null) {
				product = productService.fetchProductByIdFromRedis(productId);
				if(product == null)
					return Map.of("Message","Unable to initialize payment processing.Try again later..");
			}
				
			JSONObject obj = new JSONObject();
			obj.put("amount", Math.round(product.getPrice() * 100));
			obj.put("currency", "INR");
			obj.put("receipt", "rcpt_" + userId + "_" + System.currentTimeMillis());

			Order order = client.orders.create(obj);
			String razorpayOrderId = order.get("id");
			log.info("Created Razorpay order: {} for user: {}", razorpayOrderId, email);
			
			log.info("Request sent to service layer to create order object for product with ID: {} by user: {}", 
					productId, email);
			Orders userOrder = orderService.buildOrder(productId, userId, "RAZORPAY", "UNDER_VERIFICATION", razorpayOrderId);
			orderService.InitiliseRazorPayOrder(userOrder, email);
			
			Map<String, String> response = new HashMap<>();
			response.put("id", razorpayOrderId);
			response.put("amount", order.get("amount").toString());
			
			log.info("Returning Razorpay order details for user: {}", email);
			return response;
		}catch (RazorpayException e) {
			log.error("Error occurred while creating Razorpay order for user: {}. Error: {}", email, e.getMessage());
			throw e;
		}
	}

	public ResponseEntity<String> verifyPayment(Map<String, String> data) {
		
			long productid = Long.parseLong(data.get("productid"));
			String razorpayOrderId = data.get("razorpay_order_id");
			String razorpayPaymentId = data.get("razorpay_payment_id");
			String razorpaySignature = data.get("razorpay_signature");
			String email = data.get("email");
			String token = data.get("token");
			double price = Double.parseDouble(data.get("amount"));
			try {
				
			UserCache user = orderService.fetchUser();
	    	if(user == null) {
				user = orderService.fetchUserFromRedis(email);
				if(user == null) {
					String body = "Unable to verify payment at this moment. Please Check your email for more information";
					long userId = jwtService.extractUserId(token);
					String name = jwtService.extractName(token);
					mailService.paymentVerificationFailedMail(new PaymentVerificationFailedRequest
								(userId, email, name, razorpayOrderId, razorpayPaymentId, price));
					return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
				}
					
			}
			
			Products product = productService.fetchProductById(productid);
			
			if(product == null) {
				product = productService.fetchProductByIdFromRedis(productid);
				if(product == null) {
					String body = "Unable to verify payment at this moment. Please Check your email for more information";
					long userId = jwtService.extractUserId(token);
					String name = jwtService.extractName(token);
					mailService.paymentVerificationFailedMail(new PaymentVerificationFailedRequest
								(userId, email, name, razorpayOrderId, razorpayPaymentId, price));
					return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
				}	
			}
			
			log.info("Verifying payment for Razorpay order ID: {} and payment ID: {} for user: {}", 
					razorpayOrderId, razorpayPaymentId, email);
			
			String payload = razorpayOrderId + "|" + razorpayPaymentId;
			
			boolean isValid = Utils.verifySignature(payload, razorpaySignature, clientSecret);
			
			if(!isValid) {
				log.warn("Payment verification failed for Razorpay order ID: {} and payment ID: {} for user: {}", 
						razorpayOrderId, razorpayPaymentId, email);
				return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body("Payment verification failed");
			}
			
			log.info("payment verification successful for Razorpay order ID: {} and payment ID: {} for user: {}", 
					razorpayOrderId, razorpayPaymentId, email);
			
			log.info("Request sent to service layer to create order object for product with ID: {} by user: {}", 
					productid, email);
			
			Orders order = orderService.findByrazorpayOrderId(razorpayOrderId);
			order.setPayment_Status("PAID");
			order.setPaymentId(razorpayPaymentId);
			
			OrderRequest orderRequest = new OrderRequest(email, user.getName(), order.getOrderId(), order.getOrderDate(),
					product.getPrice(), user.getAddress(), product.getProductname());
			UpdateStockRequest stockRequest = new UpdateStockRequest(productid, product.getStock() - 1);
			
			orderService.placeOrder(order, stockRequest, orderRequest);
			return ResponseEntity.status(HttpStatus.OK).body("Payment successful");
			
		} catch (RazorpayException e) {
			log.error("Error occurred while verifying payment. Error: {}", e.getMessage());
			String body = "Unable to verify payment at this moment. Please Check your email for more information";
			long userId = jwtService.extractUserId(token);
			String name = jwtService.extractName(token);
			mailService.paymentVerificationFailedMail(new PaymentVerificationFailedRequest
						(userId, email, name, razorpayOrderId, razorpayPaymentId, price));
			return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(body);
		}

	}
}
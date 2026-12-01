package com.example.order_service.controller;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.Products;
import com.example.order_service.dto.UpdateStockRequest;
import com.example.order_service.dto.UserCache;
import com.example.order_service.jwt.JwtService;
import com.example.order_service.model.Orders;
import com.example.order_service.service.OrderService;
import com.example.order_service.service.ProductMicroServiceCall;
import com.razorpay.RazorpayException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@Slf4j
public class OrderController {
	
	private final OrderService orderService;
	private final ProductMicroServiceCall productService;
	private final JwtService jwtService;
	
	@PostMapping("/api/user/purchase/{productid}")
	public ResponseEntity<String> purchaseProduct(@PathVariable long productid,
			@RequestBody Map<String,Object> body, HttpServletRequest request){
		
		String paymentMethod = body.get("paymentMethod").toString();
		String token = jwtService.getToken(request);
		String email = jwtService.extractEmail(token);
		
		UserCache user = orderService.fetchUser();
		if(user == null) {
			user = orderService.fetchUserFromRedis(email);
			if(user == null)
				return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Unable To Place Order At This Moment."
						+ "Try Again Later");
		}
			
		Products product = productService.fetchProductById(productid);
		if(product == null) {
			product = productService.fetchProductByIdFromRedis(productid);
			if(product == null)
				return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Unable To Place Order At This Moment."
						+ "Try Again Later");
		}
			
		String paymentStatus = "COD".equals(paymentMethod) ? "NOT_PAID" : "PAID";
		
		log.info("Request sent to service layer to create order object for product with ID: {} by user: {}", productid, email);
		Orders order = orderService.buildOrder(productid, user.getId(), paymentMethod, paymentStatus, null);

		log.info("Request sent to service layer to place COD order for product with ID: {} by user: {}", productid, email);
		
		OrderRequest orderRequest = new OrderRequest(user.getEmail(), user.getName(), order.getOrderId(), order.getOrderDate(),
				product.getPrice(), user.getAddress(), product.getProductname());
		UpdateStockRequest stockRequest = new UpdateStockRequest(productid, product.getStock() - 1);
		orderService.placeOrder(order,stockRequest, orderRequest);

		return ResponseEntity.ok("Product Purchased Successfully");		
	}
	
	@GetMapping("/api/user/fetchorder")
	public ResponseEntity<Page<Orders>> fetchOrder(HttpServletRequest request , 
			@RequestParam(defaultValue = "0") int page ,
			@RequestParam(defaultValue = "6") int size){
		String token = jwtService.getToken(request);
		long userId = jwtService.extractUserId(token);
		log.info("Request sent to service layer to fetch orders for user with ID: {}", userId);
		Page<Orders> orders = orderService.fetchOrderByUser(userId , page , size); 
		return ResponseEntity.status(HttpStatus.OK).body(orders);
	}
	
	@GetMapping("/api/admin/fetchorders")
	public ResponseEntity<Page<Orders>> fetchOrders(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size){
		Page<Orders> orders = orderService.fetchOrders(page , size);
		return ResponseEntity.status(HttpStatus.OK).body(orders);
	}
	
	@PutMapping("/api/user/cancelorder/{orderid}")
	public ResponseEntity<String> cancelOrder(@PathVariable long orderid, HttpServletRequest request) 
			throws RazorpayException{
		log.info("Request sent to service layer to cancel order with ID: {}", orderid);
		Orders order = orderService.cancelOrder(orderid, request);
		String response = order != null ? "Order Cancelled Successfully" : "Unable To Cancel Order At This Moment."
				+ "Try Again Later!..";
		var statusCode = order != null ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR;
		return ResponseEntity.status(statusCode).body(response);
	}
}
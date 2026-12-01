package com.example.order_service.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.json.JSONObject;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.Products;
import com.example.order_service.dto.UpdateStockRequest;
import com.example.order_service.dto.UserCache;
import com.example.order_service.exception.OrderAlreadyCancelledException;
import com.example.order_service.exception.OrderNotFoundException;
import com.example.order_service.exception.PaymentMisMatchException;
import com.example.order_service.exception.PaymentNotCapturedException;
import com.example.order_service.jwt.JwtService;
import com.example.order_service.model.Orders;
import com.example.order_service.repository.OrdersRepo;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@AllArgsConstructor
public class OrderService {

	private final OrdersRepo orderRepo;
	private final MailService mailService;
	private final ProductMicroServiceCall productService;
	private final CacheManager cacheManager;
	private final AuthMicroServiceCall authService;
	private final OrderCacheService orderCacheService;
	private final RazorpayClient client;
	private final JwtService jwtService;
	
	@CacheEvict(value = "orders", allEntries = true)		
	public Orders placeOrder(Orders order, UpdateStockRequest stockRequest, OrderRequest orderRequest) {
		productService.updateStock(stockRequest);
		Orders savedOrder = orderRepo.save(order);
		
		log.info("Order placed successfully for product with ID: {} by user: {}", stockRequest.getProductId(),
				orderRequest.getEmail());
		orderRequest.setOrderId(savedOrder.getOrderId());
		mailService.orderConfirmationMail(orderRequest);
		return savedOrder;
	}
	
	@CacheEvict(value = "orders", allEntries = true)		
	public Orders InitiliseRazorPayOrder(Orders order, String email) {
		Orders savedOrder = orderRepo.save(order);
		
		log.info("RazorPay Order Initilised successfully for product with ID: {} by user: {}", order.getProductId(), email);
		return savedOrder;
	}
	
	public Page<Orders> fetchOrderByUser(long userId, int page, int size) {
		List<Orders> userOrders = orderCacheService.fecthOrderByUserIdList(userId, page, size);
		long total = orderCacheService.fetchUserOrderCount(userId);
		return new PageImpl<>(userOrders, PageRequest.of(page, size), total);
	}

	public Page<Orders> fetchOrders(int page , int size) {
		List<Orders> allOrders = orderCacheService.fetchAllOrdersAsList(page , size);
		long total = orderCacheService.allOrdersCount();
		return new PageImpl<>(allOrders, PageRequest.of(page, size) , total);
	}
	
	@CacheEvict(value = "orders", allEntries = true) 		
	public Orders cancelOrder(long orderid, HttpServletRequest request) throws RazorpayException {
       
            Orders order = orderRepo.findById(orderid)
                    .orElseThrow(() -> { log.error("Order with ID: {} not found", orderid);
                    return new OrderNotFoundException("Order not found");
                    });
                    
            if("CANCELLED".equals(order.getOrder_Status())) {
            	log.error("Order with ID: {} is already cancelled", orderid);
				throw new OrderAlreadyCancelledException("Order is already cancelled");
            }
            	
            UserCache user = fetchUser();
            
            if(user == null) {
    			String token = jwtService.getToken(request);
    			String email = jwtService.extractEmail(token);
    			UserCache userFromRedis = fetchUserFromRedis(email);
    			if(userFromRedis == null)
    				return null;
    		}
            
            Products product = productService.fetchProductById(order.getProductId());
            if(product == null) {
    			Products productFromRedis = productService.fetchProductByIdFromRedis(order.getOrderId());
    			if(productFromRedis == null)
    				return null;
    		}
            
            OrderRequest orderRequest = new OrderRequest(user.getEmail(), user.getName(), order.getOrderId(), order.getOrderDate(),
     				product.getPrice(), user.getAddress(), product.getProductname());
            UpdateStockRequest stockRequest = new UpdateStockRequest(product.getId(), product.getStock() + 1);
            try {
            	
            if ("RAZORPAY".equals(order.getPaymentMethod())) {
            	log.info("Initiating refund for order with ID: {} through Razorpay", orderid);
            	
            	if("UNDER_VERIFICATION".equals(order.getPayment_Status())) {
            		log.info("Initiating Order Cancel Process for under verification order status");
            		order.setPayment_Status("CANCELLED");
            		 order.setOrder_Status("CANCELLED");
                     Orders updatedOrder = orderRepo.save(order);
                     mailService.orderCancellationMail(orderRequest);
                     return updatedOrder;
            	}
            	
                Payment payment = client.payments.fetch(order.getPaymentId());
                String paymentStatus = payment.get("status");
                int amountCaptured = payment.get("amount");
                int amountRefunded = payment.get("amount_refunded");
                int refundAmount = Math.round(product.getPrice() * 100);
                
                if(!"captured".equals(paymentStatus)) {
                	log.error("Payment for order with ID: {} is not captured", orderid);
					throw new PaymentNotCapturedException("Payment is not captured");
                }
                
                long refundableAmount = amountCaptured - amountRefunded;
                
                if(refundAmount > refundableAmount) {
                	log.error("Refund amount for order with ID: {} exceeds refundable amount", orderid);
                	throw new PaymentMisMatchException("Refund amount " + refundAmount + " exceeds refundable "
                			+ "amount " + refundableAmount + " for payment " + order.getPaymentId());
                }
                
                JSONObject refundReq = new JSONObject();
                refundReq.put("amount", refundAmount);
                
                log.info("Initiating refund for order with ID: {} and payment ID: {}", orderid, order.getPaymentId());
                Refund refund = client.payments.refund(order.getPaymentId(), refundReq);
                log.info("Refund successful for order with ID: {} and payment ID: {}. Refund ID: {}", orderid, order.getPaymentId(), refund.get("id"));
                
                String refundid = refund.get("id");
                String status = refund.get("status");
                order.setPayment_Status("REFUNDED");
                order.setRefundId(refundid);
                order.setRefundStatus(status);

            }
               	
             else if ("COD".equals(order.getPaymentMethod())) {
            	log.info("Order with ID: {} is not paid through Razorpay. No refund initiated.", orderid);
                order.setPayment_Status("CANCELLED");
             }  

            order.setOrder_Status("CANCELLED");
            Orders updatedOrder = orderRepo.save(order);
            
            productService.updateStock(stockRequest);
            
            cacheManager.getCache("orders").evict("user :" + order.getUserId());
            log.info("Order with ID: {} cancelled successfully for user: {}", orderid, user.getEmail());
            
            mailService.orderCancellationMail(orderRequest);
            return updatedOrder;
        }catch (RazorpayException e) {
        	log.error("Error occurred while processing refund for order with ID: {}. Error: {}", orderid, e.getMessage());
            e.getMessage();
            throw e;
        }

    }
	public Orders buildOrder(long productId, long userId, String paymentMethod, 
			String paymentStatus, String razorpayOrderId) {

		Orders order = new Orders();

		order.setUserId(userId);
		order.setProductId(productId);
		order.setOrderDate(LocalDate.now());
		order.setOrderTime(LocalTime.now());
		order.setPaymentMethod(paymentMethod);
		order.setPayment_Status(paymentStatus);
		
		if (razorpayOrderId != null)
			order.setRazorpayOrderId(razorpayOrderId);

		return order;
	}
	
	public UserCache fetchUser() {
		return authService.userInfo();
	}
	
	public Orders findByrazorpayOrderId(String razorpayOrderId) {
		return orderRepo.findByrazorpayOrderId(razorpayOrderId);
	}
	
	public UserCache fetchUserFromRedis(String email) {
		return authService.userInfoFromRedis(email);
	}
	
}

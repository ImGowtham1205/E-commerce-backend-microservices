package com.example.order_service.service;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.order_service.model.Orders;
import com.example.order_service.repository.OrdersRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class OrderCacheService {
	
	private final OrdersRepo orderRepo;
	
	@Cacheable(value = "orders", key = "'user :' + #userId + ':page:' + #page", unless = "#result == null")
	public List<Orders> fecthOrderByUserIdList(long userId , int page , int size){
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by("orderId").ascending());
		log.info("Fetched orders for userId {} from database and cached the result for page {}", userId, page);
		return orderRepo.findByUserId(userId, pageRequest).getContent();
	}
	
	@Cacheable(value = "orders" , key = "'userorder:total:' + #userid", unless = "#result == 0")
	public long fetchUserOrderCount(long userid) {
		log.info("Fetched total order count for userId {} from database and cached the result", userid);
		return orderRepo.countByuserId(userid);
	}
	
	@Cacheable(value = "orders" , key = "'all:page:' + #page + ':size:' + #size", unless = "#result == null")
	public List<Orders> fetchAllOrdersAsList(int page , int size){
		log.info("Fetched all orders from database for admin and cached the result for page {} and size {}", page, size);
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by("orderId").ascending());
		return orderRepo.findAllOrders(pageRequest).getContent();
	}
	
	@Cacheable(value = "orders" , key = "'total:'", unless = "#result == 0")
	public long allOrdersCount() {
		log.info("Fetched total order count from database for admin and cached the result");
		return orderRepo.count();
	}
	
}

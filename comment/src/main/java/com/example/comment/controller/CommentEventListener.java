package com.example.comment.controller;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.comment.dto.ProductCleanUpRequest;
import com.example.comment.dto.UserCleanUpRequest;
import com.example.comment.service.CommentService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class CommentEventListener {
	
	private final CommentService commentService;
	
	@KafkaListener(topics = "user.deleted", groupId = "comment-service-group")
	public void deleteUserComments(UserCleanUpRequest req) {
		commentService.deleteUserComments(req.getId());
		log.info("User Comment Deleted Records is Successfully For UserId : " + req.getId());
	}
	
	@KafkaListener(topics = "product.deleted", groupId = "comment-service-group")
	public void deleteCommentsByProductId(ProductCleanUpRequest req) {
			commentService.deleteproductComments(req.getProductId());
			log.info("Product Comment Deleted Records is Successfully For All User , "
					+ "Deleted ProductID : " + req.getProductId());
	}
	
}

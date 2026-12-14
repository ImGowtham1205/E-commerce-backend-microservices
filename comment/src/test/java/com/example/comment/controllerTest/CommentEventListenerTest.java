package com.example.comment.controllerTest;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.comment.controller.CommentEventListener;
import com.example.comment.dto.ProductCleanUpRequest;
import com.example.comment.dto.UserCleanUpRequest;
import com.example.comment.service.CommentService;

@ExtendWith(MockitoExtension.class)
class CommentEventListenerTest {
	
	@Mock private CommentService commentService;
	@InjectMocks private CommentEventListener commentEventListener;
	
	@Test
	void deleteUserCommentsTest() {
		UserCleanUpRequest req = new UserCleanUpRequest(1L);
		doNothing().when(commentService).deleteUserComments(req.getId());
		commentEventListener.deleteUserComments(req);
		verify(commentService, times(1)).deleteUserComments(req.getId());
	}
	
	@Test
	void deleteCommentsByProductIdTest() {
		ProductCleanUpRequest req = new ProductCleanUpRequest(10L);
		doNothing().when(commentService).deleteproductComments(req.getProductId());
		commentEventListener.deleteCommentsByProductId(req);
		verify(commentService, times(1)).deleteproductComments(req.getProductId());
	}
	
}

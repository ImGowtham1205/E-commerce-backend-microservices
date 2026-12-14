package com.example.comment.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.example.comment.exception.CommentNotFoundException;
import com.example.comment.model.Comment;
import com.example.comment.repository.CommentRepo;
import com.example.comment.service.CommentService;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {
	
	@Mock private CommentRepo commentRepo;
	@Mock private CacheManager cacheManager;
	@InjectMocks @Spy private CommentService commentService;
	
	@Test
	void getCommentCountForProductTest() {
		when(commentRepo.countByProductid(1L)).thenReturn(5L);
		assertEquals(5L,commentService.getCommentCountForProduct(1L));
		verify(commentRepo, times(1)).countByProductid(1L);
	}
	
	@Test
	void getCommentForproductTest() {
		Comment cmt = new Comment();
		cmt.setProductid(1L);
		cmt.setReview("This is a test comment");
		when(commentRepo.findByProductid(1L)).thenReturn(List.of(cmt, cmt));
		
		var comments = commentService.getCommentForproduct(1L);
		verify(commentRepo, times(1)).findByProductid(1L);
		assertEquals(2, comments.size());
	}
	
	@Test
	void addCommentTest() {
		Comment cmt = new Comment();
		cmt.setProductid(1L);
		cmt.setReview("This is a test comment");
		when(commentRepo.save(cmt)).thenReturn(cmt);
		
		var savedComment = commentService.addComment(cmt);
		verify(commentRepo, times(1)).save(cmt);
		assertEquals(cmt, savedComment);
	}

	@Test
	void updateCommentTest() {
		Comment cmt = new Comment();
		cmt.setProductid(1L);
		cmt.setReview("This is a test comment");
		when(commentRepo.save(cmt)).thenReturn(cmt);
		
		var savedComment = commentService.updateComment(cmt);
		verify(commentRepo, times(1)).save(cmt);
		assertEquals(cmt, savedComment);
	}
	
	@Test
	void deleteCommentTest() {
		Comment cmt = new Comment();
		cmt.setId(new ObjectId("6b1fcf906d2638a4a9635871"));
		doNothing().when(commentRepo).deleteById(any(ObjectId.class));
		commentService.deleteComment(cmt);
		verify(commentRepo, times(1)).deleteById(any(ObjectId.class));
	}
	
	@Test
	void deleteUserCommentsWhenCacheIsNullTest() {
		long userId = 1L;
		Comment cmt1 = new Comment();
		cmt1.setProductid(1L);
		cmt1.setUserid(userId);
		
		Comment cmt2 = new Comment();
		cmt2.setProductid(2L);
		cmt2.setUserid(userId);
		
		when(commentRepo.findByUserid(userId)).thenReturn(List.of(cmt1, cmt2));
		doNothing().when(commentRepo).deleteByUserid(userId);
		when(cacheManager.getCache("comment")).thenReturn(null);
		
		commentService.deleteUserComments(userId);
		
		verify(commentRepo, times(1)).findByUserid(userId);
		verify(commentRepo, times(1)).deleteByUserid(userId);
	}
	
	@Test
	void deleteUserCommentsWhenCacheIsNotNullTest() {
		long userId = 1L;
		Comment cmt1 = new Comment();
		cmt1.setProductid(1L);
		cmt1.setUserid(userId);
		
		Comment cmt2 = new Comment();
		cmt2.setProductid(2L);
		cmt2.setUserid(userId);
		
		when(commentRepo.findByUserid(userId)).thenReturn(List.of(cmt1, cmt2));
		doNothing().when(commentRepo).deleteByUserid(userId);
		
		var mockCache = mock(Cache.class);
		when(cacheManager.getCache("comment")).thenReturn(mockCache);
		
		commentService.deleteUserComments(userId);
		
		verify(commentRepo, times(1)).findByUserid(userId);
		verify(commentRepo, times(1)).deleteByUserid(userId);
		verify(mockCache, times(1)).evict("productcmt:" + cmt1.getProductid());
		verify(mockCache, times(1)).evict("cmtcount:" + cmt1.getProductid());
		verify(mockCache, times(1)).evict("productcmt:" + cmt2.getProductid());
		verify(mockCache, times(1)).evict("cmtcount:" + cmt2.getProductid());
	}
	
	@Test
	void deleteProductCommentsTest() {
		long productId = 1L;
		doNothing().when(commentRepo).deleteByproductid(productId);
		commentService.deleteproductComments(productId);
		verify(commentRepo, times(1)).deleteByproductid(productId);
	}
	
	@Test
	void fetchCommentByIdTest() {
		ObjectId id = new ObjectId("6b1fcf906d2638a4a9635871");
		Comment cmt = new Comment();
		cmt.setId(id);
		when(commentRepo.findById(id)).thenReturn(Optional.of(cmt));
		
		var fetchedComment = commentService.fetchCommentById(id);
		verify(commentRepo, times(1)).findById(id);
		assertEquals(cmt, fetchedComment);
	}
	
	@Test
	void fetchCommentByIdNotFoundTest() {
		ObjectId id = new ObjectId("6b1fcf906d2638a4a9635871");
		when(commentRepo.findById(id)).thenReturn(Optional.empty());
		assertThrows(CommentNotFoundException.class, () -> commentService.fetchCommentById(id));
		verify(commentRepo, times(1)).findById(id);
	}
	
}

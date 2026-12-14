package com.example.comment.service;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.example.comment.exception.CommentNotFoundException;
import com.example.comment.model.Comment;
import com.example.comment.repository.CommentRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class CommentService {
	
	private final CommentRepo commentRepo;
	private final CacheManager cacheManager;
	
	@Cacheable(value = "comment" , key = "'cmtcount:' + #productid" , unless = "#result == 0")
	public long getCommentCountForProduct(long productid) {
		log.info("Fetching comment count for productid: {}", productid);
		return commentRepo.countByProductid(productid);
	}
	
	@Cacheable(value = "comment" , key = "'productcmt:' + #productid" , unless = "#result == null")
	public List<Comment> getCommentForproduct(long productid){
		log.info("Fetching comments for productid: {}", productid);
		return commentRepo.findByProductid(productid);
	}
	
	@Caching(
			evict = {
				@CacheEvict(value = "comment" , key = "'productcmt:' + #cmt.productid"),
				@CacheEvict(value = "comment" , key = "'cmtcount:' + #cmt.productid")
			})
	public Comment addComment(Comment cmt){
		return commentRepo.save(cmt);
	}
	
	@Caching(
			evict = {
				@CacheEvict(value = "comment" , key = "'productcmt:' + #cmt.productid"),
				@CacheEvict(value = "comment" , key = "'cmtcount:' + #cmt.productid")
			})
	public Comment updateComment(Comment cmt){
		return commentRepo.save(cmt);
	}
	
	@Caching(
				evict = {
					@CacheEvict(value = "comment" , key = "'productcmt:' + #cmt.productid"),
					@CacheEvict(value = "comment" , key = "'cmtcount:' + #cmt.productid")
				})
	public void deleteComment(Comment cmt){
		commentRepo.deleteById(cmt.getId());
	}
	
	@Caching(
			evict = {
				@CacheEvict(value = "comment" , key = "'productcmt:' + #productid"),
				@CacheEvict(value = "comment" , key = "'cmtcount:' + #productid")
			})
	public void deleteproductComments(long productid) {
		commentRepo.deleteByproductid(productid);
	}
	
	public void deleteUserComments(long userid) {
		List<Comment> userComments = commentRepo.findByUserid(userid);
		commentRepo.deleteByUserid(userid);
		userComments.forEach(cmt -> evictCommentCache(cmt.getProductid()));
	}
	
	public Comment fetchCommentById(ObjectId id) {
		log.info("Fetching comment by id: {}", id);
		return commentRepo.findById(id)
				.orElseThrow(()-> {
					log.error("Comment not found for id: {}", id);
					return new CommentNotFoundException("Comment not found . Unable To Delete");
				});
	}
	
	private void evictCommentCache(long productid) {
		Cache cache = cacheManager.getCache("comment");
		
		if(cache != null) {
			log.info("Evicting cache for productid: {}", productid);
			cache.evict("productcmt:" + productid);
			cache.evict("cmtcount:" + productid);
		}
	}
	
}

package com.example.comment.controllerTest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.comment.configuration.SecurityConfig;
import com.example.comment.controller.CommentController;
import com.example.comment.exception.CommentNotFoundException;
import com.example.comment.filter.JwtFilter;
import com.example.comment.jwt.JwtService;
import com.example.comment.model.Comment;
import com.example.comment.service.CommentService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = CommentController.class)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class CommentControllerTest {
	
	@MockitoBean private CommentService commentService;
	@MockitoBean private JwtService jwtService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@Autowired private MockMvc mockMvc;
	
	private ObjectMapper mapper;
	private String jsonRequest;
	private Comment reqCmt;
	
	@BeforeEach
	void filterSetUp() throws Exception {
		doAnswer(inv -> {
			FilterChain chain = inv.getArgument(2);
			chain.doFilter(inv.getArgument(0), inv.getArgument(1));
			return null;
		}).when(jwtFilter).doFilter(any(), any(), any());;
	}
	
	@BeforeEach
	void setUp() {
		reqCmt = new Comment();
		reqCmt.setProductid(1L);
		reqCmt.setUserid(1L);
		reqCmt.setReview("Review");
		
		mapper = new ObjectMapper();
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void addCommentAuthorizedRoleTest() throws Exception {
		Comment cmt = new Comment();
		jsonRequest = mapper.writeValueAsString(reqCmt);
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn("Token");
		when(jwtService.extractName("Token")).thenReturn("Test");
		when(commentService.addComment(any(Comment.class))).thenReturn(cmt);
		when(jwtService.extractUserId("Token")).thenReturn(0L);
		
		mockMvc.perform(post("/api/user/addcomment")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Comment Added Successfully"));
		
		verify(jwtService, times(1)).getToken(any(HttpServletRequest.class));
		verify(jwtService, times(1)).extractName("Token");
		verify(jwtService, times(1)).extractUserId("Token");
		verify(commentService, times(1)).addComment(any(Comment.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void addCommentUnauthorizedRoleTest() throws Exception {
		jsonRequest = mapper.writeValueAsString(reqCmt);
		
		mockMvc.perform(post("/api/user/addcomment")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isForbidden());
		
		verifyNoInteractions(jwtService, commentService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void updateCommentAuthorizedRoleTest() throws Exception {
		jsonRequest = mapper.writeValueAsString(reqCmt);
		Comment cmt = new Comment();
		jsonRequest = mapper.writeValueAsString(reqCmt);
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn("Token");
		when(jwtService.extractName("Token")).thenReturn("Test");
		when(commentService.updateComment(any(Comment.class))).thenReturn(cmt);
		when(jwtService.extractUserId("Token")).thenReturn(0L);
		
		
		mockMvc.perform(put("/api/user/updatecomment")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Comment Updated Successfully"));
		
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void updateCommentUnauthorizedRoleTest() throws Exception {
		jsonRequest = mapper.writeValueAsString(reqCmt);
		
		mockMvc.perform(put("/api/user/updatecomment")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isForbidden());
		
		verifyNoInteractions(jwtService, commentService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void deleteCommentAuthorizedRoleTest() throws Exception {
		Comment cmt = new Comment();
		cmt.setUserid(1L);
		cmt.setProductid(1L);
		cmt.setId(new ObjectId("6b1fbaab2c8585cff4555c83"));
		
		when(commentService.fetchCommentById(any(ObjectId.class))).thenReturn(cmt);
		doNothing().when(commentService).deleteComment(any(Comment.class));
		
		mockMvc.perform(delete("/api/user/deletecomment/6b1fbaab2c8585cff4555c83"))
				.andExpectAll(status().isOk(), content().string("Comment Deleted Successfully"));
		
		verify(commentService, times(1)).fetchCommentById(any(ObjectId.class));
		verify(commentService, times(1)).deleteComment(any(Comment.class));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void deleteCommentAuthorizedRoleThrowsCommentNotFoundExceptionTest() throws Exception {
		
		when(commentService.fetchCommentById(any(ObjectId.class)))
			.thenThrow(new CommentNotFoundException("Comment not found . Unable To Delete"));
			
		mockMvc.perform(delete("/api/user/deletecomment/6b1fbaab2c8585cff4555c83"))
				.andExpectAll(status().isNotFound(), jsonPath("$.message").value("Comment not found . Unable To Delete"), 
				jsonPath("$.status").value(404), jsonPath("$.error").value("Not Found"), 
				jsonPath("$.path").value("/api/user/deletecomment/6b1fbaab2c8585cff4555c83"));
		
		verify(commentService, times(1)).fetchCommentById(any(ObjectId.class));
		verify(commentService, never()).deleteComment(any(Comment.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void deleteCommentUnauthorizedRoleTest() throws Exception {
		mockMvc.perform(delete("/api/user/deletecomment/6b1fbaab2c8585cff4555c83"))
				.andExpect(status().isForbidden());
		
		verifyNoInteractions(commentService);
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void getCommentCountByProductIdAuthorizedRoleTest() throws Exception {
		when(commentService.getCommentCountForProduct(1L)).thenReturn(5L);
		
		mockMvc.perform(get("/api/user/commentcount/1"))
				.andExpectAll(status().isOk(), content().string("5"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void getCommentCountByProductIdUnauthorizedRoleTest() throws Exception {
		mockMvc.perform(get("/api/user/commentcount/1"))
				.andExpect(status().isForbidden());
		
		verifyNoInteractions(commentService);
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void getCommentForProductIdAuthorizedRoleTest() throws Exception {
		Comment cmt = new Comment();
		cmt.setUserid(1L);
		cmt.setProductid(1L);
		cmt.setReview("Review");
		
		when(commentService.getCommentForproduct(1L)).thenReturn(List.of(cmt));
		
		mockMvc.perform(get("/api/user/getcomments/1"))
				.andExpectAll(status().isOk(), jsonPath("$[0].userid").value(1), 
						jsonPath("$[0].productid").value(1), jsonPath("$[0].review").value("Review"));	
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void getCommentForProductIdUnauthorizedRoleTest() throws Exception {
		mockMvc.perform(get("/api/user/getcomments/1"))
				.andExpect(status().isForbidden());
		
		verifyNoInteractions(commentService);
	}
	
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void getUserIdAuthorizedRoleTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn("Token");
		when(jwtService.extractUserId("Token")).thenReturn(1L);
		
		mockMvc.perform(get("/api/user/getuserid"))
				.andExpectAll(status().isOk(), content().string("1"));
		
		verify(jwtService, times(1)).getToken(any(HttpServletRequest.class));
		verify(jwtService, times(1)).extractUserId("Token");
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void getUserIdUnauthorizedRoleTest() throws Exception {
		mockMvc.perform(get("/api/user/getuserid"))
				.andExpect(status().isForbidden());
		
		verifyNoInteractions(jwtService);
	}
}
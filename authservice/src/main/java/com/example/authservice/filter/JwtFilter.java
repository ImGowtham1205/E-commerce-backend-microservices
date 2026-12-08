package com.example.authservice.filter;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.authservice.service.BlackListTokenService;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UsersService userService;
	private final BlackListTokenService blackListService;

	@Override
	public void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String path = request.getRequestURI();
		log.info("Request Path in Auth Service : {}", path);

		if (path.startsWith("/oauth2") || path.startsWith("/login/oauth2") ||
			path.startsWith("/auth/login") || path.startsWith("/auth/forgot-password") ||
			path.startsWith("/auth/register") || path.startsWith("/auth/reset-password") ||
			path.startsWith("/actuator/") || path.startsWith("/error") ||
			path.startsWith("/favicon.ico")) {

			log.info("Filter ByPass For This Request Path In Auth Service : {}", path);
			filterChain.doFilter(request, response);
			return;
		}

		String authheader = request.getHeader("Authorization");
		String token = null;
		String email = null;

		if (authheader != null && authheader.startsWith("Bearer ")) {
			token = authheader.substring(7);
			try {
				email = jwtService.extractEmail(token);
			} catch (JwtException | IllegalArgumentException e) {
				log.warn("Invalid or expired JWT in Auth Service: {}", e.getMessage());
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
				return;
			}
		}
		
		if (token != null && blackListService.isBlackListed(token)) {
			log.error("Blacklisted token used in Auth Service for email: {}", email);
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token is invalidated");
			return;
		}

		if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			UserDetails userdetails = userService.loadUserByUsername(email);
			
			if (jwtService.validateToken(token, userdetails)) {
				log.info("Token is valid for email in Auth Service: {}", email);
				UsernamePasswordAuthenticationToken authtoken =
						new UsernamePasswordAuthenticationToken(
								userdetails, token, userdetails.getAuthorities());
				authtoken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authtoken);
				log.info("Authentication set for email in Auth Service: {}", email);
			}
			else {
				log.warn("Expired JWT in Auth Service for email :{} ", email);
				response.sendError(HttpServletResponse.SC_FORBIDDEN, "Expired token");
				return;
			}
		}

		log.info("Proceeding with filter chain for path in Auth Service: {}", path);
		filterChain.doFilter(request, response);
	}
}
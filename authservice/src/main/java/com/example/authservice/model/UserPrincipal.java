package com.example.authservice.model;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;

public class UserPrincipal implements UserDetails{
	
	private static final long serialVersionUID = 1L;
	
	private UserCache user;
	private AdminCache admin;
	private WarmUp warm;
	
	public UserPrincipal(UserCache user){
		this.user = user;
	}
	public UserPrincipal(AdminCache admin) {
		this.admin = admin;
	}
	
	public UserPrincipal(WarmUp warm) {
		this.warm = warm;
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return user != null ? Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")) 
			: admin != null ? Collections.singleton(new SimpleGrantedAuthority("ROLE_ADMIN"))
				: Collections.singleton(new SimpleGrantedAuthority("ROLE_WARM"));
	}
	
	@Override
	public @Nullable String getPassword() {		
		return user != null ? user.getPassword() : admin != null ? admin.getPassword() : warm.getPassword();
	}

	@Override
	public String getUsername() {
		return user != null ? user.getEmail() : admin != null ? admin.getEmail() : warm.getEmail();
	}
}
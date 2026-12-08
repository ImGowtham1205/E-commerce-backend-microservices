package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.exception.PhoneNumberAlreadyExistsException;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.model.WarmUp;
import com.example.authservice.repository.AdminRepo;
import com.example.authservice.repository.UserRepo;
import com.example.authservice.repository.WarmUpRepo;
import com.example.authservice.service.UsersServiceCache;

@ExtendWith(MockitoExtension.class)
class UserServiceCacheTest {
	
	@Mock private UserRepo userRepo;
	@Mock private AdminRepo adminRepo;
	@Mock private WarmUpRepo warmRepo;
	@Spy @InjectMocks private UsersServiceCache usersServiceCache;
	
	private Users user;
	private Admins admin;
	private WarmUp warm;
	private UserCache userCache;
	private AdminCache adminCache;
	private String email;
	private long id;
	private String name;
	private String phoneNo;
	private String address;
	private String password;
	
	
	@BeforeEach
	void init() {
		
		email = "dummy@gmail.com";
		id = 1;
		name = "Test";
		phoneNo = "9874565456";
		address = "dummyAddress";
		password = "password";
		
		user = new Users();
		user.setId(id);
		user.setName(name);
		user.setEmail(email);
		user.setPhoneno(phoneNo);
		user.setAddress(address);
		user.setPassword(password);
		user.setRole("USER");
		user.setProfileCompleted(false);
		
		admin = new Admins();
		admin.setId(id);
		admin.setEmail(email);
		admin.setAdminName(name);
		admin.setPhoneno(phoneNo);
		admin.setPassword(password);
		admin.setRole("ADMIN");
		
		warm = new WarmUp();
		warm.setId(id);
		warm.setEmail(email);
		warm.setPassword(password);
		
		userCache = new UserCache();
		userCache.setId(id);
		userCache.setName(name);
		userCache.setEmail(email);
		userCache.setPhoneno(phoneNo);
		userCache.setAddress(address);
		userCache.setPassword(password);
		userCache.setRole("USER");
		userCache.setProfileCompleted(false);
		
		adminCache = new AdminCache();
		adminCache.setId(id);
		adminCache.setAdminName(name);
		adminCache.setEmail(email);
		adminCache.setPhoneno(phoneNo);
		adminCache.setPassword(password);
		adminCache.setRole("ADMIN");
	}
	
	@Test
	void getUserByIdSuccessTest() {
		when(userRepo.findById(anyLong())).thenReturn(user);
		doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));
		
		var existingUser = usersServiceCache.getUserById(id);
		verify(userRepo, times(1)).findById(anyLong());
		verify(usersServiceCache, times(1)).userCache(any(Users.class));
		assertEquals(user.getId(), existingUser.getId());
		assertEquals(user.getName(), existingUser.getName());
		assertEquals(user.getEmail(), existingUser.getEmail());
		assertEquals(user.getPhoneno(), existingUser.getPhoneno());
		assertEquals(user.getRole(), existingUser.getRole());
		assertEquals(user.getAddress(), existingUser.getAddress());
		assertEquals(user.getPassword(), existingUser.getPassword());
		assertEquals(user.isProfileCompleted(), existingUser.isProfileCompleted());
	}
	
	@Test
	void getUserByIdReturnNullTest() {
		when(userRepo.findById(anyLong())).thenReturn(null);
		doReturn(null).when(usersServiceCache).userCache(isNull());
		
		var nullUser = usersServiceCache.getUserById(id);
		verify(userRepo, times(1)).findById(anyLong());
		verify(usersServiceCache, times(1)).userCache(isNull());
		assertNull(nullUser);
	}
	
	@Test
	void getUserByPhoneNoSuccessTest() {
		when(userRepo.findByPhoneno(anyString())).thenReturn(user);
		doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));
		
		var existingUser = usersServiceCache.getUserByPhoneNo(phoneNo);
		verify(userRepo, times(1)).findByPhoneno(anyString());
		verify(usersServiceCache, times(1)).userCache(any(Users.class));
		assertEquals(user.getId(), existingUser.getId());
		assertEquals(user.getName(), existingUser.getName());
		assertEquals(user.getEmail(), existingUser.getEmail());
		assertEquals(user.getPhoneno(), existingUser.getPhoneno());
		assertEquals(user.getRole(), existingUser.getRole());
		assertEquals(user.getAddress(), existingUser.getAddress());
		assertEquals(user.getPassword(), existingUser.getPassword());
		assertEquals(user.isProfileCompleted(), existingUser.isProfileCompleted());
	}
	
	@Test
	void getUserByPhoneNoReturnNullTest() {
		when(userRepo.findByPhoneno(anyString())).thenReturn(null);
		doReturn(null).when(usersServiceCache).userCache(isNull());
		
		var nullUser = usersServiceCache.getUserByPhoneNo(phoneNo);
		verify(userRepo, times(1)).findByPhoneno(anyString());
		verify(usersServiceCache, times(1)).userCache(isNull());
		assertNull(nullUser);
	}
	
	@Test
	void getUserByEmailSuccessTest() {
		when(userRepo.findByEmail(anyString())).thenReturn(user);
		doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));
		
		var existingUser = usersServiceCache.getUser(email);
		verify(userRepo, times(1)).findByEmail(anyString());
		verify(usersServiceCache, times(1)).userCache(any(Users.class));
		assertEquals(user.getId(), existingUser.getId());
		assertEquals(user.getName(), existingUser.getName());
		assertEquals(user.getEmail(), existingUser.getEmail());
		assertEquals(user.getPhoneno(), existingUser.getPhoneno());
		assertEquals(user.getRole(), existingUser.getRole());
		assertEquals(user.getAddress(), existingUser.getAddress());
		assertEquals(user.getPassword(), existingUser.getPassword());
		assertEquals(user.isProfileCompleted(), existingUser.isProfileCompleted());
	}
	
	@Test
	void getUserByEmailReturnNullTest() {
		when(userRepo.findByEmail(anyString())).thenReturn(null);
		doReturn(null).when(usersServiceCache).userCache(isNull());
		
		var nullUser = usersServiceCache.getUser(email);
		verify(userRepo, times(1)).findByEmail(anyString());
		verify(usersServiceCache, times(1)).userCache(isNull());
		assertNull(nullUser);
	}
	
	@Test
	void getAdminByEmailSuccessTest() {
		when(adminRepo.findByEmail(anyString())).thenReturn(admin);
		doReturn(adminCache).when(usersServiceCache).adminCache(any(Admins.class));
		
		var existingAdmin = usersServiceCache.getAdmin(email);
		verify(adminRepo, times(1)).findByEmail(anyString());
		verify(usersServiceCache, times(1)).adminCache(any(Admins.class));
		assertEquals(admin.getId(), existingAdmin.getId());
		assertEquals(admin.getAdminName(), existingAdmin.getAdminName());
		assertEquals(admin.getEmail(), existingAdmin.getEmail());
		assertEquals(admin.getPhoneno(), existingAdmin.getPhoneno());
		assertEquals(admin.getRole(), existingAdmin.getRole());
		assertEquals(user.getPassword(), existingAdmin.getPassword());
	}
	
	@Test
	void getAdminByEmailReturnNullTest() {
		when(adminRepo.findByEmail(anyString())).thenReturn(null);
		doReturn(null).when(usersServiceCache).adminCache(isNull());
		
		var nullAdmin = usersServiceCache.getAdmin(email);
		verify(adminRepo, times(1)).findByEmail(anyString());
		verify(usersServiceCache, times(1)).adminCache(isNull());
		assertNull(nullAdmin);
	}
	
	@Test
	void evictUserCacheByPhoneNoTest() {
		usersServiceCache.evictUserByPhone(phoneNo);
		verify(usersServiceCache, times(1)).evictUserByPhone(phoneNo);
	}
	
	@Test
	void getAdminByPhoneNoSuccessTest() {
		when(adminRepo.findByPhoneno(anyString())).thenReturn(admin);
		doReturn(adminCache).when(usersServiceCache).adminCache(any(Admins.class));
		
		var existingAdmin = usersServiceCache.getAdminByPhoneNo(phoneNo);
		verify(adminRepo, times(1)).findByPhoneno(anyString());
		verify(usersServiceCache, times(1)).adminCache(any(Admins.class));
		assertEquals(admin.getId(), existingAdmin.getId());
		assertEquals(admin.getAdminName(), existingAdmin.getAdminName());
		assertEquals(admin.getEmail(), existingAdmin.getEmail());
		assertEquals(admin.getPhoneno(), existingAdmin.getPhoneno());
		assertEquals(admin.getRole(), existingAdmin.getRole());
		assertEquals(user.getPassword(), existingAdmin.getPassword());
	}
	
	@Test
	void getAdminByPhoneNoReturnNullTest() {
		when(adminRepo.findByPhoneno(anyString())).thenReturn(null);
		doReturn(null).when(usersServiceCache).adminCache(isNull());
		
		var nullAdmin = usersServiceCache.getAdminByPhoneNo(phoneNo);
		verify(adminRepo, times(1)).findByPhoneno(anyString());
		verify(usersServiceCache, times(1)).adminCache(isNull());
		assertNull(nullAdmin);
	}
	
	@Test
	void deleteByUserEmailSuccessTest() {
		when(userRepo.findByEmail(anyString())).thenReturn(user);
		doNothing().when(userRepo).delete(any(Users.class));
		
		var deletedUser = usersServiceCache.deleteByUserEmail(email);
		verify(userRepo, times(1)).findByEmail(anyString());
		verify(userRepo, times(1)).delete(any(Users.class));
		assertEquals(user.getId(), deletedUser.getId());
		assertEquals(user.getName(), deletedUser.getName());
		assertEquals(user.getEmail(), deletedUser.getEmail());
		assertEquals(user.getPhoneno(), deletedUser.getPhoneno());
		assertEquals(user.getRole(), deletedUser.getRole());
		assertEquals(user.getAddress(), deletedUser.getAddress());
		assertEquals(user.getPassword(), deletedUser.getPassword());
		assertEquals(user.isProfileCompleted(), deletedUser.isProfileCompleted());
		
	}
	
	@Test
	void deleteByAdminEmailSuccessTest() {
		when(adminRepo.findByEmail(anyString())).thenReturn(admin);
		doNothing().when(adminRepo).delete(any(Admins.class));
		
		var deletedAdmin = usersServiceCache.deleteByAdminEmail(email);
		verify(adminRepo, times(1)).findByEmail(anyString());
		verify(adminRepo, times(1)).delete(any(Admins.class));
		assertEquals(admin.getId(), deletedAdmin.getId());
		assertEquals(admin.getAdminName(), deletedAdmin.getAdminName());
		assertEquals(admin.getEmail(), deletedAdmin.getEmail());
		assertEquals(admin.getPhoneno(), deletedAdmin.getPhoneno());
		assertEquals(admin.getRole(), deletedAdmin.getRole());
		assertEquals(admin.getPassword(), deletedAdmin.getPassword());
		
	}
	
	@Test
	void deleteByUserEmailReturnNullTest() {
		when(userRepo.findByEmail(anyString())).thenReturn(null);
		
		var deletedUser = usersServiceCache.deleteByUserEmail(email);
		verify(userRepo, times(1)).findByEmail(anyString());
		assertNull(deletedUser);
		
	}
	
	@Test
	void deleteByAdminEmailReturnNullTest() {
		when(adminRepo.findByEmail(anyString())).thenReturn(null);
		
		var deletedAdmin = usersServiceCache.deleteByAdminEmail(email);
		verify(adminRepo, times(1)).findByEmail(anyString());
		assertNull(deletedAdmin);
		
	}
	
	@Test
	void userCacheReturnsValueTest() {
		var typeConvertedUserFromUserCache = usersServiceCache.userCache(user);
		assertEquals(user.getId(), typeConvertedUserFromUserCache.getId());
		assertEquals(user.getName(), typeConvertedUserFromUserCache.getName());
		assertEquals(user.getEmail(), typeConvertedUserFromUserCache.getEmail());
		assertEquals(user.getPhoneno(), typeConvertedUserFromUserCache.getPhoneno());
		assertEquals(user.getRole(), typeConvertedUserFromUserCache.getRole());
		assertEquals(user.getAddress(), typeConvertedUserFromUserCache.getAddress());
		assertEquals(user.getPassword(), typeConvertedUserFromUserCache.getPassword());
		assertEquals(user.isProfileCompleted(), typeConvertedUserFromUserCache.isProfileCompleted());
	}
	
	@Test
	void  userCacheReturnsNullTest() {
		var nullUserCache = usersServiceCache.userCache(null);
		assertNull(nullUserCache);
	}
	
	@Test
	void adminCacheReturnsValueTest() {
		var typeConvertedAdminFromAdminCache = usersServiceCache.adminCache(admin);
		assertEquals(admin.getId(), typeConvertedAdminFromAdminCache.getId());
		assertEquals(admin.getAdminName(), typeConvertedAdminFromAdminCache.getAdminName());
		assertEquals(admin.getEmail(), typeConvertedAdminFromAdminCache.getEmail());
		assertEquals(admin.getPhoneno(), typeConvertedAdminFromAdminCache.getPhoneno());
		assertEquals(admin.getRole(), typeConvertedAdminFromAdminCache.getRole());
		assertEquals(admin.getPassword(), typeConvertedAdminFromAdminCache.getPassword());
	}
	
	@Test
	void adminCacheReturnsNullTest() {
		var nullAdminCache = usersServiceCache.adminCache(null);
		assertNull(nullAdminCache);
	}
	
	@Test
	void findByWarmUpEmailReturnValueTest() {
		when(warmRepo.findByEmail(anyString())).thenReturn(warm);
		var exisitngWarm = usersServiceCache.findByWarmUpEmail(email);
		verify(warmRepo, times(1)).findByEmail(anyString());
		assertEquals(warm.getId(), exisitngWarm.getId());
		assertEquals(warm.getEmail(), exisitngWarm.getEmail());
		assertEquals(warm.getPassword(), exisitngWarm.getPassword());
	}
	
	@Test
	void findByWarmUpEmailReturnNullTest() {
		when(warmRepo.findByEmail(anyString())).thenReturn(null);
		var nullWarm = usersServiceCache.findByWarmUpEmail(email);
		verify(warmRepo, times(1)).findByEmail(anyString());
		assertNull(nullWarm);
	}
	
	@Test
	void updateUserProfileSuccessTest() {
		String newPhoneNo = "2365412563";
		Users currentUser = new Users();
	    currentUser.setId(id);
	    currentUser.setName(name);
	    currentUser.setEmail(email);
	    currentUser.setAddress(address);
	    currentUser.setPassword(password);
	    currentUser.setRole("USER");
	    currentUser.setProfileCompleted(false);
	    currentUser.setPhoneno(newPhoneNo);
	    
	    userCache.setPhoneno(newPhoneNo);
		
		when(userRepo.findById(anyLong())).thenReturn(user);
		doNothing().when(usersServiceCache).evictUserByPhone(anyString());
		when(userRepo.findByPhoneno(anyString())).thenReturn(null);
		when(userRepo.save(any(Users.class))).thenReturn(currentUser);
		doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));
		
		var updatedUser = usersServiceCache.updateUserProfile(currentUser);
		verify(userRepo, times(1)).findById(anyLong());
		verify(usersServiceCache, times(1)).evictUserByPhone(anyString());
		verify(userRepo, times(1)).findByPhoneno(anyString());
		verify(userRepo, times(1)).save(any(Users.class));
		verify(usersServiceCache, times(1)).userCache(any(Users.class));
		
		assertEquals(userCache.getId(), updatedUser.getId());
		assertEquals(user.getName(), updatedUser.getName());
		assertEquals(user.getEmail(), updatedUser.getEmail());
		assertEquals(newPhoneNo, updatedUser.getPhoneno());
		assertEquals(user.getRole(), updatedUser.getRole());
		assertEquals(user.getAddress(), updatedUser.getAddress());
		assertEquals(user.getPassword(), updatedUser.getPassword());
		assertEquals(user.isProfileCompleted(), updatedUser.isProfileCompleted());
	}
	
	@Test
	void updateUserProfileThrowsPhoneNumberAlreadyExistsExceptionTest() {
		
		Users other = new Users();
		other.setId(2L);
	    other.setPhoneno("2365412563");
		
		Users currentUser = new Users();
	    currentUser.setId(id);
	    currentUser.setEmail(email);
	    currentUser.setPhoneno("2365412563");
		
		when(userRepo.findById(anyLong())).thenReturn(user);
		doNothing().when(usersServiceCache).evictUserByPhone(anyString());
		when(userRepo.findByPhoneno(anyString())).thenReturn(other);
		
		assertThrows(PhoneNumberAlreadyExistsException.class, () -> usersServiceCache.updateUserProfile(currentUser));
		verify(usersServiceCache, times(1)).evictUserByPhone(anyString());
		verify(usersServiceCache, never()).userCache(any(Users.class));
		verify(userRepo, never()).save(any(Users.class));
	}
	
	@Test
	void updateUserProfilePhoneNoSameTest() {
		Users currentUser = new Users();
	    currentUser.setId(id);
	    currentUser.setName("Updated Name");
	    currentUser.setEmail(email);
	    currentUser.setAddress(address);
	    currentUser.setPassword(password);
	    currentUser.setRole("USER");
	    currentUser.setProfileCompleted(false);
	    currentUser.setPhoneno(phoneNo);
	    
	    when(userRepo.findById(anyLong())).thenReturn(user);	
	    when(userRepo.findByPhoneno(anyString())).thenReturn(user);
	    when(userRepo.save(any(Users.class))).thenReturn(currentUser);
	    doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));

	    usersServiceCache.updateUserProfile(currentUser);

	    verify(usersServiceCache, never()).evictUserByPhone(anyString());
	    verify(userRepo, times(1)).save(any(Users.class));
	}
	
	@Test
	void updateUserProfileExistingUserNullTest() {
		 Users currentUser = new Users();
		 currentUser.setId(id);
		 currentUser.setEmail(email);
		 currentUser.setPhoneno("2365412563");
		
		when(userRepo.findById(anyLong())).thenReturn(null);
		when(userRepo.findByPhoneno(anyString())).thenReturn(null);
		when(userRepo.save(any(Users.class))).thenReturn(currentUser);
	    doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));
	    
	    usersServiceCache.updateUserProfile(currentUser);

	    verify(usersServiceCache, never()).evictUserByPhone(anyString());
	    verify(userRepo, times(1)).save(any(Users.class));
		
	}
	
	@Test
	void updateUserProfileExistingUserPhoneNullTest() {
	    Users existingUser = new Users();
	    existingUser.setId(id);
	    existingUser.setEmail(email);
	    existingUser.setPhoneno(null);               

	    Users currentUser = new Users();
	    currentUser.setId(id);
	    currentUser.setEmail(email);
	    currentUser.setPhoneno("2365412563");

	    when(userRepo.findById(anyLong())).thenReturn(existingUser);
	    when(userRepo.findByPhoneno(anyString())).thenReturn(null);
	    when(userRepo.save(any(Users.class))).thenReturn(currentUser);
	    doReturn(userCache).when(usersServiceCache).userCache(any(Users.class));

	    usersServiceCache.updateUserProfile(currentUser);

	    verify(usersServiceCache, never()).evictUserByPhone(anyString());
	    verify(userRepo, times(1)).save(any(Users.class));
	}
	
}
package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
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
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.exception.PhoneNumberAlreadyExistsException;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.model.WarmUp;
import com.example.authservice.repository.AdminRepo;
import com.example.authservice.repository.UserRepo;
import com.example.authservice.service.UsersService;
import com.example.authservice.service.UsersServiceCache;

@ExtendWith(MockitoExtension.class)
class UsersServiceTest {
	
	@Mock private UserRepo userRepo;
	@Mock private AdminRepo adminRepo;
	@Mock private UsersServiceCache usersServiceCache;
	@Spy @InjectMocks private UsersService usersService;
	
	private Users user;
	private Admins admin;
	private UserCache userCache;
	private AdminCache adminCache;
	private String email;
	private long id;
	private String phoneNo;
	private WarmUp warm;
	
    @BeforeEach
	void init() {
    	phoneNo = "6541236541";
    	id = 1;
    	email = "Dummy@gmail.com";
    	
		user = new Users();
		user.setId(id);
		user.setEmail(email);
		user.setPhoneno(phoneNo);
		
		admin = new Admins();
		admin.setId(id);
		admin.setEmail(email);
		admin.setPhoneno(phoneNo);
		
		userCache = new UserCache();
		userCache.setId(id);
		userCache.setEmail(email);
		userCache.setPhoneno(phoneNo);
		
		adminCache = new AdminCache();
		adminCache.setId(id);
		adminCache.setEmail(email);
		adminCache.setPhoneno(phoneNo);
		
		warm = new WarmUp();
		warm.setId(id);
		warm.setEmail(email);
	}
    
	@Test
	void saveUserTest() {
		when(userRepo.save(any(Users.class))).thenReturn(user);
		var savedUser = usersService.saveUser(user);
		assertNotNull(savedUser);
		verify(userRepo, times(1)).save(any(Users.class));
	}
	
	@Test
	void saveAdminTest() {
		when(adminRepo.save(any(Admins.class))).thenReturn(admin);
		var savedAdmin = usersService.saveAdmin(admin);
		assertNotNull(savedAdmin);
		verify(adminRepo, times(1)).save(any(Admins.class));
	}
	
	@Test
	void getUserEntityTest() {
		when(userRepo.findByEmail(anyString())).thenReturn(user);
		var existingUser = usersService.getUserEntity(email);
		assertNotNull(existingUser);
		verify(userRepo, times(1)).findByEmail(anyString());
	}
	
	@Test
	void getUserEntityReturnNullTest() {
		when(userRepo.findByEmail(anyString())).thenReturn(null);
		var nullUser = usersService.getUserEntity(email);
		assertNull(nullUser);
		verify(userRepo, times(1)).findByEmail(anyString());
	}
	
	@Test
	void getadminEntityTest() {
		when(adminRepo.findByEmail(anyString())).thenReturn(admin);
		var existingAdmin = usersService.getAdminEntity(email);
		assertNotNull(existingAdmin);
		verify(adminRepo, times(1)).findByEmail(anyString());
	}
	
	@Test
	void getadminEntityReturnNullTest() {
		when(adminRepo.findByEmail(anyString())).thenReturn(null);
		var nullAdmin = usersService.getAdminEntity(email);
		assertNull(nullAdmin);
		verify(adminRepo, times(1)).findByEmail(anyString());
	}
	
	@Test
	void getUserByIdTest() {
		when(usersServiceCache.getUserById(anyLong())).thenReturn(userCache);
		var existingUser = usersService.getUserById(id);
		assertNotNull(existingUser);
		verify(usersServiceCache, times(1)).getUserById(anyLong());
	}
	
	@Test
	void getUserByIdReturnNullTest() {
		when(usersServiceCache.getUserById(anyLong())).thenReturn(null);
		var existingUser = usersService.getUserById(id);
		assertNull(existingUser);
		verify(usersServiceCache, times(1)).getUserById(anyLong());
	}
	
	@Test
	void getUserByPhoneNoTest() {
		when(usersServiceCache.getUserByPhoneNo(anyString())).thenReturn(userCache);
		var existingUser = usersService.getUserByPhoneNo(phoneNo);
		assertNotNull(existingUser);
		verify(usersServiceCache, times(1)).getUserByPhoneNo(anyString());
	}
	
	@Test
	void getUserByPhoneNoReturnNullTest() {
		when(usersServiceCache.getUserByPhoneNo(anyString())).thenReturn(null);
		var nullUser = usersService.getUserByPhoneNo(phoneNo);
		assertNull(nullUser);
		verify(usersServiceCache, times(1)).getUserByPhoneNo(anyString());
	}
	
	@Test
	void getAdminByPhoneNoTest() {
		when(usersServiceCache.getAdminByPhoneNo(anyString())).thenReturn(adminCache);
		var existingAdmin = usersService.getAdminByPhoneNo(phoneNo);
		assertNotNull(existingAdmin);
		verify(usersServiceCache, times(1)).getAdminByPhoneNo(anyString());
	}
	
	@Test
	void getAdminByPhoneNoReturnNullTest() {
		when(usersServiceCache.getAdminByPhoneNo(anyString())).thenReturn(null);
		var nullAdmin = usersService.getAdminByPhoneNo(phoneNo);
		assertNull(nullAdmin);
		verify(usersServiceCache, times(1)).getAdminByPhoneNo(anyString());
	}
	
	@Test
	void getUserTest() {
		when(usersServiceCache.getUser(anyString())).thenReturn(userCache);
		var existingUser = usersService.getUser(email);
		assertNotNull(existingUser);
		verify(usersServiceCache, times(1)).getUser(anyString());
	}
	
	@Test
	void getUserReturnNullTest() {
		when(usersServiceCache.getUser(anyString())).thenReturn(null);
		var nullUser = usersService.getUser(email);
		assertNull(nullUser);
		verify(usersServiceCache, times(1)).getUser(anyString());
	}
	
	@Test
	void getAdminTest() {
		when(usersServiceCache.getAdmin(anyString())).thenReturn(adminCache);
		var existingAdmin = usersService.getAdmin(email);
		assertNotNull(existingAdmin);
		verify(usersServiceCache, times(1)).getAdmin(anyString());
	}
	
	@Test
	void getAdminReturnNullTest() {
		when(usersServiceCache.getAdmin(anyString())).thenReturn(null);
		var nullAdmin = usersService.getAdmin(email);
		assertNull(nullAdmin);
		verify(usersServiceCache, times(1)).getAdmin(anyString());
	}
	
	@Test
	void updateUserProfileSuccessTest() {
		when(usersServiceCache.updateUserProfile(any(Users.class))).thenReturn(userCache);
		var updatedUser = usersService.updateUserProfile(user);
		assertNotNull(updatedUser);
		verify(usersServiceCache, times(1)).updateUserProfile(any(Users.class));
	}
	
	@Test
	void updateUserProfileThrowsPhoneNumberAlreadyExistsExceptionTest() {
		when(usersServiceCache.updateUserProfile(any(Users.class)))
			.thenThrow(new PhoneNumberAlreadyExistsException("Phone number already exists"));
		assertThrows(PhoneNumberAlreadyExistsException.class, () -> usersService.updateUserProfile(user));
		verify(usersServiceCache, times(1)).updateUserProfile(any(Users.class));
	}
	
	@Test
	void deleteByuserEmailSuccessTest() {
		when(usersServiceCache.deleteByUserEmail(anyString())).thenReturn(user);
		var deletedUser = usersService.deleteByUserEmail(email);
		assertNotNull(deletedUser);
		verify(usersServiceCache, times(1)).deleteByUserEmail(anyString());
	}
	
	@Test
	void deleteByuserEmailReturnNullTest() {
		when(usersServiceCache.deleteByUserEmail(anyString())).thenReturn(null);
		var nullUser = usersService.deleteByUserEmail(email);
		assertNull(nullUser);
		verify(usersServiceCache, times(1)).deleteByUserEmail(anyString());
	}
	
	@Test
	void deleteByadminEmailSuccessTest() {
		when(usersServiceCache.deleteByAdminEmail(anyString())).thenReturn(admin);
		var deletedAdmin = usersService.deleteByAdminEmail(email);
		assertNotNull(deletedAdmin);
		verify(usersServiceCache, times(1)).deleteByAdminEmail(anyString());
	}
	
	@Test
	void deleteByadminEmailReturnNullTest() {
		when(usersServiceCache.deleteByAdminEmail(anyString())).thenReturn(null);
		var nullAdmin = usersService.deleteByAdminEmail(email);
		assertNull(nullAdmin);
		verify(usersServiceCache, times(1)).deleteByAdminEmail(anyString());
	}
	
	@Test
	void findByWarmUpEmailTest() {
		when(usersServiceCache.findByWarmUpEmail(anyString())).thenReturn(warm);
		var existingWarm = usersService.findByWarmUpEmail(email);
		assertNotNull(existingWarm);
		verify(usersServiceCache, times(1)).findByWarmUpEmail(anyString());
	}
	
	@Test
	void findByWarmUpEmailReturnsNullTest() {
		when(usersServiceCache.findByWarmUpEmail(anyString())).thenReturn(null);
		var nullWarm = usersService.findByWarmUpEmail(email);
		assertNull(nullWarm);
		verify(usersServiceCache, times(1)).findByWarmUpEmail(anyString());
	}
	
	@Test
	void loadByUsernameThrowsUsernameNotFoundExceptionTest() {
		doReturn(null).when(usersService).getUser(anyString());
		doReturn(null).when(usersService).getAdmin(anyString());
		doReturn(null).when(usersService).findByWarmUpEmail(anyString());
		
		assertThrows(UsernameNotFoundException.class, () -> usersService.loadUserByUsername(email));

	    verify(usersService, times(1)).getUser(anyString());
	    verify(usersService, times(1)).getAdmin(anyString());
	    verify(usersService, times(1)).findByWarmUpEmail(anyString());
	}
	
	@Test
	void loadByUsernameRoleUserTest() {
		doReturn(userCache).when(usersService).getUser(anyString());
		
		usersService.loadUserByUsername(email);
		verify(usersService, times(1)).getUser(anyString());
	}
	
	@Test
	void loadByUsernameRoleAdminTest() {
		doReturn(null).when(usersService).getUser(anyString());
		doReturn(adminCache).when(usersService).getAdmin(anyString());
		
		usersService.loadUserByUsername(email);
		verify(usersService, times(1)).getUser(anyString());
		verify(usersService, times(1)).getAdmin(anyString());
	}
	
	@Test
	void loadByUsernameRoleWarmTest() {
		doReturn(null).when(usersService).getUser(anyString());
		doReturn(null).when(usersService).getAdmin(anyString());
		doReturn(warm).when(usersService).findByWarmUpEmail(anyString());
		
		usersService.loadUserByUsername(email);
		verify(usersService, times(1)).getUser(anyString());
		verify(usersService, times(1)).getAdmin(anyString());
		verify(usersService, times(1)).findByWarmUpEmail(anyString());
	}
	
}
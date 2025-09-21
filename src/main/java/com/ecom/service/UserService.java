package com.ecom.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

import com.ecom.model.UserDtls;

public interface UserService {

	public UserDtls saveUser(UserDtls user);

	public UserDtls getUserByEmail(String email);

	public List<UserDtls> getUsers(String role);

	public Boolean updateAccountStatus(Integer id, Boolean status);

	public void increaseFailedAttempt(UserDtls user);

	public void userAccountLock(UserDtls user);

	public boolean unlockAccountTimeExpired(UserDtls user);

	public void resetAttempt(int userId);

	public void updateUserResetToken(String email, String resetToken);
	
	public UserDtls getUserByToken(String token);
	
	public UserDtls updateUser(UserDtls user);
	
	public List<Integer> getProviderIdsByCategory(String category);
	
//	UserDtls getRandomAvailableServiceProvider(LocalDate date, LocalTime time);
	UserDtls getRandomAvailableServiceProvider(Integer userId, LocalDate date, LocalTime time);
	
	public UserDtls getRandomAvailableServiceProviderExcluding(LocalDate date, LocalTime time, Integer excludingProviderId);
	
	public void updateFcmToken(String email, String fcmtoken);

}

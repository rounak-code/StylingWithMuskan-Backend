package com.ecom.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecom.model.ProductOrder;
import com.ecom.model.ServiceProviderExpertise;
import com.ecom.model.UserDtls;
import com.ecom.repository.ProductOrderRepository;
import com.ecom.repository.ServiceProviderExpertiseRepository;
import com.ecom.repository.UserRepository;
import com.ecom.service.UserService;
import com.ecom.util.AppConstant;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private ServiceProviderExpertiseRepository serviceProviderExpertiseRepository;
	
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductOrderRepository orderRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;


	@Override
	public UserDtls saveUser(UserDtls user) {
		user.setRole("ROLE_USER");
		user.setIsEnable(true);
		user.setAccountNonLocked(true);
		user.setFailedAttempt(0);

		String encodePassword = passwordEncoder.encode(user.getPassword());
		user.setPassword(encodePassword);
		UserDtls saveUser = userRepository.save(user);
		return saveUser;
	}

	@Override
	public UserDtls getUserByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	@Override
	public List<UserDtls> getUsers(String role) {
		return userRepository.findByRole(role);
	}

	@Override
	public Boolean updateAccountStatus(Integer id, Boolean status) {

		Optional<UserDtls> findByuser = userRepository.findById(id);

		if (findByuser.isPresent()) {
			UserDtls userDtls = findByuser.get();
			userDtls.setIsEnable(status);
			userRepository.save(userDtls);
			return true;
		}

		return false;
	}

	@Override
	public void increaseFailedAttempt(UserDtls user) {
		int attempt = user.getFailedAttempt() + 1;
		user.setFailedAttempt(attempt);
		userRepository.save(user);
	}

	@Override
	public void userAccountLock(UserDtls user) {
		user.setAccountNonLocked(false);
		user.setLockTime(new Date());
		userRepository.save(user);
	}

	@Override
	public boolean unlockAccountTimeExpired(UserDtls user) {

		long lockTime = user.getLockTime().getTime();
		long unLockTime = lockTime + AppConstant.UNLOCK_DURATION_TIME;

		long currentTime = System.currentTimeMillis();

		if (unLockTime < currentTime) {
			user.setAccountNonLocked(true);
			user.setFailedAttempt(0);
			user.setLockTime(null);
			userRepository.save(user);
			return true;
		}

		return false;
	}

	@Override
	public void resetAttempt(int userId) {

	}

	@Override
	public void updateUserResetToken(String email, String resetToken) {
		UserDtls findByEmail = userRepository.findByEmail(email);
		findByEmail.setResetToken(resetToken);
		userRepository.save(findByEmail);
	}

	@Override
	public UserDtls getUserByToken(String token) {
		return userRepository.findByResetToken(token);
	}

	@Override
	public UserDtls updateUser(UserDtls user) {
		return userRepository.save(user);
	}
	
	@Override
	public UserDtls getRandomAvailableServiceProvider(Integer userId,LocalDate date, LocalTime time) {
	    // Fetch all available service providers
	    List<UserDtls> availableProviders = userRepository.findAllAvailableServiceProviders();

	    // Create a list to hold available providers
	    List<UserDtls> available = new ArrayList<>();

	    // Iterate through the available providers and check their booking status
	    for (UserDtls provider : availableProviders) {
	        // Check if the provider is booked at the given time
	        List<ProductOrder> orders = orderRepository.findByServiceProvider_IdAndDate(provider.getId(), date);
	        boolean isBooked = orders.stream().anyMatch(order -> order.getTime().equals(time));
	        
	        if (!isBooked) {
	            available.add(provider); // Add to the list if not booked
	        }
	    }

	    // Select a random available provider
	    if (!available.isEmpty()) {
	        Random random = new Random();
	        return available.get(random.nextInt(available.size()));
	    }

	    return null; // No provider available for the selected time
	}
//	last change 19/02/2025
//	@Override
//	public UserDtls getRandomAvailableServiceProvider(LocalDate date, LocalTime time) {
//		// Fetch all available service providers
//		List<UserDtls> availableProviders = userRepository.findAllAvailableServiceProviders();
//		
//		// Create a list to hold available providers
//		List<UserDtls> available = new ArrayList<>();
//		
//		// Iterate through the available providers and check their booking status
//		for (UserDtls provider : availableProviders) {
//			// Check if the provider is booked at the given time
//			List<ProductOrder> orders = orderRepository.findByServiceProvider_IdAndDate(provider.getId(), date);
//			boolean isBooked = orders.stream().anyMatch(order -> order.getTime().equals(time));
//			
//			if (!isBooked) {
//				available.add(provider); // Add to the list if not booked
//			}
//		}
//		
//		// Select a random available provider
//		if (!available.isEmpty()) {
//			Random random = new Random();
//			return available.get(random.nextInt(available.size()));
//		}
//		
//		return null; // No provider available for the selected time
//	}
	
	@Override
	public UserDtls getRandomAvailableServiceProviderExcluding(LocalDate date, LocalTime time, Integer excludingProviderId) {
		// Fetch all available service providers
	    List<UserDtls> availableProviders = userRepository.findAllAvailableServiceProviders();

	 // Create a list to hold available providers
	    List<UserDtls> available = new ArrayList<>();
	    
	 // Iterate through the available providers and check their booking status
	    for (UserDtls provider : availableProviders) {
	        // Check if the provider is booked at the given time
	        List<ProductOrder> orders = orderRepository.findByServiceProvider_IdAndDate(provider.getId(), date);
	        boolean isBooked = orders.stream().anyMatch(order -> order.getTime().equals(time));
	        
	        if (!isBooked) {
	            available.add(provider); // Add to the list if not booked
	        }
	    }
	    
	    // Filter out the rejecting service provider
	    availableProviders.removeIf(provider -> provider.getId().equals(excludingProviderId));

	    // Return a random provider if any are left
	    if (!availableProviders.isEmpty()) {
	        return availableProviders.get(new Random().nextInt(availableProviders.size()));
	    }

	    return null; // No available provider found
	}


	@Override
	public void updateFcmToken(String email, String fcmtoken) {
		 UserDtls user = userRepository.findByEmail(email);
	        if (user != null) {
	            user.setFcmToken(fcmtoken);  // Set the FCM token
	            userRepository.save(user);  // Save the updated user to the database
	        }
	}

	@Override
	public List<Integer> getProviderIdsByCategory(String category) {
	    return serviceProviderExpertiseRepository.findByCategory(category)
	            .stream()
	            .map(ServiceProviderExpertise::getProviderId)
	            .collect(Collectors.toList());
	}


//	public UserDtls getRandomAvailableServiceProvider(LocalDate date, LocalTime time) {
//	    // Fetch all available service providers
//	    List<UserDtls> availableProviders = userRepository.findAllAvailableServiceProviders();
//
//	    // Filter out service providers that are already booked for the given time slot
//	    availableProviders.removeIf(provider -> orderService.isServiceProviderBooked(provider.getId(), date, time));
//
//	    if (!availableProviders.isEmpty()) {
//	        // Select a random available provider
//	        Random random = new Random();
//	        return availableProviders.get(random.nextInt(availableProviders.size()));
//	    }
//
//	    return null; // No provider available for the selected time
//	}


}

package com.ecom.mobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecom.model.UserDtls;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService1 {

	@Autowired
	private UserRepository1 userRepository;

	@Autowired
	private JwtUtil jwtUtil;

	private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

//	public String registerUser(UserDtls user) {
//		user.setRole("ROLE_USER");
//		user.setIsEnable(true);
//		user.setAccountNonLocked(true);
//		user.setFailedAttempt(0);
//		user.setPassword(passwordEncoder.encode(user.getPassword()));
//		userRepository.save(user);
//		return "User registered successfully";
//	}
	public String registerUser(UserDtls user) {
	    // Check if email already exists
	    if (userRepository.existsByEmail(user.getEmail())) {
	        return "Email already exists. Please use a different email.";
	    }

	    // Check if mobile number already exists
	    if (userRepository.existsByMobileNumber(user.getMobileNumber())) {
	        return "Mobile number already exists. Please use a different mobile number.";
	    }

	    // If both are unique, proceed with registration
	    user.setRole("ROLE_USER");
	    user.setIsEnable(true);
	    user.setAccountNonLocked(true);
	    user.setFailedAttempt(0);
	    user.setPassword(passwordEncoder.encode(user.getPassword()));
	    userRepository.save(user);

	    return "User registered successfully";
	}

//    public String loginUser(String mobileNumber, String password,String fcmToken) {
//        Optional<UserDtls> user = userRepository.findByMobileNumber(mobileNumber);
//        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
//            return jwtUtil.generateToken(mobileNumber);
//        }
//        throw new RuntimeException("Invalid mobile number or password");
//    }
//    public ResponseEntity<Map<String, Object>> loginUser(String mobileNumber, String password, String fcmToken) {
//        Optional<UserDtls> user = userRepository.findByMobileNumber(mobileNumber);
//        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
//            // Get user role
//            String userRole = user.get().getRole(); // Assuming getRole() returns the role of the user
//            String token = jwtUtil.generateToken(mobileNumber);
//
//            // Create JWT token with additional claims
//            Map<String, Object> claims = new HashMap<>();
//            claims.put("token", token);
//            claims.put("role", userRole);
//
//            // Add fcmToken to the user's record if needed
//            user.get().setFcmToken(fcmToken);
//            userRepository.save(user.get());
//
//            return ResponseEntity.ok(claims); // Return claims in ResponseEntity
//        }
//        throw new RuntimeException("Invalid mobile number or password");
//    }

	public ResponseEntity<Map<String, Object>> loginUser(String identifier, String password, String fcmToken) {
		Optional<UserDtls> user;
		String mobilenumber;
		// Determine if the identifier is an email or mobile number
		if (identifier.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$")) {
			// Identifier is an email
			user = userRepository.findByEmail(identifier); // Assume findByEmail() is implemented
			mobilenumber = user.get().getMobileNumber();
		} else if (identifier.matches("^\\d{10}$")) {
			// Identifier is a mobile number
			user = userRepository.findByMobileNumber(identifier);
			mobilenumber = identifier;

		} else {
			throw new RuntimeException("Invalid email or mobile number format");
		}

		if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
			// Get user role
			String userRole = user.get().getRole();
			String token = jwtUtil.generateToken(mobilenumber);

			// Create JWT token with additional claims
			Map<String, Object> claims = new HashMap<>();
			claims.put("token", token);
			claims.put("role", userRole);

			// Add fcmToken to the user's record if needed
			if (fcmToken != null) {
				user.get().setFcmToken(fcmToken);
				userRepository.save(user.get());
			}

			return ResponseEntity.ok(claims);
		}

		throw new RuntimeException("Invalid email/mobile number or password");
	}

	public void logoutUser(String token) {
		// TODO Auto-generated method stub

	}

}

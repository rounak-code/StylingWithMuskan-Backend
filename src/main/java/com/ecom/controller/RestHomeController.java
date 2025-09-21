package com.ecom.controller;

import com.ecom.model.Category;
import com.ecom.model.UserDtls;
import com.ecom.repository.UserRepository;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.UserService;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RestHomeController {

	@Autowired
	private UserService userService;

	@Autowired
	private CartService cartService;

	@Autowired
	private CategoryService categoryService;

	@GetMapping("/user/details")
	public ResponseEntity<Map<String, Object>> getUserDetails(Principal principal) {
		Map<String, Object> response = new HashMap<>();
		if (principal != null) {
			String email = principal.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			response.put("user", userDtls);

			Integer countCart = cartService.getCountCart(userDtls.getId());
			response.put("countCart", countCart);
		}

		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
		response.put("categories", allActiveCategory);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/login")
	public ResponseEntity<String> login() {
		// If successful, return a response that indicates success for mobile
		return ResponseEntity.ok("Login successful. Redirecting to home screen.");
	}
//	@PostMapping("/login")
//	public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
//	    try {
//	        // Authenticate using username and password from request
//	        Authentication authentication = AuthenticationManager.authenticate(
//	            new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
//	        
//	        // Generate token after successful authentication
//	        String token = tokenService.generateToken(authentication);
//	        
//	        // Response map with token and success message
//	        Map<String, Object> response = new HashMap<>();
//	        response.put("message", "Login successful");
//	        response.put("token", token);
//	        
//	        return ResponseEntity.ok(response);
//	        
//	    } catch (AuthenticationException e) {
//	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
//	    }
//	}
//	@PostMapping("/auth/login")
//	public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest loginRequest) {
//	    Authentication authentication = authenticationManager.authenticate(
//	            new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
//	    );
//
//	    SecurityContextHolder.getContext().setAuthentication(authentication);
//	    UserDtls user = (UserDtls) authentication.getPrincipal();
//	    String jwtToken = jwtTokenService.generateToken(user);
//
//	    Map<String, String> response = new HashMap<>();
//	    response.put("token", jwtToken);
//	    return ResponseEntity.ok(response);
//	}

	
}

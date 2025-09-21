package com.ecom.mobile;

import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import com.ecom.model.Cart;
import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;
import com.ecom.model.TimeSlotDTO;
import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.FirebaseService;
import com.ecom.service.OrderService;
import com.ecom.service.TimeSlotService;
import com.ecom.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private UserService1 userService;
	@Autowired
	private UserService userService2;
	@Autowired
	private CartService cartService;
	@Autowired
	private AuthService authService;

	@Autowired
	private OrderService orderService;
	@Autowired
	private TimeSlotService timeSlotService;
	@Autowired
	private UserRepository1 userRepository;

	@Autowired
	private FirebaseService firebaseService;

//    @PostMapping("/register")
//    public String registerUser(@RequestBody UserDtls user) {
//        return userService.registerUser(user);
//    }
	@PostMapping("/register")
	public ResponseEntity<String> registerUser(@RequestBody UserDtls user) {
		String responseMessage = userService.registerUser(user);
		if (responseMessage.equals("User registered successfully")) {
			return ResponseEntity.ok(responseMessage);
		} else {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(responseMessage); // Return 409 Conflict for existing
																						// user
		}
	}

//    @PostMapping("/login")
//    public String loginUser(@RequestParam String mobileNumber, @RequestParam String password,@RequestParam(required = false) String fcmToken) {
//        return userService.loginUser(mobileNumber, password,fcmToken);
//    }
//    @PostMapping("/login")
//    public ResponseEntity<Map<String, Object>> loginUser(
//            @RequestParam String mobileNumber,
//            @RequestParam String password,
//            @RequestParam(required = false) String fcmToken) {
//        return userService.loginUser(mobileNumber, password, fcmToken);
//    }
//    @PostMapping("/loginByEmailId")
//    public ResponseEntity<Map<String, Object>> loginUserByEmailId(
//    		@RequestParam String emailId,
//    		@RequestParam String password,
//    		@RequestParam(required = false) String fcmToken) {
//    	return userService.loginUser(emailId, password, fcmToken);
//    }
//    
	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> loginUser(@RequestParam String identifier, // Can be email or mobile
			@RequestParam String password, @RequestParam(required = false) String fcmToken) {
		return userService.loginUser(identifier, password, fcmToken);
	}

	@PostMapping("/logout")
	public ResponseEntity<String> logoutUser(@RequestHeader("Authorization") String token) {
		userService.logoutUser(token);
		return ResponseEntity.ok("User logged out successfully");
	}

//    @GetMapping("/user")
//    public ResponseEntity<?> getLoggedInUserDetails(HttpServletRequest request) {
//        // Get authenticated user
//        UserDtls loginUser = authService.getAuthenticatedUser(request);
//
//        // Return user details
//        return ResponseEntity.ok(loginUser);
//    }
	@GetMapping("/user")
	public ResponseEntity<?> getLoggedInUserDetails(HttpServletRequest request) {
		// Get authenticated user
		UserDtls loginUser = authService.getAuthenticatedUser(request);

		// Return filtered data as a Map or an anonymous object
		Map<String, Object> response = new HashMap<>();
		response.put("id", loginUser.getId());
		response.put("name", loginUser.getName());
		response.put("email", loginUser.getEmail());
		response.put("mobileNumber", loginUser.getMobileNumber());
		response.put("profileImage", loginUser.getProfileImage());
		response.put("bio", loginUser.getBio());

		// Return the filtered user details
		return ResponseEntity.ok(response);
	}

	@PostMapping("/update-profile")
	public ResponseEntity<Map<String, Object>> updateProfile(@RequestParam("email") String email,
			@RequestParam("name") String name, @RequestParam("mobileNumber") String mobileNumber,
			@RequestParam("bio") String bio, @RequestParam(value = "file", required = false) MultipartFile file,
			HttpServletRequest request) {

		Map<String, Object> response = new HashMap<>();
		try {
//            // Fetch the existing user from the database using their email
//            UserDtls existingUser = userService.getUserByEmail(email);
			// Get authenticated user
			UserDtls existingUser = authService.getAuthenticatedUser(request);

			if (existingUser != null) {
				// Handle image name
				String imageName = (file != null && !file.isEmpty()) ? file.getOriginalFilename()
						: existingUser.getProfileImage();
				existingUser.setProfileImage(imageName);

				// Update other fields
				existingUser.setName(name);
				existingUser.setMobileNumber(mobileNumber);
				existingUser.setBio(bio);

				// Update the user in the database
				UserDtls updatedUser = userService2.updateUser(existingUser);

				if (updatedUser != null) {
					// Save the uploaded file if provided
					if (file != null && !file.isEmpty()) {
						String uploadDir = "/home/ubuntu/uploads/images/profile"; // Adjust as per your directory
						File directory = new File(uploadDir);

						// Create the directory if it does not exist
						if (!directory.exists()) {
							directory.mkdirs();
						}

						Path path = Paths.get(uploadDir, imageName);
						Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
					}

					// Prepare success response
					response.put("message", "Profile updated successfully");
					response.put("updatedUser", updatedUser); // Include updated user details if needed
					return ResponseEntity.ok(response);
				} else {
					response.put("error", "Something went wrong while updating the profile");
					return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
				}
			} else {
				response.put("error", "User not found");
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
			}
		} catch (IOException e) {
			response.put("error", "Error while uploading the file: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		} catch (Exception e) {
			response.put("error", "An unexpected error occurred: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

//	@GetMapping("/cart")
//	public ResponseEntity<?> getCartDetails(HttpServletRequest request) {
//		try {
//			// Get logged-in user
//			UserDtls user = authService.getAuthenticatedUser(request);
//
//			// Fetch carts for the user
//			List<Cart> carts = cartService.getCartsByUser(user.getId());
//
//			// Prepare response
//			Map<String, Object> response = new HashMap<>();
//			response.put("carts", carts);
//
//			// Calculate total order price if carts are not empty
//			if (!carts.isEmpty()) {
//				Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
//				response.put("totalOrderPrice", totalOrderPrice);
//			}
//
//			// Return the response
//			return ResponseEntity.ok(response);
//
//		} catch (UnauthorizedException e) {
//			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
//		} catch (Exception e) {
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
//		}
//	}

	@GetMapping("/cart")
	public ResponseEntity<?> getCartDetails(HttpServletRequest request) {
	    try {
	        // Get logged-in user
	        UserDtls user = authService.getAuthenticatedUser(request);

	        // Fetch carts for the user
	        List<Cart> carts = cartService.getCartsByUser(user.getId());

	        // Prepare response: Map only required details
	        List<Map<String, Object>> cartDetails = carts.stream().map(cart -> {
	            Map<String, Object> cartDetail = new HashMap<>();
	            cartDetail.put("id", cart.getId());
	            cartDetail.put("product", cart.getProduct());
	            cartDetail.put("quantity", cart.getQuantity());
	            cartDetail.put("totalPrice", cart.getTotalPrice());
	            return cartDetail;
	        }).toList();

	        // Calculate total order price if carts are not empty
	        Double totalOrderPrice = carts.isEmpty() ? 0.0 : carts.get(carts.size() - 1).getTotalOrderPrice();

	        // Build the final response
	        Map<String, Object> response = new HashMap<>();
	        response.put("carts", cartDetails);
	        response.put("totalOrderPrice", totalOrderPrice);

	        // Return the response
	        return ResponseEntity.ok(response);

	    } catch (UnauthorizedException e) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
	    }
	}

	
//    @GetMapping("/user-orders")
//    public ResponseEntity<?> getUserOrders(HttpServletRequest request) {
//        // Get authenticated user
//        UserDtls loginUser = authService.getAuthenticatedUser(request);
//
//        // Fetch orders by user ID
//        List<ProductOrder> ordersInfo = orderService.getOrdersByUser(loginUser.getId());
//
//        // Prepare a list of required details
//        List<Map<String, Object>> ordersResponse = new ArrayList<>();
//
//        for (ProductOrder order : ordersInfo) {
//            Map<String, Object> orderDetails = new HashMap<>();
//            orderDetails.put("orderId", order.getOrderId());
//            orderDetails.put("orderDate", order.getOrderDate());
//            orderDetails.put("productTitle", order.getProduct() != null ? order.getProduct().getTitle() : "No product");
//            orderDetails.put("serviceProviderName", 
//                order.getServiceProvider() != null ? order.getServiceProvider().getName() : "No service provider");
//            orderDetails.put("quantity", order.getQuantity());
//            orderDetails.put("price", order.getPrice());
//            orderDetails.put("totalPrice", order.getQuantity() * order.getPrice());
//            orderDetails.put("date", order.getDate());
//            orderDetails.put("time", order.getTime());
//            orderDetails.put("otp", order.getOtp());
//            orderDetails.put("status", order.getStatus());
//            
//            ordersResponse.add(orderDetails);
//        }
//
//        // Return the response
//        return ResponseEntity.ok(ordersResponse);
//    }
	@GetMapping("/user-orders")
	public ResponseEntity<?> getUserOrders(HttpServletRequest request) {
		// Get authenticated user
		UserDtls loginUser = authService.getAuthenticatedUser(request);
		if (loginUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
		}

		// Fetch orders by user ID
		List<ProductOrder> ordersInfo = orderService.getOrdersByUser(loginUser.getId());
		if (ordersInfo.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No orders found for the user");
		}

		// Prepare a list of required details
		List<Map<String, Object>> ordersResponse = new ArrayList<>();

		for (ProductOrder order : ordersInfo) {
			Map<String, Object> orderDetails = new HashMap<>();
			orderDetails.put("orderId", order.getOrderId());
			orderDetails.put("orderDate", order.getOrderDate());
			orderDetails.put("productTitle", order.getProduct() != null ? order.getProduct().getTitle() : "No product");
			orderDetails.put("serviceProviderName",
					order.getServiceProvider() != null ? order.getServiceProvider().getName() : "No service provider");
			orderDetails.put("quantity", order.getQuantity());
			orderDetails.put("price", order.getPrice());
			orderDetails.put("totalPrice", order.getQuantity() * order.getPrice());
			orderDetails.put("date", order.getDate());
			orderDetails.put("time", order.getTime());
			orderDetails.put("otp", order.getOtp());
			orderDetails.put("status", order.getStatus());
			orderDetails.put("username", order.getUser().getName());
			orderDetails.put("Id", order.getId());
			orderDetails.put("image", order.getProduct().getImage());
//            orderDetails.put("Id", order.getServiceProvider().getMobileNumber());
			orderDetails.put("serviceProviderMobile",
					order.getServiceProvider() != null ? order.getServiceProvider().getMobileNumber()
							: "No mobile number");

			ordersResponse.add(orderDetails);
		}

		System.out.println(ordersResponse); // Debugging log
		return ResponseEntity.ok(ordersResponse);
	}

	@GetMapping("/appointments")
	public ResponseEntity<?> getAppointments(HttpServletRequest request) {
		try {
			// Get authenticated user
			UserDtls loginUser = authService.getAuthenticatedUser(request);

			// Get the service provider ID from the logged-in user (Assuming that the user
			// is a service provider)
			Integer serviceProviderId = loginUser.getId();

			// Fetch orders by service provider ID
			List<ProductOrder> allOrders = orderService.getAllOrders().stream()
					.filter(order -> order.getServiceProvider() != null
							&& order.getServiceProvider().getId().equals(serviceProviderId))
					.collect(Collectors.toList());

			// Prepare response data
			List<Map<String, Object>> ordersResponse = new ArrayList<>();
			for (ProductOrder order : allOrders) {
				Map<String, Object> orderDetails = new HashMap<>();
				orderDetails.put("orderId", order.getOrderId());
				orderDetails.put("orderDate", order.getOrderDate());
				orderDetails.put("productTitle",
						order.getProduct() != null ? order.getProduct().getTitle() : "No product");
				orderDetails.put("serviceProviderName",
						order.getServiceProvider() != null ? order.getServiceProvider().getName()
								: "No service provider");
				orderDetails.put("quantity", order.getQuantity());
				orderDetails.put("price", order.getPrice());
				orderDetails.put("totalPrice", order.getQuantity() * order.getPrice());
				orderDetails.put("date", order.getDate());
				orderDetails.put("time", order.getTime());
				orderDetails.put("status", order.getStatus());
				orderDetails.put("name", order.getUser().getName());
				orderDetails.put("address", order.getUser().getAddress());
				orderDetails.put("id", order.getId());
				orderDetails.put("mobile", order.getUser().getMobileNumber());
				System.out.println(order.getId());

				ordersResponse.add(orderDetails);
			}

			// Return the list of appointments (orders) as a response
			return ResponseEntity.ok(ordersResponse);

		} catch (Exception e) {
			// Handle exception
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching the appointments: " + e.getMessage());
		}
	}

//    @GetMapping("/direction/{id}")
//    public ResponseEntity<Map<String, Double>> getPathDirection(@PathVariable Integer id) {
//        // Fetch the order by ID or throw an exception if not found
//        ProductOrder order = orderService.getOrderById(id)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
//
//        // Fetch the customer's latitude and longitude
//        Double customerLatitude = order.getOrderAddress().getLatitude();
//        Double customerLongitude = order.getOrderAddress().getLongitude();
//        String customerAddress = order.getOrderAddress().getAddress();
//        // Prepare response
//        Map<String, Double> response = new HashMap<>();
//        response.put("customerLatitude", customerLatitude);
//        response.put("customerLongitude", customerLongitude);
//        response.put("customerAddress", customerAddress);
//
//        return ResponseEntity.ok(response);
//    }
	@GetMapping("/direction/{id}")
	public ResponseEntity<Map<String, Object>> getPathDirection(@PathVariable Integer id) {
		// Fetch the order by ID or throw an exception if not found
		ProductOrder order = orderService.getOrderById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

		// Fetch the customer's latitude, longitude, and address
		Double customerLatitude = order.getOrderAddress().getLatitude();
		Double customerLongitude = order.getOrderAddress().getLongitude();
		String customerAddress = order.getOrderAddress().getAddress();

		// Prepare response
		Map<String, Object> response = new HashMap<>();
		response.put("customerLatitude", customerLatitude);
		response.put("customerLongitude", customerLongitude);
		response.put("customerAddress", customerAddress);

		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/validate")
	public ResponseEntity<?> validation(HttpServletRequest request) {
		try {
			// Get authenticated user
			UserDtls loginUser = authService.getAuthenticatedUser(request);

			// Get the service provider ID from the logged-in user (Assuming that the user
			// is a service provider)
			String role = loginUser.getRole();

			Map<String, Object> response = new HashMap<>();
			response.put("role", role);
			// Return the list of appointments (orders) as a response
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			// Handle exception
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching role: " + e.getMessage());
		}
	}

	@PostMapping("/update-appointment-status")
	public ResponseEntity<Map<String, Object>> updateAppointmentStatus(@RequestParam("id") Integer id,
			@RequestParam("status") String status) {

		// Create a response map to hold the response data
		Map<String, Object> response = new HashMap<>();

		// Fetch the ProductOrder using the id
		Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);

		if (optionalOrder.isPresent()) {
			ProductOrder order = optionalOrder.get();

			// Update the status
			order.setStatus(status);
			orderService.save(order);

			// Send notification to the customer if the status is 'Confirmed'
			if ("Confirmed".equalsIgnoreCase(status)) {
				// Assuming ProductOrder has a user reference (who booked the service)
				UserDtls customer = order.getUser();
				String customerFcmToken = customer.getFcmToken();

				if (customerFcmToken != null) {
					firebaseService.sendNotificationStop(customerFcmToken, "Booking Accepted",
							"Your booking has been accepted by the service provider.");
				}
			}

			// Prepare success response
			response.put("message", "Appointment status updated successfully.");
			return ResponseEntity.status(HttpStatus.OK).body(response);
		} else {
			// Appointment not found
			response.put("error", "Order not found.");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		}
	}
	@PostMapping("/cancel-appointment")
	public ResponseEntity<Map<String, Object>> cancelAppointment(@RequestParam("id") Integer id) {
	    // Create a response map to hold the response data
	    Map<String, Object> response = new HashMap<>();

	    // Fetch the ProductOrder using the id
	    Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);

	    if (optionalOrder.isPresent()) {
	        ProductOrder order = optionalOrder.get();

	        // Update the status to 'Cancelled'
	        order.setStatus("Cancelled");
	        orderService.save(order);

	        // Send notification to the customer if the status is 'Cancelled'
	        UserDtls customer = order.getUser();
	        String customerFcmToken = customer.getFcmToken();

	        if (customerFcmToken != null) {
	            firebaseService.sendNotificationStop(customerFcmToken, "Booking Cancelled",
	                    "Your booking has been cancelled by the service provider.");
	        }

	        // Prepare success response
	        response.put("message", "Appointment cancelled successfully.");
	        return ResponseEntity.status(HttpStatus.OK).body(response);
	    } else {
	        // Appointment not found
	        response.put("error", "Order not found.");
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	    }
	}


	@PostMapping("/verify-otp")
	public ResponseEntity<Map<String, Object>> verifyOtp(@RequestParam("id") Integer appointmentId,
			@RequestParam("otp") String enteredOtp) {

		// Create a response map to hold the response data
		Map<String, Object> response = new HashMap<>();

		// Fetch the appointment/order by ID
		Optional<ProductOrder> appointmentOpt = orderService.getOrderById(appointmentId);

		if (appointmentOpt.isPresent()) {
			ProductOrder appointment = appointmentOpt.get();

			// Check if the entered OTP matches the stored OTP
			if (appointment.getOtp().equals(enteredOtp)) {
				appointment.setStatus("In Progress"); // Update status to 'Confirmed'
				orderService.save(appointment); // Save the updated order

				// Prepare success response
				response.put("message", "Appointment confirmed successfully!");
				return ResponseEntity.status(HttpStatus.OK).body(response);
			} else {
				// OTP mismatch
				response.put("error", "Invalid OTP. Please try again.");
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
			}
		} else {
			// Appointment not found
			response.put("error", "Appointment not found.");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		}
	}

	@PostMapping("/add")
	public ResponseEntity<?> addToCart(@RequestParam Integer pid, @RequestParam Integer uid) {
		try {
			Cart saveCart = cartService.saveCart(pid, uid);

			if (saveCart == null) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body(new ApiResponse("Product add to cart failed", false));
			}

			return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Product added to cart", true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("An error occurred", false));
		}
	}

	@GetMapping("/updateQuantity")
	public ResponseEntity<String> updateCartQuantity(@RequestParam String sy, @RequestParam Integer cid,
			HttpServletRequest request) {
		try {
			cartService.updateQuantity(sy, cid);
			return ResponseEntity.ok("Cart quantity updated successfully.");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Error updating cart quantity: " + e.getMessage());
		}
	}

//	@GetMapping("/page")
//	public ResponseEntity<?> getStartTimesPage(@RequestParam(value = "date", required = false) String date,
//			HttpServletRequest request) {
//
//		try {
//			List<TimeSlotDTO> startTimes;
//
//			// Determine time slots based on the provided date
//			if (date != null && !date.isEmpty()) {
//				LocalDate localDate = LocalDate.parse(date);
//				startTimes = timeSlotService.getAvailableSlots(localDate);
//
//				// Fetch existing bookings for the selected date
//				List<ProductOrder> bookings = orderService.getOrdersByDate(localDate);
//
//				// Get the total number of service providers
//				int totalServiceProviders = userRepository.countByRole("ROLE_SERVICEPROVIDER");
//
//				// Mark fully booked time slots as unavailable
//				for (TimeSlotDTO slot : startTimes) {
//					long bookedProvidersCount = bookings.stream()
//							.filter(booking -> slot.getStartTime().equals(booking.getTime())).count();
//
//					if (bookedProvidersCount >= totalServiceProviders) {
//						slot.setAvailable(false);
//					}
//				}
//			} else {
//				startTimes = timeSlotService.getAllSlots(); // Default behavior if no date is provided
//			}
////			 LocalDateTime now = LocalDateTime.now();
////			    LocalDateTime twoHoursLater = now.plusHours(2);
////			 // Assuming slot.getStartTime() returns a LocalTime or time string
////			    startTimes = startTimes.stream()
////			    	    .filter(slot -> {
////			    	        LocalTime slotTime = slot.getStartTime(); // Directly use the LocalTime object
////			    	        LocalDateTime slotStartTime = LocalDateTime.of(LocalDate.now(), slotTime); // Combine date and time
////
////			    	        return !slotStartTime.isBefore(now) && slotStartTime.isBefore(twoHoursLater);
////			    	    })
////			    	    .collect(Collectors.toList());
//			// Fetch user and cart details
//			// Get authenticated user
//			UserDtls user = authService.getAuthenticatedUser(request);
//			List<Cart> carts = cartService.getCartsByUser(user.getId());
//			Double orderPrice = 0.0;
//			Double totalOrderPrice = 0.0;
//
//			if (!carts.isEmpty()) {
//				orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
//				totalOrderPrice = orderPrice;
//			}
//			
//			
//
//			// Build response data
//			Map<String, Object> response = new HashMap<>();
//			response.put("selectedDate", date);
//			response.put("startTimes", startTimes);
////			response.put("carts", carts);
//			response.put("orderPrice", orderPrice);
//			response.put("totalOrderPrice", totalOrderPrice);
//
//			return ResponseEntity.ok(response);
//
//		} catch (Exception e) {
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//					.body("An error occurred while processing the request: " + e.getMessage());
//		}
//	}

	@GetMapping("/page")
	public ResponseEntity<?> getStartTimesPage(@RequestParam(value = "date", required = false) String date,
	                                           HttpServletRequest request) {
	    LocalDate localDate = null;

	    try {
	        List<TimeSlotDTO> startTimes;

	        // Use the desired timezone (e.g., Asia/Kolkata for IST)
	        ZoneId zoneId = ZoneId.of("Asia/Kolkata");
	        ZonedDateTime now = ZonedDateTime.now(zoneId);
	        LocalDate currentDate = now.toLocalDate();
	        LocalTime currentTime = now.toLocalTime();
	        LocalTime allowedStartTime = currentTime.plusHours(2); // Add a 2-hour buffer

	        // Check if the selected date is before the current date
	        if (date != null && !date.isEmpty()) {
	            localDate = LocalDate.parse(date);

	            if (localDate.isBefore(currentDate)) {
	                startTimes = null; // Set startTimes to null for past dates
	            } else {
	                startTimes = timeSlotService.getAvailableSlots(localDate);

	                // Fetch existing bookings for the selected date
	                List<ProductOrder> bookings = orderService.getOrdersByDate(localDate);

	                // Get the total number of service providers
	                int totalServiceProviders = userRepository.countByRole("ROLE_SERVICEPROVIDER");

	                // Mark fully booked time slots as unavailable
	                for (TimeSlotDTO slot : startTimes) {
	                    long bookedProvidersCount = bookings.stream()
	                            .filter(booking -> slot.getStartTime().equals(booking.getTime()))
	                            .count();

	                    if (bookedProvidersCount >= totalServiceProviders) {
	                        slot.setAvailable(false);
	                    }
	                }

	                // Apply time filtering for the current day
	                if (currentDate.equals(localDate)) {
	                    startTimes = startTimes.stream()
	                            .filter(slot -> slot.getStartTime().isAfter(allowedStartTime))
	                            .collect(Collectors.toList());
	                }
	            }
	        } else {
	            // Default behavior if no date is provided
	            startTimes = null;
	        }

	        // Fetch user details and cart information
	        UserDtls user = authService.getAuthenticatedUser(request);
	        List<Cart> carts = cartService.getCartsByUser(user.getId());
	        Double orderPrice = 0.0;
	        Double totalOrderPrice = 0.0;

	        if (!carts.isEmpty()) {
	            orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
	            totalOrderPrice = orderPrice;
	        }

	        // Build response data
	        Map<String, Object> response = new HashMap<>();
	        response.put("selectedDate", date);
	        response.put("startTimes", startTimes);
	        response.put("orderPrice", orderPrice);
	        response.put("totalOrderPrice", totalOrderPrice);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("An error occurred while processing the request: " + e.getMessage());
	    }
	}

	@PostMapping("/confirm-appointment-status")
	public ResponseEntity<Map<String, Object>> acceptAppointmentStatus(@RequestParam("id") Integer id) {

		// Create a response map to hold the response data
		Map<String, Object> response = new HashMap<>();

		// Fetch the ProductOrder using the id
		Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);

		if (optionalOrder.isPresent()) {
			ProductOrder order = optionalOrder.get();

			// Check if the current status is "Pending"
			if ("Pending".equalsIgnoreCase(order.getStatus())) {

				// Calculate 20% of the total booking amount
				double bookingAmount = order.getPrice(); // Assuming the order has a field for amount
				double deductionAmount = bookingAmount * 0.20; // 20% deduction

				// Fetch the service provider (assuming the service provider is linked to the
				// order)
				UserDtls serviceProvider = order.getServiceProvider();

				if (serviceProvider != null) {
					double walletBalance = serviceProvider.getWalletBalance();

					// Check if the service provider has enough balance in their wallet
					if (walletBalance >= deductionAmount) {

						// Deduct the 20% amount from the service provider's wallet
						serviceProvider.setWalletBalance(walletBalance - deductionAmount);
						userRepository.save(serviceProvider); // Save the updated wallet balance

						// Update the order status to "In Progress"
						order.setStatus("Accepted");
						orderService.save(order); // Save the updated order

						// Send notification to the service provider about the successful deduction
						if (serviceProvider.getFcmToken() != null) {
							firebaseService.sendNotification(serviceProvider.getFcmToken(), "Booking Confirmed",
									"You have successfully accepted the booking. 20% has been deducted from your wallet.");
						}

						// Send notification to the customer
						UserDtls customer = order.getUser();
						if (customer != null && customer.getFcmToken() != null) {
							firebaseService.sendNotification(customer.getFcmToken(), "Booking Accepted",
									"Your booking has been accepted by the service provider.");
						}

						// Prepare success response
						response.put("message",
								"Appointment confirmed and payment deducted from the service provider's wallet.");
						return ResponseEntity.status(HttpStatus.OK).body(response);

					} else {
						// Insufficient balance
						response.put("error", "Insufficient wallet balance. Cannot accept the booking.");
						return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
					}

				} else {
					// Service provider not found
					response.put("error", "Service provider not found.");
					return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
				}

			} else {
				// Order status is not "Pending"
				response.put("error", "Cannot confirm the appointment. Current status is not 'Pending'.");
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
			}

		} else {
			// Order not found
			response.put("error", "Order not found.");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		}
	}

	@PostMapping("/reject-appointment-status")
	public ResponseEntity<Map<String, Object>> rejectAppointmentStatus(@RequestParam("id") Integer id) {
		Map<String, Object> response = new HashMap<>();

		// Fetch the ProductOrder using the id
		Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);

		if (optionalOrder.isPresent()) {
			ProductOrder order = optionalOrder.get();

			// Check if the current status is "Pending"
			if ("Pending".equalsIgnoreCase(order.getStatus())) {
				// Update the status to "Cancelled"
				order.setStatus("Cancelled");
				orderService.save(order);

				// Exclude the rejecting service provider and find another available provider
				Integer rejectingProviderId = order.getServiceProvider().getId();
				UserDtls newServiceProvider = userService2.getRandomAvailableServiceProviderExcluding(order.getDate(),
						order.getTime(), rejectingProviderId);

				if (newServiceProvider != null) {
					// Assign the booking to the new service provider
					order.setServiceProvider(newServiceProvider);
					order.setStatus("Pending");
					orderService.save(order);

					// Notify the new service provider
					if (newServiceProvider.getFcmToken() != null) {
						firebaseService.sendNotification(newServiceProvider.getFcmToken(), "New Booking",
								"You have received a new booking. Please accept or reject it.");
					}

					response.put("message", "Appointment successfully reassigned to another provider.");
					return ResponseEntity.ok(response); // Success
				} else {
					response.put("error", "No available service provider found to reassign the booking.");
					return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response); // No available service provider
				}
			} else {
				response.put("error", "Cannot reject the appointment. Current status is not 'Pending'.");
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response); // Bad request, status not
																						// 'Pending'
			}
		} else {
			response.put("error", "Order not found.");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response); // Order not found
		}
	}

	@PostMapping("/save-order")
	public ResponseEntity<?> saveOrder(@RequestBody OrderRequest request, HttpServletRequest request1) {
		try {
			// Get authenticated user
			UserDtls user = authService.getAuthenticatedUser(request1);

			// Save the order and get the service provider details
			UserDtls serviceProvider = orderService.saveOrder(user.getId(), request);

			// Create a response object with relevant data
			Map<String, Object> response = new HashMap<>();
			response.put("message", "Order placed successfully.");
//			response.put("serviceProvider", serviceProvider);

			// Return a success response with status 201 (Created)
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (Exception e) {
			// Handle exceptions and return error response
			Map<String, Object> errorResponse = new HashMap<>();
			errorResponse.put("message", "Failed to save order.");
			errorResponse.put("error", e.getMessage());
			errorResponse.put("details", e.getLocalizedMessage());

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
		}
	}

}

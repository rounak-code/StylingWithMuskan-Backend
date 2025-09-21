package com.ecom.controller;

import java.io.File;
import java.util.stream.Collectors;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;

import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.repository.UserRepository;
import com.ecom.service.FirebaseService;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ServiceProvider")
public class ServiceProviderController {


	@Autowired
	private FirebaseService firebaseService;
	
	@Autowired
	private UserService userService;

	@Autowired
	private OrderService orderService;
	
	 @Autowired
	    private UserRepository userDtlsRepository;

	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
	    if (p != null) {
	        String email = p.getName();
	        UserDtls userDtls = userService.getUserByEmail(email);
	        m.addAttribute("user", userDtls);
	        
	        // Assuming UserDtls has a method to check if it's a service provider
	        if (userDtls.getRole().equals("ROLE_SERVICEPROVIDER")) {
	            m.addAttribute("serviceProviderId", userDtls.getId()); // Set service provider ID
	        }
	    }
	}

	// Route to Service Provider Dashboard
	@GetMapping("/")
	public String dashboard() {
		return "ServiceProvider/dashboard"; // Maps to 'dashboard.html'
	}
	
	
	@GetMapping("/recharge")
	public String recharge(Model model, Principal principal) {
		UserDtls user = userService.getUserByEmail(principal.getName());
		System.out.println(user);
		System.out.println(user.getId());
		int userId=user.getId();
	    model.addAttribute("userId", userId);
		return "ServiceProvider/recharge"; // Maps to 'dashboard.html'
	}

	// Route to Profile Page
	@GetMapping("/profile")
	public String profile() {
		return "ServiceProvider/profile"; // Maps to 'profile.html'
	}


	@GetMapping("/appointments")
	public String appointments(@ModelAttribute("serviceProviderId") Integer serviceProviderId, Model m) {
	    // Get all orders and filter by service provider ID
	    List<ProductOrder> allOrders = orderService.getAllOrders()
	        .stream()
	        .filter(order -> order.getServiceProvider().getId().equals(serviceProviderId)) // Assuming ProductOrder has a serviceProvider field
	        .collect(Collectors.toList());
	    
	    m.addAttribute("orders", allOrders);
	    return "ServiceProvider/appointments"; // Maps to 'appointments.html'
	}



	// Route to Services Page
	@GetMapping("/services")
	public String services() {
		return "ServiceProvider/services"; // Maps to 'services.html'
	}

	// Route to Payments Page
	@GetMapping("/payments")
	public String payments() {
		return "ServiceProvider/payments"; // Maps to 'payments.html'
	}

	// Route to Settings Page
	@GetMapping("/settings")
	public String settings() {
		return "ServiceProvider/settings"; // Maps to 'settings.html'
	}

	// Route to Settings Page
	@GetMapping("/update-profile")
	public String updateprofile() {
		return "ServiceProvider/update-profile"; // Maps to 'settings.html'
	}
	
	@PostMapping("/updateProfile")
	public String updateProfile(@ModelAttribute UserDtls userDtls, @RequestParam("file") MultipartFile file,
	                            HttpSession session, Model model) throws IOException {

	    // Fetch the existing user from the database using their email
	    UserDtls existingUser = userService.getUserByEmail(userDtls.getEmail());

	    // Check if the user exists
	    if (existingUser != null) {

	        // Handle image name (assign default if empty)
	        String imageName = file.isEmpty() ? existingUser.getProfileImage() : file.getOriginalFilename();
	        existingUser.setProfileImage(imageName);

	        // Update other fields as needed (e.g., name, contact info)
	        existingUser.setName(userDtls.getName());
	        existingUser.setMobileNumber(userDtls.getMobileNumber());
	        existingUser.setBio(userDtls.getBio());  // Fixed the typo

	        // Update other fields in a similar way as required...

	        // Update the user in the database
	        UserDtls updatedUser = userService.updateUser(existingUser);  // Assuming updateUser() handles saving

	        // Check if the update was successful
	        if (!ObjectUtils.isEmpty(updatedUser)) {
	            // Save the uploaded file if provided
	            if (!file.isEmpty()) {
	            	String uploadDir = "/home/ubuntu/uploads/images/products"; // Set to your server's directory
	    	        File directory = new File(uploadDir);
	    	        // Create the directory if it does not exist
	    	        if (!directory.exists()) {
	    	            directory.mkdirs();
	    	        }
	    	        
//	                File saveFile = new ClassPathResource("static/img").getFile();
//	                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator + imageName);
	    	        // Define the path for the image
	    	        Path path = Paths.get(uploadDir + File.separator + file.getOriginalFilename());

	    	        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
	            }

	            // Set success message
	            model.addAttribute("succMsg", "Profile updated successfully");
	        } else {
	            // Set error message if update fails
	            model.addAttribute("errorMsg", "Something went wrong on the server");
	        }

	    } else {
	        // Set error message if user does not exist
	        model.addAttribute("errorMsg", "User not found.");
	    }

	    // Forward to the profile update page (or redirect)
	    return "redirect:/ServiceProvider/update-profile";
	}
	
	

	@PostMapping("/update-appointment-status")
	public String updateAppointmentStatus(@RequestParam("id") Integer id, @RequestParam("status") String status, RedirectAttributes redirectAttributes) {
	    // Fetch the ProductOrder using the id
	    Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);

	    if (optionalOrder.isPresent()) {
	        ProductOrder order = optionalOrder.get();
	        
	        // Update the status
	        order.setStatus(status);
	        orderService.save(order);

	        // Send notification to the customer if the status is 'Confirmed'
	        if ("Accepted".equalsIgnoreCase(status)) {
	            // Assuming ProductOrder has a user reference (who booked the service)
	            UserDtls customer = order.getUser();
	            String customerFcmToken = customer.getFcmToken();

	            if (customerFcmToken != null) {
	                firebaseService.sendNotification(customerFcmToken, "Booking Accepted", 
	                    "Your booking has been accepted by the service provider.");
	            }
	        }

	        redirectAttributes.addFlashAttribute("succMsg", "Appointment status updated successfully.");
	    } else {
	        redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
	    }

	    return "redirect:/ServiceProvider/appointments";
	}
	
	@PostMapping("/verify-otp")
	public String verifyOtp(@RequestParam("id") Integer appointmentId, 
	                        @RequestParam("otp") String enteredOtp, 
	                        RedirectAttributes redirectAttributes) {
	    // Fetch the appointment/order by ID
	    Optional<ProductOrder> appointmentOpt = orderService.getOrderById(appointmentId);

	    if (appointmentOpt.isPresent()) {
	        ProductOrder appointment = appointmentOpt.get();
	        
	        // Check if the entered OTP matches the stored OTP
	        if (appointment.getOtp().equals(enteredOtp)) {
	            appointment.setStatus("Accepted");  // Update status to 'Confirmed'
	            orderService.save(appointment);      // Save the updated order

	            redirectAttributes.addFlashAttribute("succMsg", "Appointment confirmed successfully!");
	        } else {
	            // OTP mismatch
	            redirectAttributes.addFlashAttribute("errorMsg", "Invalid OTP. Please try again.");
	        }
	    } else {
	        // Appointment not found
	        redirectAttributes.addFlashAttribute("errorMsg", "Appointment not found.");
	    }

	    return "redirect:/ServiceProvider/appointments";
	}
//	@PostMapping("/confirm-appointment-status")
//	public String confirmAppointmentStatus(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
//	    // Fetch the ProductOrder using the id
//	    Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);
//
//	    if (optionalOrder.isPresent()) {
//	        ProductOrder order = optionalOrder.get();
//
//	        // Check if the current status is "Pending"
//	        if ("Pending".equalsIgnoreCase(order.getStatus())) {
//	            // Update the status to "Confirmed"
//	            order.setStatus("Confirmed");
//	            orderService.save(order);
//
//	            // Send notification to the customer
//	            UserDtls customer = order.getUser(); // Assuming order has a reference to the user
//	            if (customer != null && customer.getFcmToken() != null) {
//	                firebaseService.sendNotification(customer.getFcmToken(), "Booking Confirmed", 
//	                    "Your booking has been confirmed by the service provider.");
//	            }
//
//	            redirectAttributes.addFlashAttribute("succMsg", "Appointment successfully confirmed.");
//	        } else {
//	            redirectAttributes.addFlashAttribute("errorMsg", "Cannot confirm the appointment. Current status is not 'Pending'.");
//	        }
//	    } else {
//	        redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
//	    }
//
//	    return "redirect:/ServiceProvider/appointments";
//	}
	@PostMapping("/confirm-appointment-status")
	public String acceptAppointmentStatus(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
	    // Fetch the ProductOrder using the id
	    Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);

	    if (optionalOrder.isPresent()) {
	        ProductOrder order = optionalOrder.get();

	        // Check if the current status is "Pending"
	        if ("Pending".equalsIgnoreCase(order.getStatus())) {
	            // Calculate 20% of the total booking amount
	            double bookingAmount = order.getPrice(); // Assuming the order has a field for amount
	            double deductionAmount = bookingAmount * 0.20;

	            // Fetch the service provider (assuming the service provider is linked to the order)
	            UserDtls serviceProvider = order.getServiceProvider();
	            if (serviceProvider != null) {
	                double walletBalance = serviceProvider.getWalletBalance();

	                // Check if the service provider has enough balance in their wallet
	                if (walletBalance >= deductionAmount) {
	                    // Deduct the 20% amount from the service provider's wallet
	                    serviceProvider.setWalletBalance(walletBalance - deductionAmount);
	                    userDtlsRepository.save(serviceProvider); // Save the updated wallet balance

	                    // Update the order status to "Confirmed"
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

	                    redirectAttributes.addFlashAttribute("succMsg", "Appointment confirmed and payment deducted from the service provider's wallet.");
	                } else {
	                    redirectAttributes.addFlashAttribute("errorMsg", "Insufficient wallet balance. Cannot accept the booking.");
	                }
	            }
	        } else {
	            redirectAttributes.addFlashAttribute("errorMsg", "Cannot confirm the appointment. Current status is not 'Pending'.");
	        }
	    } else {
	        redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
	    }

	    return "redirect:/ServiceProvider/appointments";
	}

//	@PostMapping("/reject-appointment-status")
//	public String rejectAppointmentStatus(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
//	    // Fetch the ProductOrder using the id
//	    Optional<ProductOrder> optionalOrder = orderService.getOrderById(id);
//
//	    if (optionalOrder.isPresent()) {
//	        ProductOrder order = optionalOrder.get();
//
//	        // Check if the current status is "Pending"
//	        if ("Pending".equalsIgnoreCase(order.getStatus())) {
//	            // Update the status to "Cancelled"
//	            order.setStatus("Cancelled");
//	            orderService.save(order);
//
//	            // Send notification to the customer
//	            UserDtls customer = order.getUser(); // Assuming order has a reference to the user
//	            if (customer != null && customer.getFcmToken() != null) {
//	                firebaseService.sendNotification(customer.getFcmToken(), "Booking Rejected", 
//	                    "Your booking has been rejected by the service provider.");
//	            }
//
//	            redirectAttributes.addFlashAttribute("succMsg", "Appointment successfully rejected.");
//	        } else {
//	            redirectAttributes.addFlashAttribute("errorMsg", "Cannot reject the appointment. Current status is not 'Pending'.");
//	        }
//	    } else {
//	        redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
//	    }
//
//	    return "redirect:/ServiceProvider/appointments";
//	}

	@PostMapping("/reject-appointment-status")
	public String rejectAppointmentStatus(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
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
	            UserDtls newServiceProvider = userService.getRandomAvailableServiceProviderExcluding(
	                order.getDate(), 
	                order.getTime(), 
	                rejectingProviderId
	            );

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

	                redirectAttributes.addFlashAttribute("succMsg", "Appointment successfully reassigned to another provider.");
	            } else {
	                redirectAttributes.addFlashAttribute("errorMsg", "No available service provider found to reassign the booking.");
	            }
	        } else {
	            redirectAttributes.addFlashAttribute("errorMsg", "Cannot reject the appointment. Current status is not 'Pending'.");
	        }
	    } else {
	        redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
	    }

	    return "redirect:/ServiceProvider/appointments";
	}



}
package com.ecom.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecom.model.Cart;
import com.ecom.model.Category;
import com.ecom.model.OrderRequest;
import com.ecom.model.Product;
import com.ecom.model.ProductOrder;
import com.ecom.model.TimeSlotDTO;
import com.ecom.model.UserDtls;
import com.ecom.repository.UserRepository;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.FirebaseService;
import com.ecom.service.OrderService;
import com.ecom.service.ProductService;
import com.ecom.service.TimeSlotService;
import com.ecom.service.UserService;
import com.ecom.util.OrderStatus;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {
	@Autowired
	private UserService userService;
	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private CartService cartService;

	@Autowired
	private OrderService orderService;
	
	@Autowired
	private TimeSlotService timeSlotService;
	
	@Autowired
	private FirebaseService firebaseService;
	
	

	@GetMapping("/")
	public String home() {
		return "user/home";
	}

	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}

		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
		m.addAttribute("categorys", allActiveCategory);
		List<Product> allActiveProduct = productService.getAllProducts();
		m.addAttribute("product", allActiveProduct);
	}

	@GetMapping("/addCart")
	public String addToCart(@RequestParam Integer pid, @RequestParam Integer uid, HttpSession session) {
		Cart saveCart = cartService.saveCart(pid, uid);

		if (ObjectUtils.isEmpty(saveCart)) {
			session.setAttribute("errorMsg", "Product add to cart failed");
		} else {
			session.setAttribute("succMsg", "Product added to cart");
		}
		return "redirect:/product/" + pid;
	}

	
	@GetMapping("/cart")
	public String loadCartPage(Principal p, Model m, HttpSession session) {

		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartsByUser(user.getId());
		m.addAttribute("carts", carts);
		if (carts.size() > 0) {
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "user/cart";
	}

	@GetMapping("/cartQuantityUpdate")
	public String updateCartQuantity(@RequestParam String sy, @RequestParam Integer cid) {
		cartService.updateQuantity(sy, cid);
		return "redirect:/user/cart";
	}

	private UserDtls getLoggedInUserDetails(Principal p) {
		String email = p.getName();
		UserDtls userDtls = userService.getUserByEmail(email);
		return userDtls;
	}

	@GetMapping("/orders")
	public String orderPage(Principal p, Model m) {
		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartsByUser(user.getId());
		m.addAttribute("carts", carts);
		if (carts.size() > 0) {
			Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			m.addAttribute("orderPrice", orderPrice);
			m.addAttribute("totalOrderPrice", totalOrderPrice);	
		}
		return "user/order";
	}
	
	@PostMapping("/save-order")
	public String saveOrder(@ModelAttribute OrderRequest request, Principal principal) {
	    // Get logged-in user details
	    UserDtls user = getLoggedInUserDetails(principal);
	    
	    // Save the order with user details and get the service provider
	    UserDtls serviceProvider = orderService.saveOrder(user.getId(), request);
	    
	    // Get the FCM token of the service provider
//	    String providerFcmToken = serviceProvider.getFcmToken();
	    
	    // Send a notification if the service provider's token is available
//	    if (providerFcmToken != null) {
//	        firebaseService.sendNotification(providerFcmToken, "New Booking", "You have a new service booking.");
//	        return "user/success";
//	    }

	    // Redirect to the success page
	    return "user/success";
	}


//	@GetMapping("/timeslots/page")
//	public String showStartTimesPage(@RequestParam(value = "date", required = false) String date, Model model,Principal p) {
//	    List<TimeSlotDTO> startTimes;
//	    LocalDate localDate = null;
//	    // Fetch all available time slots
//	    if (date != null && !date.isEmpty()) {
//	         localDate = LocalDate.parse(date);
//	        startTimes = timeSlotService.getAvailableSlots(localDate);
//
//	        // Fetch existing bookings for the selected date
//	        List<ProductOrder> bookings = orderService.getOrdersByDate(localDate);
//
//	        // Get the total number of service providers
//	        int totalServiceProviders = userRepository.countByRole("ROLE_SERVICEPROVIDER");
//
//	        // Mark fully booked time slots as unavailable
//	        for (TimeSlotDTO slot : startTimes) {
//	            // Count the number of bookings for this specific time slot
//	            long bookedProvidersCount = bookings.stream()
//	                .filter(booking -> slot.getStartTime().equals(booking.getTime()))
//	                .count();
//
//	            // If the number of booked service providers equals or exceeds the total service providers, mark the slot as unavailable
//	            if (bookedProvidersCount >= totalServiceProviders) {
//	                slot.setAvailable(false);
//	            }
//	        }
//	    } else {
//	        startTimes = timeSlotService.getAllSlots(); // Default behavior if no date is provided
//	    }
//	    
//	    // Current time logic
//        LocalTime currentTime = LocalTime.now();
//        LocalDate currentDate= LocalDate.now();
////        LocalTime serviceEnd = LocalTime.of(18, 0); // Service end time at 6 PM
//        LocalTime allowedStartTime = currentTime.plusHours(2); // Add 2-hour buffer
//        if(currentDate.equals(localDate) || localDate.isBefore(currentDate)) {	
//        	if(currentDate.equals(localDate)) {	
//        		startTimes = startTimes.stream()
//        				.filter(slot -> {
//        					LocalTime slotTime = slot.getStartTime();
//        					// Ensure the slot is within the allowable range for today
//        					return slotTime.isAfter(allowedStartTime);
//        				})
//        				.collect(Collectors.toList());
//        	}
//        	else {
//        		
//                    model.addAttribute("startTimes", null); // Return null for time slots
//                    model.addAttribute("selectedDate", date); // Add selected date to model
//                    return "user/timeslots"; // Return the view with no slot
//        	}
//        }
//        
//	    UserDtls user = getLoggedInUserDetails(p);
//		List<Cart> carts = cartService.getCartsByUser(user.getId());
//		Integer userId = user.getId();
//		model.addAttribute("carts", carts);
//		if (carts.size() > 0) {
//			Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
//			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
//			model.addAttribute("orderPrice", orderPrice);
//			model.addAttribute("totalOrderPrice", totalOrderPrice);
//			model.addAttribute("userId", userId);
//		}
//	    model.addAttribute("selectedDate", date);
//	    model.addAttribute("startTimes", startTimes);
//	    return "user/timeslots"; // returns a Thymeleaf template named timeslots.html
//	}

//	@GetMapping("/timeslots/page")
//	public String showStartTimesPage(@RequestParam(value = "date", required = false) String date, Model model, Principal p) {
//	    List<TimeSlotDTO> startTimes;
//	    LocalDate localDate = null;
//
//	    if (date != null && !date.isEmpty()) {
//	        localDate = LocalDate.parse(date);
//	        startTimes = timeSlotService.getAvailableSlots(localDate);
//
//	        // Fetch existing bookings for the selected date
//	        List<ProductOrder> bookings = orderService.getOrdersByDate(localDate);
//
//	        // Get the total number of service providers
//	        int totalServiceProviders = userRepository.countByRole("ROLE_SERVICEPROVIDER");
//
//	        // Mark fully booked time slots as unavailable
//	        for (TimeSlotDTO slot : startTimes) {
//	            long bookedProvidersCount = bookings.stream()
//	                .filter(booking -> slot.getStartTime().equals(booking.getTime()))
//	                .count();
//
//	            if (bookedProvidersCount >= totalServiceProviders) {
//	                slot.setAvailable(false);
//	            }
//	        }
//	    } else {
//	        startTimes = timeSlotService.getAllSlots(); // Default behavior if no date is provided
//	    }
//
//	    // Current time and date logic
//	    LocalTime currentTime = LocalTime.now();
//	    LocalDate currentDate = LocalDate.now();
//	    LocalTime allowedStartTime = currentTime.plusHours(2); // Add a 2-hour buffer
//
//	    // Handle invalid or past dates
//	    if (localDate != null && (localDate.equals(currentDate) || localDate.isBefore(currentDate))) {
//	        if (localDate.equals(currentDate)) {
//	            // Filter time slots for the current day
//	            startTimes = startTimes.stream()
//	                .filter(slot -> {
//	                    LocalTime slotTime = slot.getStartTime();
//	                    return slotTime.isAfter(allowedStartTime);
//	                })
//	                .collect(Collectors.toList());
//	        } else {
//	            // Return null for past dates
//	            model.addAttribute("startTimes", null);
//	            model.addAttribute("selectedDate", date);
//	            return "user/timeslots";
//	        }
//	    }
//
//	    UserDtls user = getLoggedInUserDetails(p);
//	    List<Cart> carts = cartService.getCartsByUser(user.getId());
//	    Integer userId = user.getId();
//	    model.addAttribute("carts", carts);
//
//	    if (!carts.isEmpty()) {
//	        Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
//	        Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
//	        model.addAttribute("orderPrice", orderPrice);
//	        model.addAttribute("totalOrderPrice", totalOrderPrice);
//	        model.addAttribute("userId", userId);
//	    }
//
//	    model.addAttribute("selectedDate", date);
//	    model.addAttribute("startTimes", startTimes);
//	    return "user/timeslots"; // Returns a Thymeleaf template named timeslots.html
//	}



	@GetMapping("/timeslots/page")
	public String showStartTimesPage(@RequestParam(value = "date", required = false) String date, Model model, Principal p) {
	    List<TimeSlotDTO> startTimes;
	    LocalDate localDate = null;

	    // Fetch the current date and time in the desired time zone (e.g., "Asia/Kolkata")
	    ZoneId zoneId = ZoneId.of("Asia/Kolkata");
	    ZonedDateTime now = ZonedDateTime.now(zoneId);
	    LocalDate currentDate = now.toLocalDate();
	    LocalTime currentTime = now.toLocalTime();
	    LocalTime allowedStartTime = currentTime.plusHours(2); // Add a 2-hour buffer

	    if (date != null && !date.isEmpty()) {
	        localDate = LocalDate.parse(date);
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
	    } else {
	        startTimes = null; // Default behavior if no date is provided
	    }

	    // Handle invalid or past dates
	    if (localDate != null && (localDate.equals(currentDate) || localDate.isBefore(currentDate))) {
	        if (localDate.equals(currentDate)) {
	            // Filter time slots for the current day
	            startTimes = startTimes.stream()
	                .filter(slot -> {
	                    LocalTime slotTime = slot.getStartTime();
	                    return slotTime.isAfter(allowedStartTime);
	                })
	                .collect(Collectors.toList());
	        } else {
	            // Return null for past dates
	            model.addAttribute("startTimes", null);
	            model.addAttribute("selectedDate", date);
	            return "user/timeslots";
	        }
	    }

	    UserDtls user = getLoggedInUserDetails(p);
	    List<Cart> carts = cartService.getCartsByUser(user.getId());
	    Integer userId = user.getId();
	    model.addAttribute("carts", carts);

	    if (!carts.isEmpty()) {
	        Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
	        Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
	        model.addAttribute("orderPrice", orderPrice);
	        model.addAttribute("totalOrderPrice", totalOrderPrice);
	        model.addAttribute("userId", userId);
	    }

	    model.addAttribute("selectedDate", date);
	    model.addAttribute("startTimes", startTimes);
	    return "user/timeslots"; // Returns a Thymeleaf template named timeslots.html
	}


	@GetMapping("/success")
	public String loadSuccess() {
		return "user/success";
	}

	@GetMapping("/user-orders")
	public String myOrder(Model m, Principal p) {
		UserDtls loginUser = getLoggedInUserDetails(p);
		List<ProductOrder> orders = orderService.getOrdersByUser(loginUser.getId());
		m.addAttribute("orders", orders);
		return "user/my_orders";
	}

	@GetMapping("/update-status")
	public String updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st, HttpSession session) {

		OrderStatus[] values = OrderStatus.values();
		String status = null;

		for (OrderStatus orderSt : values) {
			if (orderSt.getId().equals(st)) {
				status = orderSt.getName();
			}
		}

		Boolean updateOrder = orderService.updateOrderStatus(id, status);

		if (updateOrder) {
			session.setAttribute("succMsg", "Status Updated");
		} else {
			session.setAttribute("errorMsg", "status not updated");
		}
		return "redirect:/user/user-orders";
	}
	


}

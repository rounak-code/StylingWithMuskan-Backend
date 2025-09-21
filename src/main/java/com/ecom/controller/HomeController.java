package com.ecom.controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.mobile.UserService1;
import com.ecom.model.Category;
import com.ecom.model.ContactMessage;
import com.ecom.model.Product;
import com.ecom.model.TimeSlotDTO;
import com.ecom.model.TokenRequest;
import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.ContactMessageService;
import com.ecom.service.ProductService;
import com.ecom.service.TimeSlotService;
import com.ecom.service.UserService;
import com.ecom.util.CommonUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {
	 @Autowired
	 private TimeSlotService timeSlotService;
	   @Autowired
	    private ContactMessageService messageService;
	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;

	@Autowired
	private UserService userService;
	@Autowired
	private UserService1 userService1;
	@Autowired
	private CommonUtil commonUtil;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Autowired
	private CartService cartService;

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
		m.addAttribute("products", allActiveProduct);
	}

	@GetMapping("/")
	public String index() {
		return "index";
	}

	@GetMapping("/signin")
	public String login() {
		
		return "login";
	}

	@PostMapping("/store-token")
    public String storeToken(@RequestBody TokenRequest tokenRequest) {
        String email = tokenRequest.getEmail();  // Assume you send the user's email
        String token = tokenRequest.getToken();
        userService.updateFcmToken(email, token);  // Update the token in the database
        return "FCM Token stored successfully!";
    }

	
	@GetMapping("/timeslots/page")
    public String showStartTimesPage(@RequestParam(value = "date", required = false) String date, Model model) {
        List<TimeSlotDTO> startTimes;
        
        if (date != null && !date.isEmpty()) {
            LocalDate localDate = LocalDate.parse(date);
            startTimes = timeSlotService.getAvailableSlots(localDate);
        } else {
            startTimes = timeSlotService.getAllSlots();
        }

        model.addAttribute("startTimes", startTimes);
        return "timeslots"; // returns a Thymeleaf template named timeslots.html
    }
	
	@GetMapping("/register")
	public String register() {
		return "register";
	}
	
	@GetMapping("/ContactUs")
	public String ContactUs() {
		return "ContactUs";
	}
	@PostMapping("/sendMessage")
    public String sendMessage(ContactMessage message, Model model) {
        messageService.saveMessage(message);
        model.addAttribute("successMsg", "Your message has been sent successfully!");
        return "ContactUs"; // Redirect back to contact page
    }
	

	@GetMapping("/products")
	public String products(Model m, @RequestParam(value = "category", defaultValue = "") String category) {
		// System.out.println("category="+category);
		List<Category> categories = categoryService.getAllActiveCategory();
		List<Product> products = productService.getAllActiveProducts(category);
		m.addAttribute("categories", categories);
		m.addAttribute("products", products);
		m.addAttribute("paramValue", category);
		return "product";
	}
	
	    @GetMapping("/productss")
	    public String getProducts(
	        @RequestParam(value = "ch", required = false) String searchQuery,
	        @RequestParam(value = "category", required = false) String category,
	        Model model
	    ) {
	        List<Product> products;
	        List<Category> allActiveCategory = categoryService.getAllActiveCategory();

	        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
	            // Search products by title, description, or other fields
	            products = productService.searchProducts(searchQuery.trim());
	        } else if (category != null && !category.isEmpty()) {
	            // Filter products by category
	            products = productService.getAllActiveProducts(category);
	        } else {
	            // Default: fetch all products
	            products = productService.getAllProducts();
	        }

	        // Add data to the model
	        model.addAttribute("products", products);
	        model.addAttribute("categories", allActiveCategory);
	        model.addAttribute("paramValue", searchQuery); // Retain search term in input
	        model.addAttribute("paramCategory", category); // Retain category

	        return "product";
	    }
	@GetMapping("/product/{id}")
	public String product(@PathVariable int id, Model m) {
		Product productById = productService.getProductById(id);
		m.addAttribute("product", productById);
		return "view_product";
	}

	@PostMapping("/saveUser")
	public String saveUser(@ModelAttribute UserDtls user, HttpSession session) {
	    
	    // Call the userService to register the user
	    String responseMessage = userService1.registerUser(user);

	    // Handle success and error messages
	    if (responseMessage.equals("User registered successfully")) {
	        session.setAttribute("succMsg", responseMessage);
	    } else {
	        session.setAttribute("errorMsg", responseMessage);
	    }

	    return "redirect:/register";  // Redirect back to the registration page
	}

//	Forgot Password Code 

	@GetMapping("/forgot-password")
	public String showForgotPassword() {
		return "forgot_password.html";
	}

	@PostMapping("/forgot-password")
	public String processForgotPassword(@RequestParam String email, HttpSession session, HttpServletRequest request)
			throws UnsupportedEncodingException, MessagingException {

		UserDtls userByEmail = userService.getUserByEmail(email);

		if (ObjectUtils.isEmpty(userByEmail)) {
			session.setAttribute("errorMsg", "Invalid email");
		} else {

			String resetToken = UUID.randomUUID().toString();
			userService.updateUserResetToken(email, resetToken);

			// Generate URL :
			// http://localhost:8080/reset-password?token=sfgdbgfswegfbdgfewgvsrg

			String url = CommonUtil.generateUrl(request) + "/reset-password?token=" + resetToken;

			Boolean sendMail = commonUtil.sendMail(url, email);

			if (sendMail) {
				session.setAttribute("succMsg", "Please check your email..Password Reset link sent");
			} else {
				session.setAttribute("errorMsg", "Somethong wrong on server ! Email not send");
			}
		}

		return "redirect:/forgot-password";
	}

	@GetMapping("/reset-password")
	public String showResetPassword(@RequestParam String token, HttpSession session, Model m) {

		UserDtls userByToken = userService.getUserByToken(token);

		if (userByToken == null) {
			m.addAttribute("msg", "Your link is invalid or expired !!");
			return "message";
		}
		m.addAttribute("token", token);
		return "reset_password";
	}
	@GetMapping("/privacy-policy")
	public String privacy() {
		return "privacy-policy";
	}
	

	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam String token, @RequestParam String password, HttpSession session,
			Model m) {

		UserDtls userByToken = userService.getUserByToken(token);
		if (userByToken == null) {
			m.addAttribute("errorMsg", "Your link is invalid or expired !!");
			return "message";
		} else {
			userByToken.setPassword(passwordEncoder.encode(password));
			userByToken.setResetToken(null);
			userService.updateUser(userByToken);
			// session.setAttribute("succMsg", "Password change successfully");
			m.addAttribute("msg", "Password change successfully");

			return "message";
		}

	}

}

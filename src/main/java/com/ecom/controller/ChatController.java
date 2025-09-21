package com.ecom.controller;

import com.ecom.model.Category;
import com.ecom.model.ChatMessage;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.ChatMessageService;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ChatController {

	@Autowired
	private ChatMessageService chatMessageService;

	@Autowired
	private OrderService orderService;

	@Autowired
	private UserService userService;

	@Autowired
	private CartService cartService;
	@Autowired
	private ChatMessageService chatService;

	@Autowired
	private CategoryService categoryService;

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
	}

	@GetMapping("/chat")
	public String updateOrderStatus(@RequestParam Integer id, HttpSession session, Model m) {

		ProductOrder order = orderService.getOrderById(id).orElseThrow();
//		System.out.println("Order ID: " + order.getId());
//		System.out.println("Order Date: " + order.getOrderDate());
//		System.out.println("Customer Email: " + order.getUser().getEmail());
//		System.out.println("Service Provider Email: " + order.getServiceProvider().getEmail());
		m.addAttribute("order", order);
		return "chat";

	}
	
	@GetMapping("/serviceproviderschat")
	public String updateOrderStatu(@RequestParam Integer id, HttpSession session, Model m) {

		ProductOrder order = orderService.getOrderById(id).orElseThrow();
//		System.out.println("Order ID: " + order.getId());
//		System.out.println("Order Date: " + order.getOrderDate());
//		System.out.println("Customer Email: " + order.getUser().getEmail());
//		System.out.println("Service Provider Email: " + order.getServiceProvider().getEmail());
		m.addAttribute("order", order);
		return "ServiceProvider/chat";

	}
	
	@GetMapping("/Direction")
	public String PathDirection(@RequestParam Integer id, HttpSession session, Model m) {
	    ProductOrder order = orderService.getOrderById(id).orElseThrow();

	    // Fetch the customer's latitude and longitude
	    Double customerLatitude = order.getOrderAddress().getLatitude();
	    Double customerLongitude = order.getOrderAddress().getLongitude();

	    // Pass customer coordinates to the view
	    m.addAttribute("customerLatitude", customerLatitude);
	    m.addAttribute("customerLongitude", customerLongitude);

	    return "ServiceProvider/Directions";
	}

	
	

	@GetMapping("/api/messages/{orderId}")
	public ResponseEntity<List<ChatMessage>> getMessagesByOrderId(@PathVariable Integer orderId) {
	    // Assuming you are fetching the ProductOrder by its id
		ProductOrder order = orderService.getOrderById(orderId).orElseThrow();
		
	    // Fetching the messages linked to the ProductOrder
	    List<ChatMessage> messages = chatService.getChatHistory(order);
	    
	    return ResponseEntity.ok(messages);
	}
	@GetMapping("/api/messages1/{orderId}")
	public ResponseEntity<List<Map<String, Object>>> getMessagesByOrderId1(@PathVariable Integer orderId) {
	    // Assuming you are fetching the ProductOrder by its id
	    ProductOrder order = orderService.getOrderById(orderId).orElseThrow();
	    
	    // Fetching the messages linked to the ProductOrder
	    List<ChatMessage> messages = chatService.getChatHistory(order);
	    
	    // Manually filtering the fields you want to return
	    List<Map<String, Object>> filteredMessages = messages.stream().map(msg -> {
	        Map<String, Object> messageMap = new HashMap<>();
	        messageMap.put("sender", msg.getSender());
	        messageMap.put("sender", msg.getReceiver());
	        messageMap.put("content", msg.getContent());
	        messageMap.put("timestamp", msg.getTimestamp());
	        // Add other fields as needed
	        return messageMap;
	    }).collect(Collectors.toList());
	    
	    return ResponseEntity.ok(filteredMessages);
	}


	@MessageMapping("/sendMessage")
	@SendTo("/topic/messages")
	public ChatMessage sendMessage(ChatMessage message) {
	    // Set the timestamp
	    message.setTimestamp(LocalDateTime.now());

	    // Fetch the order details
	    ProductOrder order = orderService.getOrderById(message.getProductOrder().getId())
	                                      .orElseThrow(() -> new RuntimeException("Order not found"));

	    // Log essential order details
	    System.out.println("Order ID: " + order.getId());
	    System.out.println("Order Date: " + order.getOrderDate());
	    System.out.println("Customer Email: " + order.getUser().getEmail());
	    System.out.println("Service Provider Email: " + order.getServiceProvider().getEmail());

	    // Save the message (without including large payloads)
	    chatMessageService.saveMessage(message);

	    // Create a lightweight response
	    ChatMessage response = new ChatMessage();
	    response.setId(order.getId());
	    response.setTimestamp(LocalDateTime.now());
	    response.setSender(message.getSender());
	    response.setReceiver(message.getReceiver());
	    response.setContent(message.getContent()); // Optional: add other minimal data if needed

	    return response; // Return only essential details
	}

//	@MessageMapping("/sendMessage")
//	@SendTo("/topic/messages")
//	public ChatMessage sendMessage(ChatMessage message) {
//		// Save the message in the database
//		message.setTimestamp(LocalDateTime.now());
//		ProductOrder order = orderService.getOrderById(message.getProductOrder().getId()).orElseThrow();
//		message.setProductOrder(order);
//		return chatMessageService.saveMessage(message);
//	}

}

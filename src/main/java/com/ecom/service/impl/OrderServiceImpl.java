package com.ecom.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecom.model.Cart;
import com.ecom.model.OrderAddress;
import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductOrderRepository;
import com.ecom.service.FirebaseService;
import com.ecom.service.NotificationHelperService;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;
import com.ecom.util.OrderStatus;

@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	private ProductOrderRepository orderRepository;
	@Autowired
	private FirebaseService firebaseService;

	@Autowired
	private NotificationHelperService notificationHelperService;

	@Autowired
	private UserService userService;

	@Autowired
	private CartRepository cartRepository;

//	@Override
//	public UserDtls saveOrder(Integer userid, OrderRequest orderRequest) {
//		List<Cart> carts = cartRepository.findByUserId(userid);
//		UserDtls serviceProvider = null; // Declare a variable to hold the service provider
//		serviceProvider = userService.getRandomAvailableServiceProvider(orderRequest.getDate(),
//				orderRequest.getTime());
//		 // If no provider is available, handle the case (e.g., notify the user or try again)
//	    if (serviceProvider == null) {
//	        // Handle the case when no service provider is available (optional)
//	        return null; // or throw an exception, etc.
//	    }
//		for (Cart cart : carts) {
//			ProductOrder order = new ProductOrder();
////			// Get a random available service provider
////			serviceProvider = userService.getRandomAvailableServiceProvider(orderRequest.getDate(),
////					orderRequest.getTime());
//
//			order.setOrderId(UUID.randomUUID().toString());
//			order.setOtp(String.valueOf(1000 + new Random().nextInt(9000)));
//			order.setOrderDate(LocalDate.now());
//			order.setCreatedAt(LocalDateTime.now()); // Set the creation time when the order is created
//			order.setProduct(cart.getProduct());
//			order.setPrice(cart.getProduct().getDiscountPrice());
//			order.setQuantity(cart.getQuantity());
//			order.setUser(cart.getUser());
//			order.setStatus(OrderStatus.PENDING.getName());
//			order.setPaymentType(orderRequest.getPaymentType());
//			order.setDate(orderRequest.getDate());
//			order.setTime(orderRequest.getTime());
//			order.setServiceProvider(serviceProvider);
//			order.setLatitude(orderRequest.getLatitude());
//			order.setLongitude(orderRequest.getLongitude());
//
//			OrderAddress address = new OrderAddress();
//			address.setFirstName(orderRequest.getFirstName());
//			address.setLastName(orderRequest.getLastName());
//			address.setEmail(orderRequest.getEmail());
//			address.setMobileNo(orderRequest.getMobileNo());
//			address.setAddress(orderRequest.getAddress());
//			address.setCity(orderRequest.getCity());
//			address.setState(orderRequest.getState());
//			address.setPincode(orderRequest.getPincode());
//			address.setDate(orderRequest.getDate());
//			address.setTime(orderRequest.getTime());
//			address.setLatitude(orderRequest.getLatitude());
//			address.setLongitude(orderRequest.getLongitude());
//
//			order.setOrderAddress(address);
//			orderRepository.save(order);
//			// Get the FCM token of the service provider
//			String providerFcmToken = serviceProvider.getFcmToken();
//			if (serviceProvider != null) {
//				// Start a thread to send repeated notifications until the service provider
//				// responds
//				notificationHelperService.sendRepeatedNotifications(firebaseService, order.getId(), providerFcmToken,
//						this);
//			}
//		}
//		return serviceProvider; // Return the single service provider
//	}
	@Override
	public UserDtls saveOrder(Integer userId, OrderRequest orderRequest) {
	    List<Cart> carts = cartRepository.findByUserId(userId);
//	    UserDtls serviceProvider = userService.getRandomAvailableServiceProvider(orderRequest.getDate(), orderRequest.getTime());
	    UserDtls serviceProvider = userService.getRandomAvailableServiceProvider(userId,orderRequest.getDate(), orderRequest.getTime());

	    if (serviceProvider == null) {
	        throw new RuntimeException("No service providers available at the requested time.");
	    }

	    for (Cart cart : carts) {
	        ProductOrder order = new ProductOrder();
	        order.setOrderId(UUID.randomUUID().toString());
	        order.setOtp(String.valueOf(1000 + new Random().nextInt(9000)));
	        order.setOrderDate(LocalDate.now());
	        order.setCreatedAt(LocalDateTime.now());
	        order.setProduct(cart.getProduct());
	        order.setPrice(cart.getProduct().getDiscountPrice());
	        order.setQuantity(cart.getQuantity());
	        order.setUser(cart.getUser());
	        order.setStatus(OrderStatus.PENDING.getName());
	        order.setPaymentType(orderRequest.getPaymentType());
	        order.setDate(orderRequest.getDate());
	        order.setTime(orderRequest.getTime());
	        order.setServiceProvider(serviceProvider);
//	        order.setLatitude(orderRequest.getLatitude());
//	        order.setLongitude(orderRequest.getLongitude());
	        order.setLatitude(orderRequest.getLatitude() != null ? orderRequest.getLatitude() : null);
	        order.setLongitude(orderRequest.getLongitude() != null ? orderRequest.getLongitude() : null);
	        OrderAddress address = new OrderAddress();
	        address.setFirstName(orderRequest.getFirstName());
	        address.setLastName(orderRequest.getLastName());
	        address.setEmail(orderRequest.getEmail());
	        address.setMobileNo(orderRequest.getMobileNo());
	        address.setAddress(orderRequest.getAddress());
	        address.setCity(orderRequest.getCity());
	        address.setState(orderRequest.getState());
	        address.setPincode(orderRequest.getPincode());
	        address.setDate(orderRequest.getDate());
	        address.setTime(orderRequest.getTime());
//	        address.setLatitude(orderRequest.getLatitude());
//	        address.setLongitude(orderRequest.getLongitude());
	        order.setLatitude(orderRequest.getLatitude() != null ? orderRequest.getLatitude() : null);
	        order.setLongitude(orderRequest.getLongitude() != null ? orderRequest.getLongitude() : null);

	        order.setOrderAddress(address);
	        orderRepository.save(order);

	        // Send repeated notifications in a separate thread
	        notificationHelperService.sendRepeatedNotifications(
	            firebaseService, order.getId(), serviceProvider.getFcmToken(), this
	        );
	    }
	    return serviceProvider;
	}

	@Override
	public List<ProductOrder> getOrdersByUser(Integer userId) {
		List<ProductOrder> orders = orderRepository.findByUserId(userId);
		return orders;
	}

	@Override
	public Boolean updateOrderStatus(Integer id, String status) {
		Optional<ProductOrder> findById = orderRepository.findById(id);
		if (findById.isPresent()) {
			ProductOrder productOrder = findById.get();
			productOrder.setStatus(status);
			orderRepository.save(productOrder);
			return true;
		}
		return false;
	}

	@Override
	public List<ProductOrder> getAllOrders() {
		return orderRepository.findAll();
	}

	@Override
	public boolean isSlotAvailable(LocalDate date, LocalTime time) {
		// Query the database to check if any order exists with the same date and time
		return !orderRepository.existsByDateAndTime(date, time);
	}

	public class OTPGenerator {
		public static void main(String[] args) {
			Random random = new Random();
			int otp = 1000 + random.nextInt(9000); // Generates a 4-digit number between 1000 and 9999
			System.out.println("Your OTP is: " + otp);
		}
	}

	@Override
	public List<ProductOrder> getAvailableSlots(LocalDate date) {
		return orderRepository.findByDateAndAvailableTrue(date);
	}

	@Override
	public List<ProductOrder> getOrdersByDate(LocalDate date) {
		return orderRepository.findByDate(date); // Assume `findByDate` is a method in your repository
	}

	@Override
	public void updateOrder(ProductOrder order) {
		orderRepository.save(order);
	}

//	@Override
//	public boolean isServiceProviderBooked(Integer serviceProviderId, LocalDate date, LocalTime time) {
//	    // Find orders by service provider's ID and date
//	    List<ProductOrder> orders = orderRepository.findByServiceProvider_IdAndDate(serviceProviderId, date);
//
//	    // Check if the service provider is booked at the given time
//	    return orders.stream().anyMatch(order -> order.getTime().equals(time));
//	}

//	 @Override
//	 public boolean isServiceProviderBooked(UserDtls serviceProviderId, LocalDate date, LocalTime time) {
//		    List<ProductOrder> orders = orderRepository.findByServiceProviderAndDate(serviceProviderId, date);
//		    return orders.stream().anyMatch(order -> order.getTime().equals(time));
//		}
//	@Override
//	public boolean isServiceProviderBooked(Integer serviceProviderId, LocalDate date, LocalTime time) {
//	    // Fetch the UserDtls object for the service provider using the serviceProviderId
//	    Optional<UserDtls> serviceProviderOpt = userRepository.findById(serviceProviderId);
//	    
//	    if (serviceProviderOpt.isPresent()) {
//	        UserDtls serviceProvider = serviceProviderOpt.get();
//	        
//	        // Use the UserDtls object to find orders
//	        List<ProductOrder> orders = orderRepository.findByServiceProviderAndDate(serviceProvider, date);
//	        
//	        // Check if any order has the same time
//	        return orders.stream().anyMatch(order -> order.getTime().equals(time));
//	    }
//	    
//	    // If the service provider doesn't exist, return false
//	    return false;
//	}

	public Optional<ProductOrder> getOrderById(Integer id) {
		return orderRepository.findById(id);
	}

	public void save(ProductOrder order) {
		orderRepository.save(order);
	}

	@Override
	public boolean checkIfOrderAccepted(Integer id) {
		// Find the order by its ID
		Optional<ProductOrder> orderOptional = orderRepository.findById(id);

		if (orderOptional.isPresent()) {
			ProductOrder order = orderOptional.get();

			// Check if the order status is 'ACCEPTED'
			return OrderStatus.Accepted.getName().equals(order.getStatus());
		}

		// Return false if the order is not found or not accepted
		return false;
	}
	
	@Override
	public boolean checkIfOrderPending(Integer id) {
		// Find the order by its ID
		Optional<ProductOrder> orderOptional = orderRepository.findById(id);

		if (orderOptional.isPresent()) {
			ProductOrder order = orderOptional.get();

			// Check if the order status is 'ACCEPTED'
			return OrderStatus.PENDING.getName().equals(order.getStatus());
		}

		// Return false if the order is not found or not accepted
		return false;
	}

}

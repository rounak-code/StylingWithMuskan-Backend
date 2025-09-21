package com.ecom.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;

public interface OrderService {

    public UserDtls saveOrder(Integer userid, OrderRequest orderRequest);

    public List<ProductOrder> getOrdersByUser(Integer userId);

    public Boolean updateOrderStatus(Integer id, String status);

    public List<ProductOrder> getAllOrders();

    public boolean isSlotAvailable(LocalDate date, LocalTime time);

    public List<ProductOrder> getAvailableSlots(LocalDate date);

    public List<ProductOrder> getOrdersByDate(LocalDate date);

    // New method for updating an order
    public void updateOrder(ProductOrder order); // Add this line

    public Optional<ProductOrder> getOrderById(Integer id);
    
    public void save(ProductOrder order);

	public boolean checkIfOrderAccepted(Integer id);
    
	public boolean checkIfOrderPending(Integer id);

//    boolean isServiceProviderBooked(Integer serviceProviderId, LocalDate date, LocalTime time);

//	boolean isServiceProviderBooked(UserDtls serviceProviderId, LocalDate date, LocalTime time);
}

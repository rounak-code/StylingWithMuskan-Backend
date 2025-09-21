package com.ecom.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.ProductOrder;

public interface ProductOrderRepository extends JpaRepository<ProductOrder, Integer> {

	List<ProductOrder> findByUserId(Integer userId);

	// Query to check if a slot is already booked
	boolean existsByDateAndTime(LocalDate date, LocalTime time);

	List<ProductOrder> findByDateAndAvailableTrue(LocalDate date);

	List<ProductOrder> findByDate(LocalDate date);
	
	Optional<ProductOrder> findByOrderId(String orderId);

	 // Find orders by service provider and date
//    List<ProductOrder> findByServiceProviderAndDate(@Param("serviceProvider") UserDtls serviceProvider, @Param("date") LocalDate date);
	 List<ProductOrder> findByServiceProvider_IdAndDate(Integer serviceProviderId, LocalDate date);
}

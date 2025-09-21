package com.ecom.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class ProductOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String orderId;
	private String otp;

	private LocalDate orderDate;

	@ManyToOne
	private Product product;

	private Double price;

	private Integer quantity;

	@ManyToOne
	private UserDtls user; // Customer

	@ManyToOne
	private UserDtls serviceProvider; // Service provider
	
	private String status;
	private LocalDateTime createdAt; // To track when the order is created
	private String paymentType;
	private LocalDateTime bookingTimestamp; // Time when the order is placed
	private LocalDateTime expiryTimestamp;  // Time when the booking expires (bookingTimestamp + 15 minutes)

	private LocalDate date; // To store the date
	private LocalTime time; // To store the time
	private Double latitude;  // Field for latitude
    private Double longitude; // Field for longitude
	private boolean available;
	@OneToOne(cascade = CascadeType.ALL)
	private OrderAddress orderAddress;

}

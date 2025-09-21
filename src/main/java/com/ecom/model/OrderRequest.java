package com.ecom.model;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Data;
import lombok.ToString;

@ToString
@Data
public class OrderRequest {

	private String firstName;

	private String lastName;

	private String email;

	private String mobileNo;

	private String address;

	private String city;

	private String state;

	private String pincode;
	
	private String paymentType;
	
	private LocalDate date;  // To store the date
	private LocalTime time;  // To store the time
	private Double latitude;  // Field for latitude
    private Double longitude; // Field for longitude
	private UserDtls serviceProvider;

}

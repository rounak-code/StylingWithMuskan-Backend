package com.ecom.util;

public enum OrderStatus {

//	IN_PROGRESS(1, "In Progress"), ORDER_RECEIVED(2, "Order Received"), PRODUCT_PACKED(3, "Product Packed"),
//	OUT_FOR_DELIVERY(4, "Out for Delivery"), DELIVERED(5, "Delivered"),CANCEL(6,"Cancelled");
	PENDING(0, "Pending"), // New status: Pending
	Accepted(1, "Accepted"), // New status: Confirmed
	IN_PROGRESS(2, "In Progress"), ORDER_RECEIVED(3, "Order Received"), PRODUCT_PACKED(4, "Product Packed"),
	OUT_FOR_DELIVERY(5, "Out for Delivery"), CONFIRMED(6, "Confirmed"), CANCELLED(7, "Cancelled");

	private Integer id;

	private String name;

	private OrderStatus(Integer id, String name) {
		this.id = id;
		this.name = name;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}

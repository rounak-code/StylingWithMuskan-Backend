package com.ecom.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private RazorpayClient client;

    public PaymentService() throws Exception {
        // Initialize the Razorpay client with API key and secret
        this.client = new RazorpayClient("rzp_live_RLz34UAgmaUrJA", "HSKqAJgTCKtSURd1Jgl78ubK");
    }

    public String createOrder(double amount, String currency, String receipt) throws Exception {
        // Prepare the order request
    	 long amountInPaise = (long) (amount * 100);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise); // Convert to paise
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        orderRequest.put("payment_capture", 1); // Automatically capture payment
        Order order = null;
//        // Create order and return the ID
//        Order order = client.orders.create(orderRequest);
        try {
             order = client.orders.create(orderRequest);
        } catch (RazorpayException e) {
            System.out.println("Error: " + e.getMessage());  // Detailed message
        }
        return order.get("id");
    }
}


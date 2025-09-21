package com.ecom.controller;

import com.ecom.model.Recharge;
import com.ecom.model.UserDtls;
import com.ecom.service.PaymentService;
import com.ecom.repository.RechargeRepository;
import com.ecom.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private RechargeRepository rechargeRepository;

    @Autowired
    private UserRepository userDtlsRepository;

    // Method to create an order for recharge
    @GetMapping("/api/payment/create-order")
    public Map<String, Object> createOrder(
            @RequestParam double amount,
            @RequestParam String currency,
            @RequestParam String receipt,
            @RequestParam String userId // User ID is passed to link the payment to a user
    ) throws Exception {
        // Fetch the user by ID
        int userid = Integer.parseInt(userId);
        UserDtls user = userDtlsRepository.findById(userid)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create the Razorpay order
        String orderId = paymentService.createOrder(amount, currency, receipt);

        // Save order details to the Recharge table
        Recharge recharge = new Recharge();
        recharge.setAmount(amount);
        recharge.setOrderId(orderId);
        recharge.setPaymentStatus("PENDING"); // Initially marked as pending
        recharge.setPaymentDate(new java.util.Date());
        recharge.setUser(user);

        // Save to the database
        rechargeRepository.save(recharge);

        // Response back to the frontend
        Map<String, Object> response = new HashMap<>();
        response.put("orderId", orderId);
        response.put("amount", amount * 100); // Amount in paise
        return response;
    }

    // Method to update payment status after the payment is processed
    @PostMapping("/api/payment/update-status")
    public Map<String, Object> updatePaymentStatus(
            @RequestBody Map<String, String> paymentDetails) {

        String orderId = paymentDetails.get("orderId");
        String paymentId = paymentDetails.get("paymentId");
        String status = paymentDetails.get("status");

        // Find the recharge record by orderId
        Recharge recharge = rechargeRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        // Update the payment status
        recharge.setPaymentStatus(status);
        recharge.setPaymentId(paymentId); // Save the Razorpay payment ID
        recharge.setPaymentDate(new java.util.Date());

        // If the payment is successful, add the recharge amount to the user's wallet balance
        if ("SUCCESS".equals(status)) {
            UserDtls user = recharge.getUser();
            double newBalance = user.getWalletBalance() + recharge.getAmount(); // Add the recharge amount to the existing balance
            user.setWalletBalance(newBalance); // Update the user's wallet balance
            userDtlsRepository.save(user); // Save the updated user details
        }

        // Save the updated recharge record
        rechargeRepository.save(recharge);

        // Respond back with a success message
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment status updated successfully");
        return response;
    }
    
    @GetMapping("/api/payment/get-wallet-balance")
    public Map<String, Object> getWalletBalance(@RequestParam String userId) {
        int userid = Integer.parseInt(userId);
        UserDtls user = userDtlsRepository.findById(userid)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("walletBalance", user.getWalletBalance());
        return response;
    }

}

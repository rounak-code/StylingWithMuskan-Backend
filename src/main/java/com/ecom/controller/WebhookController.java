package com.ecom.controller;

import com.ecom.model.Recharge;
import com.ecom.repository.RechargeRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Scanner;

@RestController
public class WebhookController {

    @Autowired
    private RechargeRepository rechargeRepository;

    @PostMapping("/api/payment/webhook")
    public String handlePaymentWebhook(HttpServletRequest request) {
        try {
            // Read the JSON payload from the webhook
            Scanner scanner = new Scanner(request.getInputStream());
            StringBuilder payload = new StringBuilder();
            while (scanner.hasNextLine()) {
                payload.append(scanner.nextLine());
            }
            scanner.close();

            JSONObject json = new JSONObject(payload.toString());

            // Extract Razorpay details
            String razorpayOrderId = json.getJSONObject("payload")
                                         .getJSONObject("payment")
                                         .getJSONObject("entity")
                                         .getString("order_id");
            String paymentStatus = json.getJSONObject("event").toString().contains("payment.captured") ? "SUCCESS" : "FAILED";

            // Find the recharge by order ID and update its status
            Recharge recharge = rechargeRepository.findByOrderId(razorpayOrderId)
                                                  .orElseThrow(() -> new RuntimeException("Recharge not found"));
            recharge.setPaymentStatus(paymentStatus);
            rechargeRepository.save(recharge);

            return "Webhook processed successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Webhook processing failed";
        }
    }
}


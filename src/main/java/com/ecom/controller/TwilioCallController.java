package com.ecom.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ecom.service.TwilioService;

import java.util.Map;

@RestController
@RequestMapping("/api/call")
public class TwilioCallController {

    @PostMapping("/initiate")
    public ResponseEntity<String> initiateCall(@RequestBody Map<String, String> request) {
        String toPhoneNumber = request.get("toPhoneNumber");
        String fromPhoneNumber = request.get("fromPhoneNumber");
        String twimlUrl = request.get("twimlUrl");

        try {
            TwilioService.makeCall(toPhoneNumber, fromPhoneNumber, twimlUrl);
            return ResponseEntity.ok("Call initiated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error initiating call: " + e.getMessage());
        }
    }
}


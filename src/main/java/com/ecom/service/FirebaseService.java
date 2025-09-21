//package com.ecom.service;
//
//import org.springframework.stereotype.Service;
//
//import com.google.firebase.messaging.FirebaseMessaging;
//import com.google.firebase.messaging.Message;
//
//@Service
//public class FirebaseService {
//
////    public void sendNotification(String token, String title, String body) {
////        Message message = Message.builder()
////                .putData("title", title)
////                .putData("body", body)
////                .setToken(token)
////                .build();
////
////        try {
////            FirebaseMessaging.getInstance().send(message);
////            System.out.println("Notification sent successfully");
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////    }
//
//	public void sendNotification(String token, String title, String body) {
//		Message message = Message.builder()
//				.putData("title", title)
//				.putData("body", body)
//				.putData("action", "play_callertune") // Custom action for callertune
//				.setToken(token).build();
//
//		try {
//			FirebaseMessaging.getInstance().send(message);
//			System.out.println("Notification sent successfully");
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//}
package com.ecom.service;

import org.springframework.stereotype.Service;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;

@Service
public class FirebaseService {

    public void sendNotificationStart(String token, String title, String body) {
        Message message = Message.builder()
                .putData("title", title)
                .putData("body", body)
                .putData("action", "play_callertune") // Custom action for callertune
                .setToken(token)
                .build();

        try {
            FirebaseMessaging.getInstance().send(message);
            System.out.println("Notification sent successfully");
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void sendNotification(String token, String title, String body) {
    	Message message = Message.builder()
    			.putData("title", title)
    			.putData("body", body)
    			.setToken(token)
    			.build();
    	
    	try {
    		FirebaseMessaging.getInstance().send(message);
    		System.out.println("Notification sent successfully");
    	} catch (Exception e) {
    		System.err.println("Failed to send notification: " + e.getMessage());
    		e.printStackTrace();
    	}
    }
    public void sendNotificationStop(String token, String title, String body) {
    	Message message = Message.builder()
    			.putData("title", title)
    			.putData("body", body)
    			.putData("action", "stop_callertune") // Custom action for callertune
    			.setToken(token)
    			.build();
    	
    	try {
    		FirebaseMessaging.getInstance().send(message);
    		System.out.println("Notification sent successfully");
    	} catch (Exception e) {
    		System.err.println("Failed to send notification: " + e.getMessage());
    		e.printStackTrace();
    	}
    }
}

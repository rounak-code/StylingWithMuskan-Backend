//package com.ecom.service;
//
//import org.springframework.stereotype.Service;
//
//@Service
//public class NotificationHelperService {
//
//    public void sendRepeatedNotifications(FirebaseService firebaseService, Integer orderId, String providerFcmToken, OrderService orderService) {
//        new Thread(() -> {
//            long startTime = System.currentTimeMillis();
//            long timeout = 2 * 60 * 1000; // 15 minutes
//            
//            while (System.currentTimeMillis() - startTime < timeout) {
//                boolean isAccepted = orderService.checkIfOrderAccepted(orderId);
//                if (isAccepted) {
//                    break; // Stop notifications if the order is accepted
//                }
//                
//                // Send notification
//                firebaseService.sendNotification(providerFcmToken, "New Booking", "You have a new service booking. Accept it now!");
//                
//                try {
//                    Thread.sleep(5000); // Wait 5 seconds before resending
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//        }).start();
//    }
//}
//
//package com.ecom.service;
//
//import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
//import org.springframework.stereotype.Service;
//
//@Service
//public class NotificationHelperService {
//
//    private final ThreadPoolTaskScheduler taskScheduler;
//
//    public NotificationHelperService() {
//        this.taskScheduler = new ThreadPoolTaskScheduler();
//        this.taskScheduler.setPoolSize(10); // Adjust pool size as needed
//        this.taskScheduler.initialize();
//    }
//
//    public void sendRepeatedNotifications(FirebaseService firebaseService, Integer orderId, String providerFcmToken, OrderService orderService) {
//        Runnable notificationTask = new Runnable() {
//            private long startTime = System.currentTimeMillis();
//            private long timeout = 15 * 60 * 1000; // 15 minutes
//            private long retryInterval = 5000; // 5 seconds
//
//            @Override
//            public void run() {
//                if (System.currentTimeMillis() - startTime >= timeout) {
//                    return; // Stop task after timeout
//                }
//
//                boolean isAccepted = orderService.checkIfOrderAccepted(orderId);
//                if (isAccepted) {
//                    return; // Stop notifications if the order is accepted
//                }
//
//                // Send notification
//                firebaseService.sendNotification(providerFcmToken, "New Booking", "You have a new service booking. Accept it now!");
//
//                // Schedule the next execution
//                taskScheduler.schedule(this, new java.util.Date(System.currentTimeMillis() + retryInterval));
//            }
//        };
//
//        // Start the task
//        taskScheduler.schedule(notificationTask, new java.util.Date());
//    }
//}
//package com.ecom.service;
//
//import org.springframework.stereotype.Service;
//
//import java.util.concurrent.Executors;
//import java.util.concurrent.ScheduledExecutorService;
//import java.util.concurrent.TimeUnit;
//
//@Service
//public class NotificationHelperService {
//
//    private final ScheduledExecutorService executorService;
//
//    public NotificationHelperService() {
//        this.executorService = Executors.newScheduledThreadPool(10); // Adjust pool size as needed
//    }
//
//    public void sendRepeatedNotifications(FirebaseService firebaseService, Integer orderId, String providerFcmToken, OrderService orderService) {
//        long timeout = 15 * 60 * 1000; // 15 minutes in milliseconds
//        long retryInterval = 5000; // 5 seconds in milliseconds
//        long startTime = System.currentTimeMillis();
//
//        Runnable notificationTask = new Runnable() {
//            @Override
//            public void run() {
//                // Check if the timeout has been reached
//                if (System.currentTimeMillis() - startTime >= timeout) {
//                    // Stop task after timeout
//                    return;
//                }
//
//                // Check if the order status is still 'Pending'
//                boolean isPending = orderService.checkIfOrderPending(orderId);
//
//                if (!isPending) {
//                    // Stop the task if the order is no longer pending
//                    executorService.shutdownNow();
//                    return;
//                }
//
//                // Send notification
//                firebaseService.sendNotification(providerFcmToken, "New Booking", "You have a new service booking. Accept it now!");
//            }
//        };
//
//        // Schedule the task at a fixed rate
//        executorService.scheduleAtFixedRate(notificationTask, 0, retryInterval, TimeUnit.MILLISECONDS);
//    }
//}
package com.ecom.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
//
//@Service
//public class NotificationHelperService {
//
//    private final ScheduledExecutorService executorService;
//
//    public NotificationHelperService() {
//        this.executorService = Executors.newScheduledThreadPool(10); // Adjust pool size as needed
//    }
//
//    // This method sends repeated notifications until the booking is either accepted or the timeout is reached
//    public void sendRepeatedNotifications(FirebaseService firebaseService, Integer orderId, String providerFcmToken, OrderService orderService) {
//        long timeout = 10 * 60 * 1000; // 10 minutes in milliseconds
//        long retryInterval = 5000; // 5 seconds in milliseconds
//        long startTime = System.currentTimeMillis();
//
//        Runnable notificationTask = new Runnable() {
//            @Override
//            public void run() {
//                // Check if the timeout has been reached
//                if (System.currentTimeMillis() - startTime >= timeout) {
//                    // Stop task after timeout
//                    return;
//                }
//
//                // Check if the order status is still 'Pending'
//                boolean isPending = orderService.checkIfOrderPending(orderId);
//
//                if (!isPending) {
//                    // Send stop callertune notification if the order is accepted
//                    firebaseService.sendNotificationStop(providerFcmToken, "Stop Callertune", "The booking has been accepted. The ringtone will stop.");
//                    executorService.shutdownNow(); // Stop further notifications
//                    return;
//                }
//
//                // Send notification to the provider that a new booking is available
//                firebaseService.sendNotificationStart(providerFcmToken, "New Booking", "You have a new service booking. Accept it now!");
//            }
//        };
//
//        // Schedule the task at a fixed rate
//        executorService.scheduleAtFixedRate(notificationTask, 0, retryInterval, TimeUnit.MILLISECONDS);
//    }
//}
@Service
public class NotificationHelperService {

    private final ScheduledExecutorService executorService;

    public NotificationHelperService() {
        // Initialize the executor service with a fixed thread pool size
        this.executorService = Executors.newScheduledThreadPool(20); // Adjust pool size as needed
    }

    public void sendRepeatedNotifications(
        FirebaseService firebaseService,
        Integer orderId,
        String providerFcmToken,
        OrderService orderService
    ) {
        long timeout = 15 * 60 * 1000; // 15 minutes
        long retryInterval = 5000; // 5 seconds
        long startTime = System.currentTimeMillis();
        // Create a new executor service for this task
        ScheduledExecutorService taskExecutor = Executors.newSingleThreadScheduledExecutor();

        Runnable notificationTask = () -> {
            try {
//                if (System.currentTimeMillis() - startTime >= timeout) {
//                    // Stop task after timeout
//                    return;
//                }
            	 if (System.currentTimeMillis() - startTime >= timeout) {
                     // Stop the task after timeout
                     taskExecutor.shutdown();
                     return;
            	 }
                boolean isAccepted = orderService.checkIfOrderAccepted(orderId);
                if (isAccepted) {
                    // Notify the provider to stop the ringtone
                    firebaseService.sendNotificationStop(providerFcmToken, "Stop Callertune", "The booking has been accepted.");
//                    executorService.shutdownNow(); 
                    taskExecutor.shutdown(); // Shutdown only this executor
                    return;
                }

                // Send repeated notifications to the service provider
                firebaseService.sendNotificationStart(providerFcmToken, "New Booking", "You have a new service booking. Accept it now!");
            } catch (Exception e) {
                e.printStackTrace(); // Log any errors
            }
        };

        // Schedule the task at a fixed rate
        executorService.scheduleAtFixedRate(notificationTask, 0, retryInterval, TimeUnit.MILLISECONDS);
    }
}

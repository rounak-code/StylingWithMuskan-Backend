importScripts('https://www.gstatic.com/firebasejs/8.10.0/firebase-app.js');
importScripts('https://www.gstatic.com/firebasejs/8.10.0/firebase-messaging.js');

// Firebase configuration
const firebaseConfig = {
  apiKey: "AIzaSyD9WioUem1yZa5U-UZinZqhPUL2_q_5Gl8",
  authDomain: "shopping-cart-spring-boot-main.firebaseapp.com",
  projectId: "shopping-cart-spring-boot-main",
  storageBucket: "shopping-cart-spring-boot-main",
  messagingSenderId: "172256009577",
  appId: "1:172256009577:web:af7ae967fdf7c6ca87f1f8",
  measurementId: "G-2M377BRC4G"
};

firebase.initializeApp(firebaseConfig);

const messaging = firebase.messaging();

// Customize notification options
messaging.onBackgroundMessage(function(payload) {
  console.log('Received background message:', payload);

  // Extract the data from the payload
  const notificationTitle = payload.data.title || 'Default Title';
  const notificationOptions = {
    body: payload.data.body || 'Default Body',
    icon: 'https://via.placeholder.com/150',  // Update with your logo
    requireInteraction: true,    // Ensure the popup stays visible until user interacts
    vibrate: [200, 100, 200],    // Vibration pattern (mobile devices)
    actions: [                   // Custom actions (can be clicked in notification)
      { action: 'open', title: 'Open App' }
    ],
    data: { url: '/' }           // Data to handle click events
  };

  // Display the notification on screen
  self.registration.showNotification(notificationTitle, notificationOptions);
});

// Handle notification click event
self.addEventListener('notificationclick', function(event) {
  event.notification.close();  // Close the notification
  const clickedAction = event.action;

  // Handle custom actions (e.g., 'open' action)
  if (clickedAction === 'open') {
    clients.openWindow(event.notification.data.url);  // Open the app or a specific URL
  } else {
    clients.openWindow('/');  // Default action: open the homepage or app
  }
});

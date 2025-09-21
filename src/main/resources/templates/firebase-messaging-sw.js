importScripts('https://www.gstatic.com/firebasejs/8.10.0/firebase-app.js');
importScripts('https://www.gstatic.com/firebasejs/8.10.0/firebase-messaging.js');

// Firebase configuration
const firebaseConfig = {
  apiKey: "AIzaSyD9WioUem1yZa5U-UZinZqhPUL2_q_5Gl8",
  authDomain: "shopping-cart-spring-boot-main.firebaseapp.com",
  projectId: "shopping-cart-spring-boot-main",
  storageBucket: "shopping-cart-spring-boot-main.appspot.com",
  messagingSenderId: "172256009577",
  appId: "1:172256009577:web:af7ae967fdf7c6ca87f1f8",
  measurementId: "G-2M377BRC4G"
};

firebase.initializeApp(firebaseConfig);

const messaging = firebase.messaging();

messaging.onBackgroundMessage(function(payload) {
  console.log('Received background message:', payload);
  const notificationTitle = payload.notification.title;
  const notificationOptions = {
    body: payload.notification.body,
    icon: 'https://via.placeholder.com/150'
  };

  self.registration.showNotification(notificationTitle, notificationOptions);
});

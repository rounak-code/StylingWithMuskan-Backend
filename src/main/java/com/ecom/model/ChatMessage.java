package com.ecom.model;

//import lombok.Data;
//
//@Data
//public class ChatMessage {
//    private String content;
//    private String sender;
//    private String recipient;
//    private Integer bookingId;  // To link the chat to a specific booking
//}

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String sender; // Could be the user or service provider's email
    private String receiver; // The other party's email
    private String content;
    private LocalDateTime timestamp;

    @ManyToOne
    private ProductOrder productOrder; // Link the message to a booking via the ProductOrder entity
}

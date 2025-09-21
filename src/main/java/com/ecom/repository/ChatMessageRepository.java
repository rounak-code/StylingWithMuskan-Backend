package com.ecom.repository;

import com.ecom.model.ChatMessage;
import com.ecom.model.ProductOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {
    List<ChatMessage> findByProductOrder(ProductOrder productOrder); // Fetch chat history for a booking

}


package com.ecom.service.impl;

import com.ecom.model.ChatMessage;
import com.ecom.model.ProductOrder;
import com.ecom.repository.ChatMessageRepository;
import com.ecom.service.ChatMessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    public ChatMessage saveMessage(ChatMessage message) {
        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getChatHistoryByOrder(ProductOrder productOrder) {
        return chatMessageRepository.findByProductOrder(productOrder);
    }

	@Override
	public List<ChatMessage> getChatHistory(ProductOrder productOrder) {
	    return chatMessageRepository.findByProductOrder(productOrder);
	}
    
}

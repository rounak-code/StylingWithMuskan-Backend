package com.ecom.service;

import java.util.List;

import com.ecom.model.ChatMessage;
import com.ecom.model.ProductOrder;

public interface ChatMessageService {
	public ChatMessage saveMessage(ChatMessage message);
	public List<ChatMessage> getChatHistoryByOrder(ProductOrder productOrder);
	public List<ChatMessage> getChatHistory(ProductOrder productOrder);

}

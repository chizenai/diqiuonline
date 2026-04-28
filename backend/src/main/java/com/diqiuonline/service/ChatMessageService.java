package com.diqiuonline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diqiuonline.entity.ChatMessage;

import java.util.List;

public interface ChatMessageService extends IService<ChatMessage> {
    List<ChatMessage> getChannelMessages(Long channelId);
    List<ChatMessage> getPrivateMessages(Long fromUserId, Long toUserId);
    ChatMessage sendChannelMessage(Long fromUserId, Long channelId, String content);
    ChatMessage sendPrivateMessage(Long fromUserId, Long toUserId, String content);
}

package com.diqiuonline.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diqiuonline.entity.ChatMessage;
import com.diqiuonline.mapper.ChatMessageMapper;
import com.diqiuonline.service.ChatMessageService;
import com.diqiuonline.service.FavorabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Autowired
    private FavorabilityService favorabilityService;

    @Override
    public List<ChatMessage> getChannelMessages(Long channelId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getChannelId, channelId);
        wrapper.orderByAsc(ChatMessage::getCreatedAt);
        return list(wrapper);
    }

    @Override
    public List<ChatMessage> getPrivateMessages(Long fromUserId, Long toUserId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .eq(ChatMessage::getFromUserId, fromUserId).eq(ChatMessage::getToUserId, toUserId)
                .or()
                .eq(ChatMessage::getFromUserId, toUserId).eq(ChatMessage::getToUserId, fromUserId)
        );
        wrapper.orderByAsc(ChatMessage::getCreatedAt);
        return list(wrapper);
    }

    @Override
    public ChatMessage sendChannelMessage(Long fromUserId, Long channelId, String content) {
        ChatMessage message = new ChatMessage();
        message.setFromUserId(fromUserId);
        message.setChannelId(channelId);
        message.setContent(content);
        message.setMessageType(0);
        message.setCreatedAt(LocalDateTime.now());
        save(message);
        return message;
    }

    @Override
    public ChatMessage sendPrivateMessage(Long fromUserId, Long toUserId, String content) {
        ChatMessage message = new ChatMessage();
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setMessageType(1);
        message.setCreatedAt(LocalDateTime.now());
        save(message);
        
        favorabilityService.addFavorability(fromUserId, toUserId, 1);
        return message;
    }
}

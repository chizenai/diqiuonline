package com.diqiuonline.controller;

import com.diqiuonline.common.Result;
import com.diqiuonline.entity.ChatMessage;
import com.diqiuonline.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatController {

    @Autowired
    private ChatMessageService chatMessageService;

    @GetMapping("/channel/{channelId}")
    public Result<List<ChatMessage>> getChannelMessages(@PathVariable Long channelId) {
        List<ChatMessage> messages = chatMessageService.getChannelMessages(channelId);
        return Result.success(messages);
    }

    @GetMapping("/private")
    public Result<List<ChatMessage>> getPrivateMessages(
            @RequestParam Long fromUserId,
            @RequestParam Long toUserId) {
        List<ChatMessage> messages = chatMessageService.getPrivateMessages(fromUserId, toUserId);
        return Result.success(messages);
    }

    @PostMapping("/channel")
    public Result<ChatMessage> sendChannelMessage(@RequestBody Map<String, Object> params) {
        Long fromUserId = Long.valueOf(params.get("fromUserId").toString());
        Long channelId = Long.valueOf(params.get("channelId").toString());
        String content = (String) params.get("content");
        ChatMessage message = chatMessageService.sendChannelMessage(fromUserId, channelId, content);
        return Result.success(message);
    }

    @PostMapping("/private")
    public Result<ChatMessage> sendPrivateMessage(@RequestBody Map<String, Object> params) {
        Long fromUserId = Long.valueOf(params.get("fromUserId").toString());
        Long toUserId = Long.valueOf(params.get("toUserId").toString());
        String content = (String) params.get("content");
        ChatMessage message = chatMessageService.sendPrivateMessage(fromUserId, toUserId, content);
        return Result.success(message);
    }
}

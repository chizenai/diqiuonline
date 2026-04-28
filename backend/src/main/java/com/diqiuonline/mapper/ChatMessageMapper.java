package com.diqiuonline.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.diqiuonline.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}

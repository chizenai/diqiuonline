package com.diqiuonline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diqiuonline.entity.Favorability;
import com.diqiuonline.entity.User;

import java.util.List;

public interface FavorabilityService extends IService<Favorability> {
    void addFavorability(Long fromUserId, Long toUserId, Integer amount);
    List<User> getLeaderboard();
    Integer getFavorability(Long fromUserId, Long toUserId);
}

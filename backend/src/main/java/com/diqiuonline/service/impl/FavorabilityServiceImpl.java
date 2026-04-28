package com.diqiuonline.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diqiuonline.entity.Favorability;
import com.diqiuonline.entity.User;
import com.diqiuonline.mapper.FavorabilityMapper;
import com.diqiuonline.mapper.UserMapper;
import com.diqiuonline.service.FavorabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavorabilityServiceImpl extends ServiceImpl<FavorabilityMapper, Favorability> implements FavorabilityService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public void addFavorability(Long fromUserId, Long toUserId, Integer amount) {
        LambdaQueryWrapper<Favorability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorability::getFromUserId, fromUserId)
                .eq(Favorability::getToUserId, toUserId);
        Favorability favorability = getOne(wrapper);
        
        if (favorability == null) {
            favorability = new Favorability();
            favorability.setFromUserId(fromUserId);
            favorability.setToUserId(toUserId);
            favorability.setFavorability(amount);
            save(favorability);
        } else {
            favorability.setFavorability(favorability.getFavorability() + amount);
            updateById(favorability);
        }

        User user = userMapper.selectById(toUserId);
        if (user != null) {
            user.setTotalFavorability(user.getTotalFavorability() + amount);
            userMapper.updateById(user);
        }
    }

    @Override
    public List<User> getLeaderboard() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getTotalFavorability);
        wrapper.last("LIMIT 100");
        return userMapper.selectList(wrapper);
    }

    @Override
    public Integer getFavorability(Long fromUserId, Long toUserId) {
        LambdaQueryWrapper<Favorability> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorability::getFromUserId, fromUserId)
                .eq(Favorability::getToUserId, toUserId);
        Favorability favorability = getOne(wrapper);
        return favorability != null ? favorability.getFavorability() : 0;
    }
}

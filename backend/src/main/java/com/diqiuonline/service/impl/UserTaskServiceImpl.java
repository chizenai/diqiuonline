package com.diqiuonline.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diqiuonline.entity.UserTask;
import com.diqiuonline.mapper.UserTaskMapper;
import com.diqiuonline.service.UserTaskService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserTaskServiceImpl extends ServiceImpl<UserTaskMapper, UserTask> implements UserTaskService {

    @Override
    public List<UserTask> getActiveTasksByUserId(Long userId) {
        LambdaQueryWrapper<UserTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserTask::getUserId, userId)
               .eq(UserTask::getStatus, 0)
               .orderByDesc(UserTask::getAssignedAt);
        return list(wrapper);
    }

    @Override
    public UserTask assignTaskToUser(Long userId, Long taskId) {
        UserTask userTask = new UserTask();
        userTask.setUserId(userId);
        userTask.setTaskId(taskId);
        userTask.setStatus(0);
        userTask.setAssignedAt(LocalDateTime.now());
        save(userTask);
        return userTask;
    }

    @Override
    public boolean completeTask(Long userTaskId) {
        UserTask userTask = getById(userTaskId);
        if (userTask != null && userTask.getStatus() == 0) {
            userTask.setStatus(1);
            userTask.setCompletedAt(LocalDateTime.now());
            return updateById(userTask);
        }
        return false;
    }

    @Override
    public boolean abandonTask(Long userTaskId) {
        UserTask userTask = getById(userTaskId);
        if (userTask != null && userTask.getStatus() == 0) {
            userTask.setStatus(2);
            return updateById(userTask);
        }
        return false;
    }
}

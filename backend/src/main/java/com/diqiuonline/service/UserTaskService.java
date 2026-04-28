package com.diqiuonline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diqiuonline.entity.UserTask;

import java.util.List;

public interface UserTaskService extends IService<UserTask> {
    
    List<UserTask> getActiveTasksByUserId(Long userId);
    
    UserTask assignTaskToUser(Long userId, Long taskId);
    
    boolean completeTask(Long userTaskId);
    
    boolean abandonTask(Long userTaskId);
}

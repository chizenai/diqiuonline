package com.diqiuonline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diqiuonline.entity.Task;

public interface TaskService extends IService<Task> {
    Task drawRandomTask();
}

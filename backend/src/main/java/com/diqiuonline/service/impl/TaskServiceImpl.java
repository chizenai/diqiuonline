package com.diqiuonline.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diqiuonline.entity.Task;
import com.diqiuonline.mapper.TaskMapper;
import com.diqiuonline.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final Random random = new Random();

    @Override
    public Task drawRandomTask() {
        List<Task> tasks = list();
        if (tasks.isEmpty()) {
            return null;
        }
        int index = random.nextInt(tasks.size());
        return tasks.get(index);
    }
}

package com.diqiuonline.controller;

import com.diqiuonline.common.Result;
import com.diqiuonline.entity.Task;
import com.diqiuonline.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task")
@CrossOrigin
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/draw")
    public Result<Task> drawRandomTask() {
        Task task = taskService.drawRandomTask();
        if (task != null) {
            return Result.success(task);
        }
        return Result.error("没有可用的任务");
    }

    @GetMapping("/list")
    public Result<List<Task>> list() {
        List<Task> tasks = taskService.list();
        return Result.success(tasks);
    }
}

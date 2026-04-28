package com.diqiuonline.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.diqiuonline.common.Result;
import com.diqiuonline.entity.Task;
import com.diqiuonline.entity.UserTask;
import com.diqiuonline.service.TaskService;
import com.diqiuonline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/task")
@CrossOrigin
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserTaskService userTaskService;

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

    @PostMapping("/accept")
    public Result<Map<String, Object>> acceptTask(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long taskId = Long.valueOf(params.get("taskId").toString());
        
        UserTask userTask = userTaskService.assignTaskToUser(userId, taskId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("userTask", userTask);
        result.put("task", taskService.getById(taskId));
        
        return Result.success(result);
    }

    @GetMapping("/myTasks/{userId}")
    public Result<List<Map<String, Object>>> getMyTasks(@PathVariable Long userId) {
        List<UserTask> userTasks = userTaskService.getActiveTasksByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (UserTask userTask : userTasks) {
            Task task = taskService.getById(userTask.getTaskId());
            if (task != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("userTaskId", userTask.getId());
                item.put("taskId", task.getId());
                item.put("title", task.getTitle());
                item.put("description", task.getDescription());
                item.put("category", task.getCategory());
                item.put("difficulty", task.getDifficulty());
                item.put("rewardFavorability", task.getRewardFavorability());
                item.put("assignedAt", userTask.getAssignedAt());
                result.add(item);
            }
        }
        
        return Result.success(result);
    }

    @PostMapping("/complete")
    public Result<Map<String, Object>> completeTask(@RequestBody Map<String, Object> params) {
        Long userTaskId = Long.valueOf(params.get("userTaskId").toString());
        Long userId = Long.valueOf(params.get("userId").toString());
        
        UserTask userTask = userTaskService.getById(userTaskId);
        if (userTask == null || !userTask.getUserId().equals(userId)) {
            return Result.error("任务不存在");
        }
        
        Task task = taskService.getById(userTask.getTaskId());
        if (task == null) {
            return Result.error("任务信息不存在");
        }
        
        boolean success = userTaskService.completeTask(userTaskId);
        
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("rewardFavorability", task.getRewardFavorability());
            return Result.success(result);
        }
        
        return Result.error("完成任务失败");
    }
}

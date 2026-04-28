package com.diqiuonline.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.diqiuonline.common.Result;
import com.diqiuonline.entity.Identity;
import com.diqiuonline.entity.Task;
import com.diqiuonline.service.IdentityService;
import com.diqiuonline.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/init")
@CrossOrigin
public class InitController {

    @Autowired
    private IdentityService identityService;

    @Autowired
    private TaskService taskService;

    @PostMapping("/data")
    public Result<String> initData() {
        try {
            updateIdentityIcons();
            initChineseTasks();
            return Result.success("数据初始化成功！");
        } catch (Exception e) {
            return Result.error("初始化失败: " + e.getMessage());
        }
    }

    private void updateIdentityIcons() {
        List<Identity> identities = identityService.list();
        for (Identity identity : identities) {
            switch (identity.getId().intValue()) {
                case 1:
                    identity.setIcon("💰");
                    break;
                case 2:
                    identity.setIcon("🎭");
                    break;
                case 3:
                    identity.setIcon("🔬");
                    break;
                case 4:
                    identity.setIcon("📚");
                    break;
                case 5:
                    identity.setIcon("🎨");
                    break;
                case 6:
                    identity.setIcon("⚽");
                    break;
            }
            identityService.updateById(identity);
        }
    }

    private void initChineseTasks() {
        taskService.remove(new LambdaQueryWrapper<>());
        
        List<Task> tasks = new ArrayList<>();
        
        tasks.add(createTask("早安问候", "早上起床后，向身边的人说一声早安，开启美好的一天。", "日常", 1, 5));
        tasks.add(createTask("帮助他人", "在日常生活中主动帮助需要帮助的人，传递正能量。", "社交", 2, 15));
        tasks.add(createTask("学习新技能", "每天花30分钟学习一项新技能，可以是语言、编程或其他兴趣爱好。", "成长", 3, 20));
        tasks.add(createTask("运动健身", "进行30分钟的有氧运动，保持身体健康和活力。", "健康", 2, 10));
        tasks.add(createTask("阅读书籍", "阅读一本好书的一个章节，拓展知识视野。", "成长", 2, 10));
        tasks.add(createTask("环保行动", "进行一次环保行动，如垃圾分类、节约用水用电等。", "社会", 2, 12));
        tasks.add(createTask("与家人交流", "花时间与家人进行深入交流，增进亲情。", "社交", 2, 15));
        tasks.add(createTask("冥想放松", "进行10分钟的冥想或正念练习，放松身心。", "健康", 1, 8));
        tasks.add(createTask("记录感恩", "写下今天值得感恩的三件事，培养积极心态。", "成长", 1, 6));
        tasks.add(createTask("尝试新食物", "尝试一种从未吃过的食物，拓展味蕾体验。", "生活", 1, 8));
        tasks.add(createTask("整理空间", "整理自己的生活空间，创造整洁舒适的环境。", "生活", 2, 12));
        tasks.add(createTask("联系老朋友", "主动联系一位很久没联系的老朋友，重温旧情。", "社交", 2, 15));
        tasks.add(createTask("户外探索", "去一个从未去过的地方探索，发现新的美好。", "探险", 3, 20));
        tasks.add(createTask("创作分享", "创作并分享一项自己的作品，可以是文字、图片或视频。", "创造", 2, 15));
        tasks.add(createTask("志愿活动", "参与一次志愿活动，为社会贡献自己的力量。", "社会", 3, 25));
        
        taskService.saveBatch(tasks);
    }

    private Task createTask(String title, String description, String category, int difficulty, int reward) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setCategory(category);
        task.setDifficulty(difficulty);
        task.setRewardFavorability(reward);
        return task;
    }
}

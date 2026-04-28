package com.diqiuonline.controller;

import com.diqiuonline.common.Result;
import com.diqiuonline.entity.User;
import com.diqiuonline.service.FavorabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorability")
@CrossOrigin
public class FavorabilityController {

    @Autowired
    private FavorabilityService favorabilityService;

    @GetMapping("/leaderboard")
    public Result<List<User>> getLeaderboard() {
        List<User> leaderboard = favorabilityService.getLeaderboard();
        return Result.success(leaderboard);
    }

    @GetMapping("/get")
    public Result<Integer> getFavorability(
            @RequestParam Long fromUserId,
            @RequestParam Long toUserId) {
        Integer favorability = favorabilityService.getFavorability(fromUserId, toUserId);
        return Result.success(favorability);
    }

    @PostMapping("/add")
    public Result<Void> addFavorability(@RequestBody Map<String, Object> params) {
        Long fromUserId = Long.valueOf(params.get("fromUserId").toString());
        Long toUserId = Long.valueOf(params.get("toUserId").toString());
        Integer amount = Integer.valueOf(params.get("amount").toString());
        favorabilityService.addFavorability(fromUserId, toUserId, amount);
        return Result.success();
    }
}

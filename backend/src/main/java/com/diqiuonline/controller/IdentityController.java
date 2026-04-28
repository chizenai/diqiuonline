package com.diqiuonline.controller;

import com.diqiuonline.common.Result;
import com.diqiuonline.entity.Identity;
import com.diqiuonline.service.IdentityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/identity")
@CrossOrigin
public class IdentityController {

    @Autowired
    private IdentityService identityService;

    @GetMapping("/list")
    public Result<List<Identity>> list() {
        List<Identity> identities = identityService.list();
        return Result.success(identities);
    }

    @GetMapping("/{id}")
    public Result<Identity> getById(@PathVariable Long id) {
        Identity identity = identityService.getById(id);
        if (identity != null) {
            return Result.success(identity);
        }
        return Result.error("身份不存在");
    }
}

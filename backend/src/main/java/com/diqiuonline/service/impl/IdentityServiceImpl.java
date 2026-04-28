package com.diqiuonline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diqiuonline.entity.Identity;
import com.diqiuonline.mapper.IdentityMapper;
import com.diqiuonline.service.IdentityService;
import org.springframework.stereotype.Service;

@Service
public class IdentityServiceImpl extends ServiceImpl<IdentityMapper, Identity> implements IdentityService {
}

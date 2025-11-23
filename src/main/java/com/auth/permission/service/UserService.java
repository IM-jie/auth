package com.auth.permission.service;

import com.auth.permission.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Cacheable(value = "userOrgs", key = "#userId")
    public List<Long> getUserOrgIds(Long userId) {
        return userMapper.selectOrgIdsByUserId(userId);
    }
    
    @Cacheable(value = "userGroups", key = "#userId")
    public List<Long> getUserGroupIds(Long userId) {
        return userMapper.selectGroupIdsByUserId(userId);
    }
}


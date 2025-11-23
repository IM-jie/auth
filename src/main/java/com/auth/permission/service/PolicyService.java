package com.auth.permission.service;

import com.auth.permission.entity.Policy;
import com.auth.permission.mapper.PolicyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PolicyService {
    
    @Autowired
    private PolicyMapper policyMapper;
    
    public List<Policy> getAllPolicies() {
        return policyMapper.selectAll();
    }
    
    public Policy getPolicyById(Long id) {
        return policyMapper.selectById(id);
    }
}


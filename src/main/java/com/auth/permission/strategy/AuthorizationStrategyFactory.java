package com.auth.permission.strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 授权策略工厂
 * 根据授权类型获取对应的策略实现
 */
@Component
public class AuthorizationStrategyFactory {
    
    @Autowired
    private List<AuthorizationStrategy> strategies;
    
    private Map<String, AuthorizationStrategy> strategyMap = new HashMap<>();
    
    /**
     * 初始化策略映射
     */
    @PostConstruct
    public void init() {
        for (AuthorizationStrategy strategy : strategies) {
            strategyMap.put(strategy.getAuthType(), strategy);
        }
    }
    
    /**
     * 根据授权类型获取策略
     * @param authType 授权类型：ACCESS 或 DATA
     * @return 授权策略
     */
    public AuthorizationStrategy getStrategy(String authType) {
        AuthorizationStrategy strategy = strategyMap.get(authType);
        if (strategy == null) {
            throw new RuntimeException("不支持的授权类型：" + authType);
        }
        return strategy;
    }
}


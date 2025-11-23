-- 权限管理系统数据库表结构

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `real_name` VARCHAR(100) DEFAULT NULL COMMENT '真实姓名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 组织（部门）表
CREATE TABLE IF NOT EXISTS `sys_organization` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '组织ID',
  `org_code` VARCHAR(50) NOT NULL COMMENT '组织编码',
  `org_name` VARCHAR(100) NOT NULL COMMENT '组织名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父组织ID，0表示根节点',
  `org_path` VARCHAR(500) DEFAULT NULL COMMENT '组织路径，格式：/一级/二级/三级',
  `level` INT DEFAULT 1 COMMENT '层级，从1开始',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_code` (`org_code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_org_path` (`org_path`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织（部门）表';

-- 3. 用户组表
CREATE TABLE IF NOT EXISTS `sys_group` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户组ID',
  `group_code` VARCHAR(50) NOT NULL COMMENT '用户组编码',
  `group_name` VARCHAR(100) NOT NULL COMMENT '用户组名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_code` (`group_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户组表';

-- 4. 用户-组织关联表
CREATE TABLE IF NOT EXISTS `sys_user_organization` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `org_id` BIGINT NOT NULL COMMENT '组织ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_org` (`user_id`, `org_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_org_id` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-组织关联表';

-- 5. 用户-用户组关联表
CREATE TABLE IF NOT EXISTS `sys_user_group` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `group_id` BIGINT NOT NULL COMMENT '用户组ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_group` (`user_id`, `group_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-用户组关联表';

-- 6. 资源类型枚举表
CREATE TABLE IF NOT EXISTS `sys_resource_type` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '资源类型ID',
  `type_code` VARCHAR(50) NOT NULL COMMENT '资源类型编码',
  `type_name` VARCHAR(100) NOT NULL COMMENT '资源类型名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源类型表';

-- 7. 权限策略表
CREATE TABLE IF NOT EXISTS `sys_policy` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '策略ID',
  `policy_code` VARCHAR(50) NOT NULL COMMENT '策略编码',
  `policy_name` VARCHAR(100) NOT NULL COMMENT '策略名称',
  `policy_type` VARCHAR(50) NOT NULL COMMENT '策略类型：API_POLICY, DATASOURCE_POLICY, VISIBILITY_POLICY',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `support_access` TINYINT DEFAULT 0 COMMENT '是否支持使用权限：1-支持，0-不支持',
  `support_visibility` TINYINT DEFAULT 0 COMMENT '是否支持可见权限：1-支持，0-不支持',
  `support_data_filter` TINYINT DEFAULT 0 COMMENT '是否支持数据权限：1-支持，0-不支持',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_policy_code` (`policy_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限策略表';

-- 8. 资源表
CREATE TABLE IF NOT EXISTS `sys_resource` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源ID',
  `resource_key` VARCHAR(100) NOT NULL COMMENT '资源唯一标识',
  `resource_name` VARCHAR(200) NOT NULL COMMENT '资源名称',
  `resource_type` VARCHAR(50) NOT NULL COMMENT '资源类型：DATASOURCE, API, REPORT, MENU',
  `policy_id` BIGINT NOT NULL COMMENT '绑定的权限策略ID',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_resource_key` (`resource_key`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_policy_id` (`policy_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

-- 9. 资源权限授权表（Allow/Deny）
CREATE TABLE IF NOT EXISTS `sys_resource_authorization` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '授权ID',
  `resource_id` BIGINT NOT NULL COMMENT '资源ID',
  `subject_type` VARCHAR(20) NOT NULL COMMENT '授权对象类型：USER, ORG, GROUP',
  `subject_id` BIGINT NOT NULL COMMENT '授权对象ID（用户ID/组织ID/用户组ID）',
  `permission_type` VARCHAR(20) NOT NULL COMMENT '权限类型：ALLOW, DENY',
  `action` VARCHAR(50) NOT NULL COMMENT '操作类型：USE, VISIBILITY',
  `effective_time` DATETIME DEFAULT NULL COMMENT '生效时间',
  `expire_time` DATETIME DEFAULT NULL COMMENT '失效时间',
  `creator_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_subject` (`subject_type`, `subject_id`),
  KEY `idx_permission` (`permission_type`, `action`),
  KEY `idx_time` (`effective_time`, `expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源权限授权表';

-- 10. 数据权限授权表（仅用于API接口）
CREATE TABLE IF NOT EXISTS `sys_data_authorization` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '授权ID',
  `resource_id` BIGINT NOT NULL COMMENT '资源ID（API接口）',
  `subject_type` VARCHAR(20) NOT NULL COMMENT '授权对象类型：USER, ORG, GROUP',
  `subject_id` BIGINT NOT NULL COMMENT '授权对象ID（用户ID/组织ID/用户组ID）',
  `data_scope_type` VARCHAR(50) NOT NULL COMMENT '数据范围类型：DEPT, USER, GROUP',
  `data_scope_value` VARCHAR(500) DEFAULT NULL COMMENT '数据范围值（JSON格式，如部门ID列表、用户ID列表）',
  `effective_time` DATETIME DEFAULT NULL COMMENT '生效时间',
  `expire_time` DATETIME DEFAULT NULL COMMENT '失效时间',
  `creator_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_subject` (`subject_type`, `subject_id`),
  KEY `idx_time` (`effective_time`, `expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据权限授权表';

-- 11. 操作日志表
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `resource_type` VARCHAR(50) DEFAULT NULL COMMENT '资源类型',
  `resource_id` BIGINT DEFAULT NULL COMMENT '资源ID',
  `operation_desc` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
  `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
  `operation_result` VARCHAR(20) DEFAULT NULL COMMENT '操作结果：SUCCESS, FAILURE',
  `error_message` TEXT DEFAULT NULL COMMENT '错误信息',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_operator` (`operator_id`),
  KEY `idx_resource` (`resource_type`, `resource_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化数据：资源类型
INSERT INTO `sys_resource_type` (`type_code`, `type_name`, `description`) VALUES
('DATASOURCE', '数据源', '数据源资源'),
('API', '表转接口', 'API接口资源'),
('REPORT', 'BI报表', 'BI报表资源'),
('MENU', '菜单数据', '菜单资源');

-- 初始化数据：权限策略
INSERT INTO `sys_policy` (`policy_code`, `policy_name`, `policy_type`, `description`, `support_access`, `support_visibility`, `support_data_filter`) VALUES
('API_POLICY', 'API接口策略', 'API_POLICY', '用于接口数据访问控制，支持使用权限和数据权限', 1, 0, 1),
('DATASOURCE_POLICY', '数据源策略', 'DATASOURCE_POLICY', '用于数据源访问控制，仅支持使用权限', 1, 0, 0),
('VISIBILITY_POLICY', '可见性策略', 'VISIBILITY_POLICY', '用于报表和菜单的可见性控制，仅支持可见权限', 0, 1, 0);


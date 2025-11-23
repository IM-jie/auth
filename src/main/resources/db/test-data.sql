-- 测试数据脚本（用于开发和测试）

-- 1. 插入测试用户
INSERT INTO `sys_user` (`id`, `username`, `real_name`, `email`, `phone`, `status`) VALUES
(1, 'admin', '管理员', 'admin@example.com', '13800138000', 1),
(2, 'user1', '用户1', 'user1@example.com', '13800138001', 1),
(3, 'user2', '用户2', 'user2@example.com', '13800138002', 1);

-- 2. 插入测试组织（部门）
INSERT INTO `sys_organization` (`id`, `org_code`, `org_name`, `parent_id`, `org_path`, `level`, `status`) VALUES
(1, 'ROOT', '总部', 0, '/总部', 1, 1),
(2, 'MARKET', '市场部', 1, '/总部/市场部', 2, 1),
(3, 'TECH', '技术部', 1, '/总部/技术部', 2, 1),
(4, 'MARKET_NORTH', '华北市场部', 2, '/总部/市场部/华北市场部', 3, 1),
(5, 'MARKET_SOUTH', '华南市场部', 2, '/总部/市场部/华南市场部', 3, 1);

-- 3. 插入测试用户组
INSERT INTO `sys_group` (`id`, `group_code`, `group_name`, `description`, `status`) VALUES
(1, 'MANAGER', '管理员组', '系统管理员组', 1),
(2, 'DEVELOPER', '开发组', '开发人员组', 1),
(3, 'ANALYST', '分析师组', '数据分析师组', 1);

-- 4. 用户-组织关联
INSERT INTO `sys_user_organization` (`user_id`, `org_id`) VALUES
(1, 1),  -- admin属于总部
(2, 2),  -- user1属于市场部
(3, 3);  -- user2属于技术部

-- 5. 用户-用户组关联
INSERT INTO `sys_user_group` (`user_id`, `group_id`) VALUES
(1, 1),  -- admin属于管理员组
(2, 3),  -- user1属于分析师组
(3, 2);  -- user2属于开发组

-- 6. 插入测试资源
INSERT INTO `sys_resource` (`id`, `resource_key`, `resource_name`, `resource_type`, `policy_id`, `description`, `status`) VALUES
(1, 'api_user_list', '用户列表接口', 'API', 1, '获取用户列表的API接口', 1),
(2, 'api_order_list', '订单列表接口', 'API', 1, '获取订单列表的API接口', 1),
(3, 'datasource_mysql', 'MySQL数据源', 'DATASOURCE', 2, '生产环境MySQL数据源', 1),
(4, 'report_sales', '销售报表', 'REPORT', 3, '销售数据统计报表', 1),
(5, 'report_finance', '财务报表', 'REPORT', 3, '财务数据统计报表', 1),
(6, 'menu_dashboard', '仪表盘菜单', 'MENU', 3, '系统仪表盘菜单', 1);

-- 7. 插入资源权限授权（Allow）
INSERT INTO `sys_resource_authorization` 
(`resource_id`, `subject_type`, `subject_id`, `permission_type`, `action`, `creator_id`) VALUES
-- admin对所有资源有USE权限
(1, 'USER', 1, 'ALLOW', 'USE', 1),
(2, 'USER', 1, 'ALLOW', 'USE', 1),
(3, 'USER', 1, 'ALLOW', 'USE', 1),
(4, 'USER', 1, 'ALLOW', 'VISIBILITY', 1),
(5, 'USER', 1, 'ALLOW', 'VISIBILITY', 1),
(6, 'USER', 1, 'ALLOW', 'VISIBILITY', 1),
-- 市场部对用户列表接口有USE权限
(1, 'ORG', 2, 'ALLOW', 'USE', 1),
-- 技术部对数据源有USE权限
(3, 'ORG', 3, 'ALLOW', 'USE', 1),
-- 分析师组对销售报表有VISIBILITY权限
(4, 'GROUP', 3, 'ALLOW', 'VISIBILITY', 1);

-- 8. 插入数据权限授权（仅API接口）
INSERT INTO `sys_data_authorization` 
(`resource_id`, `subject_type`, `subject_id`, `data_scope_type`, `data_scope_value`, `creator_id`) VALUES
-- admin可以查看所有数据（不设置数据范围，表示全部）
-- 市场部可以查看市场部及其下级部门的数据
(1, 'ORG', 2, 'DEPT', '[2, 4, 5]', 1),
-- user1可以查看自己的数据
(1, 'USER', 2, 'USER', '[2]', 1);


-- ============================================
-- YunCRM v1.5.1 权限配置
-- ============================================

-- 客服推单权限
INSERT INTO sys_permission (id, permission, permission_name, parent_id, create_time, update_time, create_user, update_user)
VALUES
    ('PERM_CUSTOMER_PUSH_READ', 'CUSTOMER_PUSH:READ', '查看客服推单', 'PERM_CUSTOMER_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_CUSTOMER_PUSH_ADD', 'CUSTOMER_PUSH:ADD', '添加客服推单', 'PERM_CUSTOMER_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_CUSTOMER_PUSH_UPDATE', 'CUSTOMER_PUSH:UPDATE', '更新客服推单', 'PERM_CUSTOMER_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_CUSTOMER_PUSH_DELETE', 'CUSTOMER_PUSH:DELETE', '删除客服推单', 'PERM_CUSTOMER_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_CUSTOMER_PUSH_DEAL', 'CUSTOMER_PUSH:DEAL', '标记推单成交', 'PERM_CUSTOMER_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin')
ON DUPLICATE KEY UPDATE update_time = UNIX_TIMESTAMP() * 1000;

-- 销售目标权限
INSERT INTO sys_permission (id, permission, permission_name, parent_id, create_time, update_time, create_user, update_user)
VALUES
    ('PERM_SALES_TARGET_READ', 'SALES_TARGET:READ', '查看销售目标', 'PERM_OPPORTUNITY_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_SALES_TARGET_ADD', 'SALES_TARGET:ADD', '创建销售目标', 'PERM_OPPORTUNITY_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_SALES_TARGET_UPDATE', 'SALES_TARGET:UPDATE', '更新销售目标', 'PERM_OPPORTUNITY_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin'),
    ('PERM_SALES_TARGET_DELETE', 'SALES_TARGET:DELETE', '删除销售目标', 'PERM_OPPORTUNITY_MANAGEMENT', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 'admin', 'admin')
ON DUPLICATE KEY UPDATE update_time = UNIX_TIMESTAMP() * 1000;

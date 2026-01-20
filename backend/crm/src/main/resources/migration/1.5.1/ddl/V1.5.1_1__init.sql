-- ============================================
-- YunCRM v1.5.1 新功能数据库迁移脚本
-- 包含: 合同赠送时间字段、客服推单表、销售目标表
-- ============================================

select database();

-- ============================================
-- 1. 合同表新增赠送时间字段
-- ============================================
ALTER TABLE contract
    ADD COLUMN gift_time BIGINT COMMENT '赠送时间(毫秒时间戳)' AFTER end_time;

-- ============================================
-- 2. 客服推单表
-- ============================================
CREATE TABLE customer_push
(
    id               VARCHAR(32)  NOT NULL COMMENT 'id',
    customer_id      VARCHAR(32)  NOT NULL COMMENT '客户ID',
    customer_name    VARCHAR(255) NOT NULL COMMENT '客户名称',
    contract_id      VARCHAR(32) COMMENT '合同ID',
    contract_number  VARCHAR(50) COMMENT '合同编号',
    push_count       INT          NOT NULL DEFAULT 0 COMMENT '推单数量',
    push_amount      DECIMAL(20, 10) NOT NULL DEFAULT 0 COMMENT '推单金额',
    deal_count       INT          NOT NULL DEFAULT 0 COMMENT '成交数量',
    deal_amount      DECIMAL(20, 10) NOT NULL DEFAULT 0 COMMENT '成交金额',
    push_user        VARCHAR(32)  NOT NULL COMMENT '推单人',
    push_time        BIGINT       NOT NULL COMMENT '推单时间',
    status           VARCHAR(32)  NOT NULL DEFAULT 'PENDING' COMMENT '推单状态(PENDING-待成交,DEAL-已成交)',
    remark           VARCHAR(500) COMMENT '备注',
    organization_id  VARCHAR(32)  NOT NULL COMMENT '组织ID',
    create_time      BIGINT       NOT NULL COMMENT '创建时间',
    update_time      BIGINT       NOT NULL COMMENT '更新时间',
    create_user      VARCHAR(32)  NOT NULL COMMENT '创建人',
    update_user      VARCHAR(32)  NOT NULL COMMENT '更新人',
    PRIMARY KEY (id)
) COMMENT = '客服推单'
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_general_ci;

-- 索引
CREATE INDEX idx_customer_id ON customer_push (customer_id ASC);
CREATE INDEX idx_contract_id ON customer_push (contract_id ASC);
CREATE INDEX idx_push_user ON customer_push (push_user ASC);
CREATE INDEX idx_organization_id ON customer_push (organization_id ASC);
CREATE INDEX idx_status ON customer_push (status ASC);
CREATE INDEX idx_push_time ON customer_push (push_time ASC);

-- ============================================
-- 3. 销售目标表
-- ============================================
CREATE TABLE sales_target
(
    id                VARCHAR(32)  NOT NULL COMMENT 'id',
    user_id           VARCHAR(32)  NOT NULL COMMENT '目标所属用户',
    user_name         VARCHAR(100) NOT NULL COMMENT '目标所属用户姓名',
    department_id     VARCHAR(32) COMMENT '目标所属部门',
    target_type       VARCHAR(32)  NOT NULL COMMENT '目标类型(YEAR-年度,MONTH-月度,WEEK-周)',
    target_year       INT          NOT NULL COMMENT '目标年份',
    target_month      INT COMMENT '目标月份( targetType=MONTH 时必填)',
    target_week       INT COMMENT '目标周数( targetType=WEEK 时必填)',
    customer_target   INT COMMENT '客户录入目标数量',
    customer_completed INT         DEFAULT 0 COMMENT '客户录入完成数量',
    contract_target   INT COMMENT '签约目标数量',
    contract_completed INT         DEFAULT 0 COMMENT '签约完成数量',
    amount_target     DECIMAL(20, 10) COMMENT '成交金额目标',
    amount_completed  DECIMAL(20, 10) DEFAULT 0 COMMENT '成交金额完成',
    status            VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE' COMMENT '目标状态(ACTIVE-进行中,COMPLETED-已完成,EXPIRED-已过期)',
    organization_id   VARCHAR(32)  NOT NULL COMMENT '组织ID',
    create_time       BIGINT       NOT NULL COMMENT '创建时间',
    update_time       BIGINT       NOT NULL COMMENT '更新时间',
    create_user       VARCHAR(32)  NOT NULL COMMENT '创建人',
    update_user       VARCHAR(32)  NOT NULL COMMENT '更新人',
    PRIMARY KEY (id)
) COMMENT = '销售目标'
ENGINE = InnoDB
DEFAULT CHARSET = utf8mb4
COLLATE = utf8mb4_general_ci;

-- 索引
CREATE INDEX idx_user_id ON sales_target (user_id ASC);
CREATE INDEX idx_department_id ON sales_target (department_id ASC);
CREATE INDEX idx_target_type ON sales_target (target_type ASC);
CREATE INDEX idx_target_year ON sales_target (target_year ASC);
CREATE INDEX idx_organization_id ON sales_target (organization_id ASC);
CREATE INDEX idx_status ON sales_target (status ASC);

-- 唯一索引: 同一用户同一类型同一周期只能有一个目标
CREATE UNIQUE INDEX uk_user_target_period ON sales_target (user_id, target_type, target_year, target_month, target_week);

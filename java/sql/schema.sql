-- =====================================================================
-- bkbits 管理系统 数据库建表脚本
-- 由实体类（@Table）分析生成，共 20 个实体 / 20 张表
--
-- 兼容性说明：
--   1. 主键与外键统一 BIGINT NOT NULL（应用层生成数值 ID），无自增；
--      例外：param 主键为参数键 name（VARCHAR(64)），role_data_scope 主键含数据域标识 data_scope（VARCHAR(64)）
--   2. 时间字段使用 DATETIME，MySQL/SQL Server 通用；
--      PostgreSQL/Oracle 请使用 TIMESTAMP
--   3. LogLogin.succeed 使用 BOOLEAN，Oracle 需替换为 NUMBER(1)
--   4. 枚举常量字段（sex/status/type/upload_status）使用 CHAR(1)
--   5. 未使用 ENGINE/CHARSET 等数据库专属子句，MySQL 默认 InnoDB/utf8mb4
-- =====================================================================

-- ---------------------------------------------------------------------
-- 部门表
-- ---------------------------------------------------------------------
CREATE TABLE dept (
    dept_id     BIGINT       NOT NULL COMMENT '部门编号',
    parent_id   BIGINT       NULL COMMENT '父级部门编号，为空表示顶级部门',
    name        VARCHAR(32)  NOT NULL COMMENT '部门名称',
    sort        INT          NOT NULL COMMENT '排序',
    status      CHAR(1)      NOT NULL COMMENT '状态 E=启用,D=禁用',
    create_by   BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    update_by   BIGINT       NULL COMMENT '更新人（user_id）',
    update_time DATETIME     NULL COMMENT '更新时间',
    delete_time DATETIME     NULL COMMENT '删除时间（逻辑删除）',
    PRIMARY KEY (dept_id)
);

CREATE INDEX idx_dept_parent_id ON dept (parent_id);
CREATE INDEX idx_dept_sort ON dept (sort);

-- ---------------------------------------------------------------------
-- 角色表
-- ---------------------------------------------------------------------
CREATE TABLE role (
    id          BIGINT       NOT NULL COMMENT '主键id',
    code        VARCHAR(64)  NOT NULL COMMENT '角色代码',
    name        VARCHAR(32)  NOT NULL COMMENT '角色名',
    sort        INT          NOT NULL COMMENT '排序',
    status      CHAR(1)      NOT NULL COMMENT '状态 E=启用,D=禁用',
    create_by   BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    update_by   BIGINT       NULL COMMENT '更新人（user_id）',
    update_time DATETIME     NULL COMMENT '更新时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_role_code ON role (code);
CREATE INDEX idx_role_sort ON role (sort);

-- ---------------------------------------------------------------------
-- 权限表
-- ---------------------------------------------------------------------
CREATE TABLE permission (
    id          BIGINT       NOT NULL COMMENT '主键id',
    parent_id   BIGINT       NULL COMMENT '父级权限，为空表示顶级权限',
    type        CHAR(1)      NOT NULL COMMENT '权限类型 D=目录,M=菜单,B=按钮',
    label       VARCHAR(32)  NOT NULL COMMENT '权限标签名（对外展示）',
    permission  VARCHAR(128) NULL COMMENT '权限，用 . 作为分隔符',
    path        VARCHAR(255) NULL COMMENT '路径',
    sort        INT          NOT NULL COMMENT '排序',
    component   VARCHAR(255) NULL COMMENT '组件',
    status      CHAR(1)      NOT NULL COMMENT '状态 E=启用,D=禁用',
    create_by   BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    update_by   BIGINT       NULL COMMENT '更新人（user_id）',
    update_time DATETIME     NULL COMMENT '更新时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_permission_parent_id ON permission (parent_id);
CREATE INDEX idx_permission_permission ON permission (permission);
CREATE INDEX idx_permission_sort ON permission (sort);

-- ---------------------------------------------------------------------
-- 权限数据域表
-- ---------------------------------------------------------------------
CREATE TABLE permission_data_scope (
    id            BIGINT      NOT NULL COMMENT '主键id',
    permission_id BIGINT      NOT NULL COMMENT '所属权限id',
    data_scope    VARCHAR(64) NOT NULL COMMENT '数据域',
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX uk_permission_data_scope ON permission_data_scope (permission_id, data_scope);
CREATE INDEX idx_permission_data_scope_permission_id ON permission_data_scope (permission_id);

-- ---------------------------------------------------------------------
-- 用户表
-- ---------------------------------------------------------------------
CREATE TABLE user (
    user_id      BIGINT       NOT NULL COMMENT '主键id',
    user_name    VARCHAR(32)  NOT NULL COMMENT '用户名',
    password     VARCHAR(128) NOT NULL COMMENT '密码',
    email        VARCHAR(64)  NULL COMMENT '邮箱',
    phone        VARCHAR(20)  NULL COMMENT '手机号',
    real_name    VARCHAR(64)  NOT NULL COMMENT '真实姓名',
    sex          CHAR(1)      NOT NULL COMMENT '性别 M=男,F=女,U=未知',
    status       CHAR(1)      NOT NULL COMMENT '状态 E=启用,D=禁用',
    last_dept_id BIGINT       NULL COMMENT '最后选择部门id',
    create_by    BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time  DATETIME     NOT NULL COMMENT '创建时间',
    update_by    BIGINT       NULL COMMENT '更新人（user_id）',
    update_time  DATETIME     NULL COMMENT '更新时间',
    delete_time  DATETIME     NULL COMMENT '删除时间（逻辑删除）',
    PRIMARY KEY (user_id)
);

CREATE UNIQUE INDEX uk_user_user_name ON user (user_name);
CREATE UNIQUE INDEX uk_user_phone ON user (phone);
CREATE UNIQUE INDEX uk_user_email ON user (email);
CREATE INDEX idx_user_last_dept_id ON user (last_dept_id);

-- ---------------------------------------------------------------------
-- 角色数据域表
-- ---------------------------------------------------------------------
CREATE TABLE role_data_scope (
    role_id    BIGINT      NOT NULL COMMENT '角色id',
    data_scope VARCHAR(64) NOT NULL COMMENT '数据域',
    PRIMARY KEY (role_id, data_scope)
);

-- ---------------------------------------------------------------------
-- 角色权限关联表
-- ---------------------------------------------------------------------
CREATE TABLE role_permission_rel (
    role_id       BIGINT NOT NULL COMMENT '关联角色id',
    permission_id BIGINT NOT NULL COMMENT '关联权限id',
    PRIMARY KEY (role_id, permission_id)
);

CREATE INDEX idx_role_permission_permission_id ON role_permission_rel (permission_id);

-- ---------------------------------------------------------------------
-- 角色菜单数据域关联表
-- ---------------------------------------------------------------------
CREATE TABLE role_permission_data_scope_rel (
    id            BIGINT      NOT NULL COMMENT '主键id',
    role_id       BIGINT      NOT NULL COMMENT '角色id',
    permission_id BIGINT      NOT NULL COMMENT '权限id',
    data_scope    VARCHAR(64) NOT NULL COMMENT '数据域',
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX uk_role_permission_data_scope_rel ON role_permission_data_scope_rel (role_id, permission_id, data_scope);
CREATE INDEX idx_role_permission_data_scope_rel_permission_id ON role_permission_data_scope_rel (permission_id);

-- ---------------------------------------------------------------------
-- 用户角色关联表
-- ---------------------------------------------------------------------
CREATE TABLE user_role_rel (
    user_id BIGINT NOT NULL COMMENT '关联用户id',
    role_id BIGINT NOT NULL COMMENT '关联角色id',
    PRIMARY KEY (user_id, role_id)
);

CREATE INDEX idx_user_role_role_id ON user_role_rel (role_id);

-- ---------------------------------------------------------------------
-- 用户部门关联表
-- ---------------------------------------------------------------------
CREATE TABLE user_dept_rel (
    user_id BIGINT NOT NULL COMMENT '关联用户id',
    dept_id BIGINT NOT NULL COMMENT '关联部门id',
    PRIMARY KEY (user_id, dept_id)
);

CREATE INDEX idx_user_dept_dept_id ON user_dept_rel (dept_id);

-- ---------------------------------------------------------------------
-- 通知表
-- ---------------------------------------------------------------------
CREATE TABLE notification (
    id           BIGINT       NOT NULL COMMENT '主键id',
    type         CHAR(1)      NOT NULL COMMENT '通知类型 M=站内消息,D=部门通知,U=用户通知',
    target_id    BIGINT       NULL COMMENT '通知目标id，站内消息时忽略，部门通知为部门id，用户通知时为用户id',
    title        VARCHAR(255) NOT NULL COMMENT '通知标题',
    content      TEXT         NULL COMMENT '通知内容',
    publish_time DATETIME     NULL COMMENT '发布时间',
    expired_time DATETIME     NULL COMMENT '过期时间',
    create_by    BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time  DATETIME     NOT NULL COMMENT '创建时间',
    update_by    BIGINT       NULL COMMENT '更新人（user_id）',
    update_time  DATETIME     NULL COMMENT '更新时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_notification_target ON notification (type, target_id);
CREATE INDEX idx_notification_publish_time ON notification (publish_time);

-- ---------------------------------------------------------------------
-- 通知已读记录表
-- ---------------------------------------------------------------------
CREATE TABLE notification_read (
    id              BIGINT   NOT NULL COMMENT '主键id',
    notification_id BIGINT   NOT NULL COMMENT '通知编号',
    user_id         BIGINT   NOT NULL COMMENT '用户编号',
    read_time       DATETIME NULL COMMENT '阅读时间',
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX uk_notification_read ON notification_read (notification_id, user_id);
CREATE INDEX idx_notification_read_user_id ON notification_read (user_id);

-- ---------------------------------------------------------------------
-- 操作日志表
-- ---------------------------------------------------------------------
CREATE TABLE log_operation (
    id          BIGINT       NOT NULL COMMENT '日志编号',
    name        VARCHAR(32)  NULL COMMENT '日志名称',
    type        VARCHAR(32)  NULL COMMENT '日志类型（业务自定义）',
    module      VARCHAR(64)  NULL COMMENT '模块',
    method      VARCHAR(255) NULL COMMENT '函数路径',
    args        TEXT         NULL COMMENT '请求参数',
    result      TEXT         NULL COMMENT '返回结果',
    ip          VARCHAR(64)  NULL COMMENT '操作IP',
    user_agent  VARCHAR(512) NULL COMMENT 'UserAgent记录',
    url         VARCHAR(255) NULL COMMENT '访问的url',
    cost_time   INT          NULL COMMENT '花费时间',
    remark      VARCHAR(512) NULL COMMENT '备注',
    create_by   BIGINT       NOT NULL COMMENT '创建者（user_id）',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_log_operation_create_time ON log_operation (create_time);
CREATE INDEX idx_log_operation_module ON log_operation (module);

-- ---------------------------------------------------------------------
-- 登录日志表
-- ---------------------------------------------------------------------
CREATE TABLE log_login (
    id          BIGINT       NOT NULL COMMENT '日志编号',
    type        CHAR(1)      NOT NULL COMMENT '登录类型 I=登录,O=注销',
    succeed     BOOLEAN      NOT NULL COMMENT '登录是否成功（Oracle 请用 NUMBER(1)）',
    fail_reason VARCHAR(255) NULL COMMENT '失败原因',
    ip          VARCHAR(64)  NULL COMMENT '登录ip',
    device      VARCHAR(255) NULL COMMENT '登录设备',
    user_agent  VARCHAR(512) NULL COMMENT 'UserAgent',
    cost_time   INT          NULL COMMENT '花费时间',
    create_by   BIGINT       NOT NULL COMMENT '登陆者（user_id）',
    create_time DATETIME     NOT NULL COMMENT '登录时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_log_login_create_time ON log_login (create_time);

-- ---------------------------------------------------------------------
-- 上传文件表
-- ---------------------------------------------------------------------
CREATE TABLE upload_file (
    id           BIGINT       NOT NULL COMMENT '文件id',
    path         VARCHAR(255) NULL COMMENT '保存路径',
    content_type VARCHAR(128) NULL COMMENT '文件类型',
    file_size    BIGINT       NULL COMMENT '文件大小',
    file_name    VARCHAR(255) NULL COMMENT '文件名称',
    hash         VARCHAR(64)  NULL COMMENT '文件哈希',
    create_by    BIGINT       NOT NULL COMMENT '创建者（user_id）',
    create_time  DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_upload_file_hash ON upload_file (hash);

-- ---------------------------------------------------------------------
-- 上传任务表
-- ---------------------------------------------------------------------
CREATE TABLE upload_task (
    id            BIGINT       NOT NULL COMMENT '任务id',
    upload_status CHAR(1)      NULL COMMENT '任务状态 S=成功完成,A=任务丢弃,W=等待上传',
    path          VARCHAR(255) NULL COMMENT '保存路径',
    content_type  VARCHAR(128) NULL COMMENT '文件类型',
    file_size     BIGINT       NULL COMMENT '文件大小',
    file_name     VARCHAR(255) NULL COMMENT '文件名称',
    hash          VARCHAR(64)  NULL COMMENT '文件哈希',
    create_by     BIGINT       NOT NULL COMMENT '创建者（user_id）',
    create_time   DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------
-- 上传任务分片表
-- ---------------------------------------------------------------------
CREATE TABLE upload_task_piece (
    id            BIGINT       NOT NULL COMMENT '主键id',
    upload_id     BIGINT       NOT NULL COMMENT '上传任务id',
    file_index    BIGINT       NOT NULL COMMENT '文件序号，从0开始',
    upload_status CHAR(1)      NULL COMMENT '任务状态 S=成功完成,W=等待上传',
    path          VARCHAR(255) NULL COMMENT '保存路径',
    file_size     BIGINT       NULL COMMENT '文件大小',
    hash          VARCHAR(64)  NULL COMMENT '文件哈希',
    create_by     BIGINT       NOT NULL COMMENT '创建者（user_id）',
    create_time   DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX uk_upload_task_piece ON upload_task_piece (upload_id, file_index);
CREATE INDEX idx_upload_task_piece_upload_id ON upload_task_piece (upload_id);

-- ---------------------------------------------------------------------
-- 系统字典表
-- ---------------------------------------------------------------------
CREATE TABLE dict (
    id          BIGINT       NOT NULL COMMENT '主键id',
    name        VARCHAR(128)  NOT NULL COMMENT '字典键',
    label       VARCHAR(64)  NOT NULL COMMENT '字典名称',
    sort        INT          NOT NULL COMMENT '排序',
    type        CHAR(1)      NOT NULL COMMENT '字典类型 S=系统字典,U=用户字典',
    remark      VARCHAR(512) NULL COMMENT '备注',
    create_by   BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    update_by   BIGINT       NULL COMMENT '更新人（user_id）',
    update_time DATETIME     NULL COMMENT '更新时间',
    PRIMARY KEY (id)
);

CREATE INDEX idx_dict_name ON dict (name);
CREATE INDEX idx_dict_sort ON dict (sort);

-- ---------------------------------------------------------------------
-- 系统字典值表
-- ---------------------------------------------------------------------
CREATE TABLE dict_value (
    id        BIGINT       NOT NULL COMMENT '主键id',
    dict_id   BIGINT       NOT NULL COMMENT '关联字典id',
    name      VARCHAR(128)  NOT NULL COMMENT '值键',
    label     VARCHAR(64)  NOT NULL COMMENT '值名称',
    sort      INT          NOT NULL COMMENT '排序',
    value     VARCHAR(255) NULL COMMENT '值',
    type      CHAR(1)      NULL COMMENT '类型 S=成功,I=信息,W=警告,E=错误',
    color     VARCHAR(32)  NULL COMMENT '颜色',
    remark    VARCHAR(512) NULL COMMENT '备注',
    PRIMARY KEY (id)
);

CREATE INDEX idx_dict_value_dict_id ON dict_value (dict_id);
CREATE INDEX idx_dict_value_sort ON dict_value (sort);

-- ---------------------------------------------------------------------
-- 系统参数表
-- ---------------------------------------------------------------------
CREATE TABLE param (
    name        VARCHAR(128)  NOT NULL COMMENT '参数键',
    label       VARCHAR(64)  NOT NULL COMMENT '参数名称',
    sort        INT          NOT NULL COMMENT '排序',
    value       VARCHAR(255) NULL COMMENT '参数值',
    type        CHAR(1)      NOT NULL COMMENT '参数类型 S=系统参数,U=用户参数',
    remark      VARCHAR(512) NULL COMMENT '备注',
    create_by   BIGINT       NOT NULL COMMENT '创建人（user_id）',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    update_by   BIGINT       NULL COMMENT '更新人（user_id）',
    update_time DATETIME     NULL COMMENT '更新时间',
    PRIMARY KEY (name)
);

CREATE INDEX idx_param_sort ON param (sort);

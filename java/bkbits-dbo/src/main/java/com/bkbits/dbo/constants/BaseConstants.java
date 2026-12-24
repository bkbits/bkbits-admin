package com.bkbits.dbo.constants;

/**
 * 基础常量定义
 */
public interface BaseConstants {

    /**
     * 权限缓存tag
     */
    String CACHE_TAG_AUTH = "PermissionAuth";

    /**
     * 性别：男
     */
    String SEX_MAN = "M";

    /**
     * 性别：女
     */
    String SEX_FEMALE = "F";

    /**
     * 性别：未知
     */
    String SEX_UNKNOWN = "U";

    /**
     * 权限类型：目录
     */
    String PERMISSION_DIRECTORY = "D";

    /**
     * 权限类型：菜单
     */
    String PERMISSION_MENU = "M";

    /**
     * 权限类型：按钮
     */
    String PERMISSION_BUTTON = "B";

    /**
     * 数据权限：绑定所有
     */
    String DATA_PERMISSION_TARGET_ALL = "A";

    /**
     * 数据权限：角色绑定
     */
    String DATA_PERMISSION_TARGET_ROLE = "R";

    /**
     * 数据权限：权限绑定
     */
    String DATA_PERMISSION_TARGET_PERMISSION = "P";

    /**
     * 状态：启用
     */
    String STATUS_ENABLED = "E";

    /**
     * 状态：禁用
     */
    String STATUS_DISABLED = "D";

    /**
     * 通知类型：站内消息
     */
    String NOTIFICATION_TYPE_MESSAGE = "M";

    /**
     * 通知类型：部门通知
     */
    String NOTIFICATION_TYPE_DEPT = "D";

    /**
     * 通知类型：用户通知
     */
    String NOTIFICATION_TYPE_USER = "U";


    /**
     * 参数类型: 系统参数
     */
    String PARAM_TYPE_SYSTEM = "S";
    /**
     * 参数类型: 用户参数
     */
    String PARAM_TYPE_USER = "U";

    /**
     * 字典类型: 系统字典
     */
    String DICT_TYPE_SYSTEM = "S";
    /**
     * 字典类型: 用户字典
     */
    String DICT_TYPE_USER = "U";

    /**
     * 标签类型：SUCCESS
     */
    String LABEL_TYPE_DEBUG = "S";
    /**
     * 标签类型：INFO
     */
    String LABEL_TYPE_INFO = "I";
    /**
     * 标签类型：WARN
     */
    String LABEL_TYPE_WARN = "W";
    /**
     * 标签类型：ERROR
     */
    String LABEL_TYPE_ERROR = "E";
}

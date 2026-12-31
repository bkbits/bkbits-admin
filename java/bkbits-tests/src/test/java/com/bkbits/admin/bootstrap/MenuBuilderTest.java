package com.bkbits.admin.bootstrap;

import com.bkbits.admin.permission.OnlyOwnDeptDataScope;
import com.bkbits.admin.permission.OnlySelfDataScope;
import com.bkbits.admin.sys.pojo.DataScopeVO;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.Permission;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link MenuBuilder} 单元测试。
 */
class MenuBuilderTest {

    @Test
    void buildsFullMenuTreeWithDataScopes() {
        MenuBuilded builded = MenuBuilder.builder()
                .dir().label("系统管理").path("/sys")
                    .menu().label("部门管理").permission("sys.dept").path("dept").component("System/Dept")
                        .btn().label("部门查询").permission("sys.dept.query")
                            .data().dataScope(OnlyOwnDeptDataScope.NAME)
                            .data().dataScope(OnlySelfDataScope.NAME)
                        .btn().label("部门新增").permission("sys.dept.add")
                    .end()
                .end()
                .build();

        // 深度优先展平：目录、菜单、两个按钮
        List<Permission> permissions = builded.getPermissions();
        assertEquals(4, permissions.size());

        Permission dir = permissions.get(0);
        assertEquals(BaseConstants.PERMISSION_DIRECTORY, dir.getType());
        assertEquals("系统管理", dir.getLabel());
        assertEquals("/sys", dir.getPath());
        assertEquals(BaseConstants.STATUS_ENABLED, dir.getStatus());
        assertEquals(1, dir.getSort());
        assertNull(dir.getPermission());

        Permission menu = permissions.get(1);
        assertEquals(BaseConstants.PERMISSION_MENU, menu.getType());
        assertEquals("部门管理", menu.getLabel());
        assertEquals("sys.dept", menu.getPermission());
        assertEquals("dept", menu.getPath());
        assertEquals("System/Dept", menu.getComponent());
        assertEquals(BaseConstants.STATUS_ENABLED, menu.getStatus());
        assertEquals(2, menu.getSort());

        Permission queryBtn = permissions.get(2);
        assertEquals(BaseConstants.PERMISSION_BUTTON, queryBtn.getType());
        assertEquals("部门查询", queryBtn.getLabel());
        assertEquals("sys.dept.query", queryBtn.getPermission());
        assertEquals(3, queryBtn.getSort());

        Permission addBtn = permissions.get(3);
        assertEquals("部门新增", addBtn.getLabel());
        assertEquals("sys.dept.add", addBtn.getPermission());
        assertEquals(4, addBtn.getSort());

        // 树结构：目录 -> 菜单 -> 两个按钮
        assertNotNull(dir.getChildren());
        assertEquals(1, dir.getChildren().size());
        assertNotNull(menu.getChildren());
        assertEquals(2, menu.getChildren().size());

        // 数据域按权限标识汇总，DataScopeVO 只有 dataScope，无名称
        Map<String, List<DataScopeVO>> dataScopes = builded.getDataScopes();
        assertEquals(1, dataScopes.size());
        List<DataScopeVO> scopes = dataScopes.get("sys.dept.query");
        assertNotNull(scopes);
        assertEquals(2, scopes.size());
        assertEquals(OnlyOwnDeptDataScope.NAME, scopes.get(0).getDataScope());
        assertEquals(OnlySelfDataScope.NAME, scopes.get(1).getDataScope());
        assertNull(scopes.get(0).getName());
        assertNull(scopes.get(1).getName());
    }

    @Test
    void multipleRootsAndSiblingMenus() {
        MenuBuilded builded = MenuBuilder.builder()
                .dir().label("系统管理").path("/sys")
                    .menu().label("用户管理").permission("sys.user").path("user").component("System/User")
                    .end()
                    .menu().label("角色管理").permission("sys.role").path("role").component("System/Role")
                    .end()
                .end()
                .dir().label("业务管理").path("/biz")
                .end()
                .build();

        List<Permission> permissions = builded.getPermissions();
        assertEquals(4, permissions.size());

        Permission sysDir = permissions.get(0);
        assertNotNull(sysDir.getChildren());
        assertEquals(2, sysDir.getChildren().size());
        assertEquals(2, sysDir.getChildren().get(0).getSort());
        assertEquals(3, sysDir.getChildren().get(1).getSort());

        Permission bizDir = permissions.get(3);
        assertEquals("业务管理", bizDir.getLabel());
        assertEquals(4, bizDir.getSort());
        assertNull(bizDir.getChildren());
        assertTrue(builded.getDataScopes().isEmpty());
    }

    @Test
    void leafNodesDoNotNeedEnd() {
        MenuBuilded builded = MenuBuilder.builder()
                .dir().label("系统管理").path("/sys")
                    .menu().label("用户管理").permission("sys.user").path("user")
                        .btn().label("用户查询").permission("sys.user.query")
                            .data().dataScope(OnlyOwnDeptDataScope.NAME)
                        .btn().label("用户新增").permission("sys.user.add")
                .end()
                .build();

        Permission menu = builded.getPermissions().get(1);
        assertNotNull(menu.getChildren());
        assertEquals(2, menu.getChildren().size());
        assertEquals("用户查询", menu.getChildren().get(0).getLabel());
        assertEquals("用户新增", menu.getChildren().get(1).getLabel());
        assertEquals(1, builded.getDataScopes().get("sys.user.query").size());
    }

    @Test
    void dataScopesGroupedByQueryPermission() {
        MenuBuilded builded = MenuBuilder.builder()
                .dir().label("系统管理").path("/sys")
                    .menu().label("用户管理").permission("sys.user").path("user")
                        .btn().label("用户查询").permission("sys.user.query")
                            .data().dataScope(OnlyOwnDeptDataScope.NAME)
                        .btn().label("角色查询").permission("sys.role.query")
                            .data().dataScope(OnlySelfDataScope.NAME)
                .end()
                .build();

        Map<String, List<DataScopeVO>> dataScopes = builded.getDataScopes();
        assertEquals(2, dataScopes.size());
        assertEquals(OnlyOwnDeptDataScope.NAME, dataScopes.get("sys.user.query").get(0).getDataScope());
        assertEquals(OnlySelfDataScope.NAME, dataScopes.get("sys.role.query").get(0).getDataScope());
    }

    @Test
    void laterDataScopeOverridesSameDataNode() {
        MenuBuilded builded = MenuBuilder.builder()
                .menu().label("用户管理").permission("sys.user").path("user")
                    .btn().label("用户查询").permission("sys.user.query")
                        .data().dataScope(OnlyOwnDeptDataScope.NAME).dataScope(OnlySelfDataScope.NAME)
                    .end()
                .build();

        List<DataScopeVO> scopes = builded.getDataScopes().get("sys.user.query");
        assertEquals(1, scopes.size());
        assertEquals(OnlySelfDataScope.NAME, scopes.get(0).getDataScope());
    }

    @Test
    void buildWithoutAnyNodeThrows() {
        assertThrows(IllegalStateException.class, () -> MenuBuilder.builder().build());
    }

    @Test
    void extraEndsAreIgnored() {
        MenuBuilded builded = MenuBuilder.builder()
                .dir().label("系统管理").path("/sys")
                    .menu().label("菜单管理").permission("sys.permission").path("menu").component("System/Menu")
                        .btn().label("菜单查询").permission("sys.permission.query")
                            .data().dataScope(OnlyOwnDeptDataScope.NAME)
                        .end()
                    .end()
                .end()
                .end()
                .build();

        assertEquals(3, builded.getPermissions().size());
        assertEquals(1, builded.getDataScopes().get("sys.permission.query").size());
    }

    @Test
    void dataRequiresQueryPermission() {
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().menu().label("用户管理").permission("sys.user").data());
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().btn().label("用户新增").permission("sys.user.add").data());
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().btn().label("用户查询").data());
    }

    @Test
    void dataRequiresOwnerNode() {
        assertThrows(IllegalStateException.class, () -> MenuBuilder.builder().data());
    }

    @Test
    void dataAfterEndWithoutOwnerThrows() {
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder()
                        .menu().label("用户管理").permission("sys.user")
                            .btn().label("用户查询").permission("sys.user.query")
                            .end()
                            .data());
    }

    @Test
    void dataScopeOnlyOnDataNode() {
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().menu().label("用户管理").permission("sys.user").dataScope("x"));
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().dataScope("x"));
    }

    @Test
    void dataNodeRejectsPermissionProperties() {
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().btn().label("用户查询").permission("sys.user.query").data().label("x"));
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().btn().label("用户查询").permission("sys.user.query").data().permission("x"));
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().btn().label("用户查询").permission("sys.user.query").data().path("/x"));
        assertThrows(IllegalStateException.class,
                () -> MenuBuilder.builder().btn().label("用户查询").permission("sys.user.query").data().component("x"));
    }

    @Test
    void permissionPropertiesWithoutNodeThrow() {
        assertThrows(IllegalStateException.class, () -> MenuBuilder.builder().label("x"));
        assertThrows(IllegalStateException.class, () -> MenuBuilder.builder().permission("x"));
        assertThrows(IllegalStateException.class, () -> MenuBuilder.builder().path("x"));
        assertThrows(IllegalStateException.class, () -> MenuBuilder.builder().component("x"));
    }

    @Test
    void newNodeClosesDataContext() {
        MenuBuilded builded = MenuBuilder.builder()
                .menu().label("用户管理").permission("sys.user").path("user")
                    .btn().label("用户查询").permission("sys.user.query")
                        .data().dataScope(OnlyOwnDeptDataScope.NAME)
                    .btn().label("用户新增").permission("sys.user.add")
                    .end()
                .build();

        Permission menu = builded.getPermissions().get(0);
        assertNotNull(menu.getChildren());
        assertEquals(2, menu.getChildren().size());
        assertEquals("用户新增", menu.getChildren().get(1).getLabel());
        assertEquals(1, builded.getDataScopes().get("sys.user.query").size());
    }

    @Test
    void endClosesMenuAndAllowsNewRoot() {
        MenuBuilded builded = MenuBuilder.builder()
                .menu().label("用户管理").permission("sys.user").path("user")
                    .btn().label("用户查询").permission("sys.user.query")
                        .data().dataScope(OnlyOwnDeptDataScope.NAME)
                    .end()
                .menu().label("角色管理").permission("sys.role").path("role")
                .end()
                .build();

        // 展平后：menu1、menu1 下的按钮、menu2
        List<Permission> permissions = builded.getPermissions();
        assertEquals(3, permissions.size());
        assertEquals("用户管理", permissions.get(0).getLabel());
        assertEquals("用户查询", permissions.get(1).getLabel());
        assertEquals("角色管理", permissions.get(2).getLabel());
    }
}

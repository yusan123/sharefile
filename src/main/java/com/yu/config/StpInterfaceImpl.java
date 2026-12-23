package com.yu.config;

import cn.dev33.satoken.stp.StpInterface;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {
    @Value("${sharefile.admin-username}")
    private String adminUsername;

    /**
     * 角色划分：管理员账号为admin角色，其余登录账号为guest角色
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if (adminUsername.equals(loginId)) {
            return Collections.singletonList("admin");
        }
        return Collections.singletonList("guest");
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return null;
    }
}

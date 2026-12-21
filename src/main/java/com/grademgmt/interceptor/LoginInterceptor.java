package com.grademgmt.interceptor;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;

import java.util.Map;

/**
 * 登录校验拦截器：
 * 未登录一律返回 login，跳回登录页；
 * 若配置了 role 参数，则同时校验角色（teacher / student），防止越权访问。
 */
public class LoginInterceptor extends AbstractInterceptor {

    /** 允许访问的角色，为空表示只要登录即可 */
    private String role;

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = ActionContext.getContext().getSession();
        Object loginRole = session.get("role");

        if (loginRole == null) {
            return "login";
        }
        if (role != null && !role.isEmpty() && !role.equals(loginRole)) {
            return "login";
        }
        return invocation.invoke();
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}

package com.grademgmt.action;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.Map;

/**
 * 退出登录 Action：清空 Session 后回到登录页
 */
public class LogoutAction extends ActionSupport {

    @Override
    public String execute() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        session.clear();
        return SUCCESS;
    }
}

package com.grademgmt.action;

import com.grademgmt.dao.StudentDao;
import com.grademgmt.dao.TeacherDao;
import com.grademgmt.entity.Student;
import com.grademgmt.entity.Teacher;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.Map;

/**
 * 登录 Action：根据选择的角色分别校验教师表或学生表
 */
public class LoginAction extends ActionSupport {

    /** 登录角色：teacher 教师，student 学生 */
    private String role;
    /** 登录账号：教师为工号，学生为姓名（也兼容学号） */
    private String username;
    private String password;

    private final TeacherDao teacherDao = new TeacherDao();
    private final StudentDao studentDao = new StudentDao();

    @Override
    public String execute() {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            addActionError("账号和密码不能为空");
            return INPUT;
        }

        String account = username.trim();
        Map<String, Object> session = ActionContext.getContext().getSession();

        if ("teacher".equals(role)) {
            Teacher t = teacherDao.findByNoAndPassword(account, password);
            if (t == null) {
                addActionError("教师工号或密码错误");
                return INPUT;
            }
            session.put("role", "teacher");
            session.put("userId", t.getId());
            session.put("userName", t.getName());
            session.put("userNo", t.getTeacherNo());
            return "teacher";
        }

        Student s = studentDao.findByAccountAndPassword(account, password);
        if (s == null) {
            addActionError("学生姓名（或学号）与密码不匹配");
            return INPUT;
        }
        session.put("role", "student");
        session.put("userId", s.getId());
        session.put("userName", s.getName());
        session.put("userNo", s.getStudentNo());
        session.put("className", s.getClassName());
        return "student";
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

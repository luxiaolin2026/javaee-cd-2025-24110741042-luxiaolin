<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/common/head.jspf" %>

<div class="card" style="max-width: 440px; margin: 60px auto;">
    <h2>用户登录</h2>
    <s:actionerror/>

    <form action="${pageContext.request.contextPath}/login.action" method="post">
        <div class="form-row">
            <label for="role">登录角色</label>
            <select id="role" name="role">
                <option value="teacher">教师</option>
                <option value="student">学生</option>
            </select>
        </div>
        <div class="form-row">
            <label for="username">账号（教师工号 / 学生姓名）</label>
            <input type="text" id="username" name="username" placeholder="例如 T001 或 张三" required>
        </div>
        <div class="form-row">
            <label for="password">密码</label>
            <input type="password" id="password" name="password" placeholder="请输入密码" required>
        </div>
        <button type="submit" class="btn" style="width: 100%;">登 录</button>
    </form>

    <div style="margin-top: 20px; font-size: 13px; color: #7b8aa3; line-height: 1.8;">
        <b>账号规则</b>：教师工号 <b>T001 ~ T003</b>；学生<b>直接输入姓名</b>（张三、李四、王五、赵六、钱七、孙八、周九、吴十、郑一、王二），也兼容学号 S2026001 ~ S2026010<br>
        初始密码统一为 <b>123456</b>，登录后看到的成绩属于当前账号本人
    </div>
</div>

<%@ include file="/common/foot.jspf" %>

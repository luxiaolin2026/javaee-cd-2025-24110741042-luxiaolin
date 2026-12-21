<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/common/head.jspf" %>

<div class="card" style="max-width: 620px;">
    <h2>${id > 0 ? '修改成绩' : '录入成绩'}</h2>

    <s:actionerror/>

    <form action="${pageContext.request.contextPath}/scoreSave.action" method="post">
        <input type="hidden" name="id" value="${id}">

        <div class="form-row">
            <label for="studentId">学生</label>
            <select id="studentId" name="studentId" required>
                <option value="0">请选择学生</option>
                <c:forEach items="${students}" var="stu">
                    <option value="${stu.id}" <c:if test="${stu.id == studentId}">selected</c:if>>
                        ${stu.studentNo} - ${stu.name}（${stu.className}）
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="form-row">
            <label for="courseId">课程</label>
            <select id="courseId" name="courseId" required>
                <option value="0">请选择课程</option>
                <c:forEach items="${courses}" var="c">
                    <option value="${c.id}" <c:if test="${c.id == courseId}">selected</c:if>>${c.courseName}</option>
                </c:forEach>
            </select>
        </div>

        <div class="form-row">
            <label for="scoreValue">分数（0 ~ 100，可保留一位小数）</label>
            <input type="number" id="scoreValue" name="scoreValue" min="0" max="100" step="0.5"
                   value="${scoreValue}" required>
        </div>

        <button type="submit" class="btn">保存</button>
        <a class="btn btn-light" href="${pageContext.request.contextPath}/scoreList.action">返回列表</a>
    </form>
</div>

<%@ include file="/common/foot.jspf" %>

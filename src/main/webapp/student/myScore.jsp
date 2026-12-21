<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/common/head.jspf" %>

<div class="card">
    <h2>我的成绩</h2>

    <div class="stat-grid" style="margin-bottom: 22px;">
        <div class="stat-box">
            <div class="label">已录入课程数</div>
            <div class="value">${scores.size()}</div>
        </div>
        <div class="stat-box">
            <div class="label">总分</div>
            <div class="value">${totalScore}</div>
        </div>
        <div class="stat-box">
            <div class="label">平均分</div>
            <div class="value">${avgScore}</div>
        </div>
        <div class="stat-box">
            <div class="label">及格门数</div>
            <div class="value">${passCount}</div>
        </div>
    </div>

    <table>
        <thead>
        <tr>
            <th>课程</th>
            <th>分数</th>
            <th>是否及格</th>
            <th>录入教师</th>
            <th>更新时间</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${scores}" var="item">
            <tr>
                <td>${item.courseName}</td>
                <td>${item.score}</td>
                <td>
                    <c:choose>
                        <c:when test="${item.score >= 60}"><span class="pass">及格</span></c:when>
                        <c:otherwise><span class="fail">不及格</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${item.teacherName}</td>
                <td>${item.updatedAt}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty scores}">
            <tr>
                <td colspan="5" class="empty">暂无成绩记录</td>
            </tr>
        </c:if>
        </tbody>
    </table>
</div>

<%@ include file="/common/foot.jspf" %>

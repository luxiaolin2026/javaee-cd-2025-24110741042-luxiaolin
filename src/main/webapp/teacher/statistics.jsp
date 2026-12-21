<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/common/head.jspf" %>

<div class="card">
    <h2>成绩统计（按课程）</h2>

    <table>
        <thead>
        <tr>
            <th>课程</th>
            <th>录入人数</th>
            <th>平均分</th>
            <th>最高分</th>
            <th>最低分</th>
            <th>及格人数</th>
            <th>及格率</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${stats}" var="st">
            <tr>
                <td>${st.courseName}</td>
                <td>${st.count}</td>
                <td>${st.avgScore}</td>
                <td>${st.maxScore}</td>
                <td>${st.minScore}</td>
                <td>${st.passCount}</td>
                <td>
                    <c:choose>
                        <c:when test="${st.passRate >= 80}"><span class="pass">${st.passRate}%</span></c:when>
                        <c:when test="${st.passRate >= 60}">${st.passRate}%</c:when>
                        <c:otherwise><span class="fail">${st.passRate}%</span></c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty stats}">
            <tr>
                <td colspan="7" class="empty">暂无成绩数据，请先录入成绩</td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <div style="margin-top: 18px; font-size: 13px; color: #7b8aa3;">
        说明：及格线为 60 分；及格率 = 及格人数 / 录入人数 × 100%。
    </div>
</div>

<%@ include file="/common/foot.jspf" %>

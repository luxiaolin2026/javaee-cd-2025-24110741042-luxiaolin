<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/common/head.jspf" %>

<div class="card">
    <h2>成绩列表</h2>

    <s:actionmessage/>

    <form class="toolbar" action="${pageContext.request.contextPath}/scoreList.action" method="get">
        <select name="filterCourseId">
            <option value="0">全部课程</option>
            <c:forEach items="${courses}" var="c">
                <option value="${c.id}" <c:if test="${c.id == filterCourseId}">selected</c:if>>${c.courseName}</option>
            </c:forEach>
        </select>
        <select name="className">
            <option value="">全部班级</option>
            <c:forEach items="${classes}" var="cls">
                <option value="${cls}" <c:if test="${cls == className}">selected</c:if>>${cls}</option>
            </c:forEach>
        </select>
        <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="输入学号或姓名搜索">
        <input type="hidden" name="size" value="${size}">
        <input type="hidden" name="sort" value="${sort}">
        <input type="hidden" name="dir" value="${dir}">
        <button type="submit" class="btn">查询</button>
        <a class="btn btn-light" href="${pageContext.request.contextPath}/scoreList.action">重置</a>
        <a class="btn btn-light" href="${pageContext.request.contextPath}/scoreAdd.action">+ 录入成绩</a>
    </form>

    <div class="summary">
        <span>筛选结果：<b>${total}</b> 条</span>
        <span>平均分：<b><c:choose><c:when test="${total > 0}">${avgScore}</c:when><c:otherwise>-</c:otherwise></c:choose></b></span>
        <span>及格率：<b><c:choose><c:when test="${total > 0}">${passRate}%</c:when><c:otherwise>-</c:otherwise></c:choose></b></span>
        <span class="hint">当前条件：
            <c:choose>
                <c:when test="${filterCourseId > 0}">
                    <c:forEach items="${courses}" var="c"><c:if test="${c.id == filterCourseId}">${c.courseName}</c:if></c:forEach>
                </c:when>
                <c:otherwise>全部课程</c:otherwise>
            </c:choose>
            ·
            <c:choose>
                <c:when test="${not empty className}">${className}</c:when>
                <c:otherwise>全部班级</c:otherwise>
            </c:choose>
            <c:if test="${not empty keyword}"> · 关键字「<c:out value='${keyword}'/>」</c:if>
        </span>
    </div>

    <table>
        <thead>
        <tr>
            <th>
                <c:url var="uNo" value="/scoreList.action">
                    <c:param name="filterCourseId" value="${filterCourseId}"/>
                    <c:param name="className" value="${className}"/>
                    <c:param name="keyword" value="${keyword}"/>
                    <c:param name="size" value="${size}"/>
                    <c:param name="sort" value="studentNo"/>
                    <c:param name="dir" value="${sort == 'studentNo' && dir == 'asc' ? 'desc' : 'asc'}"/>
                </c:url>
                <a class="sort" href="${uNo}">学号<c:if test="${sort == 'studentNo'}"><span class="arrow">${dir == 'asc' ? '▲' : '▼'}</span></c:if></a>
            </th>
            <th>
                <c:url var="uName" value="/scoreList.action">
                    <c:param name="filterCourseId" value="${filterCourseId}"/>
                    <c:param name="className" value="${className}"/>
                    <c:param name="keyword" value="${keyword}"/>
                    <c:param name="size" value="${size}"/>
                    <c:param name="sort" value="studentName"/>
                    <c:param name="dir" value="${sort == 'studentName' && dir == 'asc' ? 'desc' : 'asc'}"/>
                </c:url>
                <a class="sort" href="${uName}">姓名<c:if test="${sort == 'studentName'}"><span class="arrow">${dir == 'asc' ? '▲' : '▼'}</span></c:if></a>
            </th>
            <th>
                <c:url var="uClass" value="/scoreList.action">
                    <c:param name="filterCourseId" value="${filterCourseId}"/>
                    <c:param name="className" value="${className}"/>
                    <c:param name="keyword" value="${keyword}"/>
                    <c:param name="size" value="${size}"/>
                    <c:param name="sort" value="className"/>
                    <c:param name="dir" value="${sort == 'className' && dir == 'asc' ? 'desc' : 'asc'}"/>
                </c:url>
                <a class="sort" href="${uClass}">班级<c:if test="${sort == 'className'}"><span class="arrow">${dir == 'asc' ? '▲' : '▼'}</span></c:if></a>
            </th>
            <th>
                <c:url var="uCourse" value="/scoreList.action">
                    <c:param name="filterCourseId" value="${filterCourseId}"/>
                    <c:param name="className" value="${className}"/>
                    <c:param name="keyword" value="${keyword}"/>
                    <c:param name="size" value="${size}"/>
                    <c:param name="sort" value="courseName"/>
                    <c:param name="dir" value="${sort == 'courseName' && dir == 'asc' ? 'desc' : 'asc'}"/>
                </c:url>
                <a class="sort" href="${uCourse}">课程<c:if test="${sort == 'courseName'}"><span class="arrow">${dir == 'asc' ? '▲' : '▼'}</span></c:if></a>
            </th>
            <th>
                <c:url var="uScore" value="/scoreList.action">
                    <c:param name="filterCourseId" value="${filterCourseId}"/>
                    <c:param name="className" value="${className}"/>
                    <c:param name="keyword" value="${keyword}"/>
                    <c:param name="size" value="${size}"/>
                    <c:param name="sort" value="score"/>
                    <c:param name="dir" value="${sort == 'score' && dir == 'asc' ? 'desc' : 'asc'}"/>
                </c:url>
                <a class="sort" href="${uScore}">分数<c:if test="${sort == 'score'}"><span class="arrow">${dir == 'asc' ? '▲' : '▼'}</span></c:if></a>
            </th>
            <th>是否及格</th>
            <th>录入教师</th>
            <th>
                <c:url var="uTime" value="/scoreList.action">
                    <c:param name="filterCourseId" value="${filterCourseId}"/>
                    <c:param name="className" value="${className}"/>
                    <c:param name="keyword" value="${keyword}"/>
                    <c:param name="size" value="${size}"/>
                    <c:param name="sort" value="updatedAt"/>
                    <c:param name="dir" value="${sort == 'updatedAt' && dir == 'asc' ? 'desc' : 'asc'}"/>
                </c:url>
                <a class="sort" href="${uTime}">更新时间<c:if test="${sort == 'updatedAt'}"><span class="arrow">${dir == 'asc' ? '▲' : '▼'}</span></c:if></a>
            </th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${scores}" var="item">
            <tr>
                <td>${item.studentNo}</td>
                <td>${item.studentName}</td>
                <td>${item.className}</td>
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
                <td>
                    <a class="btn btn-sm btn-light"
                       href="${pageContext.request.contextPath}/scoreAdd.action?id=${item.id}">编辑</a>
                    <form action="${pageContext.request.contextPath}/scoreDelete.action" method="post"
                          style="display: inline;"
                          onsubmit="return confirm('确定删除该条成绩吗？');">
                        <input type="hidden" name="id" value="${item.id}">
                        <button type="submit" class="btn btn-sm btn-danger">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty scores}">
            <tr>
                <td colspan="9" class="empty">暂无成绩数据，请调整筛选条件或先录入成绩</td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <div class="pager">
        <span class="pager-info">共 <b>${total}</b> 条 · 第 ${page} / ${totalPages} 页</span>

        <span class="pager-links">
            <c:url var="pFirst" value="/scoreList.action">
                <c:param name="filterCourseId" value="${filterCourseId}"/>
                <c:param name="className" value="${className}"/>
                <c:param name="keyword" value="${keyword}"/>
                <c:param name="size" value="${size}"/>
                <c:param name="sort" value="${sort}"/>
                <c:param name="dir" value="${dir}"/>
                <c:param name="page" value="1"/>
            </c:url>
            <c:url var="pPrev" value="/scoreList.action">
                <c:param name="filterCourseId" value="${filterCourseId}"/>
                <c:param name="className" value="${className}"/>
                <c:param name="keyword" value="${keyword}"/>
                <c:param name="size" value="${size}"/>
                <c:param name="sort" value="${sort}"/>
                <c:param name="dir" value="${dir}"/>
                <c:param name="page" value="${page - 1 < 1 ? 1 : page - 1}"/>
            </c:url>
            <c:url var="pNext" value="/scoreList.action">
                <c:param name="filterCourseId" value="${filterCourseId}"/>
                <c:param name="className" value="${className}"/>
                <c:param name="keyword" value="${keyword}"/>
                <c:param name="size" value="${size}"/>
                <c:param name="sort" value="${sort}"/>
                <c:param name="dir" value="${dir}"/>
                <c:param name="page" value="${page + 1 > totalPages ? totalPages : page + 1}"/>
            </c:url>
            <c:url var="pLast" value="/scoreList.action">
                <c:param name="filterCourseId" value="${filterCourseId}"/>
                <c:param name="className" value="${className}"/>
                <c:param name="keyword" value="${keyword}"/>
                <c:param name="size" value="${size}"/>
                <c:param name="sort" value="${sort}"/>
                <c:param name="dir" value="${dir}"/>
                <c:param name="page" value="${totalPages}"/>
            </c:url>

            <a class="btn btn-sm btn-light ${page <= 1 ? 'is-disabled' : ''}" href="${pFirst}">首页</a>
            <a class="btn btn-sm btn-light ${page <= 1 ? 'is-disabled' : ''}" href="${pPrev}">上一页</a>
            <a class="btn btn-sm btn-light ${page >= totalPages ? 'is-disabled' : ''}" href="${pNext}">下一页</a>
            <a class="btn btn-sm btn-light ${page >= totalPages ? 'is-disabled' : ''}" href="${pLast}">末页</a>
        </span>

        <span class="pager-size">
            每页
            <c:url var="sz10" value="/scoreList.action">
                <c:param name="filterCourseId" value="${filterCourseId}"/>
                <c:param name="className" value="${className}"/>
                <c:param name="keyword" value="${keyword}"/>
                <c:param name="sort" value="${sort}"/>
                <c:param name="dir" value="${dir}"/>
                <c:param name="size" value="10"/>
            </c:url>
            <c:url var="sz20" value="/scoreList.action">
                <c:param name="filterCourseId" value="${filterCourseId}"/>
                <c:param name="className" value="${className}"/>
                <c:param name="keyword" value="${keyword}"/>
                <c:param name="sort" value="${sort}"/>
                <c:param name="dir" value="${dir}"/>
                <c:param name="size" value="20"/>
            </c:url>
            <a class="size ${size == 10 ? 'on' : ''}" href="${sz10}">10</a>
            <a class="size ${size == 20 ? 'on' : ''}" href="${sz20}">20</a>
            条
        </span>

        <form class="pager-jump" action="${pageContext.request.contextPath}/scoreList.action" method="get">
            <input type="hidden" name="filterCourseId" value="${filterCourseId}">
            <input type="hidden" name="className" value="<c:out value='${className}'/>">
            <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">
            <input type="hidden" name="size" value="${size}">
            <input type="hidden" name="sort" value="${sort}">
            <input type="hidden" name="dir" value="${dir}">
            跳至
            <input type="number" name="page" min="1" max="${totalPages}" value="${page}">
            页
            <button type="submit" class="btn btn-sm btn-light">确定</button>
        </form>
    </div>
</div>

<%@ include file="/common/foot.jspf" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>页面出错了 - 班级学生成绩管理系统</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
            font-family: "Microsoft YaHei", "Segoe UI", Arial, sans-serif;
            background: #f4f6f9;
            color: #2c3e50;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        .box {
            background: #fff;
            border-radius: 10px;
            padding: 32px 36px;
            max-width: 520px;
            width: 100%;
            box-shadow: 0 2px 10px rgba(29, 45, 80, .08);
            text-align: center;
        }
        .box h1 { font-size: 22px; color: #2d6cdf; margin-bottom: 12px; }
        .box p { font-size: 14px; color: #5b6b83; line-height: 1.9; }
        .code { color: #98a4b8; font-size: 13px; margin-top: 14px; }
        .tips {
            margin-top: 20px;
            text-align: left;
            background: #f7f9fe;
            border-radius: 8px;
            padding: 14px 18px;
            font-size: 13px;
            color: #6b7a92;
            line-height: 1.9;
        }
        .btn {
            display: inline-block;
            margin-top: 22px;
            padding: 9px 20px;
            border-radius: 6px;
            background: #2d6cdf;
            color: #fff;
            text-decoration: none;
            font-size: 14px;
        }
        .btn:hover { background: #2459b8; }
    </style>
</head>
<body>
<div class="box">
    <h1>页面出错了</h1>
    <p>系统在处理你的请求时遇到了问题，请返回首页重试。</p>
    <p class="code">错误代码：${requestScope['javax.servlet.error.status_code']}</p>

    <div class="tips">
        常见原因：
        <br>1. MySQL 服务未启动，或 db.properties 中的账号密码与本机不一致；
        <br>2. 未执行 sql/init.sql 初始化数据库；
        <br>3. 访问的地址或参数不正确。
    </div>

    <a class="btn" href="${pageContext.request.contextPath}/index.jsp">返回首页</a>
</div>
</body>
</html>

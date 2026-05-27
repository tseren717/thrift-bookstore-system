<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Нэвтрэх - Used Bookstore</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f8fafc; min-height: 100vh; display: flex; align-items: center; justify-content: center; }
        .login-card { background: #ffffff; border-radius: 12px; box-shadow: 0 4px 24px rgba(0,0,0,0.08); padding: 48px 40px; width: 100%; max-width: 420px; }
        .login-card h1 { font-size: 24px; color: #0f172a; margin-bottom: 8px; text-align: center; }
        .login-card p { color: #64748b; text-align: center; margin-bottom: 32px; font-size: 14px; }
        .form-group { margin-bottom: 20px; }
        .form-group label { display: block; font-size: 14px; font-weight: 500; color: #334155; margin-bottom: 6px; }
        .form-group input { width: 100%; padding: 12px 16px; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 14px; transition: border-color 0.2s; }
        .form-group input:focus { outline: none; border-color: #0f172a; }
        .btn { width: 100%; padding: 12px; background: #0f172a; color: #fff; border: none; border-radius: 8px; font-size: 15px; font-weight: 500; cursor: pointer; transition: background 0.2s; }
        .btn:hover { background: #1e293b; }
        .error { background: #fef2f2; color: #dc2626; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 20px; text-align: center; }
        .success { background: #f0fdf4; color: #16a34a; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 20px; text-align: center; }
        .link { text-align: center; margin-top: 20px; font-size: 14px; color: #64748b; }
        .link a { color: #0f172a; font-weight: 500; text-decoration: none; }
        .link a:hover { text-decoration: underline; }
    </style>
</head>
<body>
    <div class="login-card">
        <h1>Used Bookstore</h1>
        <p>Хуучин номын дэлгүүрт тавтай морил</p>

        <c:if test="${param.error == 'true'}">
            <div class="error">Хэрэглэгчийн нэр эсвэл нууц үг буруу байна</div>
        </c:if>
        <c:if test="${param.registered == 'true'}">
            <div class="success">Бүртгэл амжилттай! Нэвтэрнэ үү.</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group">
                <label for="username">Хэрэглэгчийн нэр</label>
                <input type="text" id="username" name="username" required placeholder="Хэрэглэгчийн нэр">
            </div>
            <div class="form-group">
                <label for="password">Нууц үг</label>
                <input type="password" id="password" name="password" required placeholder="Нууц үг">
            </div>
            <button type="submit" class="btn">Нэвтрэх</button>
        </form>

        <div class="link">
            Бүртгэлгүй юу? <a href="${pageContext.request.contextPath}/register">Бүртгүүлэх</a>
        </div>
    </div>
</body>
</html>

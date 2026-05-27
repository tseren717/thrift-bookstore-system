<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Миний захиалга - Used Bookstore</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f8fafc; }
        .topbar { background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%); color: #fff; padding: 16px 32px; display: flex; align-items: center; justify-content: space-between; }
        .topbar h1 { font-size: 20px; font-weight: 600; }
        .topbar-nav { display: flex; gap: 16px; align-items: center; }
        .topbar-nav a { color: #cbd5e1; text-decoration: none; font-size: 14px; padding: 6px 12px; border-radius: 6px; transition: all 0.2s; }
        .topbar-nav a:hover { color: #fff; background: rgba(255,255,255,0.1); }
        .container { max-width: 1200px; margin: 0 auto; padding: 32px 24px; }
        .page-header { margin-bottom: 24px; }
        .page-header h2 { font-size: 22px; color: #0f172a; }
        .success-msg { background: #f0fdf4; color: #16a34a; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 16px; }
        .table-card { background: #ffffff; border-radius: 10px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); overflow: hidden; }
        table { width: 100%; border-collapse: collapse; }
        thead { background: #f8fafc; }
        th { padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #64748b; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #e2e8f0; }
        td { padding: 12px 16px; font-size: 14px; color: #334155; border-bottom: 1px solid #f1f5f9; }
        tr:hover { background: #f8fafc; }
        .badge { padding: 4px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; }
        .badge-green { background: #dcfce7; color: #16a34a; }
        .badge-red { background: #fef2f2; color: #dc2626; }
        .badge-yellow { background: #fef9c3; color: #ca8a04; }
        .badge-blue { background: #dbeafe; color: #2563eb; }
        .price { font-weight: 600; color: #0f172a; }
    </style>
</head>
<body>
    <div class="topbar">
        <h1>Used Bookstore</h1>
        <div class="topbar-nav">
            <a href="${pageContext.request.contextPath}/books">Номнууд</a>
            <a href="${pageContext.request.contextPath}/my-listings">Миний зарууд</a>
            <a href="${pageContext.request.contextPath}/my-orders">Миний захиалга</a>
            <c:if test="${sessionScope.loggedInRole == 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/manage-orders">Захиалга удирдах</a>
            </c:if>
            <a href="${pageContext.request.contextPath}/logout">Гарах</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h2>Миний захиалгууд</h2>
        </div>

        <c:if test="${param.success == 'true'}">
            <div class="success-msg">Захиалга амжилттай үүслээ!</div>
        </c:if>

        <div class="table-card">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Номын ID</th>
                        <th>Худалдагч</th>
                        <th>Үнэ</th>
                        <th>Төлөв</th>
                        <th>Огноо</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td>${order.id()}</td>
                            <td><a href="${pageContext.request.contextPath}/book-detail?id=${order.bookId()}" style="color:#0f172a;">${order.bookId()}</a></td>
                            <td>${order.sellerUsername()}</td>
                            <td class="price">${String.format("%,.0f", order.price())}₮</td>
                            <td>
                                <span class="badge ${order.status() == 'PENDING' ? 'badge-yellow' : order.status() == 'CONFIRMED' ? 'badge-blue' : order.status() == 'COMPLETED' ? 'badge-green' : 'badge-red'}">
                                    ${order.status()}
                                </span>
                            </td>
                            <td>${order.createdAt().toLocalDate()}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty orders}">
                        <tr><td colspan="6" style="text-align:center; padding:32px; color:#94a3b8;">Захиалга байхгүй байна</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>

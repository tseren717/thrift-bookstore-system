<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Миний зарууд - Used Bookstore</title>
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
        .badge-gray { background: #f1f5f9; color: #64748b; }
        .btn { padding: 6px 12px; border: none; border-radius: 6px; font-size: 12px; font-weight: 500; cursor: pointer; text-decoration: none; display: inline-block; }
        .btn-primary { background: #0f172a; color: #fff; }
        .btn-danger { background: #dc2626; color: #fff; }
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
            <h2>Миний зарж буй номнууд</h2>
        </div>

        <div class="table-card">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Номын нэр</th>
                        <th>Зохиолч</th>
                        <th>Үнэ</th>
                        <th>Нөхцөл</th>
                        <th>Төлөв</th>
                        <th>Үйлдэл</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="book" items="${listings}">
                        <tr>
                            <td>${book.id()}</td>
                            <td>${book.title()}</td>
                            <td>${book.author()}</td>
                            <td class="price">${String.format("%,.0f", book.price())}₮</td>
                            <td><span class="badge badge-gray">${book.condition()}</span></td>
                            <td>
                                <span class="badge ${book.status() == 'AVAILABLE' ? 'badge-green' : book.status() == 'SOLD' ? 'badge-red' : 'badge-yellow'}">
                                    ${book.status()}
                                </span>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/book-detail?id=${book.id()}" class="btn btn-primary">Засах</a>
                                <form method="post" action="${pageContext.request.contextPath}/delete-book" style="display:inline;">
                                    <input type="hidden" name="bookId" value="${book.id()}">
                                    <button type="submit" class="btn btn-danger">Устгах</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty listings}">
                        <tr><td colspan="7" style="text-align:center; padding:32px; color:#94a3b8;">Та одоогоор ном зараагүй байна</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>

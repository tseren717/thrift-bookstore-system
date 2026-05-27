<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Номын жагсаалт - Used Bookstore</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f8fafc; }
        .topbar { background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%); color: #fff; padding: 16px 32px; display: flex; align-items: center; justify-content: space-between; }
        .topbar h1 { font-size: 20px; font-weight: 600; }
        .topbar-nav { display: flex; gap: 16px; align-items: center; }
        .topbar-nav a { color: #cbd5e1; text-decoration: none; font-size: 14px; padding: 6px 12px; border-radius: 6px; transition: all 0.2s; }
        .topbar-nav a:hover { color: #fff; background: rgba(255,255,255,0.1); }
        .topbar-nav .user-info { color: #94a3b8; font-size: 13px; margin-right: 8px; }
        .container { max-width: 1200px; margin: 0 auto; padding: 32px 24px; }
        .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
        .page-header h2 { font-size: 22px; color: #0f172a; }
        .filters { background: #ffffff; border-radius: 10px; padding: 20px; margin-bottom: 24px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); display: flex; gap: 12px; flex-wrap: wrap; align-items: end; }
        .filter-group { display: flex; flex-direction: column; gap: 4px; }
        .filter-group label { font-size: 12px; color: #64748b; font-weight: 500; }
        .filter-group input, .filter-group select { padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 6px; font-size: 13px; }
        .filter-group input:focus, .filter-group select:focus { outline: none; border-color: #0f172a; }
        .btn { padding: 8px 16px; border: none; border-radius: 6px; font-size: 13px; font-weight: 500; cursor: pointer; transition: all 0.2s; text-decoration: none; display: inline-block; }
        .btn-primary { background: #0f172a; color: #fff; }
        .btn-primary:hover { background: #1e293b; }
        .btn-success { background: #16a34a; color: #fff; }
        .btn-success:hover { background: #15803d; }
        .btn-danger { background: #dc2626; color: #fff; }
        .btn-danger:hover { background: #b91c1c; }
        .btn-sm { padding: 6px 10px; font-size: 12px; }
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
        .add-form { background: #ffffff; border-radius: 10px; padding: 24px; margin-bottom: 24px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); }
        .add-form h3 { font-size: 16px; color: #0f172a; margin-bottom: 16px; }
        .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 12px; }
        .form-grid .form-group { display: flex; flex-direction: column; gap: 4px; }
        .form-grid .form-group label { font-size: 12px; color: #64748b; font-weight: 500; }
        .form-grid .form-group input, .form-grid .form-group select, .form-grid .form-group textarea { padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 6px; font-size: 13px; }
        .form-grid .form-group textarea { resize: vertical; min-height: 60px; }
        .success-msg { background: #f0fdf4; color: #16a34a; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 16px; }
        .error-msg { background: #fef2f2; color: #dc2626; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 16px; }
        .price { font-weight: 600; color: #0f172a; }
        .actions { display: flex; gap: 6px; }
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
            <span class="user-info">${sessionScope.loggedInUsername} (${sessionScope.loggedInRole})</span>
            <a href="${pageContext.request.contextPath}/logout">Гарах</a>
        </div>
    </div>

    <div class="container">
        <c:if test="${param.success == 'true'}">
            <div class="success-msg">Ном амжилттай нэмэгдлээ!</div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="error-msg">Алдаа: ${param.error}</div>
        </c:if>

        <!-- Add Book Form -->
        <div class="add-form">
            <h3>Ном зарах</h3>
            <form method="post" action="${pageContext.request.contextPath}/books" enctype="multipart/form-data">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Номын нэр</label>
                        <input type="text" name="title" required>
                    </div>
                    <div class="form-group">
                        <label>Зохиолч</label>
                        <input type="text" name="author" required>
                    </div>
                    <div class="form-group">
                        <label>ISBN</label>
                        <input type="text" name="isbn">
                    </div>
                    <div class="form-group">
                        <label>Үнэ (мянган ₮)</label>
                        <input type="number" name="price" step="1" min="1" max="200" required placeholder="Жишээ: 15 = 15,000₮">
                    </div>
                    <div class="form-group">
                        <label>Нөхцөл</label>
                        <select name="condition" required>
                            <c:forEach var="cond" items="${conditions}">
                                <option value="${cond}">${cond}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Ангилал</label>
                        <select name="category" required>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat}">${cat}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Зураг</label>
                        <input type="file" name="image" accept="image/*">
                    </div>
                    <div class="form-group">
                        <label>Тайлбар</label>
                        <textarea name="description" rows="2"></textarea>
                    </div>
                </div>
                <div style="margin-top: 16px;">
                    <button type="submit" class="btn btn-primary">Ном нэмэх</button>
                </div>
            </form>
        </div>

        <!-- Filters -->
        <form method="get" action="${pageContext.request.contextPath}/books" class="filters">
            <div class="filter-group">
                <label>Хайх</label>
                <input type="text" name="search" placeholder="Нэр, зохиолч, ISBN..." value="${param.search}">
            </div>
            <div class="filter-group">
                <label>Ангилал</label>
                <select name="category">
                    <option value="">Бүгд</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat}" ${param.category == cat.name() ? 'selected' : ''}>${cat}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="filter-group">
                <label>Нөхцөл</label>
                <select name="condition">
                    <option value="">Бүгд</option>
                    <c:forEach var="cond" items="${conditions}">
                        <option value="${cond}" ${param.condition == cond.name() ? 'selected' : ''}>${cond}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="filter-group">
                <label>Мин үнэ</label>
                <input type="number" name="minPrice" placeholder="0" value="${param.minPrice}" style="width:100px;">
            </div>
            <div class="filter-group">
                <label>Макс үнэ</label>
                <input type="number" name="maxPrice" placeholder="∞" value="${param.maxPrice}" style="width:100px;">
            </div>
            <button type="submit" class="btn btn-primary">Шүүх</button>
        </form>

        <!-- Books Table -->
        <div class="page-header">
            <h2>Бэлэн номнууд</h2>
        </div>

        <div class="table-card">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Зураг</th>
                        <th>Номын нэр</th>
                        <th>Зохиолч</th>
                        <th>Үнэ</th>
                        <th>Нөхцөл</th>
                        <th>Ангилал</th>
                        <th>Худалдагч</th>
                        <th>Үйлдэл</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="book" items="${books}">
                        <tr>
                            <td>${book.id()}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${book.imagePath() != null && !book.imagePath().isEmpty()}">
                                        <img src="${pageContext.request.contextPath}/${book.imagePath()}" alt="${book.title()}" style="width:50px; height:50px; object-fit:cover; border-radius:4px;">
                                    </c:when>
                                    <c:otherwise>
                                        <div style="width:50px; height:50px; background:#f1f5f9; border-radius:4px; display:flex; align-items:center; justify-content:center; color:#94a3b8; font-size:11px;">No img</div>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><a href="${pageContext.request.contextPath}/book-detail?id=${book.id()}" style="color:#0f172a; text-decoration:none; font-weight:500;">${book.title()}</a></td>
                            <td>${book.author()}</td>
                            <td class="price">${String.format("%,.0f", book.price())}₮</td>
                            <td><span class="badge badge-gray">${book.condition()}</span></td>
                            <td><span class="badge badge-gray">${book.category()}</span></td>
                            <td>${book.sellerUsername()}</td>
                            <td class="actions">
                                <c:if test="${book.sellerUsername() != sessionScope.loggedInUsername}">
                                    <form method="post" action="${pageContext.request.contextPath}/buy-book" style="display:inline;">
                                        <input type="hidden" name="bookId" value="${book.id()}">
                                        <button type="submit" class="btn btn-success btn-sm">Худалдаж авах</button>
                                    </form>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/book-detail?id=${book.id()}" class="btn btn-primary btn-sm">Дэлгэрэнгүй</a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty books}">
                        <tr><td colspan="9" style="text-align:center; padding:32px; color:#94a3b8;">Ном олдсонгүй</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>

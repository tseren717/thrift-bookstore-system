<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="mn">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Номын дэлгэрэнгүй - Used Bookstore</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f8fafc; }
        .topbar { background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%); color: #fff; padding: 16px 32px; display: flex; align-items: center; justify-content: space-between; }
        .topbar h1 { font-size: 20px; font-weight: 600; }
        .topbar-nav { display: flex; gap: 16px; align-items: center; }
        .topbar-nav a { color: #cbd5e1; text-decoration: none; font-size: 14px; padding: 6px 12px; border-radius: 6px; transition: all 0.2s; }
        .topbar-nav a:hover { color: #fff; background: rgba(255,255,255,0.1); }
        .container { max-width: 900px; margin: 0 auto; padding: 32px 24px; }
        .card { background: #ffffff; border-radius: 10px; padding: 32px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); margin-bottom: 24px; }
        .card h2 { font-size: 22px; color: #0f172a; margin-bottom: 16px; }
        .card h3 { font-size: 16px; color: #0f172a; margin-bottom: 12px; }
        .detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
        .detail-item { display: flex; flex-direction: column; gap: 4px; }
        .detail-item .label { font-size: 12px; color: #64748b; font-weight: 500; text-transform: uppercase; }
        .detail-item .value { font-size: 15px; color: #0f172a; font-weight: 500; }
        .price-big { font-size: 28px; font-weight: 700; color: #0f172a; }
        .btn { padding: 10px 20px; border: none; border-radius: 6px; font-size: 14px; font-weight: 500; cursor: pointer; transition: all 0.2s; text-decoration: none; display: inline-block; }
        .btn-primary { background: #0f172a; color: #fff; }
        .btn-primary:hover { background: #1e293b; }
        .btn-success { background: #16a34a; color: #fff; }
        .btn-success:hover { background: #15803d; }
        .btn-danger { background: #dc2626; color: #fff; }
        .btn-danger:hover { background: #b91c1c; }
        .btn-back { background: #e2e8f0; color: #334155; }
        .btn-back:hover { background: #cbd5e1; }
        .badge { padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 600; }
        .badge-green { background: #dcfce7; color: #16a34a; }
        .badge-yellow { background: #fef9c3; color: #ca8a04; }
        .badge-red { background: #fef2f2; color: #dc2626; }
        .form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
        .form-group { display: flex; flex-direction: column; gap: 4px; }
        .form-group label { font-size: 12px; color: #64748b; font-weight: 500; }
        .form-group input, .form-group select, .form-group textarea { padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 6px; font-size: 13px; }
        .review-item { border-bottom: 1px solid #f1f5f9; padding: 12px 0; }
        .review-item:last-child { border-bottom: none; }
        .review-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
        .review-user { font-weight: 600; color: #0f172a; font-size: 14px; }
        .review-rating { color: #f59e0b; }
        .review-comment { color: #475569; font-size: 14px; }
        .actions-bar { display: flex; gap: 12px; margin-top: 24px; }
    </style>
</head>
<body>
    <div class="topbar">
        <h1>Used Bookstore</h1>
        <div class="topbar-nav">
            <a href="${pageContext.request.contextPath}/books">Номнууд</a>
            <a href="${pageContext.request.contextPath}/my-listings">Миний зарууд</a>
            <a href="${pageContext.request.contextPath}/my-orders">Миний захиалга</a>
            <a href="${pageContext.request.contextPath}/logout">Гарах</a>
        </div>
    </div>

    <div class="container">
        <a href="${pageContext.request.contextPath}/books" class="btn btn-back" style="margin-bottom:20px;">← Буцах</a>

        <div class="card">
            <h2>${book.title()}</h2>

            <!-- Book Image -->
            <c:if test="${book.imagePath() != null && !book.imagePath().isEmpty()}">
                <div style="margin-bottom: 20px;">
                    <img src="${pageContext.request.contextPath}/${book.imagePath()}" alt="${book.title()}" style="max-width: 300px; max-height: 400px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);">
                </div>
            </c:if>

            <div class="detail-grid">
                <div class="detail-item">
                    <span class="label">Зохиолч</span>
                    <span class="value">${book.author()}</span>
                </div>
                <div class="detail-item">
                    <span class="label">ISBN</span>
                    <span class="value">${book.isbn() != null ? book.isbn() : '-'}</span>
                </div>
                <div class="detail-item">
                    <span class="label">Үнэ</span>
                    <span class="price-big">${String.format("%,.0f", book.price())}₮</span>
                </div>
                <div class="detail-item">
                    <span class="label">Нөхцөл</span>
                    <span class="value">${book.condition()}</span>
                </div>
                <div class="detail-item">
                    <span class="label">Ангилал</span>
                    <span class="value">${book.category()}</span>
                </div>
                <div class="detail-item">
                    <span class="label">Төлөв</span>
                    <span class="badge ${book.status() == 'AVAILABLE' ? 'badge-green' : book.status() == 'SOLD' ? 'badge-red' : 'badge-yellow'}">${book.status()}</span>
                </div>
                <div class="detail-item">
                    <span class="label">Худалдагч</span>
                    <span class="value">${book.sellerUsername()}</span>
                </div>
                <div class="detail-item">
                    <span class="label">Тайлбар</span>
                    <span class="value">${book.description() != null ? book.description() : '-'}</span>
                </div>
            </div>

            <div class="actions-bar">
                <c:if test="${book.status() == 'AVAILABLE' && book.sellerUsername() != sessionScope.loggedInUsername}">
                    <form method="post" action="${pageContext.request.contextPath}/buy-book">
                        <input type="hidden" name="bookId" value="${book.id()}">
                        <button type="submit" class="btn btn-success">Худалдаж авах</button>
                    </form>
                </c:if>
                <c:if test="${book.sellerUsername() == sessionScope.loggedInUsername || sessionScope.loggedInRole == 'ADMIN'}">
                    <form method="post" action="${pageContext.request.contextPath}/delete-book">
                        <input type="hidden" name="bookId" value="${book.id()}">
                        <button type="submit" class="btn btn-danger">Устгах</button>
                    </form>
                </c:if>
            </div>
        </div>

        <!-- Edit Form (only for seller or admin) -->
        <c:if test="${book.sellerUsername() == sessionScope.loggedInUsername || sessionScope.loggedInRole == 'ADMIN'}">
            <div class="card">
                <h3>Зураг оруулах</h3>
                <form method="post" action="${pageContext.request.contextPath}/upload-image" enctype="multipart/form-data">
                    <input type="hidden" name="bookId" value="${book.id()}">
                    <div class="form-group">
                        <label>Зураг сонгох (JPG, PNG, GIF, WebP - 5MB хүртэл)</label>
                        <input type="file" name="image" accept="image/*" required>
                    </div>
                    <div style="margin-top: 12px;">
                        <button type="submit" class="btn btn-primary">Зураг хадгалах</button>
                    </div>
                </form>
            </div>

            <div class="card">
                <h3>Ном засах</h3>
                <form method="post" action="${pageContext.request.contextPath}/book-detail">
                    <input type="hidden" name="action" value="edit">
                    <input type="hidden" name="id" value="${book.id()}">
                    <div class="form-grid">
                        <div class="form-group">
                            <label>Номын нэр</label>
                            <input type="text" name="title" value="${book.title()}" required>
                        </div>
                        <div class="form-group">
                            <label>Зохиолч</label>
                            <input type="text" name="author" value="${book.author()}" required>
                        </div>
                        <div class="form-group">
                            <label>ISBN</label>
                            <input type="text" name="isbn" value="${book.isbn()}">
                        </div>
                        <div class="form-group">
                            <label>Үнэ (мянган ₮)</label>
                            <input type="number" name="price" value="${String.format("%.0f", book.price() / 1000)}" step="1" min="1" max="200" required>
                        </div>
                        <div class="form-group">
                            <label>Нөхцөл</label>
                            <select name="condition">
                                <c:forEach var="cond" items="${conditions}">
                                    <option value="${cond}" ${book.condition() == cond ? 'selected' : ''}>${cond}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Ангилал</label>
                            <select name="category">
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}" ${book.category() == cat ? 'selected' : ''}>${cat}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group" style="grid-column: span 2;">
                            <label>Тайлбар</label>
                            <textarea name="description" rows="3">${book.description()}</textarea>
                        </div>
                    </div>
                    <div style="margin-top: 16px;">
                        <button type="submit" class="btn btn-primary">Хадгалах</button>
                    </div>
                </form>
            </div>
        </c:if>

        <!-- Reviews -->
        <div class="card">
            <h3>Сэтгэгдэлүүд</h3>
            <c:forEach var="review" items="${reviews}">
                <div class="review-item">
                    <div class="review-header">
                        <span class="review-user">${review.reviewerUsername()}</span>
                        <span class="review-rating">${review.rating()}/100</span>
                    </div>
                    <p class="review-comment">${review.comment() != null ? review.comment() : ''}</p>
                </div>
            </c:forEach>
            <c:if test="${empty reviews}">
                <p style="color:#94a3b8; font-size:14px;">Сэтгэгдэл байхгүй байна</p>
            </c:if>

            <!-- Add Review Form -->
            <div style="margin-top: 20px; padding-top: 16px; border-top: 1px solid #f1f5f9;">
                <h3 style="margin-bottom: 12px;">Сэтгэгдэл бичих</h3>
                <form method="post" action="${pageContext.request.contextPath}/book-detail">
                    <input type="hidden" name="action" value="review">
                    <input type="hidden" name="id" value="${book.id()}">
                    <div class="form-grid">
                        <div class="form-group">
                            <label>Дүн (1-100)</label>
                            <input type="number" name="rating" min="1" max="100" required placeholder="1-100">
                        </div>
                        <div class="form-group">
                            <label>Сэтгэгдэл</label>
                            <textarea name="comment" rows="2" placeholder="Таны сэтгэгдэл..."></textarea>
                        </div>
                    </div>
                    <div style="margin-top: 12px;">
                        <button type="submit" class="btn btn-primary">Илгээх</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</body>
</html>


<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.ArrayList" %>
<%@ page import="aiwa.entity.Property" %>

<%
    String keyword = (String) request.getAttribute("keyword");

    ArrayList<Property> properties =
        (ArrayList<Property>) request.getAttribute("properties");

    if (properties == null) {
        properties = new ArrayList<Property>();
    }

    ArrayList<String> roomLayouts =
        (ArrayList<String>) request.getAttribute("roomLayouts");

    if (roomLayouts == null) {
        roomLayouts = new ArrayList<String>();
    }

    String roomLayout = (String) request.getAttribute("roomLayout");
    Integer maxRentObj = (Integer) request.getAttribute("maxRent");
    int maxRent = maxRentObj == null ? 0 : maxRentObj;

    int[] rentOptions = {50000, 60000, 70000, 80000, 90000,
                         100000, 120000, 150000, 200000};

    String ctx = request.getContextPath();
    String userName = (String) session.getAttribute("userName");
    boolean loggedIn = session.getAttribute("userId") != null;
%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>websystem</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css"
      rel="stylesheet">

<style>
body {
    background: linear-gradient(135deg, #0a1628 0%, #102a52 100%);
    background-attachment: fixed;
    min-height: 100vh;
    color: #e6ecf5;
    font-family: Arial, sans-serif;
}

.navbar {
    color: #212529;
    background: white;
}

.logo {
    color: #16a36a;
    font-size: 30px;
    font-weight: bold;
}

.search-area {
    color: #212529;
    background: white;
    padding: 35px;
    border-radius: 12px;
}

.property-card {
    color: #212529;
    background: white;
    border-radius: 12px;
    overflow: hidden;
    height: 100%;
    border: 1px solid #ddd;
}

.property-image {
    width: 100%;
    height: 220px;
    object-fit: cover;
}

.property-title {
    font-size: 19px;
    font-weight: bold;
}

.rent {
    color: #e65b38;
    font-size: 24px;
    font-weight: bold;
}

.search-button {
    background: #16a36a;
    color: white;
}

.search-button:hover {
    background: #128454;
    color: white;
}

/* light secondary text on the dark background */
.container > .d-flex .text-secondary,
.col-12.text-center .text-secondary,
footer.text-secondary {
    color: #a9b8d0 !important;
}
</style>
</head>

<body>

<nav class="navbar shadow-sm">
    <div class="container py-2">

        <a href="PropertyListController"
           class="navbar-brand logo">
            株式会社愛和不動産
        </a>

        <div class="d-flex align-items-center gap-2">
            <% if (loggedIn) { %>
                <span class="text-secondary small">
                    <%= aiwa.util.StringUtil.toSafeHTML(userName) %> さん
                </span>
                <a href="<%= ctx %>/LogoutController"
                   class="btn btn-outline-secondary">
                    ログアウト
                </a>
            <% } else { %>
                <a href="<%= ctx %>/LoginController"
                   class="btn btn-outline-success">
                    ログイン
                </a>
                <a href="<%= ctx %>/RegisterController"
                   class="btn btn-success">
                    会員登録
                </a>
            <% } %>
        </div>

    </div>
</nav>

<div class="container mt-4">

    <div class="search-area shadow-sm mb-4">

        <h2 class="mb-3">理想のお部屋を探そう</h2>

        <p class="text-secondary">
            エリア・駅名・物件名・間取りから検索できます。
        </p>

        <form action="PropertyListController" method="get">

            <div class="input-group input-group-lg">

                <input type="text"
                       name="keyword"
                       class="form-control"
                       placeholder="例：東京都、新宿駅、マンション、1K"
                       value="<%= aiwa.util.StringUtil.toSafeHTML(keyword) %>">

                <button type="submit"
                        class="btn search-button px-4">
                    検索
                </button>

            </div>

            <div class="row g-2 mt-2">

                <div class="col-md-5">
                    <select name="maxRent" class="form-select">
                        <option value="">賃料上限：指定なし</option>
                        <% for (int r : rentOptions) { %>
                            <option value="<%= r %>"
                                <%= r == maxRent ? "selected" : "" %>>
                                <%= String.format("%,d", r) %>円以下
                            </option>
                        <% } %>
                    </select>
                </div>

                <div class="col-md-5">
                    <select name="roomLayout" class="form-select">
                        <option value="">間取り：指定なし</option>
                        <% for (String layout : roomLayouts) { %>
                            <option value="<%= aiwa.util.StringUtil.toSafeHTML(layout) %>"
                                <%= layout.equals(roomLayout) ? "selected" : "" %>>
                                <%= aiwa.util.StringUtil.toSafeHTML(layout) %>
                            </option>
                        <% } %>
                    </select>
                </div>

                <div class="col-md-2">
                    <a href="<%= ctx %>/PropertyListController"
                       class="btn btn-outline-secondary w-100">
                        条件クリア
                    </a>
                </div>

            </div>

        </form>

    </div>

    <div class="d-flex justify-content-between mb-3">

        <h4>賃貸物件一覧</h4>

        <span class="text-secondary">
            <%= properties.size() %> 件の物件
        </span>

    </div>

    <div class="row g-4">

        <% for (Property p : properties) { %>

        <div class="col-lg-4 col-md-6">

            <div class="property-card shadow-sm">

                <% if (p.getImage() != null &&
                       !p.getImage().isEmpty()) { %>

                    <img src="<%= aiwa.util.StringUtil.toSafeHTML(p.getImage()) %>"
                         referrerpolicy="no-referrer"
                         loading="lazy"
                         onerror="this.onerror=null;this.src='<%= request.getContextPath() %>/images/no-image.svg';"
                         class="property-image"
                         alt="物件写真">

                <% } else { %>

                    <div class="property-image d-flex
                                align-items-center justify-content-center
                                bg-light text-secondary">
                        写真はありません
                    </div>

                <% } %>

                <div class="p-3">

                    <div class="property-title mb-2">
                        <%= aiwa.util.StringUtil.toSafeHTML(p.getTitle()) %>
                    </div>

                    <div class="rent">
                        <%= String.format("%,d", p.getRentPrice()) %>円
                        <small class="fs-6">/月</small>
                    </div>

                    <p class="text-secondary mb-2">
                        管理費
                        <%= String.format("%,d", p.getManagementFee()) %>円
                    </p>

                    <hr>

                    <p>
                        <strong><%= p.getRoomLayout() %></strong>
                        ・<%= p.getFloorArea() %>㎡
                    </p>

                    <p class="text-secondary">
                        <%= p.getPrefecture() %>
                        <%= p.getCity() %>
                        <%= p.getWard() == null ? "" : p.getWard() %>
                    </p>

                    <p class="text-secondary">
                        最寄り駅：<%= p.getNearestStation() %>
                        徒歩<%= p.getWalkingMinutes() %>分
                    </p>

                    <a href="PropertyDetailController?propertyId=<%= p.getPropertyId() %>"
                       class="btn btn-outline-success w-100">
                        詳細を見る
                    </a>

                </div>

            </div>

        </div>

        <% } %>

        <% if (properties.isEmpty()) { %>

        <div class="col-12 text-center py-5">

            <h5>物件が見つかりませんでした。</h5>

            <p class="text-secondary">
                別のキーワードで検索してください。
            </p>

            <a href="PropertyListController"
               class="btn btn-success">
                すべての物件を見る
            </a>

        </div>

        <% } %>

    </div>

</div>

<footer class="text-center text-secondary py-5 mt-5">
    © 2026 株式会社愛和不動産
</footer>

</body>
</html>

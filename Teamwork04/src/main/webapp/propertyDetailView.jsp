
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.ArrayList" %>
<%@ page import="aiwa.entity.Property" %>
<%@ page import="aiwa.entity.PropertyImage" %>
<%@ page import="aiwa.entity.PropertyAmenity" %>
<%@ page import="aiwa.entity.Agent" %>

<%
Property property = (Property) request.getAttribute("property");

ArrayList<PropertyImage> images =
    (ArrayList<PropertyImage>) request.getAttribute("images");

ArrayList<PropertyAmenity> amenities =
    (ArrayList<PropertyAmenity>) request.getAttribute("amenities");

Agent agent = (Agent) request.getAttribute("agent");

if (images == null) images = new ArrayList<PropertyImage>();
if (amenities == null) amenities = new ArrayList<PropertyAmenity>();

String message = (String) request.getAttribute("message");

String ctx = request.getContextPath();
String notice = (String) request.getAttribute("notice");
boolean favorite = Boolean.TRUE.equals(request.getAttribute("favorite"));
String userName = (String) session.getAttribute("userName");
boolean loggedIn = session.getAttribute("userId") != null;
%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>株式会社愛和不動産| 物件詳細</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css"
    rel="stylesheet">

<style>
body {
    background: linear-gradient(135deg, #0a1628 0%, #102a52 100%);
    background-attachment: fixed;
    min-height: 100vh;
    color: #e6ecf5;
    font-family: "Noto Sans JP", sans-serif;
}

.header {
    color: #212529;
    background: white;
    border-bottom: 1px solid #ddd;
}

.logo {
    color: #238b65;
    font-size: 30px;
    font-weight: bold;
}

.container-main {
    max-width: 1100px;
    margin: 35px auto;
}

.detail-card {
    color: #212529;
    background: white;
    padding: 25px;
    border-radius: 8px;
    margin-bottom: 20px;
}

.main-photo {
    width: 100%;
    height: 420px;
    object-fit: cover;
    border-radius: 6px;
}

.sub-photo {
    width: 100%;
    height: 130px;
    object-fit: cover;
    border-radius: 6px;
}

.rent {
    font-size: 30px;
    color: #e65b25;
    font-weight: bold;
}

.section-title {
    border-left: 5px solid #238b65;
    padding-left: 12px;
    margin-bottom: 20px;
}

.table th {
    width: 30%;
    background: #f5f6f7;
}

.footer {
    background: #333;
    color: white;
    padding: 30px;
    margin-top: 50px;
}
</style>
</head>

<body>

<header class="header">
    <div class="container d-flex justify-content-between align-items-center py-3">

        <a href="<%= ctx %>/PropertyListController" class="text-decoration-none">
            <span class="logo"> OPENING</span>
        </a>

        <div class="d-flex align-items-center gap-2">

            <% if (loggedIn) { %>
                <span class="text-secondary small">
                    <%= aiwa.util.StringUtil.toSafeHTML(userName) %> さん
                </span>
                <a href="<%= ctx %>/LogoutController"
                    class="btn btn-outline-secondary btn-sm">
                    ログアウト
                </a>
            <% } else { %>
                <a href="<%= ctx %>/LoginController"
                    class="btn btn-outline-secondary btn-sm">
                    ログイン
                </a>
            <% } %>

            <a href="<%= ctx %>/PropertyListController"
                class="btn btn-outline-success btn-sm">
                物件一覧へ戻る
            </a>

        </div>

    </div>
</header>

<div class="container-main px-3">

    <% if (notice != null) { %>
        <div class="alert alert-success">
            <%= notice %>
        </div>
    <% } %>

    <% if (property == null) { %>

        <div class="detail-card text-center">
            <h4>物件が見つかりませんでした。</h4>
            <a href="PropertyListController"
                class="btn btn-success mt-3">
                物件一覧へ戻る
            </a>
        </div>

    <% } else { %>

        <div class="detail-card">

            <h3 class="mb-3">
                <%= aiwa.util.StringUtil.toSafeHTML(
                    property.getTitle()) %>
            </h3>

            <div class="row g-3">

                <% if (!images.isEmpty()) { %>

                    <div class="col-12">

                        <img src="<%= aiwa.util.StringUtil.toSafeHTML(images.get(0).getImageUrl()) %>"
                            referrerpolicy="no-referrer"
                            onerror="this.onerror=null;this.src='<%= request.getContextPath() %>/images/no-image.svg';"
                            class="main-photo"
                            alt="物件メイン写真">

                    </div>

                    <% for (int i = 1; i < images.size(); i++) { %>

                        <div class="col-6 col-md-3">

                            <img src="<%= aiwa.util.StringUtil.toSafeHTML(images.get(i).getImageUrl()) %>"
                                referrerpolicy="no-referrer"
                                onerror="this.onerror=null;this.src='<%= request.getContextPath() %>/images/no-image.svg';"
                                class="sub-photo"
                                alt="物件写真">

                        </div>

                    <% } %>

                <% } else if (property.getImage() != null) { %>

                    <div class="col-12">
                        <img src="<%= aiwa.util.StringUtil.toSafeHTML(property.getImage()) %>"
                            referrerpolicy="no-referrer"
                            onerror="this.onerror=null;this.src='<%= request.getContextPath() %>/images/no-image.svg';"
                            class="main-photo"
                            alt="物件写真">
                    </div>

                <% } else { %>

                    <div class="col-12 bg-light text-center p-5">
                        写真準備中
                    </div>

                <% } %>

            </div>

        </div>

        <div class="detail-card">

            <h4 class="section-title">賃料・物件情報</h4>

            <div class="rent">
                <%= String.format("%,d", property.getRentPrice()) %>円
            </div>

            <p>
                管理費：
                <%= String.format("%,d",
                    property.getManagementFee()) %>円
            </p>

            <table class="table table-bordered mt-4">

                <tr>
                    <th>物件種別</th>
                    <td><%= property.getPropertyType() %></td>
                </tr>

                <tr>
                    <th>間取り</th>
                    <td><%= property.getRoomLayout() %></td>
                </tr>

                <tr>
                    <th>専有面積</th>
                    <td><%= property.getFloorArea() %>㎡</td>
                </tr>

                <tr>
                    <th>築年数</th>
                    <td><%= property.getBuildingAgeYears() %>年</td>
                </tr>

                <tr>
                    <th>所在階</th>
                    <td><%= property.getFloorNumber() %>階</td>
                </tr>

                <tr>
                    <th>敷金</th>
                    <td><%= property.getDepositMonths() %>ヶ月</td>
                </tr>

                <tr>
                    <th>礼金</th>
                    <td><%= property.getKeyMoneyMonths() %>ヶ月</td>
                </tr>

                <tr>
                    <th>所在地</th>
                    <td>
                        <%= property.getPrefecture() %>
                        <%= property.getCity() %>
                        <%= property.getWard() == null ? "" :
                            property.getWard() %>
                    </td>
                </tr>

                <tr>
                    <th>最寄り駅</th>
                    <td>
                        <%= property.getNearestStation() %>
                        徒歩<%= property.getWalkingMinutes() %>分
                    </td>
                </tr>

            </table>

        </div>

        <div class="detail-card">

            <h4 class="section-title">物件の説明</h4>

            <p>
                <%= property.getDescription() == null ? "" :
                    aiwa.util.StringUtil.toSafeHTML(
                        property.getDescription()).replace("\n", "<br>") %>
            </p>

        </div>

        <div class="detail-card">

            <h4 class="section-title">設備・条件</h4>

            <% if (amenities.isEmpty()) { %>
                <p>設備情報はありません。</p>
            <% } else { %>

                <div class="row">

                    <% for (PropertyAmenity amenity : amenities) { %>

                        <div class="col-md-4 mb-2">
                            <span class="badge text-bg-light border p-2">
                                ✓ <%= amenity.getAmenityName() %>
                            </span>
                        </div>

                    <% } %>

                </div>

            <% } %>

        </div>

        <div class="detail-card">

            <h4 class="section-title">不動産会社情報</h4>

            <% if (agent != null) { %>

                <p>
                    会社名：
                    <%= agent.getCompanyName() %>
                </p>

                <p>
                    担当者：
                    <%= agent.getContactName() %>
                </p>

                <p>
                    電話番号：
                    <%= agent.getPhone() %>
                </p>

                <p>
                    所在地：
                    <%= agent.getAddress() %>
                </p>

            <% } else { %>

                <p>不動産会社情報はありません。</p>

            <% } %>

        </div>

        <%-- ★★ 地図 ここから ★★ --%>
        <%
        String mapAddress = property.getPrefecture()
                + property.getCity()
                + (property.getWard() == null ? "" : property.getWard());
        String mapUrl = "https://maps.google.com/maps?q="
                + java.net.URLEncoder.encode(mapAddress, "UTF-8")
                + "&z=15&hl=ja&output=embed";
        %>
        <div class="detail-card">

            <h4 class="section-title">地図</h4>

            <iframe src="<%= mapUrl %>"
                width="100%" height="350"
                style="border:0; border-radius:6px;"
                loading="lazy" allowfullscreen></iframe>

        </div>
        <%-- ★★ 地図 ここまで ★★ --%>

        <div class="detail-card" id="actions">

            <h4 class="section-title">お気に入り・内見・お問い合わせ</h4>

            <% if (!loggedIn) { %>

                <div class="alert alert-info">
                    お気に入り登録・内見予約・お問い合わせには
                    <a href="<%= ctx %>/LoginController">ログイン</a>
                    が必要です。
                </div>

            <% } else { %>

                <form action="<%= ctx %>/FavoriteController" method="post"
                    class="mb-4">

                    <input type="hidden" name="propertyId"
                        value="<%= property.getPropertyId() %>">

                    <% if (favorite) { %>
                        <input type="hidden" name="action" value="delete">
                        <button type="submit" class="btn btn-danger">
                            ♥ お気に入り登録済み（解除する）
                        </button>
                    <% } else { %>
                        <input type="hidden" name="action" value="add">
                        <button type="submit" class="btn btn-outline-danger">
                            ♡ お気に入りに追加
                        </button>
                    <% } %>

                </form>

                <form action="<%= ctx %>/ViewingController" method="post"
                    class="mb-4">

                    <input type="hidden" name="propertyId"
                        value="<%= property.getPropertyId() %>">

                    <label class="form-label fw-bold">
                        内見希望日時
                    </label>

                    <input type="datetime-local"
                        name="viewingDate"
                        class="form-control mb-3"
                        required>

                    <button type="submit" class="btn btn-success">
                        内見を申し込む
                    </button>

                </form>

                <hr>

                <form action="<%= ctx %>/InquiryController" method="post">

                    <input type="hidden" name="propertyId"
                        value="<%= property.getPropertyId() %>">

                    <label class="form-label fw-bold">
                        お問い合わせ内容
                    </label>

                    <textarea name="message"
                        class="form-control mb-3"
                        rows="4"
                        placeholder="この物件について質問する..."
                        required></textarea>

                    <button type="submit" class="btn btn-primary">
                        お問い合わせを送信
                    </button>

                </form>

            <% } %>

        </div>

    <% } %>

</div>

<footer class="footer text-center">
    <h4>愛和ナビで</h4>
    <p>あなたの理想のお部屋探しをサポートします。</p>
    <small>© 2026 株式会社愛和不動産</small>
</footer>

</body>
</html>

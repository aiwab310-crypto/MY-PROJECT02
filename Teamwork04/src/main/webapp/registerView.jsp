
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
    String error = (String) request.getAttribute("error");
    String contextPath = request.getContextPath();
    String formName = (String) request.getAttribute("name");
    String formEmail = (String) request.getAttribute("email");
    String formPhone = (String) request.getAttribute("phone");
%>

<!DOCTYPE html>
<html lang="ja">

<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>新規会員登録 | OPENING</title>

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
    text-decoration: none;
}

.register-container {
    max-width: 520px;
    margin: 55px auto;
}

.register-card {
    color: #212529;
    background: white;
    padding: 35px;
    border-radius: 14px;
    border: 1px solid #e5e5e5;
}

.register-title {
    color: #222;
    font-weight: bold;
}

.form-label {
    font-weight: 600;
}

.form-control {
    padding: 12px;
}

.register-button {
    background: #16a36a;
    color: white;
    padding: 12px;
    font-weight: bold;
    border: none;
}

.register-button:hover {
    background: #128454;
    color: white;
}

.login-link {
    color: #16a36a;
    text-decoration: none;
    font-weight: bold;
}
</style>

</head>

<body>

<!-- Header -->
<nav class="navbar shadow-sm">
    <div class="container py-2">

        <a href="<%= contextPath %>/PropertyListController"
           class="logo">
            ROOM
        </a>

        <a href="<%= contextPath %>/LoginController"
           class="btn btn-outline-success">
            ログイン
        </a>

    </div>
</nav>

<!-- Registration Form -->
<div class="container">

    <div class="register-container">

        <div class="register-card shadow-sm">

            <div class="text-center mb-4">

                <h2 class="register-title">
                    新規会員登録
                </h2>

                <p class="text-secondary">
                    愛和ナビで理想のお部屋を見つけましょう。
                </p>

            </div>

            <% if (error != null) { %>

                <div class="alert alert-danger">
                    <%= error %>
                </div>

            <% } %>

            <form action="<%= contextPath %>/RegisterController"
                  method="post">

                <div class="mb-3">

                    <label class="form-label">
                        お名前
                    </label>

                    <input type="text"
                           name="name"
                           class="form-control"
                           value="<%= aiwa.util.StringUtil.toSafeHTML(formName) %>"
                           placeholder="例：山田 太郎"
                           required>

                </div>

                <div class="mb-3">

                    <label class="form-label">
                        メールアドレス
                    </label>

                    <input type="email"
                           name="email"
                           class="form-control"
                           value="<%= aiwa.util.StringUtil.toSafeHTML(formEmail) %>"
                           placeholder="example@email.com"
                           required>

                </div>

                <div class="mb-3">

                    <label class="form-label">
                        パスワード
                    </label>

                    <input type="password"
                           name="password"
                           class="form-control"
                           placeholder="5文字以上"
                           minlength="5"
                           required>

                    <small class="text-secondary">
                        パスワードは5文字以上で入力してください。
                    </small>

                </div>

                <div class="mb-4">

                    <label class="form-label">
                        電話番号
                    </label>

                    <input type="tel"
                           name="phone"
                           class="form-control"
                           value="<%= aiwa.util.StringUtil.toSafeHTML(formPhone) %>"
                           placeholder="09012345678">

                </div>

                <button type="submit"
                        class="btn register-button w-100">
                    新規会員登録
                </button>

            </form>

            <hr class="my-4">

            <div class="text-center">

                <span class="text-secondary">
                    すでにアカウントをお持ちですか？
                </span>

                <br>

                <a href="<%= contextPath %>/LoginController"
                   class="login-link">
                    ログインはこちら
                </a>

            </div>

        </div>

    </div>

</div>

<footer class="text-center text-secondary py-4">
    © 2026 株式会社愛和不動産. All Rights Reserved.
</footer>

</body>
</html>

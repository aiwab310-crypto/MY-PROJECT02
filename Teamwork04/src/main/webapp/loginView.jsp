
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>OPENING | ログイン</title>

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

.logo {
    color: #3fd19a;
    font-size: 32px;
    font-weight: bold;
}

.login-card {
    color: #212529;
    background: white;
    max-width: 450px;
    margin: 70px auto;
    padding: 35px;
    border-radius: 10px;
    box-shadow: 0 3px 15px rgba(0,0,0,.08);
}
</style>
</head>

<body>

<div class="container">

    <div class="text-center mt-5">

        <a href="PropertyListController"
            class="logo text-decoration-none">
            こんにちは!
        </a>

    </div>

    <div class="login-card">

        <h3 class="text-center mb-4">ログイン</h3>

        <% if (request.getAttribute("error") != null) { %>

            <div class="alert alert-danger">
                <%= request.getAttribute("error") %>
            </div>

        <% } %>

        <% if (request.getAttribute("notice") != null) { %>

            <div class="alert alert-success">
                <%= request.getAttribute("notice") %>
            </div>

        <% } %>

        <form action="<%= request.getContextPath() %>/LoginController" method="post">

            <div class="mb-3">

                <label class="form-label">
                    メールアドレス
                </label>

                <input type="email"
                    name="email"
                    class="form-control"
                    value="<%= aiwa.util.StringUtil.toSafeHTML(
                        (String) request.getAttribute("email")) %>"
                    required>

            </div>

            <div class="mb-4">

                <label class="form-label">
                    パスワード
                </label>

                <input type="password"
                    name="password"
                    class="form-control"
                    required>

            </div>

            <button type="submit"
                class="btn btn-success w-100">
                ログイン
            </button>

        </form>

        <hr>

        <p class="text-center">
            アカウントをお持ちでない方
        </p>

        <a href="<%= request.getContextPath() %>/RegisterController"
            class="btn btn-outline-success w-100">
            新規登録
        </a>

        <p class="text-center mt-3">
            <a href="PropertyListController">
                物件一覧に戻る
            </a>
        </p>

    </div>

</div>

</body>
</html>


package aiwa.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import aiwa.entity.User;
import aiwa.model.UserModel;
import aiwa.util.PasswordUtil;

@WebServlet("/LoginController")
public class LoginController extends HttpServlet {

	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		// 会員登録の直後なら完了メッセージを表示する
		if ("1".equals(request.getParameter("registered"))) {
			request.setAttribute("notice",
					"会員登録が完了しました。ログインしてください。");
		}

		request.getRequestDispatcher("/loginView.jsp")
				.forward(request, response);
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String email = request.getParameter("email");
		String password = request.getParameter("password");

		// エラー時にメールアドレスを入力欄に戻す
		request.setAttribute("email", email == null ? "" : email.trim());

		if (email == null || password == null
				|| email.trim().isEmpty() || password.isEmpty()) {

			request.setAttribute("error", "メールアドレスとパスワードを入力してください。");
			request.getRequestDispatcher("/loginView.jsp")
					.forward(request, response);
			return;
		}

		UserModel um = new UserModel();
		User user = um.findByEmail(getServletContext(), email.trim());

		try {
			if (user != null
					&& PasswordUtil.verify(password, user.getPasswordHash())) {

				// 平文で保存されていたパスワードはログイン時にハッシュ化して保存し直す
				if (!PasswordUtil.isHashed(user.getPasswordHash())) {
					um.updatePasswordHash(getServletContext(),
							user.getUserId(), PasswordUtil.hash(password));
				}

				// ログイン情報（最終ログイン日時・ログイン履歴）を DB に保存する
				um.recordLogin(getServletContext(), user.getUserId(),
						request.getRemoteAddr(),
						request.getHeader("User-Agent"));

				// セッション固定攻撃対策：ログイン前のセッションは破棄する
				HttpSession old = request.getSession(false);
				if (old != null) {
					old.invalidate();
				}

				HttpSession session = request.getSession();
				session.setAttribute("userId", user.getUserId());
				session.setAttribute("userName", user.getName());

				// ログイン後はトップページ（物件検索ページ）へ移動する
				response.sendRedirect(
						request.getContextPath() + "/PropertyListController");

			} else {
				request.setAttribute("error",
						"メールアドレスまたはパスワードが正しくありません。");

				request.getRequestDispatcher("/loginView.jsp")
						.forward(request, response);
			}

		} catch (Exception e) {
			e.printStackTrace();

			request.setAttribute("error", "ログインに失敗しました。");
			request.getRequestDispatcher("/loginView.jsp")
					.forward(request, response);
		}
	}
}

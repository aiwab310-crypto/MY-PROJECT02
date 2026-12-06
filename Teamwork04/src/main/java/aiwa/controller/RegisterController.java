package aiwa.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import aiwa.entity.User;
import aiwa.model.UserModel;
import aiwa.util.PasswordUtil;

@WebServlet("/RegisterController")
public class RegisterController extends HttpServlet {

	private static final long serialVersionUID = 1L;

	/** パスワードの最低文字数（registerView.jsp の minlength と合わせる） */
	public static final int PASSWORD_MIN_LENGTH = 5;

	// 登録画面を表示する
	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.getRequestDispatcher("/registerView.jsp")
				.forward(request, response);
	}

	// 登録処理
	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String name = trim(request.getParameter("name"));
		String email = trim(request.getParameter("email"));
		String password = request.getParameter("password");
		String phone = trim(request.getParameter("phone"));

		// エラー時に入力内容を画面に戻す（パスワードは戻さない）
		request.setAttribute("name", name);
		request.setAttribute("email", email);
		request.setAttribute("phone", phone);

		// 必須項目チェック
		if (name.isEmpty() || email.isEmpty()) {
			showError(request, response, "お名前とメールアドレスを入力してください。");
			return;
		}

		if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
			showError(request, response, "メールアドレスの形式が正しくありません。");
			return;
		}

		if (password == null || password.length() < PASSWORD_MIN_LENGTH) {
			showError(request, response,
					"パスワードは" + PASSWORD_MIN_LENGTH + "文字以上で入力してください。");
			return;
		}

		UserModel um = new UserModel();

		try {

			// メールアドレスの重複チェック
			if (um.findByEmail(getServletContext(), email) != null) {
				showError(request, response, "このメールアドレスは既に登録されています。");
				return;
			}

			User user = new User();

			user.setName(name);
			user.setEmail(email);
			user.setPasswordHash(PasswordUtil.hash(password));
			user.setPhone(phone.isEmpty() ? null : phone);

			if (um.insert(getServletContext(), user)) {

				// 登録完了 → ログイン画面へ（完了メッセージ付き）
				response.sendRedirect(request.getContextPath()
						+ "/LoginController?registered=1");

			} else {
				showError(request, response, "登録に失敗しました。もう一度お試しください。");
			}

		} catch (UserModel.DuplicateEmailException e) {
			showError(request, response, "このメールアドレスは既に登録されています。");

		} catch (UserModel.DatabaseLockedException e) {
			showError(request, response,
					"データベースが他のプログラムで使用中のため登録できませんでした。"
					+ "しばらくしてからもう一度お試しください。");

		} catch (Exception e) {
			e.printStackTrace();
			showError(request, response, "登録中にエラーが発生しました。");
		}
	}

	private void showError(HttpServletRequest request,
			HttpServletResponse response, String message)
			throws ServletException, IOException {

		request.setAttribute("error", message);
		request.getRequestDispatcher("/registerView.jsp")
				.forward(request, response);
	}

	private String trim(String value) {
		return value == null ? "" : value.trim();
	}
}

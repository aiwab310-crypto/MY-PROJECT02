
package aiwa.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import aiwa.model.FavoriteModel;

@WebServlet("/FavoriteController")
public class FavoriteController extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		response.sendRedirect(
				request.getContextPath() + "/PropertyListController");
	}

	@Override
	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(
					request.getContextPath() + "/LoginController");
			return;
		}

		String propertyIdText = request.getParameter("propertyId");
		String action = request.getParameter("action");

		try {
			int userId = Integer.parseInt(
					session.getAttribute("userId").toString());

			int propertyId = Integer.parseInt(propertyIdText);

			if (propertyId <= 0) {
				throw new NumberFormatException();
			}

			FavoriteModel fm = new FavoriteModel();

			if ("delete".equals(action)) {
				fm.delete(getServletContext(), userId, propertyId);
			} else {
				fm.insert(getServletContext(), userId, propertyId);
			}

			response.sendRedirect(
					request.getContextPath()
							+ "/PropertyDetailController?propertyId="
							+ propertyId
							+ ("delete".equals(action) ? "&done=unfavorite" : "&done=favorite"));

		} catch (NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"物件IDが正しくありません。");

		} catch (Exception e) {
			e.printStackTrace();

			response.sendError(
					HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
					"お気に入りの登録に失敗しました。");
		}
	}
}

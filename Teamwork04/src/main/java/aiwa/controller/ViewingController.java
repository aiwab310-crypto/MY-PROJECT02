
package aiwa.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import aiwa.entity.Viewing;
import aiwa.model.ViewingModel;

@WebServlet("/ViewingController")
public class ViewingController extends HttpServlet {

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
		String viewingDate = request.getParameter("viewingDate");

		try {
			int userId = Integer.parseInt(
					session.getAttribute("userId").toString());

			int propertyId = Integer.parseInt(propertyIdText);

			if (propertyId <= 0 || viewingDate == null
					|| viewingDate.trim().isEmpty()) {

				response.sendError(
						HttpServletResponse.SC_BAD_REQUEST,
						"内見希望日時を入力してください。");
				return;
			}

			Viewing viewing = new Viewing();

			viewing.setUserId(userId);
			viewing.setPropertyId(propertyId);
			viewing.setViewingDate(viewingDate);
			viewing.setStatus("申込中");

			ViewingModel vm = new ViewingModel();

			vm.insert(getServletContext(), viewing);

			response.sendRedirect(
					request.getContextPath()
							+ "/PropertyDetailController?propertyId="
							+ propertyId
							+ "&done=viewing");

		} catch (NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"物件IDが正しくありません。");

		} catch (Exception e) {
			e.printStackTrace();

			response.sendError(
					HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
					"内見予約に失敗しました。");
		}
	}
}

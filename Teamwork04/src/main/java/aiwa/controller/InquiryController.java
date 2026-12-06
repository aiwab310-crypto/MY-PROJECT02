
package aiwa.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import aiwa.entity.Inquiry;
import aiwa.model.InquiryModel;

@WebServlet("/InquiryController")
public class InquiryController extends HttpServlet {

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
		String message = request.getParameter("message");

		try {
			int userId = Integer.parseInt(
					session.getAttribute("userId").toString());

			int propertyId = Integer.parseInt(propertyIdText);

			if (propertyId <= 0 || message == null
					|| message.trim().isEmpty()) {

				response.sendError(
						HttpServletResponse.SC_BAD_REQUEST,
						"入力内容を確認してください。");
				return;
			}

			Inquiry inquiry = new Inquiry();

			inquiry.setUserId(userId);
			inquiry.setPropertyId(propertyId);
			inquiry.setMessage(message.trim());
			inquiry.setStatus("未対応");

			InquiryModel im = new InquiryModel();

			im.insert(getServletContext(), inquiry);

			response.sendRedirect(
					request.getContextPath()
							+ "/PropertyDetailController?propertyId="
							+ propertyId
							+ "&done=inquiry");

		} catch (NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"物件IDが正しくありません。");

		} catch (Exception e) {
			e.printStackTrace();

			response.sendError(
					HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
					"お問い合わせの送信に失敗しました。");
		}
	}
}

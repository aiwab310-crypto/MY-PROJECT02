
package aiwa.controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import aiwa.entity.Agent;
import aiwa.entity.Property;
import aiwa.entity.PropertyAmenity;
import aiwa.entity.PropertyImage;
import aiwa.model.AgentModel;
import aiwa.model.FavoriteModel;
import aiwa.model.PropertyAmenityModel;
import aiwa.model.PropertyImageModel;
import aiwa.model.PropertyModel;

@WebServlet("/PropertyDetailController")
public class PropertyDetailController extends HttpServlet {

	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String id = request.getParameter("propertyId");

		if (id == null || id.trim().isEmpty()) {
			response.sendRedirect("PropertyListController");
			return;
		}

		int propertyId;

		try {
			propertyId = Integer.parseInt(id);
		} catch (NumberFormatException e) {
			response.sendRedirect("PropertyListController");
			return;
		}

		PropertyModel pm = new PropertyModel();
		PropertyImageModel pim = new PropertyImageModel();
		PropertyAmenityModel pam = new PropertyAmenityModel();
		AgentModel am = new AgentModel();

		Property property = pm.findById(getServletContext(), propertyId);

		if (property == null) {
			request.setAttribute("message", "物件が見つかりませんでした。");
			request.getRequestDispatcher("/propertyDetailView.jsp")
					.forward(request, response);
			return;
		}

		ArrayList<PropertyImage> images = pim.findByPropertyId(getServletContext(), propertyId);

		ArrayList<PropertyAmenity> amenities = pam.findByPropertyId(getServletContext(), propertyId);

		Agent agent = am.findById(getServletContext(), property.getAgentId());

		// ログイン中ならお気に入り登録済みかを確認する
		boolean favorite = false;
		HttpSession session = request.getSession(false);

		if (session != null && session.getAttribute("userId") != null) {
			int userId = Integer.parseInt(
					session.getAttribute("userId").toString());

			favorite = new FavoriteModel().exists(
					getServletContext(), userId, propertyId);
		}

		// 各操作の完了メッセージ
		String done = request.getParameter("done");

		if ("favorite".equals(done)) {
			request.setAttribute("notice", "お気に入りに追加しました。");
		} else if ("unfavorite".equals(done)) {
			request.setAttribute("notice", "お気に入りを解除しました。");
		} else if ("viewing".equals(done)) {
			request.setAttribute("notice", "内見の申し込みを受け付けました。");
		} else if ("inquiry".equals(done)) {
			request.setAttribute("notice", "お問い合わせを送信しました。");
		}

		request.setAttribute("favorite", favorite);
		request.setAttribute("property", property);
		request.setAttribute("images", images);
		request.setAttribute("amenities", amenities);
		request.setAttribute("agent", agent);

		request.getRequestDispatcher("/propertyDetailView.jsp")
				.forward(request, response);
	}
}


package aiwa.controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import aiwa.entity.Property;
import aiwa.model.PropertyModel;

@WebServlet("/PropertyListController")
public class PropertyListController extends HttpServlet {

	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String keyword = request.getParameter("keyword");
		String maxRentText = request.getParameter("maxRent");
		String roomLayout = request.getParameter("roomLayout");

		int maxRent = 0;

		try {
			if (maxRentText != null && !maxRentText.trim().isEmpty()) {
				maxRent = Integer.parseInt(maxRentText.trim());
			}
		} catch (NumberFormatException e) {
			maxRent = 0;
		}

		PropertyModel pm = new PropertyModel();

		ArrayList<Property> properties = pm.search(
				getServletContext(), keyword, maxRent, roomLayout);

		ArrayList<String> roomLayouts = pm.findRoomLayouts(getServletContext());

		request.setAttribute("keyword", keyword);
		request.setAttribute("maxRent", maxRent);
		request.setAttribute("roomLayout", roomLayout);
		request.setAttribute("roomLayouts", roomLayouts);
		request.setAttribute("properties", properties);

		request.getRequestDispatcher(
				"/propertyListView.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {

		doGet(request, response);
	}
}

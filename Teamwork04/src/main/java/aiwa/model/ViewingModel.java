
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Viewing;

public class ViewingModel {

	public ArrayList<Viewing> findByUserId(
			ServletContext context, int userId) {

		ArrayList<Viewing> viewings = new ArrayList<Viewing>();

		String sql = "SELECT * FROM viewings "
				+ "WHERE user_id = ? ORDER BY viewing_date DESC";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, userId);

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						Viewing viewing = new Viewing();

						viewing.setViewingId(rs.getInt("viewing_id"));
						viewing.setUserId(rs.getInt("user_id"));
						viewing.setPropertyId(rs.getInt("property_id"));
						viewing.setViewingDate(rs.getString("viewing_date"));
						viewing.setStatus(rs.getString("status"));

						viewings.add(viewing);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return viewings;
	}

	public boolean insert(ServletContext context, Viewing viewing) {
		String sql = "INSERT INTO viewings "
				+ "(user_id, property_id, viewing_date, status) "
				+ "VALUES (?, ?, ?, ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, viewing.getUserId());
				ps.setInt(2, viewing.getPropertyId());
				ps.setString(3, viewing.getViewingDate());
				ps.setString(4, viewing.getStatus());

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean updateStatus(
			ServletContext context, int viewingId, String status) {

		String sql = "UPDATE viewings SET status = ? WHERE viewing_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, status);
				ps.setInt(2, viewingId);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

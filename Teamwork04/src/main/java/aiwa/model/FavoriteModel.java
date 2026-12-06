
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Favorite;

public class FavoriteModel {

	public ArrayList<Favorite> findByUserId(
			ServletContext context, int userId) {

		ArrayList<Favorite> favorites = new ArrayList<Favorite>();

		String sql = "SELECT * FROM favorites "
				+ "WHERE user_id = ? ORDER BY favorite_id DESC";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, userId);

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						Favorite favorite = new Favorite();

						favorite.setFavoriteId(rs.getInt("favorite_id"));
						favorite.setUserId(rs.getInt("user_id"));
						favorite.setPropertyId(rs.getInt("property_id"));
						favorite.setCreatedAt(rs.getString("created_at"));

						favorites.add(favorite);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return favorites;
	}

	public boolean insert(ServletContext context, int userId, int propertyId) {
		String sql = "INSERT INTO favorites (user_id, property_id) "
				+ "SELECT ?, ? WHERE NOT EXISTS "
				+ "(SELECT 1 FROM favorites WHERE user_id = ? AND property_id = ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, userId);
				ps.setInt(2, propertyId);
				ps.setInt(3, userId);
				ps.setInt(4, propertyId);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean delete(ServletContext context, int userId, int propertyId) {
		String sql = "DELETE FROM favorites WHERE user_id = ? AND property_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, userId);
				ps.setInt(2, propertyId);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean exists(ServletContext context, int userId, int propertyId) {
		String sql = "SELECT COUNT(*) FROM favorites "
				+ "WHERE user_id = ? AND property_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, userId);
				ps.setInt(2, propertyId);

				try (ResultSet rs = ps.executeQuery()) {
					return rs.next() && rs.getInt(1) > 0;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

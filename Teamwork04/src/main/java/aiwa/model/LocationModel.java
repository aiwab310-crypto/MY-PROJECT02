
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Location;

public class LocationModel {

	public ArrayList<Location> findAll(ServletContext context) {
		ArrayList<Location> locations = new ArrayList<Location>();

		String sql = "SELECT * FROM locations ORDER BY prefecture, city";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql);
					ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					Location location = mapLocation(rs);
					locations.add(location);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return locations;
	}

	public Location findById(ServletContext context, int locationId) {
		Location location = null;

		String sql = "SELECT * FROM locations WHERE location_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, locationId);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						location = mapLocation(rs);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return location;
	}

	public boolean insert(ServletContext context, Location location) {
		String sql = "INSERT INTO locations "
				+ "(prefecture, city, ward, nearest_station, walking_minutes, postal_code) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, location.getPrefecture());
				ps.setString(2, location.getCity());
				ps.setString(3, location.getWard());
				ps.setString(4, location.getNearestStation());
				ps.setInt(5, location.getWalkingMinutes());
				ps.setString(6, location.getPostalCode());

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	private Location mapLocation(ResultSet rs) throws Exception {
		Location location = new Location();

		location.setLocationId(rs.getInt("location_id"));
		location.setPrefecture(rs.getString("prefecture"));
		location.setCity(rs.getString("city"));
		location.setWard(rs.getString("ward"));
		location.setNearestStation(rs.getString("nearest_station"));
		location.setWalkingMinutes(rs.getInt("walking_minutes"));
		location.setPostalCode(rs.getString("postal_code"));

		return location;
	}
}

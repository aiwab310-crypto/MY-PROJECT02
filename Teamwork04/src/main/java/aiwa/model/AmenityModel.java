
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Amenity;

public class AmenityModel {

	public ArrayList<Amenity> findAll(ServletContext context) {
		ArrayList<Amenity> amenities = new ArrayList<Amenity>();

		String sql = "SELECT * FROM amenities ORDER BY amenity_id";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql);
					ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					Amenity amenity = new Amenity();

					amenity.setAmenityId(rs.getInt("amenity_id"));
					amenity.setAmenityName(rs.getString("amenity_name"));

					amenities.add(amenity);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return amenities;
	}

	public boolean insert(ServletContext context, String amenityName) {
		String sql = "INSERT INTO amenities (amenity_name) VALUES (?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, amenityName);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

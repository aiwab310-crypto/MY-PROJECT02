
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.PropertyAmenity;

public class PropertyAmenityModel {

	public ArrayList<PropertyAmenity> findByPropertyId(
			ServletContext context, int propertyId) {

		ArrayList<PropertyAmenity> amenities = new ArrayList<PropertyAmenity>();

		String sql = "SELECT pa.property_id, pa.amenity_id, "
				+ "a.amenity_name "
				+ "FROM property_amenities pa "
				+ "INNER JOIN amenities a "
				+ "ON pa.amenity_id = a.amenity_id "
				+ "WHERE pa.property_id = ? "
				+ "ORDER BY a.amenity_id";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, propertyId);

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						PropertyAmenity amenity = new PropertyAmenity();

						amenity.setPropertyId(rs.getInt("property_id"));
						amenity.setAmenityId(rs.getInt("amenity_id"));
						amenity.setAmenityName(rs.getString("amenity_name"));

						amenities.add(amenity);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return amenities;
	}

	public boolean insert(
			ServletContext context, int propertyId, int amenityId) {

		String sql = "INSERT INTO property_amenities "
				+ "(property_id, amenity_id) VALUES (?, ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, propertyId);
				ps.setInt(2, amenityId);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean delete(
			ServletContext context, int propertyId, int amenityId) {

		String sql = "DELETE FROM property_amenities "
				+ "WHERE property_id = ? AND amenity_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, propertyId);
				ps.setInt(2, amenityId);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

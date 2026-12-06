
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.PropertyImage;

public class PropertyImageModel {

	public ArrayList<PropertyImage> findByPropertyId(
			ServletContext context, int propertyId) {

		ArrayList<PropertyImage> images = new ArrayList<PropertyImage>();

		String sql = "SELECT * FROM property_images "
				+ "WHERE property_id = ? "
				+ "ORDER BY is_main_image DESC, image_id ASC";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement statement = connection.prepareStatement(sql)) {

				statement.setInt(1, propertyId);

				try (ResultSet rs = statement.executeQuery()) {
					while (rs.next()) {
						PropertyImage image = new PropertyImage();

						image.setImageId(rs.getInt("image_id"));
						image.setPropertyId(rs.getInt("property_id"));
						String url = rs.getString("image_url");
						image.setImageUrl(url == null ? null : url.trim());
						image.setMainImage(rs.getInt("is_main_image") == 1);

						images.add(image);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return images;
	}

	public boolean insert(ServletContext context, PropertyImage image) {
		String sql = "INSERT INTO property_images "
				+ "(property_id, image_url, is_main_image) VALUES (?, ?, ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement statement = connection.prepareStatement(sql)) {

				statement.setInt(1, image.getPropertyId());
				statement.setString(2, image.getImageUrl());
				statement.setInt(3, image.isMainImage() ? 1 : 0);

				return statement.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

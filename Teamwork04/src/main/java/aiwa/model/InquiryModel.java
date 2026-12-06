
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Inquiry;

public class InquiryModel {

	public ArrayList<Inquiry> findByUserId(
			ServletContext context, int userId) {

		ArrayList<Inquiry> inquiries = new ArrayList<Inquiry>();

		String sql = "SELECT * FROM inquiries "
				+ "WHERE user_id = ? ORDER BY created_at DESC";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, userId);

				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						Inquiry inquiry = new Inquiry();

						inquiry.setInquiryId(rs.getInt("inquiry_id"));
						inquiry.setUserId(rs.getInt("user_id"));
						inquiry.setPropertyId(rs.getInt("property_id"));
						inquiry.setMessage(rs.getString("message"));
						inquiry.setStatus(rs.getString("status"));
						inquiry.setCreatedAt(rs.getString("created_at"));

						inquiries.add(inquiry);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return inquiries;
	}

	public boolean insert(ServletContext context, Inquiry inquiry) {
		String sql = "INSERT INTO inquiries "
				+ "(user_id, property_id, message, status) "
				+ "VALUES (?, ?, ?, ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, inquiry.getUserId());
				ps.setInt(2, inquiry.getPropertyId());
				ps.setString(3, inquiry.getMessage());
				ps.setString(4, inquiry.getStatus());

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean updateStatus(
			ServletContext context, int inquiryId, String status) {

		String sql = "UPDATE inquiries SET status = ? WHERE inquiry_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, status);
				ps.setInt(2, inquiryId);

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

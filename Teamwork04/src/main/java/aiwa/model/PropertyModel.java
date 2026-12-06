
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Property;

public class PropertyModel {

	private Connection getConnection(ServletContext context)
			throws Exception {

		Class.forName("org.sqlite.JDBC");

		String dbPath = aiwa.util.DBUtil.getDbPath(context);

		return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
	}

	public ArrayList<Property> findAll(ServletContext context) {

		ArrayList<Property> list = new ArrayList<Property>();

		String sql = "SELECT p.*, " +
				"l.prefecture, l.city, l.ward, " +
				"l.nearest_station, l.walking_minutes, l.postal_code, " +
				"(SELECT pi.image_url FROM property_images pi " +
				"WHERE pi.property_id = p.property_id " +
				"ORDER BY pi.is_main_image DESC, pi.image_id ASC LIMIT 1) AS image " +
				"FROM properties p " +
				"LEFT JOIN locations l ON p.location_id = l.location_id " +
				"ORDER BY p.property_id DESC";

		try (Connection conn = getConnection(context);
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				list.add(makeProperty(rs));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	public ArrayList<Property> findByKeyword(
			ServletContext context, String word) {

		ArrayList<Property> list = new ArrayList<Property>();

		String sql = "SELECT p.*, " +
				"l.prefecture, l.city, l.ward, " +
				"l.nearest_station, l.walking_minutes, l.postal_code, " +
				"(SELECT pi.image_url FROM property_images pi " +
				"WHERE pi.property_id = p.property_id " +
				"ORDER BY pi.is_main_image DESC, pi.image_id ASC LIMIT 1) AS image " +
				"FROM properties p " +
				"LEFT JOIN locations l ON p.location_id = l.location_id " +
				"WHERE p.title LIKE ? " +
				"OR p.property_type LIKE ? " +
				"OR p.room_layout LIKE ? " +
				"OR l.prefecture LIKE ? " +
				"OR l.city LIKE ? " +
				"OR l.ward LIKE ? " +
				"OR l.nearest_station LIKE ? " +
				"ORDER BY p.property_id DESC";

		try (Connection conn = getConnection(context);
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			String search = "%" + word.trim() + "%";

			for (int i = 1; i <= 7; i++) {
				stmt.setString(i, search);
			}

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					list.add(makeProperty(rs));
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	/**
	 * キーワード・賃料上限・間取りで物件を検索する。
	 * 各条件は null / 空 / 0 以下なら条件に含めない。
	 */
	public ArrayList<Property> search(ServletContext context,
			String keyword, int maxRent, String roomLayout) {

		ArrayList<Property> list = new ArrayList<Property>();
		ArrayList<Object> params = new ArrayList<Object>();

		StringBuilder sql = new StringBuilder(
				"SELECT p.*, " +
				"l.prefecture, l.city, l.ward, " +
				"l.nearest_station, l.walking_minutes, l.postal_code, " +
				"(SELECT pi.image_url FROM property_images pi " +
				"WHERE pi.property_id = p.property_id " +
				"ORDER BY pi.is_main_image DESC, pi.image_id ASC LIMIT 1) AS image " +
				"FROM properties p " +
				"LEFT JOIN locations l ON p.location_id = l.location_id " +
				"WHERE 1 = 1 ");

		if (keyword != null && !keyword.trim().isEmpty()) {
			sql.append("AND (p.title LIKE ? OR p.property_type LIKE ? " +
					"OR p.room_layout LIKE ? OR p.description LIKE ? " +
					"OR l.prefecture LIKE ? OR l.city LIKE ? " +
					"OR l.ward LIKE ? OR l.nearest_station LIKE ?) ");

			String search = "%" + keyword.trim() + "%";

			for (int i = 0; i < 8; i++) {
				params.add(search);
			}
		}

		if (maxRent > 0) {
			sql.append("AND p.rent_price <= ? ");
			params.add(maxRent);
		}

		if (roomLayout != null && !roomLayout.trim().isEmpty()) {
			sql.append("AND p.room_layout = ? ");
			params.add(roomLayout.trim());
		}

		sql.append("ORDER BY p.property_id DESC");

		try (Connection conn = getConnection(context);
				PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

			for (int i = 0; i < params.size(); i++) {
				stmt.setObject(i + 1, params.get(i));
			}

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					list.add(makeProperty(rs));
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	/** 検索フォームの間取り選択肢（DBに登録されている間取り） */
	public ArrayList<String> findRoomLayouts(ServletContext context) {

		ArrayList<String> list = new ArrayList<String>();

		String sql = "SELECT DISTINCT room_layout FROM properties " +
				"ORDER BY room_layout";

		try (Connection conn = getConnection(context);
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				list.add(rs.getString(1));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	private Property makeProperty(ResultSet rs) throws Exception {

		Property p = new Property();

		p.setPropertyId(rs.getInt("property_id"));
		p.setAgentId(rs.getInt("agent_id"));
		p.setLocationId(rs.getInt("location_id"));

		p.setTitle(rs.getString("title"));
		p.setPropertyType(rs.getString("property_type"));

		p.setRentPrice(rs.getInt("rent_price"));
		p.setManagementFee(rs.getInt("management_fee"));

		p.setDepositMonths(rs.getInt("deposit_months"));
		p.setKeyMoneyMonths(rs.getInt("key_money_months"));

		p.setRoomLayout(rs.getString("room_layout"));
		p.setFloorArea(rs.getDouble("floor_area"));
		p.setBuildingAgeYears(rs.getInt("building_age_years"));

		p.setFloorNumber(rs.getInt("floor_number"));
		p.setDescription(rs.getString("description"));
		p.setAvailable(rs.getBoolean("is_available"));

		p.setPrefecture(rs.getString("prefecture"));
		p.setCity(rs.getString("city"));
		p.setWard(rs.getString("ward"));

		p.setNearestStation(rs.getString("nearest_station"));
		p.setWalkingMinutes(rs.getInt("walking_minutes"));
		p.setPostalCode(rs.getString("postal_code"));

		String image = rs.getString("image");
		p.setImage(image == null ? null : image.trim());

		return p;
	}

	public Property findById(ServletContext context, int id) {

		String sql = "SELECT p.*, " +
				"l.prefecture, l.city, l.ward, " +
				"l.nearest_station, l.walking_minutes, l.postal_code, " +
				"(SELECT pi.image_url FROM property_images pi " +
				"WHERE pi.property_id = p.property_id " +
				"ORDER BY pi.is_main_image DESC, pi.image_id ASC LIMIT 1) AS image " +
				"FROM properties p " +
				"LEFT JOIN locations l ON p.location_id = l.location_id " +
				"WHERE p.property_id = ?";

		try (Connection conn = getConnection(context);
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id);

			try (ResultSet rs = stmt.executeQuery()) {

				if (rs.next()) {
					return makeProperty(rs);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}

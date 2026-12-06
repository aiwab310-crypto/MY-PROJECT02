
package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.Agent;

public class AgentModel {

	public ArrayList<Agent> findAll(ServletContext context) {
		ArrayList<Agent> agents = new ArrayList<Agent>();

		String sql = "SELECT * FROM agents ORDER BY agent_id";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql);
					ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					Agent agent = new Agent();

					agent.setAgentId(rs.getInt("agent_id"));
					agent.setCompanyName(rs.getString("company_name"));
					agent.setContactName(rs.getString("contact_name"));
					agent.setPhone(rs.getString("phone"));
					agent.setEmail(rs.getString("email"));
					agent.setAddress(rs.getString("address"));

					agents.add(agent);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return agents;
	}

	public Agent findById(ServletContext context, int agentId) {
		Agent agent = null;

		String sql = "SELECT * FROM agents WHERE agent_id = ?";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setInt(1, agentId);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						agent = new Agent();

						agent.setAgentId(rs.getInt("agent_id"));
						agent.setCompanyName(rs.getString("company_name"));
						agent.setContactName(rs.getString("contact_name"));
						agent.setPhone(rs.getString("phone"));
						agent.setEmail(rs.getString("email"));
						agent.setAddress(rs.getString("address"));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return agent;
	}

	public boolean insert(ServletContext context, Agent agent) {
		String sql = "INSERT INTO agents "
				+ "(company_name, contact_name, phone, email, address) "
				+ "VALUES (?, ?, ?, ?, ?)";

		try {
			Class.forName("org.sqlite.JDBC");
			String dbPath = aiwa.util.DBUtil.getDbPath(context);

			try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
					PreparedStatement ps = con.prepareStatement(sql)) {

				ps.setString(1, agent.getCompanyName());
				ps.setString(2, agent.getContactName());
				ps.setString(3, agent.getPhone());
				ps.setString(4, agent.getEmail());
				ps.setString(5, agent.getAddress());

				return ps.executeUpdate() > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}
}

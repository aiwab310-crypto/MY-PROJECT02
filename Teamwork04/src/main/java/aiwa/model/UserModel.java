package aiwa.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.servlet.ServletContext;

import aiwa.entity.LoginHistory;
import aiwa.entity.User;
import aiwa.util.DBUtil;

public class UserModel {

	/** メールアドレスが既に登録されているときに insert() が投げる例外 */
	public static class DuplicateEmailException extends Exception {
		private static final long serialVersionUID = 1L;
	}

	/**
	 * DB がロックされていて書き込めないときに insert() が投げる例外。
	 * 主な原因：DB Browser for SQLite で編集したまま「変更を書き込む」をしていない。
	 */
	public static class DatabaseLockedException extends Exception {
		private static final long serialVersionUID = 1L;
	}

	/** ロック解除を待つ最大時間（ミリ秒）。一時的なロックならこの間に書き込める */
	private static final int BUSY_TIMEOUT_MS = 5000;

	private static final DateTimeFormatter DATE_TIME_FORMAT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	/** ログイン記録用のテーブル・列を作成済みかどうか */
	private static volatile boolean schemaReady = false;

	/**
	 * DB に接続する。初回だけ、ログイン情報を保存するための
	 *   ・users.last_login_at 列
	 *   ・login_history テーブル
	 * が無ければ自動で作る（DB Browser で手作業の変更は不要）。
	 */
	private Connection open(ServletContext context) throws Exception {

		Class.forName("org.sqlite.JDBC");
		Connection con = DriverManager.getConnection(
				"jdbc:sqlite:" + DBUtil.getDbPath(context));

		// ロック中でもすぐ失敗せず、最大 BUSY_TIMEOUT_MS 待ってから再試行する
		try (Statement st = con.createStatement()) {
			st.execute("PRAGMA busy_timeout = " + BUSY_TIMEOUT_MS);
		}

		if (!schemaReady) {
			synchronized (UserModel.class) {
				if (!schemaReady) {
					ensureSchema(con);
					schemaReady = true;
				}
			}
		}
		return con;
	}

	private void ensureSchema(Connection con) throws SQLException {

		boolean hasLastLogin = false;
		boolean hasLoginCount = false;

		try (Statement st = con.createStatement();
				ResultSet rs = st.executeQuery("PRAGMA table_info(users)")) {
			while (rs.next()) {
				String col = rs.getString("name");
				if ("last_login_at".equalsIgnoreCase(col)) {
					hasLastLogin = true;
				}
				if ("login_count".equalsIgnoreCase(col)) {
					hasLoginCount = true;
				}
			}
		}

		try (Statement st = con.createStatement()) {
			if (!hasLastLogin) {
				st.executeUpdate("ALTER TABLE users ADD COLUMN last_login_at TEXT");
			}
			if (!hasLoginCount) {
				st.executeUpdate("ALTER TABLE users ADD COLUMN login_count INTEGER NOT NULL DEFAULT 0");
			}
			st.executeUpdate("CREATE TABLE IF NOT EXISTS login_history ("
					+ " login_id INTEGER PRIMARY KEY AUTOINCREMENT,"
					+ " user_id INTEGER NOT NULL,"
					+ " login_at TEXT NOT NULL,"
					+ " ip_address TEXT,"
					+ " user_agent TEXT,"
					+ " FOREIGN KEY (user_id) REFERENCES users(user_id))");
		}
	}

	/**
	 * 新規ユーザーを登録する。created_at には現在日時（サーバーのローカル時刻）を入れる。
	 * 同じメールアドレスが既にあれば DuplicateEmailException を投げる。
	 */
	public boolean insert(ServletContext context, User user)
			throws DuplicateEmailException, DatabaseLockedException {

		String sql = "INSERT INTO users "
				+ "(name, email, password_hash, phone, created_at) "
				+ "VALUES (?, ?, ?, ?, ?)";

		String createdAt = LocalDateTime.now().format(DATE_TIME_FORMAT);

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, user.getName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getPasswordHash());
			ps.setString(4, user.getPhone());
			ps.setString(5, createdAt);

			boolean inserted = ps.executeUpdate() > 0;
			if (inserted) {
				user.setCreatedAt(createdAt);
			}
			return inserted;

		} catch (SQLException e) {
			// 同時に登録された場合など、UNIQUE 制約違反 = メールアドレス重複
			if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
				throw new DuplicateEmailException();
			}
			e.printStackTrace();
			// SQLITE_BUSY / SQLITE_LOCKED = 他のプログラム（DB Browser など）がロック中
			String msg = e.getMessage() == null ? "" : e.getMessage();
			if (msg.contains("SQLITE_BUSY") || msg.contains("SQLITE_LOCKED")
					|| msg.contains("database is locked")) {
				throw new DatabaseLockedException();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public User findById(ServletContext context, int userId) {

		String sql = "SELECT * FROM users WHERE user_id = ?";

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapUser(rs);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public User findByEmail(ServletContext context, String email) {

		// 大文字・小文字の違いは同じメールアドレスとして扱う
		String sql = "SELECT * FROM users WHERE email = ? COLLATE NOCASE";

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapUser(rs);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public boolean update(ServletContext context, User user) {

		String sql = "UPDATE users SET name=?, email=?, phone=? WHERE user_id=?";

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, user.getName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getPhone());
			ps.setInt(4, user.getUserId());

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean updatePasswordHash(
			ServletContext context, int userId, String passwordHash) {

		String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, passwordHash);
			ps.setInt(2, userId);

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	/**
	 * ログイン成功時に呼ぶ。
	 *   ・users.last_login_at を現在日時に更新
	 *   ・login_history に 1 行追加
	 * を 1 つのトランザクションで DB に保存する。
	 */
	public boolean recordLogin(ServletContext context, int userId,
			String ipAddress, String userAgent) {

		String now = LocalDateTime.now().format(DATE_TIME_FORMAT);

		try (Connection con = open(context)) {

			con.setAutoCommit(false);

			try (PreparedStatement up = con.prepareStatement(
					"UPDATE users SET last_login_at = ?,"
							+ " login_count = COALESCE(login_count, 0) + 1"
							+ " WHERE user_id = ?");
					PreparedStatement ins = con.prepareStatement(
					"INSERT INTO login_history (user_id, login_at, ip_address, user_agent)"
							+ " VALUES (?, ?, ?, ?)")) {

				up.setString(1, now);
				up.setInt(2, userId);
				up.executeUpdate();

				ins.setInt(1, userId);
				ins.setString(2, now);
				ins.setString(3, ipAddress);
				ins.setString(4, userAgent);
				ins.executeUpdate();

				con.commit();
				return true;

			} catch (SQLException e) {
				con.rollback();
				throw e;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	/** ログイン履歴を新しい順に取得する */
	public ArrayList<LoginHistory> findLoginHistory(
			ServletContext context, int userId, int limit) {

		ArrayList<LoginHistory> list = new ArrayList<>();

		String sql = "SELECT * FROM login_history WHERE user_id = ?"
				+ " ORDER BY login_id DESC LIMIT ?";

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userId);
			ps.setInt(2, limit);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					LoginHistory h = new LoginHistory();
					h.setLoginId(rs.getInt("login_id"));
					h.setUserId(rs.getInt("user_id"));
					h.setLoginAt(rs.getString("login_at"));
					h.setIpAddress(rs.getString("ip_address"));
					h.setUserAgent(rs.getString("user_agent"));
					list.add(h);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	/** ログイン回数 */
	public int countLogins(ServletContext context, int userId) {

		String sql = "SELECT COUNT(*) FROM login_history WHERE user_id = ?";

		try (Connection con = open(context);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return 0;
	}

	private User mapUser(ResultSet rs) throws Exception {
		User user = new User();

		user.setUserId(rs.getInt("user_id"));
		user.setName(rs.getString("name"));
		user.setEmail(rs.getString("email"));
		user.setPasswordHash(rs.getString("password_hash"));
		user.setPhone(rs.getString("phone"));
		user.setCreatedAt(rs.getString("created_at"));
		user.setLastLoginAt(rs.getString("last_login_at"));
		user.setLoginCount(rs.getInt("login_count"));

		return user;
	}
}

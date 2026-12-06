package aiwa.entity;

/** login_history テーブルの 1 行（ログイン 1 回分の記録） */
public class LoginHistory {

	private int loginId;

	private int userId;

	private String loginAt;

	private String ipAddress;

	private String userAgent;

	public int getLoginId() {
		return loginId;
	}

	public void setLoginId(int loginId) {
		this.loginId = loginId;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getLoginAt() {
		return loginAt;
	}

	public void setLoginAt(String loginAt) {
		this.loginAt = loginAt;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public String getUserAgent() {
		return userAgent;
	}

	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}
}

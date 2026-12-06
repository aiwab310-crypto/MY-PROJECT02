
package aiwa.entity;

public class User {

	private int userId;

	private String name;

	private String email;

	private String passwordHash;

	private String phone;

	private String createdAt;

	private String lastLoginAt;

	private int loginCount;

	public int getLoginCount() {

		return loginCount;

	}

	public void setLoginCount(int loginCount) {

		this.loginCount = loginCount;

	}

	public String getLastLoginAt() {

		return lastLoginAt;

	}

	public void setLastLoginAt(String lastLoginAt) {

		this.lastLoginAt = lastLoginAt;

	}

	public int getUserId() {

		return userId;

	}

	public void setUserId(int userId) {

		this.userId = userId;

	}

	public String getName() {

		return name;

	}

	public void setName(String name) {

		this.name = name;

	}

	public String getEmail() {

		return email;

	}

	public void setEmail(String email) {

		this.email = email;

	}

	public String getPasswordHash() {

		return passwordHash;

	}

	public void setPasswordHash(String passwordHash) {

		this.passwordHash = passwordHash;

	}

	public String getPhone() {

		return phone;

	}

	public void setPhone(String phone) {

		this.phone = phone;

	}

	public String getCreatedAt() {

		return createdAt;

	}

	public void setCreatedAt(String createdAt) {

		this.createdAt = createdAt;

	}

}

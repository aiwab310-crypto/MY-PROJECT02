
package aiwa.entity;

public class Favorite {

	private int favoriteId;

	private int userId;

	private int propertyId;

	private String createdAt;

	public int getFavoriteId() {

		return favoriteId;

	}

	public void setFavoriteId(int favoriteId) {

		this.favoriteId = favoriteId;

	}

	public int getUserId() {

		return userId;

	}

	public void setUserId(int userId) {

		this.userId = userId;

	}

	public int getPropertyId() {

		return propertyId;

	}

	public void setPropertyId(int propertyId) {

		this.propertyId = propertyId;

	}

	public String getCreatedAt() {

		return createdAt;

	}

	public void setCreatedAt(String createdAt) {

		this.createdAt = createdAt;

	}

}

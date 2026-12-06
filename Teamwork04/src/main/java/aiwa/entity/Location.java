
package aiwa.entity;

public class Location {

	private int locationId;

	private String prefecture;

	private String city;

	private String ward;

	private String nearestStation;

	private int walkingMinutes;

	private String postalCode;

	public int getLocationId() {

		return locationId;

	}

	public void setLocationId(int locationId) {

		this.locationId = locationId;

	}

	public String getPrefecture() {

		return prefecture;

	}

	public void setPrefecture(String prefecture) {

		this.prefecture = prefecture;

	}

	public String getCity() {

		return city;

	}

	public void setCity(String city) {

		this.city = city;

	}

	public String getWard() {

		return ward;

	}

	public void setWard(String ward) {

		this.ward = ward;

	}

	public String getNearestStation() {

		return nearestStation;

	}

	public void setNearestStation(String nearestStation) {

		this.nearestStation = nearestStation;

	}

	public int getWalkingMinutes() {

		return walkingMinutes;

	}

	public void setWalkingMinutes(int walkingMinutes) {

		this.walkingMinutes = walkingMinutes;

	}

	public String getPostalCode() {

		return postalCode;

	}

	public void setPostalCode(String postalCode) {

		this.postalCode = postalCode;

	}

}

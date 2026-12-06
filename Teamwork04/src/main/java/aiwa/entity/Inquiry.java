
package aiwa.entity;

public class Inquiry {

	private int inquiryId;

	private int userId;

	private int propertyId;

	private String message;

	private String status;

	private String createdAt;

	public int getInquiryId() {

		return inquiryId;

	}

	public void setInquiryId(int inquiryId) {

		this.inquiryId = inquiryId;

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

	public String getMessage() {

		return message;

	}

	public void setMessage(String message) {

		this.message = message;

	}

	public String getStatus() {

		return status;

	}

	public void setStatus(String status) {

		this.status = status;

	}

	public String getCreatedAt() {

		return createdAt;

	}

	public void setCreatedAt(String createdAt) {

		this.createdAt = createdAt;

	}

}

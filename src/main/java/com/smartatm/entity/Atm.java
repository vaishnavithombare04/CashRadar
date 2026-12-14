package com.smartatm.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDateTime;

import com.smartatm.enums.OperationalStatus;

@Entity
@Table(name="atms")

public class Atm {
	public Atm() {
		
	}

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="atm_id")
	private Long atmId;
	
	@Column(name="atm_code",unique=true,nullable=false)
	private String atmCode;
	
	@Column(name="branch_name",nullable=false)
	private String branchName;
	

@Column(name = "address_line", nullable = false)
private String addressLine;

@Column(name = "area", nullable = false)
private String area;

@Column(name = "city", nullable = false)
private String city;

@Column(name = "state", nullable = false)
private String state;

@Column(name = "pin_code", nullable = false, length = 6)
private String pinCode;

@Column(name = "contact_details")
private String contactDetails;

@Enumerated(EnumType.STRING)
@Column(name = "operational_status", nullable = false)
private OperationalStatus operationalStatus;
@Column(name = "active", nullable = false)
private boolean active = true;

@Column(name = "created_at", nullable = false, updatable = false)
private LocalDateTime createdAt;

public Long getAtmId() {
	return atmId;
}



public String getAtmCode() {
	return atmCode;
}

public void setAtmCode(String atmCode) {
	this.atmCode = atmCode;
}

public String getBranchName() {
	return branchName;
}

public void setBranchName(String branchName) {
	this.branchName = branchName;
}

public String getAddressLine() {
	return addressLine;
}

public void setAddressLine(String addressLine) {
	this.addressLine = addressLine;
}

public String getArea() {
	return area;
}

public void setArea(String area) {
	this.area = area;
}

public String getCity() {
	return city;
}

public void setCity(String city) {
	this.city = city;
}

public String getState() {
	return state;
}

public void setState(String state) {
	this.state = state;
}

public String getPinCode() {
	return pinCode;
}

public void setPinCode(String pinCode) {
	this.pinCode = pinCode;
}

public String getContactDetails() {
	return contactDetails;
}

public void setContactDetails(String contactDetails) {
	this.contactDetails = contactDetails;
}

public OperationalStatus getOperationalStatus() {
	return operationalStatus;
}

public void setOperationalStatus(OperationalStatus operationalStatus) {
	this.operationalStatus = operationalStatus;
}

public Boolean getActive() {
	return active;
}

public void setActive(Boolean active) {
	this.active = active;
}

public LocalDateTime getCreatedAt() {
	return createdAt;
}


@PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
}
	

}

package com.verify.modals;

import java.io.Serializable;
import java.util.ArrayList;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

/*
 *	@Author
 *	Preeti Rani
*/

@Entity
@Table(name = "VerifyUsers")
public class VerifyUsers implements Serializable {

	private static final long serialVersionUID = -3840788071244586658L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "UserId")
	private String userId;

	@Column(name = "Password")
	private String password;

	@Column(name = "EmailId")
	private String emailId;

	@Column(name = "MobileNo")
	private String mobileNo;

	@Column(name = "FirstName")
	private String firstName;

	@Column(name = "LastName")
	private String lastName;

	@Column(name = "UserType")
	private String userType;

	@Column(name = "Edit")
	private boolean update;

	@Column(name = "Report")
	private boolean report;

	@Column(name = "Logs")
	private boolean logs;

	@Column(name = "Verify")
	private boolean verify;

	@Column(name = "Disable")
	private boolean disable;

	@Column(name = "OfficeLevel")
	private String officeLevel;

	@Lob
	private ArrayList<String> district;

	@Lob
	private ArrayList<String> subDistrict;

	@Column(name = "IncorrectData", nullable = false, columnDefinition = "bit default 0")
	private boolean incorrectData;

	// update by @Ankush
	@Column(name = "isvendor", nullable = false, columnDefinition = "bit default 0")
	private boolean isVendor;

	@Column(name = "vendorid")
	private String vendorId;

	@Column(name = "lotsNo")
	private ArrayList<String> lots;

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public boolean isUpdate() {
		return update;
	}

	public void setUpdate(boolean update) {
		this.update = update;
	}

	public boolean isReport() {
		return report;
	}

	public void setReport(boolean report) {
		this.report = report;
	}

	public boolean isLogs() {
		return logs;
	}

	public void setLogs(boolean logs) {
		this.logs = logs;
	}

	public boolean isVerify() {
		return verify;
	}

	public void setVerify(boolean verify) {
		this.verify = verify;
	}

	public boolean isDisable() {
		return disable;
	}

	public void setDisable(boolean disable) {
		this.disable = disable;
	}

	public String getOfficeLevel() {
		return officeLevel;
	}

	public void setOfficeLevel(String officeLevel) {
		this.officeLevel = officeLevel;
	}

	public ArrayList<String> getDistrict() {
		return district;
	}

	public void setDistrict(ArrayList<String> district) {
		this.district = district;
	}

	public ArrayList<String> getSubDistrict() {
		return subDistrict;
	}

	public void setSubDistrict(ArrayList<String> subDistrict) {
		this.subDistrict = subDistrict;
	}

	public boolean isIncorrectData() {
		return incorrectData;
	}

	public void setIncorrectData(boolean incorrectData) {
		this.incorrectData = incorrectData;
	}

	public String getVendorId() {
		return vendorId;
	}

	public void setVendorId(String vendorId) {
		this.vendorId = vendorId;
	}

	public ArrayList<String> getLots() {
		return lots;
	}

	public void setLots(ArrayList<String> lots) {
		this.lots = lots;
	}

	public boolean isIsVendor() {
		return isVendor;
	}

	public void setIsVendor(boolean isVendor) {
		this.isVendor = isVendor;
	}

	public boolean isVendor() {
		return isVendor;
	}

	public void setVendor(boolean isVendor) {
		this.isVendor = isVendor;
	}

}
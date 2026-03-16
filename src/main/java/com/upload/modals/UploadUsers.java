package com.upload.modals;

import java.io.Serializable;
import java.util.ArrayList;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/*
 *	@Author
 *	Preeti Rani
*/

@Entity
@Table(name = "UploadUsers")
public class UploadUsers implements Serializable{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "UserId")
	private String userId;

	@Column(name = "Password")
	private String password;

	@Column(name = "EmployeeId")
	private String employeeId;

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

	@Column(name = "Upload")
	private boolean upload;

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

	@Column(name = "RegisterFile")
	private boolean registerFile;

	@Column(name = "District")
	private ArrayList<String> district;

	@Column(name = "SubDistrict")
	private ArrayList<String> subDistrict;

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

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}

	public String getEmployeeId() {
		return employeeId;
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

	public void setUpload(boolean upload) {
		this.upload = upload;
	}

	public boolean getUpload() {
		return upload;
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

	public boolean isRegisterFile() {
		return registerFile;
	}

	public void setRegisterFile(boolean registerFile) {
		this.registerFile = registerFile;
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

}
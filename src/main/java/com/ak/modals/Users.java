package com.ak.modals;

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
@Table(name = "Users")
public class Users implements Serializable {

	private static final long serialVersionUID = -8536219342809065790L;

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

	@Column(name = "UserLocation")
	private String userLocation;

	@Column(name = "DepartmentSupervisor")
	private String departmentSupervisor;

	@Column(name = "Upload")
	private boolean upload;

	@Column(name = "View")
	private boolean view;

	@Column(name = "Download")
	private boolean download;

	@Column(name = "Print")
	private boolean print;

	@Column(name = "Edit")
	private boolean update;

	@Column(name = "Report")
	private boolean report;

	@Column(name = "Agenda")
	private boolean agenda;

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

	@Column(name = "Departments")
	private ArrayList<String> departments;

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

	public boolean getView() {
		return view;
	}

	public void setView(boolean view) {
		this.view = view;
	}

	public boolean getDownload() {
		return download;
	}

	public void setDownload(boolean download) {
		this.download = download;
	}

	public void setPrint(boolean print) {
		this.print = print;
	}

	public boolean getPrint() {
		return print;
	}

	public boolean getUpdate() {
		return update;
	}

	public void setUpdate(boolean update) {
		this.update = update;
	}

	public void setReport(boolean report) {
		this.report = report;
	}

	public boolean getReport() {
		return report;
	}

	public void setAgenda(boolean agenda) {
		this.agenda = agenda;
	}

	public boolean getAgenda() {
		return agenda;
	}

	public boolean getLogs() {
		return logs;
	}

	public void setLogs(boolean logs) {
		this.logs = logs;
	}

	public boolean getDisable() {
		return disable;
	}

	public void setDisable(boolean disable) {
		this.disable = disable;
	}

	public String getUserLocation() {
		return userLocation;
	}

	public void setUserLocation(String userLocation) {
		this.userLocation = userLocation;
	}

	public boolean getVerify() {
		return verify;
	}

	public void setVerify(boolean verify) {
		this.verify = verify;
	}

	public String getDepartmentSupervisor() {
		return departmentSupervisor;
	}

	public void setDepartmentSupervisor(String departmentSupervisor) {
		this.departmentSupervisor = departmentSupervisor;
	}

	public String getOfficeLevel() {
		return officeLevel;
	}

	public void setOfficeLevel(String officeLevel) {
		this.officeLevel = officeLevel;
	}

	public ArrayList<String> getDepartments() {
		return departments;
	}

	public void setDepartments(ArrayList<String> departments) {
		this.departments = departments;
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

	public boolean getRegisterFile() {
		return registerFile;
	}

	public void setRegisterFile(boolean registerFile) {
		this.registerFile = registerFile;
	}

}
package com.ak.beans;

import java.io.Serializable;

/*
 *	@Author
 *	Preeti Rani
*/

public class UserAuthority implements Serializable {

	private static final long serialVersionUID = -4349002393302396193L;
	private String userId, userType;
	private boolean  registerReturnForm, validationReportView,trackVerification, missingVolumeView, testingModule,
	allMissingPDF, csvUploadView, bulkUploadView, verifyUploadDateUser, notify,upload1;

	
	
	
	public boolean isTrackVerification() {
		return trackVerification;
	}

	public void setTrackVerification(boolean trackVerification) {
		this.trackVerification = trackVerification;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public boolean isRegisterReturnForm() {
		return registerReturnForm;
	}

	public void setRegisterReturnForm(boolean registerReturnForm) {
		this.registerReturnForm = registerReturnForm;
	}

	public boolean isValidationReportView() {
		return validationReportView;
	}

	public void setValidationReportView(boolean validationReportView) {
		this.validationReportView = validationReportView;
	}

	public boolean isMissingVolumeView() {
		return missingVolumeView;
	}

	public void setMissingVolumeView(boolean missingVolumeView) {
		this.missingVolumeView = missingVolumeView;
	}

	public boolean isTestingModule() {
		return testingModule;
	}

	public void setTestingModule(boolean testingModule) {
		this.testingModule = testingModule;
	}

	public boolean isMissingPDFView() {
		return allMissingPDF;
	}

	public void setMissingPDFView(boolean missingPDFView) {
		this.allMissingPDF = missingPDFView;
	}

	public boolean isCsvUploadView() {
		return csvUploadView;
	}

	public void setCsvUploadView(boolean csvUploadView) {
		this.csvUploadView = csvUploadView;
	}

	public boolean isBulkUploadView() {
		return bulkUploadView;
	}

	public void setBulkUploadView(boolean bulkUploadView) {
		this.bulkUploadView = bulkUploadView;
	}

	public boolean isVerifyUploadDateUser() {
		return verifyUploadDateUser;
	}

	public void setVerifyUploadDateUser(boolean verifyUploadDateUser) {
		this.verifyUploadDateUser = verifyUploadDateUser;
	}

	public boolean isNotify() {
		return notify;
	}

	public void setNotify(boolean notify) {
		this.notify = notify;
	}

	public boolean isAllMissingPDF() {
		return allMissingPDF;
	}

	public void setAllMissingPDF(boolean allMissingPDF) {
		this.allMissingPDF = allMissingPDF;
	}

	public boolean isUpload1() {
		return upload1;
	}

	public void setUpload1(boolean upload1) {
		this.upload1 = upload1;
	}
	
	

}

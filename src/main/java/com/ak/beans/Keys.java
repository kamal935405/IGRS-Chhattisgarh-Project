package com.ak.beans;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/*
 *	@Author
 *	:Preeti RAni
*/

@Component("keys")

public class Keys {
	@Value("#{'${departments}'.split(',')}")
	private String[] departments;

	/*----------------------------------------*/

	@Value("#{'${LogRegisterHeader}'.split(',')}")
	private String[] LogRegisterHeader;

	/*----------------------------------------*/

	@Value("#{'${DataEntryHeader}'.split(',')}")
	private String[] dataEntryHeader;

	@Value("#{'${ReturnFileHeader}'.split(',')}")
	private String[] ReturnFileHeader;

	@Value("#{'${BalodHeader}'.split(',')}")
	private String[] BalodHeader;

	@Value("${dataLocation}")
	private String dataLocation;

	@Value("${rejectFileLocation}")
	private String rejectFileLocation;

	@Value("${approveFileLocation}")
	private String approveFileLocation;

	@Value("${repository}")
	private String repository;

	@Value("${reportPath}")
	private String reportLocation;

	@Value("${agenda}")
	private String agendaLocation;

	/*-----------------Auto Upload Location-----------------------*/
	@Value("${csvLocation}")
	private String csvLocation;

	@Value("${pdfLocation}")
	private String pdfLocation;

	@Value("${districtName}")
	private String districtName;

	@Value("${subDistrictName}")
	private String subDistrictName;

	@Value("${errorFileLocation}")
	private String errorFileLocation;

	@Value("${errorFile}")
	private String errorFile;

	@Value("${registerFiles}")
	private String[] registerFiles;

	@Value("${tempData}")
	private String tempData;

	@Value("${qcUserRejectLocation}")
	private String qcUserRejectLocation;

	/*----------------------------------------*/
	/*-----------------Translation Google Key-----------------------*/
	@Value("${googleKey}")
	private String googleKey;

	@Value("${spring.datasource.driver-class-name}")
	private String databasedriver;

	@Value("${spring.datasource.url}")
	private String databaseurl;

	@Value("${spring.datasource.username}")
	private String databaseuser;

	@Value("${spring.datasource.password}")
	private String databasepassword;

	@Value("#{'${updateVolumeHeader}'.split(',')}")
	private String[] updateVolumeHeader;

	@Value("#{'${volumeCSVHeader}'.split(',')}")
	private String[] volumeCSVHeader;

	@Value("#{'${bulkUpdateHeader}'.split(',')}")
	private String[] bulkUpdateHeader;

	@Value("${StaticResourcePath}")
	private String staticResourcesLocation;

	@Value("${jsonFileLocation}")
	private String jsonFileLocation;
	
	@Value("${clientServerPath}")
	private String clientServerPath;
	@Value("#{'${scanningHeader}'.split(',')}")
	private String[] scanningHeader;
	
	@Value("${verifyUsersCSVHeader}")
	private String[] verifyUsersCSVHeader;
	
	

	public String[] getVerifyUsersCSVHeader() {
		return verifyUsersCSVHeader;
	}

	public void setVerifyUsersCSVHeader(String[] verifyUsersCSVHeader) {
		this.verifyUsersCSVHeader = verifyUsersCSVHeader;
	}

	public String getClientServerPath() {
		return clientServerPath;
	}

	public void setClientServerPath(String clientServerPath) {
		this.clientServerPath = clientServerPath;
	}

	public String getStaticResourcesLocation() {
		return staticResourcesLocation;
	}

	public void setStaticResourcesLocation(String staticResourcesLocation) {
		this.staticResourcesLocation = staticResourcesLocation;
	}

	public String[] getReturnFileHeader() {
		return ReturnFileHeader;
	}

	public void setReturnFileHeader(String[] returnFileHeader) {
		ReturnFileHeader = returnFileHeader;
	}

	public String getApproveFileLocation() {
		return approveFileLocation;
	}

	public void setApproveFileLocation(String approveFileLocation) {
		this.approveFileLocation = approveFileLocation;
	}

	public void setDepartments(String[] departments) {
		this.departments = departments;
	}

	public String[] getDepartments() {
		return departments;
	}

	public void setReportLocation(String reportLocation) {
		this.reportLocation = reportLocation;
	}

	public String getReportLocation() {
		return reportLocation;
	}

	public String getAgendaLocation() {
		return agendaLocation;
	}

	public void setAgendaLocation(String agendaLocation) {
		this.agendaLocation = agendaLocation;
	}

	public String[] getLogRegisterHeader() {
		return LogRegisterHeader;
	}

	public void setLogRegisterHeader(String[] logRegisterHeader) {
		LogRegisterHeader = logRegisterHeader;
	}

	public String getDataLocation() {
		return dataLocation;
	}

	public void setDataLocation(String dataLocation) {
		this.dataLocation = dataLocation;
	}

	public void setRepository(String repository) {
		this.repository = repository;
	}

	public String getRepository() {
		return repository;
	}

	public String getRejectFileLocation() {
		return rejectFileLocation;
	}

	public void setRejectFileLocation(String rejectFileLocation) {
		this.rejectFileLocation = rejectFileLocation;
	}

	public String[] getBalodHeader() {
		return BalodHeader;
	}

	public void setBalodHeader(String[] balodHeader) {
		BalodHeader = balodHeader;
	}

	public String getCsvLocation() {
		return csvLocation;
	}

	public void setCsvLocation(String csvLocation) {
		this.csvLocation = csvLocation;
	}

	public String getPdfLocation() {
		return pdfLocation;
	}

	public void setPdfLocation(String pdfLocation) {
		this.pdfLocation = pdfLocation;
	}

	public String getDistrictName() {
		return districtName;
	}

	public void setDistrictName(String districtName) {
		this.districtName = districtName;
	}

	public String getSubDistrictName() {
		return subDistrictName;
	}

	public void setSubDistrictName(String subDistrictName) {
		this.subDistrictName = subDistrictName;
	}

	public String getErrorFileLocation() {
		return errorFileLocation;
	}

	public void setErrorFileLocation(String errorFileLocation) {
		this.errorFileLocation = errorFileLocation;
	}

	public String getErrorFile() {
		return errorFile;
	}

	public void setErrorFile(String errorFile) {
		this.errorFile = errorFile;
	}

	public String[] getRegisterFiles() {
		return registerFiles;
	}

	public void setRegisterFiles(String[] registerFiles) {
		this.registerFiles = registerFiles;
	}

	public String getGoogleKey() {
		return googleKey;
	}

	public void setGoogleKey(String googleKey) {
		this.googleKey = googleKey;
	}

	public String getDatabasedriver() {
		return databasedriver;
	}

	public void setDatabasedriver(String databasedriver) {
		this.databasedriver = databasedriver;
	}

	public String getDatabaseurl() {
		return databaseurl;
	}

	public void setDatabaseurl(String databaseurl) {
		this.databaseurl = databaseurl;
	}

	public String getDatabaseuser() {
		return databaseuser;
	}

	public void setDatabaseuser(String databaseuser) {
		this.databaseuser = databaseuser;
	}

	public String getDatabasepassword() {
		return databasepassword;
	}

	public void setDatabasepassword(String databasepassword) {
		this.databasepassword = databasepassword;
	}

	public String getTempData() {
		return tempData;
	}

	public void setTempData(String tempData) {
		this.tempData = tempData;
	}

	public String[] getDataEntryHeader() {
		return dataEntryHeader;
	}

	public void setDataEntryHeader(String[] dataEntryHeader) {
		this.dataEntryHeader = dataEntryHeader;
	}

	public String getQcUserRejectLocation() {
		return qcUserRejectLocation;
	}

	public void setQcUserRejectLocation(String qcUserRejectLocation) {
		this.qcUserRejectLocation = qcUserRejectLocation;
	}

	public String[] getUpdateVolumeHeader() {
		return updateVolumeHeader;
	}

	public void setUpdateVolumeHeader(String[] updateVolumeHeader) {
		this.updateVolumeHeader = updateVolumeHeader;
	}

	public String[] getBulkUpdateHeader() {
		return bulkUpdateHeader;
	}

	public void setBulkUpdateHeader(String[] bulkUpdateHeader) {
		this.bulkUpdateHeader = bulkUpdateHeader;
	}

	public String[] getVolumeCSVHeader() {
		return volumeCSVHeader;
	}

	public void setVolumeCSVHeader(String[] volumeCSVHeader) {
		this.volumeCSVHeader = volumeCSVHeader;
	}

	public String getJsonFileLocation() {
		return jsonFileLocation;
	}

	public void setJsonFileLocation(String jsonFileLocation) {
		this.jsonFileLocation = jsonFileLocation;
	}

	public String[] getScanningHeader() {
		return scanningHeader;
	}

	public void setScanningHeader(String[] scanningHeader) {
		this.scanningHeader = scanningHeader;
	}

}
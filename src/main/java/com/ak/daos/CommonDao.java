package com.ak.daos;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.multipart.MultipartFile;

import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Logs;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Register;
import com.ak.modals.Sarguja;
import com.ak.modals.VolumeSequenceData;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUsers;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;

/*
 *	@Author
 *	Preeti Rani 
*/

public interface CommonDao {
	public ArrayList<String> getAllDepartments();

	public ArrayList<String> getAllDistricts();

	public ArrayList<String> getHelpWithUserId(String obj, String key, String value, String userId);

	public void insertLogs(String userId, String activity, HttpServletRequest request);

	public ArrayList<Logs> retrieveLogs(String userId);

	public List<Logs> retrieveLogsByDate(String userId, String subDistrict, String fromDate, String toDate);

	public List<Logs> retrieveLogsAsLimit(String userId, String subDistrict, Integer limit);

	public ArrayList<Logs> retrieveLogsByDoc(String district, String subDistrict, String fileNo);

	public boolean isExists(String column, String fileNo, String department);

	public String getLocation(String id, String department, String district, String param2);

	public ArrayList<String> getAllUsers();

	public ArrayList<String> getAllDistricts(String userId);

	public ArrayList<String> getAllSubDistrict();

	public ArrayList<String> getAllSubDistrictByUserId(String userId, String district);

	public ArrayList<String> getAllSubDistrictByDistrict(String userDis);

	public ArrayList<String> getSubDistrictByDistrictAndUserId(String userDis, String userId);

	public ArrayList<String> getAllUsersBySubDistrict(String subDistrict);

	public String getOfficeLevelByUserId(String user);

	public String getUserTypeByUserId(String user);

	public ArrayList<String> getAllUsersByDistrict(String district);

	public ArrayList<Register> retrieveFileSerachRecords(ArrayList<String> params);

	public void saveRegisterFile(Register register);

	public boolean isVolumnNumberExists(String volumeNumber, String district, String subDistrict);

	public ArrayList<Register> retrieveAllFileRecords(String district, String subDistrict);

	public List<Register> retrieveFileRecords(String district, String subDistrict);

	public ArrayList<Register> returnFileData(String volumnNo);

	public void insertOrUpdateRecord(Balod balod);

	public String getHelp(String help, String key, String value, String officeLevelByUserId);

	public BigDecimal getAllStatusFiles(String status);

	public BigDecimal getTotalUploadFilesByUid(String uId, String officeLevel);

	public BigDecimal getAllStatusFiles(String status, String uId, String officeLevel);

	public ArrayList<Register> returnFileDataBySno(String[] snos);

	public ArrayList<Register> returnFileDataByValidation(String district, String subDistrict);

	public String getHelpForAddUser(String help, String key, String value, String uId, String officeLevel);

	public ArrayList<Register> retrieveFileSerachRecords1(ArrayList<String> params);

	public String getLocation(int id, String district, String subdistrict, String param);

	public void insertOrUpdateRecord(BalodaBazar balodaBazar);

	public void insertOrUpdateRecord(Bastar copybean);

	public void insertOrUpdateRecord(Bemetara copybean);

	public void insertOrUpdateRecord(Bilaspur copybean);

	public void insertOrUpdateRecord(Dantewada copybean);

	public void insertOrUpdateRecord(Dhamtari copybean);

	public void insertOrUpdateRecord(Durg copybean);

	public void insertOrUpdateRecord(Gariyaband copybean);

	public void insertOrUpdateRecord(JanjgirChampa copybean);

	public void insertOrUpdateRecord(Jashpur copybean);

	public void insertOrUpdateRecord(Kanker copybean);

	public void insertOrUpdateRecord(Kawardha copybean);

	public void insertOrUpdateRecord(Korba copybean);

	public void insertOrUpdateRecord(Koriya copybean);

	public void insertOrUpdateRecord(Mahasamund copybean);

	public void insertOrUpdateRecord(Mungeli copybean);

	public void insertOrUpdateRecord(Raigarh copybean);

	public void insertOrUpdateRecord(Raipur copybean);

	public void insertOrUpdateRecord(Rajnandgaon copybean);

	public void insertOrUpdateRecord(Sarguja copybean);

	public BigDecimal getTotalUploadFilesByUser(String uId, String userType, String officeLevel);

	public BigDecimal getTotalUploadFilesByUser(String status, String uId, String userType, String officeLevel);

	public <S extends CommonModal> ArrayList<Map<String, String>> getAllFilesStatusOneByOneDistricts(String officeLevel,
			String userType, String uId);

	public ArrayList<DocumentUploaded> getUploadFileDataByFromDateAndToDate(String district, String subdDistrict,
			String fromDate, String toDate);

	public void saveRegisterFileAgain(Register register);

	public ArrayList<Register> returnFileDataByParam(ArrayList<String> params);

	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistricts(String officeLevel, String userType,
			String uId, boolean rights);

	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistrictsForUploadUser(String officeLevel,
			String userType, String uId, boolean rights);

	public ArrayList<Map<String, String>> getAllDistrictsWithInformation(String uId, String status, String district,
			String subDistrict, String userType, String officeLevel);

	// create by ankush
	String savePdfFileIntoDB(MultipartFile pdfFile, String fileName, String district, String subDistrict,
			Integer currentRequest);

	public String getTempLocation(String fileId, String column);

	public boolean isRecordExists(String district, String subDistrict, String fileId);
	// create by ankush 19-11-2021
	// api-->> dataEntry bulkupload

	boolean isFileExists(String district, String fileId, String fileId2);

	boolean isFileExistForDataEntry(String district, String subDistrict, String fileId);

	void saveDataForDataEntry(DataEntry dataEntry);

	public ArrayList<UploadUsers> getALLUploadUser();

	public int getUploadUserDisable(String user);

	public ArrayList<UploadUsers> getUploadUserDistrict(String district, String user);

	public List<Logs> generateLogsReportByUserId(String userId);

	public List<Logs> generateLogsReportByDocno(String userId, String docno);

	public void deleteFileByFileIdAndDistrict(String son, String district);

	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(String officeLevel,
			String userType, String uId);

	public String getVerifyUserHelp(String help, String key, String value, String uId);

	public List<UploadLog> generateLogsReportByUserIdForDataEntry(String userId);

	public List<VerifyLog> generateLogsReportByUserIdForTesting(String userId);

	public List<VerifyLog> generateLogsReportByDocNoForTesting(String userId, String docno);

	public List<UpdateTrackLogs> generateLogsReportByUserIdForTestingUpdate(String userId);

	public void deleteVolumeFromRegister(String sno);

	public CommonModal getSnoFromFileId(String fileId, String district, String subDistrict);

	// create by ankush on 28-01-2022
	ArrayList<Map<String, String>> getAllFilesOneByOneSubDistrictByUserId(String officeLevel, String userType,
			String uId, boolean rights);

	public List<Map<String, String>> getUserWorkReport(String district, String subDistrict, String userId);

	public List<Map<String, String>> getUserWorkReportWithDate(String district, String subDistrict, String date);

	public String getFileIdBySno(int parseInt, String subDistrict, String district);

	public List<Map<String, String>> getTotalWorkReport(String district, String subDistrict, String[] userId,
			String date);

	public List<Map<String, String>> getMonthlyWorkReport(String district, String subDistrict, String[] userId,
			String fromDate, String lastDayofMonth);

	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status);

	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict);

	public ArrayList<Map<String, String>> getAllRejectedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict);

	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByUser(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel);

	public ArrayList<Map<String, String>> getAllRejectedDistrictsWithInformationByUser(String uId, String status);

	public ArrayList<Map<String, String>> getAllDistrictsWithInformationByUser(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel);

	public int getUploadUserDiableDataEntry(String user);

	public int getUploadUserUnableDataEntry(String user);

	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneDistrictsForUploadUser(String officeLevel,
			String userType, String uId);

	public List<String> getLotsByDistrict(String district);

	public BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId);

	// create by ankush on 24-11-2022
	public String replacePdfIntoMainDB(MultipartFile pdfFile, String fileName, String district, String subDistrict)
			throws IOException;

	public List<CommonModal> getAllPendingFilesClient(String district, String subDistrict);

	long getTotalNeelQCCount(String district, String subDistrict);

	long getTotalIGRSQCCount(String district, String subDistrict);

	long getTotalUploadedInSubDistrict(String district, String subDistrict, boolean withDataEntry);

	public BigInteger getCountStatusFilesOfSubDistrict(String subDistrict, String string, String district,
			String string2, String string3);

	public List<String> getDateBaseOnDistrictandSubdistrictIfVolumeIsNotPresent(String district, String subDistrict);

	public List<VolumeSequenceData> getAllDataFromVolumeSequenceBasedOnDistrictAndSubDistrict(String district,
			String subDistrict);

	public List<CommonModal> getDataBasedOnYearDistrictAndSubDistrict(String district, String subDistrict, String to);

	public List<CommonModal> getDataBasedOnYearDistrictAndSubDistrict(String district, String subDistrict, String from,
			String to);

	public List<String> getUploadedVolumes(String district, String subDistrict);
	
	public boolean isVolumeExistsInVolumeSequence(String district,String subDistrict , String volumeNo);

	public List<Map<String, String>> getCountFileClientMonthWise(ArrayList<String> users, String subDistrict,
			String district, String firstDate, String secondDate,String totalApproveIGRS,String uid);

	public List<Map<String, String>> getCountFileClientForSrOnly(String uId, String subDistrict, String district,
			String firstDate, String secondDate);

	public ArrayList<Map<String, String>> getTotalUploadedFilesBetweenDates(String district, String subDistrict, String startDate,
			String currentDate);

	

	public List<Map<String, String>> getFileCountBetweenDates(String firstDate, String secondDate,
			ArrayList<String> allDistricts, ArrayList<String> allSubDistrict);

	public Double getApproveCountByDistrictSubDistrictAndDates(String firstDate, String secondDate, String district,
			String subDistrict);

	

	public ArrayList<Map<String, String>> getTotalUploadedFilesBetweenDates(String district, String startDate,
			String currentDate);

	public List<Map<String, String>> getFileCountBetweenDates(String firstDate, String secondDate,
			ArrayList<String> allDistricts, String uId);

	public ArrayList<Map<String, String>> getAllMissingPDFOneByOneSubDistricts(String officeLevel,
			List<String> district);

	

}

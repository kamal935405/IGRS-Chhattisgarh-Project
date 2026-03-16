package com.upload.service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.ak.beans.UserUploadBean;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUserDistrict;
import com.upload.modals.UploadUsers;

public interface DataUploadUserService {

	public List<UploadLog> retrieveLogsByDate(String user1, String fromDate, String toDate);

	public boolean isUploadUserIdExists(String userId);

	public void insertOrUpdateUser(UploadUsers uploadUser);

	public void insertOrUpdateUploadUserDistrict(UploadUserDistrict uploadUserDistrict);

	public void insertUploadLogs(String uId, String activity, String string2, String string3,
			HttpServletRequest request);

	public List<UploadLog> retrieveLogsByDoc(String district, String subDistrict, String fileNo);

	public List<String> getAllDistricts(String uId);

	public List<UploadLog> retrieveLogsAsLimit(String user1, int i);

	public String getUploadHelp(String help, String key, String value, String uId);

	public String authUploadUser(String userId, String password);

	public UserUploadBean getUploadUserBean(String userId);

	public UploadUserDistrict getAssignUserData(String uId);

	// create by ankush
	public ArrayList<Map<String, String>> getDataEntryDataForTable(String uId);

	public List<DataEntry> getUnAssignDataForTable(String uId);

	public String getLocation(int parseInt);

	public List<DataEntry> getDistrictByFileId(String userId);

	public boolean checkFileExistInMainTable(String district, String userId);

	public void deleteFile(String sno);

	public List<DataEntry> getDataEntryDatAssignUser(String district, String subDistrict, String assignUser);

	public Object getAllUploadedUserBySubDistrictsFromDataEntry(String subDistrict);

	public List<DataEntry> getUnAssignDataForTableBySubDistrict(String uId, String subDistrict);

	public BigInteger checkAssignUserFileRemaining(String assignUserId, String district, String subDistrict,
			String uId);

	public boolean assignFile(String fileId, String assignUserId, String subDistrict, String uId);

	public UploadUsers getUploadUserDetailsByUserID(String uId);

	public BigInteger assignDataBySelf(UploadUsers user);

	public List<DataEntry> getAllDataFromDataEntry();

	public void deleteDataAfterTimeOver(DataEntry dEntry);

	public void insertUploadLogsForDeleteFile(DataEntry dEntry);

	public void unAssignFile(String[] sno);

	boolean isFileExistForDataEntry(String district, String subDistrict, String fileId);

	public void saveDataForDataEntry(DataEntry dataEntry);

	public String getTempLocation(String oldFileName, String string);

	public List<UploadUsers> getUplodUserDistrict(String data, String userId);

	public List<UploadUsers> getALLUploadUser();

	public int getUploadUserDiable(String user);

	public List<Map<String, String>> getUserWorkReport(String district, String subDistrict, String userId);

	public List<Map<String, String>> getTotalWorkReport(String district, String subDistrict, String[] userId,
			String date);

	public List<Map<String, String>> getMonthlyWorkReport(String district, String subDistrict, String[] userId,
			String fromDate, String lastDayofMonth);

	public int getUploadUserDiableDataEntry(String user);

	public int getUploadUserUnableDataEntry(String user);

	public List<DataEntry> retrieveDataRecords(ArrayList<String> params, String userId);


	public String getLocationForDataEntryFile(String sno, String fileId);

	public List<DataEntry> getDataByFileId(String fileid);

	
}

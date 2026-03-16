package com.ak.daos;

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

public interface DataEntryDao {
	
	public void insertUploadLogs(String userId, String activity,String assignUser, String fileId, HttpServletRequest request) ;

	public ArrayList<String> getAllDistricts(String uId);

	public String getUploadHelp(String help, String key, String value, String uId);

	public List<UploadLog> retrieveLogsAsLimit(String user1, int i);

	public List<UploadLog> retrieveLogsByDate(String user1, String fromDate, String toDate);

	public boolean isUploadUserIdExists(String userrId);
	public void insertOrUpdateUser(UploadUsers uploadUser);
	public void insertOrUpdateUploadUserDistrict(UploadUserDistrict uploadUserDistrict);
	public String authUploadUser(String userId, String password);

	public ArrayList<UploadLog> retrieveLogsByDoc(String district, String subDistrict, String fileNo);

	public UserUploadBean getUploadUserBean(String userId);

//create by ankush
	ArrayList<Map<String, String>> getDataEntryDataForTable(String uId);

	void deleteDataAfterTimeOver(DataEntry dataEntry);

	// create by ankush 25-11-2021
	List<DataEntry> getAllDataFromDataEntry();

	void insertUploadLogsForDeleteFile(DataEntry dEntry);

	public List<DataEntry> getDistrictByFileId(String userId);

	public boolean checkFileExistInMainTable(String district, String userId);

	public int deleteFile(String sno);
	public ArrayList<DataEntry> getDataEntryDatAssignUser(String district, String subDistrict, String assignUser);

	public List<DataEntry> getUnAssignDataForTable(String uId);

	public List<DataEntry> getUnAssignDataForTableBySubDistrict(String uId, String subDistrict);

	public ArrayList<String> getAllUploadedUserBySubDistrictsFromDataEntry(String subDistrict);

	public BigInteger checkAssignUserFileRemaining(String assignUserId, String district, String subDistrict, String uId);

	public boolean assignFile(String fileId, String assignUserId, String subDistrict, String uId);

	public BigInteger assignDataBySelf(UploadUsers user);

	public UploadUsers getUploadUserDetailsByUserID(String uId);

	// create by ankush on 20-01-2022
	public String getLocation(int parseInt);
	void unAssignFile(String sno[]);

	public UploadUserDistrict getAssignUserData(String uId);
}

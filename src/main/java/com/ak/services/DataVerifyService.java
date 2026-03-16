package com.ak.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.ak.beans.UserVerifyBean;
import com.ak.modals.Balod;
import com.ak.modals.DocumentReject;
import com.upload.modals.UploadLog;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;

/*For Upload Data Form Module - 22-11-2021*/
public interface DataVerifyService {

	// this method update by ankush...
	public void insertVerifyLogs(String userId, String activity, String fileId, HttpServletRequest request);

	public ArrayList<String> getAllDistricts(String uId);

	public void insertOrUpdateUser(VerifyUsers qCUser);

	public String authQCUser(String userId, String password);

	public String getUploadHelp(String help, String key, String value, String uId);

	public UserVerifyBean getQCUserBean(String userId);

	List<Map<String, String>> getAllDataByDistrictAndsubDistrict(String district, String subDistrict, String status);

	public boolean isQCUserIdExists(String userId);

	public void insertOrUpdateQCUserDistrict(QCUserDistrict qCUserDistrict);

	public ArrayList<VerifyUsers> getAllVerifyUser();

	public ArrayList<Map<String, String>> getAllPendingDistrictsWithAssignUser(String district, String subDistrict,
			String userId);

//by ankush 08-12-2021
	List<Map<String, String>> getVerifyUserDetails(String district, String subDistrict, String userId);

	void deleteVerifyUser(String userId, String disable);

	/*
	 * 
	 * Author:- kamal date:-08/12/2021
	 */
	public ArrayList<VerifyLog> retrieveLogsByDocForQcUser(String district, String subDistrict, String fileNo);

	public List<UploadLog> retrieveLogsAsLimitForQC(String user1, int i);

	public List<UploadLog> retrieveLogsByDateForQcUser(String user1, String fromDate, String toDate);

	void dataVerifyRejectTrack(String[] columnName, String[] columnValue, String columnId,
			DocumentReject documentReject);

	List<String> getDataVerifyRejectTrackByDistrictAndSubDistrict(String district, String subDistrict,
			String fileId);

	String updateRejectTrack(Balod balod);

	public ArrayList<String> getSubDistrictOfVerifyUserByUId(String uId);

	// update by ankush on 15-12-2021
	void trackUpdateForVerifyUser(Balod balod, String uid);
	// update by ankush on 15-12-2021
	List<UpdateTrackLogs> retrieveUpdateLogsAsLimitForQC(String user1, int limit);
	// update by ankush on 15-12-2021
	List<UpdateTrackLogs> retrieveUpdateLogsByDateForQcUser(String user1, String fromDate, String toDate);
	// update by ankush on 15-12-2021
	List<UpdateTrackLogs> retrieveUpdateLogsByDocForQcUser(String district, String subDistrict, String fileNo);

	public Long verifyUserWorkPerDay(String district, String timeStamp, String subDistrict, String string);

	List<Map<String, String>> getAllDataByDistrictAndsubDistrictForReject(String district, String subDistrict,
			String string);
    public VerifyUsers verifyUserDetail(String sno); 
    
    public void deleteUserbyId( String userId);

	public void deleteUserFromQcUserDistrict(String uName);

	public void setIncorrectDataPermission(boolean incorrectData,String uName);

	public boolean checkIncorrectDataPermission(String uId);

	public String getVerifyUserHelp();

	public List<HashMap<String, String>> getVerifyUsersWorkReport(String[] verifyUserid, String month);

}

package com.verify.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Service;

import com.ak.modals.CommonModal;
import com.ak.modals.DocumentReject;
import com.verify.modals.DataVerifyRejectTrack;
import com.verify.modals.LotsAccessBean;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;

@Service
public interface DataVerifyUserService {

	public List<VerifyUsers> getAllVerifyUser();

	boolean isQCUserIdExists(String userId);

	public void insertOrUpdateUser(VerifyUsers qCUser);

	public void insertOrUpdateQCUserDistrict(QCUserDistrict qCUserDistrict);

	public void insertVerifyLogs(String userId, String activity, String fileId, HttpServletRequest request);

	public void deleteVerifyUser(String userId, boolean disable);

	/* ===================================================================== */
	public List<?> retrieveLogsAsLimitForQC(String user1, int i);

	public List<?> retrieveLogsByDateForQcUser(String user1, String fromDate, String toDate);

	public ArrayList<String> getAllDistricts(String uId);

	public void dataVerifyRejectTrack(String[] columnNames, String[] columnsValue, String columnId,
			DocumentReject documentReject);

	public List<?> retrieveUpdateLogsByDateForQcUser(String user1, String fromDate, String toDate);

	public List<Map<String, String>> getVerifyUserDetails(String district, String subDistrict, String assignId);

	public String getSubDistrictOfVerifyUserByUId(String uId);

	public boolean checkIncorrectDataPermission(String uId);

	public Long verifyUserWorkPerDay(String district, String timeStamp, String subDistrict, String uId);

	public VerifyUsers verifyUserDetail(int sno);

	public Object getQCUserBean(String userId);

	public String getUploadHelp(String help, String key, String value, String uId);

	public String authQCUser(String userId, String password);

	public List<UpdateTrackLogs> retrieveUpdateLogsByDocForQcUser(String district, String subDistrict, String fileNo);

	public List<?> retrieveUpdateLogsAsLimitForQC(String user1, int i);

	public void deleteUserbyId(String uName);

	public void setIncorrectDataPermission(boolean incorrectData, String userId);

	public ArrayList<VerifyLog> retrieveLogsByDocForQcUser(String district, String subDistrict, String fileNo);

	public void deleteUserFromQcUserDistrict(String uName);

	public void saveDataVerifyRejectTrack(DataVerifyRejectTrack data);

	<S extends CommonModal> void trackUpdateColumn(S entity, S oldEntity, String userId);

	public List<VerifyLog> generateLogsReportByUserIdForTesting(String userId);

	public List<UpdateTrackLogs> generateLogsReportByUserIdForTestingUpdate(String userId);

	List<DataVerifyRejectTrack> findRejectTrackByDistrictAndSubDistrictFileId(String district, String subDistrict,
			String fileId);

	void deleteRejectTrack(DataVerifyRejectTrack rejectTrack);

	public List<String> getUsersWhereVendorIdIsTrue(String subdistrict,String district);
	
	public List<LotsAccessBean> getLotsByDistrict(String district, String subDistrict);
	
	public String getHelpForVendor(String subDistrict,String Ditrict);
	
	public List<HashMap<String, String>>   getVendorUsersLogsByVendorId(String vendorId,String date,String subdistrict);
	
	public void downloadVendorReport(List<HashMap<String, String>> maplist,HttpServletResponse response) ;

	public List<VerifyLog> getTodayLoginTime();

	

	public String getVerifyUserHelp();

	public List<HashMap<String, String>> getVerifyUsersWorkReport(String[] verifyUserid, String date);

	public boolean checkVerifyUserExist(String verifyUser);

	public List<VerifyLog> getTodayLoginTime(List<String> asList);

	

}

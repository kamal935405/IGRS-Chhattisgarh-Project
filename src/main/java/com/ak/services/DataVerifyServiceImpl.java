package com.ak.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.ak.beans.UserVerifyBean;
import com.ak.daos.DataVerifyDao;
import com.ak.modals.Balod;
import com.ak.modals.DocumentReject;
import com.upload.modals.UploadLog;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;

@Service("dataVerifyService")
@EnableTransactionManagement
public class DataVerifyServiceImpl implements DataVerifyService {

	@Autowired
	private DataVerifyDao dataVerifyDao;
	

	@Override
	public void insertVerifyLogs(String userId, String activity, String fileId, HttpServletRequest request) {
		dataVerifyDao.insertVerifyLogs(userId, activity, fileId, request);
	}

	@Override
	public ArrayList<String> getAllDistricts(String uId) {
		return dataVerifyDao.getAllDistricts(uId);
	}

	@Override
	public String getUploadHelp(String help, String key, String value, String uId) {
		return dataVerifyDao.getUploadHelp(help, key, value, uId);
	}


	@Override
	public boolean isQCUserIdExists(String userrId) {
		return dataVerifyDao.isQCUserIdExists(userrId);

	}

	@Override
	public void insertOrUpdateUser(VerifyUsers qCUsers) {
		dataVerifyDao.insertOrUpdateUser(qCUsers);

	}

	@Override
	public String authQCUser(String userId, String password) {
		return dataVerifyDao.authQCUser(userId, password);
	}

	@Override
	public UserVerifyBean getQCUserBean(String userId) {
		return dataVerifyDao.getQCUserBean(userId);
	}

	public List<Map<String, String>> getAllDataByDistrictAndsubDistrict(String district, String subDistrict,
			String status) {
		return dataVerifyDao.getAllDataByDistrictAndsubDistrict(district, subDistrict, status);
	}

	@Override
	public void insertOrUpdateQCUserDistrict(QCUserDistrict qCUserDistrict) {
		dataVerifyDao.insertOrUpdateQCUserDistrict(qCUserDistrict);
	}

	@Override
	public ArrayList<VerifyUsers> getAllVerifyUser() {
		return dataVerifyDao.getAllVerifyUser();
	}

	@Override
	public ArrayList<Map<String, String>> getAllPendingDistrictsWithAssignUser(String district, String subDistrict,
			String userId) {
		return dataVerifyDao.getAllPendingDistrictsWithAssignUser(district, subDistrict, userId);
	}

	@Override
	public List<Map<String, String>> getVerifyUserDetails(String district, String subDistrict, String userId) {

		return dataVerifyDao.getVerifyUserDetails(district, subDistrict, userId);
	}

	/*
	 * Author:- kamal date:-08/12/2021
	 */
	@Override
	public List<UploadLog> retrieveLogsAsLimitForQC(String user1, int i) {
		return dataVerifyDao.retrieveLogsAsLimitForQC(user1, i);
	}

	/*
	 * Author:- kamal date:-08/12/2021
	 */
	@Override
	public List<UploadLog> retrieveLogsByDateForQcUser(String user1, String fromDate, String toDate) {
		return dataVerifyDao.retrieveLogsByDateForQcUser(user1, fromDate, toDate);
	}

	/*
	 * Author:- kamal date:-08/12/2021
	 */

	@Override
	public ArrayList<VerifyLog> retrieveLogsByDocForQcUser(String district, String subDistrict, String fileNo) {
		return dataVerifyDao.retrieveLogsByDocForQcUser(district, subDistrict, fileNo);

	}

	@Override
	public void deleteVerifyUser(String userId, String disable) {
		dataVerifyDao.deleteVerifyUser(userId, disable);

	}

	@Override
	public void dataVerifyRejectTrack(String[] columnName, String[] columnValue, String columnId,
			DocumentReject documentReject) {
		dataVerifyDao.dataVerifyRejectTrack(columnName, columnValue, columnId, documentReject);
	}

	@Override
	public List<String> getDataVerifyRejectTrackByDistrictAndSubDistrict(String district, String subDistrict,
			String fileId) {
		return dataVerifyDao.getDataVerifyRejectTrackByDistrictAndSubDistrict(district, subDistrict, fileId);
	}

	@Override
	public String updateRejectTrack(Balod balod) {
		return dataVerifyDao.updateRejectTrack(balod);
	}

	@Override
	public ArrayList<String> getSubDistrictOfVerifyUserByUId(String uId) {
		return dataVerifyDao.getSubDistrictOfVerifyUserByUId(uId);
	}

	@Override
	public void trackUpdateForVerifyUser(Balod balod, String uid) {
		dataVerifyDao.trackUpdateForVerifyUser(balod, uid);

	}

	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsAsLimitForQC(String user1, int limit) {

		return dataVerifyDao.retrieveUpdateLogsAsLimitForQC(user1, limit);
	}

	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsByDateForQcUser(String user1, String fromDate, String toDate) {
		return dataVerifyDao.retrieveUpdateLogsByDateForQcUser(user1, fromDate, toDate);
	}

	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsByDocForQcUser(String district, String subDistrict, String fileNo) {
		return dataVerifyDao.retrieveUpdateLogsByDocForQcUser(district, subDistrict, fileNo);
	}

	@Override
	public Long verifyUserWorkPerDay(String district, String timeStamp, String subDistrict, String userId) {
		return dataVerifyDao.verifyUserWorkPerDay(district,timeStamp,subDistrict, userId);
	}

	@Override
	public List<Map<String, String>> getAllDataByDistrictAndsubDistrictForReject(String district, String subDistrict,
			String reject) {
		return dataVerifyDao.getAllDataByDistrictAndsubDistrictForReject(district,subDistrict,reject);
	}
	
	@Override
	public VerifyUsers verifyUserDetail(String sno){
		return dataVerifyDao.verifyUserDetail(sno);	
	}
	
	@Override
	public void deleteUserbyId( String userId) {
	 dataVerifyDao.deleteUserbyIdForQc(userId);	
	}

	@Override
	public void deleteUserFromQcUserDistrict(String uName) {
		dataVerifyDao.deleteUserFromQcUserDistrict(uName);
		
	}

	@Override
	public void setIncorrectDataPermission(boolean setIncorrectDataPermission,String uName) {
		
		dataVerifyDao.setIncorrectDataPermission(setIncorrectDataPermission,uName);
	}

	@Override
	public boolean checkIncorrectDataPermission(String uId) {
		return dataVerifyDao.checkIncorrectDataPermission(uId);
	}

	@Override
	public String getVerifyUserHelp() {
		return dataVerifyDao.getVerifyUserHelp();
	}

	@Override
	public List<HashMap<String, String>> getVerifyUsersWorkReport(String[] verifyUserid, String month) {
		 return dataVerifyDao.getVerifyUsersWorkReport(verifyUserid,month);
		
	}
}
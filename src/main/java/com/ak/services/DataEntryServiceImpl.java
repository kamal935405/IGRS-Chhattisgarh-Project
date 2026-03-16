package com.ak.services;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.beans.UserUploadBean;
import com.ak.daos.DataEntryDao;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUserDistrict;
import com.upload.modals.UploadUsers;

@Service("dataEntryService")
@Transactional
public class DataEntryServiceImpl implements DataEntryService {
	
	@Autowired
	private DataEntryDao dataEntryDao;

	@Override
	public void insertUploadLogs(String userId, String activity,String assignUser,String fileId, HttpServletRequest request) {
		dataEntryDao.insertUploadLogs(userId, activity,assignUser,fileId, request);
	}


	@Override
	public ArrayList<String> getAllDistricts(String uId) {
		return dataEntryDao.getAllDistricts(uId);
	}


	@Override
	public String getUploadHelp(String help, String key, String value, String uId) {
		return dataEntryDao.getUploadHelp(help,key,value,uId);
	}


	@Override
	public List<UploadLog> retrieveLogsAsLimit(String user1, int i) {
		return dataEntryDao.retrieveLogsAsLimit(user1,i);
	}


	@Override
	public List<UploadLog> retrieveLogsByDate(String user1, String fromDate, String toDate) {
		return dataEntryDao.retrieveLogsByDate(user1,fromDate,toDate);
	}


	@Override
	public ArrayList<UploadLog> retrieveLogsByDoc(String district, String subDistrict, String fileNo) {
		return dataEntryDao.retrieveLogsByDoc(district,subDistrict,fileNo);
	}
	@Override
	public boolean isUploadUserIdExists(String userrId) {
	return	dataEntryDao.isUploadUserIdExists(userrId);
		
	}
	
	@Override
	public void insertOrUpdateUser(UploadUsers uploadUser) {
		dataEntryDao.insertOrUpdateUser(uploadUser);
		
	}
	
	@Override
	public void insertOrUpdateUploadUserDistrict(UploadUserDistrict uploadUserDistrict) {
		dataEntryDao.insertOrUpdateUploadUserDistrict(uploadUserDistrict);
		
	}
	
	@Override
	public String authUploadUser(String userId, String password) {
		return dataEntryDao.authUploadUser(userId,password);
	}


	@Override
	public UserUploadBean getUploadUserBean(String userId) {
		return dataEntryDao.getUploadUserBean(userId);
	}

	@Override
	public ArrayList<Map<String, String>> getDataEntryDataForTable(String uId) {
		return dataEntryDao.getDataEntryDataForTable(uId);
	}

	@Override
	public void deleteDataAfterTimeOver(DataEntry dataEntry) {
		dataEntryDao.deleteDataAfterTimeOver(dataEntry);
	}

	@Override
	public List<DataEntry> getAllDataFromDataEntry() {
		return dataEntryDao.getAllDataFromDataEntry();
	}

	@Override
	public void insertUploadLogsForDeleteFile(DataEntry dEntry) {
		dataEntryDao.insertUploadLogsForDeleteFile(dEntry);

	}


	@Override
	public List<DataEntry> getDistrictByFileId(String userId) {
		return dataEntryDao.getDistrictByFileId(userId);
		
	}


	@Override
	public boolean checkFileExistInMainTable(String district, String userId) {
		 return dataEntryDao.checkFileExistInMainTable(district,userId);
	}


	@Override
	public int deleteFile(String sno) {
	    return dataEntryDao.deleteFile(sno);
		
	}

	@Override
	public ArrayList<DataEntry> getDataEntryDatAssignUser(String district, String subDistrict,
			String assignUser) {
	return	dataEntryDao.getDataEntryDatAssignUser(district,subDistrict,assignUser);
	}


	@Override
	public List<DataEntry> getUnAssignDataForTable(String uId) {
		return dataEntryDao.getUnAssignDataForTable(uId);
	}


	@Override
	public List<DataEntry> getUnAssignDataForTableBySubDistrict(String uId,String subDistrict) {
		return dataEntryDao.getUnAssignDataForTableBySubDistrict(uId,subDistrict);
	}


	@Override
	public ArrayList<String> getAllUploadedUserBySubDistrictsFromDataEntry(String subDistrict) {
		return dataEntryDao.getAllUploadedUserBySubDistrictsFromDataEntry(subDistrict);
	}


	@Override
	public BigInteger checkAssignUserFileRemaining(String assignUserId, String district, String subDistrict, String uId) {
		return dataEntryDao.checkAssignUserFileRemaining(assignUserId,district,subDistrict,uId);
	}


	@Override
	public boolean assignFile(String fileId, String assignUserId, String subDistrict,String uId) {
		return dataEntryDao.assignFile(fileId,assignUserId,subDistrict,uId);
	}


	@Override
	public BigInteger assignDataBySelf(UploadUsers user) {
		return dataEntryDao.assignDataBySelf(user);
	}


	@Override
	public UploadUsers getUploadUserDetailsByUserID(String uId) {
		return dataEntryDao.getUploadUserDetailsByUserID(uId);
	}

	@Override
	public String getLocation(int parseInt)
	{
		return dataEntryDao.getLocation(parseInt) ;
	}

	@Override
	public void unAssignFile(String[] sno) {
		dataEntryDao.unAssignFile(sno);
	}


	@Override
	public UploadUserDistrict getAssignUserData(String uId) {
		return dataEntryDao.getAssignUserData(uId);
	}
}
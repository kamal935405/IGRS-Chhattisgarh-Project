package com.ak.services;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.DaycareDao;
import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.utils.Utils;
import com.upload.modals.DataEntry;

@Service("DaycareService")
@Transactional
public class DaycareServiceImp implements DaycareService {


	@Autowired
	private DaycareDao daycareDao;
	
	@Autowired
	private Utils utils;
	

	@Override
	public void insertOrUpdateDocumentApprovedRecord(DocumentApproved DocumentApproved) {
		daycareDao.insertOrUpdateDocumentApprovedRecord(DocumentApproved);
	}

	@Override
	public String getUserDetailsByUID(String uId) {
		return daycareDao.getUserDetailsByUID(uId);
	}

	@Override
	public DocumentReject getRecordRBySno(String fileNo) {
		return daycareDao.getRecordRBySno(fileNo);
	}


	@Override
	public void updateFileLocation(String fileNum, String path) {
		/* daycareDao.updateFileLocation(fileNum, path); */
	}

	@Override
	public void setVerifiedBy(String VerifiedBy, String fileNum, String userId) {
		daycareDao.setVerifiedBy(VerifiedBy, fileNum, userId);
	}
	

	@Override
	public
	 ArrayList<DataEntry> retrieveDataRecords(DataEntry data, String userId){
		// TODO Auto-generated method stub
		return daycareDao.retrieveDataRecords(utils.generateParams(data), userId);
	}

	@Override
	public ArrayList<DataEntry> retrieveDataRecordsByUID(DataEntry data, String uId) {
		return daycareDao.retrieveDataRecordsByUID(utils.generateParams(data), uId);
	}

}

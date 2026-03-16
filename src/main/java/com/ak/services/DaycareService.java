package com.ak.services;

import java.util.ArrayList;

import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.upload.modals.DataEntry;

public interface DaycareService {

	public void insertOrUpdateDocumentApprovedRecord(DocumentApproved DocumentApproved);

	public String getUserDetailsByUID(String uId);

	public DocumentReject getRecordRBySno(String sno);

	public void updateFileLocation(String fileNum, String path);

	public void setVerifiedBy(String VerifiedBy, String fileNum, String userId);

 	ArrayList<DataEntry> retrieveDataRecords(DataEntry data,String userId);
 	
	public ArrayList<DataEntry> retrieveDataRecordsByUID(DataEntry data, String uId);


}

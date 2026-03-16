package com.ak.daos;

import java.util.ArrayList;

import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.upload.modals.DataEntry;

public interface DaycareDao {

	public void insertOrUpdateDocumentRejectRecord(DocumentReject documentReject);

	public DocumentReject getRecordRBySno(String fileNo);
	
	public String getUserDetailsByUID(String uId);

	public void insertOrUpdateDocumentApprovedRecord(DocumentApproved documentApproved);

	public void setVerifiedBy(String VerifiedBy, String fileNum, String userId); 

	public ArrayList<DataEntry> retrieveDataRecords(ArrayList<String> params, String userId);

	public ArrayList<DataEntry> retrieveDataRecordsByUID(ArrayList<String> generateParams, String uId);

	public void setVerified(String fileNum, String ch, String subdistrict, String path, String district, String date, String path2, String comments, String reason);

	public void setVerifiedByIncorrectDataEntry(String fileNum, String type, String uId, String district, String date);

}

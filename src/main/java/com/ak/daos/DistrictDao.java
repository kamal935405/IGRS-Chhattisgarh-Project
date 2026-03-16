package com.ak.daos;

import java.util.ArrayList;
import java.util.List;

import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Register;
import com.ak.modals.Sarguja;
import com.ak.modals.VolumeSequenceData;

public interface DistrictDao {

	public boolean isFileIdExists(String column, String fileId, String district, String subDistrict);

	public void insertOrUpdateBalodRecord(Balod balod);

	public String getFileLocationByFileNo(String fileNo, String subdistrict, String district);

	public ArrayList<Balod> retrieveRecords(ArrayList<String> params, String subDistrict, String Status);

	/*
	 * ======================= All Distict Records=================================
	 */

	public ArrayList<Balod> retrieveBalodRecords(ArrayList<String> params, String districtName);

	public ArrayList<Balod> retrieveBalodRecords(String[] snos);

	public ArrayList<Balod> retrieveBalodRecords(String sno, String district, String subDistrict);

	/*
	 * ======================= All Update Records=================================
	 */

	public String getLocation(String autoFileNo, String ditrict, String type);

	public void updateFileLocation(DocumentReject documentReject, String path);

	public void updateFileLocation(DocumentApproved documentApproved, String path);

	public Balod getFileLocationBySno(int sno);

	public void insertOrUpdateBalodRecord(BalodaBazar copybean);

	public void insertOrUpdateBalodRecord(Bastar copybean);

	public void insertOrUpdateBalodRecord(Bemetara copybean);

	public void insertOrUpdateBalodRecord(Bilaspur copybean);

	public void insertOrUpdateBalodRecord(Dantewada copybean);

	public void insertOrUpdateBalodRecord(Dhamtari copybean);

	public void insertOrUpdateBalodRecord(Durg copybean);

	public void insertOrUpdateBalodRecord(Gariyaband copybean);

	public void insertOrUpdateBalodRecord(JanjgirChampa copybean);

	public void insertOrUpdateBalodRecord(Jashpur copybean);

	public void insertOrUpdateBalodRecord(Kanker copybean);

	public void insertOrUpdateBalodRecord(Kawardha copybean);

	public void insertOrUpdateBalodRecord(Korba copybean);

	public void insertOrUpdateBalodRecord(Koriya copybean);

	public void insertOrUpdateBalodRecord(Mahasamund copybean);

	public void insertOrUpdateBalodRecord(Mungeli copybean);

	public void insertOrUpdateBalodRecord(Raigarh copybean);

	public void insertOrUpdateBalodRecord(Raipur copybean);

	public void insertOrUpdateBalodRecord(Rajnandgaon copybean);

	public void insertOrUpdateBalodRecord(Sarguja copybean);

	public ArrayList<Raigarh> retrieveRaigarhRecords(String sno, String district, String subDistrict);

	public ArrayList<BalodaBazar> retrieveBalodaBazarRecords(String sno, String district, String subDistrict);

	public ArrayList<Bastar> retrieveBastarRecords(String sno, String district, String subDistrict);

	public ArrayList<Bemetara> retrieveBemetaraRecords(String sno, String district, String subDistrict);

	public ArrayList<Bilaspur> retrieveBilaspurRecords(String sno, String district, String subDistrict);

	public ArrayList<Dantewada> retrieveDantewadaRecords(String sno, String district, String subDistrict);

	public ArrayList<Dhamtari> retrieveDhamtariRecords(String sno, String district, String subDistrict);

	public ArrayList<Durg> retrieveDurgRecords(String sno, String district, String subDistrict);

	public ArrayList<Gariyaband> retrieveGariyabandRecords(String sno, String district, String subDistrict);

	public ArrayList<JanjgirChampa> retrieveJanjgirChampaRecords(String sno, String district, String subDistrict);

	public ArrayList<Jashpur> retrieveJashpurRecords(String sno, String district, String subDistrict);

	public ArrayList<Kanker> retrieveKankerRecords(String sno, String district, String subDistrict);

	public ArrayList<Kawardha> retrieveKawardhaRecords(String sno, String district, String subDistrict);

	public ArrayList<Korba> retrieveKorbaRecords(String sno, String district, String subDistrict);

	public ArrayList<Koriya> retrieveKoriyaRecords(String sno, String district, String subDistrict);

	public ArrayList<Mahasamund> retrieveMahasamundRecords(String sno, String district, String subDistrict);

	public ArrayList<Mungeli> retrieveMungeliRecords(String sno, String district, String subDistrict);

	public ArrayList<Raipur> retrieveRaipurRecords(String sno, String district, String subDistrict);

	public ArrayList<Rajnandgaon> retrieveRajnandgaonRecords(String sno, String district, String subDistrict);

	public ArrayList<Sarguja> retrieveSargujaRecords(String sno, String district, String subDistrict);

	public Sarguja getFileLocationBySnoOfSarguja(int sno);

	public Rajnandgaon getFileLocationBySnoOfRajnandgaon(int sno);

	public Raipur getFileLocationBySnoOfRaipur(int sno);

	public Raigarh getFileLocationBySnoOfRaigarh(int sno);

	public Mungeli getFileLocationBySnoOfMungeli(int sno);

	public Mahasamund getFileLocationBySnoOfMahasamund(int sno);

	public Koriya getFileLocationBySnoOfKoriya(int sno);

	public Korba getFileLocationBySnoOfKorba(int sno);

	public Kawardha getFileLocationBySnoOfKawardha(int sno);

	public Kanker getFileLocationBySnoOfKanker(int sno);

	public Bemetara getFileLocationBySnoOfBemetara(int sno);

	public Jashpur getFileLocationBySnoOfJashpur(int sno);

	public Bilaspur getFileLocationBySnoOfBilaspur(int sno);

	public Dhamtari getFileLocationBySnoOfDhamtari(int sno);

	public Dantewada getFileLocationBySnoOfDantewada(int sno);

	public Durg getFileLocationBySnoOfDurg(int sno);

	public Gariyaband getFileLocationBySnoOfGariyaband(int sno);

	public Bastar getFileLocationBySnoOfBastar(int sno);

	public BalodaBazar getFileLocationBySnoOfBalodaBazar(int sno);

	public JanjgirChampa getFileLocationBySnoOfJanjgirChampa(int sno);

	public ArrayList<BalodaBazar> retrieveBalodaBazarRecords(String[] snos);

	public ArrayList<Bastar> retrieveBastarRecords(String[] snos);

	public ArrayList<Bemetara> retrieveBemetaraRecords(String[] snos);

	public ArrayList<Bilaspur> retrieveBilaspurRecords(String[] snos);

	public ArrayList<Dantewada> retrieveDantewadaRecords(String[] snos);

	public ArrayList<Dhamtari> retrieveDhamtariRecords(String[] snos);

	public ArrayList<Durg> retrieveDurgRecords(String[] snos);

	public ArrayList<Gariyaband> retrieveGariyabandRecords(String[] snos);

	public ArrayList<JanjgirChampa> retrieveJanjgirChampaRecords(String[] snos);

	public ArrayList<Jashpur> retrieveJashpurRecords(String[] snos);

	public ArrayList<Kanker> retrieveKankerRecords(String[] snos);

	public ArrayList<Kawardha> retrieveKawardhaRecords(String[] snos);

	public ArrayList<Korba> retrieveKorbaRecords(String[] snos);

	public ArrayList<Koriya> retrieveKoriyaRecords(String[] snos);

	public ArrayList<Mahasamund> retrieveMahasamundRecords(String[] snos);

	public ArrayList<Mungeli> retrieveMungeliRecords(String[] snos);

	public ArrayList<Raigarh> retrieveRaigarhRecords(String[] snos);

	public ArrayList<Rajnandgaon> retrieveRajnandgaonRecords(String[] snos);

	public ArrayList<Sarguja> retrieveSargujaRecords(String[] snos);

	public ArrayList<Raipur> retrieveRaipurRecords(String[] snos);

	public void insertOrUpdateDocumentUploadedRecord(DocumentUploaded documentUploaded);

	public ArrayList<DocumentUploaded> retrieveUploadedRecords(String[] snos);

	public ArrayList<Register> retrieveReturnFormData(String[] snos);

	public boolean isAlreadyReturnFile(String volumeNumber, String District, String subDistrict, String column);

	public void updateReturnFileDetail(String[] data);

	public boolean isValidDistrictSubDistrictVolumeNo(String[] data);

	public void updateTotalPage(String district, String subDistrict, String autoFileNo, int count);

	public void deleteDataEntryByFileId(String fileId, String district, String subDistrict);

	public String getLocationForDataEntryFile(String sno, String fileId);

	// update by ankush for generate Report
	public ArrayList<CommonModal> retrieveDistrictRecords(ArrayList<String> params, String subDistrict, String status,
			String district, String uId, boolean isLimit,String statusChange );
	
	public ArrayList<CommonModal> retrieveRecords(String sno, String district, String subDistrict);
	
	public Register retrieveRegisterRecords(String sno);

	public ArrayList<CommonModal> retrieveDistrictRecords(String district, String subDistrict, String fileId);

public VolumeSequenceData retrieveVolumeSequenceDataRecords(String snos);

	public List<String> retrieveverifiedUserByDistrictAndSubDistrict(String district, String subDistrict);

	public void bulkUpdateStatus(String checkedValue, String district, String subDistrict, String statusChange);

	

	public int TotalBulkApproveFile(String district, String subDistrict, List<String> fileIdList, String date,
			String uId);

	public List<CommonModal> getFileByVolumeNo(String volumeNo, String district, String subDistrict, String status);

	public List<CommonModal> getFileByVolumeNoWithoutStatus(String volumeNo, String district, String subDistrict);

	public List<CommonModal> getFileByVolumeNos(String district, String subDistrict, List<String> volumeNo);

	public List<CommonModal> getAllDataByDistrictAndSubDistrict(String district, String subDistrict);

	public List<CommonModal> getFileByVolumeNoWithStausA(String volumeNo, String district, String subDistrict);

	public List<CommonModal> getFileByVolumeNoWithStaus(String district, String subDistrict, List<String> data,
			String status);

	

}

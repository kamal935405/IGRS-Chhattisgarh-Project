package com.ak.services;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.DaycareDao;
import com.ak.daos.DistrictDao;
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

@Service("DistrictService")
@Transactional
public class DistrictServiceImp implements DistrictService {

	@Autowired
	private DaycareDao daycareDao;
	
	@Autowired
	private DistrictDao districtDao;

	@Override
	public boolean isFileIdExists(String fileId,String district, String subDistrict) {
		String column = "fileId";
		return districtDao.isFileIdExists(column, fileId, district,subDistrict);
	}

	@Override
	public void insertOrUpdateBalodRecord(Balod balod) {
		districtDao.insertOrUpdateBalodRecord(balod);
	}


	@Override
	public void insertOrUpdateDocumentRejectRecord(DocumentReject documentReject) {
		daycareDao.insertOrUpdateDocumentRejectRecord(documentReject);
	}
	
	@Override
	public ArrayList<Balod> retrieveRecords(ArrayList<String> params, String subDistrict, String status) {
		return districtDao.retrieveRecords(params, subDistrict, status);
	}

	@Override
	public void insertOrUpdateDocumentApprovedRecord(DocumentApproved DocumentApproved) {
		daycareDao.insertOrUpdateDocumentApprovedRecord(DocumentApproved);
	}

	@Override
	public String getFileLocationByFileNo(String fileNo,String subdistrict,String district) {
		return districtDao.getFileLocationByFileNo(fileNo,subdistrict,district);
	}

	@Override
	public ArrayList<Balod> retrieveBalodRecords(ArrayList<String> params, String districtName) {
		return districtDao.retrieveBalodRecords(params, districtName);
	}

	@Override
	public String getLocation(String autoFileNo, String ditrict, String type) {
		return districtDao.getLocation(autoFileNo,ditrict,type);
	}

	@Override
	public void updateFileLocation(DocumentReject documentReject, String path) {
		districtDao.updateFileLocation(documentReject,path);
	}

	@Override
	public void updateFileLocation(DocumentApproved documentApproved, String path) {
		districtDao.updateFileLocation(documentApproved,path);
	}

	@Override
	public ArrayList<Balod> retrieveBalodRecords(String[] snos) {
		return districtDao.retrieveBalodRecords(snos);
	}

	@Override
	public ArrayList<Balod> retrieveBalodRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveBalodRecords(sno,district, subDistrict);
	}

	@Override
	public Balod getFileLocationBySno(int sno) {
		return districtDao.getFileLocationBySno(sno);
	}

	@Override
	public void insertOrUpdateBalodRecord(BalodaBazar copybean) {
		districtDao.insertOrUpdateBalodRecord(copybean);
	}

	@Override
	public void insertOrUpdateBalodRecord(Bastar copybean) {
		districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Bemetara copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Bilaspur copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Dantewada copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Dhamtari copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Durg copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Gariyaband copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(JanjgirChampa copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Jashpur copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Kanker copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Kawardha copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Korba copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Koriya copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Mahasamund copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Mungeli copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Raigarh copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Raipur copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Rajnandgaon copybean) {
	districtDao.insertOrUpdateBalodRecord(copybean);
		
	}

	@Override
	public void insertOrUpdateBalodRecord(Sarguja copybean) {
		districtDao.insertOrUpdateBalodRecord(copybean);

	}

	@Override
	public ArrayList<Raigarh> retrieveRaigarhRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveRaigarhRecords(sno,district,subDistrict);
	}

	@Override
	public ArrayList<BalodaBazar> retrieveBalodaBazarRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveBalodaBazarRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Bastar> retrieveBastarRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveBastarRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Bemetara> retrieveBemetaraRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveBemetaraRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Bilaspur> retrieveBilaspurRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveBilaspurRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Dantewada> retrieveDantewadaRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveDantewadaRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Dhamtari> retrieveDhamtariRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveDhamtariRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Durg> retrieveDurgRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveDurgRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Gariyaband> retrieveGariyabandRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveGariyabandRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<JanjgirChampa> retrieveJanjgirChampaRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveJanjgirChampaRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Jashpur> retrieveJashpurRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveJashpurRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Kanker> retrieveKankerRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveKankerRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Kawardha> retrieveKawardhaRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveKawardhaRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Korba> retrieveKorbaRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveKorbaRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Koriya> retrieveKoriyaRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveKoriyaRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Mahasamund> retrieveMahasamundRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveMahasamundRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Mungeli> retrieveMungeliRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveMungeliRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Raipur> retrieveRaipurRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveRaipurRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Rajnandgaon> retrieveRajnandgaonRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveRajnandgaonRecords(sno,district, subDistrict);
	}

	@Override
	public ArrayList<Sarguja> retrieveSargujaRecords(String sno, String district, String subDistrict) {
		return districtDao.retrieveSargujaRecords(sno,district, subDistrict);
	}

	@Override
	public BalodaBazar getFileLocationBySnoOfBalodaBazar(int sno) {
		return districtDao.getFileLocationBySnoOfBalodaBazar(sno);
	}

	@Override
	public Bastar getFileLocationBySnoOfBastar(int sno) {
		return districtDao.getFileLocationBySnoOfBastar(sno);
	}

	@Override
	public JanjgirChampa getFileLocationBySnoOfJanjgirChampa(int sno) {
		return districtDao.getFileLocationBySnoOfJanjgirChampa(sno);
	}

	@Override
	public Gariyaband getFileLocationBySnoOfGariyaband(int sno) {
		return districtDao.getFileLocationBySnoOfGariyaband(sno);
	}

	@Override
	public Durg getFileLocationBySnoOfDurg(int sno) {
		return districtDao.getFileLocationBySnoOfDurg(sno);
	}

	@Override
	public Dhamtari getFileLocationBySnoOfDhamtari(int sno) {
		return districtDao.getFileLocationBySnoOfDhamtari(sno);
	}

	@Override
	public Dantewada getFileLocationBySnoOfDantewada(int sno) {
		return districtDao.getFileLocationBySnoOfDantewada(sno);
	}

	@Override
	public Bilaspur getFileLocationBySnoOfBilaspur(int sno) {
		return districtDao.getFileLocationBySnoOfBilaspur(sno);
	}

	@Override
	public Bemetara getFileLocationBySnoOfBemetara(int sno) {
		return districtDao.getFileLocationBySnoOfBemetara(sno);
	}

	@Override
	public Jashpur getFileLocationBySnoOfJashpur(int sno) {
		return districtDao.getFileLocationBySnoOfJashpur(sno);
	}

	@Override
	public Kanker getFileLocationBySnoOfKanker(int sno) {
		return districtDao.getFileLocationBySnoOfKanker(sno);
	}

	@Override
	public Kawardha getFileLocationBySnoOfKawardha(int sno) {
		return districtDao.getFileLocationBySnoOfKawardha(sno);
	}

	@Override
	public Korba getFileLocationBySnoOfKorba(int sno) {
		return districtDao.getFileLocationBySnoOfKorba(sno);
	}

	@Override
	public Koriya getFileLocationBySnoOfKoriya(int sno) {
		return districtDao.getFileLocationBySnoOfKoriya(sno);
	}

	@Override
	public Mahasamund getFileLocationBySnoOfMahasamund(int sno) {
		return districtDao.getFileLocationBySnoOfMahasamund(sno);
	}

	@Override
	public Mungeli getFileLocationBySnoOfMungeli(int sno) {
		return districtDao.getFileLocationBySnoOfMungeli(sno);
	}

	@Override
	public Raigarh getFileLocationBySnoOfRaigarh(int sno) {
		return districtDao.getFileLocationBySnoOfRaigarh(sno);
	}

	@Override
	public Raipur getFileLocationBySnoOfRaipur(int sno) {
		return districtDao.getFileLocationBySnoOfRaipur(sno);
	}

	@Override
	public Rajnandgaon getFileLocationBySnoOfRajnandgaon(int sno) {
		return districtDao.getFileLocationBySnoOfRajnandgaon(sno);
	}

	@Override
	public Sarguja getFileLocationBySnoOfSarguja(int sno) {
		return districtDao.getFileLocationBySnoOfSarguja(sno);
	}

	@Override
	public ArrayList<BalodaBazar> retrieveBalodaBazarRecords(String[] snos) {
		return districtDao.retrieveBalodaBazarRecords(snos);
	}

	@Override
	public ArrayList<Bastar> retrieveBastarRecords(String[] snos) {
		return districtDao.retrieveBastarRecords(snos);
	}

	@Override
	public ArrayList<Bemetara> retrieveBemetaraRecords(String[] snos) {
		return districtDao.retrieveBemetaraRecords(snos);
	}

	@Override
	public ArrayList<Bilaspur> retrieveBilaspurRecords(String[] snos) {
		return districtDao.retrieveBilaspurRecords(snos);
	}

	@Override
	public ArrayList<Dantewada> retrieveDantewadaRecords(String[] snos) {
		return districtDao.retrieveDantewadaRecords(snos);
		
	}

	@Override
	public ArrayList<Dhamtari> retrieveDhamtariRecords(String[] snos) {
		return districtDao.retrieveDhamtariRecords(snos);
		
	}

	@Override
	public ArrayList<Durg> retrieveDurgRecords(String[] snos) {
		return districtDao.retrieveDurgRecords(snos);
	}

	@Override
	public ArrayList<Gariyaband> retrieveGariyabandRecords(String[] snos) {
		return districtDao.retrieveGariyabandRecords(snos);
	}

	@Override
	public ArrayList<JanjgirChampa> retrieveJanjgirChampaRecords(String[] snos) {
		return districtDao.retrieveJanjgirChampaRecords(snos);
	}

	@Override
	public ArrayList<Jashpur> retrieveJashpurRecords(String[] snos) {
		return districtDao.retrieveJashpurRecords(snos);
	}

	@Override
	public ArrayList<Kanker> retrieveKankerRecords(String[] snos) {
		return districtDao.retrieveKankerRecords(snos);
	}

	@Override
	public ArrayList<Kawardha> retrieveKawardhaRecords(String[] snos) {
		return districtDao.retrieveKawardhaRecords(snos);
	}

	@Override
	public ArrayList<Korba> retrieveKorbaRecords(String[] snos) {
		return districtDao.retrieveKorbaRecords(snos);
	}

	@Override
	public ArrayList<Koriya> retrieveKoriyaRecords(String[] snos) {
		return districtDao.retrieveKoriyaRecords(snos);
	}

	@Override
	public ArrayList<Mahasamund> retrieveMahasamundRecords(String[] snos) {
		return districtDao.retrieveMahasamundRecords(snos);
	}

	@Override
	public ArrayList<Mungeli> retrieveMungeliRecords(String[] snos) {
		return districtDao.retrieveMungeliRecords(snos);
	}

	@Override
	public ArrayList<Raigarh> retrieveRaigarhRecords(String[] snos) {
		return districtDao.retrieveRaigarhRecords(snos);
	}

	@Override
	public ArrayList<Rajnandgaon> retrieveRajnandgaonRecords(String[] snos) {
		return districtDao.retrieveRajnandgaonRecords(snos);
	}

	@Override
	public ArrayList<Sarguja> retrieveSargujaRecords(String[] snos) {
		return districtDao.retrieveSargujaRecords(snos);
	}

	@Override
	public ArrayList<Raipur> retrieveRaipurRecords(String[] snos) {
		return districtDao.retrieveRaipurRecords(snos);
	}

	@Override
	public void insertOrUpdateDocumentUploadedRecord(DocumentUploaded documentUploaded) {
		districtDao.insertOrUpdateDocumentUploadedRecord(documentUploaded);
	}

	@Override
	public ArrayList<DocumentUploaded> retrieveUploadedRecords(String[] snos) {
		return districtDao.retrieveUploadedRecords(snos);
	}

	@Override
	public void updateTotalPage(String district, String subDistrict, String autoFileNo, int count) {
		districtDao.updateTotalPage(district,subDistrict,autoFileNo,count);
	}
 	@Override
	public ArrayList<Register> retrieveReturnFormData(String[] snos){
		return districtDao.retrieveReturnFormData(snos);

	}

	@Override
	public void deleteDataEntryByFileId(String fileId, String district, String subDistrict) {
		districtDao.deleteDataEntryByFileId(fileId, district,subDistrict);
	}

	@Override
	public String getLocationForDataEntryFile(String sno, String fileId) {
		return districtDao.getLocationForDataEntryFile(sno, fileId);
	}

	@Override
	public void setVerified(String fileNum, String ch, String subdistrict, String path, String district, String date,String path2, String comments, String reason) {
		daycareDao.setVerified(fileNum, ch, subdistrict, path,district,date,path2,comments,reason);
	}

	@Override
	public ArrayList<CommonModal> retrieveDistrictRecords(ArrayList<String> params, String subDistrict, String status,
			String district, String uId, boolean isLimit,String isFull) {
	return districtDao.retrieveDistrictRecords(params, subDistrict, status, district, uId,isLimit,isFull);
	}
	
	@Override
	public ArrayList<CommonModal> retrieveRecords(String sno, String district, String subDistrict){
		return districtDao.retrieveRecords(sno,district, subDistrict);
		
	}
	
	@Override
	public Register retrieveRegisterRecords(String sno){
		return districtDao.retrieveRegisterRecords(sno);
	}
	
	public boolean isContainNumber( String  data) {
		String regex = "[0-9]+";
		  
        
        Pattern p = Pattern.compile(regex);
  
       
        if (data == null) {
            return false;
        }
  
        
        Matcher m = p.matcher(data);
  
       
        return m.matches();
		
		
	}

	@Override
	public void setVerifiedByIncorrectDataEntry(String fileNum, String type, String uId, String district, String date) {
		daycareDao.setVerifiedByIncorrectDataEntry(fileNum,type,uId,district,date);
		
	}

	//This is for client
	@Override
	public ArrayList<CommonModal> retrieveDistrictRecords(String district, String subDistrict, String fileId) {
		return districtDao.retrieveDistrictRecords(district,subDistrict,fileId);
	}

	@Override
	public List<String> retrieveverifiedUserByDistrictAndSubDistrict(String district, String subDistrict) {
		return districtDao.retrieveverifiedUserByDistrictAndSubDistrict(district,subDistrict);
	}
	
   @Override
	public VolumeSequenceData retrieveVolumeSequenceDataRecords(String snos) {
		return districtDao.retrieveVolumeSequenceDataRecords(snos);
	}

	@Override
	public void bulkUpdateStatus(String checkedValue, String district, String subDistrict, String statusChange) {
		districtDao.bulkUpdateStatus(checkedValue,district,subDistrict,statusChange);
	}

	@Override
    public int  TotalBulkApproveFile(String district, String subDistrict, List<String> fileIdList,String date, String uId ) {
        return districtDao.TotalBulkApproveFile(district,subDistrict,fileIdList,date,uId);
    }

	@Override
	public List<CommonModal> getFileByVolumeNo(String volumeNo, String district, String subDistrict, String status) {
		return districtDao.getFileByVolumeNo(volumeNo,district,subDistrict,status);
	}

	@Override
	public List<CommonModal> getFileByVolumeNoWithoutStatus(String volumeNo, String district, String subDistrict) {
		
		return districtDao.getFileByVolumeNoWithoutStatus(volumeNo,district,subDistrict);
	}

	@Override
	public List<CommonModal> getFileByVolumeNos(String district, String subDistrict, List<String> volumeNo) {
		
		return districtDao.getFileByVolumeNos(district,subDistrict,volumeNo);
	}

	@Override
	public List<CommonModal> getAllDataByDistrictAndSubDistrict(String district, String subDistrict) {

		return districtDao.getAllDataByDistrictAndSubDistrict(district,subDistrict);
	}

	@Override
	public List<CommonModal> getFileByVolumeNoWithStausA(String volumeNo, String district, String subDistrict) {
		return districtDao.getFileByVolumeNoWithStausA(volumeNo,district,subDistrict);
	}

	@Override
	public List<CommonModal> getFileByVolumeNoWithStaus(String district, String subDistrict, List<String> data,
			String status) {
		return districtDao.getFileByVolumeNoWithStaus(district,subDistrict,data,status);
	}

}

package com.ak.services;

import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;
import com.upload.modals.DataEntry;

public interface CheckService {

	List<CommonModal> getAllData(String district, String subDistrict);

	List<CommonModal> getAllDataByYear(String district, String subDistrict, String year);

	List<Register> getAllRegisterData(String district, String subDistrict);

	BigInteger getCountOfVolume(String volumeno, String district, String subDistrict);
	
	String getNoofDocumentRegister(String volumeno, String district, String subDistrict);

	List<String> getVolumeFromMain(String district, String subDistrict);

	List<String> getVolumeFromMainByYear(String district, String subDistrict, String year);

	List<DataEntry> getAllDataFromDataEntry(String district, String subDistrict);

	List<String> getFileLocationUsingFileId(String district, String subDistrict, String fileName1);

	List<MissingDocumentNo> getMissingDocuments(String district, String subDistrict, String year);

	List<String> getCompareFileIdInMainTable(List<String> fileId,String district);

	int deleteFileInMissingDocuments(String  volumeNo,String district,String subDistrict,String documentNo);

	List<String> getAllDataByDistrictSubDistrictAndYear(String district, String subDistrict, String year);

	List<VolumeSequenceData> getDataFromVolumeOfSequence(String district, String subDistrict, String year);

	List<String> getFileIdByVolumeNo(String district, String subDistrict, List<String> volumesList);

	List<String> getFileIdFromLotsTable(String district, String subDistrict, List<String> fileIds);

	Map<String, Integer> getFilesStatusByDistrictSubDistrict(String district, String subDistrict);

	List<String> getFileIdByStatus(String status, String district, String subDistrict);

	void deleteDataInVolumeSequence(String string);

	List<CommonModelLotsFile> getAllDataLotsFile(String district, String subDistrict,String year);

	int deleteFromLotsFileId(String district, String subDistrict, Set<Integer> duplicates);

	List<CommonModal> getDataByFileIds(String district, String subDistrict, String[] fileids);

	String getLotsYearHelp(String help, String key, String value, String uId);

	Map<String, String> getLotFileIdsStatus(String district, String subDistrict, String lotsyear);

	List<String> getlotsFileIdByStatus(String status, String district, String subDistrict,String lot);

	List<VolumeSequenceData> getVolumeOfSequenceData(String district, String subDistrict);

	ArrayList<Map<String, String>> getBulkApprovedCount();

	String getTodayRemainingFiles(String district, String subDistrict);

	String getYesterdayApprovedFiles(String district, String subDistrict);

	String getYesterdayRejectedFiles(String district, String subDistrict);
	ArrayList<Map<String, String>>  getVolumesByDistrictAndSubDistirct(String district, String subDistrict);

	ArrayList<Map<String, String>>  getDeedByDistrictAndSubDistrict(String district, String subDistrict);

	ArrayList<Map<String, String>> getDeedByDistrictAndSubDistrictWithOutLimit(String district, String subDistrict);

	ArrayList<Map<String, String>> getDateOfRegistrationByDistrictAndSubDistrict(String district, String subDistrict);

	ArrayList<Map<String, String>> getDateOfRegistrationByDistrictAndSubDistrictNoLimit(String district,
			String subDistrict);

	ArrayList<Map<String, String>> getVerifiedByDistrictAndSubDistrict(String district, String subDistrict);

	ArrayList<Map<String, String>> getUploadedDataDistrictAndSubDistrict(String district, String subDistrict);

	ArrayList<Map<String, String>> getUploadedDataByDistrictAndSubDistrictNoLimit(String district, String subDistrict);

	List<String> getTotalVolumesByYear(String district, String subDistrict, String year);

	ArrayList<Map<String, String>> getAllLotFileIdsStatus(String district, String subDistrict);

	void deleteDataFormMainLotsTable(VolumeSequenceData data);

	void deleteMissingVolumeData(VolumeSequenceData data);

	void deleteMissingDocumentData(VolumeSequenceData data);

	String getApprovedFilesBetweenDates(String district, String subDistrict, String toDate, String fromDate);

	String getRejectedFilesBetweenDates(String district, String subDistrict, String toDate, String fromDate);
	
	List<Map<String, String>> getFileCountsBetweenDates(ArrayList<String> allDistricts, String toDate, String fromDate);

	InputStream ClientWorkReportBetweenDates(ArrayList<Map<String, String>> data);
	

}

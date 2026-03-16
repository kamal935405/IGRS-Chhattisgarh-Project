package com.ak.daos;

import java.util.List;

import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.VolumeSequenceData;

public interface VolumeSequecnceDao {

	String getTotalDeedInSubDistrict(String district, String subDistrict);

	void insertOrUpdateVolumeRecord(VolumeSequenceData balod);

	List<String> getVolumeList(String startVolumeNo, String endVolumeNo, String district, String subDistrict,
			boolean con);

	void saveMissingVolume(List<String> missingVolumeList, String district, String subDistrict);

	List<String> getDocumentList(String startVolumeNo, String endVolumeNo, String district, String subDistrict);

	List<String> getDocumentListByVolume(String volume, String district, String subDistrict, boolean con);

	void saveMissingDocumentNo(MissingDocumentNo missingDocumentNo);

	<S extends CommonModelLotsFile> void addInLots(String lotsFileId, String district, String subDistrict,
			String fileId, String fromYear, String toYear, boolean con);

	String getVolumeSequenceYearHelp(String help, String key, String value, String uId);

	List<String> getVolumeByYearAndSubDistrict(String year, String district, String subDistrict);

	String getTotalVolumeInSubDistrict(String district, String subDistrict);

	boolean isVolumeExistsInVolumeSequence(String district, String subDistrict, String volumeNo);

	List<Object[]> getTotalVolumeAndDeedInSubDistrict(String district, String subDistrict);

	List<VolumeSequenceData> getDataByVolumeNoFromVolumeSequence(String volumeNo, String district, String subDistrict);


}

package com.ak.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.ak.modals.CommonModal;
import com.ak.modals.VolumeDetails;
import com.ak.modals.VolumeSequenceData;

public interface LotsDataMainService {

	List<String> getFileDetailsByFileId(String uId,List<String> fileIdList, String district, String subDistrict,String status);

	void updateFileIdStatus(String fileId, String status, String uId, String district);

	// @Ankush
	// @Api-Note -> create lots for all district when upload data via CSV
	void createLots(CommonModal commonModal);

	// @Ankush
	// @Api-Note ->> lots name by district and Sub District
	List<String> getAllLotsNameByDistrictNameSubDistrict(String district, String subDistrict, String type);

	// @Ankush
	// @Api-Note ->> lots name and lots file's count and QC And verified By
	// Hint ->> verify page Table
	ArrayList<Map<String, String>> retrieveLotsNoWithQC(String district, String subDistrict, String page, boolean verifyPermission);

	// @Ankush
	// @Api-Note ->> return all file Id via lots number
	List<String> fileListBylots(String district, String subDitrict, String lotsNumber, String status);

	Map<String, String> retrieveQcOfLotsByLotName(String district, String subDistrict, String lotsNo);

	/**
	 * @author @Ankush
	 * @param district
	 * @param subDistrict
	 * @param lotId
	 * @since 15-12-2022
	 */
	List<Map<String, String>> getAllDestailsOfLotsByLotId(String district, String subDistrict, String lotId);

	List<CommonModal> getFileDetailsByFileId(String uId,List<String> fileIdList, String district, String subDistrict);

	void updateFileIdStatusInMainLots(String district, String subDistrict, String uId, List<String> fileIdMainLotsWise);

	void updateLotsFileStatus(String string, String string2, String string3, String string4, String string5);

	String getStattusOfFileByFileIdAndDistrictAndSubDistrict(String string, String string2, String fileId);

	List<String> getFileListBylots(String uId, String district, String subDistrict, String lotNo);

	List<String> getFileDetailsByYears(String district, String subDistrict, String lotsNum, String status);

	List<VolumeDetails> getVolumeDestailsByVolume(String district, String subDistrict, List<String> volumeList,
			String status);


}

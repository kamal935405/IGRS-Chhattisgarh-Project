package com.ak.daos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.ak.modals.CommonModal;
import com.ak.modals.VolumeDetails;
import com.ak.modals.VolumeSequenceData;

public interface LotsDataMainDao {

	List<String> getFileDetailsByFileId(String uId,List<String> fileId, String district, String subDistrict,String status);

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
	ArrayList<Map<String, String>> retrieveLotsNoWithQC(String district, String subDistrict, String page,boolean verifyPermission);

	// @Ankush
	// @Api-Note ->> return all file Id via lots number
	List<String> fileListBylots(String district, String subDitrict, String lotsNumber,String status);

	/**
	 * @author @Ankush
	 * @apiNote this method use for retrieve total file in given lotName and QC by
	 *          IGRS in percentage
	 * @param district
	 * @param subDistrict
	 * @param lotName
	 * @return {@link Map}
	 * @since 13-12-2022
	 * 
	 */
	Map<String, String> retrieveQcOfLotsByLotName(String district, String subDistrict, String lotsNo);

	/**
	 * @author @Ankush
	 * @param district
	 * @param subDistrict
	 * @param lotId
	 * @since 15-12-2022
	 */
	List<Map<String, String>> getAllDestailsOfLotsByLotId(String district, String subDistrict, String lotId);

	List<CommonModal> getFileDetailsByFileId(String uId, List<String> fileId, String district, String subDistrict);

	void updateFileIdStatusInMainLots(String district, String subDistrict, String uId, List<String> fileIdMainLotsWise);

	Integer updateLotsFileStatus(String district, String SubDistrict, String Status, String fileId, String lotsFileId);

   String getStattusOfFileByFileIdAndDistrictAndSubDistrict(String string, String string2, String fileId);

	List<String> fileListBylots(String district, String subDitrict, String lotsNumber);
	
	List<String> getFileDetailsByYears(String district, String subDistrict, String lotsNum, String status);

	/**
	 * @author @Ankush
	 * @param district
	 * @param subDistrict
	 * @param volume      List
	 * @apiNote volume details return as a list
	 * @since 06-02-2023
	 */
	List<VolumeDetails> getVolumeDestailsByVolume(String district, String subDistrict, List<String> volumeList,
			String status);


}

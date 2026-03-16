package com.ak.daos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.ak.modals.CommonModal;

public interface dataCorrectionDao {

	List<CommonModal> getFileIdsData(String district, String subDistrict);

	int updateVolumeNoAndDocumentNo(String volumeNo, String documentNo, String fileId,String district,String subDistrict);

	int updateSrLoctionMain(String district, String subDistrict, String file);

	ArrayList<Map<String, String>> getIncorrectDataOfRegistration(String district, String subDistrict);

}

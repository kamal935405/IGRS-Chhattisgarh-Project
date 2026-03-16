package com.ak.daos;

import java.util.ArrayList;
import java.util.Map;

import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;

public interface MissingPdfDao {

	ArrayList<Map<String, String>> getMissingDocumentFromVolumeNoDistrictSubDistrictwise(ArrayList<String> volumes,
			String District);

	String getMissingDocumentFromVolumeNo(ArrayList<Register> register);

	ArrayList<Register> findDocumentNoFromDistricSubDistrictVolumeNo(String district, String substring,
			String volumeNumber);

	ArrayList<String> findDocumentNoFromDistrictandsubDistrict(String district, String subDistrict,String year);

	ArrayList<Register> returnFileDataBySnoForPdfMissing(String[] snos);

	ArrayList<MissingDocumentNo> getMissingPdfByDistrictAndSubDistrictAndYear(String district, String subdistrict, String year);

	VolumeSequenceData getVolumeListByDistrictAndSubDistrictAndYear(String district, String subDistrict,
			String fromYear, String toYear);
	
	public Integer deleteDocDao(Integer sno);

}

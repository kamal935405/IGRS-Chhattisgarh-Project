package com.ak.services;

import java.util.ArrayList;
import java.util.Map;

import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;

public interface MissingPdfService {

	public ArrayList<String> findDocumentNoFromDistrictandsubDistrict(String District, String subDistrict, String year);

	public ArrayList<Map<String, String>> getMissingDocumentFromVolumeNoDistrictSubDistrictwise(
			ArrayList<String> volumes, String District);

	public ArrayList<Register> findDocumentNoFromDistricSubDistrictVolumeNo(String district, String substring,
			String volumeNumber);

	public String getMissingDocumentFromVolumeNo(ArrayList<Register> register);

	public ArrayList<Register> returnFileDataBySnoForPdfMissing(String[] snos);

	public ArrayList<MissingDocumentNo> getMissingPdfByDistrictAndSubDistrictAndYear(String district,
			String subdistrict, String year);

	public VolumeSequenceData getVolumeListByDistrictAndSubDistrictAndYear(String fromYear, String toYear,
			String district, String subDistrict);

	public void deleteDoc(Integer valueOf);

}

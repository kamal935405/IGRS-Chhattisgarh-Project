package com.ak.services;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.MissingPdfDao;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;

@Service("MissingPdfService")
@Transactional
public class MissingPdfServiceImpl implements MissingPdfService {

	@Autowired
	MissingPdfDao missingPdfDao;

	@Override
	public ArrayList<Map<String, String>> getMissingDocumentFromVolumeNoDistrictSubDistrictwise(
			ArrayList<String> volumes, String District) {

		return missingPdfDao.getMissingDocumentFromVolumeNoDistrictSubDistrictwise(volumes, District);
	}

	@Override
	public ArrayList<Register> findDocumentNoFromDistricSubDistrictVolumeNo(String district, String substring,
			String volumeNumber) {
		return missingPdfDao.findDocumentNoFromDistricSubDistrictVolumeNo(district, substring, volumeNumber);

	}

	@Override
	public String getMissingDocumentFromVolumeNo(ArrayList<Register> register) {
		return missingPdfDao.getMissingDocumentFromVolumeNo(register);
	}

	@Override
	public ArrayList<String> findDocumentNoFromDistrictandsubDistrict(String District, String subDistrict,
			String year) {
		return missingPdfDao.findDocumentNoFromDistrictandsubDistrict(District, subDistrict, year);

	}

	@Override
	public ArrayList<Register> returnFileDataBySnoForPdfMissing(String[] snos) {
		return missingPdfDao.returnFileDataBySnoForPdfMissing(snos);
	}

	@Override
	public ArrayList<MissingDocumentNo> getMissingPdfByDistrictAndSubDistrictAndYear(String district,
			String subdistrict, String year) {

		return missingPdfDao.getMissingPdfByDistrictAndSubDistrictAndYear(district, subdistrict, year);
	}

	@Override
	public VolumeSequenceData getVolumeListByDistrictAndSubDistrictAndYear(String fromYear, String toYear,
			String district, String subDistrict) {
		return missingPdfDao.getVolumeListByDistrictAndSubDistrictAndYear(district, subDistrict, fromYear, toYear);
	}

	@Override
	public void deleteDoc(Integer valueOf) {
		this.missingPdfDao.deleteDocDao(valueOf);

	}

}

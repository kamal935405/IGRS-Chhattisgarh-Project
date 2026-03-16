package com.ak.services;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.MissingVolumeDao;

@Service
@Transactional
public class MissingVolumeServiceImpl implements MissingVolumeService {
	
	@Autowired
	MissingVolumeDao missingVolumeDao;

	@Override
	public ArrayList<String> getVolumeNoByDistrictSubDistrictYear(String district, String subDistrict) {
		return missingVolumeDao.getVolumeNoByDistrictSubDistrictYear(district,subDistrict);
	}

	@Override
	public ArrayList<String> getVolumeMismatchByDistrictSubDistrictYear(String district, String subDistrict, String year) {
		return missingVolumeDao.getVolumeMismatchByDistrictSubDistrictYear(district,subDistrict,year);
	}
}
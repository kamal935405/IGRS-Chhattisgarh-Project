package com.ak.services;

import java.util.ArrayList;

public interface MissingVolumeService {

	ArrayList<String> getVolumeNoByDistrictSubDistrictYear(String district, String subDistrict);
	
	ArrayList<String> getVolumeMismatchByDistrictSubDistrictYear(String district, String subDistrict, String year);
	
}

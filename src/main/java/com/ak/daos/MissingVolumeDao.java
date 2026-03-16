package com.ak.daos;

import java.util.ArrayList;

public interface MissingVolumeDao {

	ArrayList<String> getVolumeNoByDistrictSubDistrictYear(String district, String subDistrict);
	public ArrayList<String> getVolumeMismatchByDistrictSubDistrictYear(String district, String subDistrict, String year) ;
}

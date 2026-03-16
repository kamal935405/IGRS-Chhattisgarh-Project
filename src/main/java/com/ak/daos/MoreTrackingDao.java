package com.ak.daos;

import java.util.ArrayList;
import java.util.Map;

public interface MoreTrackingDao {

	ArrayList<Map<String, String>> getApprovedDistrictsInformation(String status, String district, String subDistrict);

	ArrayList<Map<String, String>> getPandingDistrictsInformation(String status, String district, String subDistrict);

	ArrayList<Map<String, String>> getRejectedDistrictsInformation(String status, String district, String subDistrict);

	ArrayList<Map<String, String>> getPandingByNeelUploadUser(String status, String district, String subDistrict);

}

package com.ak.services;

import java.util.ArrayList;
import java.util.Map;
/* 
KAMAL
Date:-12/01/2022
*/
public interface MoreTreackingService 
{

	ArrayList<Map<String, String>> getApprovedDistrictsInformation(String status, String district,
			String subDistrict);

	ArrayList<Map<String, String>> getPandingDistrictsInformation(String status, String district, String subDistrict);

	ArrayList<Map<String, String>> getRejectedDistrictsInformation(String status, String district, String subDistrict);

	ArrayList<Map<String, String>> getPandingByNeelUploadUser(String status, String district, String subDistrict);

}

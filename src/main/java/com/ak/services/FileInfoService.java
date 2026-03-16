package com.ak.services;

import java.util.ArrayList;
import java.util.Map;

public interface FileInfoService {

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status, String district,
			String subdistrict, String userType, String officeLevel, String userName, String fromDate, String toDate);


	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String district, String subDistrict, String toDate, String fromDate);

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String district, String subDistrict,
			String userName, String toDate, String fromDate);

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDate(String district, String toDate, String fromDate);

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district, String subDistrict, String toDate, String fromDate);

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district, String subDistrict,
			String userName, String toDate, String fromDate);

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel, String userName, String fromDate,
			String toDate);

	ArrayList<Map<String, String>> getAllIGRSDataByDays(String status);

	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district, String toDate,
			String fromDate);


	ArrayList<Map<String, String>> getAllIGRSDataByAllDays(String officeLevel);


	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDateReject(String district, String toDate,
			String fromDate);


	ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDateReject(String district, String subDistrict,
			String toDate, String fromDate);


}

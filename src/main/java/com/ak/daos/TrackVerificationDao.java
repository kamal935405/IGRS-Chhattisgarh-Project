package com.ak.daos;

import java.util.ArrayList;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;




public interface TrackVerificationDao {

	ArrayList<Map<String, String>> getTotalVerificationDataByDistrict(String uId, HttpServletRequest request);

	ArrayList<Map<String, String>> getTotalSubDistrictWiseVerificationData(String district);

}

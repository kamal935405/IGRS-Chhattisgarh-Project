package com.ak.services;

import java.util.ArrayList;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

@Service
public interface TrackVerificationService {

	ArrayList<Map<String, String>> getTotalVerificationDataByDistrict(String uId, HttpServletRequest request);

	

	ArrayList<Map<String, String>> getTotalSubDistrictWiseVerificationData(String district);

	
}

package com.ak.controllers;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ak.services.TrackVerificationService;

@Controller
public class TrackVerificationController {
	
	@Autowired
	private ModelInitializer modelInitializer;
	
	@Autowired
	private TrackVerificationService trackVerificationService;
	
	
	
	@GetMapping("trackverification")
	public String trackVerification(HttpServletRequest request, ModelMap modelMap) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		ArrayList<Map<String, String>> dailyData = trackVerificationService.getTotalVerificationDataByDistrict(uId, request);
		
		//putting data into session
		request.getSession(false).setAttribute("trackVerificationDataSession", dailyData);
		
		modelMap.addAttribute("verificationDataDistrictWise", dailyData);
		
	
		return "trackverification";
	}
	

	
	@GetMapping("getVerificationDetailByDistrict")
	@ResponseBody
	public List<Map<String, String>> getVerificationDetailByDistrict(@RequestParam String district, HttpServletRequest request) {
	    String uId = modelInitializer.getId(request);
	    if (uId == null) {
	        // Return an appropriate response for an error (e.g., handle user not authenticated)
	        return Collections.emptyList();
	    }
	    ArrayList<Map<String, String>> subDistrictWiseData = trackVerificationService.getTotalSubDistrictWiseVerificationData(district);
	    return subDistrictWiseData;
	}


	
	
	
	

}

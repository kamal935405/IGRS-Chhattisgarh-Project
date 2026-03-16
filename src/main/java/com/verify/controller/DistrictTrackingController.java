package com.verify.controller;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ak.controllers.ModelInitializer;
import com.ak.services.CommonService;
import com.ak.services.LotsDataMainService;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.service.LotsDataService;
import com.verify.service.MasterAndPercentageService;

@Controller
public class DistrictTrackingController {

	@Autowired
	private ModelInitializer modelInitializer;

	@Autowired
	private LotsDataService lotsDataService;
	
	@Autowired
	private LotsDataMainService lotsDataMainService;
	
	@Autowired
	private MasterAndPercentageService masterAndPercentageService;
	
	
	@Autowired
	private CommonService commonService;
	
	

	@GetMapping("trackigrs")
	public String trackigrs(HttpServletRequest request, ModelMap modelMap) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		

		List<Map<String, Object>> trackData = masterAndPercentageService
				.setAprovePercentageOfNeelAndIgrsInDistricts(uId, request);

		request.getSession(false).setAttribute("trackData", trackData);

		return "trackigrs";
	}

	@GetMapping("trackDistrict")
	public String trackDistrict(HttpServletRequest request, ModelMap modelMap, @RequestParam String district) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		List<Map<String, String>> trackData = masterAndPercentageService.setAprovePercentageOfNeelAndIgrsInSubDistricts(district);
	
		
		request.getSession(false).setAttribute("trackDistrictData", trackData);
		modelMap.addAttribute("district", district);
		return "trackDistrict";
	}

	@GetMapping("trackSubDistrict")
	public String trackSubDistrict(HttpServletRequest request, ModelMap modelMap, @RequestParam String district,
			@RequestParam String subDistrict) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		List<MasterAndPercentagerAccessBean> trackData = masterAndPercentageService.setAprovePercentageOfNeelAndIgrsInYear(district, subDistrict);
			
		request.getSession(false).setAttribute("trackSubDistrictData", trackData);
		// modelMap.addAttribute("trackSubDistrictData", trackData);
		modelMap.addAttribute("district", district);
		modelMap.addAttribute("subDistrict", subDistrict);

		return "trackSubDistrict";
	}

	@GetMapping("trackLots")
	public String trackLots(HttpServletRequest request, ModelMap modelMap, @RequestParam String district,
			@RequestParam String subDistrict, @RequestParam String lotName) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (!uId.equals("root"))
            return "redirect:/trackSubDistrict?district=" + district + "&subDistrict=" + subDistrict;
		
		List<Map<String, String>> trackByYear = masterAndPercentageService.setFilesByDistrictAndSubdistrictAndYear(district,subDistrict,lotName);
		


		request.getSession(false).setAttribute("trackLotsData", trackByYear);
		// modelMap.addAttribute("trackSubDistrictData", trackData);
		modelMap.addAttribute("district", district);
		modelMap.addAttribute("subDistrict", subDistrict);

		return "trackLots";
	}

	@GetMapping("exportTrackIgrsReport")
	public ResponseEntity<InputStreamResource> exportReport(HttpServletRequest request, HttpServletResponse response,
			@RequestParam String key) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		InputStreamResource file = new InputStreamResource(

				lotsDataService.generateTrackingReport(uId, key, request));

		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=TrackingReport.xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);

	}
	
	// @Author Mitesh Sharma update status in lotstable 	
		@PostMapping( value= "statusDiffrence",consumes = "application/json;charset=UTF-8")
		@ResponseBody
		public String statusDiffrencebetweenMainAndLots(@RequestBody  String [] checkData) {

			for(String data: checkData) {
			      String[] districtLotsData=  data.split(",");
			      lotsDataMainService.updateLotsFileStatus(districtLotsData[3], districtLotsData[4], districtLotsData[2], districtLotsData[1], districtLotsData[0]);
			      
			}
			return "updated Succesfully";	

		}
		
		// @Author Mitesh Sharma update status in lotstable
		@PostMapping(value = "statusUpdateBulkLotsId", consumes = "application/json;charset=UTF-8")
		@ResponseBody
		public String statusDiffrencebetweenMainAndLotsBulk(@RequestBody String[] LotsData) {

			for (String data : LotsData) {
				String[] districtLotsData = data.split(",");

				String district = districtLotsData[0];
				String subDistrict = districtLotsData[1];
				String lotsFileId = districtLotsData[2];

				String mainStatus = lotsDataMainService.getStattusOfFileByFileIdAndDistrictAndSubDistrict(district,
						subDistrict, lotsFileId);

			}
			return "updated Succesfully";

		}
		
}
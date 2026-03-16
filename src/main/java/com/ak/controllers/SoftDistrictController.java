package com.ak.controllers;




import java.math.BigInteger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.ak.modals.Users;
import com.ak.services.CommonService;

import com.ak.services.SoftDistrictSubDistrictService;
import com.ak.services.UserService;
import com.ak.utils.FileUtils;


@Controller
public class SoftDistrictController {

	@Autowired
	ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;
	@Autowired
	private UserService userService;
	@Autowired
	private CommonController commonController;

	
	@Autowired
	SoftDistrictSubDistrictService softDistrictSubDistrictService;
	
	@Autowired
	FileUtils fileUtils;
	
	
	
	
	
	

	@RequestMapping(value = "/districtStatusInfo", method = RequestMethod.GET)
	public String districtStatusInfo(ModelMap model, HttpServletRequest request) {
		

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		model = modelInitializer.initializeModel(model, request);
		Users user = userService.getUserDetails(uId);
		//Get Authority
		model=commonController.getAuthority(model, user);
		String userType = commonService.getUserTypeByUserId(uId);
		String officeLevel = commonService.getOfficeLevelByUserId(uId);

				
				model.addAttribute("data",softDistrictSubDistrictService.getAllDataStatusDistrictwise(officeLevel, userType, uId) );
				
				
				
		return "soft/districtStatus";
	}
	
	
	
	
	
	@RequestMapping(value = "/subDistrictStatusInfo", method = RequestMethod.GET)
	public String subDistrictStatusInfo(ModelMap model, HttpServletRequest request,@RequestParam("District") String district) {
		

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users user = userService.getUserDetails(uId);
		//Get Authority
		model=commonController.getAuthority(model, user);
		HttpSession session = request.getSession(false);
		session.setAttribute("districtStatus", district);

		model = modelInitializer.initializeModel(model, request);
		
		String userType = commonService.getUserTypeByUserId(uId);
		String officeLevel = commonService.getOfficeLevelByUserId(uId);


				
				model.addAttribute("data",softDistrictSubDistrictService.getAllDataStatusSubDistrictwise(officeLevel, userType, uId,district) );
				
				
			
		return "soft/subDistrictStatus";
	}
	
	
	
	
	
	@RequestMapping(value = "/volumeStatusInfo", method = RequestMethod.GET)
		public String volumeStatusInfo(ModelMap model, HttpServletRequest request, @RequestParam("subDistrict") String subDistrict,@RequestParam(value="PageNo") String pageNo) {
		

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		model = modelInitializer.initializeModel(model, request);
		Users user = userService.getUserDetails(uId);
		//Get Authority
		model=commonController.getAuthority(model, user);
		HttpSession session = request.getSession(false);
      String district=(String)session.getAttribute("districtStatus");
      session.setAttribute("subDistrict", subDistrict);
      model.addAttribute("district", district);
      model.addAttribute("subDistrict", subDistrict);
 int     pageNo1=   Integer.valueOf(pageNo);
    
     if(Integer.valueOf(pageNo)==1) {
    	 
     }
     else {
    	 pageNo1=pageNo1-1; 
    	 pageNo1=pageNo1*10+1;
     }
    
    
	BigInteger b=softDistrictSubDistrictService.getAllVolumeCount(district, subDistrict);
	double Totalpages= Math.ceil(Integer.valueOf(String.valueOf(b))/10);
	
	model.addAttribute("data",softDistrictSubDistrictService.getAllDataStatusVolumewise( uId,district,subDistrict,"tableData",pageNo1));
	model.addAttribute("currentPage",Integer.valueOf(pageNo))	;	
	model.addAttribute("totalPage", (int)Totalpages+1)	;
	model.addAttribute("subDistrict",subDistrict);

		return "soft/volumeStatus";
	}
	

	
	@RequestMapping(value="/generateReportDistrictWise",method=RequestMethod.GET)
	public String generateReportDistrictWise(HttpServletRequest request,HttpServletResponse response,ModelMap model,@RequestParam("reportStatus")String reportStatus)
	{
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		model = modelInitializer.initializeModel(model, request);
		Users user = userService.getUserDetails(uId);
		//Get Authority
		model=commonController.getAuthority(model, user);
		HttpSession session = request.getSession(false);
		String userType = commonService.getUserTypeByUserId(uId);
		String officeLevel = commonService.getOfficeLevelByUserId(uId);
		
		if(reportStatus.equals("districtWise")) {
				fileUtils.generateReportDistrict(response,softDistrictSubDistrictService.getAllDataStatusDistrictwise( officeLevel,  userType,  uId));
		}
		if(reportStatus.equals("subDistrictWise")) {
		
		String district=(String)session.getAttribute("districtStatus");
		fileUtils.generateReportSubDistrict(response,softDistrictSubDistrictService.getAllDataStatusSubDistrictwise(officeLevel, userType, uId, district));
		
		}
		
		if(reportStatus.equals("volumeWise")) {
			
			
			 String district=(String)session.getAttribute("districtStatus");
		      String subDistrict=(String)session.getAttribute("subDistrict");
			fileUtils.generateReportVolume(response,softDistrictSubDistrictService.getAllDataStatusVolumewise(uId, district, subDistrict,"reportData", 0));
			
			}
		return null;
	}
	
	
	
	
	
}

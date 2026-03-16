package com.ak.controllers;

import java.util.ArrayList;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.ak.beans.Keys;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;

/* 
KAMAL
Date:-12/01/2022
*/

@Controller
public class MoreTracking {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	Utils utils;

	@Autowired
	FileUtils fileUtils;

	@Autowired
	Keys keys;


	/*
	 * @RequestMapping(value = "/filesInfo", method = RequestMethod.GET) public
	 * String filesInfo(ModelMap model, HttpServletRequest request,
	 * HttpServletResponse response,
	 * 
	 * @ModelAttribute("uId") String uId, @ModelAttribute("status") String status,
	 * RedirectAttributes flasAttributes) throws IOException { String uId1 =
	 * modelInitializer.getId(request); if (uId1 == null) { return "error"; } model
	 * = modelInitializer.initializeModel(model, request); Users user =
	 * userService.getUserDetails(uId); //Get Authority
	 * model=commonController.getAuthority(model, user); String userType =
	 * commonService.getUserTypeByUserId(uId); String officeLevel =
	 * commonService.getOfficeLevelByUserId(uId);
	 * 
	 * model.addAttribute("uId", uId); model.addAttribute("status", status);
	 * 
	 * // For Menu Pages Heading model.addAttribute("officeLevel", officeLevel);
	 * model.addAttribute("userType", userType);
	 * 
	 * if (userType.equals("Administrator")) { if
	 * (officeLevel.equals("Headquarters / Head Office")) { // For All District
	 * Filter Drop-down model.addAttribute("allDistricts",
	 * commonService.getAllDistricts()); // For All District Uploaded Filter
	 * Drop-down
	 * 
	 * } else if (officeLevel.equals("District Registrar Office") ||
	 * officeLevel.equals("Deputy Registrar Office")) { // For All District Filter
	 * Drop-down model.addAttribute("allDistricts",
	 * commonService.getAllDistricts(uId));
	 * 
	 * } } else if (userType.equals("User")) {
	 * 
	 * if (officeLevel.equals("Headquarters / Head Office")) {
	 * model.addAttribute("allDistricts", commonService.getAllDistricts());
	 * 
	 * } else if (officeLevel.equals("District Registrar Office") ||
	 * officeLevel.equals("Deputy Registrar Office")) {
	 * model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
	 * 
	 * }
	 * 
	 * }
	 * 
	 * return "filesInfo"; }
	 */

	/*
	 * @RequestMapping(value = "/filesInfo", method = RequestMethod.POST) public
	 * String getfilesInfo(ModelMap model, HttpServletRequest request,
	 * HttpServletResponse response,
	 * 
	 * @ModelAttribute("uId") String uId, @ModelAttribute("status") String status,
	 * 
	 * @ModelAttribute("district") String district, @ModelAttribute("subDistrict")
	 * String subDistrict, RedirectAttributes flasAttributes) { String uId1 =
	 * modelInitializer.getId(request); if (uId1 == null) { return "error"; }
	 * 
	 * String userType = commonService.getUserTypeByUserId(uId); String officeLevel
	 * = commonService.getOfficeLevelByUserId(uId);
	 * 
	 * 
	 * model = modelInitializer.initializeModel(model, request); Users user =
	 * userService.getUserDetails(uId);
	 * 
	 * //Get Authority model=commonController.getAuthority(model, user);
	 * 
	 * 
	 * subDistrict=subDistrict.substring(0, subDistrict.lastIndexOf("("));
	 *//*******************************************************************************/

	/*
	 * Api Note:- Getting Data According to Status and district and SubDistrict
	 * 
	 * if (status.equals("A")) { ArrayList<Map<String, String>> allApprovedDistricts
	 * = moreTrackingService .getApprovedDistrictsInformation(status,
	 * district,subDistrict);
	 * 
	 * if (allApprovedDistricts.size() == 0) model.addAttribute("msg",
	 * "Records not found"); else { model.addAttribute("allApprovedDistricts",
	 * allApprovedDistricts);
	 * request.getSession(false).setAttribute("allApproveDataDyIGRS",
	 * allApprovedDistricts); } } else if(status.equals("P")) {
	 * ArrayList<Map<String, String>> allPendingDistricts = moreTrackingService
	 * .getPandingDistrictsInformation(status, district,subDistrict);
	 * 
	 * if (allPendingDistricts.size() == 0) model.addAttribute("msg",
	 * "Records not found"); else { model.addAttribute("allPendingDistricts",
	 * allPendingDistricts);
	 * request.getSession(false).setAttribute("allApproveDataByNeel",
	 * allPendingDistricts); } } else if(status.equals("R")) { ArrayList<Map<String,
	 * String>> allRejectedDistricts = moreTrackingService
	 * .getRejectedDistrictsInformation(status, district,subDistrict);
	 * 
	 * if (allRejectedDistricts.size() == 0) model.addAttribute("msg",
	 * "Records not found"); else { model.addAttribute("allRejectedDistricts",
	 * allRejectedDistricts);
	 * request.getSession(false).setAttribute("allRejectedFile",
	 * allRejectedDistricts); } } else if(status.equals("NP")) {
	 * ArrayList<Map<String, String>> allPendingFileByNeel = moreTrackingService
	 * .getPandingByNeelUploadUser(status, district,subDistrict);
	 * 
	 * if (allPendingFileByNeel.size() == 0) model.addAttribute("msg",
	 * "Records not found"); else { model.addAttribute("allPendingFileByNeel",
	 * allPendingFileByNeel);
	 * request.getSession(false).setAttribute("allPendingFilesByNeel",
	 * allPendingFileByNeel); } }
	 * 
	 * 
	 *//*******************************************************************************//*
																						 * 
																						 * ApiNote:- Setting District
																						 * Drop Down list According to
																						 * User Type and office Level
																						 * 
																						 * 
																						 * 
																						 * if (userType.equals(
																						 * "Administrator")) { if
																						 * (officeLevel.
																						 * equals("Headquarters / Head Office"
																						 * )) { // For All District
																						 * Filter Drop-down
																						 * model.addAttribute(
																						 * "allDistricts",
																						 * commonService.getAllDistricts
																						 * ()); // For All District
																						 * Uploaded Filter Drop-down
																						 * 
																						 * } else if (officeLevel.
																						 * equals("District Registrar Office"
																						 * ) || officeLevel.
																						 * equals("Deputy Registrar Office"
																						 * )) { // For All District
																						 * Filter Drop-down
																						 * model.addAttribute(
																						 * "allDistricts",
																						 * commonService.getAllDistricts
																						 * (uId));
																						 * 
																						 * } } else if
																						 * (userType.equals("User")) {
																						 * 
																						 * if (officeLevel.
																						 * equals("Headquarters / Head Office"
																						 * )) { model.addAttribute(
																						 * "allDistricts",
																						 * commonService.getAllDistricts
																						 * ());
																						 * 
																						 * } else if (officeLevel.
																						 * equals("District Registrar Office"
																						 * ) || officeLevel.
																						 * equals("Deputy Registrar Office"
																						 * )) { model.addAttribute(
																						 * "allDistricts",
																						 * commonService.getAllDistricts
																						 * (uId));
																						 * 
																						 * }
																						 * 
																						 * } return "filesInfo"; }
																						 */

	/*
	 * @RequestMapping(value = "/generateMoreApproveReportByIGRS", method =
	 * RequestMethod.GET) public String generateLogsReportForUpdate(ModelMap model,
	 * HttpServletRequest request, HttpServletResponse response,
	 * 
	 * @RequestParam("district") String district ,@RequestParam("subDistrict")
	 * String subDistrict) {
	 * 
	 * 
	 * subDistrict=subDistrict.substring(0, subDistrict.lastIndexOf("(")); String
	 * status=null;
	 * 
	 * @SuppressWarnings("unchecked") ArrayList<Map<String, String>> allApproveData=
	 * (ArrayList<Map<String, String>>)
	 * request.getSession(false).getAttribute("allApproveDataDyIGRS");
	 * 
	 * 
	 * @SuppressWarnings("unchecked") ArrayList<Map<String, String>>
	 * allApproveDataByNeel= (ArrayList<Map<String, String>>)
	 * request.getSession(false).getAttribute("allApproveDataByNeel");
	 * 
	 * 
	 * @SuppressWarnings("unchecked") ArrayList<Map<String, String>>
	 * allRejectedData= (ArrayList<Map<String, String>>)
	 * request.getSession(false).getAttribute("allRejectedFile");
	 * 
	 * 
	 * @SuppressWarnings("unchecked") ArrayList<Map<String, String>>
	 * allPendingByNeel= (ArrayList<Map<String, String>>)
	 * request.getSession(false).getAttribute("allPendingFilesByNeel");
	 * 
	 * String location = request.getServletContext().getRealPath("/") +
	 * "staticResources/pdfs/";
	 * 
	 * 
	 * 
	 * if(allApproveData!=null) { status="Approved";
	 * fileUtils.generateAllApproveReportByIgrs(allApproveData,location,district,
	 * subDistrict,status,response);
	 * request.getSession().removeAttribute("allApproveDataDyIGRS"); } else
	 * if(allApproveDataByNeel!=null) { Map<String, String> map =
	 * allApproveDataByNeel.get(0); String PendingData =
	 * map.get("pendingUploadedBy");
	 * 
	 * if(PendingData!=null){ status="Pending";
	 * fileUtils.generateAllApproveReportByIgrs(allApproveDataByNeel,location,
	 * district,subDistrict,status,response);
	 * request.getSession().removeAttribute("allApproveDataByNeel"); } else {
	 * status="Approved";
	 * fileUtils.generateAllApproveReportByIgrs(allApproveDataByNeel,location,
	 * district,subDistrict,status,response);
	 * request.getSession().removeAttribute("allApproveDataByNeel"); } } else
	 * if(allRejectedData!=null) { status="Rejected";
	 * fileUtils.generateAllApproveReportByIgrs(allRejectedData,location,district,
	 * subDistrict,status,response);
	 * request.getSession().removeAttribute("allRejectedFile"); } else
	 * if(allPendingByNeel!=null) { status="Pending";
	 * fileUtils.generateAllApproveReportByIgrs(allPendingByNeel,location,district,
	 * subDistrict,status,response);
	 * request.getSession().removeAttribute("allPendingFilesByNeel"); }
	 * 
	 * return null; }
	 * 
	 * 
	 * 
	 */

	@RequestMapping(value = "/generateMoreApproveReportByNeel", method = RequestMethod.GET)
	public String generateMoreApproveReportByNeel(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict) {

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> allApproveDataByNeel = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("allApproveDataByNeel");

		String status = null;

		if (allApproveDataByNeel != null) {
			status = "ApprovedByNeel";
			fileUtils.generateAllApproveReportByIgrs(allApproveDataByNeel, location, district, subDistrict, status,
					response);
		}

		return null;
	}

	@RequestMapping(value = "/generateMoreApproveDataReport", method = RequestMethod.GET)
	public String generateMoreApproveDataReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict) {

		subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> allApproveData = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("allApproveDataDyIGRS");

		String status = null;

		if (allApproveData != null) {
			status = "Approved";
			fileUtils.generateAllApproveReportByIgrs(allApproveData, location, district, subDistrict, status, response);
		}

		return null;
	}

	/* for status R and NR */
	@RequestMapping(value = "/generateMoreRejectedDataReport", method = RequestMethod.GET)
	public String generateMoreRejectedDataReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict) {

		subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> allRejectedData = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("allRejectedFile");

		String status = null;

		if (allRejectedData != null) {
			status = "Rejected";
			fileUtils.generateAllApproveReportByIgrs(allRejectedData, location, district, subDistrict, status,
					response);
		}

		return null;
	}

	/* for status NP */
	@RequestMapping(value = "/generateMorePendingByNeel", method = RequestMethod.GET)
	public String generateMorePendingByNeel(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict) {

		subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		String status = null;

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> allPendingByNeel = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("allPendingFilesByNeel");

		if (allPendingByNeel != null) {
			status = "Pending";
			fileUtils.generateAllApproveReportByIgrs(allPendingByNeel, location, district, subDistrict, status,
					response);
		}

		return null;
	}

}

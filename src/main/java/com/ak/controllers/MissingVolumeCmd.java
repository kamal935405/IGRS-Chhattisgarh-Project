package com.ak.controllers;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.services.MissingVolumeService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;

@Controller
public class MissingVolumeCmd {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	Utils utils;

	@Autowired
	Keys keys;

	@Autowired
	private MissingVolumeService missingVolumeService;
	
	@Autowired
	private FileUtils fileUtils;

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method view missing Volume
	 * page----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/missingVolume", method = RequestMethod.GET)
	public String missingVolume(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "missingVolume";
	}
	
	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method view missing Volume
	 * page----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/missingVolume", method = RequestMethod.POST)
	public String getMissingVolume(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam String district, @RequestParam String subDistrict, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		//request.getSession(false).setAttribute("Year", year);

		if (uId == null)
			return "error";

		ArrayList<String> volumeList = new ArrayList<>();
		String subdistrict = subDistrict;
		if (subDistrict.contains("("))
			subdistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		volumeList = missingVolumeService.getVolumeNoByDistrictSubDistrictYear(district, subdistrict);

		model.addAttribute("district", district);
		model.addAttribute("subDistrict", subdistrict);

		if (volumeList == null || volumeList.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else
			model.addAttribute("missingVolumeList", volumeList);

		return "missingVolume";
	}
	
	/*
	 * Author:- kamal 
	 * Api Note:- This method is used for generating missing volume
	 *            no.Report in excel file
	 * Date:- 11/12/2021
	 */
	@RequestMapping(value = "/generateMissingVolumeReport", method = RequestMethod.POST)
	public String generateMissingVolumeReport(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam String district, @RequestParam String subDistrict, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		//String year = (String) request.getSession(false).getAttribute("Year");
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (uId == null)
			return "error";
		ArrayList<String> volumeList = new ArrayList<>();

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}
		volumeList= missingVolumeService.getVolumeNoByDistrictSubDistrictYear(district,subDistrict);
	
		 if(volumeList == null) {
			 model.addAttribute("msg", "No Records Found");
		 }
		 else if(volumeList.isEmpty()) {
			 model.addAttribute("msg", "No Records Found");
		 }
		 else {
			 model.addAttribute("missingVolumeList", volumeList);
			 fileUtils.generateMissingVolumeReport(volumeList, location,request, response,district,subDistrict, "");
		 }       
		
		
		
		return null;
		
		
	}
	
	@RequestMapping(value = "/mismatchVolume", method = RequestMethod.GET)
	public String mismatchVolume(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "mismatchVolume";
	}
	
	
	@SuppressWarnings("null")
	@RequestMapping(value = "/mismatchVolume", method = RequestMethod.POST)
	public String getMismatchVolume(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam String district, @RequestParam String subDistrict,
			@RequestParam(value = "year", required = false) String year, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		request.getSession(false).setAttribute("Year", year);

		if (uId == null)
			return "error";

		ArrayList<String> volumeList = new ArrayList<>();
		String subdistrict = subDistrict;
		if (subDistrict.contains("("))
			subdistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		volumeList = missingVolumeService.getVolumeMismatchByDistrictSubDistrictYear(district, subdistrict, year);

		request.getSession(false).setAttribute("volumeList", volumeList);
		request.getSession(false).setAttribute("district", district);
		request.getSession(false).setAttribute("subdistrict", subdistrict);

		model.addAttribute("district", district);
		model.addAttribute("subDistrict", subdistrict);

		if (volumeList == null || volumeList.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else
			model.addAttribute("missingVolumeList", volumeList);

		return "mismatchVolume";
	}

	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/generateMismatchVolumeReport", method = RequestMethod.POST)
	public String generateMismatchVolumeReport(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			 RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		//String year = (String) request.getSession(false).getAttribute("Year");
		String district = (String) request.getSession(false).getAttribute("district");
		String subDistrict = (String) request.getSession(false).getAttribute("subdistrict");
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (uId == null)
			return "error";
		ArrayList<String> volumeList=new ArrayList<>();
		
		if(subDistrict.contains("(")) {
			subDistrict=subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}
		
	HttpSession session1=	request.getSession(false);
		volumeList= (ArrayList<String>)session1.getAttribute("volumeList");
	
		 if(volumeList == null) {
			 model.addAttribute("msg", "No Records Found");
		 }
		 else if(volumeList.isEmpty()) {
			 model.addAttribute("msg", "No Records Found");
		 }
		 else {
			 model.addAttribute("missingVolumeList", volumeList);
			 fileUtils.generateMismatchVolumeReport(volumeList, location,request, response,district,subDistrict, "");
		 }       
		
		
		
		return null;
		
		
	}
	
}

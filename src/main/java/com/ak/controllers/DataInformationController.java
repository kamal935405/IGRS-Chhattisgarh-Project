package com.ak.controllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.services.CommonService;
import com.ak.services.TotalDataInformaionSerivce;
import com.ak.utils.DataInformationUtils;


@Controller
public class DataInformationController {

	@Autowired
	private ModelInitializer modelInitializer;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private TotalDataInformaionSerivce totalDataInformaionSerivce;
	
	@Autowired
	private DataInformationUtils dataInformationUtils;
	
	
	/**
	 * @author Kamal
	 * @apiNote This method used for getting total data information page 
	 **/
	@RequestMapping(value = "/totalDataInformation", method = RequestMethod.GET)
	public String totalDataInformation(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "totalDataInformation";
	}
	
	
	/**
	 * @author Kamal
	 * @apiNote This method used for getting all subDistrict from
	 * @param help as string
	 * @throws IOException
	 **/
	@RequestMapping(value = "/getTotalSubDistricts", method = RequestMethod.GET)
	public String getTotalSubDistricts(HttpServletRequest request, HttpServletResponse response) throws IOException {

		PrintWriter out = response.getWriter();
		
		ArrayList<String> data = commonService.getAllSubDistrict();
		Collections.sort(data); 
		String helpBox = "";

		for (Iterator<String> it1 = data.iterator(); it1.hasNext();) {
			helpBox = helpBox + (String) it1.next() + "<@>";
		}
		out.println(helpBox);
		return null;
		
	}
	
	/**
     * @author  Kamal
     * @param   list of district and subDistrict 
     * @apiNote This method used for getting all complete data information 
     * @implNote Here a single method generation multiple reports of Total data information
     **/
	@RequestMapping(value = "totalDataInformationRequest", method = RequestMethod.POST)
	public String totalDataInformationRequest(ModelMap model, HttpServletRequest request,HttpServletResponse response,
			@RequestParam(required = false, value = "district") String[] district,
			@RequestParam(value = "subDistrict") String[] subDistrict,
			@RequestParam(value = "selectChoice") String selectChoice, RedirectAttributes redirectAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		if (selectChoice.equals("Total Volumes")) {
			ArrayList<Map<String, String>> totalVolumeByDistrictAndSubDistirct = totalDataInformaionSerivce
					.getTotalVolumeByDistrictAndSubDistirct(district, subDistrict);
			if (!totalVolumeByDistrictAndSubDistirct.isEmpty() && totalVolumeByDistrictAndSubDistirct.size() != 0) {
				model.addAttribute("totalVolumes", totalVolumeByDistrictAndSubDistirct);
				
				//putting data into session
				request.getSession(false).setAttribute("totalVolumeByDistrictAndSubDistirct",
						totalVolumeByDistrictAndSubDistirct);
			}
		} else if (selectChoice.equals("Total Files")) {
			ArrayList<Map<String, String>> totalFilesByDistrictAndSubDistrict = totalDataInformaionSerivce
					.getTotalFilesByDistrictAndSubDistrict(district, subDistrict);
			if (!totalFilesByDistrictAndSubDistrict.isEmpty() && totalFilesByDistrictAndSubDistrict.size() != 0) {
				model.addAttribute("totalFiles", totalFilesByDistrictAndSubDistrict);
				
			//putting data into session 
				request.getSession(false).setAttribute("totalFilesByDistrictAndSubDistrict",
						totalFilesByDistrictAndSubDistrict);
			}
		}
		
		return "totalDataInformation";
	}
	
	/**
     * @author  Kamal
     * @param   status as string
     * @apiNote This method used for generating report of data Information
     * @throws  IOException
     * @implNote Here a single method generation multiple reports of data information
     **/
	@RequestMapping(value = "/generateReportTotalDataInformation", method = RequestMethod.POST)
	public String generateReportTotalDataInformation(ModelMap model,HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
	
		// getting volumes list data from session
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> Volumes = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("totalVolumeByDistrictAndSubDistirct");
		
		// getting volumes list data from session
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> files = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("totalVolumeByDistrictAndSubDistirct");
		
		//getting status from @param
		String status = request.getParameter("status");
		
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
	
		//checking status accordingly
		if(status.equals("totalVolumesData")) {
			dataInformationUtils.generateReportTotalVolumes(location,request,response,Volumes);
		}
		else if(status.equals("totalFileData")) {
			dataInformationUtils.generateReportTotalVolumes(location,request,response,files);
			
			
			
		}
		
		
		
		return null;
	}
	
	
}

package com.ak.controllers;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.ak.beans.Keys;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.services.MissingPdfService;
import com.ak.services.VolumeSequenceService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;

@Controller
public class MissingPdf {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	Utils utils;
	
	@Autowired
	FileUtils fileUtils;

	@Autowired
	Keys keys;

	@Autowired
	private MissingPdfService missingPdfService;
	
	@Autowired
	VolumeSequenceService volumeSequenceService;


	@RequestMapping(value = "/missingPdf", method = RequestMethod.GET)
	public String missingPdf(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		model.addAttribute("RegisterForm", new Register());

		return "missingPdf";
	}

	@RequestMapping(value = "/missingPdf", method = RequestMethod.POST)
	public String missingDocument(ModelMap model, HttpServletRequest request, @RequestParam("district") String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict,
			@RequestParam(value = "year", required = false) String year) {

		HttpSession session = request.getSession(false);

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		ArrayList<MissingDocumentNo> missingPdfList = null;
		String subdistrict = subDistrict;
		if (subDistrict.contains("("))
			subdistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

			missingPdfList = missingPdfService.getMissingPdfByDistrictAndSubDistrictAndYear(district, subdistrict,year);
	
			model.addAttribute("district", district);
			model.addAttribute("subDistrict", subdistrict);

		if (missingPdfList == null || missingPdfList.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else {
			model.addAttribute("missingPdfList", missingPdfList);
			session.setAttribute("missingPdfList", missingPdfList);
		}

		return "missingPdf";
	}

	@GetMapping("bulkDeleteForDocNo")
	public String bulkDeleteForDocNo(@RequestParam("sno") String sno, HttpServletRequest request) {
		Integer valueOf = Integer.valueOf(sno);
		missingPdfService.deleteDoc(valueOf);
		return "redirect:/missingPdf";
	}



	@RequestMapping(value = "/missingPdfReport", method = RequestMethod.POST)
	public void missingPdfReport(ModelMap model, HttpServletRequest request, HttpServletResponse response
	) throws IOException {
		@SuppressWarnings("unchecked")
		ArrayList<MissingDocumentNo> missingDocumentList = (ArrayList<MissingDocumentNo>) request.getSession(false)
				.getAttribute("missingPdfList");
		
		if(missingDocumentList != null)
			request.getSession(false).removeAttribute("missingPdfList");
			
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		fileUtils.generateMissingPdfReport(location,request,response,missingDocumentList);
		
	}

}

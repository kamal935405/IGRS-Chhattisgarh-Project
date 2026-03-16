package com.verify.controller;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.controllers.ModelInitializer;
import com.verify.service.DataVerifyUserService;

@Controller
public class VerifyVendorController {

	@Autowired
	private ModelInitializer modelInitializer;

	@Autowired
	private DataVerifyUserService dataVerifyUserService;

	@GetMapping("vendorReport")
	public String vendorReport(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (model == null || uId == null)
			return "error";

		return "vendorReport";
	}

	@GetMapping("vendorHelp")
	@ResponseBody
	public String getHelpForVendorUser(@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict,
			@RequestParam(value = "month", required = false) String month, HttpServletRequest request) {

		String id = modelInitializer.getId(request);
		if (id == null) {
			return "error";
		}
		// This Will take Subdistrict and District as Args and return the Vendor Ids
		String vendorIdsByDistrictAndSubDitrict = dataVerifyUserService.getHelpForVendor(subDistrict, district);
		return vendorIdsByDistrictAndSubDitrict;

	}

	@PostMapping("vendorReportForTable")
	public String getVendorRportForTable(@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict,
			@RequestParam(value = "month", required = false) String month,
			@RequestParam(value = "vendorId") String vendorId, RedirectAttributes flashAttribute,
			HttpServletRequest request) throws ParseException {

		List<HashMap<String, String>> mapList = null;
		HttpSession session = request.getSession(false);
		String id = modelInitializer.getId(request);
		if (id == null) {
			return "error";
		}

		// Get The Subdistrict Name and Remove the "(" form subdistrct Subdistrict
		String[] onlySubdistrict = district.split("\\(");

		String date = null;
		// Get the month Which is Coming as a Part of Request and Reverse it
		if (month == null || month.isEmpty()) {

			LocalDate currentDate = LocalDate.now();
			date = currentDate.getMonthValue() + "-" + currentDate.getYear();
			System.err.println(currentDate.getMonth());
			System.err.println(currentDate.getYear());
		} else {
			String[] split = month.split("-");

			date = split[1] + "-" + split[0];
		}
		// It Will Take VendorId,Month,and subDistrict as Args
		// And Return a List of Hashmap Which Contain Users of Vendor

		try {
			mapList = dataVerifyUserService.getVendorUsersLogsByVendorId(vendorId, date, onlySubdistrict[0]);
			session.setAttribute("mapList", mapList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		flashAttribute.addFlashAttribute("vendorLogs", mapList);

		return "redirect:/vendorReport";
	}

	@GetMapping(value = "exportVendorsReport")
	public String exportVendorReport(HttpServletResponse response, HttpServletRequest request) throws IOException {
		HttpSession session = request.getSession(false);
		List<HashMap<String, String>> mapList = (List<HashMap<String, String>>) session.getAttribute("mapList");

		if (mapList == null || mapList.isEmpty() || mapList.size() == 0) {
			return "vendorReport";
		}
		dataVerifyUserService.downloadVendorReport(mapList, response);
		return null;
	}

	@GetMapping("vendorReportForTable")
	public String getVendorRportForTable() {
		return "vendorReport";
	}

}

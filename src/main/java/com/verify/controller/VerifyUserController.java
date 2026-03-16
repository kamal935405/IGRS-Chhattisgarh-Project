package com.verify.controller;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.controllers.ModelInitializer;
import com.ak.services.DataVerifyService;
import com.ak.utils.FileUtils;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;
import com.verify.service.DataVerifyUserService;

@Controller
public class VerifyUserController {

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private DataVerifyService dataVerifyService;
	@Autowired
	private DataVerifyUserService dataVerifyUserService;
	@Autowired
	private FileUtils fileUtils;

	// Note :- EndPoint
	@GetMapping(value = "addVerifyUser")
	public String addUploadUser(ModelMap model, HttpServletRequest request) {
		
		String uId = modelInitializer.getId(request);
		if (model == null || uId == null)
			return "error";
		model.addAttribute("VerifyUserForm", new VerifyUsers());
		if (uId.equals("root")) {
			model.addAttribute("verifyNewModule", "1");
			model.addAttribute("allVerifyUser", dataVerifyUserService.getAllVerifyUser());
		}

		return "addVerifyUser";
	}

	// Note :- EndPoint
	@PostMapping("/verifyUser")
	public String addQcUser(HttpServletRequest request, @ModelAttribute("VerifyUserForm") VerifyUsers verifyUser,
			ModelMap model, RedirectAttributes flashAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		// Validation

		if (verifyUser.getUserId() == null || verifyUser.getUserId().length() < 2) {
			flashAttributes.addFlashAttribute("msg", "Invalid UserId!");
			return "redirect:/addVerifyUser";
		}
		if (verifyUser.getDistrict() == null || verifyUser.getDistrict().isEmpty()) {
			flashAttributes.addFlashAttribute("msg", "District is mandatory!");
			return "redirect:/addVerifyUser";
		}

		if (verifyUser.getSubDistrict() == null || verifyUser.getSubDistrict().isEmpty()) {
			flashAttributes.addFlashAttribute("msg", "Sub-District is mandatory!");
			return "redirect:/addVerifyUser";
		}

		if (dataVerifyUserService.isQCUserIdExists(verifyUser.getUserId())) {// VIGRS
			flashAttributes.addFlashAttribute("msg", "This  UserId already exists!");
			return "redirect:/addVerifyUser";
		}

		// update by ankush >> who created the user
		verifyUser.setVendorId(uId);

		try {
			for (String district : verifyUser.getDistrict()) {
				for (String subDistrict : verifyUser.getSubDistrict()) {
					// get district from sub-district
					if(subDistrict.trim().isEmpty())
						continue;
					String tempDistrict = subDistrict.substring(subDistrict.indexOf("(") + 1, subDistrict.length() - 1);

					subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

					if (tempDistrict.equalsIgnoreCase(district)) {
						QCUserDistrict qCUserDistrict = new QCUserDistrict();
						qCUserDistrict.setDistrict(district);
						qCUserDistrict.setSubDistrict(subDistrict);
						qCUserDistrict.setUserId(verifyUser.getUserId());
						dataVerifyUserService.insertOrUpdateQCUserDistrict(qCUserDistrict); // VIGRS Method
					}
				}
			}
			// save in database
			dataVerifyUserService.insertOrUpdateUser(verifyUser); // VIGRS Method
		} catch (Exception ex) {
			// delete all data from QCUserDistrict
			dataVerifyUserService.deleteUserbyId(verifyUser.getUserId());
			flashAttributes.addFlashAttribute("msg", "Something wrong, Try again!");
			return "redirect:/addVerifyUser";
		}
		dataVerifyUserService.insertVerifyLogs("root", "Added New User with id with user " + verifyUser.getUserId()
				+ " district " + verifyUser.getDistrict() + " subDistrict " + verifyUser.getSubDistrict(), "", request); // VIGRS
																															// Method


		flashAttributes.addFlashAttribute("msg", "UserId is created successfully.");

		return "redirect:/addVerifyUser";
		 
	}

	@RequestMapping(value = "/verifyUserDashboard", method = RequestMethod.POST)
	public String verifyData(ModelMap model, HttpServletRequest request,
			@RequestParam(value = "subDistrict") String subDistrict, @RequestParam(value = "district") String district,
			@RequestParam(value = "userId") String userId) throws UnknownHostException, SocketException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (uId.equals("root")) {
			//model.addAttribute("allVerifyUser", dataVerifyUserService.getAllVerifyUser());
			if (subDistrict.contains("(")) {
				subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
			}
			
			model.addAttribute("allData",
					dataVerifyService.getAllPendingDistrictsWithAssignUser(district, subDistrict, userId));
			 
		}

		return null;
	}

	@RequestMapping(value = "/generateLogsReportForQC", method = RequestMethod.GET)
	@ResponseBody
	public String generateLogsReportForQc(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("userId") String userId) {

		@SuppressWarnings("unchecked")
		ArrayList<VerifyLog> logsByUserIdQc = (ArrayList<VerifyLog>) request.getSession(false)
				.getAttribute("logsByUserIdQc");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		if (logsByUserIdQc != null) {
			fileUtils.generateLogsReportForTesting(logsByUserIdQc, location, response);
			request.getSession().removeAttribute("logsByUserIdQc");
		} else {
			fileUtils.generateLogsReportForTesting(dataVerifyUserService.generateLogsReportByUserIdForTesting(userId),
					location, response);
		}

		return null;
	}

	@RequestMapping(value = "/generateLogsReportForUpdate", method = RequestMethod.GET)
	@ResponseBody
	public String generateLogsReportForUpdate(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("userId") String userId) {

		@SuppressWarnings("unchecked")
		List<UpdateTrackLogs> logs = (List<UpdateTrackLogs>) request.getSession(false).getAttribute("updateLogsByDate");
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (logs != null) {
			fileUtils.generateLogsReportForTestingUpdate(logs, location, response);
			request.getSession(false).removeAttribute("updateLogsByDate");

		} else {
			fileUtils.generateLogsReportForTestingUpdate(
					dataVerifyUserService.generateLogsReportByUserIdForTestingUpdate(userId), location, response);
		}
		return null;
	}

}
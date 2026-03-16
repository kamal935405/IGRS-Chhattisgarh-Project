package com.upload.controller;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.controllers.CommonController;
import com.ak.controllers.FileController;
import com.ak.controllers.ModelInitializer;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.DistrictService;
import com.ak.services.UserService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUserDistrict;
import com.upload.modals.UploadUsers;
import com.upload.service.DataUploadUserService;

@Controller
public class UploadUserController {

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;
	@Autowired
	private UserService userService;
	@Autowired
	private DataUploadUserService dataUploadUserService;
	@Autowired
	FileController fileController;
	@Autowired
	Utils utils;
	@Autowired
	FileUtils filesUtils;
	@Autowired
	Keys keys;
	@Autowired
	CommonController commonController;
	@Autowired
	DistrictService districtService;

	@RequestMapping(value = "/logsUploadUser", method = RequestMethod.GET)
	public String logsUploadUser(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users user = userService.getUserDetails(uId);
		// Get Authority
		model = commonController.getAuthority(model, user);
		model = modelInitializer.initializeModel(model, request);
		String officeLevel = commonService.getOfficeLevelByUserId(uId);
		model.addAttribute("userId", uId);
		if (officeLevel.equals("Headquarters / Head Office"))
			model.addAttribute("allDistricts", commonService.getAllDistricts());
		else if (officeLevel.equals("District Registrar Office")) {
			model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
		} else if (officeLevel.equals("Deputy Registrar Office")) {
			model.addAttribute("allDistricts", dataUploadUserService.getAllDistricts(uId));
		}

		if ((commonService.getUserTypeByUserId(uId).equals("User") && uId.contains("UploadUser")
				&& userService.getUserDetails(uId).getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root")
						&& userService.getUserDetails(uId).getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		return "logsUploadUser";
	}

	@RequestMapping(value = "/logsUploadUser", method = RequestMethod.POST)
	public String logsUploadUser(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			@RequestParam String toDate, @RequestParam String fromDate) {
		String user1 = "";
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users user = userService.getUserDetails(uId);
		// Get Authority
		model = commonController.getAuthority(model, user);
		model = modelInitializer.initializeModel(model, request);
		if (userId.equals("Select")) {
			model.addAttribute("msg", "Please Select User!");
		} else {
			if (userId.contains("(")) {
				user1 = userId.substring(0, userId.lastIndexOf("("));
			} else {
				user1 = userId;
			}

			List<UploadLog> logs;
			if (fromDate.equalsIgnoreCase("") || toDate.equalsIgnoreCase("")) {
				logs = dataUploadUserService.retrieveLogsAsLimit(user1, 500);
 
			} else {

//upload DB
				logs = dataUploadUserService.retrieveLogsByDate(user1, fromDate, toDate);
				request.getSession(false).setAttribute("logsByUserId", logs);
			}
			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);

			}
		}
		String officeLevel = commonService.getOfficeLevelByUserId(uId);
		if (officeLevel.equals("Headquarters / Head Office"))
			model.addAttribute("allDistricts", commonService.getAllDistricts());
		else if (officeLevel.equals("District Registrar Office")) {
			model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
		} else if (officeLevel.equals("Deputy Registrar Office")) {
			model.addAttribute("allDistricts", dataUploadUserService.getAllDistricts(uId));
		}

		if ((commonService.getUserTypeByUserId(uId).equals("User") && uId.contains("UploadUser")
				&& userService.getUserDetails(uId).getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root")
						&& userService.getUserDetails(uId).getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		return "logsUploadUser";

	}

	@RequestMapping(value = "/UploadUser", method = RequestMethod.POST)
	public String UploadUser(HttpServletRequest request, @ModelAttribute("uploadUserForm") UploadUsers uploadUser,
			ModelMap model, @RequestParam(value = "subDistrict", required = false) String[] subDistrict,
			@RequestParam(value = "district", required = false) String districts, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users user = userService.getUserDetails(uId);
		// Get Authority
		model = commonController.getAuthority(model, user);
		// Validation
		if (districts == null) {
			flashAttributes.addFlashAttribute("msg", "District is mandatory!");
		} else if (subDistrict == null) {
			flashAttributes.addFlashAttribute("msg", "Sub-District is mandatory!");
		} else if (dataUploadUserService.isUploadUserIdExists(uploadUser.getUserId()))
			flashAttributes.addFlashAttribute("msg", "This  UserId already exists!");
		else if (uploadUser.getUserType().equals(" ") || uploadUser.getUserType() == null)
			flashAttributes.addFlashAttribute("msg", "User Type cannot be null");
		else {
			dataUploadUserService.insertOrUpdateUser(uploadUser);

			UploadUserDistrict uploadUserDistrict = new UploadUserDistrict();
			String[] subDistricts = request.getParameterValues("subDistrict");
			for (String subDistrict1 : subDistricts) {
				uploadUserDistrict.setDistrict(districts);
				uploadUserDistrict.setSubDistrict(subDistrict1.substring(0, subDistrict1.lastIndexOf("(")));
				uploadUserDistrict.setUserId(uploadUser.getUserId());
				dataUploadUserService.insertOrUpdateUploadUserDistrict(uploadUserDistrict);
				dataUploadUserService.insertUploadLogs(uId, "Added New User with id with user " + uploadUser.getUserId()
						+ " district " + districts + " subDistrict " + subDistrict1, "", "", request);

			}
			if ((commonService.getUserTypeByUserId(uId).equals("User") && uId.contains("UploadUser")
					&& userService.getUserDetails(uId).getOfficeLevel().equals("District Registrar Office"))
					|| (uId.equals("root")
							&& userService.getUserDetails(uId).getOfficeLevel().equals("Headquarters / Head Office"))) {
				model.addAttribute("uploadModule", "1");
				model.addAttribute("uploadDistrictAdmin", "1");
			}

			flashAttributes.addFlashAttribute("msg", "UserId is created successfully.");
			dataUploadUserService.insertUploadLogs(uId,
					"Added New User with id with user +" + uploadUser.getUserId() + "", "", "", request);

		}
		return "redirect:/addUploadUser";
	}

	@RequestMapping(value = "/logsUploadUserwithdoc", method = RequestMethod.POST)
	public String logsUploadUserwithdoc(ModelMap model, HttpServletRequest request,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("fileNo") String fileNo) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users user = userService.getUserDetails(uId);
		// Get Authority
		model = commonController.getAuthority(model, user);
		model = modelInitializer.initializeModel(model, request);

		if (district.equals("Select") || subDistrict.equals("Select") || fileNo.equals("")) {
			model.addAttribute("msg", "Please Select District,SubDistrict and  Enter Document No.!");
		} else {

			List<UploadLog> logs = dataUploadUserService.retrieveLogsByDoc(district, subDistrict, fileNo);

			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);
				request.getSession(false).setAttribute("logsByUserId", logs);
			}
		}
		String officeLevel = commonService.getOfficeLevelByUserId(uId);
		if (officeLevel.equals("Headquarters / Head Office"))
			model.addAttribute("allDistricts", commonService.getAllDistricts());
		else if (officeLevel.equals("District Registrar Office")) {
			model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
		} else if (officeLevel.equals("Deputy Registrar Office")) {
			model.addAttribute("allDistricts", dataUploadUserService.getAllDistricts(uId));
		}

		if ((commonService.getUserTypeByUserId(uId).equals("User") && uId.contains("UploadUser")
				&& userService.getUserDetails(uId).getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root")
						&& userService.getUserDetails(uId).getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		return "logsUploadUser";
	}

	@RequestMapping(value = "/getUploadHelp", method = RequestMethod.GET)
	public String getUploadHelp(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("help") String help, @RequestParam("key") String key, @RequestParam("value") String value)
			throws IOException {
		String uId = modelInitializer.getId(request);
		PrintWriter out = response.getWriter();
		String helpBox = dataUploadUserService.getUploadHelp(help, key, value, uId);
		out.println(helpBox);
		return null;
	}

	@RequestMapping(value = "/UploadLogin", method = RequestMethod.GET)
	public String UploadUser(HttpServletRequest request, HttpServletResponse response) throws IOException {

		int iTotalChars = 4;
		int iHeight = 40;
		int iWidth = 120;
		Font fntStyle1 = new Font("Arial", Font.BOLD, 30);
		Random randChars = new Random();
		String sImageCode = (Long.toString(Math.abs(randChars.nextLong()), 36)).substring(0, iTotalChars);
		BufferedImage biImage = new BufferedImage(iWidth, iHeight, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2dImage = (Graphics2D) biImage.getGraphics();
		g2dImage.setColor(Color.white);
		int iCircle = 15;
		for (int i = 0; i < iCircle; i++) {
			g2dImage.setColor(new Color(randChars.nextInt(255), randChars.nextInt(255), randChars.nextInt(255)));
		}
		g2dImage.setFont(fntStyle1);
		for (int i = 0; i < iTotalChars; i++) {
			g2dImage.setColor(new Color(randChars.nextInt(255), randChars.nextInt(255), randChars.nextInt(255)));
			if (i % 2 == 0) {
				g2dImage.drawString(sImageCode.substring(i, i + 1), 25 * i, 24);
			} else {
				g2dImage.drawString(sImageCode.substring(i, i + 1), 25 * i, 35);
			}
		}

		File outputfile = new File(
				request.getServletContext().getRealPath("\\") + "\\staticResources\\images\\captcha1.jpg");

		ImageIO.write(biImage, "jpg", outputfile);
		g2dImage.dispose();
		HttpSession session = request.getSession();
		session.setAttribute("captchasecurity", sImageCode);
		System.out.println("Upload Captcha:- " + sImageCode);
		return "temp/uploadLogin";
	}

	@RequestMapping(value = "/Uploadlogin", method = RequestMethod.POST)
	public String Uploadlogin(ModelMap model, HttpServletRequest request, HttpServletResponse res,
			@RequestParam("userId") String userId, @RequestParam("password") String password,
			@RequestParam("captcha") String captcha) throws IOException {
		HttpSession session = request.getSession();

		if (request.getHeader("x-forwarded-for") == null) {
			session.setAttribute("ip", request.getRemoteAddr());
		}
		if (session.getAttribute("captchasecurity").equals(captcha)) {
			String flage = dataUploadUserService.authUploadUser(userId, password);
			if (flage.equals("Success")) {
				String mac = null;
				String userAgent = null;

				String remoteip = request.getRemoteAddr();

				if (remoteip.equals("0:0:0:0:0:0:0:1")) {
					mac = Utils.getMacAddress();
				} else {
					mac = Utils.getClientMACAddress(remoteip);
				}

				userAgent = request.getHeader("user-agent");
				session.setAttribute("uUploadBean", dataUploadUserService.getUploadUserBean(userId));
				session.setAttribute("mac", mac);
				session.setAttribute("userAgent", userAgent);
				dataUploadUserService.insertUploadLogs(userId, "1", "", "", request);
				return "redirect:/retrieveTUFile";
			} else {
				if (flage.equals("Disabled"))
					model.addAttribute("msg", "Your UserId has been disabled<br>Contact your Administrator");
				else
					model.addAttribute("msg", "Wrong UserId/Password");

				UploadUser(request, res);
				return "temp/uploadLogin";
			}
		}
		model.addAttribute("msg", "Invalid Captcha");
		UploadUser(request, res);
		return "temp/uploadLogin";
	}

	@RequestMapping(value = "/generateLogsReportForDataEntry", method = RequestMethod.GET)
	public String generateLogsReport(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("userId") String userId) {

		@SuppressWarnings("unchecked")
		ArrayList<UploadLog> logs = (ArrayList<UploadLog>) request.getSession(false).getAttribute("logsForDataEntry");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (logs == null) {
			filesUtils.generateLogsReportForDataEntry(commonService.generateLogsReportByUserIdForDataEntry(userId),
					location, response);

		} else {
			filesUtils.generateLogsReportForDataEntry(logs, location, response);
			request.getSession().removeAttribute("logsForDataEntry");
		}
		return null;
	}

	@RequestMapping(value = "/generateLogsByUserId", method = RequestMethod.GET)
	public String generateLogsByUserId(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("userId") String userId) {
		@SuppressWarnings("unchecked")
		ArrayList<UploadLog> logByUserId = (ArrayList<UploadLog>) request.getSession(false)
				.getAttribute("logsByUserId");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		if (logByUserId != null) {
			filesUtils.generateLogsReportForDataEntry(logByUserId, location, response);
			request.getSession().removeAttribute("logsByUserId");
		} else {
			filesUtils.generateLogsReportForDataEntry(commonService.generateLogsReportByUserIdForDataEntry(userId),
					location, response);
		}

		return null;
	}

}
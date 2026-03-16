package com.ak.controllers;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.beans.UserBean;
import com.ak.beans.UserVerifyBean;
import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Sarguja;
import com.ak.modals.Users;
import com.ak.services.CheckService;
import com.ak.services.CommonService;
import com.ak.services.DataVerifyService;
import com.ak.services.DistrictService;
import com.ak.services.UserService;
import com.ak.utils.FileUtils;
import com.ak.utils.FileUtilsTemp;
import com.ak.utils.Utils;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;
import com.verify.service.DataVerifyUserService;

//import org.apache.log4j.Level;
//import org.apache.log4j.Logger;

@Controller
public class QCUserController {

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;

	@Autowired
	private CheckService checkService;

	@Autowired
	private UserService userService;

	@Autowired
	FileController fileController;
	@Autowired
	Utils utils;
	@Autowired
	private FileUtils fileUtils;
	@Autowired
	Keys keys;
	@Autowired
	CommonController commonController;
	@Autowired
	DistrictService districtService;
	@Autowired
	DataVerifyService dataVerifyService;

	@Autowired
	private FileUtilsTemp fileUtilsTemp;
	@Autowired
	private DataVerifyUserService dataVerifyUserService;

	/*
	 * Update by :kamal date:-08/12/2021
	 */

	@RequestMapping(value = "/logsQCUser", method = RequestMethod.GET)
	public String logsQCUser(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("QCUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}
		model.addAttribute("url1", "logsVerifyUser");
		model.addAttribute("url2", "logsQCUserwithdoc");
		return "logsQCUser";
	}

	/*
	 * Update by :kamal date:-08/12/2021
	 */
	@RequestMapping(value = "/logsVerifyUser", method = RequestMethod.POST)
	public String logsQCUser(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			@RequestParam String toDate, @RequestParam String fromDate) {

		String user1 = "";
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (userId.equals("Select")) {
			model.addAttribute("msg", "Please Select User!");
		} else {
			if (userId.contains("(")) {
				user1 = userId.substring(0, userId.lastIndexOf("("));
			} else {
				user1 = userId;
			}

			List<?> logs;
			if (fromDate.equalsIgnoreCase("") || toDate.equalsIgnoreCase("")) {
				logs = dataVerifyUserService.retrieveLogsAsLimitForQC(user1, 500);

			} else {

				logs = dataVerifyUserService.retrieveLogsByDateForQcUser(user1, fromDate, toDate);
				request.getSession(false).setAttribute("logsByUserIdQc", logs);
			}

			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);
				model.addAttribute("logsMain", 1);

			}
		}

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("QCUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}
		model.addAttribute("url1", "logsVerifyUser");
		model.addAttribute("url2", "logsQCUserwithdoc");
		return "logsQCUser";

	}

	@RequestMapping(value = "/addVerifyUser1", method = RequestMethod.GET)
	public String addUploadUser(ModelMap model, HttpServletRequest request)
			throws UnknownHostException, SocketException {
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

	@RequestMapping(value = "/verifyUserDashboard1", method = RequestMethod.POST)
	public String verifyData(ModelMap model, HttpServletRequest request,
			@RequestParam(value = "subDistrict") String subDistrict, @RequestParam(value = "district") String district,
			@RequestParam(value = "userId") String userId) throws UnknownHostException, SocketException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (uId.equals("root")) {
			model.addAttribute("allVerifyUser", dataVerifyUserService.getAllVerifyUser());
			if (subDistrict.contains("(")) {
				subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
			}
			model.addAttribute("allData",
					dataVerifyService.getAllPendingDistrictsWithAssignUser(district, subDistrict, userId));
		}

		return null;
	}

	@RequestMapping(value = "/verifyUser1", method = RequestMethod.POST)
	public String QCUser(HttpServletRequest request, @ModelAttribute("VerifyUserForm") VerifyUsers QCUser,
			ModelMap model, @RequestParam(value = "subDistrict", required = false) String[] subDistrict,
			@RequestParam(value = "district", required = false) String districts, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		// Validation
		if (districts == null) {
			flashAttributes.addFlashAttribute("msg", "District is mandatory!");
		} else if (subDistrict == null) {
			flashAttributes.addFlashAttribute("msg", "Sub-District is mandatory!");
		} else if (dataVerifyUserService.isQCUserIdExists(QCUser.getUserId()))
			flashAttributes.addFlashAttribute("msg", "This  UserId already exists!");
		else {
			dataVerifyUserService.insertOrUpdateUser(QCUser);

			QCUserDistrict QCUserDistrict = new QCUserDistrict();
			String[] subDistricts = request.getParameterValues("subDistrict");
			for (String subDistrict1 : subDistricts) {
				QCUserDistrict.setDistrict(districts);
				QCUserDistrict.setSubDistrict(subDistrict1.substring(0, subDistrict1.lastIndexOf("(")));
				QCUserDistrict.setUserId(QCUser.getUserId());
				dataVerifyUserService.insertOrUpdateQCUserDistrict(QCUserDistrict);
				dataVerifyUserService.insertVerifyLogs("root", "Added New User with id with user " + QCUser.getUserId()
						+ " , " + districts + " , " + subDistrict1, "", request);
			}

			flashAttributes.addFlashAttribute("msg", "UserId is created successfully.");

		}
		return "redirect:/addVerifyUser";
	}

	@RequestMapping(value = "verifyUserDashboard", method = RequestMethod.GET)
	public String verifyUserDashboard(ModelMap model, HttpServletRequest request) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");

		String uId = user.getUserId();
		if (uId == null || user.getVerify() == false)
			return "error";

		model = modelInitializer.initializeModel(model, request);
		return "verifyUserDashboard";
	}

	@RequestMapping(value = "qcUserHome", method = RequestMethod.GET)
	public String qcUserHome(ModelMap model, HttpServletRequest request) {
		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");

		String uId = user.getUserId();
		// log.log(Level.INFO, "USER ID FOUND " + uId);
		if (uId == null) {
			// log.log(Level.INFO, "USER ID NOT FOUND ");
			return "error";
		}

		ArrayList<String> allDistricts = new ArrayList<>();
		model = modelInitializer.getSubDistrictObject(model, "subDistrict");
		if (uId == "root") {
			allDistricts = dataVerifyUserService.getAllDistricts(uId);
		} else {
			allDistricts = dataVerifyUserService.getAllDistricts(uId);
			model.addAttribute("subDistricts", dataVerifyUserService.getSubDistrictOfVerifyUserByUId(uId));
		}

		if (allDistricts != null) {
			model.addAttribute("districts", allDistricts);
		} else {
			model.addAttribute("districts", "data not found");
		}

		boolean incorrectPermission = dataVerifyUserService.checkIncorrectDataPermission(uId);
		if (incorrectPermission) {
			model.addAttribute("incorrectDataEntry", "1");
		}

		model.addAttribute("userTest", "1");
		return "qcUser/retrieve";
	}

	/*
	 * Update:- kamal date:-01/02/2022 Api note:- adding Reject file status=R. if
	 * user select Reject form drop down
	 */
	@RequestMapping(value = "qcUserHome", method = RequestMethod.POST)
	public String qcUserHome1(ModelMap model, HttpServletRequest request, @RequestParam String district,
			@RequestParam String subDistrict, @RequestParam String rejectFile, RedirectAttributes redirectAttributes) {

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		List<Map<String, String>> list = new ArrayList<>();

		String uId = user.getUserId();
		if (uId == null)
			return "error";
		ArrayList<String> allDistricts = dataVerifyUserService.getAllDistricts(uId);

		model.addAttribute("districts", allDistricts);

		if (district.equals("") || district.equals("Select") || subDistrict.equals("")
				|| subDistrict.equals("Select")) {
			redirectAttributes.addFlashAttribute("msg", "Please select district & sub-district");
			return "redirect:/qcUserHome";
		}

		/// temp data
		model = modelInitializer.getSubDistrictObject(model, "subDistrict");
		if (rejectFile.equals("Reject")) {
			list = dataVerifyService.getAllDataByDistrictAndsubDistrictForReject(district, subDistrict, "R");
		} else {
			list = dataVerifyService.getAllDataByDistrictAndsubDistrict(district, subDistrict, "NP");
		}
		// For count per day
		String pattern = "dd-MM-yyyy";
		String timeStamp = new SimpleDateFormat(pattern).format(new Date());
		Long countPerDay = dataVerifyUserService.verifyUserWorkPerDay(district, timeStamp, subDistrict, uId);

		// dataVerifyUserService.insertVerifyLogs(uId,
		// "Search data of " + district + " , " + subDistrict, "", request);

		if (list == null || list.isEmpty()) {
			redirectAttributes.addFlashAttribute("msg", "No record found !");
			return "redirect:/qcUserHome";
		}

		boolean incorrectPermission = dataVerifyUserService.checkIncorrectDataPermission(uId);
		if (incorrectPermission) {
			model.addAttribute("incorrectDataEntry", "1");
		}
		model.addAttribute("records", list);
		model.addAttribute("userTest", "1");
		model.addAttribute("countPerDay", countPerDay);
		return "qcUser/retrieve";
	}

	/*
	 * Update by :kamal date:-08/12/2021
	 */
	@RequestMapping(value = "/logsQCUserwithdoc", method = RequestMethod.POST)
	public String logsQCUserwithdoc(ModelMap model, HttpServletRequest request,
			@RequestParam("district") String district,

			@RequestParam("subDistrict") String subDistrict, @RequestParam("fileNo") String fileNo) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		request.getSession(false).setAttribute("FileNoForQC", fileNo);
		if (district.equals("Select") || subDistrict.equals("Select") || fileNo.equals("")) {
			model.addAttribute("msg", "Please Select District,SubDistrict and  Enter Document No.!");
		} else {

			ArrayList<VerifyLog> logs = dataVerifyUserService.retrieveLogsByDocForQcUser(district, subDistrict, fileNo);

			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);
				request.getSession(false).setAttribute("logsByUserIdQc", logs);
				model.addAttribute("logsMain", 1);

			}
		}

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("QCUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}
		model.addAttribute("url1", "logsVerifyUser");
		model.addAttribute("url2", "logsQCUserwithdoc");
		return "logsQCUser";
	}

	@RequestMapping(value = "/getVerifyUserHelp", method = RequestMethod.GET)
	public String getVerifyHelp(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("help") String help,

			@RequestParam("key") String key, @RequestParam("value") String value) throws IOException {
		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = "";
		if (user == null) {
			{
				uId = modelInitializer.getId(request);
				if (uId == null)
					return "error";
			}
		} else {
			uId = user.getUserId();
			if (uId == null)
				return "error";
		}

		PrintWriter out = response.getWriter();
		String helpBox = dataVerifyUserService.getUploadHelp(help, key, value, uId);
		out.println(helpBox);
		return null;
	}

	@RequestMapping(value = "verifyLogin", method = RequestMethod.GET)
	public String QCUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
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
				request.getServletContext().getRealPath("\\") + "\\staticResources\\images\\captcha2.jpg");

		ImageIO.write(biImage, "jpg", outputfile);
		g2dImage.dispose();
		HttpSession session = request.getSession();
		session.setAttribute("captchaVerifySecurity", sImageCode);
		return "verifyLogin";
	}

	@RequestMapping(value = "/verifyLogin", method = RequestMethod.POST)
	public String verifyLogin(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,

			@RequestParam("password") String password, @RequestParam("captcha") String captcha) {
		HttpSession session = request.getSession();

		if (request.getHeader("x-forwarded-for") == null) {
			session.setAttribute("ip", request.getRemoteAddr());
		}
		if (session.getAttribute("captchaVerifySecurity").equals(captcha)) {

			/// for testing add password
			String flage = dataVerifyUserService.authQCUser(userId, password);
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
				session.setAttribute("uUploadBean", dataVerifyUserService.getQCUserBean(userId));
				session.setAttribute("mac", mac);
				session.setAttribute("userAgent", userAgent);
				dataVerifyUserService.insertVerifyLogs(userId, "1", "", request);
				return "redirect:/qcUserHome";
			} else {
				if (flage.equals("Disabled"))
					model.addAttribute("msg", "Your UserId has been disabled<br>Contact your Administrator");
				else
					model.addAttribute("msg", "Wrong UserId/Password");
				return "redirect:/verifyLogin";
			}
		}

		model.addAttribute("msg", "Invalid Captcha");
		return "redirect:/verifyLogin";
	}

	@RequestMapping(value = "/viewFileForVerify", method = RequestMethod.GET)
	public String viewFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("id") String id, @RequestParam("sno") String sno, @RequestParam("prFlage") String prFlage,
			@RequestParam("name") String name, ModelMap model) throws IOException {

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = user.getUserId();
		if (uId == null)
			return "error";

		model = modelInitializer.getSubDistrictObject(model, subDistrict);
		PrintWriter out = response.getWriter();
		String count = null;
		String location = null;
		String webLocation = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (prFlage != null && prFlage.equals("null")) {

			/*--------------------------- For District-------------------------- */
			if (name.equals("District")) {
				location = commonService.getLocation(id, subDistrict, district, "fileId");
			}
			/*--------------------------- For SubDistrict-------------------------- */
			if (name.equalsIgnoreCase("SubDistrict"))
				if (sno.equals("0") || sno.equals("") || sno.equals("null"))
					location = commonService.getLocation(id, subDistrict, district, "fileId");
				else
					location = commonService.getLocation(Integer.parseInt(sno), subDistrict, district, "sno");

			count = fileUtils.viewFile(id + ".pdf", webLocation, location, modelInitializer.getId(request) + ",v",
					false);

			out.println(id + "<@>" + count);
		} else {

			location = commonService.getLocation(Integer.parseInt(sno), subDistrict, district, "sno");
			fileUtils.viewFile(id, webLocation, location, modelInitializer.getId(request), false);

			out.print(id);
		}

		request.getSession(false).setAttribute("fileIdBySession", id);
// 6 -> Viewed File of 
		dataVerifyUserService.insertVerifyLogs(uId, "6  " + district + ",  " + subDistrict, id, request);

		return null;

	}

	/// retrieve data
	@RequestMapping(value = "/updateFileForVerify", method = RequestMethod.POST)
	public @ResponseBody Map<String, Object> updateFileForVerify(ModelMap model, HttpServletResponse response,
			HttpServletRequest request, @RequestParam("sno") String sno, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, RedirectAttributes flashAttributes)
			throws IOException, IllegalAccessException, InvocationTargetException {

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = user.getUserId();
		if (uId == null)
			return null;

		Map<String, Object> map = new HashMap<String, Object>();

		List<Balod> balod = new ArrayList<>();
		if (district.equals("Balod")) {
			ArrayList<Balod> records = new ArrayList<Balod>();
			records = districtService.retrieveBalodRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("BalodaBazar")) {
			ArrayList<BalodaBazar> records = new ArrayList<BalodaBazar>();

			records = districtService.retrieveBalodaBazarRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				
				balod.add(balodData);
				
			}
		} else if (district.equals("Bastar")) {
			ArrayList<Bastar> records = new ArrayList<Bastar>();

			records = districtService.retrieveBastarRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Bemetara")) {
			ArrayList<Bemetara> records = new ArrayList<Bemetara>();

			records = districtService.retrieveBemetaraRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Bilaspur")) {
			ArrayList<Bilaspur> records = new ArrayList<Bilaspur>();

			records = districtService.retrieveBilaspurRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Dantewada")) {
			ArrayList<Dantewada> records = new ArrayList<Dantewada>();

			records = districtService.retrieveDantewadaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Dhamtari")) {
			ArrayList<Dhamtari> records = new ArrayList<Dhamtari>();

			records = districtService.retrieveDhamtariRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Durg")) {
			ArrayList<Durg> records = new ArrayList<Durg>();

			records = districtService.retrieveDurgRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Gariyaband")) {
			ArrayList<Gariyaband> records = new ArrayList<Gariyaband>();

			records = districtService.retrieveGariyabandRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("JanjgirChampa")) {
			ArrayList<JanjgirChampa> records = new ArrayList<JanjgirChampa>();

			records = districtService.retrieveJanjgirChampaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Jashpur")) {
			ArrayList<Jashpur> records = new ArrayList<Jashpur>();

			records = districtService.retrieveJashpurRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Kanker")) {
			ArrayList<Kanker> records = new ArrayList<Kanker>();

			records = districtService.retrieveKankerRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Kawardha")) {
			ArrayList<Kawardha> records = new ArrayList<Kawardha>();

			records = districtService.retrieveKawardhaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Korba")) {
			ArrayList<Korba> records = new ArrayList<Korba>();

			records = districtService.retrieveKorbaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Koriya")) {
			ArrayList<Koriya> records = new ArrayList<Koriya>();

			records = districtService.retrieveKoriyaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Mahasamund")) {
			ArrayList<Mahasamund> records = new ArrayList<Mahasamund>();

			records = districtService.retrieveMahasamundRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Mungeli")) {
			ArrayList<Mungeli> records = new ArrayList<Mungeli>();

			records = districtService.retrieveMungeliRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Raigarh")) {
			ArrayList<Raigarh> records = new ArrayList<Raigarh>();

			records = districtService.retrieveRaigarhRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Raipur")) {
			ArrayList<Raipur> records = new ArrayList<Raipur>();

			records = districtService.retrieveRaipurRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Rajnandgaon")) {
			ArrayList<Rajnandgaon> records = new ArrayList<Rajnandgaon>();

			records = districtService.retrieveRajnandgaonRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Sarguja")) {
			ArrayList<Sarguja> records = new ArrayList<Sarguja>();

			records = districtService.retrieveSargujaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		}

		/*
		 * dataVerifyUserService.insertVerifyLogs(uId, "Retrieve for update  " + district +
		 * " , " + subDistrict , balod.get(0).getFileId(), request);
		 */
		map.put("department", balod);
		return map;
	}

	@RequestMapping(value = "/deletePageForVerify", method = RequestMethod.POST)
	public @ResponseBody String deletePage(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("type") String type,
			@RequestParam("fileId") String fileId, @RequestParam("pageNo") String pageNo,
			RedirectAttributes flashAttributes) throws IOException {

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = user.getUserId();
		if (uId == null)
			return null;
		String flage = "false";

		fileUtils.deletePage(request.getServletContext().getRealPath("\\") + "\\staticResources\\pdfs\\",
				districtService.getLocation(fileId, district, type), fileId, pageNo);

		// For Page Count in File
		int count = FileUtils.pageCount(fileId + ".pdf", districtService.getLocation(fileId, district, type));
		districtService.updateTotalPage(district, type, fileId, count);

		dataVerifyUserService.insertVerifyLogs(uId, "Deleted File page no " + pageNo + " of  " + district + ",  " + type,
				fileId, request);

		return flage;
	}

	@RequestMapping(value = "/addPageForVerify", method = RequestMethod.POST)
	public @ResponseBody String addPageForVerify(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, @RequestParam("district") String district, @RequestParam("type") String type,
			@RequestParam("autoPPONo") String autoFileNo, @RequestParam("pageNoAdd") String pageNoAdd,
			@RequestParam("newPage") MultipartFile newPage, RedirectAttributes flashAttributes) throws IOException {

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = user.getUserId();
		if (uId == null)
			return null;

		boolean flage = false;

		flage = fileUtilsTemp.addPage(districtService.getLocation(autoFileNo, district, type), autoFileNo, newPage,
				district, pageNoAdd);

		// For Page Count in File
		int count = FileUtils.pageCount(autoFileNo + ".pdf", districtService.getLocation(autoFileNo, district, type));
		districtService.updateTotalPage(district, type, autoFileNo, count);

		if (flage)
			dataVerifyUserService.insertVerifyLogs(uId,
					"Add File page " + pageNoAdd + "  of  " + district + ",  " + type, autoFileNo, request);
		else {
			dataVerifyUserService.insertVerifyLogs(uId,
					"Failed.. Trying to add page in mid File page " + pageNoAdd + "  of  " + district + ",  " + type,
					autoFileNo, request);
		}
		return String.valueOf(flage);
	}

	@RequestMapping(value = "/approveFileForVerify", method = RequestMethod.POST)
	public @ResponseBody String approveFile(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("ApproveForm") DocumentApproved documentApproved, RedirectAttributes flashAttributes)
			throws IOException {

		Balod b = (Balod) request.getSession(false).getAttribute("data");

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = user.getUserId();
		if (uId == null)
			return null;

		documentApproved.setUserId(uId);
		String	path = commonService.getLocation(documentApproved.getFileNum(), documentApproved.getType(), documentApproved.getDistrict(), "fileId");
		if (!b.getStatus().equals("A")) {
			districtService.setVerified(documentApproved.getFileNum(), "P", documentApproved.getType(), uId,
					documentApproved.getDistrict(), Utils.getDate(),path,"","");
		} else {
			districtService.setVerifiedByIncorrectDataEntry(documentApproved.getFileNum(), documentApproved.getType(),
					uId, documentApproved.getDistrict(), Utils.getDate());
		}
		
		
		// districtService.updateFileLocation(documentApproved, path);

		districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);

		flashAttributes.addFlashAttribute("msg", "File Approve...");

		dataVerifyUserService.insertVerifyLogs(uId,
				"File " + documentApproved.getFileNum() + " Approve by " + uId + "  of "
						+ documentApproved.getDistrict() + ",  " + documentApproved.getType(),
				documentApproved.getFileNum(), request);

		return null;
	}

	@RequestMapping(value = "/rejectFileForVerify", method = RequestMethod.POST)
	public @ResponseBody String rejectFile(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("documentReject") DocumentReject documentReject, RedirectAttributes flashAttributes,
			@RequestParam("trackColumnsValue") String trackColumnsValue, @RequestParam("columnName") String columnName,
			@RequestParam("columnId") String columnId) throws IOException {
		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uId = user.getUserId();
		if (uId == null)
			return null;
		documentReject.setUserId(uId);
		////// reject track
		String[] columnsValue = trackColumnsValue.split(",");
		String[] columnNames = columnName.split(",");
		if (documentReject.getReasons().contains("Data Entry") && columnsValue.length != columnNames.length) {
			throw new RuntimeException("");
		}
		String	path = commonService.getLocation(documentReject.getFileNum(), documentReject.getType(), documentReject.getDistrict(), "fileId");
		districtService.setVerified(documentReject.getFileNum(), "NR", documentReject.getType(), uId,
				documentReject.getDistrict(), Utils.getDate(),path,documentReject.getComments(),documentReject.getReasons());

		
		// districtService.updateFileLocation(documentReject, path);

		districtService.insertOrUpdateDocumentRejectRecord(documentReject);

		flashAttributes.addFlashAttribute("msg", "File Rejected...");

		// reject track
		if (documentReject.getReasons().contains("Data Entry")) {
			dataVerifyService.dataVerifyRejectTrack(columnNames, columnsValue, columnId, documentReject);
		}
		dataVerifyUserService.insertVerifyLogs(
				uId, "File " + documentReject.getFileNum() + " Rejected by " + uId + "  of  "
						+ documentReject.getDistrict() + ",  " + documentReject.getType(),
				documentReject.getFileNum(), request);

		return null;
	}

	@RequestMapping(value = "/updateMetaDataForVerify", method = RequestMethod.POST, consumes = "application/json;charset=UTF-8", produces = "application/json;charset=UTF-8")
	public @ResponseBody String updateMetaData(HttpServletRequest request, @RequestBody Balod balod,
			RedirectAttributes flashAttributes) {
		/*
		 * String uId = modelInitializer.getId(request); if (uId == null) return
		 * "error";
		 */
		/*
		 * String[] ids = balod.getFileId().split(","); if(ids[0].equals(ids[1]))
		 * balod.setFileId(ids[1]);// set new file name
		 */
		/* String oldFileName = ids[0]; */

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uid = user.getUserId();
		if (uid == null)
			return "error";

		// update by kamal : changing pdf name if user change file id name while
		// approving file in qc module
	//	String filePath = null;
		String oldFileId = (String) request.getSession(false).getAttribute("fileIdBySession");

		if (!oldFileId.equals(balod.getFileId())) {
			String TempLocation = balod.getLocation();
		//	filePath = utils.generateFileLocation(balod.getSubDistrict());
			File source = new File(TempLocation + oldFileId + ".pdf");
			File destination;
			destination = new File(TempLocation + balod.getFileId() + ".pdf");

			if (source != null) {
				do {
					source.renameTo(destination);
				} while (!destination.exists());
			}
		}

		if (balod.getDateOfRegistration().contains("-"))
			if (balod.getDateOfRegistration().split("-")[2].length() == 2)
				balod.setDateOfRegistration(String.join("-", balod.getDateOfRegistration().split("-")[2],
						balod.getDateOfRegistration().split("-")[1], balod.getDateOfRegistration().split("-")[0]));

		request.getSession(false).setAttribute("data", balod);
		/*
		 * String partyName1 = modelInitializer.translte(balod.getPartyName1(), "en",
		 * "hi"); String partyName2 = modelInitializer.translte(balod.getPartyName2(),
		 * "en", "hi"); System.out.println(partyName1+","+partyName2);
		 * 
		 * balod.setPartyName1(partyName1); balod.setPartyName2(partyName2);
		 */

		boolean b = checkHindiMetaData(balod);
		if (b == true) {
			try {
				dataVerifyService.trackUpdateForVerifyUser(balod, uid);
			} catch (Exception ex) {
				System.out.println("Exception while track update record : " + ex.toString());
			}
			// modify repeated values update by ankush on 26-04-2022

			try {
				modifyrepeatedValues(balod);
			} catch (Exception e) {
				System.out.println("Exception while modify record : " + e.toString());

			}

			if (balod.getDistrict().equals("Balod")) {
				districtService.insertOrUpdateBalodRecord(balod);

				dataVerifyUserService.insertVerifyLogs(uid,
						"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(), balod.getFileId(),
						request);
				// For Approve
				try {
					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(balod.getSubDistrict());
					ModelMap model = null;
					HttpServletResponse response = null;
					approveFile(model, request, response, documentApproved, flashAttributes);
				} catch (IOException e) {
					e.printStackTrace();
				}

				return "Error";
			} else if (balod.getDistrict().equals("BalodaBazar")) {
				BalodaBazar copybean = new BalodaBazar();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}

				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Bastar")) {
				Bastar copybean = new Bastar();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Bemetara")) {
				Bemetara copybean = new Bemetara();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Bilaspur")) {
				Bilaspur copybean = new Bilaspur();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Dantewada")) {
				Dantewada copybean = new Dantewada();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Dhamtari")) {
				Dhamtari copybean = new Dhamtari();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Durg")) {
				Durg copybean = new Durg();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Gariyaband")) {
				Gariyaband copybean = new Gariyaband();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("JanjgirChampa")) {
				JanjgirChampa copybean = new JanjgirChampa();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Jashpur")) {
				Jashpur copybean = new Jashpur();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Kanker")) {
				Kanker copybean = new Kanker();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Kawardha")) {
				Kawardha copybean = new Kawardha();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ",  " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Korba")) {
				Korba copybean = new Korba();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ",  " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Koriya")) {
				Koriya copybean = new Koriya();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Mahasamund")) {
				Mahasamund copybean = new Mahasamund();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Mungeli")) {
				Mungeli copybean = new Mungeli();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);

					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}

				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Raigarh")) {
				Raigarh copybean = new Raigarh();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Raipur")) {
				Raipur copybean = new Raipur();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of " + balod.getDistrict() + ",  " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Rajnandgaon")) {
				Rajnandgaon copybean = new Rajnandgaon();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of " + balod.getDistrict() + ", " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else if (balod.getDistrict().equals("Sarguja")) {
				Sarguja copybean = new Sarguja();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					dataVerifyUserService.insertVerifyLogs(uid,
							"Update MetaData of  " + balod.getDistrict() + ",  " + balod.getSubDistrict(),
							balod.getFileId(), request);
					// For Approve
					try {
						DocumentApproved documentApproved = new DocumentApproved();
						documentApproved.setDistrict(balod.getDistrict());
						documentApproved.setFileNum(balod.getFileId());
						documentApproved.setType(balod.getSubDistrict());
						ModelMap model = null;
						HttpServletResponse response = null;
						approveFile(model, request, response, documentApproved, flashAttributes);
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (InvocationTargetException e) {
					e.printStackTrace();
				}
				return "Error";
			} else {
				return "Success";
			}
		} else
			flashAttributes.addFlashAttribute("msg", "Your Hindi Data contains English Character!");
		return "MetaError";

	}

	@RequestMapping(value = "getVerifyUserDetails", method = RequestMethod.GET)
	public String getVerifyUserDetails(HttpServletRequest request, ModelMap model,
			@RequestParam("assignId") String assignId, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, RedirectAttributes redirectAttributes) {

		if (assignId == null || assignId.equals("")) {
			redirectAttributes.addFlashAttribute("msg", "UserId not found");
			return "redirect:/verifyUserDashboard";
		}
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (!uId.equals("root")) {
			redirectAttributes.addFlashAttribute("msg", "You have not authorize");
			return "redirect:/verifyUserDashboard";
		}
		// model initialize for root

		List<Map<String, String>> verifyUserDetails = dataVerifyUserService.getVerifyUserDetails(district, subDistrict,
				assignId);

		if (verifyUserDetails == null || verifyUserDetails.isEmpty()) {
			redirectAttributes.addFlashAttribute("msg", "No record found");
			return "redirect:/verifyUserDashboard";
		}

		if (assignId.contains("("))
			assignId = assignId.substring(0, assignId.lastIndexOf("("));
		// return data
		model.addAttribute("allData", verifyUserDetails);
		model.addAttribute("district", district);
		model.addAttribute("subDistrict", subDistrict);
		model.addAttribute("userId", assignId);
		return "qcUser/verifyUserDetails";
	}

	@RequestMapping(value = "closeUpdateForm1", method = RequestMethod.GET)
	@ResponseBody
	public String closeUpdateForm1(HttpServletRequest request, @RequestParam("fileId") String fileId,
			@RequestParam("count") String count) {

		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");
		String uid = user.getUserId();
		if (uid == null)
			return "error";
		// Delete Split PDF
		String webLocation = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		File file = new File(webLocation + fileId + ".pdf");
		if (file.exists()) {
			file.delete();
		}
		String[] count1 = null;
		if (count.contains("\r\n")) {
			count1 = count.split("\r\n");
		}

		try {
			if (count1[0] != null || count1[0] != "") {
				for (int i = 1; i <= Integer.parseInt(count1[0]); i++) {
					File file1 = new File(webLocation + fileId + "@" + i + ".pdf");
					if (file1.exists()) {
						file1.delete();
					}
				}
			}
		} catch (Exception e) {
			System.out.println(e);
		}

		// dataVerifyUserService.insertVerifyLogs(uid, "Close update file form : " + fileId,
		// fileId, request);
		return "";
	}

	@RequestMapping(value = "disableVerifyUser", method = RequestMethod.GET)
	public String uploadUserDisable(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			@RequestParam("disable") String disable, RedirectAttributes flashAttributes) {

		if (userId == null || userId.equals("")) {
			return "error";
		}

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (!uId.equals("root")) {
			flashAttributes.addFlashAttribute("msg", "You have not authorize");
			return "redirect:/addVerifyUser";
		}
		boolean disable1=false;
		if(disable.equals("1")) {
			disable1=true;
			}
		
		dataVerifyUserService.deleteVerifyUser(userId, disable1);
		flashAttributes.addFlashAttribute("msg", "update success !");
		return "redirect:/addVerifyUser";
	}

	// update by ankush on 15-12-2021
	// access by only root
	@RequestMapping(value = "/updateLogsQcUser", method = RequestMethod.GET)
	public String updateLogsQcUser(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("QCUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}
		model.addAttribute("logTitle", "Update ");
		model.addAttribute("url1", "updateLogsVerifyUser");
		model.addAttribute("url2", "updateLogsQCUserwithdoc");

		return "logsQCUser";
	}

	// update by ankush on 15-12-2021
	// access by only root
	@RequestMapping(value = "/updateLogsVerifyUser", method = RequestMethod.POST)
	public String updateLogsVerifyUser(ModelMap model, HttpServletRequest request,
			@RequestParam("userId") String userId, @RequestParam String toDate, @RequestParam String fromDate) {

		String user1 = "";
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (userId.equals("Select")) {
			model.addAttribute("msg", "Please Select User!");
		} else {
			if (userId.contains("(")) {
				user1 = userId.substring(0, userId.lastIndexOf("("));
			} else {
				user1 = userId;
			}

			List<?> logs;
			if (fromDate.equalsIgnoreCase("") || toDate.equalsIgnoreCase("")) {
				logs = dataVerifyUserService.retrieveUpdateLogsAsLimitForQC(user1, 200);

			} else {
				logs = dataVerifyUserService.retrieveUpdateLogsByDateForQcUser(user1, fromDate, toDate);
				request.getSession(false).setAttribute("updateLogsByDate", logs);
			}

			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);
				model.addAttribute("userIdlogs", 1);

			}
		}

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("QCUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}
		model.addAttribute("logTitle", "Update ");
		model.addAttribute("url1", "updateLogsVerifyUser");
		model.addAttribute("url2", "updateLogsQCUserwithdoc");
		return "logsQCUser";

	}

	
	// update by ankush on 15-12-2021
	// access by only root
	@RequestMapping(value = "/updateLogsQCUserwithdoc", method = RequestMethod.POST)
	public String updateLogsQCUserwithdoc(ModelMap model, HttpServletRequest request,
			@RequestParam("district") String district,

			@RequestParam("subDistrict") String subDistrict, @RequestParam("fileNo") String fileNo) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (district.equals("Select") || subDistrict.equals("Select") || fileNo.equals("")) {
			model.addAttribute("msg", "Please Select District, SubDistrict and  Enter Document No.!");
		} else {

			List<UpdateTrackLogs> logs = dataVerifyUserService.retrieveUpdateLogsByDocForQcUser(district, subDistrict,
					fileNo);

			if (logs == null || logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);
				model.addAttribute("userIdlogs", 1);
				request.getSession(false).setAttribute("updateLogsByDate", logs);

			}
		}

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("QCUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}
		model.addAttribute("logTitle", "Update ");
		model.addAttribute("url1", "updateLogsVerifyUser");
		model.addAttribute("url2", "updateLogsQCUserwithdoc");
		return "logsQCUser";
	}

	public boolean checkHindiMetaData(Balod balod) {
		boolean b = false;
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getAddress1Hindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getAddress2Hindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getPartyName1Hindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getPartyName2Hindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getRelativeName1Hindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getRelativeName2Hindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getVillageNameHindi());
		if (!b)
			b = fileController.checkHindiCharacterInHindiColumn(balod.getWardNameHindi());
		return !b;
	}

	/*
	 * Created by: kamal Date:- 31-12-2021 Api note:- This method is used to
	 * generate logs report for Testing user (logs of sub manu)
	 * 
	 */

	@RequestMapping(value = "/generateLogsReportForQC1", method = RequestMethod.GET)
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
			fileUtils.generateLogsReportForTesting(commonService.generateLogsReportByUserIdForTesting(userId), location,
					response);
		}

		return null;
	}

	/*
	 * Created by: kamal Date:- 31-12-2021 Api note:- This method is used to
	 * generate logs report for Tracking in Testing Module
	 * 
	 */
	@RequestMapping(value = "/generateLogsReportForUpdate1", method = RequestMethod.GET)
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
					commonService.generateLogsReportByUserIdForTestingUpdate(userId), location, response);
		}

		return null;
	}

	/*
	 * Created by: kamal Date:- 31-12-2021 Api note:- This method is used to
	 * generate report for Verify User details in Testing Module Dashboard page
	 * 
	 */
	@RequestMapping(value = "/generateForUserDetails", method = RequestMethod.GET)
	public String generateForUserDetails(ModelMap model, HttpServletRequest request, HttpServletResponse response,

			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("userId") String userId) {

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
	//	dataVerifyUserService.generateLogsReportByUserIdForTesting(userId);
		List<Map<String, String>> verifyUserDetails = dataVerifyUserService.getVerifyUserDetails(district, subDistrict,
				userId);
		fileUtils.generateReportForVerifyDetails(verifyUserDetails, district, subDistrict, userId, location, response);
		return null;
	}

	@RequestMapping(value = "/updateVerifyData", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
	public @ResponseBody VerifyUsers updateVerifyData(HttpServletRequest request, @RequestParam("sno") int sno,
			RedirectAttributes flashAttributes) {

		VerifyUsers record = dataVerifyUserService.verifyUserDetail(sno);
		HttpSession session = request.getSession();
		session.setAttribute("userName", record.getUserId());

		return record;

	}

	@RequestMapping(value = "/verifyUserUpdate", method = RequestMethod.POST, consumes = "application/json;charset=UTF-8")
	public @ResponseBody String verifyUserUpdate(@RequestBody VerifyUsers verifyUsers, HttpServletRequest request,
			ModelMap model, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		String uName = (String) request.getSession(false).getAttribute("userName");
		if (uId == null)
			return "error";

		Users user = userService.getUserDetails(uId);

			verifyUsers.setVendorId(uId);		
		// Get Authority
		model = commonController.getAuthority(model, user);
		// Validation
		if (verifyUsers.getDistrict() == null) {
			flashAttributes.addFlashAttribute("msg", "District is mandatory!");
			return "district";
		} else if (verifyUsers.getSubDistrict() == null) {
			flashAttributes.addFlashAttribute("msg", "Sub-District is mandatory!");
			return "subdistrict";
		} else if (!uName.equals(verifyUsers.getUserId())) {

			boolean exists = dataVerifyUserService.isQCUserIdExists(verifyUsers.getUserId());
			if (exists) {
				flashAttributes.addFlashAttribute("msg", "This  UserId already exists!");
				return "exists";
			} else {
				dataVerifyUserService.deleteUserbyId(uName);

				try
				{
				
				for (String district : verifyUsers.getDistrict()) {
					for (String subDistrict : verifyUsers.getSubDistrict()) {
						// get district from sub-district
						if(subDistrict.trim().isEmpty())
							continue;
						String tempDistrict = subDistrict.substring(subDistrict.indexOf("(") + 1,
								subDistrict.length() - 1);

						subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

						if (tempDistrict.equalsIgnoreCase(district)) {
							QCUserDistrict qCUserDistrict = new QCUserDistrict();
							qCUserDistrict.setDistrict(district);
							qCUserDistrict.setSubDistrict(subDistrict);
							qCUserDistrict.setUserId(verifyUsers.getUserId());
							dataVerifyUserService.insertOrUpdateQCUserDistrict(qCUserDistrict); // VIGRS Method
						}
					}
				}
				
				dataVerifyUserService.insertOrUpdateUser(verifyUsers);
				}catch(Exception ex)
				{
					dataVerifyUserService.deleteUserbyId(verifyUsers.getUserId());
					flashAttributes.addFlashAttribute("msg", "Something wrong");
					return "district";
				}
			
				
				dataVerifyUserService
							.insertVerifyLogs("root",
									"updated  User with id with user " + verifyUsers.getUserId() + " district "
											+ verifyUsers.getDistrict() + " subDistrict " + verifyUsers.getSubDistrict(),
									"", request);
				

				return "success";

			}
		} else {
			// delete user from table
			dataVerifyUserService.deleteUserbyId(uName);

			// add new
			try {

				for (String district : verifyUsers.getDistrict()) {
					for (String subDistrict : verifyUsers.getSubDistrict()) {
						// get district from sub-district
						if(subDistrict.trim().isEmpty())
							continue;
						String tempDistrict = subDistrict.substring(subDistrict.indexOf("(") + 1,
								subDistrict.length() - 1);

						subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

						if (tempDistrict.equalsIgnoreCase(district)) {
							QCUserDistrict qCUserDistrict = new QCUserDistrict();
							qCUserDistrict.setDistrict(district);
							qCUserDistrict.setSubDistrict(subDistrict);
							qCUserDistrict.setUserId(verifyUsers.getUserId());
							dataVerifyUserService.insertOrUpdateQCUserDistrict(qCUserDistrict); // VIGRS Method
						}
					}
				}
				// save in database
				dataVerifyUserService.insertOrUpdateUser(verifyUsers); // VIGRS Method
				dataVerifyUserService.insertVerifyLogs("root",
						"updated  User with id with user " + verifyUsers.getUserId() + " district "
								+ verifyUsers.getDistrict().get(0) + " subDistrict " + verifyUsers.getSubDistrict(),
						"", request);
			} catch (Exception ex) {
				dataVerifyUserService.deleteUserbyId(verifyUsers.getUserId());
				flashAttributes.addFlashAttribute("msg", "Something wrong");
				return "district";
			}

		}

		return "success";

	}

	@RequestMapping(value = "/incorrectDataEntry", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
	public String incorrectData(ModelMap model, HttpServletRequest request, RedirectAttributes flashAttributes) {
		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");

		String uId = user.getUserId();
		// log.log(Level.INFO, "USER ID FOUND " + uId);
		if (uId == null) {
			// log.log(Level.INFO, "USER ID NOT FOUND ");
			return "error";
		}

		ArrayList<String> allDistricts = new ArrayList<>();
		model = modelInitializer.getSubDistrictObject(model, "subDistrict");
		if (uId == "root") {
			allDistricts = dataVerifyUserService.getAllDistricts(uId);
		} else {
			allDistricts = dataVerifyUserService.getAllDistricts(uId);
			model.addAttribute("subDistricts", dataVerifyUserService.getSubDistrictOfVerifyUserByUId(uId));
		}

		if (allDistricts != null) {
			model.addAttribute("districts", allDistricts);
		} else {
			model.addAttribute("districts", "data not found");
		}

		model.addAttribute("userTest", "1");

		return "qcUser/incorrectDataEntry";

	}

	@RequestMapping(value = "dataEntryVolumeMismatch", method = RequestMethod.POST)
	public String dataEntryVolumeMismatch(ModelMap model, HttpServletRequest request, @RequestParam String district,
			@RequestParam String subDistrict, @RequestParam String mismatchEntry,
			RedirectAttributes redirectAttributes) {
		UserVerifyBean user = (UserVerifyBean) request.getSession(false).getAttribute("uUploadBean");

		String uId = user.getUserId();
		if (uId == null) {
			return "error";
		}

		if (mismatchEntry.equals("Volume mismatch")) {
			List<CommonModal> checkVolumeNoByFileId = checkVolumeNoByFileId(district, subDistrict);
			model.addAttribute("volume", 1);
			model.addAttribute("volumeList", checkVolumeNoByFileId);
		} else if (mismatchEntry.equals("Document no mismatch")) {
			List<CommonModal> checkDocuementNoByFileId = checkDocumentNoByFileId(district, subDistrict);
			model.addAttribute("document", 1);
			model.addAttribute("volumeList", checkDocuementNoByFileId);
		}
		ArrayList<String> allDistricts = new ArrayList<>();
		model = modelInitializer.getSubDistrictObject(model, "subDistrict");
		if (uId == "root") {
			allDistricts = dataVerifyUserService.getAllDistricts(uId);
		} else {
			allDistricts = dataVerifyUserService.getAllDistricts(uId);
			model.addAttribute("subDistricts", dataVerifyUserService.getSubDistrictOfVerifyUserByUId(uId));
		}

		if (allDistricts != null) {
			model.addAttribute("districts", allDistricts);
		} else {
			model.addAttribute("districts", "data not found");
		}

		model.addAttribute("userTest", "1");
		model.addAttribute("BalodForm", new BalodaBazar());
		model.addAttribute("RejectForm", new DocumentReject());
		model.addAttribute("ApproveForm", new DocumentApproved());
		return "qcUser/incorrectDataEntry";
	}

	private List<CommonModal> checkVolumeNoByFileId(String district, String subDistrict) {

		List<CommonModal> list = new ArrayList<CommonModal>();
		List<CommonModal> data = new ArrayList<CommonModal>();

		list = checkService.getAllData(district, subDistrict);
		for (@SuppressWarnings("rawtypes")
		Iterator iterator = list.iterator(); iterator.hasNext();) {
			CommonModal commonModal = (CommonModal) iterator.next();

			String fileId = commonModal.getFileId();
			String mainVolumeNo = commonModal.getVolumeNo();
			String volumeNo = null;
			String matchWOrd = null;
			StringBuilder numbersBuilder1 = new StringBuilder();

			int StartIndex = 0;
			int EndIndex = 0;
			int k = 0;
			char[] ch = fileId.toCharArray();
			for (char c : ch) {
				int temp = (int) c;

				if ((temp <= 90 & temp >= 65))
					if (StartIndex == 0) {
						StartIndex = k;
					} else {

						EndIndex = k;
					}
				++k;
			}
			if (fileId.substring(StartIndex, EndIndex + 1).length() > 2) {
				matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{2})")[0];
				;
				volumeNo = fileId.split(matchWOrd)[0];
			} else {
				matchWOrd = fileId.substring(StartIndex, EndIndex + 1);
				volumeNo = fileId.split(matchWOrd)[0];
			}

			if (!volumeNo.equals(mainVolumeNo)) {
				String volume = null;
				if (mainVolumeNo.matches(".*[a-zA-Z]+.*")) {
					if (mainVolumeNo.trim().contains(" ")) {
						volume = mainVolumeNo.trim().split(" ")[0];
					} else {
						for (int i = 0; i < mainVolumeNo.trim().length(); i++) {
							char chere = mainVolumeNo.trim().charAt(i);
							if (Character.isDigit(chere)) {
								numbersBuilder1.append(chere);
							}
						}
						volume = numbersBuilder1.toString();

					}
					if (!volumeNo.equals(volume)) {

						data.add(commonModal);
						numbersBuilder1 = null;

					}
					numbersBuilder1 = null;

				} else {
					if (!volumeNo.equals(mainVolumeNo)) {

						data.add(commonModal);
						numbersBuilder1 = null;
					}
					numbersBuilder1 = null;
				}
			}
		}

		return data;

	}

	/* api note:- this method is used to get mismatch docuement number */

	private List<CommonModal> checkDocumentNoByFileId(String district, String subDistrict) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		List<CommonModal> list = new ArrayList<CommonModal>();
		List<CommonModal> data = new ArrayList<CommonModal>();

		// getting data by using district and subDistrict
		list = checkService.getAllData(district, subDistrict);

		for (Iterator<CommonModal> iterator = list.iterator(); iterator.hasNext();) {
			CommonModal commonModal = (CommonModal) iterator.next();

			String fileId = commonModal.getFileId();
			String mainDocumentNo = commonModal.getDocumentNo();
			String matchWOrd = null;
			String documentNo = null;
			StringBuilder numbersBuilder2 = new StringBuilder();
			StringBuilder numbersBuilder3 = new StringBuilder();

			int StartIndex = 0;
			int EndIndex = 0;
			int k = 0;
			char[] ch = fileId.toCharArray();
			for (char c : ch) {
				int temp = (int) c;

				if ((temp <= 90 & temp >= 65))
					if (StartIndex == 0) {
						StartIndex = k;
					} else {

						EndIndex = k;
					}
				++k;
			}
			if (fileId.substring(StartIndex, EndIndex + 1).length() > 2) {
				matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{2})")[0];
				documentNo = fileId.split(matchWOrd)[1];
			} else {
				matchWOrd = fileId.substring(StartIndex, EndIndex + 1);
				documentNo = fileId.split(matchWOrd)[1];
			}

			if (!documentNo.equals(mainDocumentNo)) {
				String document = null;
				if (documentNo.matches(".*[a-zA-Z]+.*")) {
					if (documentNo.trim().contains(" ")) {
						document = documentNo.trim().split(" ")[0];
					} else {
						for (int i = 0; i < documentNo.trim().length(); i++) {
							char chere = documentNo.trim().charAt(i);
							if (Character.isDigit(chere)) {
								numbersBuilder2.append(chere);
							}
						}
						document = numbersBuilder2.toString();
					}
					if (!document.equals(mainDocumentNo)) {

						data.add(commonModal);
						numbersBuilder2 = null;
					}
					numbersBuilder2 = null;
				}
				if (mainDocumentNo.matches(".*[a-zA-Z]+.*")) {
					if (documentNo.trim().contains(" ")) {
						document = documentNo.trim().split(" ")[0];
					} else {
						for (int i = 0; i < mainDocumentNo.trim().length(); i++) {
							char chere = mainDocumentNo.trim().charAt(i);
							if (Character.isDigit(chere)) {
								numbersBuilder3.append(chere);
							}
						}
						document = numbersBuilder3.toString();
					}
					if (!document.equals(documentNo)) {

						data.add(commonModal);
						numbersBuilder3 = null;
					}
					numbersBuilder3 = null;
				} else {
					if (!documentNo.equals(mainDocumentNo)) {
						data.add(commonModal);
						numbersBuilder3 = null;
					}
					numbersBuilder3 = null;
				}
			}
		}
		return data;
	}

	/**
	 * @update @Ankush
	 * @param <S>
	 * @param entity
	 * @since 24-04-2023
	 * @apiNote modify repeated values in party details
	 */

	<S extends CommonModal> void modifyrepeatedValues(S entity) {

        // only for relative name
        // party-1
        int party1Length = entity.getPartyName1().split(",").length;
        String[] relativeName1 = entity.getRelativeName1().split(",");
        String[] relativeName1Hindi = entity.getRelativeName1Hindi().split(",");
        List<String> holdData1 = new ArrayList<>();
        List<String> holdData1Hindi = new ArrayList<>();

        for (int i = 0; i < party1Length; i++) {
            // get value
            String value = getValueFromArray(relativeName1, i, false);
            String valueHindi = getValueFromArray(relativeName1Hindi, i, true);
            if (i == 0 || (!holdData1.get(i - 1).equals(value))) {
                holdData1.add(value);
                holdData1Hindi.add(valueHindi);
            } else {
                holdData1.add("@");
                holdData1Hindi.add("@");
            }

        }
        // set data to entity class for party-1
        String collect = holdData1.stream().collect(Collectors.joining(","));
        entity.setRelativeName1(collect);
        String collect2 = holdData1Hindi.stream().collect(Collectors.joining(","));
        entity.setRelativeName1Hindi(collect2);

        // relative name
        // party-2
        int party2Length = entity.getPartyName2().split(",").length;
        String[] relativeName2 = entity.getRelativeName2().split(",");
        String[] relativeName2Hindi = entity.getRelativeName2Hindi().split(",");
        List<String> holdData2 = new ArrayList<>();
        List<String> holdData2Hindi = new ArrayList<>();

        for (int i = 0; i < party2Length; i++) {
            String value = getValueFromArray(relativeName2, i, false);
            String valueHindi = getValueFromArray(relativeName2Hindi, i, true);

            if (i == 0 || (!holdData2.get(i - 1).equals(value))) {
                holdData2.add(value);
                holdData2Hindi.add(valueHindi);
            } else {
                holdData2.add("@");
                holdData2Hindi.add("@");
            }

        }

        // set relative name
        String collect3 = holdData2.stream().collect(Collectors.joining(","));
        entity.setRelativeName2(collect3);
        String collect4 = holdData2Hindi.stream().collect(Collectors.joining(","));
        entity.setRelativeName2Hindi(collect4);

    }
	/**
	 * @author @Ankush
	 * @param array
	 * @param index
	 * @since 24-04-2023
	 * @return value of given index, if value=@ then return array[index-1]
	 * 
	 */
	private String getValueFromArray(String[] array, int index, boolean isHindi) {
		try {
			return array[index].trim().equalsIgnoreCase("@") ? getValueFromArray(array, index - 1, isHindi)
					: array[index].trim();
		} catch (ArrayIndexOutOfBoundsException ex) {
			// last value
			return index <= 0 ? "NA" : getValueFromArray(array, index - 1, isHindi);
		}

	}

	// remove extra Coma's
	 String removeExtraComa(String value) {

		// remove extra space
		while (value.contains("\\s+"))
			value = value.replaceAll("\\s+", " ");

		// remove extra comma
		while (value.contains(",,"))
			value = value.replaceAll(",,", ",");

		while (value.contains(", ,"))
			value = value.replaceAll(", ,", ",");
		// remove first comma
		value = value.startsWith(",") ? value.substring(1) : value;

		// remove last comma
		value = value.endsWith(",") ? value.substring(0, value.length() - 1) : value;
		return value.trim();
	}
	 
	 
	// create by kamal on 09-11-2022
	// api note >= getting Verify User Work Report Page
	 @RequestMapping(value = "workReportVerifyUser", method = RequestMethod.GET)
		public String workReportVerifyUser(ModelMap model, HttpServletRequest request) {

			UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");

			String uId = user.getUserId();
			if (uId == null || user.getVerify() == false)
				return "error";

			model = modelInitializer.initializeModel(model, request);
			return "workReportVerifyUser";
		} 
	 
	 /**
	     * @author  Kamal
	     * @apiNote This method used for getting Verify User Ids 
	     * @param   help as string	   
		 * @throws  IOException 		
	     **/
		@RequestMapping(value = "/getVerifyUsers", method = RequestMethod.GET)
		public String getVerifyUsers(HttpServletRequest request, HttpServletResponse response
				) throws IOException {
			
			PrintWriter out = response.getWriter();
			String helpBox = dataVerifyUserService.getVerifyUserHelp();
			out.println(helpBox);
			return null;
		}
	 
		@RequestMapping(value = "verifyUserReport", method = RequestMethod.POST)
		public String verifyUserReport(ModelMap model, HttpServletRequest request,@RequestParam(value="csv",required = false) MultipartFile csv,@RequestParam(value = "verifyUserIds",required = false)  String[] verifyUserid,
				@RequestParam(value = "month", required = false) String month,
				RedirectAttributes flashAttributes) throws UnsupportedEncodingException, IOException {
		
			String uId = modelInitializer.getId(request);
			
			
			String flage="";
			if (uId == null)
				return "error";
			
			
			//Only for csv users 
			if (!csv.isEmpty()) {
				
				StringBuffer errors = new StringBuffer("");
				List<String> csvUsers = new ArrayList<String>();
				String line = "";

				// getting csv header from application file
				String[] csvHeader = null;
				csvHeader = keys.getVerifyUsersCSVHeader();

				if (csv.getOriginalFilename().indexOf(".csv") == -1) {
					flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
					flage = "Select a valid csv file.";
				} else {

					InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(csv.getBytes()), "UTF8");
					BufferedReader csvReader = new BufferedReader(isr);

					outer: while ((line = csvReader.readLine()) != null) {
						if (csvHeader == null) {
							errors.append("\tDepartment can't be instantiated!");
							break;
						}
						String[] data = line.split(",");
						if (data.length != csvHeader.length) {
							errors.append("\tInvalid Csv Header!\n");
							break outer;
						} else {
							if (IsUserExist(data[1].trim())) {
								csvUsers.add(data[1].trim());
							} else {
								errors.append(data[1] + " \nUser Not Exist!\n");
							}
						}
					}
					verifyUserid = csvUsers.toArray(new String[csvUsers.size()]);
				}
			}

			String date = null;
			// Get the month Which is Coming as a Part of Request and Reverse it
			if (month == null || month.isEmpty()) {
				LocalDate currentDate = LocalDate.now();
				date = currentDate.getMonthValue() + "-" + currentDate.getYear();
			} else {
				String[] split = month.split("-");
				date = split[1] + "-" + split[0];
			}

			List<HashMap<String, String>> verifyUsersWorkReport = dataVerifyUserService.getVerifyUsersWorkReport(verifyUserid,
	                date);
	        model.addAttribute("verifyUserWorkReport", verifyUsersWorkReport);
		   return "workReportVerifyUser";
				
		}
		
		
	 
		private boolean IsUserExist(String verifyUser) {
			return dataVerifyUserService.checkVerifyUserExist(verifyUser);
			
		}

		@RequestMapping(value = "/csvTemplateForVerifyUsers", method = RequestMethod.GET)
		public String csvTemplateForVerifyUsers(HttpServletRequest request,HttpServletResponse response) throws IOException {
			
			csvTemplate();
			
			String path = "C:/Resources/";
			File dir = new File(path);
			if (!dir.exists())
				dir.mkdir();
			fileUtils.downloadFile(path, "verifyUserTemplate.csv", response, false);
			return null;
		}
		
		
		public void csvTemplate() {
			String path = "C:/Resources/";
			File dir = new File(path);
			if (!dir.exists())
				dir.mkdir();
			File csvTemplate = new File(path +  "verifyUserTemplate.csv");
			String[] csvHeader =keys.getVerifyUsersCSVHeader();
			try {
				String data = null;
				for (int i = 0; i < csvHeader.length; i++) {
					if (data == null)
						data = csvHeader[i] + ",";
					else {
						if (i == (csvHeader.length - 1))
							data = data + csvHeader[i];
						else
							data = data + csvHeader[i] + ",";
					}
				}
				if (csvTemplate.exists())
					org.apache.commons.io.FileUtils.forceDelete(csvTemplate);
				FileWriter fileWriter = new FileWriter(csvTemplate.getAbsolutePath());
				fileWriter.write(data);
				fileWriter.flush();
				fileWriter.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
}
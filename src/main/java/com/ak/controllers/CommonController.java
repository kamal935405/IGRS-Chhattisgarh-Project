package com.ak.controllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.UserBean;
import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Logs;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Sarguja;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.DataVerifyService;
import com.ak.services.DistrictService;
import com.ak.services.MissingDataService;
import com.ak.services.UserService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;
import com.verify.service.LotsDataService;

@Controller
public class CommonController {

	protected final Log logger = LogFactory.getLog(getClass());

	@Autowired
	ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;
	@Autowired
	private UserService userService;
	@Autowired
	private DistrictService districtService;
	@Autowired
	private FileController fileController;
	@Autowired
	private FileUtils FileUtils;
	@Autowired
	private QCUserController qcUserController;

	@Autowired
	private MissingDataService missingDataService;

	@Autowired
	private LotsDataService lotsDataService;
	
	private Integer limit = 30;

	@Autowired
	private DataVerifyService dataVerifyService;

	@Autowired
	private CounterController counterController;

	
	@RequestMapping(value = "/home", method = RequestMethod.GET)
	public String home(ModelMap model, HttpServletRequest request) {
		logger.info("Called:- method:/home ");
		String uId = modelInitializer.getId(request);
		if (uId == null) {
			return "error";
		}
		
		HttpSession session = request.getSession();

		Users userDetails = null;
		// update by @Ankush on 18-01-2022
		try {
			userDetails = userService.getUserDetails(uId);
			logger.info("Getting User Details with UserId:" + uId);
		} catch (Exception e) {
			logger.error("Error while fetching user details with UserId:" + uId, e);
		}
		modelInitializer.initializeSession(request, userDetails);

		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();

		model.addAttribute("uId", uId);
		model.addAttribute("districtSize", "21");
		model.addAttribute("registrarSize", "98");
		model.addAttribute("userSize", commonService.getAllUsers().size());

		String pendingFilesUser = (String) request.getSession(false).getAttribute("pendingFilesUser");

		if (pendingFilesUser != null) {

			if (pendingFilesUser.equals("1")) {
				
				//Set Different Time Interval with Different Type of User
			    	session.setMaxInactiveInterval(12*60*60);

				logger.info("Getting Total Upload Files By User with UserId:" + uId + ", UserType:" + userType
						+ ", OfficeLevel:" + officeLevel);

				BigDecimal totalUploadedFiles = commonService.getTotalUploadFilesByUser(uId, userType, officeLevel);
				model.addAttribute("totalFiles", totalUploadedFiles);

				// all Approved Files Neel
				logger.info("Getting All Approved Files By User with UserId:" + uId + ", UserType:" + userType
						+ ", OfficeLevel:" + officeLevel + ", Status:P & A");
				BigDecimal allApprovedFiles = commonService.getTotalUploadFilesByUser("P", uId, userType, officeLevel)
						.add(commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel));
				model.addAttribute("allApprovedFiles", allApprovedFiles);

				// all allRejectFiles Files Neel
				logger.info("Getting All Rejected Files By Neel User with UserId:" + uId + ", UserType:" + userType
						+ ", OfficeLevel:" + officeLevel + ", Status:NR");
				BigDecimal allRejectFiles = commonService.getTotalUploadFilesByUser("NR", uId, userType, officeLevel);
				logger.info("Getting All Rejected Files By User with UserId:" + uId + ", UserType:" + userType
						+ ", OfficeLevel:" + officeLevel + ", Status:R");
				BigDecimal allRejectFilesByIGRS = commonService.getTotalUploadFilesByUser("R", uId, userType,
						officeLevel);
				model.addAttribute("allRejectFiles", allRejectFiles.add(allRejectFilesByIGRS));

				model.addAttribute("allPendingFiles",
						totalUploadedFiles.subtract(allApprovedFiles.add(allRejectFiles.add(allRejectFilesByIGRS))));

			}
		} else {
			if (userType.equals("Administrator")) {

				if (officeLevel.equals("Headquarters / Head Office")) {

					// Root,CHIPS,IGRS
					
					//Set Different Time Interval with Different Type of User
					session.setMaxInactiveInterval(1*60*60);

					logger.info("Getting Total Upload Files By User with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel);
					//model.addAttribute("totalFiles", commonService.getAllFilesDistricts(officeLevel, userType, uId));
					model.addAttribute("totalFiles", counterController.getAllFilesDistricts(officeLevel, userType, uId));

					logger.info("Getting All Approved Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A");
				//	BigDecimal allApprovedFiles = commonService.getAllStatusFiles("A");
					BigDecimal allApprovedFiles = counterController.getAllStatusFiles(officeLevel, userType, uId,"A");
					
					// all Approved Files Igrs
					model.addAttribute("allPendingFiles", allApprovedFiles);
					logger.info("Getting All Approved Files Neel with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:P");
					// all Approved Files Neel
					//model.addAttribute("allApprovedFiles", commonService.getAllStatusFiles("P").add(allApprovedFiles));
					model.addAttribute("allApprovedFiles", counterController.getAllStatusFiles(officeLevel, userType, uId,"P").add(allApprovedFiles));
					
					
					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:R");
					//model.addAttribute("allRejectFiles", commonService.getAllStatusFiles("R"));
					model.addAttribute("allRejectFiles", counterController.getAllStatusFiles(officeLevel, userType, uId,"R"));

				}

				else if (officeLevel.equals("District Registrar Office")
						|| officeLevel.equals("Deputy Registrar Office")) {
					
					//Set Different Time Interval with Different Type of User
					session.setMaxInactiveInterval(2*60*60);
					
					// For one by one District with Files Status(P,A,R,U)
					logger.info("Getting Total Files By User with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel);
					//model.addAttribute("totalFiles", commonService.getAllFilesDistricts(officeLevel, userType, uId));
					model.addAttribute("totalFiles", counterController.getAllFilesDistricts(officeLevel, userType, uId));


					// all Approved Files By IGRS
					logger.info("Getting All Approved Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A");
				//	BigDecimal allApprovedFilesByIGRS = commonService.getTotalUploadFilesByUser("A", uId, userType,
					//		officeLevel);
					BigDecimal allApprovedFilesByIGRS = counterController.getAllStatusFiles(officeLevel, userType, uId,"A");
					model.addAttribute("allPendingFiles", allApprovedFilesByIGRS);
					// all Reject Files By IGRS
					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:R");
				//	BigDecimal allRejectFiles = commonService.getTotalUploadFilesByUser("R", uId, userType,
					//		officeLevel);
					BigDecimal allRejectFiles = counterController.getAllStatusFiles(officeLevel, userType, uId,"R");
					model.addAttribute("allRejectFiles", allRejectFiles);

					// all Approved Files By NEEL
					logger.info("Getting All Approved Files NEEL with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:P+A");
					model.addAttribute("allApprovedFiles",counterController.getAllStatusFiles(officeLevel, userType, uId,"P").add(allApprovedFilesByIGRS));

				}
			}

			else if (userType.equals("User")) {
				if (officeLevel.equals("Headquarters / Head Office")) {
					
					//Set Different Time Interval with Different Type of User
					session.setMaxInactiveInterval(2*60*60);
					
					// For one by one District with Files Status(P,A,R,U)

					logger.info("Getting Total Files By User with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel);
					model.addAttribute("totalFiles", commonService.getAllFilesDistricts(officeLevel, userType, uId));

					logger.info("Getting Total Uploaded Files By User with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel);
					model.addAttribute("totalUploadedFiles",
							commonService.getTotalUploadFilesByUser(uId, userType, officeLevel));

					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A");
					model.addAttribute("allPendingFiles",
							commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel));

					// all Approved Files Neel
					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A+P");
					BigDecimal allApprovedFiles = commonService
							.getTotalUploadFilesByUser("P", uId, userType, officeLevel)
							.add(commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel));

					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A");
					model.addAttribute("allApprovedFiles", allApprovedFiles);

					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:R");
					model.addAttribute("allRejectFiles",
							commonService.getTotalUploadFilesByUser("R", uId, userType, officeLevel));

				}

				else if (officeLevel.equals("District Registrar Office")
						|| officeLevel.equals("Deputy Registrar Office")) {
					
					//Set Different Time Interval with Different Type of User
					session.setMaxInactiveInterval(2*60*60);
					
					// For one by one District with Files Status(P,A,R,U)

					// model.addAttribute("pendingFilesIGRS", "1");

					logger.info("Getting Total Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + "");
					//model.addAttribute("totalFiles", commonService.getAllFilesDistricts(officeLevel, userType, uId));
					model.addAttribute("totalFiles", counterController.getAllFilesDistricts(officeLevel, userType, uId));

					logger.info("Getting All Uploaded Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + "");
				//	BigDecimal totalUploadedFiles = commonService.getTotalUploadFilesByUser(uId, userType, officeLevel);
				//	model.addAttribute("totalUploadedFiles", totalUploadedFiles);

					// all Approved Files By
					logger.info("Getting All Approved Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A");
					BigDecimal allApprovedFilesByIGRS = new BigDecimal("0");
				//	allApprovedFilesByIGRS = commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel);
					 allApprovedFilesByIGRS = counterController.getAllStatusFiles(officeLevel, userType, uId,"A");
					model.addAttribute("allPendingFiles", allApprovedFilesByIGRS);

					// all Reject Files By IGRS
					logger.info("Getting All Rejected Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:R");
					//BigDecimal allRejectFiles = commonService.getTotalUploadFilesByUser("R", uId, userType,
					//		officeLevel);
					BigDecimal allRejectFiles =counterController.getAllStatusFiles(officeLevel, userType, uId,"R");
					model.addAttribute("allRejectFiles", allRejectFiles);

					// all Pending Files By IGRS
					logger.info("Getting All Approved Pending Files IGRS with UserId:" + uId + ", UserType:" + userType
							+ ", OfficeLevel:" + officeLevel + ", Status:A+P");
					model.addAttribute("allApprovedFiles",
							allApprovedFilesByIGRS.add(counterController.getAllStatusFiles(officeLevel, userType, uId,"P")));

				}

			}
		}
		return "home";
	}

	// api note >> delete this method after sessionINIT work complete
	public ModelMap getAuthority(ModelMap model, Users userDetails) {
		if (userDetails.getUserId().equals("root")
				&& userDetails.getOfficeLevel().equals("Headquarters / Head Office")) {
			model.addAttribute("registerReturnForm", "1");
			model.addAttribute("validationReportView", "1");
			model.addAttribute("missingVolumeView", "1");
			model.addAttribute("missingPDFView", "1");
			model.addAttribute("testingModule", "1");
			model.addAttribute("csvUploadView", "1");
			model.addAttribute("bulkUploadView", "1");
			model.addAttribute("verifyUploadDateUser", "1");
			model.addAttribute("allMissingPDF", "1");
			model.addAttribute("upload1", "1");
			// for total Pages+total Pages
			model.addAttribute("totalPages", "1");
			model.addAttribute("totalPage", "1");

			return model;
		} else if (!userDetails.getUserId().equals("root")
				&& userDetails.getOfficeLevel().equals("Headquarters / Head Office")) {
			// IGRS HOD
			model.addAttribute("missingVolumeView", "1");
			// for total Pages+total Pages
			model.addAttribute("totalPages", "1");
		} else if (userDetails.getUserId().contains("DistrictAdmin")
				&& userDetails.getOfficeLevel().equals("District Registrar Office")
				&& userDetails.getVerify() == true) {
			// IGRS District
			model.addAttribute("validationReportView", "1");
			model.addAttribute("missingVolumeView", "1");
			// for total Pages+total Pages
			model.addAttribute("totalPages", "1");
			return model;
		} else if (((userDetails.getUserId().contains("AdminSubRegistrar")
				&& userDetails.getOfficeLevel().equals("Deputy Registrar Office"))
				|| (userDetails.getUserId().contains("sruser")
						&& userDetails.getOfficeLevel().equals("Deputy Registrar Office")
						&& userDetails.getUpload() == false))
				&& userDetails.getVerify() == true) {
			// IGRS Sub-Registrar
			model.addAttribute("validationReportView", "1");
			model.addAttribute("trackVerification", "1");
			model.addAttribute("missingVolumeView", "1");
			// for total Pages+total Pages
			model.addAttribute("totalPages", "1");
			return model;
		} else if ((userDetails.getUserId().contains("UploadUser") && userDetails.getUpload() == true
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))) {
			// NEEL Upload User
			model.addAttribute("registerReturnForm", "1");
			// model.addAttribute("validationReportView", "1");
			model.addAttribute("missingVolumeView", "1");
			model.addAttribute("missingPDFView", "1");
			model.addAttribute("csvUploadView", "1");
			model.addAttribute("bulkUploadView", "1");
			model.addAttribute("allMissingPDF", "1");
			model.addAttribute("upload1", "1");
			model.addAttribute("pendingFilesUser", "1");
			// for total Pages+total Pages
			model.addAttribute("totalPage", "1");

			return model;
		} else if ((userDetails.getOfficeLevel().equals("Deputy Registrar Office")
				&& userDetails.getUserId().contains("USRUser") && userDetails.getUpload() == true)
				|| (userDetails.getOfficeLevel().equals("Deputy Registrar Office")
						&& (userDetails.getUserId().contains("UploadUser")
								|| userDetails.getUserId().contains("sruser"))
						&& userDetails.getUpload() == true)) {
			// NEEL Upload User
			model.addAttribute("registerReturnForm", "1");
			// model.addAttribute("validationReportView", "1");
			model.addAttribute("missingVolumeView", "1");
			model.addAttribute("missingPDFView", "1");
			model.addAttribute("csvUploadView", "1");
			model.addAttribute("bulkUploadView", "1");
			model.addAttribute("allMissingPDF", "1");
			// model.addAttribute("upload1", "1");
			// for total Pages+total Pages
			model.addAttribute("totalPage", "1");

			return model;
		}

		return model;
	}

	/*
	 * =============================================================================
	 */
	/* ---------------------------------------------------------------------- */
	@RequestMapping(value = "/uploadBulk", method = RequestMethod.GET)
	public String uploadBulk(ModelMap model, HttpServletRequest request) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getUpload() == false)
			return "error";

		return "departments/uploadBulk";
	}

	/* ---------------------------------------------------------------------- */
	@RequestMapping(value = "/uploadDashboard", method = RequestMethod.GET)
	public String upload(ModelMap model, HttpServletRequest request) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getUpload() == false)
			return "error";
		return "departments/uploadDashboard";
	}

	/*
	 * updated by :-kamal date:-22-11-2021 Api note:- putting subregister list after
	 * page refreash change in line:- 272 to 274
	 */
	/* ---------------------------------------------------------------------- */
	@RequestMapping(value = "/upload", method = RequestMethod.GET)
	public String uploadDep(ModelMap model, HttpServletRequest request,
			@ModelAttribute("Subdistrict") String Subdistrict) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		// add object >> BalodForm,RejectForm,ApproveForm
		model = modelInitializer.getSubDistrictObject(model, "Balod");

		model.addAttribute("admin", "1");
		return "district/upload";
	}

	/*
	 * Updated by:- kamal Api note:- giving delete button permission to only root
	 * user change in line 293-295 Date:-07/12/2021
	 */
	/* ---------------------------------------------------------------------- */
	@RequestMapping(value = "/verifyDashboard", method = RequestMethod.GET)
	public String verifyDashboard(ModelMap model, HttpServletRequest request) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || (user.getVerify() == false && user.getUpload() == false))
			return "error";
		if (uId.equals("root")) {
			request.getSession(false).setAttribute("DeleteButton", "1");
		}

		
		return "district/verifyDashboard";
	}

	public String getClientIp(HttpServletRequest request) {
		final String LOCALHOST_IPV4 = "127.0.0.1";
		final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";
		String ipAddress = request.getHeader("X-Forwarded-For");
		if(StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("Proxy-Client-IP");
		}
		
		if(StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("WL-Proxy-Client-IP");
		}
		
		if(StringUtils.isEmpty(ipAddress) || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getRemoteAddr();
			if(LOCALHOST_IPV4.equals(ipAddress) || LOCALHOST_IPV6.equals(ipAddress)) {
				try {
					InetAddress inetAddress = InetAddress.getLocalHost();
					ipAddress = inetAddress.getHostAddress();
				} catch (UnknownHostException e) {
					e.printStackTrace();
				}
			}
		}
		
		if(!StringUtils.isEmpty(ipAddress) 
				&& ipAddress.length() > 15
				&& ipAddress.indexOf(",") > 0) {
			ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
		}
		
		return ipAddress;
	}
	
	
	@RequestMapping(value = "/logs", method = RequestMethod.GET)
	public String logs(ModelMap model, HttpServletRequest request) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getLogs() == false)
			return "error";

		return "tracking/logs";
	}

	@RequestMapping(value = "/logs", method = RequestMethod.POST)
	public String logs(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			@RequestParam String toDate, @RequestParam String fromDate, @RequestParam String subDistrict) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getLogs() == false)
			return "error";

		toDate = formatQueryDate(toDate);
		fromDate = formatQueryDate(fromDate);

		if (userId.equals("Select")) {
			model.addAttribute("msg", "Please Select User!");
		} else {
			String user1 = userId;
			if (userId.contains("(")) {
				user1 = userId.substring(0, userId.lastIndexOf("("));
			}
			if (subDistrict.contains("(")) {
				subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
			}
			List<Logs> logs;
			if (fromDate.equalsIgnoreCase("") || toDate.equalsIgnoreCase("")) {
				this.limit = 500;
				logs = commonService.retrieveLogsAsLimit(user1, subDistrict, limit);
			} else {
				logs = commonService.retrieveLogsByDate(user1, subDistrict, fromDate, toDate);
			}

			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				/**
				 * @update by Mitesh
				 * @date 24-04-2023
				 * 
				 */
				
				request.getSession(false).setAttribute("logsTabledata", logs);
				model.addAttribute("logs", logs);

			}
		}

		return "tracking/logs";
	}

	/*
	 * Author :- KAMAL Api note:- This method Generates Report of logs table data
	 * using userid and document no Date :- 03/12/2021
	 */
	@RequestMapping(value = "/generateLogsReport", method = RequestMethod.GET)
	public String generateLogsReport(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("userId") String userId) {

		String fileid = (String) request.getSession().getAttribute("fileNo");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (fileid == null) {
			/**
			 * @update by Mitesh
			 * @date 24-04-2023
			 */
			@SuppressWarnings("unchecked")
			List<Logs> logsList=(List<Logs>) request.getSession().getAttribute("logsTabledata");
			FileUtils.generateLogsReport(logsList, location, response);
		} else
			FileUtils.generateLogsReport(commonService.generateLogsReportByDocno(userId, fileid), location, response);
		return null;
	}

	@RequestMapping(value = "/logsFiles", method = RequestMethod.POST)
	public String logsFiles(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String subDistrict1 = request.getParameter("subDistrict1");

		ArrayList<Logs> logs = commonService.retrieveLogs(subDistrict1);

		if (logs.isEmpty())
			model.addAttribute("msg", "No Logs Found!");
		else {
			model.addAttribute("logs", logs);

		}

		return "tracking/logs";
	}

	@RequestMapping(value = "/logswithdoc", method = RequestMethod.POST)
	public String logswithdoc(ModelMap model, HttpServletRequest request, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("fileNo") String fileNo) {

		String uId = modelInitializer.getId(request);
		request.getSession().setAttribute("fileNo", fileNo);

		if (uId == null)
			return "error";

		if (district.equals("Select") || subDistrict.equals("Select") || fileNo.equals("")) {
			model.addAttribute("msg", "Please Select District,SubDistrict and  Enter Document No.!");
		} else {

			ArrayList<Logs> logs = commonService.retrieveLogsByDoc(district, subDistrict, fileNo);

			if (logs.isEmpty())
				model.addAttribute("msg", "No Logs Found!");
			else {
				model.addAttribute("logs", logs);

			}
		}

		return "tracking/logs";
	}

	@RequestMapping(value = "/getHelp", method = RequestMethod.GET)
	public String getHelp(HttpServletRequest request, HttpServletResponse response, @RequestParam("help") String help,
			@RequestParam("key") String key, @RequestParam("value") String value) throws IOException {
		String uId = modelInitializer.getId(request);
		PrintWriter out = response.getWriter();
		String helpBox = commonService.getHelp(help, key, value, uId);
		out.println(helpBox);
		return null;
	}

	@RequestMapping(value = "/getHelpByLevel", method = RequestMethod.GET)
	public String getHelpByLevel(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("help") String help, @RequestParam("key") String key, @RequestParam("list") String list,
			@RequestParam("value") String value) throws IOException {
		String uId = modelInitializer.getId(request);
		PrintWriter out = response.getWriter();
		String helpBox = commonService.getHelp(help, key, value, uId);
		String helpBox1 = "";
		if (help.equals("getUser")) {
			if (!helpBox.isEmpty()) {
				String[] users = helpBox.split("<@>");
				ArrayList<String> list1 = new ArrayList<>();
				for (String s : users) {
					if (!s.substring(0, s.lastIndexOf("(")).equals(uId))
						if (!s.substring(0, s.lastIndexOf("(")).equals("root"))
							list1.add(s.substring(0, s.lastIndexOf("(")));
				}
				for (String subDistrict : value.split(",")) {
					String[] subDistricts = subDistrict.split("\\(");
					for (int i = 0; i < list1.size(); i++) {
						helpBox1 = helpBox1 + list1.get(i) + "(" + subDistricts[0] + ")<@>";
					}
				}
				out.println(helpBox1);
			}
		} else {
			out.println(helpBox);
		}
		return null;
	}

	@RequestMapping(value = "/getHelpForAddUser", method = RequestMethod.GET)
	public String getHelpForAddUser(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("help") String help, @RequestParam("key") String key, @RequestParam("value") String value,
			@RequestParam("officeLevel") String officeLevel) throws IOException {
		String uId = modelInitializer.getId(request);
		PrintWriter out = response.getWriter();
		String helpBox = commonService.getHelpForAddUser(help, key, value, uId, officeLevel);
		out.println(helpBox);
		return null;
	}

	@RequestMapping(value = "/getHelpWithUserId", method = RequestMethod.GET)
	public String getHelpWithUserId(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("help") String help, @RequestParam("key") String key, @RequestParam("value") String value,
			@RequestParam("userId") String userId, @RequestParam("type") String type) throws IOException {
		String uId = modelInitializer.getId(request);
		model = modelInitializer.initializeModel(model, request);

		// update by ankush on 18-01-2022
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ("Headquarters / Head Office".equals(userDetails.getOfficeLevel())
				|| "Super Administrator".equals(userDetails.getUserType()))
			model.addAttribute("subDistrict", commonService.getAllSubDistrictByDistrict(value));
		else
			model.addAttribute("subDistrict", commonService.getHelpWithUserId(help, key, value, uId));

		model.addAttribute("district", value);

		if (type.equals("Upload"))
			return "district/upload";
		if (type.equals("Retreive"))
			return "district/retrieve";
		if (type.equals("Verify"))
			return "district/verify";
		return "/home";
	}

	@RequestMapping(value = "/getUserHelp", method = RequestMethod.GET)
	public String getVerifyUserHelp(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("help") String help, @RequestParam("key") String key, @RequestParam("value") String value)
			throws IOException {
		String uId = modelInitializer.getId(request);
		PrintWriter out = response.getWriter();
		String helpBox = commonService.getVerifyUserHelp(help, key, value, uId);
		out.println(helpBox);
		return null;
	}

	@RequestMapping(value = "/includeUploadPage", method = RequestMethod.GET)
	public String includeUploadPage(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district)
			throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		model = modelInitializer.getSubDistrictObject(model, subDistrict);
		model.addAttribute("subDistrict", subDistrict);
		model.addAttribute("district", district);
		return "subDistrict/upload";
	}

	@RequestMapping(value = "/includeVerifyPage", method = RequestMethod.GET)
	public String includeVerifyPage(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district)
			throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		model = modelInitializer.getSubDistrictObject(model, subDistrict);
		model.addAttribute("subDistrict", subDistrict);
		model.addAttribute("district", district);

		List<String> lotsByDistrict = lotsDataService.getAllLotsNameByDistrictNameSubDistrict(district,
				subDistrict,"Verify");

		
		model.addAttribute("lots", lotsByDistrict);
		if (uId.contains("UploadUser"))
			model.addAttribute("uploadUser", 1);
		/**
		 * @update @Ankush
		 * @since  25-01-2023
		 * @apiNote add page name in session 
		 */
		request.getSession(false).setAttribute("page", "Verify");
		return "subDistrict/verify";

	}

	@RequestMapping(value = "/upload", method = RequestMethod.POST)
	public String uploadDepartment1(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("BalodForm") Balod balod, @RequestParam("fileLocation") String fileLocation,
			@RequestParam("file") MultipartFile file, RedirectAttributes flashAttributes) {

		try {
			response.setContentType("text/html; charset=UTF-8");
			request.setCharacterEncoding("UTF-8");
			response.setCharacterEncoding("UTF-8");

		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

		String uId = modelInitializer.getId(request);
		if (uId == null) {
			return "error";
		}
		balod = isBlack(balod);

		if (balod.getDateOfRegistration() != null)
			if (balod.getDateOfRegistration().contains("-"))
				balod.setDateOfRegistration(String.join("-", balod.getDateOfRegistration().split("-")[2],
						balod.getDateOfRegistration().split("-")[1], balod.getDateOfRegistration().split("-")[0]));

		if (balod.getFileId().equals("")) {
			flashAttributes.addFlashAttribute("msg", "File Id is mandatory!");
		} else {
			if (file == null || !file.getOriginalFilename().equals(balod.getFileId() + ".pdf"))
				flashAttributes.addFlashAttribute("msg", "Invalid Pdf File!");
			else {

				if (!commonService.isVolumnNumberExists(balod.getVolumeNo(), balod.getDistrict(),
						balod.getSubDistrict())) {
					flashAttributes.addFlashAttribute("msg",
							"\tNo Entry for Volume No.:" + balod.getVolumeNo() + " in District.:" + balod.getDistrict()
									+ " in DB, First Fill in Register(Log) Forms then Upload.\n");
				} else {

					balod.setUploadedBy(uId);
					boolean b = checkHindiMetaData(balod);
					if (b == true) {
						if (!commonService.insertOrUpdateRecord(balod.getSubDistrict(), balod, false, file)) {
							flashAttributes.addFlashAttribute("msg", "Duplicate Entry!");

						} else {
							// 4 -> Uploaded Record of
							commonService.insertLogs(uId,
									"4 " + balod.getDistrict() + ", SubDistrict:"
											+ balod.getSubDistrict() + " with fileId By form  " + balod.getFileId()
											+ ".",
									request);
							flashAttributes.addFlashAttribute("msg", "Record is uploaded successfully.");
							// Save records For Upload track
							DocumentUploaded documentUploaded = new DocumentUploaded();
							documentUploaded.setDistrict(balod.getDistrict());
							documentUploaded.setSubDistrict(balod.getSubDistrict());
							documentUploaded.setUserId(uId);
							documentUploaded.setUploadedDate(Utils.getDate());
							documentUploaded.setUploadedTime(Utils.getTime());
							documentUploaded.setNoOfFiles(1);
							districtService.insertOrUpdateDocumentUploadedRecord(documentUploaded);

						}
					} else
						flashAttributes.addFlashAttribute("msg", "Your Hindi Data contains English Character!");

				}

			}

		}
		flashAttributes.addFlashAttribute("district", balod.getDistrict());
		flashAttributes.addFlashAttribute("subDistrict",
				commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
		return "redirect:/upload?Subdistrict=" + balod.getSubDistrict() + "";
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

	@RequestMapping(value = "/updateMetaData", method = RequestMethod.POST, consumes = "application/json;charset=UTF-8", produces = "application/json;charset=UTF-8")
	public @ResponseBody String updateMetaData(HttpServletRequest request, @RequestBody Balod balod,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		try
		{
		if (balod.getDateOfRegistration().contains("-"))
			if (balod.getDateOfRegistration().split("-")[2].length() == 2)
				balod.setDateOfRegistration(String.join("-", balod.getDateOfRegistration().split("-")[2],
						balod.getDateOfRegistration().split("-")[1], balod.getDateOfRegistration().split("-")[0]));

		}catch (Exception e) {
			
		}

		boolean b = checkHindiMetaData(balod);
		if (b == true) {

			/// for reject track
			// update by ankush on 10-12-2021
			String status = dataVerifyService.updateRejectTrack(balod);

			try {
				qcUserController.modifyrepeatedValues(balod);
			} catch (Exception ex) {
				System.out.println("Exception while modify record : " + ex.toString());
			}
			
			
			

			// status not change when root update any file
			// or other SR USER
			if (isUpdateStatus(userService.getUserDetails(uId))) {
				balod.setStatus(status);
			}

			//set page
			balod.setPage("NL"); 
			
			// update by @Ankush
			// delete data from missing table
			// delete missing by documentNo
			missingDataService.deleteMissingDocumentNo(balod);
			// delete missing by volume No
			missingDataService.deleteMissingVolumeNo(balod);

			if (balod.getDistrict().equals("Balod")) {
				districtService.insertOrUpdateBalodRecord(balod);
				commonService.insertLogs(uId, "11 " + balod.getFileId() + " with District: "
						+ balod.getDistrict() + " and subDistrict: " + balod.getSubDistrict() + " 12",
						request);
				return "Error";
			} else if (balod.getDistrict().equals("BalodaBazar")) {
				BalodaBazar copybean = new BalodaBazar();
				try {
					BeanUtils.copyProperties(copybean, balod);
					districtService.insertOrUpdateBalodRecord(copybean);
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + " with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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
					//11 -> Update file with file id :
					//12 -> By Cliking on fileId
					commonService.insertLogs(uId,
							"11 " + balod.getFileId() + "with District: " + balod.getDistrict()
									+ " and subDistrict: " + balod.getSubDistrict() + " 12",
							request);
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

	public Balod isBlack(Balod balod) {
		if (balod.getAddress1().equals(""))
			balod.setAddress1("NA");
		if (balod.getAddress2().equals(""))
			balod.setAddress2("NA");
		if (balod.getArea().equals(""))
			balod.setArea("NA");
		if (balod.getAreaName().equals(""))
			balod.setAreaName("NA");
		if (balod.getAreaType().equals(""))
			balod.setAreaType("NA");
		if (balod.getAreaUnit().equals(""))
			balod.setAreaUnit("NA");
		if (balod.getBookNo().equals(""))
			balod.setBookNo("NA");
		if (balod.getCaste1().equals(""))
			balod.setCaste1("NA");
		if (balod.getCaste2().equals(""))
			balod.setCaste2("NA");
		if (balod.getDocumentNo().equals(""))
			balod.setDocumentNo("NA");
		if (balod.getDocumentType().equals(""))
			balod.setDocumentType("NA");
		if (balod.getFileId().equals(""))
			balod.setFileId("NA");

		if (balod.getHalkaNo().equals(""))
			balod.setHalkaNo("NA");
		if (balod.getHouseNo().equals(""))
			balod.setHouseNo("NA");
		if (balod.getKhasraNo().equals(""))
			balod.setKhasraNo("NA");
		if (balod.getMarketValue().equals(""))
			balod.setMarketValue("NA");
		if (balod.getPageFrom().equals(""))
			balod.setPageFrom("NA");
		if (balod.getPageTo().equals(""))
			balod.setPageTo("NA");

		if (balod.getPanNo1().equals(""))
			balod.setPanNo1("NA");
		if (balod.getPanNo2().equals(""))
			balod.setPanNo2("NA");
		if (balod.getPartyName1().equals(""))
			balod.setPartyName1("NA");
		if (balod.getPartyName2().equals(""))
			balod.setPartyName2("NA");
		if (balod.getPartyType1().equals(""))
			balod.setPartyType1("NA");
		if (balod.getPartyType2().equals(""))
			balod.setPartyType2("NA");

		if (balod.getRegistrationDistrict().equals(""))
			balod.setRegistrationDistrict("NA");
		if (balod.getRegistrationFee().equals(""))
			balod.setRegistrationFee("NA");

		if (balod.getRelativeName1().equals(""))
			balod.setRelativeName1("NA");
		if (balod.getRelativeName2().equals(""))
			balod.setRelativeName2("NA");
		if (balod.getRelativeType1().equals(""))
			balod.setRelativeType1("NA");
		if (balod.getRelativeType2().equals(""))
			balod.setRelativeType2("NA");
		if (balod.getRevenueDistrict().equals(""))
			balod.setRevenueDistrict("NA");
		if (balod.getSaleValue().equals(""))
			balod.setSaleValue("NA");

		if (balod.getSex1().equals(""))
			balod.setSex1("NA");
		if (balod.getSex2().equals(""))
			balod.setSex2("NA");
		if (balod.getSrLocation().equals(""))
			balod.setSrLocation("NA");
		if (balod.getStampDuty().equals(""))
			balod.setStampDuty("NA");
		if (balod.getTehsil().equals(""))
			balod.setTehsil("NA");
		if (balod.getVillageCode().equals(""))
			balod.setVillageCode("NA");

		if (balod.getVillageName().equals(""))
			balod.setVillageName("NA");
		if (balod.getVolumeNo().equals(""))
			balod.setVolumeNo("NA");
		if (balod.getWardName().equals(""))
			balod.setWardName("NA");

		if (balod.getDateOfRegistration().equals(""))
			balod.setDateOfRegistration("NA");

		if (balod.getAddress1Hindi().equals(""))
			balod.setAddress1Hindi("ना");
		if (balod.getAddress2Hindi().equals(""))
			balod.setAddress2Hindi("ना");

		if (balod.getPartyName1Hindi().equals(""))
			balod.setPartyName1Hindi("ना");
		if (balod.getPartyName2Hindi().equals(""))
			balod.setPartyName2Hindi("ना");
		if (balod.getRelativeName1Hindi().equals(""))
			balod.setRelativeName1Hindi("ना");

		if (balod.getRelativeName2Hindi().equals(""))
			balod.setRelativeName2Hindi("ना");
		if (balod.getVillageNameHindi().equals(""))
			balod.setVillageNameHindi("ना");

		if (balod.getWardNameHindi().equals(""))
			balod.setWardNameHindi("ना");

		return balod;
	}

	// create by ankush
	@RequestMapping(value = "/pdfUpload", method = RequestMethod.GET)
	public String uploadBulk3(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "departments/fileBulkUpload";
	}

	private boolean isUpdateStatus(Users userDetails) {
		if (userDetails == null || userDetails.getUserId().equalsIgnoreCase("root"))
			return false;

		if ((userDetails.getUserId().contains("UploadUser") && userDetails.getUpload() == true
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))) {
			return true;
		}

		return false;
	}

	public String formatQueryDate(String date) {
		String[] split = date.split("-");

		if (split.length != 3) {
			return date;
		}
		if (split[0].length() == 4) {
			return date;
		} else {
			return split[2] + "-" + split[1] + "-" + split[0];
		}

	}

	/*
	 * 
	 * The Restcontroller get district data on home page
	 *
	 */

	@GetMapping("/getActivitis")
	@ResponseBody
	public ArrayList<Map<String, String>> getActivities(HttpServletRequest request, Model model,
			@RequestParam("uid") String uId, @RequestParam("userType") String userType,
			@RequestParam("officeLevel") String officeLevel) {

		// update by ankush on 18-01-2022
		String pendingFilesUser = (String) request.getSession(false).getAttribute("pendingFilesUser");

		if (uId.equals("root")) {

			ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts = commonService
					.getAllFilesStatusOneByOneDistricts(userType, officeLevel, uId);
			return allFilesStatusOneByOneDistricts;

		}

		if (pendingFilesUser != null) {

			if (pendingFilesUser.equals("1")) {

				ArrayList<Map<String, String>> allFilesStatusOneByOneDistrictsForUploadUser = commonService
						.getAllFilesStatusOneByOneDistrictsForUploadUser(officeLevel, userType, uId);
				return allFilesStatusOneByOneDistrictsForUploadUser;
			}
		} else {

			if (userType.equals("Administrator")) {

				if (officeLevel.equals("Headquarters / Head Office")) {

					ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts = commonService
							.getAllFilesStatusOneByOneDistricts(officeLevel, userType, uId);
					return allFilesStatusOneByOneDistricts;

				}

				else if (officeLevel.equals("District Registrar Office")
						|| officeLevel.equals("Deputy Registrar Office")) {
					// For one by one District with Files Status(P,A,R,U)
					ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts = commonService
							.getAllFilesStatusOneByOneDistricts(officeLevel, userType, uId);
					return allFilesStatusOneByOneDistricts;

				}
			}

			else if (userType.equals("User")) {
				if (officeLevel.equals("Headquarters / Head Office")) {
					// For one by one District with Files Status(P,A,R,U)
					ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts = commonService
							.getAllFilesStatusOneByOneDistricts(officeLevel, userType, uId);
					return allFilesStatusOneByOneDistricts;
				}

				else if (officeLevel.equals("District Registrar Office")
						|| officeLevel.equals("Deputy Registrar Office")) {
					// For one by one District with Files Status(P,A,R,U)
					ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts = commonService
							.getAllFilesStatusOneByOneDistricts(officeLevel, userType, uId);
					return allFilesStatusOneByOneDistricts;
				}

			}
		}

		return null;
	}
	
	
	/*
	 * 
	 * The Rest controller get Updated district data on home page
	 *
	 */

	@GetMapping("/getUpdateHome")
	public String getUpdateHome(HttpServletRequest request, ModelMap model) {
		counterController.countAllFiles();
		return null;
	}

	
	
	// Add By :- kamal
    // Date :- 08-12-2022
        @RequestMapping(value = "/bulkPdfReplace", method = RequestMethod.GET)
        public String bulkPdfReplace(ModelMap model, HttpServletRequest request) {
            String uId = modelInitializer.getId(request);
            if (uId == null)
                return "error";

            return "departments/bulkPdfReplace";
        }

}
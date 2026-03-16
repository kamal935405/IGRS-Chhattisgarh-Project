package com.ak.controllers;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.NoSuchFileException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mobile.device.Device;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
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
import com.ak.modals.VolumeSequenceData;
import com.ak.services.CommonService;
import com.ak.services.DataVerifyService;
import com.ak.services.DaycareService;
import com.ak.services.DistrictService;
import com.ak.services.TempDataService;
import com.ak.services.VolumeSequenceService;
import com.ak.utils.FileUtils;
import com.ak.utils.FileUtilsMobile;
import com.ak.utils.Utils;
import com.upload.controller.DataEntryController;

/*
 *	@Author
 *	Preeti Rani
 *  Started 3-11-2020 to till
 *  
 */

@Controller
@SuppressWarnings("unchecked")
public class FileController {

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private Utils utils;
	@Autowired
	private CommonService commonService;
	@Autowired
	private DaycareService daycareService;
	@Autowired
	private DistrictService districtService;
	@Autowired
	private UpdateController updateController;
	@Autowired
	private DataEntryController dataEntryController;

	@Autowired
	private FileUtils fileUtils;


	@Autowired
	private FileUtilsMobile fileUtilsMobile;
	@Autowired
	private DataVerifyService dataVerifyService;


	@Autowired
	private QCUserController qcUserController;

	@Autowired
	private TempDataService tempDataService;
	
	@Autowired
	private VolumeSequenceService volumeSequenceService;

	boolean checkBalodaBazarVolumeSequence;

	
	@GetMapping(value = "/errFile")
	public String downloadErrorFile(HttpServletRequest request, HttpServletResponse response) {
		if (modelInitializer.getId(request) == null)
			return "error";
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		fileUtils.downloadFile(response, "ErrorFile.txt", path, false, "", "");
		return null;
	}

	@GetMapping(value = "/csvTemplate")
	public String csvTemplate(HttpServletRequest request, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("district") String district, HttpServletResponse response) throws IOException {
		if (subDistrict.equals("RegisterFile")) {
			fileUtils.csvTemplate(subDistrict);
		} else {
			if (subDistrict.equals(""))
				fileUtils.csvTemplate(district);
			else
				fileUtils.csvTemplate(subDistrict);
		}
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		fileUtils.downloadFile(path, subDistrict + "_Template.csv", response, false);
		return null;
	}


	void createFailedFile(StringBuffer errors, HttpServletRequest request) {
		String msg = errors.toString();
		byte[] msgdata = msg.getBytes();

		ByteArrayOutputStream arrayOutputStream = (ByteArrayOutputStream) request.getSession(false)
				.getAttribute("errFile");
		try {
			arrayOutputStream.write(msgdata);
		} catch (IOException e) {

		}

	}

	public Boolean checkHindiCharacterInHindiColumn(String data) {
		String noSpaceStr = data.replaceAll("\\s", "");
		String specialChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY?";
			for (int i = 0; i < noSpaceStr.length(); i++) {
				if (specialChars.contains(noSpaceStr.substring(i, i + 1))) {
					return true;
				}
			}
		return false;
	}

	String checkPartyType1(String partyType) {
		String partyType1=partyType.toUpperCase();
		
		if (partyType1.toUpperCase().startsWith("S"))
			partyType1 = "Seller";
		else if (partyType1.startsWith("D"))
			partyType1 = "Donor";
		else if (partyType1.startsWith("L"))
			partyType1 = "Lessor";
		else if (partyType1.startsWith("M"))
			partyType1 = "Mortgager";
		else if (partyType1.startsWith("P") && partyType1.contains("1"))
			partyType1 = "Party 1";
		else if (partyType1.startsWith("H"))
			partyType1 = "Hak tyag karta";
		else if (partyType1.startsWith("T"))
			partyType1 = "Transferor";
		
		return partyType1;
	}

	String checkPartyType2(String partyType) {
		String partyType2=partyType.toUpperCase();
		if ((partyType2.startsWith("P") && partyType2.contains("2")))
			partyType2 = "Party 2";
		else if (partyType2.startsWith("D"))
			partyType2 = "Donee";
		else if (partyType2.startsWith("L"))
			partyType2 = "Lessee";
		else if (partyType2.startsWith("M"))
			partyType2 = "Mortgagee";
		else if (partyType2.startsWith("P"))
			partyType2 = "Purchaser";
		else if (partyType2.startsWith("G"))
			partyType2 = "Grahita";
		else if (partyType2.startsWith("T"))
			partyType2 = "Transferee";
		
		return partyType2;
	}

	

	/*----------------------------------------------------------------*/

	@GetMapping(value = "/viewFile")
	public String viewFile(Device currentDevice, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("id") String id, @RequestParam("sno") String sno, @RequestParam("prFlage") String prFlage,
			@RequestParam("name") String name) throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		HttpSession session = request.getSession(false);

		session.setAttribute("fileId", id);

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

			// update by ankush
			if (currentDevice.isMobile() || currentDevice.isTablet()) {
				count = fileUtilsMobile.viewFileInMobile(id, location, webLocation);
			} else
				// split PDF and return total page's count for desktop
				count = fileUtils.viewFile(id + ".pdf", webLocation, location, modelInitializer.getId(request) + ",v",
						false);

			// split PDF into PNG and return total page's count for desktop

			session.setAttribute("count", count);

			out.println(id + "<@>" + count);
		} else {

			location = commonService.getLocation(Integer.parseInt(sno), subDistrict, district, "sno");
			fileUtils.viewFile(id, webLocation, location, modelInitializer.getId(request), false);

			out.print(id);
		}

		commonService.insertLogs(uId,
				// 6 -> Viewed File of
				"6 District:" + district + ", SubDistrict: " + subDistrict + " with fileId " + id + ".", request);
		return null;

	}

	@GetMapping(value = "/deleteStaticResourcesFile")
	public @ResponseBody String deleteStaticResourcesFile(HttpServletRequest request) {
		String webLocation = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		HttpSession session = request.getSession(false);
		String fileId = (String) session.getAttribute("fileId");
		String count = (String) session.getAttribute("count");

		File file = new File(webLocation + fileId + ".pdf");
		if (file.exists()) {
			file.delete();
		}

		try {
			if (count != null || count != "") {
				for (int i = 1; i <= Integer.parseInt(count); i++) {
					File pdfFile = new File(webLocation + fileId + "@" + i + ".pdf");
					if (pdfFile.exists()) {
						pdfFile.delete();
					} else {
						File pngImage = new File(webLocation + fileId + "@" + i + ".png");
						if (pngImage.exists())
							pngImage.delete();

					}
				}
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		return "true";
	}

	/*
	 * Update :- kamal Date:-15/12/2021 Api note:- Delete file from folder location
	 * and main table database
	 */

	@GetMapping(value = "/deleteFile")
	public String deleteFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("id") String id, @RequestParam("sno") String sno, @RequestParam("prFlage") String prFlage,
			@RequestParam("name") String name, RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		String location;

		if (!uId.equals("root")) {
			flashAttributes.addFlashAttribute("msg", "You are not authorized to Delete this file");
		} else {
			location = commonService.getLocation(Integer.parseInt(sno), subDistrict, district, "sno");
			File fileLocation = new File(location + id + ".pdf");
			if (fileLocation.exists()) {
				fileLocation.delete();

			}
			commonService.deleteFileByFileIdAndDistrict(sno, district);

			/**
			 * @update @Ankush
			 * @since 27-10-2022
			 * @Api-note -> delete data from temp table
			 */
			this.tempDataService.deleteDataFromTemp(district, subDistrict, id);

			flashAttributes.addFlashAttribute("msg", "Data Deleted Successfully ");
		}
		return "redirect:/verifyDashboard";
	}

	@GetMapping(value = "/downloadFile")
	public String downloadFile(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("fileId") String fileId, @RequestParam("sno") String sno,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		String location;
		if (uId == null)
			return "error";

		location = commonService.getLocation(Integer.parseInt(sno), subDistrict, district, "sno");
		fileUtils.downloadFile(response, fileId + ".pdf", location, false,
				request.getServletContext().getRealPath("/") + "staticResources/pdfs/",
				modelInitializer.getId(request));

		commonService.insertLogs(uId, "Downloaded File of District: " + district + ", SubDistrict: " + subDistrict
				+ " with fileId " + fileId + ".", request);

		return null;

	}

	@PostMapping(value = "/updateFile")
	public @ResponseBody Map<String, Object> updateFile(ModelMap model, HttpServletResponse response,
			HttpServletRequest request, @RequestParam("sno") String sno, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, RedirectAttributes flashAttributes)
			throws IllegalAccessException, InvocationTargetException {

		HttpSession session = request.getSession(false);
		UserBean uBean = (UserBean) session.getAttribute("uBean");

		if (!uBean.getUpdate()) {
			return Collections.emptyMap();
		}
		Map<String, Object> map = new HashMap<>();

		List<Balod> balod = new ArrayList<>();
		if (district.equals("Balod")) {
			ArrayList<Balod> records = districtService.retrieveBalodRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("BalodaBazar")) {
			ArrayList<BalodaBazar> records =  districtService.retrieveBalodaBazarRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Bastar")) {
			ArrayList<Bastar> records =  districtService.retrieveBastarRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Bemetara")) {
			ArrayList<Bemetara> records =  districtService.retrieveBemetaraRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Bilaspur")) {
			ArrayList<Bilaspur> records  = districtService.retrieveBilaspurRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Dantewada")) {
			ArrayList<Dantewada> records =  districtService.retrieveDantewadaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Dhamtari")) {
			ArrayList<Dhamtari> records =  districtService.retrieveDhamtariRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Durg")) {
			ArrayList<Durg> records =  districtService.retrieveDurgRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Gariyaband")) {
			ArrayList<Gariyaband> records =  districtService.retrieveGariyabandRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("JanjgirChampa")) {
			ArrayList<JanjgirChampa> records = districtService.retrieveJanjgirChampaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Jashpur")) {
			ArrayList<Jashpur> records = districtService.retrieveJashpurRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Kanker")) {
			ArrayList<Kanker> records = districtService.retrieveKankerRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Kawardha")) {
			ArrayList<Kawardha> records = districtService.retrieveKawardhaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Korba")) {
			ArrayList<Korba> records = districtService.retrieveKorbaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Koriya")) {
			ArrayList<Koriya> records = districtService.retrieveKoriyaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Mahasamund")) {
			ArrayList<Mahasamund> records = districtService.retrieveMahasamundRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Mungeli")) {
			ArrayList<Mungeli> records  = districtService.retrieveMungeliRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Raigarh")) {
			ArrayList<Raigarh> records  = districtService.retrieveRaigarhRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Raipur")) {
			ArrayList<Raipur> records = districtService.retrieveRaipurRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Rajnandgaon")) {
			ArrayList<Rajnandgaon> records = districtService.retrieveRajnandgaonRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		} else if (district.equals("Sarguja")) {
			ArrayList<Sarguja> records = new ArrayList<>();

			records = districtService.retrieveSargujaRecords(sno, district, subDistrict);

			for (Object source : records) {
				Balod balodData = new Balod();
				BeanUtils.copyProperties(balodData, source);
				balod.add(balodData);
			}
		}


		map.put("department", balod);

		String fileId = balod.get(0).getFileId();
		// update by ankush for reject track.....

		List<String> dataList = dataVerifyService.getDataVerifyRejectTrackByDistrictAndSubDistrict(district,
				subDistrict, fileId);

		map.put("rejectColumn", dataList);
		return map;
	}

	@GetMapping(value = "/generateReport")
	public String generateReport1(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict) {
		String[] snos = request.getParameterValues("snos");
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		String userType = daycareService.getUserDetailsByUID(uId);
		if (snos != null && snos.length > 0) {

			fileUtils.generateBalodReport(districtService.retrieveBalodRecords(snos), location, response, userType, "");
		} else {
			ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params");
			if (district.equals("Balod")) {
				fileUtils.generateBalodReport(districtService.retrieveRecords(params, subDistrict, "A"), location,
						response, userType, "");
			} else
				fileUtils.generateBalodReport(districtService.retrieveRecords(params, subDistrict, "A"), location,
						response, userType, "");

		}
		commonService.insertLogs(uId,
				// 8 -> Generated Report of District
				"8 " + district + ", SubDistrict:" + subDistrict + ".", request);
		return null;
	}

	@GetMapping(value = "/generateAllReport")
	public String generateReported(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		boolean rights = false;
		String right = (String) request.getSession(false).getAttribute("totalPages");
		String pendingFilesUser = (String) request.getSession(false).getAttribute("pendingFilesUser");
		if (right != null && (right == "1" || right.equals("1"))) {
			rights = true;
		}

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if (userDetails.getUserId().equals("HardibazarUploadUser")
				|| userDetails.getUserId().equals("Katghorasruser")) {
			pendingFilesUser = "1";
		}
		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		if (pendingFilesUser != null) {

			if (pendingFilesUser.equals("1")) {

				// update by ankush
				ArrayList<Map<String, String>> allFiles = commonService
						.getAllFilesOneByOneSubDistrictByUserId(officeLevel, userType, uId, rights);


				fileUtils.generateReportForUploadedUser(allFiles, location, response, userType, "");

			}
		} else {
			fileUtils.generateReport(
					commonService.getAllFilesStatusOneByOneSubDistricts(officeLevel, userType, uId, rights), location,
					response, userType, uId, "");
		}
		// 9 -> Generated Report of District Status
		commonService.insertLogs(uId, "9", request);

		return null;
	}

	@PostMapping(value = "/generateReport")
	public String generateReport(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String userType = daycareService.getUserDetailsByUID(uId);

		String[] snos = request.getParameterValues("snos");
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (snos != null && snos.length > 0) {

			fileUtils.generateBalodReport(districtService.retrieveBalodRecords(snos), location, response, userType, "");
		} else {
			ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params");

			fileUtils.generateBalodReport(districtService.retrieveBalodRecords(params, ""), location, response,
					userType, "");

		}
		commonService.insertLogs(uId, "Generated Report", request);
		return null;
	}

	@PostMapping(value = "/generateApprovedReports")
	public String generateApprovedReports(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		String subDistrict = request.getParameter("subDistrict");
		String district = request.getParameter("district");
		String status = request.getParameter("statusBut");

		String locations = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params");

		if (params == null) {
			params = new ArrayList<>();

		} else

			params.remove(0);
		params.add(0, status + "@status");

		fileUtils.generateReportForAllDistrict(
				districtService.retrieveDistrictRecords(params, subDistrict, status, district, uId, false, ""),
				locations, response, status, subDistrict);
		// 8 -> Generated Report of district:
		commonService.insertLogs(uId, "8 " + district + " and subdistrict: " + subDistrict, request);

		return null;
	}

	// Fo
	@PostMapping(value = "/generateReports")
	public String generateReportA(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		String uId = modelInitializer.getId(request);
		String[] snos = request.getParameterValues("snos1");
		String subDistrict = request.getParameter("subDistrict");
		String district = request.getParameter("district");
		String status = request.getParameter("statusBut");

		String loc = null;
		String id = null;

		if (status.equals("D")) {
			List<CommonModal> commonModals = new ArrayList<>();

			for (int i = 0; i < snos.length; i++) {
				if (snos[i] != null) {
					ArrayList<CommonModal> retrieveRecords = districtService.retrieveRecords(snos[i], district,
							subDistrict);

					// add for report generate
					commonModals.addAll(retrieveRecords);

					loc = retrieveRecords.get(0).getLocation();

					id = retrieveRecords.get(0).getFileId();

					// delete from main table
					commonService.deleteFileByFileIdAndDistrict(snos[i], district);
					/**
					 * @update @Ankush
					 * @since 01-02-2023
					 * @Api-note -> delete data from Temp table
					 */
					this.tempDataService.deleteDataFromTemp(district, subDistrict, id);

					// delete PDF from location
					File fileLocation = new File(loc + id + ".pdf");
					if (fileLocation.exists()) {
						fileLocation.delete();
					}
				}

			}
			// generate Report
			fileUtils.generateBulkDeleteReport(response, commonModals);

		} else {

			int[] snoTemp = new int[snos.length];
			for (int i = 0; i < snos.length; i++) {
				snoTemp[i] = Integer.parseInt(snos[i]);
			}

			if (status.equals("All Approved")) {

				try {
					if (updateController.approveAll(null, request, response, snos, subDistrict, district, snoTemp)) {
						// 17 -> Bulk approved By User-Id:
						commonService.insertLogs(uId, "17" + uId + " and Sub-District:" + subDistrict, request);
						status = "A";
					}
				} catch (NoSuchFileException ex) {
					flashAttributes.addFlashAttribute("msg", "pdf can't uploaded");
					return "redirect:/verifyDashboard";
				}
			}

			if (uId.equals("root")) {
				model.addAttribute("DeleteButton", "1");
			}

			String locations = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

			StringBuffer errors = new StringBuffer();
			ArrayList<String> list = new ArrayList<>();
			for (int i = 0; i < snoTemp.length; i++) {
				if (snoTemp[i] != -1) {
					list.add(String.valueOf(snoTemp[i]));
				} else {
					// generate a error file by ankush
					errors.append("something went wrong. please contact administrator for fileID: ");

				}
			}

			int index = 0;
			String[] temp = new String[list.size()];
			for (String str : list) {
				temp[index++] = str;
			}

			if (!status.equals("A"))
				snos = temp;

			if (snos != null && snos.length > 0) {
				if (district.equals("Balod"))
					fileUtils.generateBalodReport(districtService.retrieveBalodRecords(snos), locations, response,
							status, subDistrict);
				else if (district.equals("BalodaBazar")) {
					fileUtils.generateBalodaBazarReport(districtService.retrieveBalodaBazarRecords(snos), locations,
							response, status, subDistrict);
				} else if (district.equals("Bastar")) {
					fileUtils.generateBastarReport(districtService.retrieveBastarRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Bemetara")) {
					fileUtils.generateBemetaraReport(districtService.retrieveBemetaraRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Bilaspur")) {
					fileUtils.generateBilaspurReport(districtService.retrieveBilaspurRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Dantewada")) {
					fileUtils.generateDantewadaReport(districtService.retrieveDantewadaRecords(snos), locations,
							response, status, subDistrict);
				} else if (district.equals("Dhamtari")) {
					fileUtils.generateDhamtariReport(districtService.retrieveDhamtariRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Durg")) {
					fileUtils.generateDurgReport(districtService.retrieveDurgRecords(snos), locations, response, status,
							subDistrict);
				} else if (district.equals("Gariyaband")) {
					fileUtils.generateGariyabandReport(districtService.retrieveGariyabandRecords(snos), locations,
							response, status, subDistrict);
				} else if (district.equals("JanjgirChampa")) {
					fileUtils.generateJanjgirChampaReport(districtService.retrieveJanjgirChampaRecords(snos), locations,
							response, status, subDistrict);
				} else if (district.equals("Jashpur")) {
					fileUtils.generateJashpurReport(districtService.retrieveJashpurRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Kanker")) {
					fileUtils.generateKankerReport(districtService.retrieveKankerRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Kawardha")) {
					fileUtils.generateKawardhaReport(districtService.retrieveKawardhaRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Korba")) {
					fileUtils.generateKorbaReport(districtService.retrieveKorbaRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Koriya")) {
					fileUtils.generateKoriyaReport(districtService.retrieveKoriyaRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Mahasamund")) {
					fileUtils.generateMahasamundReport(districtService.retrieveMahasamundRecords(snos), locations,
							response, status, subDistrict);
				} else if (district.equals("Mungeli")) {
					fileUtils.generateMungeliReport(districtService.retrieveMungeliRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Raigarh")) {
					fileUtils.generateRaigarhReport(districtService.retrieveRaigarhRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Raipur")) {
					fileUtils.generateRaipurReport(districtService.retrieveRaipurRecords(snos), locations, response,
							status, subDistrict);
				} else if (district.equals("Rajnandgaon")) {
					fileUtils.generateRajnandgaonReport(districtService.retrieveRajnandgaonRecords(snos), locations,
							response, status, subDistrict);
				} else if (district.equals("Sarguja")) {
					fileUtils.generateSargujaReport(districtService.retrieveSargujaRecords(snos), locations, response,
							status, subDistrict);
				}
			} else {
					ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params");
					fileUtils.generateBalodReport(districtService.retrieveRecords(params, subDistrict, status),
							locations, response, status, subDistrict);
			}

			commonService.insertLogs(uId,
					// 8 -> Generated Report of district:
					"8 " + district + " and subdistrict: " + subDistrict, request);
		}
		return null;
	}

	// For Reject and Pending file in verify page (Correct)
	@GetMapping(value = "/generateReports1")
	public String generateReportA1(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("status") String status,
			@RequestParam("district") String district, @RequestParam(name = "isFull", required = false) String isFull) {
		String uId = modelInitializer.getId(request);

		if (uId == null)
			return "error";
		String locations = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params");
		// update by ankush
		if (params == null) {
			params = new ArrayList<>();

		} else

			params.remove(0);
		params.add(0, status + "@status");

		fileUtils.generateReportForAllDistrict(
				districtService.retrieveDistrictRecords(params, subDistrict, status, district, uId, false, isFull),
				locations, response, status, subDistrict);

		return null;
	}

	/* method create by ankush */
	public String modifyDateFormate(String date) {
		if (date == null || date.contains("n") || date.contains("N") || date.contains("a") || date.contains("A"))
			return "NA";

		date = date.trim();
		if (date.contains("/"))
			date = date.replaceAll("/", "-");

		try {
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-mm-yyyy");
			return simpleDateFormat.format(simpleDateFormat.parse(date));
		} catch (ParseException e) {
		}
		return "NA";
	}

	/* create by ankush 08/11/2021 */
	private void styleOnExcelAfterSuccess(MultipartFile csv, String fileName, HttpServletRequest request) {

		HSSFWorkbook hwb = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		boolean flg = false;
		if (hwb == null) {
			try {
				hwb = convertCSVToXLS(csv);
				flg = true;
			} catch (IOException e) {
			}
		}

		HSSFSheet sheet = hwb.getSheetAt(0);
		for (int i = 0; i < sheet.getPhysicalNumberOfRows(); i++) {
			HSSFRow hssfRow = sheet.getRow(i);
			HSSFCell createdCell;
			if (flg) {
				createdCell = hssfRow.createCell(2);
			}

			if (i == 0) {
				createdCell = hssfRow.getCell(2);
				createdCell.setCellValue("Status");
				continue;
			}
			HSSFCell cell = hssfRow.getCell(1);
			if (cell == null) {
				continue;
			}

			String cellValue = cell.getStringCellValue();

			if ((cellValue + ".pdf").equalsIgnoreCase(fileName)) {
				createdCell = hssfRow.getCell(2);
				createdCell.setCellValue("YES");
			}

		}
		request.getSession(false).setAttribute("workbook", hwb);
	}

	/* convert CSV to Excel */
	@SuppressWarnings("deprecation")
	private HSSFWorkbook convertCSVToXLS(MultipartFile csv) throws IOException {

		ArrayList<ArrayList<String>> arList = new ArrayList<>();
		ArrayList<String> al = null;

		String thisLine;
		DataInputStream myInput = new DataInputStream(csv.getInputStream());

		while ((thisLine = myInput.readLine()) != null) {
			al = new ArrayList<>();
			String[] strar = thisLine.split(",");

			for (int j = 0; j < strar.length; j++) {
				// My Attempt (BELOW)
				String edit = strar[j].replace('\n', ' ');
				al.add(edit);
			}

			arList.add(al);
		}

		try {
			HSSFWorkbook hwb = new HSSFWorkbook();

			HSSFSheet sheet = hwb.createSheet("UTF-8");
			for (int k = 0; k < arList.size(); k++) {
				ArrayList<String> ardata =  arList.get(k);
				HSSFRow row = sheet.createRow((short) 0 + k);
				for (int p = 0; p < ardata.size(); p++) {
					HSSFCell cell = row.createCell((short) p);
					cell.setCellValue(ardata.get(p).toString());

				}
			}

			return hwb;

		} catch (Exception ex) {
		}
		return null;
	}

	@PostMapping(value = "/downloadExcel")
	public void downloadExcel(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("csvFile") MultipartFile csv) {
		HSSFWorkbook hwb = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");

		if (hwb == null) {
			styleOnExcelAfterSuccess(csv, "", request);
			hwb = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		}
		try {

			hwb.close();
			ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
			hwb.write(arrayOutputStream);

			/* return file */
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=\"upload_status_report.xls");

			response.getOutputStream().write(arrayOutputStream.toByteArray());
			request.getSession(false).removeAttribute("workbook");
		} catch (FileNotFoundException e) {

			e.printStackTrace();
		} catch (IOException e) {

			e.printStackTrace();
		}

	}

	// create by ankush ** for download err file
	@GetMapping(value = "/errFileDownload")
	public String downloadErrFile(HttpServletRequest request, HttpServletResponse response) {
		ByteArrayOutputStream arrayOutputStream = (ByteArrayOutputStream) request.getSession(false)
				.getAttribute("errFile");
		if (modelInitializer.getId(request) == null || arrayOutputStream == null)
			return "error";

		try {
			response.setContentType("text/text");
			response.setHeader("Content-Disposition", "attachment; filename=\"ErrorFile.txt");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
		} catch (IOException e) {
			e.printStackTrace();
		}

		request.getSession(false).removeAttribute("errFile");
		return null;
	}

	// create by ankush 11-11-2021
	@PostMapping(value = "/uploadBulk3", consumes = {
			MediaType.MULTIPART_FORM_DATA_VALUE })
	@ResponseBody
	public String uploadBulkByAnkush(@RequestParam("totalRequest") Integer totalRequest,
			@RequestParam("currentRequest") Integer currentRequest, @RequestParam("fileName") String fileName,
			@RequestParam("currentPdf") MultipartFile pdfFile, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request) {

		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		if (workbook == null || currentRequest == 0) {
			workbook = new HSSFWorkbook();
			HSSFSheet sheet = workbook.createSheet("UTF-8");
			HSSFRow row = sheet.createRow(currentRequest);
			HSSFCell cell = row.createCell(0);
			cell.setCellValue("File Id");
			cell = row.createCell(1);
			cell.setCellValue("Status");
			request.getSession().setAttribute("workbook", workbook);
		}

		/* write logic for save data */
		String flag = "";
		try {
			flag = commonService.savePdfFileIntoDB(pdfFile, fileName, district, subDistrict, currentRequest);
		} catch (Exception e) {
			e.printStackTrace();
		}

		HSSFSheet sheet = workbook.getSheetAt(0);
		HSSFRow row = sheet.createRow(currentRequest + 1);
		HSSFCell cell = row.createCell(0);
		cell.setCellValue(fileName.substring(0, fileName.lastIndexOf(".")));
		cell = row.createCell(1);

		cell.setCellValue(flag);
		request.getSession().setAttribute("workbook", workbook);

		if (totalRequest - 1 != currentRequest) {

			return Integer.toString(currentRequest + 1);
		}
		return "success";
	}

	@GetMapping(value = "/downloadExcelFileStatus")
	public String downloadStatusExcel(HttpServletRequest request, HttpServletResponse response) {
		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		if (workbook == null) {
			return null;
		}
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			workbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=\"upload_status_report.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
		} catch (IOException e) {

			e.printStackTrace();
		}
		return null;
	}

	/*-----------------------------------------------------------------------------
	-------------------------------- CSV Upload \ PDF Upload---------------------------------*/
	@GetMapping(value = "/csvUpload")
	public String uploadBulk(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "departments/csvUpload";
	}

	@PostMapping(value = "/csvUpload")
	public String csvUpload(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district,
			@RequestParam("userId") String userId, RedirectAttributes flashAttributes) throws IOException,
			 IllegalAccessException,
			SecurityException, IllegalArgumentException, InvocationTargetException {

		String uId = modelInitializer.getId(request);
		String flage = null;

		if (uId == null)
			return "error";

		if (csv.getOriginalFilename().indexOf(".csv") == -1) {
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
			flage = "Select a valid csv file.";
		} else {
			flage = uploadCSV(request, csv, subDistrict, district, userId);
			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All files have been uploaded successfully.");

			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Files couldn't be uploaded!");
				else {
					flashAttributes.addFlashAttribute("msg", "All files can't be uploaded successfully!");
				}
			}

		}
		return "redirect:/csvUpload";
	}

	private String uploadCSV(HttpServletRequest request, MultipartFile csv, String subDistrict, String district,
			String userId) throws  IOException, 
			 IllegalAccessException, SecurityException,
			IllegalArgumentException, InvocationTargetException {

		String uId = modelInitializer.getId(request);
		String flage = "Success";
		String flage1 = "Success";
		String errorFile = "Success";
		String matchWOrd = null;

		StringBuffer errors = new StringBuffer("");
		// District has no sub district condition
		String[] csvHeader = null;
		csvHeader = utils.getHeader(subDistrict);

		// For Hindi Support
		InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(csv.getBytes()), "UTF8");
		BufferedReader csvReader = new BufferedReader(isr);

		String line = "";
		int countLine = 0;
		boolean invalidLine = false;
		List<Integer> lines = new ArrayList<>();
		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				errorFile = "Failed";
				flage1 = "Failed";
				errors.append("\tDepartment " + subDistrict + " can't be instantiated!");
				break;
			}
			String[] data = line.split(",");
			invalidLine = false;
			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					errorFile = "Failed";
					flage1 = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				} else {
					errorFile = "Failed";
					flage1 = "Failed";
					errors.append("\tInvalid Line No.=" + countLine + "!\n");
				}

			} else {
				// update by ankush 01-12-2021>>remove else
				if (data.length == csvHeader.length) {
					if (countLine == 0) {
						for (int i = 0; i < csvHeader.length; i++) {
							if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
								flage = "Failed";
								flage1 = "Failed";
								errorFile = "Failed";
								errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
										+ csvHeader[i].trim() + ".\n");
								invalidLine = true;
							}
						}
						if (invalidLine)
							break outer;
					} else if (countLine > 0) {
							try {
							  if (!invalidLine) {
								//Check SubDistrict
								  String subDistrictName = subDistrict.substring(0, subDistrict.lastIndexOf("("));
								// Check sub-registrar special code in File-Id
								  if (!dataEntryController.matchSubDistrictCode(data[1].trim(),
										  subDistrictName, district)) {
										flage = "";
										lines.add(countLine);
										errors.append("Pdf special code is not correct in FileId:" + data[1].trim()
												+ "and value = " + matchWOrd + "  in Line No.:" + countLine
												+ " and column no= 1 !\n");
									}
								  else {
									// for FileId Exists
									  if(districtService.isFileIdExists(data[1].trim(),district,subDistrictName)) {
										  	flage = "";
											lines.add(countLine);
											errors.append("\tDuplicate Entry for Line No.:" + countLine
													+ " and File Id:-" + data[1].trim() + "\n");
									  }
										else {																					 											  											  							
										  // for Volume Number Exists										  
										  if(isCheckVolumeNoAndDocumentNoMatch(data[1].trim(),data[3].trim(),data[5].trim(),data[8].trim(),district,subDistrictName)) {
												flage = "";
												lines.add(countLine);
												errors.append("\tMismatch Volume/Document No in Line No.:" + countLine
														+ " and value = :-" + data[3].trim() + "/"+data[5].trim()+" with File Id:-"
														+ data[1].trim() + "  and column no:- 6 \n");
										  }
										  else {
											//Getting Year of Registration in file id
											  String extualVolumeNo=data[3].trim(); //Balrampur volume in register table -> Volume+year
											  if (district.equals("Sarguja") && subDistrictName.equals("Balrampur")) {
												  data[3]=data[3].trim()+data[8].trim().split("-")[2];
											  }
							
											// for Volume Number Exists
												if (!commonService.isVolumnNumberExists(data[3].trim(), district,
														subDistrictName)) {
													flage = "";
													lines.add(countLine);
													errors.append("\tNo Entry for Volume No.:" + data[3].trim() + " in Line No.:"
															+ countLine
															+ " in DB, First Fill in Register(Log) Forms then Upload. and File Id:-"
															+ data[1].trim() + "\n");
												}
												else {
													data[3]=extualVolumeNo; 
													//Contain Alphabet in Number(DocumentNo, PageFrom,PageTo)
													if(isContainAlphabetInNumber(data[5].trim(),data[6].trim(),data[7].trim(), district,
															subDistrictName)) {
														flage = "";
														lines.add(countLine);
														errors.append("\tContain Alphabet for DocumentNo./Page From/Page To  for Line No.:"
																+ countLine + " with value" + data[5] + "/"+data[6]+"/"+data[7]+" in File Id:-"
																+ data[1].trim() + "\n");
													}
													else {
														// validation for Page from and Page to
														if(!isPageFromIsLessThanPageTo(data[6].trim(),data[7].trim())) {
															flage = "";
															invalidLine = true;
															lines.add(countLine);
															errors.append(
																	"\tPAGE FROM greater than PAGE TO for Line No.:"
																			+ countLine + " and  Value:" + data[6] + "/"+data[7]+" and File Id:-"
																			+ data[1].trim() + "\n");
														}
														else {
																// for Correct Date-> Date of registration and date of upload
																String date = data[8];
																if (!(data[8].equals("NA") || data[8].equals(""))) {
																	 date = modifiedDate(data[8]);
																}
																if (date.contains("Error")) {
																	flage = "";
																	invalidLine = true;
																	lines.add(countLine);
																	errors.append("\tIncorrect Date format for Line No.:"
																			+ countLine + " and Column No.:9 and Value:" + data[8]
																			+ "  , Correct Date Formate:dd-mm-yyyy.and File Id:-"
																			+ data[1].trim() + "\n");
																}
																if ((!(data[4].contains("3") || data[4].contains("4")))
																		&& checkVolumeSequence(data[3].trim(), district, subDistrictName,
																				data[8])) {
																	flage = "";
																	lines.add(countLine);
																	errors.append(
																			"\tDate of Registration is incorrect ,It is not lies in between given volume Sequence Kindly Check !!!!!!  Line N0:- "
																					+ countLine + " and value = :-" + data[3].trim() + "/"
																					+ data[5].trim() + " with File Id:-" + data[1].trim()
																					+ "\n");
																}
																else if (date.equals("wrongDate")) {

																	flage = "";
																	invalidLine = true;
																	lines.add(countLine);
																	errors.append(
																			"\t Date of Registration year should between 1984 to 2018 for Line No.:"
																					+ countLine + " and Column No.:9 and Value:" + data[8]
																					+ ".and File Id:-" + data[1].trim()
																					+ "\n");

																}
																
																else {
																	data[8]=date;
																	
																			// for Correct Party type 1 Spelling Validation
																			if (data[30].equals("NA") || data[30].equals("")) {
																				flage = "";
																				invalidLine = true;
																				lines.add(countLine);
																				errors.append("\tEmpty Party type  for Line No.:"
																						+ countLine + " and Column No.:31 and Value:"
																						+ data[30] + " and File Id:-" + data[1].trim()
																						+ "\n");
																			} 
																			else{
																				String partyType1 = checkPartyType1(data[30]);
																				data[30] = partyType1;
																				// for Correct Party type 2 Spelling Validation
																				if (data[40].equals("NA") || data[40].equals("")) {
																					flage = "";
																					invalidLine = true;
																					lines.add(countLine);
																					errors.append("\tEmpty Party type  for Line No.:"
																							+ countLine + " and Column No.:41 and Value:"
																							+ data[40] + " and File Id:->" + data[1].trim()
																							+ "\n");
																				} else {
																					String partyType2 = checkPartyType2(data[40]);
																					data[40] = partyType2;
																					String hindiErrorValue=isContainHindiColumnContainEnglishChar(data);
																					boolean hindiErrorValueFlag=false;
																					if(!hindiErrorValue.equals("All Correct"))
																						hindiErrorValueFlag=true;
																						
																					if(hindiErrorValueFlag) {
																						flage = "";
																						lines.add(countLine);
																						errors.append(
																								"\tHindi Meta Data contain English Word/Specical character for Line No.:"
																										+ countLine + "and Value:-"+hindiErrorValue+" and File Id:-" + data[1].trim()
																										+ "\n");
																					}
																					else {
																						//Upload CSv 
																						if (!invalidLine) {
																							flage = uploadCSVFiles(userId, data, district, subDistrictName, uId,
																									request);
																							if (flage.contains("Meta Data")) {
																								flage = "";
																								lines.add(countLine);
																								errors.append("\tLarge Size of MetaData for Line No.:"
																										+ countLine + " and FileId.:" + data[1].trim()
																										+ " and File Id:-" + data[1].trim() + "\n");

																							}

																						}
																					}
																				}
																			}
																		
																	}
																}
															}
															
													}

												}

										  
									  }
								  }
							  }	
							  else {
								  errorFile = "Failed";
									flage1 = "Failed";
									errors.append("\tSomething wrong in data Please check  . Line No.:" + countLine
											+ " and File Id:-" + data[1].trim() + "\n");
									invalidLine = true;

									countLine++;
									continue;
							  }
							} catch (Exception e) {
								errorFile = "Failed";
								flage1 = "Failed";
								errors.append("\tSomething wrong in data Please check  . Line No.:" + countLine
										+ " and File Id:-" + data[1].trim() + "\n");
								invalidLine = true;

								countLine++;
								continue;

							}

						}
					}

				} 

				if (!flage.equals("Success")) {
					createFailedFileCSV(errors, request, invalidLine);
					errorFile = "Failed";
				}
				countLine++;

		}
		// update by ankush
		if (!flage1.equals("Success")) 
		{
			createFailedFileCSV(errors, request, invalidLine);
			errorFile = "Failed";
		}

		return errorFile;

	}



private String isContainHindiColumnContainEnglishChar(String[] data) {
	boolean invalidLine=false;
	int[] columnHindi = { 20, 32, 35, 42, 45 };
	// for Hindi Validation
	int i=0;
	for (int j = 0; j < columnHindi.length; j++) {
		i=columnHindi[j];
			if (!(data[i].equals("ना") || data[i].equals(""))) {
				invalidLine = checkHindiCharacterInHindiColumn(data[i]);
			}
			if (invalidLine)
				return data[i];
			
	}
		return "All Correct";
}



private boolean isPageFromIsLessThanPageTo(String pageFromData, String pageToData) {
			// validation for Page from and Page to
			return (Integer.valueOf(pageFromData) <= Integer.valueOf(pageToData));
	}

	private boolean isContainAlphabetInNumber(String documentNo, String pageFrom, String pageTo, String district,
				String subDistrictName) {
		//Contain Alphabet in Number
				boolean isContainNo = false;
				if ((district.equals("Bilaspur") && subDistrictName.equals("Bilha"))
						|| (district.equals("Koriya") && subDistrictName.equals("Bharatpur"))) {
					isContainNo = (!isContainNumber(pageFrom)) || (!isContainNumber(pageTo));
				} else {
					isContainNo = (!isContainNumber(documentNo)) || (!isContainNumber(pageFrom)) || (!isContainNumber(pageTo));
				}
				return isContainNo;
		}
	
	public boolean isContainNumber( String  data) {
		if (data == null) {
			return false;
		}
		String regex = "[0-9]+";
		Pattern p = Pattern.compile(regex);
		Matcher m = p.matcher(data);
		return m.matches();
	}

private boolean isCheckVolumeNoAndDocumentNoMatch(String fileIdData, String volumeNoData, String documentNoData, String dataofRegistrationData, String district,
			String subDistrict) {
	// update by kamal
	// Api note:- matching volume number and document no
	//true => data incorrect
	if (!fileIdData.equals("FILE ID")) {
		boolean flag = true; // true means "Error"
		String fileId = fileIdData.trim();
		String volumeNo = null;
		String matchWOrd = null;
		String documentNo = null;
		StringBuilder numbersBuilder1 = new StringBuilder();
		StringBuilder numbersBuilder2 = new StringBuilder();

		int startIndex = 0;
		int endIndex = 0;
		int k = 0;
		char[] ch = fileId.toCharArray();
		for (char c : ch) {
			int temp = (int) c;

			if ((temp <= 90 & temp >= 65))
				if (startIndex == 0) {
					startIndex = k;
				} else {
					endIndex = k;
				}
				++k;
			}
	
		try {
			if (endIndex == 0 || startIndex == 0) {
				return flag;
			} else if (fileId.substring(startIndex, endIndex + 1).length() > 2) {
				// Special Condition for Bharatpur(BHT) and Balrampur(BAL) case
				if (subDistrict.equalsIgnoreCase("Balrampur")
						|| subDistrict.equalsIgnoreCase("Bharatpur"))
					matchWOrd = fileId.substring(startIndex, endIndex + 1).split("(?<=\\G.{3})")[0];
				else
					matchWOrd = fileId.substring(startIndex, endIndex + 1).split("(?<=\\G.{2})")[0];
			} else {
				matchWOrd = fileId.substring(startIndex, endIndex + 1);
			}
			volumeNo = fileId.split(matchWOrd)[0];
			documentNo = fileId.split(matchWOrd)[1];
		} catch (Exception e) {
			return flag;
		}

		// Checking volume no with fileId break volume no and skip volumes
		// that contains alphabets in there volume no
		try {
			if (district.equals("Sarguja") && subDistrict.equals("Balrampur")) {
				// If SubDistrict is Balrampur
				String vol = volumeNoData.trim() + dataofRegistrationData.trim().split("-")[2];
				if (!volumeNo.equals(vol)) {
					return flag;
				}
			} else {
				if (!volumeNo.equals(volumeNoData.trim())) {
					String volume = null;
					if (volumeNoData.matches(".*[a-zA-Z]+.*")) {
						if (volumeNoData.trim().contains(" ")) {
							volume = volumeNoData.trim().split(" ")[0];
						} else {
							for (int i = 0; i < volumeNoData.trim().length(); i++) {
								char chere = volumeNoData.trim().charAt(i);
								if (Character.isDigit(chere)) {
									numbersBuilder1.append(chere);
								}
							}
							volume = numbersBuilder1.toString();
						}
						if (!volumeNo.equals(volume.trim())) {
							return flag;
						}
					} else {
						if (!volumeNo.equals(volumeNoData.trim())) {
							return flag;
						}
					}
				}
			}
		} catch (Exception e) {
			return flag;
		}

		// Checking Document no with fileId break vol no and skip vol no which
		// contains alphabets
		try {
			if ((district.equals("Bilaspur") && subDistrict.equals("Bilha"))
					|| (district.equals("Koriya") && subDistrict.equals("Bharatpur"))) {
				if (!documentNo.equals(documentNoData.trim())) {
					return flag;
				}
			} else {
				if (!documentNo.equals(documentNoData.trim())) {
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
						if (!document.equals(documentNoData.trim())) {
							return flag;
						}
					} else {
						if (!documentNo.equals(documentNoData.trim())) {
							return flag;
						}
					}
				}
			}

		} catch (Exception e) {
			return flag;
		}
	}
	return false;
}


	void createFailedFileCSV(StringBuffer errors, HttpServletRequest request, boolean invalidLine) throws IOException {
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		arrayOutputStream.write(errors.toString().getBytes());
		request.getSession(invalidLine).setAttribute("csvErrFile", arrayOutputStream);
	}

	
	String modifiedDate(String data1) {
		String correctDate = null;

		try {

			String date = data1.replaceAll("\\s", "");

			if (!"NA".equals(date) || !" ".equals(date)) {
				date = date.replace("'", "");
				date = date.replace("/", "-");
				date = date.replace("--", "-");

				date = date.replace(";", "");
				// condition
				// -->dd-m-yyyy dd-mmyyyy ;dd-mm-yyyy d-m-yyyy d-mm-yyyy dd-mm-yy dd--mm-yyyy
				// dd-mm--yyyy dd-m-yyyyy -- dd-myyyyy

				String d = date.split("-")[0];
				if (d.length() < 2) {
					d = "0" + d;
				} else if (d.length() > 2) 
					return "Date Error:" + data1;
				
				
					String m = date.split("-")[1];
					String yr = null;
					int n=m.length();
					if (n == 1) {
						m = "0" + m;
					} else if (n == 2) {
						m = m;
					} else if (n == 3) {
						m = m.substring(0, n - 1);
					} else if (n == 4) {
						m = m.substring(0, n - 2);
					} else if (n == 5) {
						yr = m;
						m = "0" + m.substring(0, n - 4);
						yr = yr.substring(1, yr.length());
					} else if (n == 6) {
						yr = m;
						m = m.substring(0, n - 4);
						yr = yr.substring(2, yr.length());
					} else
						return "Date Error:" + data1;

					String y;
					y = (yr == null)?date.split("-")[2]: yr;
					
					if (y.length() < 3) {
						y = (Integer.parseInt(y) > 21)?("19" + y):("20" + y);
					} 
					if (Integer.valueOf(y) < 1984 || Integer.valueOf(y) > 2018) {
						return "wrongDate";

					}

					correctDate = d + "-" + m + "-" + y;
				
			}
			else {
				return  "Date Error:" + data1;
			}
		} catch (Exception e) {
			correctDate = "Date Error:" + data1;
		}

		return correctDate;
	}

	private String uploadCSVFiles(String userId, String[] data, String district, String subDistrict, String uId,
			HttpServletRequest request)
			throws  IllegalAccessException,
			SecurityException, IllegalArgumentException, InvocationTargetException {

		Balod balod = new Balod();
		for (int i = 0; i < data.length; i++) {
			if (data[i].contains(";")) {
				data[i] = data[i].replaceAll(";", ",");
			}
			// add by @Ankush on 08-08-2022
			// ApiNote -> remove extra coma's
			data[i] = qcUserController.removeExtraComa(data[i]);
		}

		
		balod.setDistrict(district);
		balod.setSubDistrict(subDistrict);
		// update by ankush ==>> change status

		balod.setStatus("NP");
		balod.setPage("NA");
		balod.setComments("-");
		balod.setReasons("-");
		balod.setVerifiedBy("-");
		balod.setVerifiedDate("-");
		balod.setUploadedBy(userId);
		balod.setAddress1Hindi("न");
		balod.setAddress2Hindi("न");


		balod.setFileId(data[1].trim());

		balod.setUploadDate(Utils.getDate());

		balod.setVolumeNo(data[3]);
		balod.setBookNo(data[4]);
		balod.setDocumentNo(data[5]);
		balod.setPageFrom(data[6]);
		balod.setPageTo(data[7]);
		balod.setDateOfRegistration(data[8]);
		balod.setDocumentType(data[9]);

		// update by @Ankush on 11-09-2022
		balod.setRegistrationDistrict(district);
		balod.setSrLocation(data[11]);

		balod.setRevenueDistrict(data[12]);
		// end update by @Ankush

		balod.setMarketValue("0");
		balod.setSaleValue("0");
		balod.setStampDuty("0");
		balod.setRegistrationFee("0");
		balod.setTehsil(data[17]);
		balod.setAreaType("0");
		balod.setVillageName(data[19]);
		balod.setVillageNameHindi(data[20]);
		balod.setWardName("0");
		balod.setWardNameHindi("0");
		balod.setAreaName("0");
		balod.setHouseNo(data[24]);
		balod.setHalkaNo(data[25]);
		balod.setVillageCode("0");
		balod.setKhasraNo(data[27]);
		balod.setArea("0");
		balod.setAreaUnit("0");
		balod.setPartyType1(data[30]);

		balod.setPartyName1(data[31]);
		balod.setPartyName1Hindi(data[32]);

		balod.setRelativeType1("0");

		balod.setRelativeName1(data[34]);
		balod.setRelativeName1Hindi(data[35]);

		balod.setSex1("0");
		balod.setPanNo1(data[37]);
		balod.setCaste1("0");

		balod.setAddress1("0");
		balod.setPartyType2(data[40]);

		balod.setPartyName2(data[41]);
		balod.setPartyName2Hindi(data[42]);

		balod.setRelativeType2("0");

		balod.setRelativeName2(data[44]);
		balod.setRelativeName2Hindi(data[45]);

		balod.setSex2("0");
		balod.setPanNo2(data[47]);
		balod.setCaste2("0");

		balod.setAddress2("0");

		balod.setLocation("-");

		String error = "Success";

		if (district.equals("Balod"))
			districtService.insertOrUpdateBalodRecord(balod);
		else if (district.equals("BalodaBazar")) {
			BalodaBazar copybean = new BalodaBazar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Bastar")) {
			Bastar copybean = new Bastar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Bemetara")) {
			Bemetara copybean = new Bemetara();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Bilaspur")) {
			Bilaspur copybean = new Bilaspur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Dantewada")) {
			Dantewada copybean = new Dantewada();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Dhamtari")) {
			Dhamtari copybean = new Dhamtari();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Durg")) {
			Durg copybean = new Durg();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Gariyaband")) {
			Gariyaband copybean = new Gariyaband();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("JanjgirChampa")) {
			JanjgirChampa copybean = new JanjgirChampa();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Jashpur")) {
			Jashpur copybean = new Jashpur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Kanker")) {
			Kanker copybean = new Kanker();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		}

		else if (district.equals("Kawardha")) {
			Kawardha copybean = new Kawardha();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Korba")) {
			Korba copybean = new Korba();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Koriya")) {
			Koriya copybean = new Koriya();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Mahasamund")) {
			Mahasamund copybean = new Mahasamund();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Mungeli")) {
			Mungeli copybean = new Mungeli();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Raigarh")) {
			Raigarh copybean = new Raigarh();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Raipur")) {
			Raipur copybean = new Raipur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Rajnandgaon")) {
			Rajnandgaon copybean = new Rajnandgaon();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Sarguja")) {
			Sarguja copybean = new Sarguja();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException | InvocationTargetException e) {
				e.printStackTrace();
			}  catch (Exception e) {
				error = "Meta Data Large:" + e;
			}
		}

		// update by @Ankush
		// delete data from missing table
		// delete missing data if exits by documentNo
		//missingDataService.deleteMissingDocumentNo(balod);
		// delete missing data if exits by volume No 
	//	missingDataService.deleteMissingVolumeNo(balod);

		// 4 -> Uploaded Record of
		commonService.insertLogs(uId, "4 " + balod.getDistrict() + ", SubDistrict: " + balod.getSubDistrict()
				+ " with fileId " + balod.getFileId() + " CSV Data.", request);

		return error;
	}

	// create by ankush ** for download CSV err file date==13-11-2021
	@GetMapping(value = "/csvErrFile")
	@ResponseBody
	public String downloaECsvErrFile(HttpServletRequest request, HttpServletResponse response) {
		ByteArrayOutputStream arrayOutputStream = (ByteArrayOutputStream) request.getSession(false)
				.getAttribute("csvErrFile");
		if (modelInitializer.getId(request) == null || arrayOutputStream == null)
			return "error";

		try {
			response.setContentType("text/text");
			response.setHeader("Content-Disposition", "attachment; filename=\"CSV_ErrorFile.txt");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
		} catch (IOException e) {
			e.printStackTrace();
		}

		return null;
	}

	// add by kamal 08-12-2022
	@PostMapping(value = "/replaceBulkPdf", consumes = {
			MediaType.MULTIPART_FORM_DATA_VALUE })
	@ResponseBody
	public String replaceBulkPdf(@RequestParam("totalRequest") Integer totalRequest,
			@RequestParam("currentRequest") Integer currentRequest, @RequestParam("fileName") String fileName,
			@RequestParam("currentPdf") MultipartFile pdfFile, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request) {

		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		if (workbook == null || currentRequest == 0) {
			workbook = new HSSFWorkbook();
			HSSFSheet sheet = workbook.createSheet("UTF-8");
			HSSFRow row = sheet.createRow(currentRequest);
			HSSFCell cell = row.createCell(0);
			cell.setCellValue("File Id");
			cell = row.createCell(1);
			cell.setCellValue("Status");
			request.getSession().setAttribute("workbook", workbook);
		}
		String flag = "";

		try {

			if (subDistrict.contains("("))
				subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

			if (!dataEntryController.matchSubDistrictCode(fileName.substring(0, fileName.lastIndexOf(".")), subDistrict,
					district)) {
				flag = "Pdf special code is not correct";
			} else {
				try {
					flag = commonService.replacePdfIntoMainDB(pdfFile, fileName, district, subDistrict, currentRequest);
				} catch (Exception ex) {
					flag = "Some error ! Try again..";
					System.out.println("Error while saving delete file = " + fileName);
				}
			}

		} catch (Exception ex) {
			System.out.println("Error while saving file = " + fileName);
		}

		HSSFSheet sheet = workbook.getSheetAt(0);
		HSSFRow row = sheet.createRow(currentRequest + 1);
		HSSFCell cell = row.createCell(0);
		cell.setCellValue(fileName.substring(0, fileName.lastIndexOf(".")));
		cell = row.createCell(1);

		cell.setCellValue(flag);
		request.getSession().setAttribute("workbook", workbook);

		if (totalRequest - 1 != currentRequest) {

			return Integer.toString(currentRequest + 1);
		}
		return "success";
	}

	
	
	
	private boolean checkVolumeSequence(String volumeNo,String district,String subDistrict,String dateOfRegistration) {
		
		List<VolumeSequenceData> volSeqData = volumeSequenceService.getDataByVolumeNoFromVolumeSequence(volumeNo,
				district, subDistrict);
		
		if (!ObjectUtils.isEmpty(volSeqData)) {

			if (!(dateOfRegistration.split("-")[2].equals(volSeqData.get(0).getToYear())
					|| dateOfRegistration.split("-")[2].equals(volSeqData.get(0).getFromYear()))) {
				return true;
			} else
				return false;
		}
		return true;
	}
	
	
	private String firstNumericValue(String str) {
		StringBuffer num = new StringBuffer();

		for (int i = 0; i < str.length(); i++) {
			if (Character.isDigit(str.charAt(i)))
				num.append(str.charAt(i));
			else if (Character.isAlphabetic(str.charAt(i)))
				return num.toString();
			else
				return num.toString();
		}
		return num.toString();

	}
}
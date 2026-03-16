package com.upload.controller;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.net.SocketException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.beans.UserBean;
import com.ak.controllers.CommonController;
import com.ak.controllers.ModelInitializer;
import com.ak.modals.Balod;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.DaycareService;
import com.ak.services.DistrictService;
import com.ak.services.UserService;
import com.ak.services.VolumeSequenceService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;
import com.google.common.io.Files;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadUserDistrict;
import com.upload.modals.UploadUsers;
import com.upload.service.DataUploadUserService;

@Controller
public class DataEntryController {

	@Autowired
	ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;

	@Autowired  
	private VolumeSequenceService volumeSequenceService;
	@Autowired
	private UserService userService;

	@Autowired
	private Utils utils;
	@Autowired
	private Keys keys;
	@Autowired
	private CommonController commonController;
	@Autowired
	private DistrictService districtService;
	@Autowired
	private FileUtils FileUtils;
	@Autowired
	private DataUploadUserService dataUploadUserService;

	@Autowired
	private DaycareService daycareService;
	
	
	
	public static ArrayList<String> clientLoginInformation = new ArrayList<String>();


	@Autowired
	FileUtils fileUtils;

	@RequestMapping(value = "/dataEntryCSV", method = RequestMethod.GET)
	public String bulkUpload(ModelMap model, HttpServletRequest request) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getUpload() == false)
			return "error";
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		// create by ankush
		ArrayList<Map<String, String>> dataEntryDataForTable = dataUploadUserService.getDataEntryDataForTable(uId);

		model.addAttribute("dataEntryDataForTable", dataEntryDataForTable);

		List<DataEntry> unAssignDataForTable = dataUploadUserService.getUnAssignDataForTable(uId);
		model.addAttribute("unAssignDataForTable", unAssignDataForTable.size());

		return "dataEntryBulkUpload1";
	}

	@RequestMapping(value = "/dataEntryCSV", method = RequestMethod.POST, consumes = {
			MediaType.MULTIPART_FORM_DATA_VALUE })
	@ResponseBody
	public String bulkUpload1(HttpServletRequest request, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("district") String district, @RequestParam("totalRequest") Integer totalRequest,
			@RequestParam("currentRequest") Integer currentRequest, @RequestParam("fileName") String fileName,
			@RequestParam("currentPdf") MultipartFile pdfFile) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (currentRequest == 0) {
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			request.getSession(false).setAttribute("dataEntryError", byteArrayOutputStream);
		}
		try {
			String result = uploadCSVAndPfd(request, district, subDistrict, uId, fileName, pdfFile);
			if (result.equals("limitExtend")) {
				return result;
			}
		} catch (Exception e) {

			e.printStackTrace();
		}
		if (totalRequest - 1 != currentRequest) {

			return Integer.toString(currentRequest + 1);
		}

		System.out.println("return value");
		return "success";

	}

	/* For Upload Data Form Module - 22-11-2021 */
	private String uploadCSVAndPfd(HttpServletRequest request, String district, String subDistrict, String uId,
			String fileName, MultipartFile pdfFile) throws IOException {

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		final String fileId = fileName.substring(0, fileName.lastIndexOf("."));
		String fileLocation = utils.generateFileLocationForDataEntry(district, subDistrict);
		StringBuffer errors = new StringBuffer("");

		 if (!matchSubDistrictCode(fileId, subDistrict, district)) {
			errors.append("Pdf special code is not correct !\n");
			createErrFileForDataEntry(errors, request);
			return "unMatch";
		}
		
		//For Checking volume Entry in register before file will be assign
		String volumeNo = null;
		String matchWOrd = null;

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
			//Special Condition for Bharatpur(BHT) and Balrampur(BAL) case 
	            if(subDistrict.equalsIgnoreCase("Balrampur") || subDistrict.equalsIgnoreCase("Bharatpur")) 
	                matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{3})")[0];
	            else
	                matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{2})")[0];
	            volumeNo = fileId.split(matchWOrd)[0];
		} else {
			matchWOrd = fileId.substring(StartIndex, EndIndex + 1);
			volumeNo = fileId.split(matchWOrd)[0];
		}

		
		 
		 if(district.equals("Sarguja") && subDistrict.equals("Balrampur")) {
				//If SubDistrict is Balrampur
				String volume=volumeNo.split(volumeNo.substring(volumeNo.length()-4))[0];
				if (!commonService.isVolumnNumberExists(volume,district, subDistrict)) {
					errors.append("Balrampur Volume No is not exist for data Entry " + fileName + "\n");
					createErrFileForDataEntry(errors, request);
					return "";
				}
			}
		 else
			if (!commonService.isVolumnNumberExists(volumeNo,district, subDistrict)) {
				errors.append("Volume No is not exist for data Entry " + fileName + "\n");
				createErrFileForDataEntry(errors, request);
				return "";
			}
	

		if (dataUploadUserService.isFileExistForDataEntry(district, subDistrict, fileId)) {
			// data entry table
			errors.append("File is already upload for data Entry " + fileName + "\n");
			createErrFileForDataEntry(errors, request);
			return "";
		}
		if (commonService.isFileExists(district, subDistrict, fileId)) {
			// main database table
			errors.append("File is already upload in main DB " + fileName + "\n");
			createErrFileForDataEntry(errors, request);
			return "";
		}

		try {
			Files.write(pdfFile.getBytes(), new File(fileLocation + fileName));
			DataEntry dataEntry = new DataEntry();
			dataEntry.setDistricts(district);
			dataEntry.setSubDistrict(subDistrict);
			dataEntry.setFileId(fileId);
			dataEntry.setLocation(fileLocation);
			dataEntry.setUserId(uId);
			dataEntry.setAssignUser("-");
			dataUploadUserService.saveDataForDataEntry(dataEntry);

		} catch (Exception ex) {
			errors.append("Some error occurred uploading this file " + fileName);
			createErrFileForDataEntry(errors, request);
		}

		return "";
	}
	

	@RequestMapping(value = "/downloadDataEntryErrFile", method = RequestMethod.GET)
	public String downloadDataEntryErrFile(HttpServletRequest request, HttpServletResponse response) {
		ByteArrayOutputStream arrayOutputStream = (ByteArrayOutputStream) request.getSession()
				.getAttribute("dataEntryError");
		if (arrayOutputStream == null) {
			arrayOutputStream = new ByteArrayOutputStream();
		}
		try {
			if (arrayOutputStream.size() <= 0) {
				arrayOutputStream.write("Success".getBytes());
			}
			response.setContentType("text/text");
			response.setHeader("Content-Disposition", "attachment; filename=\"upload_status.txt");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	private void createErrFileForDataEntry(StringBuffer err, HttpServletRequest request) {
		try {
			ByteArrayOutputStream arrayOutputStream = (ByteArrayOutputStream) request.getSession(false)
					.getAttribute("dataEntryError");

			if (arrayOutputStream == null) {
				arrayOutputStream = new ByteArrayOutputStream();
			}

			arrayOutputStream.write(err.toString().getBytes());
		} catch (Exception e) {
			System.out.println("exception controle IO");
			e.printStackTrace();
		}

	}

	@RequestMapping(value = "/retrieveTFile", method = RequestMethod.GET)
	public String retrieveTFile(ModelMap model, HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		model.addAttribute("upfForm", new DataEntry());
		model.addAttribute("up1Form", new Balod());

		return "temp/retrieve";

	}

	@RequestMapping(value = "/retrieveTUFile", method = RequestMethod.GET)
	public String retrieveTUFile(ModelMap model, HttpServletRequest request) {

		String uId = modelInitializer.getIdUpload(request);
		if (uId == null)
			return "error";

		model.addAttribute("upfForm", new DataEntry());
		model.addAttribute("up1Form", new Balod());
		model.addAttribute("uploadDistrictUser", "1");
		model.addAttribute("userTest", "1");

		model.addAttribute("allDistricts", dataUploadUserService.getAllDistricts(uId));

		return "temp/retrieve";

	}

	@RequestMapping(value = "/uploadDataForm ", method = RequestMethod.POST)

	public @ResponseBody String uploadDataForm(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("BalodForm") Balod balod, RedirectAttributes flashAttributes) {

		try {
			response.setContentType("text/html; charset=UTF-8");
			request.setCharacterEncoding("UTF-8");
			response.setCharacterEncoding("UTF-8");

		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

		// update by ankush 01-12-2021 >> method return assignUser Id
		String assignUser = modelInitializer.getIdUpload(request);
		String userId = (String) request.getSession(false).getAttribute("userIdForDataEntry");
		if (userId == null) {
			flashAttributes.addFlashAttribute("msg", "User id not found ! Login again");
		}

		/* update by ankush for change file ID 01-12-2021 */

		String[] ids = balod.getFileId().split(",");
		/* if(ids[0].equals(ids[1])) */
		balod.setFileId(ids[1]);// set new file name

		String oldFileName = ids[0];

		/*
		 * 
		 * //>>>>return null >>> String uId = modelInitializer.getId(request);
		 */

		String subDistrict = "";
		if (balod.getSubDistrict().contains("("))
			subDistrict = balod.getSubDistrict().substring(0, balod.getSubDistrict().lastIndexOf("("));
		else
			subDistrict = balod.getSubDistrict();
		balod.setSubDistrict(subDistrict);

		String TempLocation = dataUploadUserService.getTempLocation(oldFileName, "DataEntry");
		File Tfile = new File(TempLocation + oldFileName + ".pdf");

		if (TempLocation == null && !Tfile.exists()) {
			flashAttributes.addFlashAttribute("msg", "Pdf for fileId does not exit!");

			return "pdfMismatch";

		}
		if (!(balod.getFileId().contains(balod.getVolumeNo()) && balod.getFileId().contains(balod.getDocumentNo()))) {
			return "volDoc";
		}

		if (!matchSubDistrictCode(balod.getFileId(), subDistrict, balod.getDistrict())) {
			return "unMatch";
		}

		/* balod = commonController.isBlack(balod); */

		if (balod.getDateOfRegistration() != null)
			if (balod.getDateOfRegistration().contains("-"))
				balod.setDateOfRegistration(String.join("-", balod.getDateOfRegistration().split("-")[2],
						balod.getDateOfRegistration().split("-")[1], balod.getDateOfRegistration().split("-")[0]));


		if (balod.getFileId().equals("")) {
			flashAttributes.addFlashAttribute("msg", "File Id is mandatory!");
			return "fileId";
		} else {
			if (!commonService.isVolumnNumberExists(balod.getVolumeNo(), balod.getDistrict(), subDistrict)) {
				flashAttributes.addFlashAttribute("msg",
						"\tNo Entry for Volume No.:" + balod.getVolumeNo() + " in District.:" + balod.getDistrict()
								+ " in DB, First Fill in Register(Log) Forms then Upload.\n");

				if ("Headquarters / Head Office".equals(commonService.getOfficeLevelByUserId(userId))
						|| "Super Administrator".equals(commonService.getUserTypeByUserId(userId)))
					// model.addAttribute("subDistrict",
					// commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
					flashAttributes.addFlashAttribute("subDistrict",
							commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
				else
					model.addAttribute("subDistrict", commonService.getHelpWithUserId("getSubDistrict", "subDistrict",
							balod.getDistrict(), userId));

				return "volumeNo";
			} else {

				balod.setUploadedBy(userId);
				boolean b = commonController.checkHindiMetaData(balod);
				if (b == true) {
					if (!commonService.insertOrUpdateRecordData(subDistrict, balod, false,
							TempLocation + oldFileName)) {
						flashAttributes.addFlashAttribute("msg", "Duplicate Entry!");
						if ("Headquarters / Head Office".equals(commonService.getOfficeLevelByUserId(userId))
								|| "Super Administrator".equals(commonService.getUserTypeByUserId(userId)))
							// model.addAttribute("subDistrict",
							// commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
							flashAttributes.addFlashAttribute("subDistrict",
									commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
						else
							model.addAttribute("subDistrict", commonService.getHelpWithUserId("getSubDistrict",
									"subDistrict", balod.getDistrict(), userId));
						return "duplicate";
					} else {
						dataUploadUserService.insertUploadLogs(
								assignUser, "Uploaded Record with DataEntry of District: " + balod.getDistrict()
										+ ", SubDistrict:" + subDistrict + " with fileId " + balod.getFileId() + ".",
								"", "", request);

						flashAttributes.addFlashAttribute("msg", "Record is uploaded successfully.");

						// Save records For Upload track
						DocumentUploaded documentUploaded = new DocumentUploaded();
						documentUploaded.setDistrict(balod.getDistrict());
						documentUploaded.setSubDistrict(subDistrict);
						documentUploaded.setUserId(userId);
						documentUploaded.setUploadedDate(Utils.getDate());
						documentUploaded.setUploadedTime(Utils.getTime());
						documentUploaded.setNoOfFiles(1);
						districtService.insertOrUpdateDocumentUploadedRecord(documentUploaded);

						if ("Headquarters / Head Office".equals(commonService.getOfficeLevelByUserId(userId))
								|| "Super Administrator".equals(commonService.getUserTypeByUserId(userId)))
							// model.addAttribute("subDistrict",
							// commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
							flashAttributes.addFlashAttribute("subDistrict",
									commonService.getAllSubDistrictByDistrict(balod.getDistrict()));
						else
							model.addAttribute("subDistrict", commonService.getHelpWithUserId("getSubDistrict",
									"subDistrict", balod.getDistrict(), userId));
						districtService.deleteDataEntryByFileId(oldFileName, balod.getDistrict(),
								balod.getSubDistrict());
						commonService.insertLogs(userId,
								"Uploaded Record with DataEntry of District: " + balod.getDistrict()
										+ ", SubDistrict:  " + balod.getSubDistrict() + " with fileId "
										+ balod.getFileId() + ".",
								request);

						return "Success";
					}
				} else
					flashAttributes.addFlashAttribute("msg", "Your Hindi Data contains English Character!");
				return "HindiConEng";

			}
		}

	}

	@RequestMapping(value = "/viewFile2", method = RequestMethod.GET)
	public String viewFile2(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("department") String department, @RequestParam("sno") String sno,
			@RequestParam("fileId") String fileId, ModelMap model) throws IOException {

		String uId = modelInitializer.getId(request);
		String uId2 = modelInitializer.getIdUpload(request);
		if (uId == null && uId2 == null)
			return "error";

		if (uId != null) {
			model = modelInitializer.initializeModel(model, request);
		}
		if (uId2 != null) {
			model = modelInitializer.initializeModelUpload(model, request);
		}

		HttpSession session = request.getSession(false);
		session.setAttribute("fileId", fileId);

		String officeLevel = commonService.getOfficeLevelByUserId(uId);
		if (uId != null) {
			if (officeLevel.equals("Headquarters / Head Office"))
				model.addAttribute("allDistricts", commonService.getAllDistricts());
			else if (officeLevel.equals("District Registrar Office")) {
				model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
			} else if (officeLevel.equals("Deputy Registrar Office")) {
				model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
			}
		} else if (uId2 != null) {
			model.addAttribute("allDistricts", dataUploadUserService.getAllDistricts(uId2));
			model.addAttribute("userTest", "1");
		}

		/* <!-- 24-11-20201 update preeti --> */
		String count = null;
		String webLocation = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		/* <!-- 24-11-20201 update preeti --> */

		if (department.equals("DataEntry")) {
			String location = this.dataUploadUserService.getTempLocation(fileId, "");
			count = fileUtils.viewFile(fileId + ".pdf", webLocation, location, modelInitializer.getId(request) + ",v",
					false);
		}

		session.setAttribute("count", count);

		model.addAttribute("fileId", fileId);

		response.getWriter().write(fileId + "<@>" + count);
		return null;
	}

	public boolean matchSubDistrictCode(String fileId1, String subDistrict, String district) {

		String fileId;
		if(fileId1.contains(" "))
			fileId=fileId1.split(" ")[0];
		else
			fileId=fileId1;
			
		int StartIndex = 0;
		int EndIndex = 0;

		String matchWOrd = null;

		int i = 0;
		String str = fileId;
		char[] ch = str.toCharArray();
		for (char c : ch) {
			int temp = (int) c;

			if ((temp <= 90 & temp >= 65))
				if (StartIndex == 0) {
					StartIndex = i;
				} else {

					EndIndex = i;
				}
			++i;
		}
		if (fileId.substring(StartIndex, EndIndex + 1).length() > 2) {
			//Special Condition for Bharatpur(BHT) and Balrampur(BAL) case 
            if(subDistrict.equalsIgnoreCase("Balrampur") || subDistrict.equalsIgnoreCase("Bharatpur")) 
                matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{3})")[0];
            else
                matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{2})")[0];
		} else {
			matchWOrd = fileId.substring(StartIndex, EndIndex + 1);
		}

		if (subDistrict.equalsIgnoreCase("RAIPUR_SR1-SR2-SR3-SR4")) {
			if (matchWOrd.contains("RA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Tilda")) {
			if (matchWOrd.equals("TI")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Abhanpur")) {
			if (matchWOrd.equals("AB")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Arang")) {
			if (matchWOrd.equals("AR")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Balodabazar")) {
			if (matchWOrd.equals("BB")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Kasdol")) {
			if (matchWOrd.equals("KA")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Bilaigarh")) {
			if (matchWOrd.equals("BI")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Simga")) {
			if (matchWOrd.equals("SG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bhatapara")) {
			if (matchWOrd.equals("BH")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Mahasamund")) {
			if (matchWOrd.equals("MA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Saraipali")) {
			if (matchWOrd.equals("SA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bilaspur_Sr1-Sr2-Sr3")) {
			if (matchWOrd.contains("BP")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Kota")) {
			if (matchWOrd.equals("KO")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Marwahi")) {
			if (matchWOrd.equals("MR")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Masturi")) {
			if (matchWOrd.equals("MS")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Mungeli")) {
			if (matchWOrd.equals("MU")) {
				return true;
			}
		} else if (subDistrict.equalsIgnoreCase("Lormi")) {
			if (matchWOrd.equals("LO")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Patharia") || subDistrict.equalsIgnoreCase("PATHRIYA")) {
			if (matchWOrd.equals("PA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Durg")) {
			if (matchWOrd.contains("DU")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dhamdha")) {
			if (matchWOrd.equals("DH")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Patan")) {
			if (matchWOrd.equals("PT")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Balod")) {
			if (matchWOrd.equals("BA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dondilohara")) {
			if (matchWOrd.equals("DO")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dallirajhara")) {
			if (matchWOrd.equals("DA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Gurur")) {
			if (matchWOrd.equals("GU")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Rajnandgaon")) {
			if (matchWOrd.equals("RG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Khairagarh")) {
			if (matchWOrd.equals("KH")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Mohla")) {

			if (matchWOrd.equals("MO")) {
				return true;
			}
		} else if (subDistrict.equalsIgnoreCase("Dangargaon") || subDistrict.equalsIgnoreCase("DONGARGAON")) {

			if (matchWOrd.equals("DN")) {
				return true;
			}
		} else if (subDistrict.equalsIgnoreCase("Dongargarh")) {
			if (matchWOrd.equals("DG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Chhuikhadan")) {
			if (matchWOrd.equals("CH")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Chhuriya")) {
			if (matchWOrd.equals("CR")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Chouki")) {
			if (matchWOrd.equals("CU")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kawardha")) {
			if (matchWOrd.equals("KW")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pandaria") || subDistrict.equalsIgnoreCase("PANDARIYA")) {
			if (matchWOrd.equals("PN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Raigarh")) {
			if (matchWOrd.equals("RI")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dharamjaigarh")) {
			if (matchWOrd.equals("DJ")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Kharsia")) {
			if (matchWOrd.equals("KS")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Jashpur")) {
			if (matchWOrd.equals("JA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bageecha")) {
			if (matchWOrd.equals("BG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kunkuri")) {
			if (matchWOrd.equals("KU")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pathalgaon") || subDistrict.equalsIgnoreCase("PATTHALGAON")) {
			if (matchWOrd.equals("PG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Ambikapur") || subDistrict.equalsIgnoreCase("Ambikar")) {
			if (matchWOrd.equals("AM")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Surajpur")) {
			if (matchWOrd.equals("SU")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pratappur")) {
			if (matchWOrd.equals("PR")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Balrampur")) {
			if (matchWOrd.equals("BAL")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Sitapur")) {
			if (matchWOrd.equals("SI")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kusmi")) {
			if (matchWOrd.equals("KM")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Ramanujganj")) {
			if (matchWOrd.equals("RM")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Manendragarh") || subDistrict.equalsIgnoreCase("Manedragarh")) {
			if (matchWOrd.equals("MN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Baikunthpur")) {
			if (matchWOrd.equals("BK")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bharatpur")) {
			if (matchWOrd.equals("BHT")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Malkharoda") || subDistrict.equalsIgnoreCase("MALKHAROUDA")) {
			if (matchWOrd.equals("ML")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Palmgarh") || subDistrict.equalsIgnoreCase("PAMGARH")) {
			if (matchWOrd.equals("PM")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Sakti")) {
			if (matchWOrd.equals("SK")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dabhara") || subDistrict.equalsIgnoreCase("DABHRA")) {
			if (matchWOrd.equals("DB")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Champa")) {
			if (matchWOrd.equals("CA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Janjgir")) {
			if (matchWOrd.equals("JN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Jajaipur")) {
			if (matchWOrd.equals("JI")) {
				return true;
			}

		} else if (district.equalsIgnoreCase("JANJGIRCHAMPA") && subDistrict.equalsIgnoreCase("Nawagarh")) {
			if (matchWOrd.equals("NA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Akaltara")) {
			if (matchWOrd.equals("AK")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Jagdalpur")) {
			if (matchWOrd.equals("JG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kondagaon")) {
			if (matchWOrd.equals("KN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kanker")) {
			if (matchWOrd.equals("KK")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bhanupratapur")) {
			if (matchWOrd.equals("BN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pankhajur")) {
			if (matchWOrd.equals("PK")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Antagarh")) {
			if (matchWOrd.equals("AN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Narayanpur")) {
			if (matchWOrd.equals("NR")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dantewada")) {
			if (matchWOrd.equals("DW")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bijapur")) {
			if (matchWOrd.equals("BJ")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Sukma")) {
			if (matchWOrd.equals("SM")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("konta")) {
			if (matchWOrd.equals("KT")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Korba")) {
			if (matchWOrd.equals("KR")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pali")) {
			if (matchWOrd.equals("PL")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Hardibazar")) {
			if (matchWOrd.equals("HA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Katghora")) {
			if (matchWOrd.equals("KG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dhamtari")) {
			if (matchWOrd.equals("DT")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kurud")) {
			if (matchWOrd.equals("KD")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Nagri")) {
			if (matchWOrd.equals("NG")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Gariyaband")) {
			if (matchWOrd.equals("GA")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Devbhog")) {
			if (matchWOrd.equals("DE")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Rajim")) {
			if (matchWOrd.equals("RJ")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bilha")) {
			if (matchWOrd.equals("BL")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pendraroad")) {
			if (matchWOrd.equals("PE")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Takhatpur")) {
			if (matchWOrd.equals("TA")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Gundardehi")) {
			if (matchWOrd.equals("GN")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bemetara")) {
			if (matchWOrd.equals("BE")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Berla")) {
			if (matchWOrd.equals("BR")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Saja")) {
			if (matchWOrd.equals("SJ")) {
				return true;
			}

		} else if (district.equalsIgnoreCase("BEMETARA") && subDistrict.equalsIgnoreCase("Nawagarh")) {
			if (matchWOrd.equals("NW")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Dharmjaigarh")) {
			if (matchWOrd.equals("DJ")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Gharghora")) {
			if (matchWOrd.equals("GH")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Kharsiya")) {
			if (matchWOrd.equals("KS")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Saranggarh")) {
			if (matchWOrd.equals("SR")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Keshkal")) {
			if (matchWOrd.equals("KE")) {
				return true;
			}

		}

		else if (subDistrict.equalsIgnoreCase("Palari")) {
			if (matchWOrd.equals("PI")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Basna")) {
			if (matchWOrd.equals("BS")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Pithora")) {
			if (matchWOrd.equals("PH")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Gandi")) {
			if (matchWOrd.equals("GD")) {
				return true;
			}

		} else if (subDistrict.equalsIgnoreCase("Bodla")) {
			if (matchWOrd.equals("BO")) {
				return true;
			}

		}

		return false;
	}

	@RequestMapping(value = "/retrieveN", method = RequestMethod.GET)
	public String retrieveN(ModelMap model, HttpServletRequest request, @ModelAttribute("upfForm") DataEntry data,@RequestParam("fileId") String fileid) {
		String uId = modelInitializer.getId(request);
		String uId2 = modelInitializer.getIdUpload(request);
		if (uId == null && uId2 == null)
			return "error";
		Users user = null;
		if (uId != null) {
			model = modelInitializer.initializeModel(model, request);
			user = userService.getUserDetails(uId);
			// Get Authority
			model = commonController.getAuthority(model, user);
		}
		if (uId2 != null) {
			model = modelInitializer.initializeModelUpload(model, request);
		}

		List<DataEntry> dataRecords = new ArrayList<DataEntry>();

		if (uId != null) {
			dataRecords = dataUploadUserService.retrieveDataRecords(utils.generateParams(data), uId);
			String officeLevelByUserId = commonService.getOfficeLevelByUserId(uId);
			if (officeLevelByUserId.equals("Headquarters / Head Office"))
				model.addAttribute("allDistricts", commonService.getAllDistricts());
			else if (officeLevelByUserId.equals("District Registrar Office")) {
				model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
			} else if (officeLevelByUserId.equals("Deputy Registrar Office")) {
				model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
			}

			if ((user.getUserType().equals("User") && uId.contains("UploadUser")
					&& user.getOfficeLevel().equals("District Registrar Office"))
					|| (uId.equals("root") && user.getOfficeLevel().equals("Headquarters / Head Office"))) {
				model.addAttribute("uploadModule", "1");
				model.addAttribute("uploadDistrictAdmin", "1");
			}

		} else if (uId2 != null) {
			dataRecords = daycareService.retrieveDataRecordsByUID(data, uId2);

			model.addAttribute("allDistricts", dataUploadUserService.getAllDistricts(uId2));
			model.addAttribute("userTest", "1");
			model.addAttribute("uploadDistrictUser", "1");
		}
		
		
		if (!(fileid == null || fileid.equals("")))
			dataRecords = dataUploadUserService.getDataByFileId(fileid);

		if (dataRecords.isEmpty()) {
			model.addAttribute("msg", " No Record  Found!");
		} else {

			// update by ankush one line for dataEntryUpload form
			request.getSession(false).setAttribute("userIdForDataEntry", dataRecords.get(0).getUserId());
			// update by ankush 01-12-2021
			// dataUploadUserService.removeDuplicateAndDeleteFromDB(records);
			if (uId2 != null) {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
				Collections.sort(dataRecords, (s1, s2) -> LocalDate.parse(s1.getDeleteDate(), formatter)
						.compareTo(LocalDate.parse(s2.getDeleteDate(), formatter)));
			}
			model.addAttribute("records", dataRecords);
		}

		model.addAttribute("up1Form", new Balod());

		model.addAttribute("fileId", data.getFileId());

		return "temp/retrieve";
	}

	/*
	 * Author :- kamal Api note:- this method is used for deleting Duplicate entry
	 * form data entry by matching in main table Date:-06/12/2021
	 */
	@RequestMapping(value = "/DeleteUploadFile", method = RequestMethod.GET)
	public String DeleteUploadFile(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			@RequestParam("sno") String sno, RedirectAttributes flashAttributes) {

		String uId = modelInitializer.getId(request);
		String District = null;
		String location;
		location = dataUploadUserService.getLocation(Integer.parseInt(sno));
		File fileLocation = new File(location + userId + ".pdf");

		if (uId.equals("root")) {
			List<DataEntry> DataEntry = dataUploadUserService.getDistrictByFileId(userId);
			for (DataEntry d : DataEntry) {
				District = d.getDistricts();

			}

			boolean checkFileExistInMainTable = dataUploadUserService.checkFileExistInMainTable(District, userId);

			if (checkFileExistInMainTable) {
				if (fileLocation.exists()) {
					fileLocation.delete();
					dataUploadUserService.deleteFile(sno);
					flashAttributes.addFlashAttribute("msg", "Data Deleted Successfully ");
				} else {
					dataUploadUserService.deleteFile(sno);

					flashAttributes.addFlashAttribute("msg", "Data Deleted Successfully & File Not Found in Location");
				}
			} else
				flashAttributes.addFlashAttribute("msg", "Data doesn't exist in main table");

		}
		return "redirect:/retrieveTFile";
	}

	/*
	 * Author :- kamal Api note:- this method is used for deleting files form data
	 * Entry table Date :- 06/12/2021
	 */

	@RequestMapping(value = "/DeleteFile", method = RequestMethod.GET)
	public String DeleteFile(ModelMap model, HttpServletRequest request, @RequestParam("sno") String sno,
			@RequestParam("userId") String fileId, RedirectAttributes flashAttributes) {
		String location;
		location = dataUploadUserService.getLocation(Integer.parseInt(sno));
		File fileLocation = new File(location + fileId + ".pdf");
		if (fileLocation.exists()) {
			fileLocation.delete();
			dataUploadUserService.deleteFile(sno);
			flashAttributes.addFlashAttribute("msg", "Data Deleted Successfully ");
		} else {
			dataUploadUserService.deleteFile(sno);
			flashAttributes.addFlashAttribute("msg", "Data Deleted Successfully and File Not Found in Location");
		}

		return "redirect:/retrieveTFile";
	}

	@RequestMapping(value = "/DataEntryCsvTemplate", method = RequestMethod.GET)
	public String DataEntryCsvTemplate(HttpServletResponse response) {
		String[] header = utils.getDataEntryHeader();
		HSSFWorkbook workbook = new HSSFWorkbook();

		HSSFSheet sheet = workbook.createSheet();
		HSSFRow row = sheet.createRow(0);
		int cellNum = 0;
		for (String head : header) {
			row.createCell(cellNum).setCellValue(head);
			cellNum++;
		}

		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			workbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=\"template.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			workbook.close();
		} catch (IOException e) {

			e.printStackTrace();
		}

		return null;
	}

	String translte(String text, String from, String to) {
		String googleKey = keys.getGoogleKey();
		StringBuilder result = new StringBuilder();
		try {
			String encodedText = URLEncoder.encode(text, "UTF-8");
			String urlStr = "https://www.googleapis.com/language/translate/v2?key=" + googleKey + "&q=" + encodedText
					+ "&target=" + to + "&source=" + from;

			URL url = new URL(urlStr);

			HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
			InputStream stream;
			if (conn.getResponseCode() == 200) // success
			{
				stream = conn.getInputStream();
			} else
				stream = conn.getErrorStream();

			BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
			String line;
			while ((line = reader.readLine()) != null) {
				result.append(line);
			}

			JsonParser parser = new JsonParser();

			JsonElement element = parser.parse(result.toString());

			if (element.isJsonObject()) {
				JsonObject obj = element.getAsJsonObject();
				if (obj.get("error") == null) {
					String translatedText = obj.get("data").getAsJsonObject().get("translations").getAsJsonArray()
							.get(0).getAsJsonObject().get("translatedText").getAsString();
					return translatedText;

				}
			}

			if (conn.getResponseCode() != 200) {
				System.err.println(result);
			}

		} catch (IOException | JsonSyntaxException ex) {
			System.err.println(ex.getMessage());
		}

		return null;
	}

	@RequestMapping(value = "/getEng", method = RequestMethod.GET)
	public String getEng(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("engWord") String engWord) throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		PrintWriter out = response.getWriter();
		String helpBox = translte(engWord, "en", "hi");
		out.println(helpBox);
		return null;
	}

//For Upload Data Form Module - 22-11-2021
	@RequestMapping(value = "/addUploadUser", method = RequestMethod.GET)
	public String addUploadUser(ModelMap model, HttpServletRequest request)
			throws UnknownHostException, SocketException {
		String uId = modelInitializer.getId(request);
		if (model == null || uId == null)
			return "error";
		model.addAttribute("uploadUserForm", new UploadUsers());

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		ArrayList<String> allDistricts = commonService.getAllDistricts(uId);
		Object[] array = allDistricts.toArray();
		// String user1 = (String)request.getSession(false).getAttribute("user");
		// System.out.println(user1);
		String userId = userDetails.getUserId();

		if (array.length == 1) {
			String data = (String) array[0];
			model.addAttribute("allUploadUser", dataUploadUserService.getUplodUserDistrict(data, userId));
		} else
			model.addAttribute("allUploadUser", dataUploadUserService.getALLUploadUser());
		/*
		 * if(!userDetails.getUserId().equals("root")) { ArrayList<String> allDistricts
		 * = commonService.getAllDistricts(uId); String district=allDistricts.get(0);
		 * model.addAttribute("allUploadUser",commonService.getUplodUserDistrict(
		 * district));
		 * 
		 * } else
		 */

		return "temp/addUploadUser";
	}

	@RequestMapping(value = "/disableUser", method = RequestMethod.GET)
	public String uploadUserDisable(ModelMap model, HttpServletRequest request, @ModelAttribute("userId") String user,
			RedirectAttributes flashAttributes) {

		// request.getSession(false).setAttribute(user, user);
		int uploadUserDiable = dataUploadUserService.getUploadUserDiable(user);

		if (uploadUserDiable >= 0) {

			flashAttributes.addFlashAttribute("msg", "User Deleted Successfully");
		}
		// System.out.println(user);
		return "redirect:/addUploadUser";
	}

	@RequestMapping(value = "/dataEntryDataTrack", method = RequestMethod.GET)
	public String dataEntryDataTrack(ModelMap model, HttpServletRequest request,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("assignUser") String assignUser) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		request.getSession().setAttribute("subDistrict", subDistrict);
		request.getSession().setAttribute("district", district);

		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadModule", "1");
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		// create by ankush
		List<DataEntry> dataEntryDataAssignUser = dataUploadUserService.getDataEntryDatAssignUser(district, subDistrict,
				assignUser);
		request.getSession().setAttribute("dataEntryDataAssignUser", dataEntryDataAssignUser);
		model.addAttribute("dataEntryDataAssignUser", dataEntryDataAssignUser);

		return "dataEntryDataTrack";
	}

	@RequestMapping(value = "/assignUserReport", method = RequestMethod.GET)
	public String assignUserReport(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("assignUser") String assignUser) {

		String district = (String) request.getSession().getAttribute("district");

		String subDistrict = (String) request.getSession().getAttribute("subDistrict");

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		FileUtils.generateDataEntryReport(
				(ArrayList<DataEntry>) request.getSession(false).getAttribute("dataEntryDataAssignUser"), location,
				request, response, district, subDistrict);

		//13 -> Generated Report for assignUser
		commonService.insertLogs(uId, "13", request);
		return null;
	}

	@RequestMapping(value = "/unAssignPdf", method = RequestMethod.GET)
	public String unassignPdf(ModelMap model, HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		model.addAttribute("uploadDistrictAdmin", "1");

		return "unAssign";

	}

	@RequestMapping(value = "/unAssignPdf", method = RequestMethod.POST)
	public String getUnassignPdfData(ModelMap model, HttpServletRequest request,
			@ModelAttribute("district") String district, @ModelAttribute("subDistrict") String subDistrict) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}
		model.addAttribute("userList",
				dataUploadUserService.getAllUploadedUserBySubDistrictsFromDataEntry(subDistrict));
		model.addAttribute("uploadDistrictAdmin", "1");
		List<DataEntry> unAssignDataForTable = dataUploadUserService.getUnAssignDataForTableBySubDistrict(uId,
				subDistrict);
		model.addAttribute("unAssignList", unAssignDataForTable);

		return "unAssign";

	}

	@RequestMapping(value = "/assignData", method = RequestMethod.POST)
	public String assignData(ModelMap model, HttpServletRequest request, @ModelAttribute("district1") String district,
			@ModelAttribute("subDistrict1") String subDistrict) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("assignWorkbook");

		workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet("UTF-8");
		HSSFRow row = sheet.createRow(0);
		HSSFCell cell = row.createCell(0);
		cell.setCellValue("File Id");
		cell = row.createCell(1);
		cell.setCellValue("Assign User");
		request.getSession().setAttribute("workbook", workbook);
		// User List From JSP to assign File By Checkbox
		String[] userList = request.getParameterValues("userList");

		List<DataEntry> unAssignDataForTable;
		for (String userId : userList) {
			unAssignDataForTable = dataUploadUserService.getUnAssignDataForTableBySubDistrict(uId, subDistrict);
			sheet = assignPdfPerAssignUser(userId, uId, district, subDistrict, unAssignDataForTable, request, sheet);

		}

		request.getSession().setAttribute("assignWorkbook", workbook);
		model.addAttribute("userList",
				dataUploadUserService.getAllUploadedUserBySubDistrictsFromDataEntry(subDistrict));
		model.addAttribute("uploadDistrictAdmin", "1");
		model.addAttribute("status", "1");

		model.addAttribute("unAssignList",
				dataUploadUserService.getUnAssignDataForTableBySubDistrict(uId, subDistrict));

		return "unAssign";

	}

	private HSSFSheet assignPdfPerAssignUser(String assignUserId, String uId, String district, String subDistrict,
			List<DataEntry> unAssignData, HttpServletRequest request, HSSFSheet sheet) {

		BigInteger noOfAssignPDF = dataUploadUserService.checkAssignUserFileRemaining(assignUserId, district,
				subDistrict, uId);
		int j = 1;
		for (int i = 0; i < 150; i++) {
			if (i < unAssignData.size()) {
				HSSFRow row = sheet.createRow(j);
				HSSFCell cell = row.createCell(0);
				if (BigInteger.valueOf(150).compareTo(noOfAssignPDF) > 0) {

					String fileId = unAssignData.get(i).getFileId();
					boolean flag = dataUploadUserService.assignFile(fileId, assignUserId, subDistrict, uId);

					cell.setCellValue(fileId);
					cell = row.createCell(1);

					if (flag) {
						cell.setCellValue(assignUserId);
						dataUploadUserService.insertUploadLogs(uId,
								"fileId " + fileId + " Uploaded for DataEntry  with district " + district
										+ " subDistrict " + subDistrict + " with assignuser " + assignUserId,
								assignUserId, fileId, request);
					} else {
						cell.setCellValue("Something Wrong in FileId:" + fileId);
					}
					j++;
					noOfAssignPDF = noOfAssignPDF.add(BigInteger.ONE);
				} else {
					cell.setCellValue("150 Files Complete");
					cell = row.createCell(1);
					cell.setCellValue(assignUserId);
				}
			}
		}

		return sheet;
	}

	@RequestMapping(value = "/downloadExcelAssignFileStatus", method = RequestMethod.GET)
	public String downloadStatusExcel(HttpServletRequest request, HttpServletResponse response) {
		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("assignWorkbook");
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
		// request.getSession(false).removeAttribute("workbook");
		return null;
	}

	@RequestMapping(value = "/unassignPdfReport", method = RequestMethod.POST)
	public String unassignPdfReport(HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		List<DataEntry> unAssignDataForTable = dataUploadUserService.getUnAssignDataForTable(uId);

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		FileUtils.generateUnAssignPDFReport(unAssignDataForTable, location, response, "", "");

		commonService.insertLogs(uId, "Generated Report", request);
		return null;
	}

	// Assign Data By Self --> Assign User
	@RequestMapping(value = "/assignDataBySelf", method = RequestMethod.GET)
	public String assignDataBySelf(HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getIdUpload(request);
		if (uId == null)
			return "error";

		UploadUsers user = dataUploadUserService.getUploadUserDetailsByUserID(uId);

		BigInteger assignDataBySelf = dataUploadUserService.assignDataBySelf(user);

		dataUploadUserService.insertUploadLogs(uId,
				assignDataBySelf + " Self Assign for DataEntry  with district " + user.getDistrict().get(0)
						+ " subDistrict "
						+ user.getSubDistrict().get(0).substring(0, user.getSubDistrict().get(0).lastIndexOf("("))
						+ " with assignuser " + user.getUserId(),
				user.getUserId(), "", request);
		return "redirect:/retrieveTUFile";
	}

	// Fires at every 2 min
	// @Scheduled(fixedRate = 1000 * 60 * 2)
	// Fires at 1 AM every day:
	@Scheduled(cron = "0 0 1 * * ?")
	// @Scheduled(cron = "* * * * * ?")
	public void deleteDataAfterTimeOver() {
		
		DataEntryController.clientLoginInformation.clear();
		List<DataEntry> allData = dataUploadUserService.getAllDataFromDataEntry();

		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		for (DataEntry dEntry : allData) {

			Date fileDeleteDate = null;
			Date todayDate = null;
			if (!dEntry.getDeleteDate().equals("-")) {
				try {
					fileDeleteDate = dateFormat.parse(dEntry.getDeleteDate());
					todayDate = dateFormat.parse(dateFormat.format(new Date()));
				} catch (ParseException e) {

					e.printStackTrace();
				}

				if (fileDeleteDate != null && todayDate != null) {
					if (todayDate.equals(fileDeleteDate) || fileDeleteDate.before(todayDate)) {
						// Not delete, now update AssignUser name to empty...
						dataUploadUserService.deleteDataAfterTimeOver(dEntry);

						File file = new File(dEntry.getLocation() + dEntry.getFileId() + ".pdf");
						if (file != null && file.exists()) {
							dataUploadUserService.insertUploadLogsForDeleteFile(dEntry);
						}

					}

				}
			}
		}

	}

	@SuppressWarnings("null")
	@RequestMapping(value = "closeUpdateForm2", method = RequestMethod.GET)
	@ResponseBody
	public String closeUpdateForm2(HttpServletRequest request, @RequestParam("fileId") String fileId,
			@RequestParam("count") String count) {
		// Delete Split PDF
		String webLocation = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		File file = new File(webLocation + fileId + ".pdf");
		if (file.exists()) {
			file.delete();
		}
		String[] count1 = new String[2];
		if (count.contains("\r\n")) {
			count1 = count.split("\r\n");
		} else {
			count1[0] = count;
		}

		if (count1[0] != null || count1[0] != "") {
			for (int i = 1; i <= Integer.parseInt(count1[0]); i++) {
				File file1 = new File(webLocation + fileId + "@" + i + ".pdf");
				if (file1.exists()) {
					file1.delete();
				}
			}
		}

		return "";
	}

	@RequestMapping(value = "/unAssign", method = RequestMethod.GET)
	@ResponseBody
	public String unAssign(ModelMap model, HttpServletRequest request, @RequestParam("sno") String[] sno) {

		if (sno != null && sno.length > 0) {
			dataUploadUserService.unAssignFile(sno);
			return "success";
		}

		return "NA";
	}

	@RequestMapping(value = "/generateunAssignListReport", method = RequestMethod.POST)
	public String generateunAssignListReport(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		List<DataEntry> list = dataUploadUserService.getUnAssignDataForTableBySubDistrict(uId, subDistrict);

		if (list != null) {

			fileUtils.generateUnassignPdf(list, location, district, subDistrict, response);
		}
		return null;
	}

	/*
	 * kamal Date:-03-02-2022 Api Note:-This method is used to show user work Report
	 * page in data entry module
	 */
	@RequestMapping(value = "userWorkReport", method = RequestMethod.GET)
	public String userWorkReport(ModelMap model, HttpServletRequest request) {

		// Getting User Id from user Bean
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();

		if (uId == null)
			return "error";

		// Giving only view authority to upload user,and root
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		model = modelInitializer.initializeModel(model, request);
		return "userWorkReport";
	}

	/*
	 * kamal Date:-03-02-2022 Api Note:-This method is used to get user work data
	 * according to district , subDistrict and user id in data entry module
	 */
	@RequestMapping(value = "/userWorkReport", method = RequestMethod.POST)
	public String userWorkReportPost(ModelMap model, HttpServletRequest request,
			@RequestParam(value = "subDistrict") String subDistrict, @RequestParam(value = "district") String district,
			@RequestParam(value = "userId") String userId,
			/* @RequestParam(value = "date") String date */RedirectAttributes redirectAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		List<Map<String, String>> userWorkReport = new ArrayList<Map<String, String>>();

		model = modelInitializer.initializeModel(model, request);
		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		// getting assign user work report data form upload logs table by passing
		// district , subDistrict and userId
		userWorkReport = dataUploadUserService.getUserWorkReport(district, subDistrict, userId);
		/*
		 * if(date.equals("")) { userWorkReport =
		 * commonService.getUserWorkReport(district,subDistrict,userId); } else {
		 * userWorkReport=commonService.getUserWorkReportWithDate(district,subDistrict,
		 * date); }
		 */

		if (userWorkReport == null || userWorkReport.isEmpty()) {
			model.addAttribute("msg", "No record found");
			model.addAttribute("uploadDistrictAdmin", "1");
			return "userWorkReport";
		}

		request.getSession(false).setAttribute("userWorkReportData", userWorkReport);
		model.addAttribute("allData", userWorkReport);
		model.addAttribute("uploadDistrictAdmin", "1");
		return "userWorkReport";
	}

	/*
	 * kamal Date:-03-02-2022 Api Note:-This method is used to Generate Report of
	 * Assign user work in data entry module
	 * 
	 */
	@RequestMapping(value = "/generateDataEntryWorkReport", method = RequestMethod.GET)
	public String generateDataEntryWorkReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response) {
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		List<Map<String, String>> userWorkReport = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("userWorkReportData");
		if (userWorkReport == null || userWorkReport.isEmpty()) {
			model.addAttribute("msg", "No Data Found");
			return "assignUserWorkReport";
		} else
			FileUtils.generateDataEntryWorkReport(userWorkReport, location, response);
		return null;
	}

	/*
	 * kamal Date:-03-02-2022 Api Note:-This method is used show Assign user work
	 * Report page and also fetch work report data form upload district user table
	 */
	@RequestMapping(value = "assignUserWorkReport", method = RequestMethod.GET)
	public String assignUserWorkReport(ModelMap model, HttpServletRequest request) {

		String uId = modelInitializer.getIdUpload(request);
		if (uId == null)
			return "error";

		// getting district ,subDistrict and user id form uploadDistrictUser table
		UploadUserDistrict assignUserData = dataUploadUserService.getAssignUserData(uId);
		String district = assignUserData.getDistrict();
		String subDistrict = assignUserData.getSubDistrict();
		String userId = assignUserData.getUserId();

		// getting assign user work report data form upload logs table by passing
		// district , subDistrict and userId
		List<Map<String, String>> userWorkReport = dataUploadUserService.getUserWorkReport(district, subDistrict,
				userId);
		if (userWorkReport == null || userWorkReport.isEmpty()) {
			model.addAttribute("uploadDistrictUser", "1");
			model.addAttribute("userTest", "1");
			model.addAttribute("msg", "No record found");
			return "assignUserWorkReport";
		}

		request.getSession(false).setAttribute("userWorkReportData", userWorkReport);

		model.addAttribute("allData", userWorkReport);

		model.addAttribute("uploadDistrictUser", "1");
		model.addAttribute("userTest", "1");

		return "assignUserWorkReport";
	}

	@RequestMapping(value = "totalReport", method = RequestMethod.GET)
	public String totalReport(ModelMap model, HttpServletRequest request) {

		// Getting User Id from user Bean
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();

		if (uId == null)
			return "error";

		// Giving only view authority to upload user,and root
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		model = modelInitializer.initializeModel(model, request);
		return "totalReport";
	}

	@RequestMapping(value = "/totalWorkReport", method = RequestMethod.POST)
	public String userTolalWorkReport(ModelMap model, HttpServletRequest request,
			@RequestParam(value = "subDistrict") String subDistrict, @RequestParam(value = "district") String district,
			@RequestParam(value = "userId") String[] userId, @RequestParam(value = "date") String date,
			RedirectAttributes redirectAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		List<Map<String, String>> totalWorkReport = new ArrayList<Map<String, String>>();

		model = modelInitializer.initializeModel(model, request);
		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		totalWorkReport = dataUploadUserService.getTotalWorkReport(district, subDistrict, userId, date);
		if (totalWorkReport == null || totalWorkReport.isEmpty()) {
			model.addAttribute("msg", "No record found");
			model.addAttribute("uploadDistrictAdmin", "1");
			return "totalReport";
		}

		request.getSession(false).setAttribute("totalWorkReport", totalWorkReport);
		model.addAttribute("allData", totalWorkReport);
		model.addAttribute("uploadDistrictAdmin", "1");

		return "totalReport";
	}

	@RequestMapping(value = "/generateTotalDataEntryWorkReport", method = RequestMethod.GET)
	public String generateDataEntgenerateTotalDataEntryWorkReportryWorkReport(ModelMap model,
			HttpServletRequest request, HttpServletResponse response) {
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		List<Map<String, String>> userWorkReport = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("totalWorkReport");
		if (userWorkReport == null || userWorkReport.isEmpty()) {
			model.addAttribute("msg", "No Data Found");
			return "totalReport";
		} else
			FileUtils.generateTotalDataEntryWorkReport(userWorkReport, location, response);
		return null;
	}

	@RequestMapping(value = "monthlyWorkReport", method = RequestMethod.GET)
	public String monthlyWorkReport(ModelMap model, HttpServletRequest request) {

		// Getting User Id from user Bean
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();

		if (uId == null)
			return "error";

		// Giving only view authority to upload user,and root
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		if ((userDetails.getUserType().equals("User") && uId.contains("UploadUser")
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))
				|| (uId.equals("root") && userDetails.getOfficeLevel().equals("Headquarters / Head Office"))) {
			model.addAttribute("uploadDistrictAdmin", "1");
		}

		model = modelInitializer.initializeModel(model, request);
		return "monthlyWorkReport";
	}

	@RequestMapping(value = "/monthlyWorkReport", method = RequestMethod.POST)
	public String monthlyWorkReport(ModelMap model, HttpServletRequest request,
			@RequestParam(value = "subDistrict") String subDistrict, @RequestParam(value = "district") String district,
			@RequestParam(value = "userId") String[] userId,
			@RequestParam(value = "month", required = false) String month,
			@RequestParam(value = "year", required = false) String year, RedirectAttributes redirectAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		List<Map<String, String>> monthlyWorkReport = new ArrayList<Map<String, String>>();

		model = modelInitializer.initializeModel(model, request);
		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		String fromDate = year + "-" + month + "-" + "01";
		LocalDate lastDayOfMonth = LocalDate.parse(fromDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
				.with(TemporalAdjusters.lastDayOfMonth());
		String lastDayofMonth = lastDayOfMonth.toString();

		monthlyWorkReport = dataUploadUserService.getMonthlyWorkReport(district, subDistrict, userId, fromDate,
				lastDayofMonth);
		if (monthlyWorkReport == null || monthlyWorkReport.isEmpty()) {
			model.addAttribute("msg", "No record found");
			model.addAttribute("uploadDistrictAdmin", "1");
			return "monthlyWorkReport";
		}

		request.getSession(false).setAttribute("monthlyWorkReport", monthlyWorkReport);
		model.addAttribute("allData", monthlyWorkReport);
		model.addAttribute("uploadDistrictAdmin", "1");

		return "monthlyWorkReport";
	}

	@RequestMapping(value = "/generateMonthlyWorkReport", method = RequestMethod.GET)
	public String generateMonthlyWorkReport(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		List<Map<String, String>> userWorkReport = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("monthlyWorkReport");
		if (userWorkReport == null || userWorkReport.isEmpty()) {
			model.addAttribute("msg", "No Data Found");
			return "totalReport";
		} else
			FileUtils.generateMonthlyWorkReport(userWorkReport, location, response);
		return null;
	}

	@RequestMapping(value = "/disableUserDataEntry", method = RequestMethod.GET)
	public String disableUserDataEntry(ModelMap model, HttpServletRequest request,
			@ModelAttribute("userId") String user, RedirectAttributes flashAttributes) {

		int uploadUserDiable = dataUploadUserService.getUploadUserDiableDataEntry(user);
		if (uploadUserDiable >= 0) {

			flashAttributes.addFlashAttribute("msg", "User Disable Successfully");
		}
		// System.out.println(user);
		return "redirect:/addUploadUser";
	}

	@RequestMapping(value = "/unableUserDataEntry", method = RequestMethod.GET)
	public String unableUserDataEntry(ModelMap model, HttpServletRequest request, @ModelAttribute("userId") String user,
			RedirectAttributes flashAttributes) {
		int uploadUserDiable = dataUploadUserService.getUploadUserUnableDataEntry(user);
		if (uploadUserDiable >= 0) {

			flashAttributes.addFlashAttribute("msg", "User Unable Successfully");
		}
		// System.out.println(user);
		return "redirect:/addUploadUser";
	}

	
	@GetMapping("clientLoginInformation")
	@ResponseBody
	public List<String> clientLoginInformation(HttpServletRequest request,HttpServletResponse response)
	{
		return DataEntryController.clientLoginInformation;
	}
}

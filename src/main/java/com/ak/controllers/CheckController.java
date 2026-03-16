package com.ak.controllers;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.math.BigInteger;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.VolumeSequenceData;
import com.ak.services.CheckService;
import com.ak.services.CommonService;
import com.ak.services.LotsDataMainService;
import com.ak.services.QueriesRunService;
import com.ak.utils.FileUtils;
import com.ak.utils.LotsFileUtils;
import com.ak.volumeSequence.RaipurVolumeSequence;
import com.verify.modals.VerifyLog;
import com.verify.service.DataVerifyUserService;


@Controller
@SuppressWarnings({ "rawtypes"})
public class CheckController {
	
	@Autowired
	private ModelInitializer modelInitializer;
	
	@Autowired
	private CheckService checkService;
	
	@Autowired
	private FileUtils fileUtils;
	
	
	@Autowired
	private LotsFileUtils lotsfileUtils;
	
	@Autowired
	private VolumeSequeceController volumeSequenceController;
	
	@Autowired
	private RaipurVolumeSequence raipur;
	
	@Autowired
	private FileController fileController;
	
	@Autowired
	private CommonService commonService;
	
	
	@Autowired
	private LotsDataMainService lotsDataMainService;
	
	@Autowired
	private DataVerifyUserService dataVerifyUserService;
	
	@Autowired
	private QueriesRunService queriesRunService;

	@RequestMapping(value = "/MismatchEntry", method = RequestMethod.GET)
	public String mismatchVolume(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
	
			return "check/MismatchEntry";
	
	}
	
	@RequestMapping(value = "/mismatchEntry", method = RequestMethod.POST)
	public String volumeMismatch(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,
			@RequestParam(value = "year", required = false) String year, HttpServletRequest request,
			HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		
		if (uId == null)
			return null;

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		
		
		List<CommonModal> list = new ArrayList<CommonModal>();
		List<CommonModal> data = new ArrayList<CommonModal>();
		
		if(year.equals("Select"))
		  list =checkService.getAllData(district,subDistrict);
		else
		  list =checkService.getAllDataByYear(district,subDistrict,year);
		
		try {

			for (Iterator iterator = list.iterator(); iterator.hasNext();) {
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
		} catch (Exception e) {
			System.out.println(e);
		}
		if (data == null || data.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else {
			request.getSession(false).setAttribute("mismatchVolumeData", data);
			model.addAttribute("mismatchVolumeList", data);
		}
		
		return "check/MismatchEntry";
	}
	
	
	@RequestMapping(value = "/MismatchDocumentEntry", method = RequestMethod.GET)
	public String mismatchDoucment(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		

		
		return "check/MismatchDocumentEntry";
	}
	
	
	@RequestMapping(value = "/mismatchDocumentEntry", method = RequestMethod.POST)
	public String documentMismatch(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,
			@RequestParam(value = "year", required = false) String year, HttpServletRequest request,
			HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		
		if (uId == null)
			return null;
		;

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		
		List<CommonModal> list = new ArrayList<CommonModal>();
		List<CommonModal> data = new ArrayList<CommonModal>();
		
		if(year.equals("Select"))
			  list =checkService.getAllData(district,subDistrict);
			else
			  list =checkService.getAllDataByYear(district,subDistrict,year);
		
			try {
				for (Iterator iterator = list.iterator(); iterator.hasNext();) {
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
						
						//Special Condition for Bharatpur and Balrampur case 
						if(subDistrict.equalsIgnoreCase("Balrampur") || subDistrict.equalsIgnoreCase("Bharatpur")) 
							matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{3})")[0];
						else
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
			} catch (Exception e) {
				System.out.println(e);
			}
		if (data == null || data.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else {
		model.addAttribute("mismatchDocumentList", data);
		request.getSession(false).setAttribute("mismatchDocumentData", data);
		}
		return "check/MismatchDocumentEntry";
	}
	
	@RequestMapping(value = "/mismatchDocumentReport", method = RequestMethod.POST)
	public String mismatchDocumentReport(ModelMap model, HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		@SuppressWarnings("unchecked")
		List<CommonModal> reportData = (List<CommonModal>) request.getSession(false)
				.getAttribute("mismatchDocumentData");

		fileUtils.mismatchDocumentReportForPdf(request, reportData, location, response, "");

		return null;
	}
	
	@RequestMapping(value = "/mismatchVolumeReport", method = RequestMethod.GET)
	public String mismatchVolumeReport(ModelMap model, HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		@SuppressWarnings("unchecked")
		List<CommonModal> reportData=(List<CommonModal>)request.getSession(false).getAttribute("mismatchVolumeData");
				
		fileUtils.mismatchVolumeReportForPdf(request, reportData, location, response,"");
		
	return null;
	}
	
	
	@RequestMapping(value = "/MismatchNoofDocumentsEntry", method = RequestMethod.GET)
	public String MismatchNoofDocumentsEntry(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
	
		return "check/MismatchNoofDocumentsEntry";
	}
	
	@RequestMapping(value = "/MismatchNoofDocumentsEntry", method = RequestMethod.POST)
	public String noOfDocumentEntry(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,
			@RequestParam(value = "year", required = false) String year, HttpServletRequest request,
			HttpServletResponse response) {
		// String uId = modelInitializer.getId(request);

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		
		ArrayList<Map<String, String>> data = new ArrayList<>();
		List<String> volumeMain = new ArrayList<String>();
	
		try {
			if (year.equals("Select"))
				volumeMain = checkService.getVolumeFromMain(district, subDistrict);
			else
				volumeMain = checkService.getVolumeFromMainByYear(district, subDistrict, year);

			if (volumeMain == null || volumeMain.isEmpty())
				model.addAttribute("msg", "No Volume Found");

			for (int i = 0; i < volumeMain.size(); i++) {
				String volumeno = volumeMain.get(i);
				BigInteger documentCountMain = checkService.getCountOfVolume(volumeno, district, subDistrict);
				String documentCountRegiser = checkService.getNoofDocumentRegister(volumeno, district, subDistrict);

				String mainDocumentNo = documentCountMain.toString();
				if (!mainDocumentNo.equals(documentCountRegiser)) {
					Map<String, String> map = new HashMap<String, String>();
					map.put("district", district);
					map.put("subDistrict", subDistrict);
					map.put("VolumeNo", volumeno);
					map.put("documentMain", mainDocumentNo);
					map.put("documentRegister", documentCountRegiser);

					data.add(map);
				}

			}
		} catch (Exception e) {
			System.out.println(e);
		}
		if (data == null || data.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else {
			request.getSession(false).setAttribute("mismatchNoOfDocument", data);
			model.addAttribute("mismatchNoOfDocument", data);
		}
	
	    return "check/MismatchNoofDocumentsEntry";
	}
	
	
	@RequestMapping(value = "/mismatchNoOfDocumentReport", method = RequestMethod.GET)
	public String mismatchNoOfDocumentReport(ModelMap model, HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> reportData = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("mismatchNoOfDocument");

		fileUtils.mismatchNoOfDocumentReport(request, reportData, location, response, "");

		return null;
	}
	
	
	@RequestMapping(value = "/mismatchVolumeSequence", method = RequestMethod.GET)
	public String mismatchVolumeSequence(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
	
		return "check/mismatchVolumeSequence";
	}
	
	
	@RequestMapping(value = "/MismatchVolumeSequence", method = RequestMethod.POST)
	public String MismatchVolumeSequence(ModelMap model, @RequestParam String district,
			@RequestParam String subDistrict, @RequestParam(value = "year", required = false) String year,
			HttpServletRequest request, HttpServletResponse response)
			throws ClassNotFoundException, InstantiationException, IllegalAccessException, NoSuchMethodException,
			SecurityException, IllegalArgumentException, InvocationTargetException, NoSuchFieldException {

		String uId = modelInitializer.getId(request);

		if (uId == null)
			return null;
		;

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		List<CommonModal> list = new ArrayList<CommonModal>();
		List<CommonModal> data = new ArrayList<CommonModal>();

		if (year.equals("Select"))
			list = checkService.getAllData(district, subDistrict);
		else
			list = checkService.getAllDataByYear(district, subDistrict, year);
		
		try {
			for (Iterator iterator = list.iterator(); iterator.hasNext();) {
				CommonModal commonModal = (CommonModal) iterator.next();

				int year1 = 0;
				String date = commonModal.getDateOfRegistration();
				date = fileController.modifiedDate(date);

				String fileId = commonModal.getFileId();
				String volumeNo = null;
				String matchWOrd = null;

				try {
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					LocalDate d = LocalDate.parse(date, formatter);

					if (d.isAfter(LocalDate.parse("01-04-2013", formatter))
							&& d.isBefore(LocalDate.parse("31-03-2014", formatter))) {
						year1 = 20132014;
					} else if (d.isAfter(LocalDate.parse("01-04-2014", formatter))
							&& d.isBefore(LocalDate.parse("31-03-2015", formatter))) {
						year1 = 20142015;
					} else if (d.isAfter(LocalDate.parse("01-04-2015", formatter))
							&& d.isBefore(LocalDate.parse("31-03-2016", formatter))) {
						year1 = 20152016;
					} else if (d.isAfter(LocalDate.parse("01-04-2016", formatter))
							&& d.isBefore(LocalDate.parse("31-03-2017", formatter))) {
						year1 = 20162017;
					} else {
						data.add(commonModal);
						continue;
					}
				} catch (Exception e) {
					data.add(commonModal);
					continue;
				}

				int StartIndex = 0;
				int EndIndex = 0;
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
					matchWOrd = fileId.substring(StartIndex, EndIndex + 1).split("(?<=\\G.{2})")[0];
					volumeNo = fileId.split(matchWOrd)[0];
				} else {
					matchWOrd = fileId.substring(StartIndex, EndIndex + 1);
					volumeNo = fileId.split(matchWOrd)[0];
				}

				switch (matchWOrd) {

				case "RA":
					boolean RA = volumeSequenceController.checkSequenceByDistrictCode(volumeNo.trim(), year1, raipur);
					if (RA == false)
						data.add(commonModal);
					break;
				}
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		
		if (data == null || data.isEmpty())
			model.addAttribute("msg", "No Records Found");
		else {
			request.getSession(false).setAttribute("mismatchVolumeSequence", data);
			model.addAttribute("mismatchVolumeSequence", data);
		}
		 

	    return "check/mismatchVolumeSequence";
	}
	
	
	@RequestMapping(value = "/mismatchVolumeSequenceReport", method = RequestMethod.GET)
	public String mismatchVolumeSequenceReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		@SuppressWarnings("unchecked")
		List<CommonModal> reportData = (List<CommonModal>) request.getSession(false)
				.getAttribute("mismatchVolumeSequence");

		fileUtils.mismatchVolumeSequence(request, reportData, location, response, "");

		return null;
	}


	@RequestMapping(value = "/deleteDocumentsNo", method = RequestMethod.GET)
	public String deleteDocumentsNo(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,
			@RequestParam(value = "year", required = false) String year, HttpServletRequest request,
			HttpServletResponse response, RedirectAttributes flashAttributes) throws IOException {

		List<String> FileId = new ArrayList<>();

		int executeUpdate = 0;

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		if (year.equals("\r\n")) {
			model.addAttribute("msg", "No Data Found In Missing Document No");
			return "missingPdf";
		}

		// Getting total missing document by district and subDistrict from missing
		// documents table
		List<MissingDocumentNo> missingDoucments = checkService.getMissingDocuments(district, subDistrict, year);

		if (missingDoucments != null && !missingDoucments.isEmpty()  ) {
			
			// Getting District spacial Code
			String districtSpacialCode = this.getSpacialCode(subDistrict, district);

			// Creating File Id by using volumeno+spacialcode+documentno
			for (MissingDocumentNo e : missingDoucments) {
				String volumeNo = e.getVolumeNo();
				String DocumentNo = e.getDocumentNo();
				String fileId = volumeNo + districtSpacialCode + DocumentNo;
				FileId.add(fileId);
			}

			// comparing fileid in main district table.if fileid exist than it returns else
			// not

			List<String> mainFileId = checkService.getCompareFileIdInMainTable(FileId, district);

			// Getting doucment no from mainFileId .so that we delete it from missing
			// documents table
			for (String mainFile : mainFileId) {
				String[] split = mainFile.split(districtSpacialCode);
				executeUpdate = checkService.deleteFileInMissingDocuments(split[0], district, subDistrict, split[1]);
			}

			if (executeUpdate != 0)
				model.addAttribute("msg", "Mismatch Documents Deleted Successfully");
			else
				model.addAttribute("msg", "No Documents Deleted");

			String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
			// Generating Report
			if (mainFileId != null && !mainFileId.isEmpty())
				
				lotsfileUtils.generateFilesStatusReport(request, mainFileId, location, response, "", district, subDistrict);
			else
				model.addAttribute("msg", "No Documents Deleted");
			
		} else {
			model.addAttribute("msg", "No Missing Doucment Find");
		}

		return "missingPdf";
	}
	
	// Generating Delete 
		@SuppressWarnings("unchecked")
		@RequestMapping(value = "/generateDeleteDocumentReport", method = RequestMethod.POST)
		public String generateDeleteDocumentReport(ModelMap model, HttpServletRequest request, HttpServletResponse response,
				RedirectAttributes flashAttributes) throws IOException {
			
			
			
			

			//getting data form session to generate report 
			String subDistrict= (String)request.getSession().getAttribute("subDistrictDeleteDocument");
			String district= (String)request.getSession().getAttribute("districtDeleteDocument");
			List<String> fileIds=  (List<String>)request.getSession().getAttribute("deleteFileId");
			
			
			
			
			String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
			
			lotsfileUtils.generateFilesStatusReport(request, fileIds, location, response, "",district,subDistrict);
			
			return null;
		}
	
	
	
	

	public String getSpacialCode(String subDistrict, String district) {

		if (subDistrict.equalsIgnoreCase("RAIPUR_SR1-SR2-SR3-SR4")) {
			return "RA";

		} else if (subDistrict.equalsIgnoreCase("Tilda")) {
			return "TI";

		} else if (subDistrict.equalsIgnoreCase("Abhanpur")) {

			return "AB";

		} else if (subDistrict.equalsIgnoreCase("Arang")) {

			return "AR";
		} else if (subDistrict.equalsIgnoreCase("Balodabazar")) {

			return "BB";
		}

		else if (subDistrict.equalsIgnoreCase("Kasdol")) {

			return "KA";

		}

		else if (subDistrict.equalsIgnoreCase("Bilaigarh")) {

			return "BI";

		} else if (subDistrict.equalsIgnoreCase("Simga")) {

			return "SG";

		} else if (subDistrict.equalsIgnoreCase("Bhatapara")) {

			return "BH";

		} else if (subDistrict.equalsIgnoreCase("Mahasamund")) {

			return "MA";

		} else if (subDistrict.equalsIgnoreCase("Saraipali")) {

			return "SA";

		} else if (subDistrict.equalsIgnoreCase("Bilaspur_Sr1-Sr2-Sr3")) {

			return "BP";

		}

		else if (subDistrict.equalsIgnoreCase("Kota")) {

			return "KO";

		} else if (subDistrict.equalsIgnoreCase("Marwahi")) {

			return "MR";

		} else if (subDistrict.equalsIgnoreCase("Masturi")) {

			return "MS";

		} else if (subDistrict.equalsIgnoreCase("Mungeli")) {

			return "MU";

		} else if (subDistrict.equalsIgnoreCase("Lormi")) {

			return "LO";

		} else if (subDistrict.equalsIgnoreCase("Patharia") || subDistrict.equalsIgnoreCase("PATHRIYA")) {

			return "PA";

		} else if (subDistrict.equalsIgnoreCase("Durg")) {

			return "DU";

		} else if (subDistrict.equalsIgnoreCase("Dhamdha")) {

			return "DH";

		} else if (subDistrict.equalsIgnoreCase("Patan")) {

			return "PT";

		} else if (subDistrict.equalsIgnoreCase("Balod")) {

			return "BA";

		} else if (subDistrict.equalsIgnoreCase("Dondilohara")) {

			return "DO";

		} else if (subDistrict.equalsIgnoreCase("Dallirajhara")) {

			return "DA";

		} else if (subDistrict.equalsIgnoreCase("Gurur")) {

			return "GU";

		} else if (subDistrict.equalsIgnoreCase("Rajnandgaon")) {

			return "RG";

		} else if (subDistrict.equalsIgnoreCase("Khairagarh")) {

			return "KH";

		} else if (subDistrict.equalsIgnoreCase("Mohla")) {

			return "MO";

		} else if (subDistrict.equalsIgnoreCase("Dangargaon") || subDistrict.equalsIgnoreCase("DONGARGAON")) {

			return "DN";

		} else if (subDistrict.equalsIgnoreCase("Dongargarh")) {

			return "DG";

		} else if (subDistrict.equalsIgnoreCase("Chhuikhadan")) {

			return "CH";

		} else if (subDistrict.equalsIgnoreCase("Chhuriya")) {

			return "CR";

		} else if (subDistrict.equalsIgnoreCase("Chouki")) {

			return "CU";

		} else if (subDistrict.equalsIgnoreCase("Kawardha")) {

			return "KW";

		} else if (subDistrict.equalsIgnoreCase("Pandaria") || subDistrict.equalsIgnoreCase("PANDARIYA")) {

			return "PN";

		} else if (subDistrict.equalsIgnoreCase("Dharamjaigarh")) {

			return "DJ";

		}

		else if (subDistrict.equalsIgnoreCase("Kharsia")) {

			return "KS";

		} else if (subDistrict.equalsIgnoreCase("Jashpur")) {

			return "JA";

		} else if (subDistrict.equalsIgnoreCase("Bageecha")) {

			return "BG";

		} else if (subDistrict.equalsIgnoreCase("Kunkuri")) {

			return "KU";

		} else if (subDistrict.equalsIgnoreCase("Pathalgaon") || subDistrict.equalsIgnoreCase("PATTHALGAON")) {

			return "PG";

		} else if (subDistrict.equalsIgnoreCase("Ambikapur") || subDistrict.equalsIgnoreCase("Ambikar")) {

			return "AM";

		} else if (subDistrict.equalsIgnoreCase("Surajpur")) {

			return "SU";

		} else if (subDistrict.equalsIgnoreCase("Pratappur")) {

			return "PR";
		} else if (subDistrict.equalsIgnoreCase("Balrampur")) {

			return "BAL";
		} else if (subDistrict.equalsIgnoreCase("Sitapur")) {

			return "SI";

		} else if (subDistrict.equalsIgnoreCase("Kusmi")) {

			return "KM";

		} else if (subDistrict.equalsIgnoreCase("Ramanujganj")) {

			return "RM";

		} else if (subDistrict.equalsIgnoreCase("Manendragarh") || subDistrict.equalsIgnoreCase("Manedragarh")) {

			return "MN";

		} else if (subDistrict.equalsIgnoreCase("Baikunthpur")) {

			return "BK";

		} else if (subDistrict.equalsIgnoreCase("Bharatpur")) {

			return "BHT";

		} else if (subDistrict.equalsIgnoreCase("Malkharoda") || subDistrict.equalsIgnoreCase("MALKHAROUDA")) {

			return "ML";

		} else if (subDistrict.equalsIgnoreCase("Palmgarh") || subDistrict.equalsIgnoreCase("PAMGARH")) {

			return "PM";

		} else if (subDistrict.equalsIgnoreCase("Sakti")) {

			return "SK";

		} else if (subDistrict.equalsIgnoreCase("Dabhara") || subDistrict.equalsIgnoreCase("DABHRA")) {

			return "DB";

		} else if (subDistrict.equalsIgnoreCase("Champa")) {

			return "CA";

		} else if (subDistrict.equalsIgnoreCase("Janjgir")) {

			return "JN";

		} else if (subDistrict.equalsIgnoreCase("Jajaipur")) {

			return "JI";

		} else if (district.equalsIgnoreCase("JANJGIRCHAMPA") && subDistrict.equalsIgnoreCase("Nawagarh")) {

			return "NA";

		} else if (subDistrict.equalsIgnoreCase("Akaltara")) {

			return "AK";

		} else if (subDistrict.equalsIgnoreCase("Jagdalpur")) {

			return "JG";

		} else if (subDistrict.equalsIgnoreCase("Kondagaon")) {

			return "KN";

		} else if (subDistrict.equalsIgnoreCase("Kanker")) {

			return "KK";

		} else if (subDistrict.equalsIgnoreCase("Bhanupratapur")) {

			return "BN";

		} else if (subDistrict.equalsIgnoreCase("Pankhajur")) {

			return "PK";

		} else if (subDistrict.equalsIgnoreCase("Antagarh")) {

			return "AN";

		} else if (subDistrict.equalsIgnoreCase("Narayanpur")) {

			return "NR";

		} else if (subDistrict.equalsIgnoreCase("Dantewada")) {

			return "DW";

		} else if (subDistrict.equalsIgnoreCase("Bijapur")) {

			return "BJ";

		} else if (subDistrict.equalsIgnoreCase("Sukma")) {

			return "SM";

		} else if (subDistrict.equalsIgnoreCase("konta")) {

			return "KT";

		} else if (subDistrict.equalsIgnoreCase("Korba")) {

			return "KR";

		} else if (subDistrict.equalsIgnoreCase("Pali")) {

			return "PL";

		} else if (subDistrict.equalsIgnoreCase("Hardibazar")) {

			return "HA";

		} else if (subDistrict.equalsIgnoreCase("Katghora")) {

			return "KG";

		} else if (subDistrict.equalsIgnoreCase("Dhamtari")) {

			return "DT";

		} else if (subDistrict.equalsIgnoreCase("Kurud")) {

			return "KD";

		} else if (subDistrict.equalsIgnoreCase("Nagri")) {

			return "NG";

		} else if (subDistrict.equalsIgnoreCase("Gariyaband")) {

			return "GA";
		}

		else if (subDistrict.equalsIgnoreCase("Devbhog")) {

			return "DE";

		} else if (subDistrict.equalsIgnoreCase("Rajim")) {

			return "RJ";

		} else if (subDistrict.equalsIgnoreCase("Bilha")) {

			return "BL";

		} else if (subDistrict.equalsIgnoreCase("Pendraroad")) {

			return "PE";

		} else if (subDistrict.equalsIgnoreCase("Takhatpur")) {

			return "TA";

		} else if (subDistrict.equalsIgnoreCase("Gundardehi")) {

			return "GN";

		} else if (subDistrict.equalsIgnoreCase("Bemetara")) {

			return "BE";

		} else if (subDistrict.equalsIgnoreCase("Berla")) {

			return "BR";

		} else if (subDistrict.equalsIgnoreCase("Saja")) {

			return "SJ";

		} else if (district.equalsIgnoreCase("BEMETARA") && subDistrict.equalsIgnoreCase("Nawagarh")) {

			return "NW";

		} else if (subDistrict.equalsIgnoreCase("Raigarh")) {
			return "RI";

		} else if (subDistrict.equalsIgnoreCase("Dharmjaigarh")) {

			return "DJ";

		} else if (subDistrict.equalsIgnoreCase("Gharghora")) {

			return "GH";

		} else if (subDistrict.equalsIgnoreCase("Kharsiya")) {

			return "KS";

		} else if (subDistrict.equalsIgnoreCase("Saranggarh")) {

			return "SR";

		} else if (subDistrict.equalsIgnoreCase("Keshkal")) {

			return "KE";
		} else if (subDistrict.equalsIgnoreCase("Palari")) {

			return "PI";
		} else if (subDistrict.equalsIgnoreCase("Basna")) {

			return "BS";
		} else if (subDistrict.equalsIgnoreCase("Pithora")) {
			return "PH";

		} else if (subDistrict.equalsIgnoreCase("Gandi")) {
			return "GD";

		} else if (subDistrict.equalsIgnoreCase("Bodla")) {
			return "BO";

		}

		return null;
	}
	
	
	@RequestMapping(value = "/createVolumeLots", method = RequestMethod.GET)
	public String createVolumeLots(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "createVolumeLots";
	}

	
	@RequestMapping(value = "/createVolumeLotsRequest", method = RequestMethod.POST)
	public String createVolumeLotsRequest(ModelMap model, @RequestParam String district,
			@RequestParam String subDistrict, @RequestParam(value = "year", required = false) String year,
			HttpServletRequest request, HttpServletResponse response) {

		List<String> compareFiles =  findFilesByYear(district,subDistrict,year);
				
				
			model.addAttribute("district", district);
			model.addAttribute("subDistrict", subDistrict);
			model.addAttribute("year", year);
			
			request.getSession().setAttribute("districtCreateVolumeLots", district);
			request.getSession().setAttribute("subDistrictCreateVolumeLots", subDistrict);
			
			if(compareFiles==null || compareFiles.isEmpty()) {
				model.addAttribute("msg", "No Missing File Ids Found");
			}
	
			model.addAttribute("compareFileIds", compareFiles);
		return "createVolumeLots";
	}
	
	private List<String> findFilesByYear(String district, String subDistrict, String year) {
		List<String> VolumesList = new ArrayList<String>();
		List<String> compareFiles = new ArrayList<String>();

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		// getting data form volume of Sequence
		List<VolumeSequenceData> volumes = checkService.getDataFromVolumeOfSequence(district, subDistrict, year);

		
		//getting volumes list by using form volume and looping 
		int fromVolume = Integer.parseInt(volumes.get(0).getFromVolume());
		for (int i = Integer.parseInt(volumes.get(0).getFromVolume()); i <= Integer
				.parseInt(volumes.get(0).getToVolume()); i++) {
			VolumesList.add(String.valueOf(fromVolume));
			fromVolume++;
		}

		// getting fileIds from Main Using Volumes Form VolumeSequence
		List<String> fileIds = checkService.getFileIdByVolumeNo(district, subDistrict, VolumesList);

		//if no file id exist in main table 
		if (fileIds.size() == 0 || fileIds == null) {
		} else {
			// comparing main fileIds with lots file ids table 
			List<String> commpareFileIds = checkService.getFileIdFromLotsTable(district, subDistrict, fileIds);

			for (String file : fileIds) {
				if (!commpareFileIds.contains(file)) {
					compareFiles.add(file);
				}
			}
			
			
		}
		return compareFiles;
	}

	//creating missing lots files 
	@RequestMapping(value = "/generateMissingLots", method = RequestMethod.POST)
	public String generateMissingLots(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		String district = (String)request.getSession().getAttribute("districtCreateVolumeLots");
		String subDistrict = (String)request.getSession().getAttribute("subDistrictCreateVolumeLots");
		
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		String[] Fileids = request.getParameterValues("snos1");
		String year = request.getParameter("year");
		
		if(Fileids == null) {
			Fileids=findFilesByYear(district, subDistrict, year).toArray(new String[0]);
		}
		//getting all data to create lots 
		List<CommonModal> data=checkService.getDataByFileIds(district,subDistrict,Fileids);
		
		//creating lots file
		for(CommonModal file:data) {
			lotsDataMainService.createLots(file);
		}
		
	
		fileUtils.generateCreateMissingLotsReport(request, data, location, response, "");
	

		return null;
	}
	
	

	@RequestMapping(value = "/FilesStatus", method = RequestMethod.GET)
	public String getFilesStatus(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "filesStatus";
	}

	@RequestMapping(value = "/filsStatus", method = RequestMethod.POST)
	public String filsStatus(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,
			HttpServletRequest request, HttpServletResponse response) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		ArrayList<Map<String, Integer>> data = new ArrayList<>();

		Map<String, Integer> map = checkService.getFilesStatusByDistrictSubDistrict(district, subDistrict);

		data.add(map);

		// request.getSession(false).setAttribute("filesStatusData", data);

		model.addAttribute("filesStatusData", data);
		model.addAttribute("District", district);
		model.addAttribute("subDistrict", subDistrict);

		return "filesStatus";

	}

	
	@RequestMapping(value = "/fileStatusRepuest", method = RequestMethod.GET)
	public String fileStatusRepuest(@RequestParam("status") String status, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, ModelMap model, HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
	
		List<String>  fileids = checkService.getFileIdByStatus(status, district, subDistrict);

		
		model.addAttribute("status", status);
		model.addAttribute("district", district);
		model.addAttribute("subDistrict", subDistrict);
		model.addAttribute("Fileids", fileids);
		
		//putting data into session to using it in generating report 
		request.getSession().setAttribute("Fileids", fileids);	
		request.getSession().setAttribute("status", status);
		request.getSession().setAttribute("district", district);
		request.getSession().setAttribute("subDistrict", subDistrict);

		return "filesStatus";
	}
	
	
	// Generating Status Files Report
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/generateReportFilesStatus", method = RequestMethod.POST)
	public String generateReportFilesStatus(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {

		//getting data form session to generate report 
		String status= (String)request.getSession().getAttribute("status");
		String district= (String)request.getSession().getAttribute("district");
		String subDistrict= (String)request.getSession().getAttribute("subDistrict");
		List<String> fileIds=  (List<String>)request.getSession().getAttribute("Fileids");
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		fileUtils.generateFilesStatusReport(request, fileIds, location, response, "",district,subDistrict,status);
		
		return null;
	}
	
	

	@RequestMapping(value = "/volumeSequenceData", method = RequestMethod.GET)
	public String volumeSequenceData(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "volumeSequenceData";
	}

	@SuppressWarnings("unused")
	@RequestMapping(value = "/volumeSequenceData", method = RequestMethod.POST)
	public String volumeSequenceData(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,
			 HttpServletRequest request,
			HttpServletResponse response) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		List<VolumeSequenceData> list = checkService.getVolumeOfSequenceData(district, subDistrict);
		
		if(list.isEmpty() && list.size()==0) {
			model.addAttribute("msg", "Data Not Found In Volume Sequence Table");
		}
		

		request.getSession(false).setAttribute("volumeSequenceDataList", list);
		model.addAttribute("volumeSequenceDataList", list);

		return "volumeSequenceData";
	}
	
	

	@RequestMapping(value = "/generateVolumeSequenceDataReport", method = RequestMethod.POST)
	public String generateSearchReport(HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String[] snos = request.getParameterValues("snos1");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		String status = request.getParameter("status");

		@SuppressWarnings("unchecked")
		List<VolumeSequenceData> list = (List<VolumeSequenceData>) request.getSession()
				.getAttribute("volumeSequenceDataList");

		if (status.equals("delete")) {
			if (snos != null) {

				for (int i = 0; i < snos.length; i++) {

					if (i == 0) {

						HSSFWorkbook excel_sheet = new HSSFWorkbook();
						File f = new File(location + "DeleteVolumeSequenceReport.xls");

						FileOutputStream ostream = new FileOutputStream(f);
						excel_sheet.createSheet("Records");
						excel_sheet.write(ostream);

						ostream.close();
						excel_sheet.close();
					}

					fileUtils.generateBulkDeleteVolumeSequenceReport(location, response, i, snos[i], snos.length);
					checkService.deleteDataInVolumeSequence(snos[i]);
					
					//deleting Data from main District wise lots Table By using form volume and to volume
					for(VolumeSequenceData data:list) {
						if(data.getSno()==Integer.parseInt(snos[i])) {
							//deleting form lots Table Data
							checkService.deleteDataFormMainLotsTable(data);
							//deleting missing volume by using volume seqence
							checkService.deleteMissingVolumeData(data);
							//deleting data form missing document table 
							checkService.deleteMissingDocumentData(data);
	
						}
					}

				}

			} else {
				flashAttributes.addFlashAttribute("msg", "Please select checkbox first");
				return "redirect:volumeSequenceData";

			}

		} else {
			fileUtils.generateVolumeSequenceReport(request, list, location, response, "");
		}

		return null;
	}

	@RequestMapping(value = "/lotsFileIds", method = RequestMethod.GET)
	public String lotsFileIds(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "lotsFileIds";
	}

	@RequestMapping(value = "/lotsFileIdsData", method = RequestMethod.POST)
	public String lotsFileIdsData(ModelMap model, @RequestParam String district,
			@RequestParam(value = "year", required = false) String year, @RequestParam String subDistrict,
			HttpServletRequest request, HttpServletResponse response) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		List<CommonModelLotsFile> data = checkService.getAllDataLotsFile(district, subDistrict, year);

		request.getSession(false).setAttribute("LotsFileIdsData", data);
		request.getSession(false).setAttribute("districtLotsData", district);
		request.getSession(false).setAttribute("subDistrictLotsData", subDistrict);
		request.getSession(false).setAttribute("yearLotsData", year);
		
		model.addAttribute("LotsFileIdsData", data);
		
		return "lotsFileIds";
	}

	
	@SuppressWarnings("unlikely-arg-type")
	@RequestMapping(value = "/generateReportLotsFiles", method = RequestMethod.POST)
	public String generateReportLotsFiles(ModelMap model,HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {

		@SuppressWarnings("unchecked")
		List<CommonModelLotsFile> list = (List<CommonModelLotsFile>) request.getSession()
				.getAttribute("LotsFileIdsData");
		
		String district=(String) request.getSession().getAttribute("districtLotsData");
		String subDistrict=(String) request.getSession().getAttribute("subDistrictLotsData");
		String year=(String) request.getSession().getAttribute("yearLotsData");
		
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		String status = request.getParameter("status");

		if (status.equals("delete")) {

			// Getting file id from Object 
			List<String> fileIds= new ArrayList<String>();

			for (CommonModelLotsFile data : list) {
				fileIds.add(data.getFileId());
			}

			final Set<Integer> duplicates = new HashSet<>();
			final int listSize = fileIds.size();
			if (listSize > 0) {
				final Set<String> tempSet = new HashSet<>(listSize);
				for (CommonModelLotsFile element : list) {
					if (!tempSet.add(element.getFileId())) {
						duplicates.add(element.getLotno());
					}
				}
			}
			
			if(!duplicates.isEmpty() && duplicates!=null) {
			
				
				//Generating Report Of Delete Duplicate files
				//fileUtils.generateReportDeleteDuplicateFiles(request, duplicates,district,subDistrict, location, response, "");
				int executeUpdate=checkService.deleteFromLotsFileId(district,subDistrict,duplicates);
				
				if (executeUpdate != 0) {
					fileUtils.generateReportDeleteDuplicateFiles(request, duplicates, district, subDistrict, location,
							response, "");
					model.addAttribute("msg", "Duplicate Files  Deleted Successfully");
				} else {
					model.addAttribute("msg", "Something went's worng ");
				}
			} else {
				model.addAttribute("msg", "No Duplicate Data Found");
			}
			
			//Getting Data Without Duplicate data from database
			List<CommonModelLotsFile> data = checkService.getAllDataLotsFile(district, subDistrict, year);
			
			model.addAttribute("LotsFileIdsData", data);
		    
			response.sendRedirect("lotsFileIdsData");
			return "lotsFileIds";
			
		} else {
			fileUtils.generateLotsFileReport(request, list, location, response, "");
		}

		return null;

	}
	/**
     * @author  Kamal
     * @apiNote This method used for 
     **/
	@RequestMapping(value = "/lotsFilesStatus", method = RequestMethod.GET)
	public String lotsFilesStatus(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "lotsFilesStatus";
	}

	/**
     * @author  Kamal
     * @apiNote This method used for getting distinct lotFilesYears from lots main table 
     * @param   help as string
     * @param   key as string
     * @param   value as string
	 * @throws  IOException 
	 * @implNote Here we are getting LotsYears and putting it into dropdown
	 * @update Mitesh
     **/
	@RequestMapping(value = "/getLotsYearHelp", method = RequestMethod.GET)
	public void getLotsYear(HttpServletRequest request, HttpServletResponse response, @RequestParam("help") String help,
			@RequestParam("key") String key, @RequestParam("value") String value) throws IOException {
		String uId = modelInitializer.getId(request);
		if(value.contains("(")) {
			value = value.substring(0, value.indexOf("("));
		}
		PrintWriter out = response.getWriter();
		String helpBox = checkService.getLotsYearHelp(help, key, value, uId);
		out.println(helpBox);
		
	}

	/**
     * @author  Kamal
     * @apiNote This method used for getting lots files Data Using district,subDistrict and year
     * @param   district as string
     * @param   subDistrict as string
     * @param   year as string
     **/
	@RequestMapping(value = "/lotsFileStatusdata", method = RequestMethod.POST)
	public String lotsFileStatusdata(ModelMap model, @RequestParam String district,
			@RequestParam(value = "year", required = false) String lotsyear, @RequestParam String subDistrict,
			HttpServletRequest request, HttpServletResponse response) {
		

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		ArrayList<Map<String, String>> data = new ArrayList<>();
		if(lotsyear.isEmpty() || lotsyear.equals("Select") || lotsyear.equals(null) || lotsyear.equals("")) {
			data=checkService.getAllLotFileIdsStatus(district, subDistrict);
		}
		else {
			Map<String, String> map = checkService.getLotFileIdsStatus(district, subDistrict,lotsyear);
			data.add(map);
		}

		//putting data into model to show on front end page table 
		model.addAttribute("LotsfilesStatusData", data);
		model.addAttribute("District", district);
		model.addAttribute("subDistrict", subDistrict);
		model.addAttribute("Lots", lotsyear);

		//putting year into session 
		request.getSession().setAttribute("Lots", lotsyear);

		
		return "lotsFilesStatus";
	}
	
	/**
     * @author  Kamal
     * @apiNote This method used for getting lots file by using there status and district,subDistrict
     * @param   status as string
     * @param   district as string
     * @param   subDistrict as string
     **/
	@RequestMapping(value = "/lotsfileStatusRepuest", method = RequestMethod.GET)
	public String lotsfileStatusRepuest(@RequestParam("status") String status, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, ModelMap model, HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
	
		//getting lots no form session 
		String lots=(String)request.getSession().getAttribute("Lots");
	
		List<String>  fileids = checkService.getlotsFileIdByStatus(status, district, subDistrict,lots);
		
		

		// putting data into model to show on front end 
		model.addAttribute("status", status);
		model.addAttribute("district", district);
		model.addAttribute("subDistrict", subDistrict);
		model.addAttribute("Fileids", fileids);
		model.addAttribute("Lots",lots);
		
		//putting data into session to using it in generating report 
		request.getSession().setAttribute("LotsFileids", fileids);	
		request.getSession().setAttribute("LotsStatus", status);
		request.getSession().setAttribute("LotsDistrict", district);
		request.getSession().setAttribute("LotsSubDistrict", subDistrict);

		return "lotsFilesStatus";
	}
	
	@RequestMapping(value = "/generateReportLotsFilesStatus", method = RequestMethod.POST)
	public String generateReportLotsFilesStatus(HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		
		
		        //getting data form session to generate report 
				String status= (String)request.getSession().getAttribute("LotsStatus");
				String district= (String)request.getSession().getAttribute("LotsDistrict");
				String subDistrict= (String)request.getSession().getAttribute("LotsSubDistrict");
				String lots=(String)request.getSession().getAttribute("Lots");
				
				@SuppressWarnings("unchecked")
				List<String> fileIds=  (List<String>)request.getSession().getAttribute("LotsFileids");
				
				String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
				
				lotsfileUtils.generateFilesStatusReport(request, fileIds, location, response, "",district,subDistrict,status,lots);
		
		
		return null;
	}
	
	@RequestMapping(value = "/dailyReport", method = RequestMethod.GET)
	public String getDailyReport(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			return "error";
		List<String> tablesName= queriesRunService.getAllTablesName();
		model.addAttribute("tablesName", tablesName);	
			return "dailyReport";
	
	}
	
	
	@RequestMapping(value = "/bulkApprovedCount", method = RequestMethod.GET)
	public String bulkApprovedCount(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			return "error";
		
		ArrayList<Map<String, String>> data =  new ArrayList<Map<String, String>>();

		ArrayList<String> allDistricts=commonService.getAllDistricts();
				for(String district:allDistricts) {
				
					
					ArrayList<String> subDistricts=commonService.getAllSubDistrictByDistrict(district);
					for(String subDistrict:subDistricts) {
						Map<String, String> map=new HashMap<>();
						map.put("district", district);
						map.put("subDistrict", subDistrict);
						map.put("todayRemainingFiles", checkService.getTodayRemainingFiles(district,subDistrict));
						map.put("yesterdayApprovedFiles", checkService.getYesterdayApprovedFiles(district,subDistrict));
						map.put("yesterdayRejectedFiles", checkService.getYesterdayRejectedFiles(district,subDistrict));
						data.add(map);
					}
					
				}
				model.addAttribute("filesStatusDataReport", data);	
				request.getSession(false).setAttribute("filesStatusDataReport", data);
			
				
			return "dailyReport";
	
	}

	
	/**
     * @author  Kamal
     * @apiNote This method used for generating report of client Daliy Report
     * @throws  IOException
     * @implNote Here a single method generation multiple reports of data information
     **/
	@RequestMapping(value = "/clientWorkReport", method = RequestMethod.POST)
	public String clientWorkReport(ModelMap model,HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		//getting data form session 
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> data = (ArrayList<Map<String, String>>) request.getSession(false).getAttribute("filesStatusDataReport");
		
		//generating report
		fileUtils.generateClientReport(location,request,response, data);
		
		
		return null;
	}

	@RequestMapping(value = "/qcUserLoginTime", method = RequestMethod.GET)
	public String qcUserLoginTime(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			return "error";
		
		ArrayList<Map<String, String>> files = new ArrayList<>();
		
		//getting today date 
		LocalDate today = LocalDate.now();
		String todayDate = (today).format(DateTimeFormatter.ISO_DATE);
		String date=todayDate.split("-")[2]+"-"+todayDate.split("-")[1]+"-"+todayDate.split("-")[0];
		
		//getting yesterday date 
		String yesterdayDate = (today.minusDays(1)).format(DateTimeFormatter.ISO_DATE);
		String yesterday=yesterdayDate.split("-")[2]+"-"+yesterdayDate.split("-")[1]+"-"+yesterdayDate.split("-")[0];
		
		//putting date into list of string 
		List<String> asList=new ArrayList<String>();  
		asList.add(date);
		asList.add(yesterday);
		
		//getting data from qcverifylogs table where dates match 
		List<VerifyLog> todayLoginTime = dataVerifyUserService.getTodayLoginTime(asList);
		
		//filtering login and logout time according to date 
		for (VerifyLog data : todayLoginTime) {
			
			if (data.getActivity().contains("User Login with UserId")||data.getActivity().contains("Logout : ")||data.getActivity().contains("User Logout : ")) {
				Map<String, String> map = new HashMap<>();
				map.put("userId", data.getUserId());
				
				//checking login time on today 
				if(data.getActivity().contains("User Login with UserId") && data.getDate().equals(date)) {
					map.put("LoginTime", data.getTime());
				}
				//checking logout time on yesterday
				else if((data.getActivity().contains("Logout : ") || data.getActivity().contains("User Logout : ")) && data.getDate().equals(yesterday)) {
					map.put("LogoutTime", data.getTime());
				}
				else {
					map.put("LogoutTime", "");
					map.put("LoginTime", "");
				}
					
				files.add(map);
			}
		}

		model.addAttribute("qcUserLoginTime", files);
		request.getSession(false).setAttribute("qcUserLoginTime", files);
		return "dailyReport";
	
	}
	
	@RequestMapping(value = "/qcUserLoginTimeReport", method = RequestMethod.POST)
	public String qcUserLoginTimeReport(ModelMap model,HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>>  data =(ArrayList<Map<String, String>>)request.getSession(false).getAttribute("qcUserLoginTime");
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		fileUtils.generateQcTimeReport(location,request,response,data);
		
		
		
	 return null;
	}
	
	
	
	
	
	@RequestMapping(value = "/dataInformation", method = RequestMethod.GET)
	public String dataInformation(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "dataInformation";
	}
	
	@RequestMapping(value = "/dataInformationRequest", method = RequestMethod.POST)
	public String dataInformationRequest(ModelMap model, @RequestParam String district, @RequestParam String subDistrict,@RequestParam String selectChoice,
			HttpServletRequest request, HttpServletResponse response) {
	
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		
		
		if (selectChoice.equals("VolumeNoByYear")) {
			ArrayList<Map<String, String>> map = checkService.getVolumesByDistrictAndSubDistirct(district, subDistrict);
			if (!map.isEmpty() && map.size() != 0) {
				model.addAttribute("VolumesData", map);
				model.addAttribute("district", district);
				model.addAttribute("subDistrict", subDistrict);
			}
			
			request.getSession(false).setAttribute("VolumeDataInformation", map);
		}
		else if(selectChoice.equals("DocumentNo")) {
			ArrayList<Map<String, String>> documentNo = checkService.getDeedByDistrictAndSubDistrict(district, subDistrict);
			if (!documentNo.isEmpty() && documentNo.size() != 0) {
				model.addAttribute("DocumentData", documentNo);
				
			}
		}
		else if(selectChoice.equals("DateOfRegistration")) {
			ArrayList<Map<String, String>> dateOfRegistrationData=checkService.getDateOfRegistrationByDistrictAndSubDistrict(district,subDistrict);
			if (!dateOfRegistrationData.isEmpty() && dateOfRegistrationData.size() != 0) {
				model.addAttribute("DateOfRegistrationData", dateOfRegistrationData);
				
			}
		}
		else if(selectChoice.equals("VerifiedBy")) {
			ArrayList<Map<String, String>> verifiedBy=checkService.getVerifiedByDistrictAndSubDistrict(district,subDistrict);
			if (!verifiedBy.isEmpty() && verifiedBy.size() != 0) {
				model.addAttribute("verfiedByData", verifiedBy);
				request.getSession(false).setAttribute("verifiedData", verifiedBy);
			}
		}
		else if(selectChoice.equals("UploadedData")) {
			ArrayList<Map<String, String>> uploadedData=checkService.getUploadedDataDistrictAndSubDistrict(district,subDistrict);
			if (!uploadedData.isEmpty() && uploadedData.size() != 0) {
				model.addAttribute("uploadedData", uploadedData);
				request.getSession(false).setAttribute("uploadedData", uploadedData);
			}
		}
			
		request.getSession(false).setAttribute("districtDataInformation", district);
		request.getSession(false).setAttribute("subDistrictDataInformation", subDistrict);
	
		
		return "dataInformation";

	}
	
	
	/**
     * @author  Kamal
     * @param   status as string
     * @apiNote This method used for generating report of data Information
     * @throws  IOException
     * @implNote Here a single method generation multiple reports of data information
     **/
	@RequestMapping(value = "/generateReportDataInformation", method = RequestMethod.POST)
	public String generateReportDataInformation(ModelMap model,HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		
		//getting district and subDistrict from session
		String district=(String)request.getSession(false).getAttribute("districtDataInformation");
		String subDistrict=(String)request.getSession(false).getAttribute("subDistrictDataInformation");
		
		//getting volumes list data from session
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>>  Volumes=(ArrayList<Map<String, String>>)request.getSession(false).getAttribute("VolumeDataInformation");
		
		
		//getting status from @param
		@SuppressWarnings("unchecked")
		List<String> VolumeByYearsReport=(List<String>)request.getSession(false).getAttribute("VolumeByYearReport");
		String status = request.getParameter("status");
		String VolumeYear=(String) request.getSession(false).getAttribute("VolumeYear");
		
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		//checking status accordingly
		if(status.equals("VolumesData")) {
			lotsfileUtils.generateReportVolumes(location,request,response,Volumes,district,subDistrict);
		}
		else if(status.equals("DocumentData")){
			 ArrayList<Map<String, String>> documentNo = checkService.getDeedByDistrictAndSubDistrictWithOutLimit(district, subDistrict);
		     lotsfileUtils.generateReportDoucments(location,request,response,documentNo,subDistrict);
		}
		else if(status.equals("DateOfRegistrationData")) {
			 ArrayList<Map<String, String>> dateOfRegistrationData = checkService.getDateOfRegistrationByDistrictAndSubDistrictNoLimit(district, subDistrict);
		     lotsfileUtils.generateReportDateOfRegistration(location,request,response,dateOfRegistrationData,district,subDistrict);
		}
		else if(status.equals("verifiedData")) {
			ArrayList<Map<String, String>> verifiedBy=checkService.getVerifiedByDistrictAndSubDistrict(district,subDistrict);
			lotsfileUtils.generateReportVerifiedData(location,request,response,verifiedBy,district,subDistrict);
		}
		else if(status.equals("uploadedData")) {
			 ArrayList<Map<String, String>> uploadedData = checkService.getUploadedDataByDistrictAndSubDistrictNoLimit(district, subDistrict);
		     lotsfileUtils.generateReportUploadedData(location,request,response,uploadedData,district,subDistrict);
		}
		else if(status.equals("VolumeByYearData")) {
			lotsfileUtils.generateReportVolumesYearWise(location,request,response,VolumeByYearsReport,district,subDistrict,VolumeYear);
		}
		
		return null;
	}
	
	
	@RequestMapping(value = "/VolumeRequestByYear", method = RequestMethod.GET)
	public String VolumeRequestByYear( @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict,@RequestParam("Year") String year, ModelMap model, HttpServletRequest request) {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		
		if(year.contains("=")) 
			year = year.substring(0, year.indexOf("="));
		
		
		List<String> Volumes=checkService.getTotalVolumesByYear(district,subDistrict,year);
		
		if (!Volumes.isEmpty() && Volumes.size() != 0) {
			model.addAttribute("VolumeByYearData", Volumes);
			model.addAttribute("district", district);
			model.addAttribute("subDistrict", subDistrict);
		}
		
		request.getSession(false).setAttribute("VolumeByYearReport", Volumes);
		request.getSession(false).setAttribute("VolumeYear", year);
		
		return "dataInformation";
	}
	
	//Generating Client Report
	@RequestMapping(value = "/clientReport", method = RequestMethod.GET)
	public String clientReport(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
	
		return "check/clientReport";
	}
	
	
	//add by kamal 
	//date:- 14-03-2023
	//getting client work count by date 
	@RequestMapping(value = "/clientWorkReportByDate", method = RequestMethod.GET)
	public String clientWorkReportByDate(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			return "error";
			
			return "clientWorkByDates";
	
	}
	
	// add by kamal
	// date:- 14-03-2023
	// getting client work count by date
	@RequestMapping(value = "/clientWorkReportBetweenDates", method = RequestMethod.POST)
	public String logs(ModelMap model, HttpServletRequest request, @RequestParam String toDate,
			@RequestParam String fromDate) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		toDate = formatQueryDate(toDate);
		fromDate = formatQueryDate(fromDate);

		ArrayList<String> allDistricts = commonService.getAllDistricts();
		List<Map<String, String>> records = checkService.getFileCountsBetweenDates(allDistricts, toDate, fromDate);

		// sort data
		records.sort((e1, e2) -> e1.get("district").compareTo(e2.get("district")));
		
		//putting data into session 
		request.getSession(false).setAttribute("clientWorkDataSession", records);
		
		/*
		 * for (String district : allDistricts) { ArrayList<String> subDistricts =
		 * commonService.getAllSubDistrictByDistrict(district); for (String subDistrict
		 * : subDistricts) { Map<String, String> map = new HashMap<>();
		 * map.put("district", district); map.put("subDistrict", subDistrict);
		 * map.put("RemainingFiles", checkService.getTodayRemainingFiles(district,
		 * subDistrict)); map.put("ApprovedFiles",
		 * checkService.getApprovedFilesBetweenDates(district, subDistrict, toDate,
		 * fromDate)); map.put("RejectedFiles",
		 * checkService.getRejectedFilesBetweenDates(district, subDistrict, toDate,
		 * fromDate)); data.add(map); }
		 * 
		 * }
		 */

		model.addAttribute("clientWorkData", records);
		

		return "clientWorkByDates";
	}

	
	
	
	/**
	 * @author @Kamal
	 * @throws ParseException
	 * @since  13-03-2023
	 * @apiNote download Client wise total count
	 */
	@SuppressWarnings("unchecked")
	@GetMapping("clinetWorkReprotByDates")
	public ResponseEntity<InputStreamResource> clinetWorkReprotByDates(HttpServletRequest request,
			HttpServletResponse response) throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		//getting data from session
				@SuppressWarnings("unchecked")
				ArrayList<Map<String, String>>  data =(ArrayList<Map<String, String>>)request.getSession(false).getAttribute("clientWorkDataSession");
		

		InputStreamResource file = new InputStreamResource(checkService.ClientWorkReportBetweenDates(data));
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=WorkReport.xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);
	}
	
	

	// for making simple date into query date format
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
	
	
}

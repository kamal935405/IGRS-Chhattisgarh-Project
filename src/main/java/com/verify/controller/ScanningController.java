package com.verify.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.controllers.CommonController;
import com.ak.controllers.ModelInitializer;
import com.ak.modals.Users;
import com.ak.services.ClientDataService;
import com.ak.services.CommonService;
import com.ak.services.UserService;
import com.verify.service.FreezeActivitesService;
import com.verify.service.ScanningService;

/**
 * @author @Ankush
 * @since 23-11-2022
 * @apiNote Track daily progress/scanning data and its related information
 * 
 */

@Controller
public class ScanningController {

	@Autowired
	private ModelInitializer modelInitializer;

	@Autowired
	private ScanningService scanningService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CommonService commonService;
	
	
	@Autowired
	private ClientDataService clientDataService;
	
	
	@Autowired
	private FreezeActivitesService freezeActivitesService;
	
	@Autowired
	private CommonController commonController;

	/**
	 * @author @Ankush
	 * @since 23-11-2022
	 * @return daily progress/scanning view
	 * @throws ParseException
	 */

	@GetMapping("dailyScanningReport")
	public String dailyScanningReport(HttpServletRequest request, HttpServletResponse response, ModelMap map)
			throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

       //getting user details 
        Users userDetails = userService.getUserDetails(uId);
        
        
        List<Map<String, String>> findScanningDataWithMonth = new ArrayList<Map<String, String>>();
		
		/// get monthly report
        if(uId.equals("root") || uId.equals("CHIPS") || uId.equals("IGRS") ) {
          findScanningDataWithMonth = scanningService.findScanningDataWithMonth();
        }
        else { 
		  findScanningDataWithMonth = scanningService.findScanningDataWithMonth(userDetails);
        }
		request.getSession(false).setAttribute("monthlyData", findScanningDataWithMonth);

		return "dailyScanningReport";
	}
	
	
	
	//@Update by :-Kamal
	//Client Requirement
	@GetMapping("currentMonthStatus")
	public String currentMonthStatus(HttpServletRequest request, HttpServletResponse response, ModelMap map)
			throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		// getting user details
		Users userDetails = userService.getUserDetails(uId);

        List<Map<String, String>> findScanningDataWithMonth = new ArrayList<Map<String, String>>();
		
		/// get monthly report
        if(uId.equals("root") || uId.equals("CHIPS") || uId.equals("IGRS") ) {
          findScanningDataWithMonth = scanningService.findScanningDataWithCurrentMonth();
        }
        else { 
		  findScanningDataWithMonth = scanningService.findScanningDataWithCurrentMonth(userDetails);
        }
		
		/*
		 * if
		 * 
		 * List<Map<String, String>> findScanningDataWithMonth = scanningService
		 * .findScanningDataWithCurrentMonth(userDetails);
		 */

		request.getSession(false).setAttribute("monthlyData", findScanningDataWithMonth);

		return "dailyScanningReport";
	}
	
	
	
	
	
	

	/**
	 * @author @Ankush
	 * @since 24-11-2022
	 * @apiNote retrieve daily progress data
	 */

	@GetMapping("dailyProgress")
	@ResponseBody
	public List<Map<String, String>> dailyScanning(HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		// find the data
		List<Map<String, String>> data = scanningService.findScanningDataByUserID(uId);

		// sort data
		data.sort((e1, e2) -> e1.get("district").compareTo(e2.get("district")));

		request.getSession(false).setAttribute("dailyProgressData", data);

		return data;
	}

	/**
	 * @author @Ankush
	 * @since 24-11-2022
	 * @apiNote download CSV Header Template for uploading scanning data
	 */
	@GetMapping("downloadScanningReportHeader")
	public ResponseEntity<InputStreamResource> downloadHeader(HttpServletRequest request,
			HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;
		InputStreamResource file = new InputStreamResource(scanningService.downloadScanningHeaderTemplate());
		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ScanningTemplate.csv")
				.contentType(MediaType.parseMediaType("application/csv")).body(file);
	}

	/**
	 * @author @Ankush
	 * @since 24-11-2022
	 * @apiNote upload CSV file for scanning report
	 */

	@PostMapping("dailyScanningUpload")
	public String dailyScanningReport1(HttpServletRequest request, HttpServletResponse response,
			@RequestParam MultipartFile csvFile, RedirectAttributes redirectAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (scanningService.hasCSVFormat(csvFile)) {
			StringBuffer hasError = scanningService.saveCSVFile(csvFile, request);
			if (hasError == null || hasError.length() == 0) {
				String message = "Uploaded the file successfully: " + csvFile.getOriginalFilename();
				redirectAttributes.addFlashAttribute("msg", message);
			} else {
				String message = "Uploaded the file: " + csvFile.getOriginalFilename() + " with some Erorr";
				redirectAttributes.addFlashAttribute("msg", message);
				System.out.println(hasError);
			}

		} else {
			redirectAttributes.addFlashAttribute("msg", "Please Select Valid CSV File");
		}
		return "redirect:dailyScanningReport";
	}

	/**
	 * @author @Ankush
	 * @throws ParseException
	 * @since 25-11-2022
	 * @apiNote download Daily Progress Report format of excel
	 */
	@SuppressWarnings("unchecked")
	@GetMapping("downloadMonthlyProgressReport")
	public ResponseEntity<InputStreamResource> downloadDailyProgress(HttpServletRequest request,
			HttpServletResponse response) throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;
		
		//getting user details 
		Users userDetails = userService.getUserDetails(uId);
		

		List<Map<String, String>> monthlyData = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("monthlyData");

		/**
		 * @apiNote if data not found in session then data fetch manually
		 */
		if (monthlyData == null)
			monthlyData = scanningService.findScanningDataWithMonth(userDetails);

		InputStreamResource file = new InputStreamResource(scanningService.downloadDailyProgressReport(monthlyData));
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=MonthlyProgressReport.xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);
	}
	
	
	/**
	 * @author @Kamal
	 * @since 13-02-2023
	 * @apiNote showing data district and subDistrict wise
	 */
	@RequestMapping(value = "/getDetailMonthWise", method = RequestMethod.GET)
	public String getDetailMonthWise(@RequestParam("firstDate") String firstDate,
			@RequestParam("secondDate") String secondDate, @RequestParam("monthName") String monthName, ModelMap model,
			HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		// getting user details
		ArrayList<String> allDistricts = commonService.getAllDistricts(uId);
		ArrayList<String> allSubDistrict = new ArrayList<String>();
		

		List<Map<String, String>> monthlyWiseData = new ArrayList<Map<String, String>>();

		// current month data
		if (monthName.equals("Current Month-2023")) {
			SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
			Date date = new Date();
			secondDate = formatter.format(date);
			
			//first date of current month is the last date of freeze Activity
			List<String> allDates = freezeActivitesService.allActivitiesHistoryDates();
            firstDate = allDates.get(allDates.size()-1);
			
			/*
			 * // getting first date of current month String[] split =
			 * formatter.format(date).split("-"); firstDate = "01" + "-" + split[1] + "-" +
			 * split[2];
			 */
			
			for (String district : allDistricts) {
				allSubDistrict = commonService.getAllSubDistrictByUserId(uId, district);
			}

			if(uId.equals("IGRS") || uId.equals("CHIPS") || uId.equals("root")) {
				monthlyWiseData = commonService.getFileCountBetweenDates(firstDate, secondDate, allDistricts,uId);
			}
			else {
			monthlyWiseData = commonService.getFileCountBetweenDates(firstDate, secondDate, allDistricts,
					allSubDistrict);
			}
		} else {

			// getting monthly wise all district data
			if (uId.equals("IGRS") || uId.equals("CHIPS") || uId.equals("root")) {
				monthlyWiseData = scanningService.getMonthlyWiseAllDistrictData(firstDate, secondDate);

			} else if (uId.contains("sruser") || uId.contains("DistrictAdmin")) {
				
				for (String district : allDistricts) {
					allSubDistrict = commonService.getAllSubDistrictByUserId(uId, district);
				}
				monthlyWiseData = scanningService.getMonthlyWiseData(firstDate, secondDate, allDistricts,
						allSubDistrict);
			}
		}
		
		
		//sorting District wise 
		Collections.sort(monthlyWiseData, (Map<String, String> m1, Map<String, String> m2) -> m1
				.get("district").compareTo(m2.get("district")));
		
		
		model.addAttribute("monthlyWiseData", monthlyWiseData);
		model.addAttribute("monthName", monthName);
		
		request.getSession(false).setAttribute("monthlyWiseDataSession", monthlyWiseData);
		request.getSession(false).setAttribute("monthNameSession", monthName);
		
		return "dailyScanningReport";
	}
	
	
	
	/**
	 * @author @Kamal
	 * @throws ParseException
	 * @since 25-11-2022
	 * @apiNote download Monthly Wise All District Data 
	 */
	@SuppressWarnings("unchecked")
	@GetMapping("monthlyWiseAllDistrictReport")
	public ResponseEntity<InputStreamResource> monthlyWiseAllDistrictReport(HttpServletRequest request,
			HttpServletResponse response) throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		List<Map<String, String>> monthlyWiseData=(List<Map<String, String>>)request.getSession(false).getAttribute("monthlyWiseDataSession");
		String monthName=(String)request.getSession(false).getAttribute("monthNameSession");

		InputStreamResource file = new InputStreamResource(scanningService.downloadMonthlyWiseReport(monthlyWiseData,monthName));
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+monthName+"AllDistrictDataReport.xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);
	}
	
	
	
	/**
	 * @author @Kamal
	 * @since  15-02-2023
	 * @apiNote showing data district and subDistrict wise 
	 */
	@RequestMapping(value = "/getDetailSubDistrictWise", method = RequestMethod.GET)
	public String getDetailSubDistrictWise(@RequestParam("firstDate") String firstDate,@RequestParam("secondDate") String secondDate,@RequestParam("subDistrict") String subDistrict,@RequestParam("totalApproveIGRS") String totalApproveIGRS
			,@RequestParam("district") String district,ModelMap model, HttpServletRequest request) {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;
		
		List<Map<String, String>> clientWiseData = new ArrayList<Map<String, String>>();
		
		// for filtering sr and dr users only
		ArrayList<String> users = new ArrayList<String>();
		
		ArrayList<String> allUsersBySubDistrict = commonService.getAllUsersBySubDistrict(subDistrict);
		for(int i=0;i<allUsersBySubDistrict.size();i++) {
			if(allUsersBySubDistrict.get(i).contains("sruser")|| allUsersBySubDistrict.get(i).contains("DistrictAdmin") || allUsersBySubDistrict.get(i).contains("AdminSubRegistrar") || allUsersBySubDistrict.get(i).contains("sruser-VolumeApproved")) {
				users.add(allUsersBySubDistrict.get(i));
			}
		}
		
		
		firstDate = commonController.formatQueryDate(firstDate);
		secondDate = commonController.formatQueryDate(secondDate);
		
		if(uId.contains("sruser")) {
		 clientWiseData = commonService.getCountFileClientForSrOnly(uId,subDistrict,district,firstDate,secondDate);
		}
		else {
		 clientWiseData=commonService.getCountFileClientMonthWise(users,subDistrict,district,firstDate,secondDate,totalApproveIGRS,uId);
		}
		
		//putting client wise data 
		request.getSession(false).setAttribute("clientWiseDataSession", clientWiseData);
		
		//putting data into Daliy Scanning Report Page
		@SuppressWarnings("unchecked")
		List<Map<String, String>> monthlyWiseData=(List<Map<String, String>>)request.getSession(false).getAttribute("monthlyWiseDataSession");
		
		//getting month name from session 
		String monthName=(String)request.getSession(false).getAttribute("monthNameSession");
		
		model.addAttribute("clientWiseData", clientWiseData);
		model.addAttribute("monthlyWiseData", monthlyWiseData);
		model.addAttribute("monthName", monthName);
		
		return "dailyScanningReport";
	}
	
	
	
	/**
	 * @author @Kamal
	 * @since  06-03-2023
	 * @apiNote showing client work report 
	 */
	@RequestMapping(value = "/getDetailUserIdWise", method = RequestMethod.GET)
	public String getDetailUserIdWise(@RequestParam("firstDate") String firstDate,@RequestParam("secondDate") String secondDate,@RequestParam("subDistrict") String subDistrict
			,@RequestParam("district") String district,@RequestParam("userid") String UserId,ModelMap model, HttpServletRequest request) {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;
		
		List<Map<String, String>> useridWiseData = new ArrayList<Map<String, String>>();
		
		firstDate = commonController.formatQueryDate(firstDate);
		secondDate = commonController.formatQueryDate(secondDate);
		
		
		//getting client Data by User id
		useridWiseData=clientDataService.getClientDataByUserid(firstDate,secondDate,district,subDistrict,UserId);
		
		//sorting dates 
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		Collections.sort(useridWiseData, (Map<String, String> m1, Map<String, String> m2) -> LocalDate.parse(m1.get("date"), formatter)
				.compareTo(LocalDate.parse(m2.get("date"), formatter)));
		
		//putting data into model 	
		model.addAttribute("useridWiseData", useridWiseData);
		
		
		// putting data in session
		request.getSession(false).setAttribute("useridWiseDataSession", useridWiseData);
		request.getSession(false).setAttribute("clinetNameSession", UserId);
		
		
		
		//other data 
		@SuppressWarnings("unchecked")
		List<Map<String, String>> monthlyWiseData = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("monthlyWiseDataSession");

		@SuppressWarnings("unchecked")
		List<Map<String, String>> clientWiseData = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("clientWiseDataSession");
		
		//getting month name from session 
		String monthName=(String)request.getSession(false).getAttribute("monthNameSession");
		model.addAttribute("monthlyWiseData", monthlyWiseData);
		model.addAttribute("clientWiseData", clientWiseData);
		model.addAttribute("monthName", monthName);
		model.addAttribute("clinetName",UserId);
	
		return "dailyScanningReport";
	}
	
	
	/**
	 * @author @Kamal
	 * @throws ParseException
	 * @since  13-03-2023
	 * @apiNote download Client Wise Data  
	 */
	@SuppressWarnings("unchecked")
	@GetMapping("clientWiseTableDataReport")
	public ResponseEntity<InputStreamResource> clientWiseTableDataReport(HttpServletRequest request,
			HttpServletResponse response) throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		@SuppressWarnings("unchecked")
		List<Map<String, String>> clientWiseData = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("clientWiseDataSession");

		String monthName=(String)request.getSession(false).getAttribute("monthNameSession");

		InputStreamResource file = new InputStreamResource(scanningService.downloadclientWiseTableDataReport(clientWiseData,monthName));
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+monthName+"-IGRSDATA.xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);
	}
	
	
	
	
	/**
	 * @author @Kamal
	 * @throws ParseException
	 * @since  13-03-2023
	 * @apiNote download Client wise total count
	 */
	@SuppressWarnings("unchecked")
	@GetMapping("clientWiseTotalWorkReport")
	public ResponseEntity<InputStreamResource> clientWiseTotalWorkReport(HttpServletRequest request,
			HttpServletResponse response) throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		@SuppressWarnings("unchecked")
		List<Map<String, String>> useridWiseData = (List<Map<String, String>>) request.getSession(false)
				.getAttribute("useridWiseDataSession");
		
		String monthName=(String)request.getSession(false).getAttribute("monthNameSession");
		
		//getting userid from session clinetNameSession
		String clientName=(String)request.getSession(false).getAttribute("clinetNameSession");

		InputStreamResource file = new InputStreamResource(scanningService.downloadUserIdWiseDataReport(useridWiseData,monthName,clientName));
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+monthName+"-"+clientName+"-WorkReport.xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);
	}


}

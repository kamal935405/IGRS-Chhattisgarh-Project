package com.ak.controllers;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.UserBean;
import com.ak.modals.Balod;
import com.ak.modals.CommonModal;
import com.ak.modals.DocumentApproved;
import com.ak.modals.RejectFiles;
import com.ak.modals.Users;
import com.ak.modals.VolumeDetails;
import com.ak.services.CommonService;
import com.ak.services.DistrictService;
import com.ak.services.RejectFileService;
import com.ak.services.UserService;
import com.ak.utils.FileUtils;
import com.ak.utils.LotsFileUtils;
import com.ak.utils.Utils;
import com.verify.service.LotsDataService;

/*
 *	@Author
 *	Preeti Rani...
*/

@Controller
@CacheConfig
public class RetrievalController {
	@Autowired
	ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;
	@Autowired
	private UserService userService;

	@Autowired
	private DistrictService districtService;
	@Autowired
	private Utils utils;
	@Autowired
	private RejectFileService rejectFileService;
	@Autowired
	private LotsDataService lotsDataService;
	
	@Autowired
	private FileUtils fileUtils;
	@Autowired
	LotsFileUtils lotsFileUtils;
	/*
	 * Updated by:- kamal Api note:- Giving Delete button Permission to only root
	 * user change in line Date:- 07/12/2021
	 */

	/* ---------------------------------------------------------------------- */
	@RequestMapping(value = "/retrievalDashboard", method = RequestMethod.GET)
	public String retrievalDashboard(ModelMap model, HttpServletRequest request) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getView() == false)
			return "error";
		if (uId.equals("root")) {
			request.getSession(false).setAttribute("DeleteButton", "1");
		}

		return "district/retrievalDashboard";
	}

	@RequestMapping(value = "/includeRetrievePage", method = RequestMethod.GET)
	public String includeRetrievePage(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district)
			throws IOException {
		String uId = modelInitializer.getId(request);

		if (uId == null)
			return "error";

		model = modelInitializer.getSubDistrictObject(model, subDistrict);
		model.addAttribute("district", district);
		model.addAttribute("subDistrict", subDistrict);
		List<String> verifiedUser = districtService.retrieveverifiedUserByDistrictAndSubDistrict(district, subDistrict);
		model.addAttribute("verifiedUser", verifiedUser);

		/**
		 * @Update @Ankush
		 * @since 06-12-2022
		 */
		// get lots number via district and sub district
		List<String> lotsByDistrict = lotsDataService.getAllLotsNameByDistrictNameSubDistrict(district, subDistrict,
				"Retrieve");

		model.addAttribute("lots", lotsByDistrict);

		/**
		 * @update @Ankush
		 * @since 25-01-2023
		 * @apiNote add page name in session
		 */
		request.getSession(false).setAttribute("page", "Retrieve");
		return "subDistrict/retrieve";

	}

	/*-------------------------------------------------------------------------------*/
	@RequestMapping(value = "/retrieveBalod", method = RequestMethod.POST, consumes = "application/json;charset=UTF-8", produces = "application/json;charset=UTF-8")
	public @ResponseBody Map<String, ?> retrieveBalod(@RequestBody Balod balod, ModelMap model,
			HttpServletRequest request) throws IllegalAccessException, InvocationTargetException {

		String uId = modelInitializer.getId(request);
		// update by @Ankush on 14-12-2021
		if (balod.getPage().equals("retrieve")) {
			balod.setStatus("A");
		}

		try {
			if (balod.getDateOfRegistration().contains("-"))
				if (balod.getDateOfRegistration().split("-")[2].length() == 2)
					balod.setDateOfRegistration(String.join("-", balod.getDateOfRegistration().split("-")[2],
							balod.getDateOfRegistration().split("-")[1], balod.getDateOfRegistration().split("-")[0]));

		} catch (Exception ex) {
		}

		model = modelInitializer.initializeModel(model, request);
		ArrayList<String> params;
		params = utils.generateBalodParams(balod);
		// For generate report
		request.getSession(false).setAttribute("params", params);
		
		Users user = userService.getUserDetails(uId);
		model.addAttribute("userDetail", user);

		// update by @Ankush on 30-01-2023
		List<CommonModal> record;
		if (balod.getVolumeNo().endsWith("@All")) {
			balod.setVolumeNo(balod.getVolumeNo().replaceAll("@All", ""));

			record = districtService.getFileByVolumeNo(balod.getVolumeNo(), balod.getDistrict(), balod.getSubDistrict(),
					balod.getStatus());
		} else {
			record = districtService.retrieveDistrictRecords(params, balod.getSubDistrict(), balod.getStatus(),
					balod.getDistrict(), uId, true, "");
		}

		request.getSession(false).setAttribute("params", params);

		Map<String, List<?>> map = new HashMap<String, List<?>>();
		if (record.isEmpty())
			model.addAttribute("msg", "Sorry No Record was Found!");
		else {
			request.getSession(false).setAttribute("params", params);

			model.addAttribute("records", record);

			/**
			 * @update @Ankush
			 * @since 30-11-2022
			 * @apiNote retrieve comments from RejectFile Table for client user only
			 */

			List<String> fileId = record.stream().filter(e -> e != null).map(e -> e.getFileId())
					.collect(Collectors.toList());

			List<RejectFiles> allRejectFilesByverifiedBy = rejectFileService
					.getAllRejectFilesByverifiedBy(balod.getDistrict(), balod.getSubDistrict(), fileId);
			map.put("rejectData", allRejectFilesByverifiedBy);

			modelInitializer.getRights(model, request);
		}
		// 5 -> Retrieve File of
		commonService.insertLogs(uId, "5 " + balod.getDistrict() + ", SubDistrict: " + balod.getSubDistrict()
				+ " with fileId " + balod.getFileId() + ".", request);

		map.put("districtData", record);

		return map;

	}

	public ArrayList<CommonModal> retreiveBalodByFileId(String district, String subDistrict, String fileId) {
		ArrayList<CommonModal> record = districtService.retrieveDistrictRecords(district, subDistrict, fileId);
		return record;
	}

	@GetMapping("/sessionParam")
	@ResponseBody
	public Object getSessionParam(@RequestParam(name = "paramName", required = false) String paramName,
			HttpServletRequest request) {
		Object param = request.getSession(false).getAttribute(paramName);
		if (paramName == null || paramName.equals(""))
			return null;

		if (param instanceof String || param instanceof Number) {
			return param;
		} else if (param instanceof List || param instanceof ArrayList<?>) {
			// return only first index
			List<?> data = (List<?>) param;
			try {
				//
				long parseLong = Long.parseLong((String) data.get(0));
				return parseLong;
			} catch (NumberFormatException e) {
				return null;
			}
		}
		return null;
	}

	@RequestMapping(value = "/bulkApproveVolumes", method = RequestMethod.GET)
	@ResponseBody
	public String bulkApproveVolumes(@RequestParam(value = "volumeNo", required = false) String volumeNo,
			@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict, ModelMap model,
			HttpServletRequest request, HttpServletResponse response, RedirectAttributes flashAttributes)
			throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		List<String> FileIdMain = new ArrayList<>();
		List<CommonModal> list = new ArrayList<CommonModal>();

		// for putting date in lots
		String date = Utils.getDate();

		// getting file from main table using volumeNO ,District and subDistrict
        List<CommonModal> mainData = districtService.getFileByVolumeNo(volumeNo, district, subDistrict, "PNL");
		if (!CollectionUtils.isEmpty(mainData)) {
			for (CommonModal file : mainData) {

				String Filelocation = file.getLocation();
				if (Filelocation.length() >= 2) {
					FileIdMain.add(file.getFileId());
					list.add(file);
				}

			}

			if (!CollectionUtils.isEmpty(FileIdMain)) {
				// updating main table
				int i = districtService.TotalBulkApproveFile(district, subDistrict, FileIdMain, date, uId);

				// update main lots table
				//@Update Preeti -> No need
				//lotsDataMainService.updateFileIdStatusInMainLots(district, subDistrict, uId, FileIdMain);

				if (i > 0) {
					for (String fileid : FileIdMain) {
						try {
							DocumentApproved documentApproved = new DocumentApproved();
							documentApproved.setDistrict(district);
							documentApproved.setFileNum(fileid);
							documentApproved.setType(subDistrict);
							documentApproved.setUserId(uId);

							// districtService.updateFileLocation(documentApproved, path);
							districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
						} catch (Exception e) {
							System.out.println(e);
						}
					}

					// putting fileid in Main logs
					String allFileId = FileIdMain.stream().filter(e -> e != null).map(Object::toString).map(e -> e)
							.distinct().collect(Collectors.joining(","));

					commonService.insertLogs(uId, "19 " + volumeNo + "  , FileIds :-" + allFileId + " , District :- "
							+ district + " and Sub-District :- " + subDistrict, request);

					// putting verified by and verified data in generate report
					for (CommonModal data : list) {
						data.setVerifiedBy(uId+"-VolumeApproved");
						data.setVerifiedDate(date);
						data.setStatus("A");
						
					}

					fileUtils.generateVolumeApproveReport(location, request, response, list, district, subDistrict,
							volumeNo);

					flashAttributes.addFlashAttribute("msg", "File Approve...");
				}
			} else {
				flashAttributes.addFlashAttribute("msg", "file not found in location ");
				return null;
			}

		}

		return null;
	}

	@RequestMapping(value = "/volumeExport", method = RequestMethod.GET)
	@ResponseBody
	public String volumeExport(@RequestParam(value = "volumeNo", required = false) String volumeNo,
			@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict, ModelMap model,
			HttpServletRequest request, HttpServletResponse response, RedirectAttributes flashAttributes)
			throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		// getting file from main table using volumeNO ,District and subDistrict
		List<CommonModal> mainData = districtService.getFileByVolumeNoWithoutStatus(volumeNo, district, subDistrict);
		
	    for(CommonModal data:mainData) {
	    	if(!(data.getVerifiedBy().contains("sruser") || data.getVerifiedBy().contains("DistrictAdmin"))) {
	    		data.setVerifiedBy("-");
	    		data.setVerifiedDate("-");
	    	}
	    }
		
		fileUtils.generateVolumeApproveReport(location, request, response, mainData, district, subDistrict, volumeNo);

		return null;
	}
	

	//Add by :- Kamal
	//Date :- 23-03-2023
	//getting approve files in given volume no
	@RequestMapping(value = "/volumeExportRetrieve", method = RequestMethod.GET)
	@ResponseBody
	public String volumeExportRetrieve(@RequestParam(value = "volumeNo", required = false) String volumeNo,
			@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict, ModelMap model,
			HttpServletRequest request, HttpServletResponse response, RedirectAttributes flashAttributes)
			throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		List<CommonModal> mainData =  districtService.getFileByVolumeNoWithStausA(volumeNo, district, subDistrict);
		
		for(CommonModal data:mainData) {
	    	if(!(data.getVerifiedBy().contains("sruser") || data.getVerifiedBy().contains("DistrictAdmin"))) {
	    		data.setVerifiedBy("-");
	    		data.setVerifiedDate("-");
	    	}
	    }
		fileUtils.generateVolumeApproveReport(location, request, response, mainData, district, subDistrict, volumeNo);

		return null;
	}

	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/volumeTableDataExport", method = RequestMethod.GET)
	@ResponseBody
	public String volumeTableDataExport(@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict,
			@RequestParam(value = "page", required = false) String page,ModelMap model,
			HttpServletRequest request, HttpServletResponse response, RedirectAttributes flashAttributes)
			throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		// getting lotsno from session
		String year = (String) request.getSession(false).getAttribute("lotNo");

		List<String> data=new ArrayList<String>();
		List<CommonModal> mainData=new ArrayList<CommonModal>();
		
		if(page.equals("Retrieve")) {
			List<VolumeDetails> volumeDetails = (List<VolumeDetails>) request.getSession(false).getAttribute("volumeDetailsSession");
			for(VolumeDetails volume:volumeDetails) {
				if(volume.getACount()!=0) {
					data.add(volume.getVolumeNo());
				}
			}
			
		}else {
			List<VolumeDetails> volumeDetailsList=	(List<VolumeDetails>) request.getSession(false).getAttribute("totalVolumesInTable");
			data = volumeDetailsList.stream().filter(f-> f != null ).map(m-> m.getVolumeNo()).collect(Collectors.toList());
			
		}
		

		if (status.equals("volumesExport")) {
			// generating Report of total volumes
			lotsFileUtils.generateTotalVolumesReport(location, district, subDistrict, data, response, year);
		} else if (status.equals("allDeedExport")) {
			
			if(page.equals("Retrieve")) {
				// getting data from main table using volumes No for Retrieve page 
				mainData = districtService.getFileByVolumeNoWithStaus(district, subDistrict, data,"A");
			}
			else {
				// getting data from main table using volumes No
				mainData = districtService.getFileByVolumeNos(district, subDistrict, data);
			}
			// generating report of all Deed Export
			lotsFileUtils.generateAllDeedReportByYear(location, district, subDistrict, mainData, response, year);
		} else if (status.equals("totalDataExport")) {
			// getting data from main table using volumes No
			List<CommonModal> allDataExport = districtService.getAllDataByDistrictAndSubDistrict(district, subDistrict);
			// generating report of total Deed Export
			lotsFileUtils.generateAllDeedReportByYear(location, district, subDistrict, allDataExport, response, year);
		}
		return null;
	}

}

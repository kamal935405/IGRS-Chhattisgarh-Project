package com.ak.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.UserBean;
import com.ak.modals.CommonModal;
import com.ak.modals.DocumentApproved;
import com.ak.modals.VolumeDetails;
import com.ak.services.CommonService;
import com.ak.services.DistrictService;
import com.ak.services.LotsDataMainService;
import com.ak.services.VolumeSequenceService;
import com.ak.utils.LotsFileUtils;
import com.ak.utils.Utils;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.service.LotsDataService;
import com.verify.service.MasterAndPercentageService;

/**
 *
 * @author Preeti Rani
 * @since 21-06-2022
 * @apiNote This controller used for Lots Data management of files
 *
 */

@Controller
public class LotsDataMainController {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	private LotsDataMainService lotsDataMainService;

	@Autowired
	private MasterAndPercentageService materAndPercentageService;

	@Autowired
	private CommonService commonService;

	@Autowired
	Utils utils;

	@Autowired
	private DistrictService districtService;

	@Autowired
	LotsFileUtils lotsFileUtils;

	@Autowired
	LotsDataService lotsDataService;

	@Autowired
	private VolumeSequenceService volumeSequenceService;

	/**
	 *
	 * @author Preeti Rani
	 * @apiNote This method used for retrieve File Details on dash-board by Lots No
	 *          and call on jsp
	 * @update This method used for retrieve volumes Details on dash-board by Lots
	 *         No and call on jsp
	 *
	 */

	@RequestMapping(value = "/retrieveFilesByLotsNo", method = RequestMethod.GET)
	@ResponseBody
	public Map<String, Object> retrieveLotsNo(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("lotsNo") String lotsNo,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("status") String status) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = modelInitializer.getId(request);

		request.getSession(false).setAttribute("lotsSubDistrict", subDistrict);
		request.getSession(false).setAttribute("lotsDistrict", district);
		request.getSession(false).setAttribute("lotNo", lotsNo);

		if (uId == null)
			return Collections.emptyMap();

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		if (uId.equals("root")) {
			model.addAttribute("deleteButton", "1");
		}

		// @Update Preeti -> Client Requirement
		String lotsNum = lotsNo.replace("-", "");

		// client requirement
		Map<String, String> counts = materAndPercentageService.retrieveQcLotsByNameFromMastarTable(district,
				subDistrict, lotsNum);

		List<String> volumeList = new ArrayList<>(); 
		
		/* 
		* @means volumeList -> minVolume and maxVolume
		*
		*
		*/
		List<VolumeDetails> volumeDetails = new ArrayList<>();

		// check volume Sequence is uploaded or NOT
		volumeList = volumeSequenceService.getVolumeByYearAndSubDistrict(lotsNum, district, subDistrict);
		
		if (volumeList == null || volumeList.isEmpty()) {
			// volume Sequence no found
			// get volumeNo from main table by year
			volumeList = lotsDataMainService.getFileDetailsByYears(district, subDistrict, lotsNum, status);
		}

		// search data via volume
				volumeDetails = lotsDataMainService.getVolumeDestailsByVolume(district, subDistrict, volumeList, status);


		request.getSession(false).setAttribute("totalVolumesInTable", volumeDetails);
		request.getSession(false).setAttribute("volumeDetailsSession", volumeDetails);
		// @Update Preeti -> Client Requirement
		Map<String, Object> map = new HashMap<>();
		if (volumeList == null || volumeList.isEmpty())
			counts.put("msg", "Sorry ! Some Deed are missing/not Quality Check, We are searching/testing now...");
		else {
			counts.put("msg", "-");

			// showing Bulk Approve Button For client only
			if (user.getVerify())
				counts.put("BulkApproveButton", "1");

			map.put("volumeDestailsList", volumeDetails);
		}
		map.put("counts", counts);
		return map;
	}

	/* create by @Ankush */
	// API-NOTE @ get list of All Lots Number via District and Sub-District
	// required parameter's are district and Sub-District
	@GetMapping("/getHelpForLotNumber")
	@ResponseBody
	public List<String> getHelpForLotNumber(@RequestParam(name = "district") String district,
			@RequestParam(name = "subDistrict") String subDistrict) {

		if (district.contains("("))
			district = district.substring(0, district.lastIndexOf("("));

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		return lotsDataMainService.getAllLotsNameByDistrictNameSubDistrict(district, subDistrict, "");

	}

	/* create by @Ankush */
	// API-NOTE @
	// required parameter's are district and Sub-District
	@RequestMapping(value = "/retrieveLotsNo", method = RequestMethod.GET)
	public @ResponseBody List<MasterAndPercentagerAccessBean> retrieveLotsNo(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("page") String page) {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		// update by kamal client requirements
		// date :- 13-01-2023

		// getting data from lots percentage table
		List<MasterAndPercentagerAccessBean> lotsPercentageDetails = materAndPercentageService.getTrackSubDistrict(uId,
				district, subDistrict, page);

		lotsPercentageDetails.removeIf(t -> t.getYear().equals("OTHER"));
		// updata by kamal client requirment
		// changing percentageIgrs to floats
		for (MasterAndPercentagerAccessBean data : lotsPercentageDetails) {
			// putting string in double value in percentage
			data.setPercentageIgrs(String.valueOf(String.format("%.2f", Float.parseFloat(data.getPercentageIgrs()))));

		}

		/* lotsPercentageDetails.get(0).getLotsId(); */

		/*
		 * // update by @Ankush on 26-06-2022 ArrayList<Map<String, String>> lotsDetails
		 * = lotsDataMainService.retrieveLotsNoWithQC(district, subDistrict,
		 * page,user.getVerify());
		 */

		request.getSession(false).setAttribute("lotsPercentageDetails", lotsPercentageDetails);

		return lotsPercentageDetails;
	}

	@RequestMapping(value = "/totalBulkApprove", method = RequestMethod.GET)
	@ResponseBody
	public String totalBulkApprove(@RequestParam(value = "lotNo", required = false) String lotNo,
			@RequestParam(value = "district", required = false) String district,
			@RequestParam(value = "subDistrict", required = false) String subDistrict, ModelMap model,
			HttpServletRequest request, HttpServletResponse response, RedirectAttributes flashAttributes)
			throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		List<String> fileIdMainLotsWise = new ArrayList<>();
		List<CommonModal> list = new ArrayList<CommonModal>();

		String date = Utils.getDate();

		if (subDistrict == null && district == null && lotNo == null) {
			subDistrict = (String) request.getSession(false).getAttribute("lotsSubDistrict");
			district = (String) request.getSession(false).getAttribute("lotsDistrict");
			lotNo = (String) request.getSession(false).getAttribute("lotNo");

		}

		// getting all remaining files
		List<String> fileIdList = lotsDataMainService.getFileListBylots(uId, district, subDistrict, lotNo);

		// From main database
		List<CommonModal> data = lotsDataMainService.getFileDetailsByFileId(uId, fileIdList, district, subDistrict);

		// getting fileid

		if (!CollectionUtils.isEmpty(data)) {
			for (CommonModal file : data) {

				String Filelocation = file.getLocation();
				if (!(Filelocation.length() >= 2 || Filelocation.equals("-"))) {
					fileIdMainLotsWise.add(file.getFileId());
					list.add(file);
				}

			}
			if (!CollectionUtils.isEmpty(fileIdMainLotsWise)) {
				// updating main table
				int i = districtService.TotalBulkApproveFile(district, subDistrict, fileIdMainLotsWise, date, uId);

				// update main lots table
				lotsDataMainService.updateFileIdStatusInMainLots(district, subDistrict, uId, fileIdMainLotsWise);

				if (i > 0) {
					for (String fileid : fileIdMainLotsWise) {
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

					commonService.insertLogs(uId, "18 " + uId + "  and No of Files :-" + i + " and lotNo :- " + lotNo
							+ " and District :- " + district + " and Sub-District :- " + subDistrict, request);

					lotsFileUtils.generateLotsBulkApproveReport(location, request, response, list, district,
							subDistrict, lotNo);

					flashAttributes.addFlashAttribute("msg", "File Approve...");

				}
			} else {
				flashAttributes.addFlashAttribute("msg", "file not found in location ");
				return null;
			}
		} else {
			/*
			 * lotsFileUtils.generateLotsBulkApproveReport(location, request, response,
			 * data, district, subDistrict, lotNo);
			 */

			flashAttributes.addFlashAttribute("msg", "Data Not Found ");
			return null;
		}

		return null;
	}

}

package com.verify.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.controllers.ModelInitializer;
import com.ak.controllers.RetrievalController;
import com.ak.modals.CommonModal;
import com.ak.services.CommonService;
import com.ak.utils.LotsFileUtils;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.service.LotsDataService;
import com.verify.service.MasterAndPercentageService;

/**
 *
 * @author Preeti Rani
 * @since 16-06-2022
 * @apiNote This controller used for Lots Data management of files
 *
 */

@Controller
public class LotsDataController {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	private RetrievalController retrievalController;

	@Autowired
	private LotsDataService lotsDataService;

	@Autowired
	private CommonService commonService;

	@Autowired
	private MasterAndPercentageService masterAndPercentageService;

	/**
	 *
	 * @author Preeti Rani
	 * @apiNote This method used for retrieve Lots No on dash-board by district and
	 *          subDistrict and userId and call on jsp
	 *
	 */

	@RequestMapping(value = "/retreiveBalodByLots", method = RequestMethod.GET)
	public @ResponseBody ArrayList<CommonModal> retreiveBalodByLots(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, @RequestParam("lotsNo") String lotsNo,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		List<String> fileListBylots = lotsDataService.fileListBylots(lotsNo);

		ArrayList<CommonModal> record = new ArrayList<CommonModal>();
		for (String fileId : fileListBylots)
			record = retrievalController.retreiveBalodByFileId(district, subDistrict, fileId);
		request.getSession(false).setAttribute("lotsDetailsParams", record);

		return record;
	}

	@RequestMapping(value = "/generateLotsReports", method = RequestMethod.POST)
	public String generateLotsReports(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {
		String uId = modelInitializer.getId(request);
		String subDistrict = request.getParameter("subDistrict1");
		String district = request.getParameter("district1");
		String locations = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		@SuppressWarnings("unchecked")
		List<MasterAndPercentagerAccessBean> params = (List<MasterAndPercentagerAccessBean>) request.getSession(false)
				.getAttribute("lotsPercentageDetails");

		LotsFileUtils.generateLotsReports(params, subDistrict, district, uId, locations, response);

		// 8 -> Generated Report of district:
		commonService.insertLogs(uId, "8 " + district + " and subdistrict: " + subDistrict, request);
		return null;
	}

	/*
	 * public void updateFileIdStatus(String fileId, String status, String uId,
	 * String district) { lotsDataService.updateFileIdStatus(fileId, status, uId,
	 * district); }
	 */
	@GetMapping("refreshPercentage")
	public String refreshLotsPercentage(@RequestParam(name = "emptyTable", required = false) String emptyTable,
			HttpServletRequest request) {
		String id = modelInitializer.getId(request);
		if (id == null)
			return "error";

		if (emptyTable != null && emptyTable.equalsIgnoreCase("YES"))
			masterAndPercentageService.deleteAllData();

		masterAndPercentageService.RefreshMasterAndLotsPercenTageDataTable();
		return "redirect:/trackigrs";

	}

}

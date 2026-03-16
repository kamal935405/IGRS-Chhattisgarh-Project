package com.ak.controllers;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ak.services.TempDataService;

/**
 * @author @Ankush
 * @since 07-10-2022
 *
 */

@Controller
public class TempDataController {

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private TempDataService tempDataService;

	@GetMapping("/createtempData")
	public String createTempData(ModelMap map, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		this.tempDataService.createTempData();

		map.addAttribute("msg", "Success");
		return "tempDataPage";
	}

	@GetMapping("increase")
	@ResponseBody
	public String increaseTempData(@RequestParam String district, @RequestParam String subDistrict,
			@RequestParam Integer pages, HttpServletRequest request) throws Exception {
		String uId = modelInitializer.getId(request);
		if (uId == null || !uId.equals("root"))
			throw new Exception("Invalid User");

		String increasePages = this.tempDataService.increasePages(district, subDistrict, pages);

		return "Total Increase = " + increasePages;
	}

	//
	@GetMapping("syncTable")
	@ResponseBody
	public String syncTable(@RequestParam String district, @RequestParam(required = false) String subDistrict,
			HttpServletRequest request) throws Exception {
		String uId = modelInitializer.getId(request);
		if (uId == null || !uId.equals("root"))
			throw new Exception("Invalid User");

		String increasePages = this.tempDataService.syncTempTable(district, subDistrict);

		return "Total Increase = " + increasePages;
	}

	@GetMapping("/totalSum")
	public long tempDataTotalSumWithDistrict(@RequestParam String district, @RequestParam String subDistrict,
			HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return -1;

		return this.tempDataService.totalSumBySubdistrict(district, subDistrict);
	}

	@GetMapping(value = "/tempDataPage")
	public String tempDataPage(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "tempDataPage";
	}

	@GetMapping("generateTempDataReport")
	@ResponseBody
	public void generateReport(HttpServletResponse response, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return;
		this.tempDataService.generateTempReport(response);
	}

}

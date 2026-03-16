package com.ak.controllers;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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

import com.ak.services.DailyProgressReportService;

@Controller
public class DailyProgressReportController {

	
	@Autowired
	private ModelInitializer modelInitializer;

	
	@Autowired
	private DailyProgressReportService dailyProgressReportService;
	

	
	@GetMapping("dailyProgressReport")
	public String dailyProgressReport(HttpServletRequest request, ModelMap modelMap) {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		
		ArrayList<Map<String, String>>[] dailyData = dailyProgressReportService.getDailyProgressReportData(uId, request);

		
		//putting data into session
		request.getSession(false).setAttribute("dailyProgressReportSession", dailyData);
		
		modelMap.addAttribute("dailyProgressData", dailyData[0]);
		return "dailyProgressReport";
	}
	
	/**
	 * @author @Kamal
	 * @throws ParseException
	 * @since  21-03-2023
	 * @apiNote Download Daily Progress Report
	 */
	@SuppressWarnings("unchecked")
	@GetMapping("downloadDailyProgressReport")
	public ResponseEntity<InputStreamResource> downloadDailyProgressReport(HttpServletRequest request,
			HttpServletResponse response) throws ParseException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;
	
		//getting data from session
		
		ArrayList<Map<String, String>>[] dailyData =  (ArrayList<Map<String, String>>[]) request.getSession(false).getAttribute("dailyProgressReportSession");
		
		//getting current day date
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
		Date date = new Date();
		String currentDate = formatter.format(date);
		
		InputStreamResource file = new InputStreamResource(dailyProgressReportService.downloadDailyProgressReport(dailyData[0],dailyData[1]));
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=DailyProgressReport-"+currentDate+".xls")
				.contentType(MediaType.parseMediaType("application/excel")).body(file);
	}
	
	
	
	
}

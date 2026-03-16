package com.ak.controllers;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public class ClientReportController {

	@Autowired
	private ModelInitializer modelInitializer;
	
	//Generating Client Report
		@RequestMapping(value = "/clientReport", method = RequestMethod.GET)
		public String clientReport(ModelMap model, HttpServletRequest request) {
			String uId = modelInitializer.getId(request);
			if (uId == null)
				return "error";
		
			return "check/clientReport";
		}
}

package com.ak.controllers;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.ak.modals.CommonModal;
import com.ak.services.QueriesRunService;

@Controller
public class QueriesRunController {
	
	@Autowired
	private ModelInitializer modelInitializer;
	
	@Autowired
	private QueriesRunService queriesRunService;

	@RequestMapping(value = "/sqlRunForm", method = RequestMethod.POST)
	public String sqlRunForm(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			return "error";
		
		List<String> tablesName= queriesRunService.getAllTablesName();
				model.addAttribute("tablesName", tablesName);	
			return "dailyReport";
	
	}
	
	@RequestMapping(value = "/getSqlRunForm", method = RequestMethod.POST)
	public String getSqlRunForm(ModelMap model, HttpServletRequest request,
			 @RequestParam("tableName") String tableName, 
			 @RequestParam("query") String query) {

		
		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			return "error";
		
		List<String> tablesName= queriesRunService.getAllTablesName();
		model.addAttribute("tablesName", tablesName);	
		
		if (query.contains(tableName)) {
			//Condition for select and * queries
			if ((query.contains("Select") || query.contains("select")) && query.contains("*")) {
				List<CommonModal> dataList = new ArrayList<CommonModal>();
				dataList = queriesRunService.runQuery(tableName, query);
				model.addAttribute("dataList", dataList);	
			}
			else
			//condition for select with column
			 if (query.contains("Select") || query.contains("select")) {
				 List<String>  data=queriesRunService.runQueryForSingleValue(tableName, query);
				 model.addAttribute("dataList", data);	
			 }
			 else {
				//condition for insert,update, delete,alter,replace 
					 int  data=queriesRunService.runQueryForIntReturn(tableName, query);
					 model.addAttribute("num", data);	
			 }
		}
		
		
		return "dailyReport";

	}
}

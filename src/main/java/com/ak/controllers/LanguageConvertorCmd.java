package com.ak.controllers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.utils.Utils;

@Controller
public class LanguageConvertorCmd {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	Utils utils;

	@Autowired
	Keys keys;

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Search File
	 * Page----------------------------------
	 * -------------------------------------------------------------------------
	 */
	@RequestMapping(value = "/convertBulk", method = RequestMethod.POST)
	public String convertBulk(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("csv1") MultipartFile csv, RedirectAttributes flashAttributes) throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		if (csv.getOriginalFilename().indexOf(".csv") == -1)
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
		else {

			/*
			 * if (flage.equals("Success")) { flashAttributes.addFlashAttribute("msg",
			 * "All files have been uploaded successfully.");
			 * 
			 * } else { flashAttributes.addFlashAttribute("err", "1"); if
			 * (flage.equals("Failed")) flashAttributes.addFlashAttribute("msg",
			 * "Files couldn't be uploaded!"); else flashAttributes.addFlashAttribute("msg",
			 * "All files can't be uploaded successfully!"); } }
			 */
		}
		return null;
	}

	public void downloadFile(HttpServletResponse response, String csvName, File csvfile) throws IOException {
		
		    response.setContentType("application/csv");
	        response.setHeader("Content-Disposition", "Attachment; filename=\"" + csvName + "\"");
	        response.setHeader("Pragma", "public");
			response.setHeader("Cache-Control", "max-age=-1");

	        final BufferedReader br = new BufferedReader(new FileReader(csvfile));
	        try {
	            String line2;
	            while ((line2 = br.readLine()) != null) {
	                response.getWriter().write(line2 + "\n");
	            }
	        } finally {
	            br.close();
	        }
	        
	       
			
	}
	
	
}

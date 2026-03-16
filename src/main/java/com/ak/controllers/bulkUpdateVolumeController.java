package com.ak.controllers;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.beans.UserBean;
import com.ak.modals.Register;
import com.ak.services.BulkUpdateVolumeService;
import com.ak.services.CommonService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;

@Controller
public class bulkUpdateVolumeController {
	
	
	

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	Utils utils;

	@Autowired
	Keys keys;

	@Autowired
	private CommonService commonService;
	
	@Autowired
	private BulkUpdateVolumeService bulkUpdateVolumeService;
	
	@Autowired
	private FileUtils FileUtils;
	
	
	@RequestMapping(value = "/bulkUpdateVolume", method = RequestMethod.GET)
	public String bulkUpdateVolume(ModelMap model,HttpServletRequest request, HttpServletResponse response
			) {
		UserBean user1 = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user1.getUserId();
		if (uId == null||user1.getUpload()==false)
			return "error";
		return "bulkUpdateVolume";
	}
	
	
	@RequestMapping(value = "/csvBulkUpdateVolume", method = RequestMethod.POST)
	public String csvUpload(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district,
			@RequestParam("userId") String userId, RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		String flage = null;

		if (uId == null)
			return "error";

		if (csv.getOriginalFilename().indexOf(".csv") == -1) {
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
			flage = "Select a valid csv file.";
		} else {
			flage = updateVolumeCSV(request, csv, subDistrict, district, userId);
			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All Volumes have been updated successfully.");

			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Files couldn't be updated!");
				else {
					flashAttributes.addFlashAttribute("msg", "All files can't be updated successfully!");
				}
			}

		}
		return "redirect:/bulkUpdateVolume";
	}

	private String updateVolumeCSV(HttpServletRequest request, MultipartFile csv, String subDistrict, String district,
			String userId) throws UnsupportedEncodingException, IOException {

	//	String uId = modelInitializer.getId(request);
		String flage = "Success";
		String flage1 = "Success";
		String errorFile = "Success";

		StringBuffer errors = new StringBuffer("");
		// District has no sub district condition
		String[] csvHeader = null;
		csvHeader = getHeader(subDistrict);

		// For Hindi Support
		InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(csv.getBytes()), "UTF8");
		BufferedReader csvReader = new BufferedReader(isr);

		String line = "";
		int countLine = 0;
		boolean invalidLine = false;
		List<Integer> lines = new ArrayList<Integer>();
		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				errorFile = "Failed";
				flage1 = "Failed";
				errors.append("\tDepartment " + subDistrict + " can't be instantiated!");
				break;
			}
			String[] data = line.split(",");
			invalidLine = false;

			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					errorFile = "Failed";
					flage = "Failed";
					flage1 = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				} else {
					errorFile = "Failed";
					flage = "";
					errors.append("\tInvalid Line No.:" + countLine + ".\n");
					lines.add(countLine);
					invalidLine = true;
				}
			}

			else {

				if (countLine == 0) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
							flage = "Failed";
							flage1 = "Failed";
							errorFile = "Failed";
							errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
									+ csvHeader[i].trim() + ".\n");
							invalidLine = true;
						}
					}
					if (invalidLine)
						break outer;
				}
				
				else
				{
				
				if(!invalidLine)
        		{
        			for(int i=0;i<data.length;i++)
	        		{
	        			if(data[i].trim().length()==0)
	        			{
	        				flage="";
	        				errorFile = "Failed";
	        				errors.append("\tLine No.:"+countLine+" contain empty entries.\n");
	        				invalidLine=true;
	        				lines.add(countLine);
	        				break;
	        			}
	        		}
        		
				 if (countLine > 0) {
					if (!invalidLine) {
						
							// for Volume Number Exists
							invalidLine = commonService.isVolumnNumberExists(data[1], district,
									subDistrict.substring(0, subDistrict.lastIndexOf("(")));

						//	Object String;
							if (!invalidLine) {
								flage = "";
								lines.add(countLine);
								errorFile = "Failed";
								errors.append("\tNo Entry for Volume No.:" + data[1].trim() + " in Line No.:"
										+ countLine + " in DB\n");
								
							} 
							else if(!data[2].matches("^[0-9-;]+$")) {
								flage = "";
								errorFile = "Failed";
								lines.add(countLine);
								errors.append("\tContain invalid DocumentNo.  for volumeNo.:" + data[1].trim() + " in Line No.:"
										+ countLine + " \n");
								
								
							}
							else if(!data[3].matches("^[0-9]+$")) {
									flage = "";
									errorFile = "Failed";
									lines.add(countLine);
									errors.append("\tContain invalid No. of Document  for volumeNo.:" + data[1].trim() + " in Line No.:"
											+ countLine + " \n");
									
									
								}
							
							else if(!data[4].matches("^[0-9]+$")) {
									flage = "";
									errorFile = "Failed";
									lines.add(countLine);
									errors.append("\tTotalPages contain alphabet or special character  for volumeNo.:" + data[1].trim() + " in Line No.:"
											+ countLine + " \n");
									
									
								}
							
							else
							{
								String subDistrictName = subDistrict.substring(0, subDistrict.lastIndexOf("("));
								Register register=bulkUpdateVolumeService.getAlldata(data,district,subDistrictName);
								
								// for FileId Exists
								bulkUpdateVolumeService.UpdateVolume(data, district, subDistrictName, register);

								
									

									
							}
								

					}	
				 }
				
					}
				
			
			else {
				flage = "";
				errors.append("\tInvalid Line No.:" + countLine + ".\n");
				lines.add(countLine);
				invalidLine = true;
				errorFile = "Failed";
			}
			}}	
			if (!flage.equals("Success")) {
				createFailedFileCSV(errors, request, invalidLine);
				errorFile = "Failed";
			}
			countLine++;

		}
		
		if (!flage1.equals("Success")) {
			createFailedFileCSV(errors, request, invalidLine);
			errorFile = "Failed";
		}
		
		return errorFile;

	}

	private void createFailedFileCSV(StringBuffer errors, HttpServletRequest request, boolean invalidLine)
			throws IOException {
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		arrayOutputStream.write(errors.toString().getBytes());
		request.getSession(invalidLine).setAttribute("csvErrFile", arrayOutputStream);
	}
	
	
	public String[] getHeader(String value) {
		return keys.getUpdateVolumeHeader();
	}
	
	
	
	@RequestMapping(value = "/csvTemplateforUpdateVolume", method = RequestMethod.GET)
	public String csvTemplateBulkUpdateVolume(HttpServletRequest request, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("district") String district, HttpServletResponse response) throws IOException {
		
			
				
				csvTemplate(subDistrict);
		
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		FileUtils.downloadFile(path, subDistrict + "_Template.csv", response, false);
		return null;
	}
	
	public void csvTemplate(String district) {
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		File csvTemplate = new File(path + district + "_Template.csv");
		String[] csvHeader = getHeader(district);
		try {
			String data = null;
			for (int i = 0; i < csvHeader.length; i++) {
				if (data == null)
					data = csvHeader[i] + ",";
				else {
					if (i == (csvHeader.length - 1))
						data = data + csvHeader[i];
					else
						data = data + csvHeader[i] + ",";
				}
			}
			if (csvTemplate.exists())
				org.apache.commons.io.FileUtils.forceDelete(csvTemplate);
			FileWriter fileWriter = new FileWriter(csvTemplate.getAbsolutePath());
			fileWriter.write(data);
			fileWriter.flush();
			fileWriter.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@RequestMapping(value = "/csvTemplateForBulkUpdate", method = RequestMethod.GET)
	public String csvTemplate(HttpServletRequest request, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("district") String district, HttpServletResponse response) throws IOException {
		
			csvTemplate();
		
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		FileUtils.downloadFile(path, "BulkUpdateTemplate.csv", response, false);
		return null;
	}
	
	public void csvTemplate() {
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		File csvTemplate = new File(path +  "BulkUpdateTemplate.csv");
		String[] csvHeader =keys.getBulkUpdateHeader();
		try {
			String data = null;
			for (int i = 0; i < csvHeader.length; i++) {
				if (data == null)
					data = csvHeader[i] + ",";
				else {
					if (i == (csvHeader.length - 1))
						data = data + csvHeader[i];
					else
						data = data + csvHeader[i] + ",";
				}
			}
			if (csvTemplate.exists())
				org.apache.commons.io.FileUtils.forceDelete(csvTemplate);
			FileWriter fileWriter = new FileWriter(csvTemplate.getAbsolutePath());
			fileWriter.write(data);
			fileWriter.flush();
			fileWriter.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	
	
	
}

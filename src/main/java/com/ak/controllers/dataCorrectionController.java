package com.ak.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.modals.CommonModal;
import com.ak.services.DataCorrectionService;
import com.ak.utils.DataCorrectionUtils;

@Controller
public class dataCorrectionController {

	@Autowired
	private ModelInitializer modelInitializer;

	@Autowired
	private DataCorrectionService dataCorrectionSerivice;

	@Autowired
	private CheckController checkcontroller;

	@Autowired
	private DataCorrectionUtils dataCorrectionUtils;

	@RequestMapping(value = "/dataCorrection", method = RequestMethod.GET)
	public String mismatchVolume(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "dataCorrection";

	}

	@RequestMapping(value = "/fileidDataCorrection", method = RequestMethod.POST)
	public String fileidDataCorrection(ModelMap model, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		List<CommonModal> incorrectData = new ArrayList<CommonModal>();

		List<CommonModal> data = dataCorrectionSerivice.getFileIdsData(district, subDistrict);

		String spacialCode = checkcontroller.getSpacialCode(subDistrict, subDistrict);

		for (CommonModal d : data) {
			String fileId = d.getFileId();
			String[] split = fileId.split(spacialCode);
			String FileIdvolumeNo = split[0].trim();
			String FileIddoumentNO = split[1].trim();

			// Condition for checking Volume No with file id volume no
			if (!FileIdvolumeNo.equals(d.getVolumeNo().trim())) {

				String volumeNo = d.getVolumeNo().trim();

				// condition for checking volume no with alphabets (1234A)
				if (volumeNo.matches(".*[a-zA-Z]+.*")) {

					// condition for checking volume no with alphabets and space (1234 A)
					if (volumeNo.trim().contains(" "))
						volumeNo = d.getVolumeNo().split(" ")[0];
					else
						volumeNo = volumeNo.replaceAll("[^0-9]", "");

					if (!FileIdvolumeNo.equals(volumeNo)) {
						incorrectData.add(d);
					}
				} else {
					incorrectData.add(d);
				}
			}
			// condition for checking file id document no with main document no
			if (!FileIddoumentNO.equals(d.getDocumentNo().trim())) {

				String docuemntNo = d.getDocumentNo().trim();

				// condition for checking document no contains alphabets (1234A)
				if (docuemntNo.matches(".*[a-zA-Z]+.*")) {

					// condition for checking volume no with alphabets and space (1234 A)
					if (docuemntNo.trim().contains(" "))
						docuemntNo = d.getVolumeNo().split(" ")[0];
					else
						docuemntNo = docuemntNo.replaceAll("[^0-9]", "");

					if (!FileIddoumentNO.equals(docuemntNo)) {
						incorrectData.add(d);
					}
				}

				// checking condition if document no contains 0
				if (String.valueOf(FileIddoumentNO.charAt(0)).equals("0")) {

					StringBuilder sb = new StringBuilder(FileIddoumentNO);
					StringBuilder deleteCharAt = sb.deleteCharAt(0);
					FileIddoumentNO = deleteCharAt.toString();

					if (!FileIddoumentNO.equals(d.getDocumentNo().trim())) {
						incorrectData.add(d);
					}

				} else if (!FileIddoumentNO.equals(d.getDocumentNo().trim())) {
					incorrectData.add(d);
				}
			}

		}
		model.addAttribute("incorrectFileIdData", incorrectData);
		request.getSession().setAttribute("incorrectFileIdData", incorrectData);
		request.getSession().setAttribute("spacialCode", spacialCode);
		request.getSession().setAttribute("district", district);
		request.getSession().setAttribute("subDistrict", subDistrict);

		return "dataCorrection";
	}

	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/incorrectFileIdReport", method = RequestMethod.POST)
	public String generateincorrectFileIdReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, RedirectAttributes flashAttributes) throws IOException {

		String[] fileIds = request.getParameterValues("snos1");
		List<CommonModal> data = null ;
		if(fileIds.length<=0) {
			data = (java.util.List<CommonModal>) request.getSession().getAttribute("incorrectFileIdData");
		}
		

		String district = (String) request.getSession().getAttribute("district");
		String subDistrict = (String) request.getSession().getAttribute("subDistrict");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		
		int executionUpdate = 0;

		String status = request.getParameter("status");

		if (status.equals("bulkCorrectionFileIds")) {
			if (fileIds != null) {

				for (String fileid : fileIds) {
					String spacialCode = (String) request.getSession().getAttribute("spacialCode");
					String[] split = fileid.split(spacialCode);

					String volumeNo = split[0];
					String documentNo = split[1];

					executionUpdate = dataCorrectionSerivice.updateVolumeNoAndDocumentNo(volumeNo, documentNo, fileid,
							district, subDistrict);

				}
				
				dataCorrectionUtils.generateUpdateFilesReport(request, response, location, fileIds,district,subDistrict);
				
				
			} 
		} else {
			dataCorrectionUtils.generateIncorrectFileidReport(request, response, location, data);
		}

		// checking File Update or not
		if (executionUpdate != 0) {
			flashAttributes.addFlashAttribute("msg", "Updated Successfully");
		} else {
			flashAttributes.addFlashAttribute("msg", "Not Updated Something Went't Wrong");
		}

		return null;
	}
	
	
	@RequestMapping(value = "/srLocationCorrection", method = RequestMethod.GET)
	public String srLocationCorrection(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "srLocationCorrection";

	}
	
	
	
	@RequestMapping(value = "/srLocationCorrectionRequest", method = RequestMethod.POST)
	public String srLocationCorrectionRequest(ModelMap model, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request, HttpServletResponse response) {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
		

		List<CommonModal> incorrectSrLocationData = new ArrayList<CommonModal>();
		
		List<CommonModal> data = dataCorrectionSerivice.getFileIdsData(district, subDistrict);
		
		for(CommonModal file:data) {
			if(!subDistrict.equalsIgnoreCase(file.getSrLocation().trim())) {
				incorrectSrLocationData.add(file);
			}
		}
		
		if(incorrectSrLocationData.isEmpty() || incorrectSrLocationData.size()==0) {
			model.addAttribute("msg", "No Incorrect Sr Location Found");
		}
		
		
		
	model.addAttribute("srLocaionCorrectionData", incorrectSrLocationData);
	request.getSession().setAttribute("srLocationData", incorrectSrLocationData);
	request.getSession().setAttribute("district", district);
	request.getSession().setAttribute("subDistrict", subDistrict);
		return "srLocationCorrection";
	}
	 
	
	@RequestMapping(value = "/srLocationCorrectionReport", method = RequestMethod.POST)
	public String srLocationCorrectionReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, RedirectAttributes flashAttributes) throws IOException {

		@SuppressWarnings("unchecked")
		List<CommonModal> data = (java.util.List<CommonModal>) request.getSession().getAttribute("srLocationData");

		String district = (String) request.getSession().getAttribute("district");
		String subDistrict = (String) request.getSession().getAttribute("subDistrict");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		String[] fileIds = request.getParameterValues("snos1");
		int executionUpdate = 0;

		String status = request.getParameter("status");
		
		if (status.equals("srLocationCorrection")) {
			if (fileIds != null) {
				
				for(String file:fileIds) {
				executionUpdate=dataCorrectionSerivice.updateSrLoctionMain(district,subDistrict,file);
				}
				dataCorrectionUtils.generateBulkSrLocationReport(request, response, location, fileIds ,district,subDistrict);
			} else {
				flashAttributes.addFlashAttribute("msg", "Please select checkbox first");
				return "redirect:srLocationCorrection";
			}

		} 
		else if(status.equals("locationCorrection")) {
			
			for(CommonModal file:data) {
				executionUpdate=dataCorrectionSerivice.updateSrLoctionMain(district,subDistrict,file.getFileId());
				}
			dataCorrectionUtils.generateSrLocationReport(request, response, location, data);
		}
		else {
			dataCorrectionUtils.generateSrLocationReport(request, response, location, data);
			return null;
		}

		// checking File Update or not
		if (executionUpdate != 0) {
			flashAttributes.addFlashAttribute("msg", "Updated Successfully");
		} else {
			flashAttributes.addFlashAttribute("msg", "Not Updated Something Went't Wrong");
		}

		return "srLocationCorrection";
	}
	
	
	@RequestMapping(value = "/dateOfRegistrationCorrection", method = RequestMethod.GET)
	public String dateOfRegistrationCorrection(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "dateOfRegistrationCorrection";

	}
	
	
	@RequestMapping(value = "/dateOfRegistrationCorrectionRequest", method = RequestMethod.POST)
	public String dateOfRegistrationCorrectionRequest(ModelMap model, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request, HttpServletResponse response) {
		
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
	
		ArrayList<Map<String, String>>files=dataCorrectionSerivice.getIncorrectDataOfRegistration(district,subDistrict);
	
		
		if(files.size()==0 && files.isEmpty()) 
			model.addAttribute("msg", "No Incorrect Data of Registration Found");
		else
		 model.addAttribute("incorrectDateOfRegistration", files);
		request.getSession().setAttribute("incorrectDate", files);
		return "dateOfRegistrationCorrection";
	}
	

	@RequestMapping(value = "/incorrectDateOfRegistrationReport", method = RequestMethod.POST)
	public String incorrectDateOfRegistrationReport(ModelMap model, HttpServletRequest request,
			HttpServletResponse response, RedirectAttributes flashAttributes) throws IOException {
	
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
	
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		
		@SuppressWarnings("unchecked")
		ArrayList<Map<String, String>> data= (ArrayList<Map<String, String>>) request.getSession().getAttribute("incorrectDate");
		
		dataCorrectionUtils.generateIncorrectDateOfRegistration(request,response,data,location);
		
		return null;
	}
	

}

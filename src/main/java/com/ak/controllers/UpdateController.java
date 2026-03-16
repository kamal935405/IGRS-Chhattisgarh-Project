package com.ak.controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Sarguja;
import com.ak.services.CommonService;
import com.ak.services.DistrictService;
import com.ak.services.LotsDataMainService;
import com.ak.services.TempDataService;
import com.ak.utils.FileUtils;
import com.ak.utils.FileUtilsTemp;
import com.ak.utils.Utils;

/*
 *	@Author
 *	Preeti Rani...
*/

@Controller
public class UpdateController {

	@Autowired
	ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;
	@Autowired
	FileUtils fileUtils;
	@Autowired
	Utils utils;
	@Autowired
	private DistrictService districtService;

	@Autowired
	private TempDataService tempDataService;

	@Autowired
	private FileUtilsTemp fileUtilsTemp;
	@Autowired
	private LotsDataMainService lotsDataMainService;

	@RequestMapping(value = "/addPage", method = RequestMethod.POST)
	public @ResponseBody String addPage(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("type") String type,
			@RequestParam("autoPPONo") String autoFileNo, @RequestParam("pageNoAdd") String pageNoAdd,
			@RequestParam("newPage") MultipartFile newPage, RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		boolean flage = false;

		flage = fileUtilsTemp.addPage(districtService.getLocation(autoFileNo, district, type), autoFileNo, newPage,
				district, pageNoAdd);
		// For Page Count in File
		int count = FileUtils.pageCount(autoFileNo + ".pdf", districtService.getLocation(autoFileNo, district, type));
		districtService.updateTotalPage(district, type, autoFileNo, count);

		/**
		 * @updateBy @Ankush
		 * @since 10-10-2022
		 * @ApiNote update temp data into temp Table
		 */
		// update data into Temp Pages Table
		this.tempDataService.updateDataIntoTempTable(district, district, autoFileNo, count);

		commonService.insertLogs(uId, "Add Page in File No :" + autoFileNo + " of " + district + ".", request);
		
		return String.valueOf(flage);
	}

	@RequestMapping(value = "/deletePage", method = RequestMethod.POST)
	public @ResponseBody String deletePage(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("type") String type,
			@RequestParam("fileId") String fileId, @RequestParam("pageNo") String pageNo,
			RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		String flage = "false";

		fileUtils.deletePage(request.getServletContext().getRealPath("\\") + "\\staticResources\\pdfs\\",
				districtService.getLocation(fileId, district, type), fileId, pageNo);

		// For Page Count in File
		int count = FileUtils.pageCount(fileId + ".pdf", districtService.getLocation(fileId, district, type));
		districtService.updateTotalPage(district, type, fileId, count);

		/**
		 * @updateBy @Ankush
		 * @since 10-10-2022
		 * @ApiNote update temp data into temp Table
		 */
		// update data into Temp Pages Table
		this.tempDataService.updateDataIntoTempTable(district, district, fileId, count);

		commonService.insertLogs(uId,
				"Deleted File of District: " + district + ", SubDistrict: " + type + " with fileId " + fileId + ".",
				request);

		return flage;
	}

	@RequestMapping(value = "/rejectFile", method = RequestMethod.POST)
	public @ResponseBody String rejectFile(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("documentReject") DocumentReject documentReject, RedirectAttributes flashAttributes)
			throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String fileLocation = districtService.getFileLocationByFileNo(documentReject.getFileNum(),
				documentReject.getType(), documentReject.getDistrict());

	

		districtService.setVerified(documentReject.getFileNum(), "R", documentReject.getType(), uId,
				documentReject.getDistrict(), Utils.getDate(), fileLocation, documentReject.getComments(),
				documentReject.getReasons());

		// districtService.updateFileLocation(documentReject, path);
	    //@Update Preeti -> 20-03-2023 No need to update Lots Table
		//lotsDataMainService.updateFileIdStatus(documentReject.getFileNum(), "R", uId, documentReject.getDistrict());

		//districtService.insertOrUpdateDocumentRejectRecord(documentReject);

		// 15 -> Rejected File of District: 
		commonService.insertLogs(uId, "15 " + documentReject.getDistrict() + ", SubDistrict: "
				+ documentReject.getType() + " with fileId " + documentReject.getFileNum() + ".", request);

		flashAttributes.addFlashAttribute("msg", "File Rejected...");
		
		//@Mitesh Updated -> 14-02-2023
		
		  LocalDate localDate = LocalDate.now();
		  String date = localDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

		        return date;
	}

	@RequestMapping(value = "/approveFile", method = RequestMethod.POST)
	public @ResponseBody String approveFile(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("ApproveForm") DocumentApproved documentApproved, RedirectAttributes flashAttributes)
			throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String fileLocation = districtService.getFileLocationByFileNo(documentApproved.getFileNum(),
				documentApproved.getType(), documentApproved.getDistrict());


		File file = new File(fileLocation + "/" + documentApproved.getFileNum() + ".pdf");

		String path = utils.generateFilePath(documentApproved.getType(), "A");

		File newFile = new File(path + "/" + documentApproved.getFileNum() + ".pdf");
		if (!file.toPath().equals(newFile.toPath())) {
			Path copy = Files.copy(file.toPath(), newFile.toPath());
			if (!copy.toFile().exists()) {
				path = fileLocation;
			} 

		} else {
			path = fileLocation;
		}

		districtService.setVerified(documentApproved.getFileNum(), "A", documentApproved.getType(), uId,
				documentApproved.getDistrict(), Utils.getDate(),path,"","");

	//	districtService.updateFileLocation(documentApproved, path);
		 //@Update Preeti -> 20-03-2023 No need to update Lots Table
		//districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);

		//lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId, documentApproved.getDistrict());

		flashAttributes.addFlashAttribute("msg", "File Approve...");

		commonService.insertLogs(uId, "16" + documentApproved.getDistrict() + ", SubDistrict: "
				+ documentApproved.getType() + " with fileId " + documentApproved.getFileNum() + ".", request);

		return null;
	}

	// update by ankush ->>add exception>>NoSuchFileException
	@RequestMapping(value = "/approveAll", method = RequestMethod.POST)
	public boolean approveAll(ModelMap model, HttpServletRequest request, HttpServletResponse response, String[] snos,
			String subDistrict, String district, int[] sno) throws IOException, java.nio.file.NoSuchFileException {
		String uId = modelInitializer.getId(request);

		// update by Ankush
		for (int i = 0; i < snos.length; i++) {
			try {
				if (district.equals("Balod")) {
					Balod balod = districtService.getFileLocationBySno(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");

					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Balod",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					 //@Update Preeti -> 20-03-2023 No need to update Lots Table
					//districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					/*
					 * lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A",
					 * uId, documentApproved.getDistrict());
					 */
//16 -> 16
					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("BalodaBazar")) {
					BalodaBazar balod = districtService.getFileLocationBySnoOfBalodaBazar(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "BalodaBazar",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Bastar")) {
					Bastar balod = districtService.getFileLocationBySnoOfBastar(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Bastar",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Bemetara")) {
					Bemetara balod = districtService.getFileLocationBySnoOfBemetara(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Bemetara",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Bilaspur")) {
					Bilaspur balod = districtService.getFileLocationBySnoOfBilaspur(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Bilaspur",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Dantewada")) {
					Dantewada balod = districtService.getFileLocationBySnoOfDantewada(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");
					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Dantewada",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Dhamtari")) {
					Dhamtari balod = districtService.getFileLocationBySnoOfDhamtari(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Dhamtari",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Durg")) {
					Durg balod = districtService.getFileLocationBySnoOfDurg(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Durg",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Gariyaband")) {
					Gariyaband balod = districtService.getFileLocationBySnoOfGariyaband(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), path, "Gariyaband",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("JanjgirChampa")) {
					JanjgirChampa balod = districtService
							.getFileLocationBySnoOfJanjgirChampa(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "JanjgirChampa",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Jashpur")) {
					Jashpur balod = districtService.getFileLocationBySnoOfJashpur(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Jashpur",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Kanker")) {
					Kanker balod = districtService.getFileLocationBySnoOfKanker(Integer.parseInt(snos[i]));

					

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Kanker",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Kawardha")) {
					Kawardha balod = districtService.getFileLocationBySnoOfKawardha(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Kawardha",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Korba")) {
					Korba balod = districtService.getFileLocationBySnoOfKorba(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Korba",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

			//		districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Koriya")) {
					Koriya balod = districtService.getFileLocationBySnoOfKoriya(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Koriya",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Mahasamund")) {
					Mahasamund balod = districtService.getFileLocationBySnoOfMahasamund(Integer.parseInt(snos[i]));

					

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Mahasamund",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Mungeli")) {
					Mungeli balod = districtService.getFileLocationBySnoOfMungeli(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Mungeli",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Raigarh")) {
					Raigarh balod = districtService.getFileLocationBySnoOfRaigarh(Integer.parseInt(snos[i]));

					

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Raigarh",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

					//districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Raipur")) {
					Raipur balod = districtService.getFileLocationBySnoOfRaipur(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Raipur",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Rajnandgaon")) {
					Rajnandgaon balod = districtService.getFileLocationBySnoOfRajnandgaon(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}

					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Rajnandgaon",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				} else if (district.equals("Sarguja")) {
					Sarguja balod = districtService.getFileLocationBySnoOfSarguja(Integer.parseInt(snos[i]));

					File file = new File(balod.getLocation() + "/" + balod.getFileId() + ".pdf");
					String path = utils.generateFilePath(balod.getDistrict(), "A");

					File newFile = new File(path + "/" + balod.getFileId() + ".pdf");
					if (!file.toPath().equals(newFile.toPath())) {
						Path copy = Files.copy(file.toPath(), newFile.toPath());
						if (!copy.toFile().exists()) {
							path = balod.getLocation();
						} 

					} else {
						path = balod.getLocation();
					}
					districtService.setVerified(balod.getFileId(), "A", balod.getSubDistrict(), uId, "Sarguja",
							Utils.getDate(),path,"","");

					DocumentApproved documentApproved = new DocumentApproved();
					documentApproved.setDistrict(balod.getDistrict());
					documentApproved.setFileNum(balod.getFileId());
					documentApproved.setType(subDistrict);
					documentApproved.setUserId(uId);

				//	districtService.updateFileLocation(documentApproved, path);
					districtService.insertOrUpdateDocumentApprovedRecord(documentApproved);
					lotsDataMainService.updateFileIdStatus(documentApproved.getFileNum(), "A", uId,
							documentApproved.getDistrict());

					commonService
							.insertLogs(uId,
									"16" + balod.getDistrict() + ", SubDistrict: "
											+ subDistrict + " with fileId " + documentApproved.getFileNum() + ".",
									request);

				}
			} catch (Exception ex) {
				sno[i] = -1;
				System.out.println(ex.getMessage());
			}
		}

		return true;
	}
	
	
	
	@RequestMapping(value = "/bulkUpdateStatus", method = RequestMethod.POST)
	@ResponseBody
	public String bulkUpdateStatus(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("district") String district, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("statusChange") String statusChange, @RequestParam("checkedValue") String checkedValue)
			throws Exception {

		String uId = modelInitializer.getId(request);
		if (!uId.equals("root"))
			throw new Exception("Invalid User");

		  districtService.bulkUpdateStatus(checkedValue,district,subDistrict,statusChange);
		return "Success";
	}


}
package com.ak.controllers;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;

import org.apache.commons.io.FileUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.ak.beans.UserBean;
import com.ak.modals.CommonModal;
import com.ak.services.CheckService;
import com.google.common.io.Files;
import com.upload.controller.DataEntryController;
import com.upload.modals.DataEntry;
import com.upload.repository.DataEntryRepository;

@Controller
@Transactional
public class TrackFileDeleteController {

	@Autowired
	private SessionFactory sessionFactory;
	
	@Autowired
	private CheckService checkService;
	
	@Autowired
	private DataEntryController dataEntryController;

	@Autowired
	ModelInitializer modelInitializer;
	
	@Autowired
	DataEntryRepository dataEntryRepository;

	@RequestMapping(value = "/deleteFileReport", method = RequestMethod.GET)
	public String deleteFileReport1(HttpServletRequest request, HttpServletResponse response) {
		
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (!uId.equals("root"))
			return "error";
		
		return "GenerateReport";
	}

	@RequestMapping(value = "/deleteFileReport", method = RequestMethod.POST)
	@ResponseBody
	public void deleteFileReport(@RequestParam String district, @RequestParam String subDistrict,
			HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);

		if (uId == null)
			return;

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.location!='-'";
		List<CommonModal> list = sessionFactory.getCurrentSession().createQuery(query).list();

		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet createSheet = workbook.createSheet("Delete Pdf Files From location");
		HSSFRow createRow = createSheet.createRow(0);
		HSSFCell createCell = createRow.createCell(0);
		createCell.setCellValue("District");
		createCell = createRow.createCell(1);
		createCell.setCellValue("Sub-District");
		createCell = createRow.createCell(2);
		createCell.setCellValue("FileID");
		createCell = createRow.createCell(3);
		createCell.setCellValue("Location");
		int rowCount = 1;
		for (Iterator<CommonModal> iterator = list.iterator(); iterator.hasNext();) {
			CommonModal commonModal = (CommonModal) iterator.next();

			if (!checkFileLocation(commonModal.getFileId(), commonModal.getLocation())) {
				createRow = createSheet.createRow(rowCount);
				createCell = createRow.createCell(0);
				createCell.setCellValue(commonModal.getDistrict());
				createCell = createRow.createCell(1);
				createCell.setCellValue(commonModal.getSubDistrict());
				createCell = createRow.createCell(2);
				createCell.setCellValue(commonModal.getFileId());
				createCell = createRow.createCell(3);
				createCell.setCellValue(commonModal.getLocation());
				rowCount++;
			}
		}
		response.setContentType("application/excel");
		response.setHeader("Content-Disposition", "Attachment; filename=\\deleteFileReport.xls");
		response.setHeader("Cache-Control", "max-age=-1");
		try {
			workbook.write(response.getOutputStream());
			workbook.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	@RequestMapping(value = "/uploadDeletePdf", method = RequestMethod.POST, consumes = {
			MediaType.MULTIPART_FORM_DATA_VALUE })
	@ResponseBody
	public String uploadBulkDeleteFile(@RequestParam("totalRequest") Integer totalRequest,
			@RequestParam("currentRequest") Integer currentRequest, @RequestParam("fileName") String fileName,
			@RequestParam("currentPdf") MultipartFile pdfFile, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request) {


		// error report
		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		if (workbook == null || currentRequest == 0) {
			workbook = new HSSFWorkbook();
			HSSFSheet sheet = workbook.createSheet("UTF-8");
			HSSFRow row = sheet.createRow(currentRequest);
			HSSFCell cell = row.createCell(0);
			cell.setCellValue("File Id");
			cell = row.createCell(1);
			cell.setCellValue("Status");
			request.getSession().setAttribute("workbook", workbook);
		}

		// file status
		String status = "";
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		if (!dataEntryController.matchSubDistrictCode(fileName.substring(0, fileName.lastIndexOf(".")), subDistrict,
				district)) {
			status = "Pdf special code is not correct";
		} else {
			try {
				status = savePdfFileIntoDB(pdfFile, fileName, district, subDistrict);
			} catch (Exception ex) {
				status = "Some error ! Try again..";
				System.out.println("Error while saving delete file = " + fileName);
			}
		}
		

		HSSFSheet sheet = workbook.getSheetAt(0);
		HSSFRow row = sheet.createRow(currentRequest + 1);
		HSSFCell cell = row.createCell(0);
		cell.setCellValue(fileName.substring(0, fileName.lastIndexOf(".")));
		cell = row.createCell(1);
		cell.setCellValue(status);

		/// send response
		if (totalRequest - 1 > currentRequest)
			return Integer.toString(currentRequest + 1);

		return "success";
	}

	public String savePdfFileIntoDB(MultipartFile pdfFile, String fileName, String district, String subDistrict)
			throws IOException {

		String fileName1 = fileName.substring(0, fileName.lastIndexOf("."));
		String query = "select e from " + district + " e where e.fileId='" + fileName1 + "' and e.subDistrict='"
				+ subDistrict + "' and e.location!='-'";
		List<CommonModal> list = sessionFactory.getCurrentSession().createQuery(query).list();

		if (list == null) {
			return "Pdf Entry Not found in DataBase";
		} else if (list.size() > 1) {
			return "PDF have duplicate value in database.. Please Contact Admin !";
		} else if (new File(list.get(0).getLocation() + fileName).exists()) {
			return "PDF already in location";
		} else {
			// create location
			String location = list.get(0).getLocation();
			File dir = new File(location);
			if (!dir.exists())
				dir.mkdir();
			//copy pdf
			Files.write(pdfFile.getBytes(), new File(location + fileName));
		}
		return "Upload Success";
	}

	private boolean checkFileLocation(String fileId, String location) {
		File file = new File(location + fileId + ".pdf");
		return file.exists();
	}

	// create by ankush on 28-03-2021
	@RequestMapping(value = "/mergeDeletedFiles", method = RequestMethod.GET)
	public String margeDeletedFiles(HttpServletRequest request) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (!uId.equals("root"))
			return "error";
		return "mergeDeletedFiles";
	}

	// create by ankush on 28-03-2021
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/mergeDeletedFiles", method = RequestMethod.POST)
	@ResponseBody
	public void margeDeletedFiles1(HttpServletRequest request, HttpServletResponse response,
			@RequestParam String district, @RequestParam String subDistrict) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (!uId.equals("root"))
			return;
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		System.out.println("POST method mergeDeletedFiles" + district + " " + subDistrict);

		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet createSheet = workbook.createSheet("Delete Pdf Files From location");
		HSSFRow createRow = createSheet.createRow(0);
		HSSFCell createCell = createRow.createCell(0);
		createCell.setCellValue("District");
		createCell = createRow.createCell(1);
		createCell.setCellValue("Sub-District");
		createCell = createRow.createCell(2);
		createCell.setCellValue("FileID");
		createCell = createRow.createCell(3);
		createCell.setCellValue("Action");
		int rowCount = 1;

		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.location!='-'";
		List<CommonModal> list = sessionFactory.getCurrentSession().createQuery(query).list();
		for (Iterator<CommonModal> iterator = list.iterator(); iterator.hasNext();) {
			CommonModal commonModal = iterator.next();

			if (!checkFileLocation(commonModal.getFileId(), commonModal.getLocation())) {
				// find file
				File file = findFileLocation(new File("D:\\IGRS"), commonModal.getFileId() + ".pdf");
				if (file != null) {
					// found In IGRS Folder
					createRow = createSheet.createRow(rowCount);
					createCell = createRow.createCell(0);
					createCell.setCellValue(commonModal.getDistrict());
					createCell = createRow.createCell(1);
					createCell.setCellValue(commonModal.getSubDistrict());
					createCell = createRow.createCell(2);
					createCell.setCellValue(commonModal.getFileId());
					createCell = createRow.createCell(3);

					try {
						File location = new File(commonModal.getLocation());
						if (!location.exists())
							location.mkdirs();
						Files.copy(file, new File(commonModal.getLocation() + commonModal.getFileId() + ".pdf"));
						createCell.setCellValue("Success Copy, It's location");
					} catch (IOException e) {
						createCell.setCellValue("File Found But, Some Error Occurred while copy file");
					}

				} else if ((file = findFileLocation(new File("D:\\Temp1"), commonModal.getFileId() + ".pdf")) != null) {
					// found in Temp1 Folder
					createRow = createSheet.createRow(rowCount);
					createCell = createRow.createCell(0);
					createCell.setCellValue(commonModal.getDistrict());
					createCell = createRow.createCell(1);
					createCell.setCellValue(commonModal.getSubDistrict());
					createCell = createRow.createCell(2);
					createCell.setCellValue(commonModal.getFileId());
					createCell = createRow.createCell(3);
					try {

						File location = new File(commonModal.getLocation());
						if (!location.exists())
							location.mkdirs();
						Files.copy(file, new File(commonModal.getLocation() + commonModal.getFileId() + ".pdf"));
						createCell.setCellValue("Success Copy, It's location");
					} catch (IOException e) {
						createCell.setCellValue("File Found But, Some Error Occurred while copy file");
					}
				} else {
					// not found
					createRow = createSheet.createRow(rowCount);
					createCell = createRow.createCell(0);
					createCell.setCellValue(commonModal.getDistrict());
					createCell = createRow.createCell(1);
					createCell.setCellValue(commonModal.getSubDistrict());
					createCell = createRow.createCell(2);
					createCell.setCellValue(commonModal.getFileId());
					createCell = createRow.createCell(3);
					createCell.setCellValue("File Not Found");
				}
				rowCount++;
			}
		}
		response.setContentType("application/excel");
		response.setHeader("Content-Disposition", "Attachment; filename=\\deleteFileMergeReport.xls");
		response.setHeader("Cache-Control", "max-age=-1");
		try {
			workbook.write(response.getOutputStream());
			workbook.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	private File findFileLocation(File rootDir, String fileName) {

		Collection<File> listFiles = FileUtils.listFiles(rootDir, new String[] { "pdf" }, true);

		for (Iterator<File> iterator = listFiles.iterator(); iterator.hasNext();) {
			File file = (File) iterator.next();
			if (file.getName().equals(fileName)) {
				return file;
			}
		}
		return null;
	}

	
	
	@RequestMapping(value = "/tempDeletedFiles", method = RequestMethod.GET)
	public String tempDeletedFiles(HttpServletRequest request) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (!uId.equals("root"))
			return "error";
		return "tempDeletedFiles";
	}
	
	
	
	@SuppressWarnings("rawtypes")
	@RequestMapping(value = "/tempDeletedFiles", method = RequestMethod.POST)
	@ResponseBody
	public void tempDeletedFiles1(HttpServletRequest request, HttpServletResponse response,
			@RequestParam String district, @RequestParam String subDistrict) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (!uId.equals("root"))
			return;
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));


		//getting all data using district and subDistrict
		List<DataEntry> allData = dataEntryRepository.findByDistrictsAndSubDistrict(district, subDistrict);

        //putting date which have not any files in its location 
		List<DataEntry> data = new ArrayList<DataEntry>();
		
		for (Iterator iterator = allData.iterator(); iterator.hasNext();) {
			DataEntry commonModal = (DataEntry) iterator.next();

			String location = commonModal.getLocation();
			String fileId = commonModal.getFileId();
			
			File fileLocation = new File(location + fileId + ".pdf");
			if(!fileLocation.exists()) 
				data.add(commonModal);

		}
	
		
		// Generating report of files

		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet createSheet = workbook.createSheet("Delete Pdf Files From location");
		HSSFRow createRow = createSheet.createRow(0);
		HSSFCell createCell = createRow.createCell(0);
		createCell.setCellValue("District");
		createCell = createRow.createCell(1);
		createCell.setCellValue("Sub-District");
		createCell = createRow.createCell(2);
		createCell.setCellValue("FileID");
		createCell = createRow.createCell(3);
		createCell.setCellValue("Location");
		int rowCount = 1;

		for (Iterator<DataEntry> iterator = data.iterator(); iterator.hasNext();) {
			DataEntry commonModal = (DataEntry) iterator.next();

			if (!checkFileLocation(commonModal.getFileId(), commonModal.getLocation())) {
				createRow = createSheet.createRow(rowCount);
				createCell = createRow.createCell(0);
				createCell.setCellValue(commonModal.getDistricts());
				createCell = createRow.createCell(1);
				createCell.setCellValue(commonModal.getSubDistrict());
				createCell = createRow.createCell(2);
				createCell.setCellValue(commonModal.getFileId());
				createCell = createRow.createCell(3);
				createCell.setCellValue(commonModal.getLocation());
				rowCount++;
			}
		}
		response.setContentType("application/excel");
		response.setHeader("Content-Disposition", "Attachment; filename=\\deleteFileReport.xls");
		response.setHeader("Cache-Control", "max-age=-1");
		try {
			workbook.write(response.getOutputStream());
			workbook.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}
	
	
	
	@RequestMapping(value = "/uploadTempDeletePdf", method = RequestMethod.POST, consumes = {
			MediaType.MULTIPART_FORM_DATA_VALUE })
	@ResponseBody
	public String uploadTempDeletePdf(@RequestParam("totalRequest") Integer totalRequest,
			@RequestParam("currentRequest") Integer currentRequest, @RequestParam("fileName") String fileName,
			@RequestParam("currentPdf") MultipartFile pdfFile, @RequestParam("district") String district,
			@RequestParam("subDistrict") String subDistrict, HttpServletRequest request) {


		// error report
		HSSFWorkbook workbook = (HSSFWorkbook) request.getSession(false).getAttribute("workbook");
		if (workbook == null || currentRequest == 0) {
			workbook = new HSSFWorkbook();
			HSSFSheet sheet = workbook.createSheet("UTF-8");
			HSSFRow row = sheet.createRow(currentRequest);
			HSSFCell cell = row.createCell(0);
			cell.setCellValue("File Id");
			cell = row.createCell(1);
			cell.setCellValue("Status");
			request.getSession().setAttribute("workbook", workbook);
		}

		// file status
		String status = "";
		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));

		if (!dataEntryController.matchSubDistrictCode(fileName.substring(0, fileName.lastIndexOf(".")), subDistrict,
				district)) {
			status = "Pdf special code is not correct";
		} else {
			try {
				status = savePdfFileIntoTempDB(pdfFile, fileName, district, subDistrict);
			} catch (Exception ex) {
				status = "Some error ! Try again..";
				System.out.println("Error while saving delete file = " + fileName);
			}
		}

		HSSFSheet sheet = workbook.getSheetAt(0);
		HSSFRow row = sheet.createRow(currentRequest + 1);
		HSSFCell cell = row.createCell(0);
		cell.setCellValue(fileName.substring(0, fileName.lastIndexOf(".")));
		cell = row.createCell(1);
		cell.setCellValue(status);

		/// send response
		if (totalRequest - 1 > currentRequest)
			return Integer.toString(currentRequest + 1);

		return "success";
	}

	private String savePdfFileIntoTempDB(MultipartFile pdfFile, String fileName, String district, String subDistrict)
			throws IOException {

		String fileName1 = fileName.substring(0, fileName.lastIndexOf("."));
		
		List<String> location=checkService.getFileLocationUsingFileId(district,subDistrict,fileName1);
		
		if (location == null||location.size()==0) {
			return "Pdf Entry Not found in DataBase";
		} else if (location.size() > 1) {
			return "PDF have duplicate value in database.. Please Contact Admin !";
		} else if (new File(location.get(0) + fileName1 + ".pdf").exists()) {
			return "PDF already in location";
		} else {
			// create location
			
			File dir = new File(location.get(0));
			if (!dir.exists())
				dir.mkdir();
			//copy pdf
			Files.write(pdfFile.getBytes(), new File(location.get(0) + fileName));
		}
		return "Upload Success";
	}
}

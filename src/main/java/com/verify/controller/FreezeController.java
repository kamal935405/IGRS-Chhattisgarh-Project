package com.verify.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.controllers.ModelInitializer;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.utils.Utils;
import com.verify.modals.FreezeActivites;
import com.verify.service.FreezeActivitesService;

@Controller
public class FreezeController {

	@Autowired
	private FreezeActivitesService freezeActivitesService;
	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;

	@GetMapping("/freezeActivite")
	@ResponseBody
	public String freezeActivite(HttpServletRequest request, HttpServletResponse response) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		boolean rights = false;
		String right = (String) request.getSession(false).getAttribute("totalPages");
		if (right != null && (right == "1" || right.equals("1"))) {
			rights = true;
		}

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();

		// check today activities freeze OR not
		List<FreezeActivites> findFreezeActivite = freezeActivitesService.findFreezeActiviteByDate(Utils.getDate());

		if (findFreezeActivite == null || findFreezeActivite.isEmpty()) {
			// activities not freeze
			// create activities
			// get current activities for ROOT AND IGSR OR CHIPS ONLY
			ArrayList<Map<String, String>> allFiles = commonService.getAllFilesStatusOneByOneSubDistricts(officeLevel,
					userType, uId, rights);
			List<FreezeActivites> createFreezeActivites = freezeActivitesService.createFreezeActivites(allFiles);
			// save to DataBase
			freezeActivitesService.saveFreezeActivite(createFreezeActivites);
			return "success";

		} else {
			// activities freeze
			return "Today Record, already Freeze";
		}

	}

	@GetMapping("activitiesHistory")
	public String activitiesHistory(HttpServletRequest request, HttpServletResponse response, ModelMap modelMap) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		// get dates of Activities History
		List<String> dates = this.freezeActivitesService.allActivitiesHistoryDates();

		List<HashMap<String, String>> modifydate = new ArrayList<HashMap<String, String>>();

		for (String date : dates) {
			if (date.equalsIgnoreCase("01-08-2022"))
                continue;
			HashMap<String, String> hashMap = new HashMap<>();
			/* Subtract one month */
			LocalDate parse = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1);

			hashMap.put("date1", parse.getMonth() + " " + parse.getYear());
			hashMap.put("date", date);
			modifydate.add(hashMap);
		}

		modelMap.addAttribute("activitiesDate", modifydate);
		return "activitiesHistory";

	}

	@PostMapping("activitiesHistory")
	@ResponseBody
	public Map<String, ?> activitiesHistory1(
			/* @RequestParam(name = "date1", required = true) String date1, */ @RequestParam(name = "date2") String date2,
			HttpServletRequest request, HttpServletResponse response, Model model) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return null;

		// find the before date of second date

		String date1 = null;
		try {
			date1 = this.freezeActivitesService.getDateBefore(date2);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (date1 != null) {
			List<FreezeActivites> date1Data = this.freezeActivitesService.findFreezeActiviteByDate(date1);

			Collections.sort(date1Data, (h1, h2) -> h1.getDistrict().compareToIgnoreCase(h2.getDistrict()));

			// get dates of Activities History for date2
			List<FreezeActivites> date2Data = this.freezeActivitesService.findFreezeActiviteByDate(date2);

			Collections.sort(date2Data, (h1, h2) -> h1.getDistrict().compareToIgnoreCase(h2.getDistrict()));

			// for export report
			Map<String, Object> data = new HashMap<String, Object>();

			data.put("date1Data", date1Data);
			data.put("date2Data", date2Data);

			LocalDate parse = LocalDate.parse(date1, DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1);
			data.put("date1Month", parse.getMonth() + " " + parse.getYear());

			request.getSession(false).setAttribute("history", data);
			return data;

		} else {
			return null;
		}

	}

	@SuppressWarnings("unchecked")
	@GetMapping("exportReportActivitiesHistory")
	public String exportReportActivitiesHistory(HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes attributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "redirect:/";

		Map<String, List<FreezeActivites>> history = (Map<String, List<FreezeActivites>>) request.getSession(false)
				.getAttribute("history");

		if (history == null || history.isEmpty()) {
			attributes.addFlashAttribute("msg", "Please Search Data");
			return "redirect:/activitiesHistory";
		}

		List<FreezeActivites> date1DataList = history.get("date1Data");

		List<FreezeActivites> date2DataList = history.get("date2Data");

		if (date1DataList == null || date2DataList == null) {
			attributes.addFlashAttribute("msg", "Please Search Data");
			return "redirect:/activitiesHistory";
		}

		if (date1DataList.size() != 98 || date2DataList.size() != 98) {
			attributes.addFlashAttribute("msg", "Please Search Data");
			return "redirect:/activitiesHistory";
		}

		// generate Excel
		Workbook generatedExcel = generateExcel(date1DataList, date2DataList);

		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			generatedExcel.write(arrayOutputStream);
			String date1 = date1DataList.get(0).getDate();
			String date2 = date2DataList.get(0).getDate();

			response.setContentType("application/excel");
			response.setHeader("Content-Disposition",
					"attachment; filename=Freeze_History_" + date1 + "_TO_" + date2 + ".xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			generatedExcel.close();
		} catch (IOException e) {
			try {
				if (generatedExcel != null)
					generatedExcel.close();
			} catch (IOException ioException) {
				ioException.printStackTrace();
			}
			e.printStackTrace();
		}

		return null;
	}

	@SuppressWarnings("unchecked")
	@GetMapping("exportReportActivitiesTable")
	public String exportReportActivitiesTable(HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes attributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "redirect:/";

		Map<String, List<FreezeActivites>> history = (Map<String, List<FreezeActivites>>) request.getSession(false)
				.getAttribute("history");
		if (history == null || history.isEmpty()) {
			attributes.addFlashAttribute("msg", "Please Search Data");
			return "redirect:/activitiesHistory";
		}

		List<FreezeActivites> date1DataList = history.get("date1Data");

		List<FreezeActivites> date2DataList = history.get("date2Data");

		if (date1DataList == null || date2DataList == null) {
			attributes.addFlashAttribute("msg", "Please Search Data");
			return "redirect:/activitiesHistory";
		}

		if (date1DataList.size() != 98 || date2DataList.size() != 98) {
			attributes.addFlashAttribute("msg", "Please Search Data");
			return "redirect:/activitiesHistory";
		}

		// generate Excel
		Workbook generatedExcel = generateExcelTableExport(date1DataList, date2DataList);

		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			generatedExcel.write(arrayOutputStream);
			String date1 = date1DataList.get(0).getDate();
			String date2 = date2DataList.get(0).getDate();

			response.setContentType("application/excel");
			response.setHeader("Content-Disposition",
					"attachment; filename=Freeze_History_" + date1 + "_TO_" + date2 + "_Report.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			generatedExcel.close();
		} catch (IOException e) {
			try {
				if (generatedExcel != null)
					generatedExcel.close();
			} catch (IOException ioException) {
				ioException.printStackTrace();
			}
			e.printStackTrace();
		}

		return null;

	}

	@GetMapping("freezeActiviesExport")
	public String ExportFreezeActivies(HttpServletResponse response) {
		System.out.println("freezeActiviesExport called");

		Workbook exportAllFreezeActivies = this.freezeActivitesService.exportAllFreezeActivies();

		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			exportAllFreezeActivies.write(arrayOutputStream);

			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=All Freeze Report.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			exportAllFreezeActivies.close();
		} catch (IOException e) {
			try {
				if (exportAllFreezeActivies != null)
					exportAllFreezeActivies.close();
			} catch (IOException ioException) {
				ioException.printStackTrace();
			}
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * @update @Ankush
	 * @since 28-10-2022
	 * @Api-note this method use for generate excel of Activities History
	 */
	private Workbook generateExcel(List<FreezeActivites> date1DataList, List<FreezeActivites> date2DataList) {
		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = workBook.createSheet("Records");
		HSSFFont titleFont = workBook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		HSSFFont font = workBook.createFont();
		font.setBold(true);
		HSSFCellStyle titleStyle = workBook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style = workBook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style1 = workBook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));
		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(1);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("Software generated report");
		int cellCount = 0;
		HSSFRow rowHead = sheet.createRow(2);
		HSSFCell cell = rowHead.createCell(cellCount++);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("DISTRICTS NAME");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("SUB-DISTRICTS NAME");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("UPLOADED");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("APPROVED FILE");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("PENDING FILE");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("REJECTED");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("TOTAL PAGES");
		cell.setCellStyle(style);
		int count = 3;
		for (FreezeActivites date1Data : date1DataList) {
			cellCount = 0;
			// 2nd data data
			FreezeActivites date2Data = date2DataList.get(count - 3);
			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCell0 = row_3.createCell(cellCount++);
			newCell0.setCellValue(count - 3);
			HSSFCell newCell = row_3.createCell(cellCount++);
			newCell.setCellValue(date1Data.getDistrict());
			HSSFCell newCell2 = row_3.createCell(cellCount++);
			newCell2.setCellValue(date1Data.getSubDistrict());
			/// long totalIGRSQCCount =
			/// commonService.getTotalIGRSQCCount(date1Data.getDistrict(),
			/// date1Data.getSubDistrict());
			HSSFCell newCell3 = row_3.createCell(cellCount++);
			String totalUploadedFiles = date2Data.getUploadedFile();
			newCell3.setCellValue(totalUploadedFiles);
			// String qcByNeel = date2Data.getPendingFile();
			// String qcByIgrs = date2Data.getQcIgrs();
			String qcByNeel = date2Data.getQcNeel();
			Integer pendingFiles = 0;
			try {
				pendingFiles = Integer.parseInt(totalUploadedFiles)
						- (Integer.parseInt(date2Data.getQcNeel()) + Integer.parseInt(date2Data.getRejectedFile()));
			} catch (Exception ex) {
			}
			HSSFCell newCell5 = row_3.createCell(cellCount++);
			newCell5.setCellValue(qcByNeel);
			HSSFCell newCell4 = row_3.createCell(cellCount++);
			newCell4.setCellValue(pendingFiles);
			HSSFCell newCell6 = row_3.createCell(cellCount++);
			String rejected = String.valueOf(Integer.parseInt(date2Data.getRejectedFile()));
			newCell6.setCellValue(rejected);
			HSSFCell newCell7 = row_3.createCell(cellCount++);
			String totalPages = String.valueOf(Integer.parseInt(date2Data.getTotalPages()));
			if (totalPages.contains("-"))
				totalPages = "0";
			newCell7.setCellValue(totalPages);
			// uploaded file date-2
			// uploaded page's date-2
			// total Difference uploaded file
			// total Difference uploaded pages
			/*
			 * HSSFCell newCell8 = row_3.createCell(8); BigInteger result2 = new
			 * BigInteger(totalPagesDate2).subtract(new BigInteger(totalPagesDate1));
			 * newCell8.setCellValue(result2.toString());
			 */
		}
		freezeActivitesService.adjustSheetSize(sheet);
		return workBook;
	}

	private Workbook generateExcelTableExport(List<FreezeActivites> date1DataList,
			List<FreezeActivites> date2DataList) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = workBook.createSheet("Records");
		HSSFFont titleFont = workBook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		HSSFFont font = workBook.createFont();
		font.setBold(true);
		HSSFCellStyle titleStyle = workBook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style = workBook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style1 = workBook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));
		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(1);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("Software generated report");
		int cellCount = 0;
		HSSFRow rowHead = sheet.createRow(2);
		
		HSSFCell cell = rowHead.createCell(cellCount++);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("District");
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Sub-District");
		cell.setCellStyle(style);
		
		String oldMonthName = LocalDate.parse(date1DataList.get(0).getDate(), DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1).getMonth().toString();

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Uploaded ("+oldMonthName+")");
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Total Pages ("+oldMonthName+")");
		cell.setCellStyle(style);
		
		String newMonthName = LocalDate.parse(date2DataList.get(0).getDate(), DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1).getMonth().toString();

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Uploaded ("+newMonthName+")");
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Total Pages("+newMonthName+")");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("TOTAL Uploaded");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("TOTAL PAGES");
		cell.setCellStyle(style);
		int count = 3;
		for (FreezeActivites date1Data : date1DataList) {
			cellCount = 0;
			// 2nd data data
			FreezeActivites date2Data = date2DataList.get(count - 3);
			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(count - 3);

			// district
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(date1Data.getDistrict());

			// subDistrict
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(date1Data.getSubDistrict());

			// uploaded file old date
			String uploadedFileOld = date1Data.getUploadedFile();
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(uploadedFileOld);

			// uploaded pages old date
			String totalPagesOld = date1Data.getTotalPages();
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(totalPagesOld);

			// uploaded file new date
			String uploadedFileNew = date2Data.getUploadedFile();
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(Long.parseLong(uploadedFileOld) > Long.parseLong(uploadedFileNew) ? uploadedFileOld
					: uploadedFileNew);

			// uploaded pages new date
			String totalPagesNew = date2Data.getTotalPages();
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(
					Long.parseLong(totalPagesOld) > Long.parseLong(totalPagesNew) ? totalPagesOld : totalPagesNew);

			// total uploaded file
			Long uploadedFile = Long.parseLong(uploadedFileNew) - Long.parseLong(uploadedFileOld);
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(Math.max(uploadedFile, 0));

			// total uploaded pages
			Long totalPages = Long.parseLong(totalPagesNew) - Long.parseLong(totalPagesOld);
			newCel = row_3.createCell(cellCount++);
			newCel.setCellValue(Math.max(totalPages, 0));
		}
		freezeActivitesService.adjustSheetSize(sheet);
		return workBook;

	}

	@GetMapping("updateFreeze")
	@ResponseBody
	public String updateFreezeRecord() {
		List<String> dates = freezeActivitesService.allActivitiesHistoryDates();

		try {
			for (String date : dates) {
				LocalDate date1 = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy"));

				List<FreezeActivites> frezeActivitys = freezeActivitesService.findFreezeActiviteByDate(date);
				for (FreezeActivites f : frezeActivitys) {
					BigInteger countStatusFilesOfSubDistrict = commonService.getCountStatusFilesOfSubDistrict(
							f.getSubDistrict(), "A", f.getDistrict(), date1.toString(), "null");
					f.setQcIgrs(countStatusFilesOfSubDistrict.toString());
					freezeActivitesService.saveFreezeActivite(f);
				}
			}
			return "Running Succesfully";
		} catch (Exception e) {
			e.printStackTrace();
			return "Something Wrong";
		}

	}

}

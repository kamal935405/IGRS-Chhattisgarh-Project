package com.verify.service;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.QuoteMode;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ak.controllers.CommonController;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.RejectFileService;
import com.ak.utils.Utils;
import com.verify.modals.DailyReport;
import com.verify.modals.FreezeActivites;
import com.verify.repository.DailyReportRepository;

@Component
@Transactional
public class ScanningServiceImpl implements ScanningService {

	@Autowired
	private Utils utils;

	@Autowired
	private DailyReportRepository dailyReportRepository;

	@Autowired
	private CommonService commonService;

	@Autowired
	private FreezeActivitesService freezeActivitesService;
	
	@Autowired
	private RejectFileService rejectFileService;

	@Autowired
	private CommonController commonController;
	
	
	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public ByteArrayInputStream downloadScanningHeaderTemplate() {
		final CSVFormat format = CSVFormat.DEFAULT.withQuoteMode(QuoteMode.MINIMAL);
		try (ByteArrayOutputStream out = new ByteArrayOutputStream();
				CSVPrinter csvPrinter = new CSVPrinter(new PrintWriter(out), format);) {

			// header
			csvPrinter.printRecord(Arrays.asList(utils.getScanningHeader()));
			// recored
			ArrayList<String> allDistricts = commonService.getAllDistricts();
			allDistricts.forEach(district -> {
				ArrayList<String> allSubDistrictByDistrict = commonService.getAllSubDistrictByDistrict(district);

				allSubDistrictByDistrict.forEach(subDistrict -> {
					try {
						csvPrinter.printRecord("", district, subDistrict);
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				});

			});

			csvPrinter.flush();
			return new ByteArrayInputStream(out.toByteArray());
		} catch (IOException e) {
			throw new RuntimeException("fail to import CSV file: " + e.getMessage());
		}

	}

	public boolean hasCSVFormat(MultipartFile file) {
		String TYPE = "text/csv";
		return TYPE.equals(file.getContentType());
	}

	@Override
	public StringBuffer saveCSVFile(MultipartFile csvFile, HttpServletRequest request) {
		try {
			List<DailyReport> csvToDailyReport = csvToDailyReport(csvFile.getInputStream());

			for (DailyReport dailyReport : csvToDailyReport) {
				DailyReport findByDistrictAndSubDistrict = dailyReportRepository
						.findByDistrictAndSubDistrict(dailyReport.getDistrict(), dailyReport.getSubDistrict());
				if (findByDistrictAndSubDistrict == null) {
					findByDistrictAndSubDistrict = new DailyReport(dailyReport.getDistrict(),
							dailyReport.getSubDistrict(), dailyReport.getTotalScanning());

				} else {
					findByDistrictAndSubDistrict.setTotalScanning(
							findByDistrictAndSubDistrict.getTotalScanning() + dailyReport.getTotalScanning());
				}
				dailyReportRepository.save(findByDistrictAndSubDistrict);

			}

		} catch (RuntimeException e) {
			e.printStackTrace();
			return new StringBuffer("Header mismatch !!");
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	private List<DailyReport> csvToDailyReport(InputStream is) {
		try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
				CSVParser csvParser = new CSVParser(fileReader, CSVFormat.DEFAULT.withFirstRecordAsHeader()
						.withIgnoreHeaderCase().withTrim().withHeader(utils.getScanningHeader()));) {

			List<DailyReport> dailyReport = new ArrayList<DailyReport>();

			Iterable<CSVRecord> csvRecords = csvParser.getRecords();

			for (CSVRecord csvRecord : csvRecords) {
				try {
					String district = csvRecord.get("District");
					String subDistrict = csvRecord.get("SubDistrict");
					String scanning = csvRecord.get("Total Scanning");

					DailyReport user = new DailyReport(district, subDistrict, Long.valueOf(scanning));
					dailyReport.add(user);
				} catch (Exception e) {

				}
			}

			return dailyReport;
		} catch (IOException e) {
			throw new RuntimeException("fail to parse CSV file: " + e.getMessage());
		}

	}

	@Override
	public List<Map<String, String>> findScanningDataByUserID(String userId) {

		List<Map<String, String>> data = new ArrayList<Map<String, String>>();

		ArrayList<String> allDistricts = commonService.getAllDistricts(userId);
		for (String district : allDistricts) {

			ArrayList<String> allSubDistrictByUserId;
			if (userId.equals("root"))
				allSubDistrictByUserId = commonService.getAllSubDistrictByDistrict(district);
			else
				allSubDistrictByUserId = commonService.getAllSubDistrictByUserId(userId, district);

			for (String subDistrict : allSubDistrictByUserId) {

				DailyReport findByDistrictAndSubDistrict = dailyReportRepository.findByDistrictAndSubDistrict(district,
						subDistrict);
				Map<String, String> map = new HashMap<String, String>();
				map.put("district", district);
				map.put("subDistrict", subDistrict);

				long dataEntry = commonService.getTotalUploadedInSubDistrict(district, subDistrict, false);
				map.put("dataEntry", String.valueOf(dataEntry));
				Long totalScanning = 0L;
				try {
					totalScanning = findByDistrictAndSubDistrict.getTotalScanning();
				} catch (Exception e) {
					totalScanning = 0L;
				}

				if (totalScanning.compareTo(dataEntry) < 0)
					totalScanning = dataEntry;
				map.put("scan", totalScanning.toString());

				long pdfUpload = commonService.getTotalUploadedInSubDistrict(district, subDistrict, true);
				map.put("pdfUpload", String.valueOf(pdfUpload));

				long totalNeelQCCount = commonService.getTotalNeelQCCount(district, subDistrict);
				map.put("qcNeel", String.valueOf(totalNeelQCCount));

				long totalIGRSQCCount = commonService.getTotalIGRSQCCount(district, subDistrict);
				map.put("qcIGRS", String.valueOf(totalIGRSQCCount));

				data.add(map);
			}

		}

		return data;
	}

	@Override
	public ByteArrayInputStream downloadDailyProgressReport(List<Map<String, String>> dailyProgressData) {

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

		titleCell.setCellValue("Software Generated Monthly Progress Report");

		HSSFRow rowHead = sheet.createRow(2);

		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);

		cell = rowHead.createCell(1);
		cell.setCellValue("Month Name");
		cell.setCellStyle(style);

		cell = rowHead.createCell(2);
		cell.setCellValue("Total Upload");
		cell.setCellStyle(style);

		cell = rowHead.createCell(3);
		cell.setCellValue("Total Approved");
		cell.setCellStyle(style);

		/*
		 * cell = rowHead.createCell(4); cell.setCellValue("Approved Percentage");
		 * cell.setCellStyle(style);
		 */

		cell = rowHead.createCell(4);
		cell.setCellValue("Total Reject");
		cell.setCellStyle(style);

		/*
		 * cell = rowHead.createCell(6); cell.setCellValue("Reject Percentage");
		 * cell.setCellStyle(style);
		 */

		/*
		 * cell = rowHead.createCell(7); cell.setCellValue("QC By IGRS");
		 * cell.setCellStyle(style);
		 */

		int count = 3;
		for (Map<String, String> dailyProgress : dailyProgressData) {

			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue(count - 3);
			// district
			HSSFCell newCell = row_3.createCell(1);
			newCell.setCellValue(dailyProgress.get("monthName"));

			// sub-District
			HSSFCell newCell2 = row_3.createCell(2);
			newCell2.setCellValue(dailyProgress.get("totalUpload"));

			// scan deed
			HSSFCell newCell3 = row_3.createCell(3);
			newCell3.setCellValue(dailyProgress.get("totalApproveIGRS"));

			/*
			 * // data entry deed HSSFCell newCell4 = row_3.createCell(4);
			 * newCell4.setCellValue(dailyProgress.get("totalApprovePercentage"));
			 */

			// upload deed with PDF
			HSSFCell newCell5 = row_3.createCell(4);
			newCell5.setCellValue(dailyProgress.get("totalRejectIGRS"));

			/*
			 * HSSFCell newCell6 = row_3.createCell(6);
			 * newCell6.setCellValue(dailyProgress.get("totalRejectPercentage"));
			 */
			/*
			 * // QC By IGRS HSSFCell newCell7 = row_3.createCell(7);
			 * newCell7.setCellValue(dailyProgress.get("qcIGRS"));
			 */

		}
		try {
			// adjust sheet column
			freezeActivitesService.adjustSheetSize(sheet);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			// write workbook to the output-stream
			workBook.write(outputStream);
			workBook.close();
			// Convert output-stream to the input-stream and return it
			return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException e) {
			// an exception when workbook not be write to the output-stream successfully
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public List<Map<String, String>> findScanningDataWithMonth(Users userDetails) throws ParseException {

		List<Map<String, String>> result = new ArrayList<Map<String, String>>();
		ArrayList<String> district=new ArrayList<String>();
		if (userDetails.getUserId().equals("root")) {
			district = commonService.getAllDistricts();
		} else {
			district = userDetails.getDistrict();
		}
		

		List<String> allDates = freezeActivitesService.allActivitiesHistoryDates();
		
		List<String> filterDates=new ArrayList<String>();
		//filtering dates 
		//showing data after February month 
		for(String date:allDates) {
			SimpleDateFormat sdf=new SimpleDateFormat("dd-MM-yyyy");  
            Date date1 = sdf.parse(date);
            Date date2 = sdf.parse("31-01-2023");
            if(date1.after(date2)){
    			SimpleDateFormat format=new SimpleDateFormat("dd-MM-yyyy");  
            	filterDates.add(format.format(date1));
            }
		}
		

		for (String secondDate : filterDates) {

			String firstDate = freezeActivitesService.getDateBefore(secondDate,allDates);
			Map<String, String> map = new HashMap<String, String>();
			map.put("secondDate", secondDate);
			map.put("firstDate", firstDate);
			map.put("monthName", getMonthName(secondDate, true, true));

			Double totalUpload = 0d;
			Double totalApproveIGRS = 0d;
			Double totalRejectIGRS = 0d;
			if (firstDate == null) {
				continue;

			} else {

				for (String District : district) {
					ArrayList<String> allSubDistrictByDistrict = commonService
							.getAllSubDistrictByDistrict(District.split("\\(")[0]);
					for (String SubDistrict : allSubDistrictByDistrict) {

						Double approveCount = 0d;
						Double rejectCount = 0d;
						Double totalUploadCount = 0d;

						FreezeActivites fd1 = freezeActivitesService.findFreezeActivitesByDistrictAndSubDistrictAndDate(
								District.split("\\(")[0], SubDistrict.split("\\(")[0], firstDate);
						FreezeActivites fd2 = freezeActivitesService.findFreezeActivitesByDistrictAndSubDistrictAndDate(
								District.split("\\(")[0], SubDistrict.split("\\(")[0], secondDate);

						// getting approve count by all District
						Double approveFile1 = Double.parseDouble(fd1.getQcIgrs());
						Double approveFile2 = Double.parseDouble(fd2.getQcIgrs());
						approveCount = approveFile2 - approveFile1;

						//in case of total approve files are in minus
	                    //getting approve count form main table 
	                    if (approveCount < 0)	           
	                    	approveCount=commonService.getApproveCountByDistrictSubDistrictAndDates(firstDate,secondDate,fd1.getDistrict(),fd1.getSubDistrict());
	                    

						totalApproveIGRS = totalApproveIGRS + approveCount;

						// getting reject file count
						rejectCount = rejectFileService.getRejectFileCountByVerfiedByAndVerfiedDate(firstDate,
								secondDate, fd1.getDistrict(), fd1.getSubDistrict());
						totalRejectIGRS = Double.max(totalRejectIGRS, 0);
						totalRejectIGRS = totalRejectIGRS + rejectCount;

						// getting total upload file count
						Double sumOfTotalUploadedFile1 = Double.parseDouble(fd1.getUploadedFile());
						Double sumOfTotalUploadedFile2 = Double.parseDouble(fd2.getUploadedFile());
				        totalUploadCount = sumOfTotalUploadedFile2 - sumOfTotalUploadedFile1;
						
						 if (totalUploadCount <= 0)
							 totalUploadCount = (double) 0;
						
						 totalUpload = totalUpload + totalUploadCount;
						
					}
				}

			}

			map.put("totalUpload", String.valueOf(totalUpload.longValue()));
			map.put("totalApproveIGRS", String.valueOf(totalApproveIGRS.longValue()));
			map.put("totalRejectIGRS", String.valueOf(totalRejectIGRS.longValue()));
			
			if (totalUpload == 0) {
				Double totalApprovePercentage = 0d;
				map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
				Double totalRejectPercentage = 0d;
				map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
			} else {
				Double totalApprovePercentage = (totalApproveIGRS * 100d) / totalUpload;
				map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
				Double totalRejectPercentage = (totalRejectIGRS * 100d) / totalUpload;
				map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
			}

			result.add(map);

		}

		return result;
	}

	@Override
	public List<Map<String, String>> findScanningDataWithCurrentMonth(Users userDetails) {
		List<Map<String, String>> result = new ArrayList<Map<String, String>>();
		ArrayList<String> district =  new ArrayList<String>();
		
		if(userDetails.getUserId().equals("root")) {
			district=commonService.getAllDistricts();
		}
		else {
			district=userDetails.getDistrict();
		}
		
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
		Date date = new Date();
		String currentDate = formatter.format(date);

		// getting first date of current month
		String[] split = formatter.format(date).split("-");
		String startDate = "01" + "-" + split[1] + "-" + split[2];

		Map<String, String> map = new HashMap<String, String>();
		map.put("secondDate", currentDate);
		map.put("firstDate", startDate);
		map.put("monthName", "Current Month-2023");

		startDate = commonController.formatQueryDate(startDate);
		currentDate = commonController.formatQueryDate(currentDate);

		Double totalUpload = 0d;
		Double totalApproveIGRS = 0d;
		Double totalRejectIGRS = 0d;

		for (String District : district) {
			ArrayList<String> allSubDistrictByDistrict = commonService
					.getAllSubDistrictByDistrict(District.split("\\(")[0]);
			for (String SubDistrict : allSubDistrictByDistrict) {

				// getting current month count from main tables
				ArrayList<Map<String, String>> totalUploadedFilesBetweenDates = commonService
						.getTotalUploadedFilesBetweenDates(District.split("\\(")[0], SubDistrict, startDate,
								currentDate);

				// Upload Count
				String uploadCount = totalUploadedFilesBetweenDates.get(0).get("UploadCount");
				totalUpload = totalUpload + Double.parseDouble(uploadCount);

				// Approve Count
				String approveCount = totalUploadedFilesBetweenDates.get(0).get("ApproveCount");
				totalApproveIGRS = totalApproveIGRS + Double.parseDouble(approveCount);

				// Reject Count
				String rejectCount = totalUploadedFilesBetweenDates.get(0).get("RejectCount");
				totalRejectIGRS = totalRejectIGRS + Double.parseDouble(rejectCount);

			}

		}
		/* totalRejectIGRS = Double.max(totalRejectIGRS, 0); */
		map.put("totalUpload", String.valueOf(totalUpload.longValue()));
		map.put("totalApproveIGRS", String.valueOf(totalApproveIGRS.longValue()));
		map.put("totalRejectIGRS", String.valueOf(totalRejectIGRS.longValue()));

		if (totalUpload == 0) {
			Double totalApprovePercentage = 0d;
			map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
			Double totalRejectPercentage = 0d;
			map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
		} else {
			Double totalApprovePercentage = (totalApproveIGRS * 100d) / totalUpload;
			map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
			Double totalRejectPercentage = (totalRejectIGRS * 100d) / totalUpload;
			map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
		}

		result.add(map);

		return result;
	}

	private String getMonthName(String date, boolean withYear, boolean minusOneMonth) throws ParseException {

		if (withYear) {
			LocalDate parse1 = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy"));

			LocalDate parse2 = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1);

			return minusOneMonth ? parse2.getMonth().name() + "-" + parse2.getYear()
					: parse1.getMonth().name() + "-" + parse1.getYear();

		} else {
			return minusOneMonth
					? LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1).getMonth().name()
					: LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy")).getMonth().name();

		}

	}

	@Override
	public List<Map<String, String>> getMonthlyWiseAllDistrictData(String firstDate, String secondDate) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();

		List<FreezeActivites> firstDateData = freezeActivitesService.findFreezeActiviteByDate(firstDate);
		List<FreezeActivites> secondDateData = freezeActivitesService.findFreezeActiviteByDate(secondDate);

		for (int i = 0; i < firstDateData.size(); i++) {
			FreezeActivites fd1 = firstDateData.get(i);
			FreezeActivites fd2 = secondDateData.get(i);

			Map<String, String> map = new HashMap<String, String>();
			map.put("district", fd1.getDistrict());
			map.put("subDistrict", fd1.getSubDistrict());
			map.put("firstDate", firstDate);
			map.put("secondDate", secondDate);

			Double totalUpload = 0d;
			Double totalApproveIGRS = 0d;
			Double totalRejectIGRS = 0d;

			if (firstDate == null) {
				continue;

			} else {

				Double approveFile1 = Double.parseDouble(fd1.getQcIgrs());
				Double approveFile2 = Double.parseDouble(fd2.getQcIgrs());
				
				totalApproveIGRS = approveFile2 - approveFile1;

				if (totalApproveIGRS <= 0)
					totalApproveIGRS = (double) 0;

				/*
				 * if (approveFile1 > approveFile2) totalApproveIGRS = approveFile1 -
				 * approveFile2; else totalApproveIGRS = approveFile2 - approveFile1;
				 */

				

				/*
				 * Double sumOfIGRSReject1 = Double.parseDouble(fd1.getRejectedFile()); Double
				 * sumOfIGRSReject2 = Double.parseDouble(fd2.getRejectedFile()); totalRejectIGRS
				 * = sumOfIGRSReject2 - sumOfIGRSReject1;
				 */

				Double sumOfTotalUploadedFile1 = Double.parseDouble(fd1.getUploadedFile());
				Double sumOfTotalUploadedFile2 = Double.parseDouble(fd2.getUploadedFile());
				
				Double result = sumOfTotalUploadedFile2 - sumOfTotalUploadedFile1;
				
				 if (result <= 0)
					 result = (double) 0;
				
				 totalUpload = totalUpload + result;
					/*
					 * if (sumOfTotalUploadedFile1 > sumOfTotalUploadedFile2) totalUpload =
					 * sumOfTotalUploadedFile1 - sumOfTotalUploadedFile2; else totalUpload =
					 * sumOfTotalUploadedFile2 - sumOfTotalUploadedFile1;
					 */
			}

			totalRejectIGRS = Double.max(totalRejectIGRS, 0);
			map.put("totalUpload", String.valueOf(totalUpload.longValue()));
			map.put("totalApproveIGRS", String.valueOf(totalApproveIGRS.longValue()));
			map.put("totalRejectIGRS", "0");

		
			data.add(map);
		}
		
		//formatting date in query format
		firstDate = commonController.formatQueryDate(firstDate);
		secondDate = commonController.formatQueryDate(secondDate);
		
		
		List<Object[]> rejectRecords =rejectFileService.getRejectFileCount(firstDate,secondDate);
		
		
		for (Object[] reject : rejectRecords) {
			String District = reject[0].toString();
			String SubDistrict = reject[1].toString();
			for (int j = 0; j < data.size(); j++) {
				if (District.equals(data.get(j).get("district")) && SubDistrict.equals(data.get(j).get("subDistrict"))) {
					data.get(j).put("totalRejectIGRS", reject[2].toString());
					break;
				}

			}

		}

		return data;
	}

	@Override
	public InputStream downloadMonthlyWiseReport(List<Map<String, String>> monthlyWiseData, String monthName) {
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

		titleCell.setCellValue("Software Generated " + monthName + " All District Data");

		HSSFRow rowHead = sheet.createRow(2);

		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);

		cell = rowHead.createCell(1);
		cell.setCellValue("District");
		cell.setCellStyle(style);

		cell = rowHead.createCell(2);
		cell.setCellValue("Sub-District");
		cell.setCellStyle(style);

		cell = rowHead.createCell(3);
		cell.setCellValue("Total Uploaded Files In " + monthName);
		cell.setCellStyle(style);

		cell = rowHead.createCell(4);
		cell.setCellValue("Total Files Approve By IGRS In " + monthName);
		cell.setCellStyle(style);

		cell = rowHead.createCell(5);
		cell.setCellValue("Total Files Reject By IGRS In " + monthName);
		cell.setCellStyle(style);

		int count = 3;
		for (Map<String, String> month : monthlyWiseData) {

			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue(count - 3);
			// district
			HSSFCell newCell = row_3.createCell(1);
			newCell.setCellValue(month.get("district"));

			// sub-District
			HSSFCell newCell2 = row_3.createCell(2);
			newCell2.setCellValue(month.get("subDistrict"));

			// scan deed
			HSSFCell newCell3 = row_3.createCell(3);
			newCell3.setCellValue(month.get("totalUpload"));

			// data entry deed
			HSSFCell newCell4 = row_3.createCell(4);
			newCell4.setCellValue(month.get("totalApproveIGRS"));

			// upload deed with PDF
			HSSFCell newCell5 = row_3.createCell(5);
			newCell5.setCellValue(month.get("totalRejectIGRS"));

		}
		try {
			// adjust sheet column
			freezeActivitesService.adjustSheetSize(sheet);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			// write workbook to the output-stream
			workBook.write(outputStream);
			workBook.close();
			// Convert output-stream to the input-stream and return it
			return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException e) {
			// an exception when workbook not be write to the output-stream successfully
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public List<Map<String, String>> getMonthlyWiseData(String firstDate, String secondDate, ArrayList<String> district,
			ArrayList<String> subDistrict) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();

		// removing last empty element
		if (subDistrict.get(subDistrict.size() - 1).equals("\r\n")) {
			subDistrict.remove(subDistrict.size() - 1);
		}

		for (String District : district) {
			for (String SubDistrict : subDistrict) {
				FreezeActivites fd1 = freezeActivitesService.findFreezeActivitesByDistrictAndSubDistrictAndDate(
						District.split("\\(")[0], SubDistrict.split("\\(")[0], firstDate);
				FreezeActivites fd2 = freezeActivitesService.findFreezeActivitesByDistrictAndSubDistrictAndDate(
						District.split("\\(")[0], SubDistrict.split("\\(")[0], secondDate);

				Map<String, String> map = new HashMap<String, String>();
				map.put("firstDate",firstDate);
				map.put("secondDate",secondDate);
				map.put("district", fd1.getDistrict());
				map.put("subDistrict", fd1.getSubDistrict());

				Double totalUpload = 0d;
				Double totalApproveIGRS = 0d;
				Double totalRejectIGRS = 0d;

				if (firstDate == null) {
					continue;

				} else {

					Double approveFile1 = Double.parseDouble(fd1.getQcIgrs());
					Double approveFile2 = Double.parseDouble(fd2.getQcIgrs());
					
					totalApproveIGRS = approveFile2 - approveFile1;
					//in case of total approve files are in minus
					//getting approve count form main table 
					if (totalApproveIGRS < 0)
					{
						totalApproveIGRS=commonService.getApproveCountByDistrictSubDistrictAndDates(firstDate,secondDate,fd1.getDistrict(),fd1.getSubDistrict());
					}
						
					// getting reject file count
					totalRejectIGRS = rejectFileService.getRejectFileCountByVerfiedByAndVerfiedDate(firstDate,
							secondDate, fd1.getDistrict(), fd1.getSubDistrict());

					Double sumOfTotalUploadedFile1 = Double.parseDouble(fd1.getUploadedFile());
					Double sumOfTotalUploadedFile2 = Double.parseDouble(fd2.getUploadedFile());
					
					
					Double result = sumOfTotalUploadedFile2 - sumOfTotalUploadedFile1;
					
					 if (result <= 0)
						 result = (double) 0;
					
					 totalUpload = totalUpload + result;

					/*
					 * if (sumOfTotalUploadedFile1 > sumOfTotalUploadedFile2) totalUpload =
					 * sumOfTotalUploadedFile1 - sumOfTotalUploadedFile2; else totalUpload =
					 * sumOfTotalUploadedFile2 - sumOfTotalUploadedFile1;
					 */
				}

				totalRejectIGRS = Double.max(totalRejectIGRS, 0);
				map.put("totalUpload", String.valueOf(totalUpload.longValue()));
				map.put("totalApproveIGRS", String.valueOf(totalApproveIGRS.longValue()));
				map.put("totalRejectIGRS", String.valueOf(totalRejectIGRS.longValue()));

				if (totalUpload == 0) {
					map.put("totalApprovePercentage", "0");
					map.put("totalRejectPercentage", "0");
				} else {
					Double totalApprovePercentage = (totalApproveIGRS * 100d) / totalUpload;
					map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));

					Double totalRejectPercentage = (totalRejectIGRS * 100d) / totalUpload;
					map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
				}
				data.add(map);
			}
		}

		return data;
	}

	@Override
	public List<Map<String, String>> findScanningDataWithMonth() throws ParseException {
		 List<Map<String, String>> result = new ArrayList<Map<String, String>>();
	        
	        List<String> allDates = freezeActivitesService.allActivitiesHistoryDates();

	        List<String> filterDates = new ArrayList<String>();
	        
	        
	     // filtering dates
			// showing data after February month
			for (String date : allDates) {
				SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
				Date date1 = sdf.parse(date);
				Date date2 = sdf.parse("31-01-2023");
				if (date1.after(date2)) {
					SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
					filterDates.add(format.format(date1));
				}
			}
        
	   
	        for (String secondDate : filterDates) {
	            String firstDate = freezeActivitesService.getDateBefore(secondDate,allDates);
	            Map<String, String> map = new HashMap<String, String>();
	            map.put("secondDate", secondDate);
	            map.put("firstDate", firstDate);
	            map.put("monthName", getMonthName(secondDate, true, true));

	            Double totalUpload = 0d;
	            Double totalApproveIGRS = 0d;
	            Double totalRejectIGRS = 0d;
	            if (firstDate == null) {
	                continue;

	            } else {
	            	List<FreezeActivites> fd1 = freezeActivitesService.findFreezeActiviteByDate(firstDate);
	            	List<FreezeActivites> fd2 = freezeActivitesService.findFreezeActiviteByDate(secondDate);
	            	
	            	// getting approve count by all District
	            	
	            	for(int i=0;i<fd1.size();i++) {

	            		Double approveCount = 0d;
						Double totalUploadCount = 0d;						
	            		
	            		Double approveFile1 = Double.parseDouble(fd1.get(i).getQcIgrs());
						Double approveFile2 = Double.parseDouble(fd2.get(i).getQcIgrs());
						approveCount = approveFile2 - approveFile1;
						
						
						//in case of total approve files are in minus
	                    //getting approve count form main table 
	                    if (approveCount < 0)	           
	                    	approveCount=commonService.getApproveCountByDistrictSubDistrictAndDates(firstDate,secondDate,fd1.get(i).getDistrict(),fd1.get(i).getSubDistrict());

	                    totalApproveIGRS = totalApproveIGRS + approveCount;
	                    
	                    // getting total upload file count
						Double sumOfTotalUploadedFile1 = Double.parseDouble(fd1.get(i).getUploadedFile());
						Double sumOfTotalUploadedFile2 = Double.parseDouble(fd2.get(i).getUploadedFile());
						totalUploadCount = sumOfTotalUploadedFile2 - sumOfTotalUploadedFile1;

						if (totalUploadCount <= 0)
							totalUploadCount = (double) 0;

						totalUpload = totalUpload + totalUploadCount;

						
						
	            	}
	            }

	            // getting reject file count
	            totalRejectIGRS=rejectFileService.getRejectFileCountBetweenDates(firstDate, secondDate);
				/*
				 * totalRejectIGRS = Double.max(totalRejectIGRS, 0); totalRejectIGRS =
				 * totalRejectIGRS + rejectCount;
				 */
	            
	            
	            
	            
	            totalRejectIGRS = Double.max(totalRejectIGRS, 0);
	            map.put("totalUpload", String.valueOf(totalUpload.longValue()));
	            map.put("totalApproveIGRS", String.valueOf(totalApproveIGRS.longValue()));

	            Double totalApprovePercentage = (totalApproveIGRS * 100d) / totalUpload;
	            map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
	            map.put("totalRejectIGRS", String.valueOf(totalRejectIGRS.longValue()));

	            Double totalRejectPercentage = (totalRejectIGRS * 100d) / totalUpload;
	            map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));

	            result.add(map);

	        }

	        return result;
	}

	@Override
	public InputStream downloadclientWiseTableDataReport(List<Map<String, String>> clientWiseData, String monthName) {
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

		titleCell.setCellValue("Software Generated " + monthName + " All District Data");

		HSSFRow rowHead = sheet.createRow(2);

		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);

		cell = rowHead.createCell(1);
		cell.setCellValue("User-Id");
		cell.setCellStyle(style);

		cell = rowHead.createCell(2);
		cell.setCellValue("Total Files Approve");
		cell.setCellStyle(style);

		cell = rowHead.createCell(3);
		cell.setCellValue("Total Files Reject");
		cell.setCellStyle(style);

		int count = 3;
		for (Map<String, String> month : clientWiseData) {

			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue(count - 3);
			//userid
			HSSFCell newCell = row_3.createCell(1);
			newCell.setCellValue(month.get("UserId"));

			//Approve Count
			HSSFCell newCell2 = row_3.createCell(2);
			newCell2.setCellValue(month.get("ApproveCount"));

			//Reject Count
			HSSFCell newCell3 = row_3.createCell(3);
			newCell3.setCellValue(month.get("RejectCount"));

		}
		try {
			// adjust sheet column
			freezeActivitesService.adjustSheetSize(sheet);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			// write workbook to the output-stream
			workBook.write(outputStream);
			workBook.close();
			// Convert output-stream to the input-stream and return it
			return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException e) {
			// an exception when workbook not be write to the output-stream successfully
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public InputStream downloadUserIdWiseDataReport(List<Map<String, String>> useridWiseData, String monthName,String clientName) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 9));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");

		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(1);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);

		titleCell.setCellValue("Software Generated " + monthName + "-"+clientName+" Data");

		HSSFRow rowHead = sheet.createRow(2);

		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);

		cell = rowHead.createCell(1);
		cell.setCellValue("User-Id");
		cell.setCellStyle(style);

		cell = rowHead.createCell(2);
		cell.setCellValue("Dates");
		cell.setCellStyle(style);

		cell = rowHead.createCell(3);
		cell.setCellValue("Approve Files");
		cell.setCellStyle(style);

		cell = rowHead.createCell(4);
		cell.setCellValue("Reject Files");
		cell.setCellStyle(style);


		int count = 3;
		for (Map<String, String> month : useridWiseData) {

			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue(count - 3);
			// user-id
			HSSFCell newCell = row_3.createCell(1);
			newCell.setCellValue(month.get("userid"));

			// dates
			HSSFCell newCell2 = row_3.createCell(2);
			newCell2.setCellValue(month.get("date"));

			// approve count
			HSSFCell newCell3 = row_3.createCell(3);
			newCell3.setCellValue(month.get("approveCount"));

			// reject count
			HSSFCell newCell4 = row_3.createCell(4);
			newCell4.setCellValue(month.get("rejectCount"));


		}
		try {
			// adjust sheet column
			freezeActivitesService.adjustSheetSize(sheet);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			// write workbook to the output-stream
			workBook.write(outputStream);
			workBook.close();
			// Convert output-stream to the input-stream and return it
			return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException e) {
			// an exception when workbook not be write to the output-stream successfully
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public List<Map<String, String>> findScanningDataWithCurrentMonth() {
		List<Map<String, String>> result = new ArrayList<Map<String, String>>();
		ArrayList<String> district =  new ArrayList<String>();
		
		
	   district=commonService.getAllDistricts();
		
	   List<String> allDates = freezeActivitesService.allActivitiesHistoryDates();
	   
	   
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
		Date date = new Date();
		String currentDate = formatter.format(date);

		// getting first date of current month
		//String[] split = formatter.format(date).split("-");
		//String startDate = "01" + "-" + split[1] + "-" + split[2];
		
		String startDate = allDates.get(allDates.size()-1);

		Map<String, String> map = new HashMap<String, String>();
		map.put("secondDate", currentDate);
		map.put("firstDate", startDate);
		map.put("monthName", "Current Month-2023");

		startDate = commonController.formatQueryDate(startDate);
		currentDate = commonController.formatQueryDate(currentDate);

		Double totalUpload = 0d;
		Double totalApproveIGRS = 0d;
		Double totalRejectIGRS = 0d;

		/*
		 * for (String District : district) { // getting current month count from main
		 * tables ArrayList<Map<String, String>> totalUploadedFilesBetweenDates =
		 * commonService .getTotalUploadedFilesBetweenDates(District.split("\\(")[0],
		 * startDate, currentDate);
		 * 
		 * // Upload Count String uploadCount =
		 * totalUploadedFilesBetweenDates.get(0).get("UploadCount"); totalUpload =
		 * totalUpload + Double.parseDouble(uploadCount);
		 * 
		 * // Approve Count String approveCount =
		 * totalUploadedFilesBetweenDates.get(0).get("ApproveCount"); totalApproveIGRS =
		 * totalApproveIGRS + Double.parseDouble(approveCount);
		 * 
		 * 
		 * }
		 */
		//getting total approve count using union query
		String approveCountQuery ="select sum(totalCount) from ("
				+ "select count(*) as totalCount from balod where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "')"
				+ "UNION select count(*) as totalCount  from balodabazar where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from bastar where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from bemetara where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from bilaspur where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from dantewada where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "')"
				+ "UNION select count(*) as totalCount  from dhamtari where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "')"
				+ "UNION select count(*) as totalCount  from durg where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from gariyaband where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from janjgirchampa where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from jashpur where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from kanker where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from kawardha where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from korba where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from koriya where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from mahasamund where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from mungeli where Status='A'   and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from raigarh where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from raipur where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from rajnandgaon where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from sarguja where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ ") as eachTableCount;";
		
	
		////getting total upload count using union query
		String uploadCountQuery ="select sum(totalCount) from ("
				+ "select count(*) as totalCount from balod where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "')"
				+ "UNION select count(*) as totalCount  from balodabazar where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from bastar where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from bemetara where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from bilaspur where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from dantewada where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "')"
				+ "UNION select count(*) as totalCount  from dhamtari where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "')"
				+ "UNION select count(*) as totalCount  from durg where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from gariyaband where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from janjgirchampa where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from jashpur where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from kanker where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from kawardha where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from korba where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from koriya where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from mahasamund where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from mungeli where Status='A'   and (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from raigarh where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from raipur where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from rajnandgaon where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ "UNION select count(*) as totalCount  from sarguja where   (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '"+ startDate + "' AND '" + currentDate + "') "
				+ ") as eachTableCount;";
		
		
		Object approveCount = sessionFactory.getCurrentSession().createSQLQuery(approveCountQuery).getSingleResult();
		totalApproveIGRS=Double.parseDouble(approveCount.toString());  
		
		
		Object uploadCount = sessionFactory.getCurrentSession().createSQLQuery(uploadCountQuery).getSingleResult();
		totalUpload=Double.parseDouble(uploadCount.toString());
		
		
		//getting total reject count between month start date and current day date
		List<Object[]> rejectFileCount = rejectFileService.getRejectFileCount(startDate,currentDate);
		for (Object[] reject : rejectFileCount) {
			String rejectCount = reject[2].toString();
			totalRejectIGRS=totalRejectIGRS + Double.parseDouble(rejectCount);	
		}

		/* totalRejectIGRS = Double.max(totalRejectIGRS, 0); */
		map.put("totalUpload", String.valueOf(totalUpload.longValue()));
		map.put("totalApproveIGRS", String.valueOf(totalApproveIGRS.longValue()));
		map.put("totalRejectIGRS",String.valueOf(totalRejectIGRS.longValue()));

		if (totalUpload == 0) {
			Double totalApprovePercentage = 0d;
			map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
			Double totalRejectPercentage = 0d;
			map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
		} else {
			Double totalApprovePercentage = (totalApproveIGRS * 100d) / totalUpload;
			map.put("totalApprovePercentage", String.format("%.3f", totalApprovePercentage).concat("%"));
			Double totalRejectPercentage = (totalRejectIGRS * 100d) / totalUpload;
			map.put("totalRejectPercentage", String.format("%.3f", totalRejectPercentage).concat("%"));
		}
		
		result.add(map);

		return result;
	}

	
}
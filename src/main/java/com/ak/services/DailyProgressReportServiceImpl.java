package com.ak.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ak.daos.DailyProgressReportDao;
import com.verify.service.FreezeActivitesService;

@Service("DailyProgressReportService")
public class DailyProgressReportServiceImpl implements DailyProgressReportService {

	@Autowired
	private DailyProgressReportDao dailyProgressReportDao;
	
	@Autowired
	private FreezeActivitesService freezeActivitesService;
	

	private static final String documentsInNos = "Documents In Nos";
	
	
	@Override
	public ArrayList<Map<String, String>>[] getDailyProgressReportData(String uId, HttpServletRequest request) {

		return dailyProgressReportDao.getDailyProgressReportData(uId, request);
	}

	@Override
	public InputStream downloadDailyProgressReport(ArrayList<Map<String, String>> dailyData,ArrayList<Map<String, String>> totalDailyData) {
		
		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = workBook.createSheet("Records");

	    //setting width of the each columns
		 sheet.setColumnWidth(0, 5 * 256);
		 sheet.setColumnWidth(1, 20 * 256);
		 sheet.setColumnWidth(2, 20 * 256);
		 sheet.setColumnWidth(3, 17 * 256);
		 sheet.setColumnWidth(4, 17 * 256);
		 sheet.setColumnWidth(5, 17 * 256);
		 sheet.setColumnWidth(6, 17 * 256);
		 sheet.setColumnWidth(7, 17 * 256);
		 sheet.setColumnWidth(8, 17 * 256);
		 sheet.setColumnWidth(9, 17 * 256);
		 sheet.setColumnWidth(10, 17 * 256);
		 sheet.setColumnWidth(11, 17 * 256);
		
	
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
		style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);
		 
		
		HSSFCellStyle style1 = workBook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);

		HSSFCellStyle rowStyle = workBook.createCellStyle();
		rowStyle.setAlignment(HorizontalAlignment.CENTER);
		rowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		rowStyle.setBorderTop(BorderStyle.THIN);
		rowStyle.setBorderBottom(BorderStyle.THIN);
		rowStyle.setBorderLeft(BorderStyle.THIN);
		rowStyle.setBorderRight(BorderStyle.THIN);
		
		
		HSSFCellStyle percentageRowStyle = workBook.createCellStyle();
		percentageRowStyle.setAlignment(HorizontalAlignment.CENTER);
		percentageRowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		percentageRowStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
		percentageRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		percentageRowStyle.setBorderTop(BorderStyle.THIN);
		percentageRowStyle.setBorderBottom(BorderStyle.THIN);
		percentageRowStyle.setBorderLeft(BorderStyle.THIN);
		percentageRowStyle.setBorderRight(BorderStyle.THIN);
		
		
		HSSFCellStyle lastRowStyle = workBook.createCellStyle();
		lastRowStyle.setAlignment(HorizontalAlignment.CENTER);
		lastRowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		lastRowStyle.setBorderTop(BorderStyle.THIN);
		lastRowStyle.setBorderBottom(BorderStyle.THIN);
		lastRowStyle.setBorderLeft(BorderStyle.THIN);
		lastRowStyle.setBorderRight(BorderStyle.THIN);
		lastRowStyle.setFont(font);
		
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 9));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");

		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(1);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);

		titleCell.setCellValue("Software Generated Daily Progress Report");

		HSSFRow rowHead = sheet.createRow(2);

		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		sheet.addMergedRegion(new CellRangeAddress(2, 4, 0, 0));
		style.setWrapText(true);
		cell.setCellStyle(style);

		cell = rowHead.createCell(1);
		cell.setCellValue("Name of Districts");
		sheet.addMergedRegion(new CellRangeAddress(2, 4, 1, 1));
		style.setWrapText(true);
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(2);
		cell.setCellValue("Sub Registrar office");
		sheet.addMergedRegion(new CellRangeAddress(2, 4, 2, 2));
		style.setWrapText(true);
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(3);
		cell.setCellValue("Data Entry Status");
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(4);
		cell.setCellValue("Verification Status By IGRS");
		sheet.addMergedRegion(new CellRangeAddress(2, 2, 4, 6));
		style.setWrapText(true);
		cell.setCellStyle(style);
		
		cell = rowHead.createCell(7);
		cell.setCellValue("Rejection Status By IGRS");
		sheet.addMergedRegion(new CellRangeAddress(2, 2, 7, 9));
		style.setWrapText(true);
		cell.setCellStyle(style);
		
		
		cell = rowHead.createCell(10);
		cell.setCellValue("Total Nos of Pages Over Portal");
		
		sheet.addMergedRegion(new CellRangeAddress(2, 3, 10, 10));
		style.setWrapText(true);
		cell.setCellStyle(style);
		
		
		//creating second row
		HSSFRow rowHead1 = sheet.createRow(3);
		rowHead1.setHeight((short) 1000);
		
		HSSFCell cell1 = rowHead1.createCell(3);

		cell1.setCellValue("Total Data Entry  Completed Over Portal Till date");
		style.setWrapText(true);
		cell1.setCellStyle(style);
		
		cell1 = rowHead1.createCell(4);
		cell1.setCellValue("Total Verification Done By IGRS departement");
		sheet.addMergedRegion(new CellRangeAddress(3, 3, 4, 5));
		style.setWrapText(true);
		cell1.setCellStyle(style);
		
		cell1 = rowHead1.createCell(6);
		cell1.setCellValue("Previous Day Verification Done By IGRS departement");
		style.setWrapText(true);
		cell1.setCellStyle(style);
		
		cell1 = rowHead1.createCell(7);
		cell1.setCellValue("Total Rejection Done By IGRS departement");
		sheet.addMergedRegion(new CellRangeAddress(3, 3, 7, 8));
		style.setWrapText(true);
		cell1.setCellStyle(style);
		
		cell1 = rowHead1.createCell(9);
		cell1.setCellValue("Previous Day Rejection Done By IGRS departement");
		style.setWrapText(true);
		cell1.setCellStyle(style);
		
		
		
		// creating third row
		HSSFRow rowHead2 = sheet.createRow(4);
		
		HSSFCell cell2 = rowHead2.createCell(3);
		cell2.setCellValue("Documents In Nos");
		style.setWrapText(true);
		cell2.setCellStyle(style);
		
		cell2 = rowHead2.createCell(4);
		cell2.setCellValue("Documents In Nos");
		style.setWrapText(true);
		cell2.setCellStyle(style);
		
		
		cell2 = rowHead2.createCell(5);
		cell2.setCellValue("Documents In %");
		style.setWrapText(true);
		cell2.setCellStyle(style);
		
		
		cell2 = rowHead2.createCell(6);
		cell2.setCellValue("Documents In Nos");
		style.setWrapText(true);
		cell2.setCellStyle(style);
		
		
		cell2 = rowHead2.createCell(7);
		cell2.setCellValue("Documents In Nos");
		style.setWrapText(true);
		cell2.setCellStyle(style);
		
		cell2 = rowHead2.createCell(8);
		cell2.setCellValue("Documents In %");
		style.setWrapText(true);
		cell2.setCellStyle(style);
		
		cell2 = rowHead2.createCell(9);
		cell2.setCellValue("Documents In Nos");
		style.setWrapText(true);
		cell2.setCellStyle(style);

		
		cell2 = rowHead2.createCell(10);
		cell2.setCellValue("Pages In Nos");
		style.setWrapText(true);
		cell2.setCellStyle(style);

		
		int count = 5;
		int sno=0;
		int temp=0;
		for (Map<String, String> dailyProgress : dailyData) {
			int cellCount=1;
			HSSFRow row_3 = sheet.createRow(count++);
			sno++;
			
			int size =Integer.parseInt(dailyProgress.get("subDistrictCount"));
			// sno
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue(sno);
			newCell0.setCellStyle(rowStyle);
			
			if (temp == 0) {
				temp=size-1;
				if (size > 1)
					sheet.addMergedRegion(new CellRangeAddress((count - 1), (count + size - 2), 1, 1));
				HSSFCell newCell = row_3.createCell(cellCount++);
				newCell.setCellValue(dailyProgress.get("districtName"));
				rowStyle.setWrapText(true);
				newCell.setCellStyle(rowStyle);

			} else {
				temp--;
				cellCount++;
			}
			
			
			// sub-District
			HSSFCell newCell2 = row_3.createCell(cellCount++);
			newCell2.setCellValue(dailyProgress.get("subDistrictName"));
			newCell2.setCellStyle(rowStyle);

			// Total Data Entry uploaded on portal
			HSSFCell newCell3 = row_3.createCell(cellCount++);
			newCell3.setCellValue(dailyProgress.get("fileCount"));
			newCell3.setCellStyle(rowStyle);

			// Total File Approved By igrs Department
			HSSFCell newCell4 = row_3.createCell(cellCount++);
			newCell4.setCellValue(dailyProgress.get("approvedCount"));
			newCell4.setCellStyle(rowStyle);

			// Total File Approved By igrs Department percentage
			HSSFCell newCell5 = row_3.createCell(cellCount++);
			newCell5.setCellValue(dailyProgress.get("approvedPercentageByIgrs"));
			newCell5.setCellStyle(percentageRowStyle);

			//yesterday approved files
			HSSFCell newCell6 = row_3.createCell(cellCount++);
			newCell6.setCellValue(dailyProgress.get("yesterdayApprovedFiles"));
			newCell6.setCellStyle(rowStyle);
			
			
			// Total File Rejection  By igrs Department
			HSSFCell newCell7 = row_3.createCell(cellCount++);
			newCell7.setCellValue(dailyProgress.get("rejectedCount"));
			newCell7.setCellStyle(rowStyle);
			
			// Total File Rejection  By igrs Department Percentage
			HSSFCell newCell8 = row_3.createCell(cellCount++);
			newCell8.setCellValue(dailyProgress.get("rejectPercentageByIgrs"));
			newCell8.setCellStyle(percentageRowStyle);
			
			//Yesterday Reject Files
			HSSFCell newCell9 = row_3.createCell(cellCount++);
			newCell9.setCellValue(dailyProgress.get("yesterdayRejectedFiles"));
			newCell9.setCellStyle(rowStyle);
			
			//Total Page Count
			HSSFCell newCell10 = row_3.createCell(cellCount++);
			newCell10.setCellValue(dailyProgress.get("totalPageCount"));
			newCell10.setCellStyle(rowStyle);
	
		}
		
		//putting last row to total data 
		for (Map<String, String> dailyProgress : totalDailyData) {
			int cellCount=3;
		
			sheet.addMergedRegion(new CellRangeAddress(count , count , 0, 2));
			HSSFRow row_3 = sheet.createRow(count++);
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue("Total");
			newCell0.setCellStyle(lastRowStyle);
			
			// Total Uploaded files 
			HSSFCell newCel1 = row_3.createCell(cellCount++);
			newCel1.setCellValue(dailyProgress.get("totalFileCount"));
			newCel1.setCellStyle(lastRowStyle);

			// Total approved files count
			HSSFCell newCell2 = row_3.createCell(cellCount++);
			newCell2.setCellValue(dailyProgress.get("totalApprovedCount"));
			newCell2.setCellStyle(lastRowStyle);


			// total approved files  percentage 
			HSSFCell newCell3 = row_3.createCell(cellCount++);
			newCell3.setCellValue(dailyProgress.get("totalApprovePercentage"));
			newCell3.setCellStyle(percentageRowStyle);

			// Total Yesterday Approved files 
			HSSFCell newCell4 = row_3.createCell(cellCount++);
			newCell4.setCellValue(dailyProgress.get("totalYesterdayApprovedFiles"));
			newCell4.setCellStyle(lastRowStyle);


			// Total File Rejection By igrs Department
			HSSFCell newCell5 = row_3.createCell(cellCount++);
			newCell5.setCellValue(dailyProgress.get("totalRejectedCount"));
			newCell5.setCellStyle(lastRowStyle);

			// Total Reject files Percentages
			HSSFCell newCell6 = row_3.createCell(cellCount++);
			newCell6.setCellValue(dailyProgress.get("totalRejectPercentage"));
			newCell6.setCellStyle(percentageRowStyle);
			
			// Total File Rejection By igrs Department Percentage
			HSSFCell newCell7 = row_3.createCell(cellCount++);
			newCell7.setCellValue(dailyProgress.get("totalYesterdayRejectedFiles"));
			newCell7.setCellStyle(lastRowStyle);

			
			// Total Pages Counts 
			HSSFCell newCell8 = row_3.createCell(cellCount++);
			newCell8.setCellValue(dailyProgress.get("totalPagesCount"));
			newCell8.setCellStyle(lastRowStyle);
		}
		try {
			// adjust sheet column
			/* freezeActivitesService.adjustSheetSize(sheet); */
			
			//set border 
			this.setBordersToMergedCells(sheet);
			
			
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

	
	private void setBordersToMergedCells(Sheet sheet) {
		List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();

		for (CellRangeAddress rangeAddress : mergedRegions) {
			RegionUtil.setBorderTop(BorderStyle.THIN, rangeAddress, sheet);
			RegionUtil.setBorderLeft(BorderStyle.THIN, rangeAddress, sheet);
			RegionUtil.setBorderRight(BorderStyle.THIN, rangeAddress, sheet);
			RegionUtil.setBorderBottom(BorderStyle.THIN, rangeAddress, sheet);
		}
	}
	
}

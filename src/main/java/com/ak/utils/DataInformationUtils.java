package com.ak.utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.pdfbox.util.PDFMergerUtility;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;

@Controller
public class DataInformationUtils {

	private HSSFSheet adjustSheetSize(HSSFSheet sheet) {
		sheet.autoSizeColumn(0);
		sheet.autoSizeColumn(1);
		sheet.autoSizeColumn(2);
		sheet.autoSizeColumn(3);
		sheet.autoSizeColumn(4);
		sheet.autoSizeColumn(5);
		sheet.autoSizeColumn(6);
		sheet.autoSizeColumn(7);
		sheet.autoSizeColumn(8);
		sheet.autoSizeColumn(9);
		sheet.autoSizeColumn(10);
		sheet.autoSizeColumn(11);
		sheet.autoSizeColumn(12);
		sheet.autoSizeColumn(13);
		sheet.autoSizeColumn(14);
		sheet.autoSizeColumn(15);
		sheet.autoSizeColumn(16);
		sheet.autoSizeColumn(17);
		sheet.autoSizeColumn(18);
		sheet.autoSizeColumn(19);
		sheet.autoSizeColumn(20);
		sheet.autoSizeColumn(21);
		sheet.autoSizeColumn(22);
		sheet.autoSizeColumn(23);
		sheet.autoSizeColumn(24);
		sheet.autoSizeColumn(25);
		sheet.autoSizeColumn(26);
		sheet.autoSizeColumn(29);
		sheet.autoSizeColumn(30);
		sheet.autoSizeColumn(31);
		sheet.autoSizeColumn(32);
		sheet.autoSizeColumn(33);
		sheet.autoSizeColumn(34);
		sheet.autoSizeColumn(35);
		sheet.autoSizeColumn(36);
		sheet.autoSizeColumn(37);
		sheet.autoSizeColumn(38);
		sheet.autoSizeColumn(39);
		sheet.autoSizeColumn(40);
		sheet.autoSizeColumn(41);
		sheet.autoSizeColumn(42);
		sheet.autoSizeColumn(43);
		sheet.autoSizeColumn(44);
		sheet.autoSizeColumn(45);
		sheet.autoSizeColumn(46);
		sheet.autoSizeColumn(47);
		sheet.autoSizeColumn(48);
		sheet.autoSizeColumn(49);
		sheet.autoSizeColumn(50);
		sheet.autoSizeColumn(51);
		sheet.autoSizeColumn(52);
		return sheet;
	}

	public void downloadFile(String fileLocation, String fileName, HttpServletResponse response, boolean waterFlage)
			throws IOException {

		File file = null;
		BufferedInputStream bin = null;
		FileInputStream fin = null;
		ServletOutputStream sos = response.getOutputStream();
		try {
			file = new File(fileLocation + fileName);
			fin = new FileInputStream(file);
			bin = new BufferedInputStream(fin);
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition", "Attachment; filename=\"" + fileName + "\"");
			response.setHeader("Pragma", "public");
			response.setHeader("Cache-Control", "max-age=-1");
			response.setContentLengthLong((long) file.length());
			sos = response.getOutputStream();
			byte[] buff = new byte[8192];
			int numChars;
			while ((numChars = bin.read(buff, 0, buff.length)) != -1)
				sos.write(buff, 0, numChars);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (bin != null)
					bin.close();
				if (fin != null)
					fin.close();
				if (sos != null)
					sos.flush();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void downloadFile(HttpServletResponse response, String name, String fileLocation, boolean merger,
			String webLocation, String id) {
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		if (merger) {
			mergeFiles(fileLocation + name + "L.pdf", fileLocation + name + "R.pdf", "C:/Resources/" + name + ".pdf");
			fileLocation = "C:/Resources/";
			name = name + ".pdf";
		} else {
			if (name.contains("Report.xls")) {
			} else if (name.contains("Report")) {
				mergeFiles(fileLocation + name + ".pdf", "", "C:/Resources/" + name + ".pdf");
				fileLocation = "C:/Resources/";
				name = name + ".pdf";
			}

			if (name.contains("Error")) {

				fileLocation = "C:/Resources/";

			}
		}
		File file = null;
		BufferedInputStream bin = null;
		FileInputStream fin = null;
		ServletOutputStream sos = null;
		try {
			/*
			 * if (name.indexOf(".pdf") != -1) fileLocation = addWaterMark(fileLocation,
			 * webLocation, name, id, false);
			 */
			file = new File(fileLocation + name);
			fin = new FileInputStream(file);
			bin = new BufferedInputStream(fin);
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition", "Attachment; filename=\"" + name + "\"");
			response.setHeader("Pragma", "public");
			response.setHeader("Cache-Control", "max-age=-1");
			response.setContentLengthLong((long) file.length());
			sos = response.getOutputStream();
			byte[] buff = new byte[8192];
			int numChars;
			while ((numChars = bin.read(buff, 0, buff.length)) != -1)
				sos.write(buff, 0, numChars);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (bin != null)
					bin.close();
				if (fin != null)
					fin.close();
				if (sos != null)
					sos.flush();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public boolean mergeFiles(String file1, String file2, String destinationFile) {
		if (!new File(file1).exists() && !new File(file2).exists())
			return false;
		PDFMergerUtility pdfMerger = new PDFMergerUtility();
		try {
			if (new File(file1).exists())
				pdfMerger.addSource(file1);
			if (new File(file2).exists())
				pdfMerger.addSource(file2);
			pdfMerger.setDestinationFileName(destinationFile);

			pdfMerger.mergeDocuments();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}

	
	private static XSSFSheet adjustSheetSize(XSSFSheet sheet) {
		sheet.autoSizeColumn(0);
		sheet.autoSizeColumn(1);
		sheet.autoSizeColumn(2);
		sheet.autoSizeColumn(3);
		sheet.autoSizeColumn(4);
		sheet.autoSizeColumn(5);
		sheet.autoSizeColumn(6);
		return sheet;
	}
	
	
	public void generateReportTotalVolumes(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> volumes) {
		
		XSSFWorkbook workBook = new XSSFWorkbook();
		XSSFSheet sheet = null;

		sheet = workBook.createSheet("Records");

		XSSFFont titleFont = workBook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		XSSFFont font = workBook.createFont();
		font.setBold(true);
		XSSFCellStyle titleStyle = workBook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		XSSFCellStyle style = workBook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		XSSFCellStyle style1 = workBook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		XSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 9));

		XSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (volumes.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of Total Uploaded Volumes ");

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("TOTAL UPLOADED VOLUMES.");
			cell.setCellStyle(style);
			
			
			int r = 0, i = 3;
			for (int j = 0; j < volumes.size(); j++) {
				r = 0;
				Map<String, String> mapData = volumes.get(j);
				XSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("District"));
					r++;
					row.createCell(r).setCellValue(mapData.get("SubDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("Volumes"));
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "TotalUploadedVolumesReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "TotalUploadedVolumesReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

		
	
	
}

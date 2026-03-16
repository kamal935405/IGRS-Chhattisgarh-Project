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
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Controller;

import com.ak.modals.CommonModal;

@Controller
public class DataCorrectionUtils {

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

	public void generateIncorrectFileidReport(HttpServletRequest request, HttpServletResponse response, String location,
			List<CommonModal> data) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;

		sheet = workBook.createSheet("Records");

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
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  File Id Correction");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("FILD ID.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("DOCUMENT NO.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < data.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(data.get(j).getFileId());
					r++;
					row.createCell(r).setCellValue(data.get(j).getVolumeNo());
					r++;
					row.createCell(r).setCellValue(data.get(j).getDocumentNo());
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "fileIdCorrection.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "fileIdCorrection.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateUpdateFilesReport(HttpServletRequest request, HttpServletResponse response, String location,
			String[] fileIds, String district, String subDistrict) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;

		sheet = workBook.createSheet("Records");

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
		if (fileIds.length > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  File Id Updation Report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUBDISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("FILE ID.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < fileIds.length; j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(fileIds[j]);
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "fileIdUpdationReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "fileIdUpdationReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateSrLocationReport(HttpServletRequest request, HttpServletResponse response, String location,
			List<CommonModal> data) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;

		sheet = workBook.createSheet("Records");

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
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  SR Location Correction Report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUBDISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("FILE ID.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("SR LOCATION.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("REGISTRATION DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("REVENUE DISTRICT.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < data.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(data.get(j).getDistrict());
					r++;
					row.createCell(r).setCellValue(data.get(j).getSubDistrict());
					r++;
					row.createCell(r).setCellValue(data.get(j).getFileId());
					r++;
					row.createCell(r).setCellValue(data.get(j).getSrLocation());
					r++;
					row.createCell(r).setCellValue(data.get(j).getRegistrationDistrict());
					r++;
					row.createCell(r).setCellValue(data.get(j).getRevenueDistrict());
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "srLocationCorrectionData.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "srLocationCorrectionData.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateBulkSrLocationReport(HttpServletRequest request, HttpServletResponse response, String location,
			String[] fileIds, String district, String subDistrict) {
		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;

		sheet = workBook.createSheet("Records");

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
		if (fileIds.length > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  SR Location Correction Report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUBDISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("FILE ID.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < fileIds.length; j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(fileIds[j]);
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "srLocationCorrectionData.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "srLocationCorrectionData.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateIncorrectDateOfRegistration(HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> data, String location) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;

		sheet = workBook.createSheet("Records");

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
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Incorrect Date Of Registration Report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUBDISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("FILE ID.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("DATE OF REGISTRATION.");

			int r = 0, i = 3;
			for (int j = 0; j < data.size(); j++) {
				
				Map<String, String> mapData = data.get(j);
				
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {

					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("District"));
					r++;
					row.createCell(r).setCellValue(mapData.get("SubDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("FileId"));
					r++;
					row.createCell(r).setCellValue(mapData.get("DateOfRegistration"));
					i++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "incorrectDateOfRegistration.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "incorrectDateOfRegistration.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
	}

}

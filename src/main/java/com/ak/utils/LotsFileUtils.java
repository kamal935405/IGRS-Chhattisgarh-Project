package com.ak.utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;

import com.ak.modals.CommonModal;
import com.verify.modals.MasterAndPercentagerAccessBean;

@Controller
public class LotsFileUtils {

	public static void generateLotsReports(List<MasterAndPercentagerAccessBean> params, String subDistrict, String district,
            String uId, String location, HttpServletResponse response) {

        HSSFWorkbook workBook = new HSSFWorkbook();
        HSSFSheet sheet = null;

        sheet = workBook.createSheet("Lots Records");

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
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));
        HSSFCell titleCell = titleRow.createCell(3);
        titleCell.setCellStyle(titleStyle);
        titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
        if (params.size() > 0) {
            titleRow = sheet.createRow(1);
            titleCell = titleRow.createCell(4);
            titleFont.setFontHeightInPoints((short) 13);
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);

            titleCell.setCellValue("Software generated report");
            int r = 0;
            HSSFRow rowHead = sheet.createRow(2);
            HSSFCell cell = rowHead.createCell(r++);
            cell.setCellValue("S.No");
            cell.setCellStyle(style);
            cell = rowHead.createCell(r++);
            cell.setCellValue("Financial Year");
            cell.setCellStyle(style);
            cell = rowHead.createCell(r++);
            cell.setCellValue("Total Volumes");
            cell.setCellStyle(style);
            cell = rowHead.createCell(r++);
            cell.setCellValue("Total Files");
            cell.setCellStyle(style);
            cell = rowHead.createCell(r++);
            cell.setCellValue("Approved Files");
            cell.setCellStyle(style);
            cell = rowHead.createCell(r++);
            cell.setCellValue("Approved Files Percentage%");
            cell.setCellStyle(style);
            
          
            int  i = 3;
			for (int j = 0; j < params.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(params.get(j).getYear());
					r++;
					row.createCell(r).setCellValue(params.get(j).getTotalVolume());
					r++;
					row.createCell(r).setCellValue(params.get(j).getTotalFiles());
					r++;
					row.createCell(r).setCellValue(params.get(j).getACount());
					r++;
					row.createCell(r).setCellValue(params.get(j).getPercentageIgrs());
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}

            adjustSheetSize(sheet);
        } else {
            HSSFRow row = sheet.createRow(3);
            row.setRowStyle(style1);
            row.createCell(1).setCellValue("No Records");

        }
        try {
            FileOutputStream out = new FileOutputStream(location + "Financial Year Report.xls");
            workBook.write(out);
            out.close();
            workBook.close();
            downloadFile(response, "Financial Year Report.xls", location, false, "", "");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
	public static void downloadFile(HttpServletResponse response, String name, String fileLocation, boolean merger,
			String webLocation, String id) {
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();

			if (name.contains("Error")) {

				fileLocation = "C:/Resources/";

			}
		File file = null;
		BufferedInputStream bin = null;
		FileInputStream fin = null;
		ServletOutputStream sos = null;
		try {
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
	
	private static HSSFSheet adjustSheetSize(HSSFSheet sheet) {
		sheet.autoSizeColumn(0);
		sheet.autoSizeColumn(1);
		sheet.autoSizeColumn(2);
		sheet.autoSizeColumn(3);
		sheet.autoSizeColumn(4);
		sheet.autoSizeColumn(5);
		sheet.autoSizeColumn(6);
		return sheet;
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

	public void generateFilesStatusReport(HttpServletRequest request, List<String> fileIds, String location,
			HttpServletResponse response, String string, String district, String subDistrict, String status,
			String lots) {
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
		if (fileIds.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of Lots Files Status ");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("LOT-NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("STATUS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("FILE ID.");
			cell.setCellStyle(style);
			
			int r = 0, i = 3;
			for (int j = 0; j < fileIds.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(lots);
					r++;
					row.createCell(r).setCellValue(status);
					r++;
					row.createCell(r).setCellValue(fileIds.get(j));
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "LotsFileStatusReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "LotsFileStatusReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		
		}
	}

	public void generateFilesStatusReport(HttpServletRequest request, List<String> fileIds, String location,
			HttpServletResponse response, String string, String district, String subDistrict) {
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
		if (fileIds.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of Delete Documents ");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("FILE ID.");
			cell.setCellStyle(style);
			
			
			int r = 0, i = 3;
			for (int j = 0; j < fileIds.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(fileIds.get(j));
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "DeleteDocumentReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "DeleteDocumentReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		
	}

	public void generateReportDoucments(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> data,String subDistrict) {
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
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Total Documents in "+subDistrict+" Report");

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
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
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("DOCUMENT NO.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < data.size(); j++) {
				
				Map<String, String> mapData = data.get(j);
				
				r = 0;
				XSSFRow row = sheet.createRow(i);
				try {

					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("District"));
					r++;
					row.createCell(r).setCellValue(mapData.get("SubDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("FileId"));
					r++;
					row.createCell(r).setCellValue(mapData.get("VolumeNo"));
					r++;
					row.createCell(r).setCellValue(mapData.get("DocumentNo"));
					i++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "DocuementReportOf"+subDistrict+".xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "DocuementReportOf"+subDistrict+".xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
		
	}

	public void generateReportVolumes(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> volumes,String district, String subDistrict) {
		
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

			titleCell.setCellValue("Software generated  report of "+subDistrict+" Volumes ");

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
			cell.setCellValue("YEARS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("VOLUMES.");
			cell.setCellStyle(style);
			
			
			int r = 0, i = 3;
			for (int j = 0; j < volumes.size(); j++) {
				r = 0;
				Map<String, String> mapData = volumes.get(j);
				XSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(mapData.get("Years"));
					r++;
					row.createCell(r).setCellValue(mapData.get("Volumes"));
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + subDistrict+"VolumesReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, subDistrict+"VolumesReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void generateReportDateOfRegistration(String location, HttpServletRequest request,
			HttpServletResponse response, ArrayList<Map<String, String>> data,String district, String subDistrict) {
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
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Total Date of Registration Data in "+subDistrict+" Report");

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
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
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < data.size(); j++) {
				
				Map<String, String> mapData = data.get(j);
				
				r = 0;
				XSSFRow row = sheet.createRow(i);
				try {

					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("District"));
					r++;
					row.createCell(r).setCellValue(mapData.get("SubDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("FileId"));
					r++;
					row.createCell(r).setCellValue(mapData.get("dateOfRegistration"));
					i++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "DateOfRegistrationReportOf"+subDistrict+".xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "DateOfRegistrationReportOf"+subDistrict+".xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
	
	}

	public void generateReportVerifiedData(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> verifiedData, String district, String subDistrict) {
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
		if (verifiedData.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Total Verified Data in "+subDistrict+" Report");

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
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
			cell.setCellValue("STATUS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("VERIFIED BY.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("VERIFIED DATE.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(7);
			cell.setCellValue("UPLOAD DATE.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < verifiedData.size(); j++) {
				
				Map<String, String> mapData = verifiedData.get(j);
				
				r = 0;
				XSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("District"));
					r++;
					row.createCell(r).setCellValue(mapData.get("SubDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("FileId"));
					r++;
					row.createCell(r).setCellValue(mapData.get("status"));
					r++;
					row.createCell(r).setCellValue(mapData.get("verifiedBy"));
					r++;
					row.createCell(r).setCellValue(mapData.get("verifiedDate"));
					r++;
					row.createCell(r).setCellValue(mapData.get("uploadDate"));
					i++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "VerifiedDataReportOf"+subDistrict+".xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "VerifiedDataReportOf"+subDistrict+".xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
		
	}

	public void generateReportUploadedData(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> uploadedData, String district, String subDistrict) {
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
		if (uploadedData.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Total Uploaded Data in "+subDistrict+" Report");

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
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
			cell.setCellValue("STATUS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("UPLOADED BY.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("UPLOAD DATE.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < uploadedData.size(); j++) {
				
				Map<String, String> mapData = uploadedData.get(j);
				
				r = 0;
				XSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("District"));
					r++;
					row.createCell(r).setCellValue(mapData.get("SubDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("FileId"));
					r++;
					row.createCell(r).setCellValue(mapData.get("status"));
					r++;
					row.createCell(r).setCellValue(mapData.get("uploadBy"));
					r++;
					row.createCell(r).setCellValue(mapData.get("uploadDate"));
					i++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "UploadedDataReportOf"+subDistrict+".xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "UploadedDataReportOf"+subDistrict+".xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
		
		
	}
	
	public void generateReportVolumesYearWise(String location, HttpServletRequest request, HttpServletResponse response,
			List<String> volumeByYearsReport, String district, String subDistrict, String volumeYear) {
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
		if (volumeByYearsReport.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of "+subDistrict+" Volumes of Year "+volumeYear);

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
			cell.setCellValue("VOLUMES.");
			cell.setCellStyle(style);
			
			
			int r = 0, i = 3;
			for (int j = 0; j < volumeByYearsReport.size(); j++) {
				r = 0;
				XSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(volumeByYearsReport.get(j));
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + subDistrict+"Volumes"+volumeYear+"Report.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, subDistrict+"Volumes"+volumeYear+"Report.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
	}
	
	public void generateLotsBulkApproveReport(String location, HttpServletRequest request, HttpServletResponse response,
			List<CommonModal> records, String district, String subDistrict, String lotNo) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		XSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			
			titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			

			int cellCount = 0;
			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("UPLOAD DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("BOOK NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("DOCUMENT NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAGE FROM");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAGE TO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("DATE OF REGISTRATION");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("DOCUMENT TYPE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("REGISTRATION DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("SR LOCATION");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("REVENUE DISTRICT");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("MARKET VALUE");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("SALE VALUE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("STAMP DUTY");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
			 * cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("HOUSE NO./PLOT NO./FLAT NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("WARD/HALKA NO.");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("VILLAGE CODE");
			 * cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("KHASRA NO.");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("AREA");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA UNITS"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY TYPE 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 1 (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("RELATIVE TYPE 1");
			 * cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 1 (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("SEX 1");
			 * cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAN 1");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("CASTE 1");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("ADDRESS 1"); cell.setCellStyle(style);
			 */
			/*
			 * cell.setCellValue("ADDRESS 1 (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(41);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY TYPE 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 2 (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("RELATIVE TYPE 2");
			 * cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 2 (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("SEX 2");
			 * cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAN 2");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("CASTE 2");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style); cell =
			 * 
			 */

			/*
			 * cell=rowHead.createCell(cellCount++); cell.setCellValue("Comments");
			 * cell.setCellStyle(style);
			 * 
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("Status");
			 * cell.setCellStyle(style);
			 * 
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("Verified By");
			 * cell.setCellStyle(style);
			 */

			/*
			 * cell.setCellValue("ADDRESS 2 (Hindi)"); cell.setCellStyle(style);
			 */
			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				XSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;

				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getUploadDate().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getUploadDate());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getVolumeNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVolumeNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getBookNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getBookNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getDocumentNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getDocumentNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPageFrom().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPageFrom());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPageTo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPageTo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getDateOfRegistration().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getDateOfRegistration());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getDocumentType().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getDocumentType());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRegistrationDistrict().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRegistrationDistrict());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getSrLocation().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getSrLocation());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRevenueDistrict().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRevenueDistrict());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getMarketValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getMarketValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 * 
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 * 
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 * 
					 * if (!records.get(j).getRegistrationFee().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getRegistrationFee()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */
					if (!records.get(j).getTehsil().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getTehsil());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getAreaType().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAreaType()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getVillageName().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVillageName());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getVillageNameHindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVillageNameHindi());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getWardName().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getWardName()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 * 
					 * if (!records.get(j).getWardNameHindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getWardNameHindi()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAreaName().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAreaName()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getHouseNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getHouseNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getHalkaNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getHalkaNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getVillageCode().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getVillageCode()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getKhasraNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getKhasraNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getArea().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getArea()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 * 
					 * if (!records.get(j).getAreaUnit().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAreaUnit()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */
					// for fixed start
					int r3 = r;
					if (!records.get(j).getPartyType1().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyType1());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName1().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName1().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName1Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName1Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getRelativeType1().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getRelativeType1().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getRelativeName1().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName1().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRelativeName1Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName1Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getSex1().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSex1().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getPanNo1().equals("")) {
						try {
							row.createCell(r).setCellValue(records.get(j).getPanNo1().split(",")[0]);
						} catch (Exception e) {
							row.createCell(r).setCellValue("NA");
						}
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getCaste1().equals("")) { try {
					 * row.createCell(r).setCellValue(records.get(j).getCaste1().split(",")[0]); }
					 * catch (Exception e) { row.createCell(r).setCellValue("NA"); } } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress1().equals("")) {
					 * 
					 * row.createCell(r).setCellValue(records.get(j).getAddress1().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress1Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress1Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getPartyType2().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyType2());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName2().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName2().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName2Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName2Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getRelativeType2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getRelativeType2().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getRelativeName2().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName2().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRelativeName2Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName2Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getSex2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSex2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					if (!records.get(j).getPanNo2().equals("")) {
						try {
							row.createCell(r).setCellValue(records.get(j).getPanNo2().split(",")[0]);
						} catch (Exception e) {
							row.createCell(r).setCellValue("NA");
						}
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					/*
					 * if (!records.get(j).getCaste2().equals("")) {
					 * 
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// update by kamal
					// adding reasons column in reject file report

					/*
					 * if (!records.get(j).getReasons().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getComments().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						XSSFRow row1 = sheet.createRow(i);
						int index = l + 1;

						row1.createCell(r2).setCellValue(records.get(j).getPartyType1());
						r2++;

						if (Arrays.asList(records.get(j).getPartyName1().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName1().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getPartyName1Hindi().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName1Hindi().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						// update by ankush
						/*
						 * if (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >=
						 * index) { String value =
						 * getValueFromArray(records.get(j).getRelativeType1().split(","), l, false);
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						if (Arrays.asList(records.get(j).getRelativeName1().split(",")).size() >= index) {

							String value = getValueFromArray(records.get(j).getRelativeName1().split(","), l, false);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getRelativeName1Hindi().split(",")).size() >= index) {
							String value = getValueFromArray(records.get(j).getRelativeName1Hindi().split(","), l,
									false);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						/*
						 * if (Arrays.asList(records.get(j).getSex1().split(",")).size() >= index) {
						 * String value = getValueFromArray(records.get(j).getSex1().split(","), l,
						 * false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						if (Arrays.asList(records.get(j).getPanNo1().split(",")).size() >= index) {

							row1.createCell(r2).setCellValue(records.get(j).getPanNo1().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						/*
						 * if (Arrays.asList(records.get(j).getCaste1().split(",")).size() >= index) {
						 * String value = getValueFromArray(records.get(j).getCaste1().split(","), l,
						 * false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						/*
						 * if (Arrays.asList(records.get(j).getAddress1().split(",")).size() >= index) {
						 * String value = getValueFromArray(records.get(j).getAddress1().split(","), l,
						 * false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						/*
						 * if (Arrays.asList(records.get(j).getAddress1Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress1Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						row1.createCell(r2).setCellValue(records.get(j).getPartyType2());
						r2++;

						if (Arrays.asList(records.get(j).getPartyName2().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName2().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getPartyName2Hindi().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName2Hindi().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						/*
						 * if (Arrays.asList(records.get(j).getRelativeType2().split(",")).size() >=
						 * index) { String value =
						 * getValueFromArray(records.get(j).getRelativeType2().split(","), l, false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						if (Arrays.asList(records.get(j).getRelativeName2().split(",")).size() >= index) {
							String value = getValueFromArray(records.get(j).getRelativeName2().split(","), l, false);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getRelativeName2Hindi().split(",")).size() >= index) {
							String value = getValueFromArray(records.get(j).getRelativeName2Hindi().split(","), l,
									true);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						/*
						 * if (Arrays.asList(records.get(j).getSex2().split(",")).size() >= index) {
						 * String value = getValueFromArray(records.get(j).getSex2().split(","), l,
						 * false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						if (Arrays.asList(records.get(j).getPanNo2().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPanNo2().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						/*
						 * if (Arrays.asList(records.get(j).getCaste2().split(",")).size() >= index) {
						 * String value = getValueFromArray(records.get(j).getCaste2().split(","), l,
						 * false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

						/*
						 * if (Arrays.asList(records.get(j).getAddress2().split(",")).size() >= index) {
						 * String value = getValueFromArray(records.get(j).getAddress2().split(","), l,
						 * false);
						 * 
						 * row1.createCell(r2).setCellValue(value); } else {
						 * row1.createCell(r2).setCellValue("NA"); } r2++;
						 */
					}

					/*
					 * if (!records.get(j).getStatus().equals("")) {
					 * 
					 * row.createCell(r).setCellValue(records.get(j).getStatus().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); }
					 * 
					 * r++; if (!records.get(j).getVerifiedBy().equals("")) {
					 * 
					 * row.createCell(r).setCellValue(records.get(j).getVerifiedBy().split(",")[0]);
					 * } else { row.createCell(r).setCellValue("NA"); }
					 * 
					 * r++;
					 */
				} catch (Exception e) {
					System.out.println(e);
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}
			adjustXSSFSheetSize(sheet);
		} else {
			XSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String district2 = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + subDistrict+lotNo+"BulkApprove.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, subDistrict+lotNo+"BulkApprove.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
	
	// create by @Ankush on 26-04-2022
				// api note get last party details value for update track
				private String getValueFromArray(String[] array, int index, boolean isHindi) {

		if (index < 0)
			// means array is empty
			return "";
		try {
			if (array[index].trim().equalsIgnoreCase("@") && index != 0)
				return getValueFromArray(array, index - 1, isHindi);
			return array[index].trim();
		} catch (ArrayIndexOutOfBoundsException ex) {
			// return isHindi ? "??" : "NA";
			// last value
			return getValueFromArray(array, index - 1, isHindi);
		}
	}

	private XSSFSheet adjustXSSFSheetSize(XSSFSheet sheet) {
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
		sheet.autoSizeColumn(27);
		sheet.autoSizeColumn(28);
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


	public void generateTotalVolumesReport(String location, String district, String subDistrict, List<String> Volumes, HttpServletResponse response, String year) {
		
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
		if (Volumes.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of "+subDistrict+" Volumes And Financial Year "+year);

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("VOLUMES");
			cell.setCellStyle(style);
			
			
			int r = 0, i = 3;
			for (int j = 0; j < Volumes.size(); j++) {
				r = 0;
				XSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(Volumes.get(j));
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
			
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + subDistrict+"VolumesReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, subDistrict+"VolumesReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
			
	}


	public void generateAllDeedReportByYear(String location, String district, String subDistrict,
			List<CommonModal> records, HttpServletResponse response, String year) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		XSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict() +" Deeds And Financial Year "+year);

			int cellCount = 0;
			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);
			// status by @Ankush on 01-02-2023
            cell = rowHead.createCell(cellCount++);
            cell.setCellValue("Status");
            cell.setCellStyle(style);
            //end @Ankush
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("UPLOAD DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("BOOK NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("DOCUMENT NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAGE FROM");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAGE TO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("DATE OF REGISTRATION");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("DOCUMENT TYPE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("REGISTRATION DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("SR LOCATION");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("REVENUE DISTRICT");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("HOUSE NO./PLOT NO./FLAT NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("WARD/HALKA NO.");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("KHASRA NO.");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY TYPE 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 1 (Hindi)");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 1 (Hindi)");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAN 1");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY TYPE 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PARTY NAME 2 (Hindi)");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 2 (Hindi)");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAN 2");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				XSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;

				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;
					
					// status by @Ankush on 01-02-2023
                    if (!records.get(j).getStatus().equals("")) {
                        String status = records.get(j).getStatus();
                        String statusValue = "";
                        if (status.equalsIgnoreCase("A"))
                            statusValue = "Approved";
                        else if (status.equalsIgnoreCase("NP"))
                            statusValue = "Working";
                        else if (status.equalsIgnoreCase("NR"))
                            statusValue = "Working";
                        else if (status.equalsIgnoreCase("R"))
                            statusValue = "Rejected";
                        else
                            statusValue = "Pending";
                        row.createCell(r).setCellValue(statusValue);

                    } else {
                        row.createCell(r).setCellValue("NA");
                    }
                    r++;
                    // end @Ankush

					if (!records.get(j).getUploadDate().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getUploadDate());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getVolumeNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVolumeNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getBookNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getBookNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getDocumentNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getDocumentNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPageFrom().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPageFrom());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPageTo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPageTo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getDateOfRegistration().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getDateOfRegistration());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getDocumentType().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getDocumentType());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRegistrationDistrict().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRegistrationDistrict());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getSrLocation().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getSrLocation());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRevenueDistrict().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRevenueDistrict());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getTehsil().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getTehsil());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getVillageName().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVillageName());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getVillageNameHindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVillageNameHindi());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getHouseNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getHouseNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getHalkaNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getHalkaNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getKhasraNo().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getKhasraNo());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					int r3 = r;
					if (!records.get(j).getPartyType1().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyType1());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName1().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName1().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName1Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName1Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRelativeName1().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName1().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRelativeName1Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName1Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPanNo1().equals("")) {
						try {
							row.createCell(r).setCellValue(records.get(j).getPanNo1().split(",")[0]);
						} catch (Exception e) {
							row.createCell(r).setCellValue("NA");
						}
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyType2().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyType2());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName2().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName2().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPartyName2Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getPartyName2Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRelativeName2().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName2().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getRelativeName2Hindi().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getRelativeName2Hindi().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getPanNo2().equals("")) {
						try {
							row.createCell(r).setCellValue(records.get(j).getPanNo2().split(",")[0]);
						} catch (Exception e) {
							row.createCell(r).setCellValue("NA");
						}
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						XSSFRow row1 = sheet.createRow(i);
						int index = l + 1;

						row1.createCell(r2).setCellValue(records.get(j).getPartyType1());
						r2++;

						if (Arrays.asList(records.get(j).getPartyName1().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName1().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getPartyName1Hindi().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName1Hindi().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getRelativeName1().split(",")).size() >= index) {

							String value = getValueFromArray(records.get(j).getRelativeName1().split(","), l, false);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getRelativeName1Hindi().split(",")).size() >= index) {
							String value = getValueFromArray(records.get(j).getRelativeName1Hindi().split(","), l,
									false);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getPanNo1().split(",")).size() >= index) {

							row1.createCell(r2).setCellValue(records.get(j).getPanNo1().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						row1.createCell(r2).setCellValue(records.get(j).getPartyType2());
						r2++;

						if (Arrays.asList(records.get(j).getPartyName2().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName2().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getPartyName2Hindi().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPartyName2Hindi().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getRelativeName2().split(",")).size() >= index) {
							String value = getValueFromArray(records.get(j).getRelativeName2().split(","), l, false);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getRelativeName2Hindi().split(",")).size() >= index) {
							String value = getValueFromArray(records.get(j).getRelativeName2Hindi().split(","), l,
									true);

							row1.createCell(r2).setCellValue(value);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

						if (Arrays.asList(records.get(j).getPanNo2().split(",")).size() >= index) {
							row1.createCell(r2).setCellValue(records.get(j).getPanNo2().split(",")[l]);
						} else {
							row1.createCell(r2).setCellValue("NA");
						}
						r2++;

					}

				} catch (Exception e) {
					System.out.println(e);
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}
			adjustXSSFSheetSize(sheet);
		} else {
			XSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");
		}
		try {
			// String district2 = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + subDistrict +"BulkApprove.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, subDistrict +"BulkApprove.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

}

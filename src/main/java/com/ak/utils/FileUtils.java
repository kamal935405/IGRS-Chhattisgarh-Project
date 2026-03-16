package com.ak.utils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.pdfbox.exceptions.COSVisitorException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.util.PDFMergerUtility;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.multipart.MultipartFile;

import com.ak.beans.Keys;
import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Logs;
import com.ak.modals.Mahasamund;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Register;
import com.ak.modals.Sarguja;
import com.ak.modals.VolumeSequenceData;
import com.ak.services.CommonService;
import com.ak.services.DaycareService;
import com.ak.services.DistrictService;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.RandomAccessFileOrArray;
import com.lowagie.text.xml.xmp.XmpWriter;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;

/*
 *	@Author
 *  Preeti Rani
 *  Started 03-11-2020 to till
 *
*/

@Controller
public class FileUtils {

	@Autowired
	DaycareService daycareService;

	@Autowired
	CommonService commonService;

	@Autowired
	DistrictService districtService;

	@Autowired
	private Keys keys;
	
	@Autowired
	private LogUtils logUtils;

	public void createFailedFile(StringBuffer errors) {
		String msg = errors.toString();
		byte[] msgdata = msg.getBytes();
		BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(msgdata)));
		String msgLine = "";
		String errorFileLocation = "C:/Resources/ErrorFile.txt";
		File file = new File(errorFileLocation + File.separator);
		if (!file.exists())
			file.mkdir();

		if (file.exists())
			file.delete();

		try {
			BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));
			while ((msgLine = reader.readLine()) != null) {
				writer.write(msgLine);
				writer.newLine();
			}
			writer.flush();
			writer.close();
		} catch (IOException ioe) {
			ioe.printStackTrace();
		}
	}

	public void createErrorFile(File csvFile, List<Integer> lines) {
		File errorFile = new File("C:/Resources/ErrorRecords.csv" + File.separator);
		String[] allLines = readLines(csvFile);
		try {
			FileWriter writer = new FileWriter(errorFile.getAbsolutePath());
			writer.write(allLines[0]);
			for (int line : lines) {
				writer.write("\n");
				writer.write(allLines[line]);
			}
			writer.flush();
			writer.close();
		} catch (IOException ioe) {
			ioe.printStackTrace();
		}
	}

	private String[] readLines(File file) {
		String line;
		List<String> lines = new ArrayList<>();
		try {
			FileReader fileReader = new FileReader(file);
			BufferedReader bufferedReader = new BufferedReader(fileReader);
			while ((line = bufferedReader.readLine()) != null)
				lines.add(line);
			bufferedReader.close();
		} catch (IOException ioe) {
			ioe.printStackTrace();
		}
		return lines.toArray(new String[lines.size()]);
	}

	// update by kamal:- saving hole doucment into static resourese
	// date:-07-06-2022
	public String viewFile(String name, String webLocation, String fileLocation, String uId, boolean agenda) {

		File copyFrom = new File(fileLocation + name);
		File copyTo = new File(webLocation + name);
		BufferedInputStream bin = null;
		BufferedOutputStream bout = null;
		FileInputStream fin = null;
		FileOutputStream fout = null;
		int count = 1;
		try {
			if (uId != null && uId.indexOf(",") != -1) {
				if (agenda) {
					fin = new FileInputStream(copyFrom);
					bin = new BufferedInputStream(fin);
					fout = new FileOutputStream(copyTo);
					bout = new BufferedOutputStream(fout);
					byte[] buff = new byte[8192];
					int numChars;
					while ((numChars = bin.read(buff, 0, buff.length)) != -1)
						bout.write(buff, 0, numChars);
					bout.flush();
					bout.close();
					fout.flush();
					fout.close();
					bin.close();
					fin.close();
				}

				else {
					PDDocument document = PDDocument.load(copyFrom);// ?????
					count = document.getNumberOfPages();

					document.save(copyTo);
					document.close();

					/*
					 * Splitter splitter = new Splitter(); List<PDDocument> documents =
					 * splitter.split(document); for (Iterator<PDDocument> it =
					 * documents.iterator(); it.hasNext();) {
					 *
					 * PDDocument page = it.next(); page.save(webLocation + name.substring(0,
					 * name.indexOf(".pdf")) + "@" + count + ".pdf"); page.close();
					 *
					 * count++; } document.close();
					 */
				}
			} else {
				if (true) {
					mergeFiles(fileLocation + name + ".pdf", "", "C:/Resources/" + name + ".pdf");
					fileLocation = "C:/Resources/";
					name = name + ".pdf";
				}
				addWaterMark(fileLocation, webLocation, name, uId, false);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return String.valueOf(count);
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

	public void newDownloadFile(HttpServletResponse response, String name, String fileLocation, boolean merger,
			String webLocation, String id) {
		String[] fileName = name.split("\\.");
		if (merger) {

			mergeFiles(fileLocation + fileName[0] + "L.pdf", fileLocation + fileName[0] + "R.pdf",
					"C:/Resources/" + fileName[0] + ".pdf");
			fileLocation = "C:/Resources/";
			name = fileName[0] + ".pdf";
		}
		File file = null;
		BufferedInputStream bin = null;
		FileInputStream fin = null;
		ServletOutputStream sos = null;
		try {
			if (name.indexOf(".pdf") != -1)
				fileLocation = addWaterMark(fileLocation, webLocation, name, id, false);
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

	private String addWaterMark(String location, String webLocation, String file, String id, boolean view)
			throws Exception {
		String waterMarkedPath = webLocation;
		PdfReader pdfReader = new PdfReader(new RandomAccessFileOrArray(location + file), null);
		Document document = new Document();
		PdfWriter pdfWriter = null;
		if (view) {
			pdfWriter = PdfWriter.getInstance(document,
					new FileOutputStream(webLocation + file.substring(0, file.indexOf(".pdf")) + "@print.pdf"));
			id = id.split(",")[0];
		} else
			pdfWriter = PdfWriter.getInstance(document, new FileOutputStream(webLocation + file));
		document.setPageSize(pdfReader.getPageSize(1));
		document.open();
		PdfContentByte pdfContent = pdfWriter.getDirectContent();
		PdfImportedPage page = null;
		Font font = new Font(Font.HELVETICA, 25);
		Phrase waterMark = new Phrase("Scanned print by:" + id, font);
		PdfGState pdfGS = new PdfGState();
		pdfGS.setFillOpacity(0.5f);
		for (int i = 1; i <= pdfReader.getNumberOfPages(); i++) {
			page = pdfWriter.getImportedPage(pdfReader, i);
			pdfContent.addTemplate(page, 0.0F, 0.0F);
			pdfContent.saveState();
			pdfContent.setGState(pdfGS);
			ColumnText.showTextAligned(pdfContent, Element.ALIGN_CENTER, waterMark, 297, 470, 45);
			pdfContent.restoreState();
			if (i != pdfReader.getNumberOfPages())
				document.setPageSize(pdfReader.getPageSize(i + 1));
			document.newPage();
		}
		document.close();
		pdfReader.close();
		return waterMarkedPath;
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

	public void generateBalodReport(ArrayList<Balod> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
				cellCount++;
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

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

	public void addAttributes(String location, Balod balod) {
		try {

			PdfReader pdfReader = new PdfReader(location + balod.getFileId() + ".pdf");
			PdfStamper pdfStamper = new PdfStamper(pdfReader,
					new FileOutputStream(balod.getLocation() + balod.getFileId() + ".pdf"));
			HashMap<String, String> info = pdfReader.getInfo();
			info.put("Keywords", " PPO NO.: " + balod.getFileId() + "\tName of Pensioner: " + "\nMAC Address: "
					+ Utils.getMacAddress() + "\tDevice Name: " + Utils.getDeviceName() + "\n\n\n\n\n\n");
			pdfStamper.setMoreInfo(info);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			XmpWriter xmpWriter = new XmpWriter(baos, info);
			xmpWriter.close();
			pdfStamper.setXmpMetadata(baos.toByteArray());
			pdfStamper.close();
			pdfReader.close();
			new File(location + balod.getFileId() + ".pdf").delete();
		} catch (Exception e) {
			e.printStackTrace();
		}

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

	public String[] getHeader(String value) {
		if (value.indexOf("(") != -1) {
			if (value.substring(value.lastIndexOf("(") + 1, value.lastIndexOf(")")).equals("Balod"))
				return keys.getBalodHeader();
			if (!value.substring(value.lastIndexOf("(") + 1, value.lastIndexOf(")")).equals("Balod"))
				return keys.getBalodHeader();
		} else {
			if (value.equals("RegisterFile"))
				return keys.getRegisterFiles();
		}
		return keys.getBalodHeader();
	}

	public String addPage1(String location, String autoFileNo, MultipartFile newPage, String district, String indexNo)
			throws IOException {
		/*
		 * PDDocument doc = null;
		 * 
		 * try { doc = PDDocument.load(new File(location + "\\" + autoFileNo + ".pdf"));
		 * } catch (IOException e3) { e3.printStackTrace(); } int count =
		 * doc.getNumberOfPages();
		 * 
		 * if (Integer.parseInt(indexNo) > 1 && Integer.parseInt(indexNo) < count) {
		 * 
		 * // Instantiating PDFMergerUtility class PDFMergerUtility PDFmerger = new
		 * PDFMergerUtility();
		 * 
		 * Splitter splitter = new Splitter();
		 * 
		 * splitter.setSplitAtPage(Integer.parseInt(indexNo));
		 * 
		 * List<PDDocument> lst = splitter.split(doc);
		 * 
		 * PDDocument pdDocument0 = lst.get(0); pdDocument0.save(location +
		 * "\\" + autoFileNo + "A.pdf"); pdDocument0.close(); if (!new File(location +
		 * "\\" + autoFileNo + "A.pdf").exists()) { pdDocument0.save(location +
		 * "\\" + autoFileNo + "A.pdf"); pdDocument0.close(); }
		 * 
		 * int pageCount = pdDocument0.getNumberOfPages();
		 * 
		 * PDDocument pdDocument1 = lst.get(1); pdDocument1.save(location +
		 * "\\" + autoFileNo + "C.pdf"); pdDocument1.close(); if (!new File(location +
		 * "\\" + autoFileNo + "C.pdf").exists()) { pdDocument1.save(location +
		 * "\\" + autoFileNo + "C.pdf"); pdDocument1.close(); }
		 * 
		 * int index = 2; if (lst.size() > 2) { for (int i = 3; i <= lst.size(); i++) {
		 * PDDocument pdDocument2 = lst.get(index); pdDocument2 .save(location +
		 * "\\" + autoFileNo + doc.getDocumentInformation().getTitle() + i + ".pdf");
		 * pdDocument2.close();
		 * 
		 * if (!new File(location +
		 * "\\" + autoFileNo + doc.getDocumentInformation().getTitle() + i + ".pdf")
		 * .exists()) { pdDocument2.save(location + "\\" + autoFileNo + "C1.pdf");
		 * pdDocument2.close(); } index++; } }
		 * 
		 * try { Files.write(Paths.get(location + "\\" + autoFileNo + "B.pdf"),
		 * newPage.getBytes()); if (!new File(location +
		 * "\\" + autoFileNo + "B.pdf").exists()) { Files.write(Paths.get(location +
		 * "\\" + autoFileNo + "B.pdf"), newPage.getBytes()); } } catch (IOException e1)
		 * { e1.printStackTrace(); }
		 * 
		 * File file0 = new File(location + "\\" + autoFileNo + "A.pdf");
		 * 
		 * PDDocument doc1 = null; try { doc1 = PDDocument.load(file0); } catch
		 * (IOException e1) { e1.printStackTrace(); }
		 * 
		 * File file1 = new File(location + "\\" + autoFileNo + "B.pdf"); PDDocument
		 * doc2 = null; try { doc2 = PDDocument.load(file1); } catch (IOException e1) {
		 * e1.printStackTrace(); }
		 * 
		 * if (lst.size() > 2) { for (int i = 3; i <= lst.size(); i++) {
		 * 
		 * PDFMergerUtility PDFmerger1 = new PDFMergerUtility();
		 * 
		 * // Setting the destination file PDFmerger1.setDestinationFileName(location +
		 * "\\" + autoFileNo + "C.pdf"); if (!new File(location +
		 * "\\" + autoFileNo + "C.pdf").exists()) {
		 * PDFmerger1.setDestinationFileName(location + "\\" + autoFileNo + "C.pdf"); }
		 * File file2 = new File(location + "\\" + autoFileNo + "C.pdf"); PDDocument
		 * doc3 = null; try { doc3 = PDDocument.load(file2); } catch (IOException e1) {
		 * e1.printStackTrace(); }
		 * 
		 * File file = new File( location +
		 * "\\" + autoFileNo + doc.getDocumentInformation().getTitle() + i + ".pdf");
		 * PDDocument docnew = null;
		 * 
		 * try { docnew = PDDocument.load(file); } catch (IOException e1) {
		 * e1.printStackTrace(); } PDFmerger1.addSource(file2);
		 * PDFmerger1.addSource(file);
		 * 
		 * try { PDFmerger1.mergeDocuments(); } catch (IOException e) {
		 * e.printStackTrace(); }
		 * 
		 * new File(location +
		 * "\\" + autoFileNo + doc.getDocumentInformation().getTitle() + i + ".pdf")
		 * .delete();
		 * 
		 * index++; } }
		 * 
		 * File file2 = new File(location + "\\" + autoFileNo + "C.pdf"); PDDocument
		 * doc3 = null; try { doc3 = PDDocument.load(file2); } catch (IOException e1) {
		 * e1.printStackTrace(); }
		 * 
		 * // Setting the destination file PDFmerger.setDestinationFileName(location +
		 * "\\" + autoFileNo + ".pdf"); if (!new File(location +
		 * "\\" + autoFileNo + ".pdf").exists()) {
		 * PDFmerger.setDestinationFileName(location + "\\" + autoFileNo + ".pdf"); } //
		 * adding the source files PDFmerger.addSource(file0);
		 * PDFmerger.addSource(file1); PDFmerger.addSource(file2);
		 * 
		 * // Merging the three documents try { PDFmerger.mergeDocuments(); } catch
		 * (IOException e) { e.printStackTrace(); }
		 * 
		 * System.out.println("Documents merged"); // Closing the documents try {
		 * doc1.close(); } catch (IOException e1) { e1.printStackTrace(); } try {
		 * doc2.close(); } catch (IOException e) { e.printStackTrace(); } try {
		 * doc3.close(); } catch (IOException e) { e.printStackTrace(); } finally {
		 * doc1.close(); doc2.close(); doc3.close(); } new File(location +
		 * "\\" + autoFileNo + "A.pdf").delete(); new File(location +
		 * "\\" + autoFileNo + "B.pdf").delete(); new File(location +
		 * "\\" + autoFileNo + "C.pdf").delete();
		 * 
		 * index = 2; return "true";
		 * 
		 * } else if (Integer.parseInt(indexNo) == 1) { try {
		 * Files.write(Paths.get(location + "\\" + autoFileNo + "A.pdf"),
		 * newPage.getBytes()); if (!new File(location +
		 * "\\" + autoFileNo + "A.pdf").exists()) { Files.write(Paths.get(location +
		 * "\\" + autoFileNo + "A.pdf"), newPage.getBytes()); } } catch (IOException e1)
		 * { e1.printStackTrace(); } File file1 = new File(location +
		 * "\\" + autoFileNo + "A.pdf"); if (!file1.exists()) { file1 = new
		 * File(location + "\\" + autoFileNo + "A.pdf"); } PDDocument doc1 = null; try {
		 * doc1 = PDDocument.load(file1); } catch (IOException e1) {
		 * e1.printStackTrace(); }
		 * 
		 * File file2 = new File(location + "\\" + autoFileNo + ".pdf"); if
		 * (!file2.exists()) { file2 = new File(location + "\\" + autoFileNo + ".pdf");
		 * } PDDocument doc2 = null; try { doc2 = PDDocument.load(file2); } catch
		 * (IOException e1) { e1.printStackTrace(); }
		 * 
		 * // Instantiating PDFMergerUtility class PDFMergerUtility PDFmerger = new
		 * PDFMergerUtility();
		 * 
		 * // Setting the destination file PDFmerger.setDestinationFileName(location +
		 * "\\" + autoFileNo + ".pdf");
		 * 
		 * // adding the source files PDFmerger.addSource(file1);
		 * PDFmerger.addSource(file2);
		 * 
		 * // Merging the two documents try { PDFmerger.mergeDocuments(); } catch
		 * (IOException e) { e.printStackTrace(); }
		 * System.out.println("Documents merged");
		 * 
		 * // Closing the documents try { doc1.close(); } catch (IOException e1) {
		 * e1.printStackTrace(); } try { doc2.close(); } catch (IOException e) {
		 * e.printStackTrace(); } try { doc.close(); } catch (IOException e) {
		 * e.printStackTrace(); } new File(location +
		 * "\\" + autoFileNo + "A.pdf").delete();
		 * 
		 * return "true";
		 * 
		 * } else if (Integer.parseInt(indexNo) == count) { try {
		 * Files.write(Paths.get(location + "\\" + autoFileNo + "A.pdf"),
		 * newPage.getBytes()); if (!new File(location +
		 * "\\" + autoFileNo + "A.pdf").exists()) { Files.write(Paths.get(location +
		 * "\\" + autoFileNo + "A.pdf"), newPage.getBytes()); } } catch (IOException e1)
		 * { e1.printStackTrace(); } File file1 = new File(location +
		 * "\\" + autoFileNo + "A.pdf"); if (!file1.exists()) { file1 = new
		 * File(location + "\\" + autoFileNo + "A.pdf"); } PDDocument doc1 = null; try {
		 * doc1 = PDDocument.load(file1); } catch (IOException e1) {
		 * e1.printStackTrace(); }
		 * 
		 * File file2 = new File(location + "\\" + autoFileNo + ".pdf"); if
		 * (!file2.exists()) { file2 = new File(location + "\\" + autoFileNo + ".pdf");
		 * } PDDocument doc2 = null; try { doc2 = PDDocument.load(file2); } catch
		 * (IOException e1) { e1.printStackTrace(); }
		 * 
		 * // Instantiating PDFMergerUtility class PDFMergerUtility PDFmerger = new
		 * PDFMergerUtility();
		 * 
		 * // Setting the destination file PDFmerger.setDestinationFileName(location +
		 * "\\" + autoFileNo + ".pdf");
		 * 
		 * // adding the source files PDFmerger.addSource(file2);
		 * PDFmerger.addSource(file1);
		 * 
		 * // Merging the two documents try { PDFmerger.mergeDocuments(); } catch
		 * (IOException e) { e.printStackTrace(); }
		 * System.out.println("Documents merged");
		 * 
		 * // Closing the documents
		 * 
		 * try { doc1.close(); } catch (IOException e1) { e1.printStackTrace(); } try {
		 * doc2.close(); } catch (IOException e1) { e1.printStackTrace(); } try {
		 * doc.close(); } catch (IOException e) { e.printStackTrace(); } if
		 * (file1.exists() || !file2.exists()) new File(location +
		 * "\\" + autoFileNo + "A.pdf").delete();
		 * 
		 * return "true"; } try { doc.close(); } catch (IOException e) {
		 * e.printStackTrace(); } return "false";
		 */

		return "false";
	}

	public void deletePage(String string, String location, String autoPPONo, String autoSno) {
		File file = new File(location + "//" + autoPPONo + ".pdf");

		PDDocument document = null;
		try {
			document = PDDocument.load(file);
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Removing the pages
		document.removePage(Integer.parseInt(autoSno) - 1);

		// Saving the document
		try {
			document.save(location + "//" + autoPPONo + ".pdf");
		} catch (IOException | COSVisitorException e) {
			e.printStackTrace();
		}

		try {
			document.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void generateSearchReport(ArrayList<Register> records, String location, HttpServletResponse response,
			String string) {
		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = workBook.createSheet("Records Report");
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
		style.setLocked(true);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 4));
		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(1);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("Software generated report");
		HSSFRow rowHead = sheet.createRow(2);
		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);
		cell = rowHead.createCell(1);
		cell.setCellValue("District");
		cell.setCellStyle(style);
		cell = rowHead.createCell(2);
		cell.setCellValue("SubDistrict");
		cell.setCellStyle(style);
		cell = rowHead.createCell(3);
		cell.setCellValue("Volume Number");
		cell.setCellStyle(style);

		cell = rowHead.createCell(4);
		cell.setCellValue("No Of Documents");
		cell.setCellStyle(style);
		cell = rowHead.createCell(5);
		cell.setCellValue("Document Number");
		cell.setCellStyle(style);
		cell = rowHead.createCell(6);
		cell.setCellValue("Total Pages");
		cell.setCellStyle(style);
		cell = rowHead.createCell(7);
		cell.setCellValue("Page Size");
		cell.setCellStyle(style);
		cell = rowHead.createCell(8);
		cell.setCellValue("Collected From");
		cell.setCellStyle(style);
		cell = rowHead.createCell(9);
		cell.setCellValue("Officials Name Collector");
		cell.setCellStyle(style);
		cell = rowHead.createCell(10);
		cell.setCellValue("Designation Collector");
		cell.setCellStyle(style);

		cell = rowHead.createCell(11);
		cell.setCellValue("Collection Date");
		cell.setCellStyle(style);
		cell = rowHead.createCell(12);
		cell.setCellValue("Vendor Name");
		cell.setCellStyle(style);
		cell = rowHead.createCell(13);
		cell.setCellValue("Vendor Designation");
		cell.setCellStyle(style);
		cell = rowHead.createCell(14);
		cell.setCellValue("Designation Returner");
		cell.setCellStyle(style);
		cell = rowHead.createCell(15);
		cell.setCellValue("Returned To");
		cell.setCellStyle(style);
		cell = rowHead.createCell(16);
		cell.setCellValue("Officials Name Returner");
		cell.setCellStyle(style);
		cell = rowHead.createCell(17);
		cell.setCellValue("Return Date");
		cell.setCellStyle(style);
		cell = rowHead.createCell(18);
		cell.setCellValue("Comments");
		cell.setCellStyle(style);
		cell = rowHead.createCell(19);

		int r = 0, i = 3;
		for (int j = 0; j < records.size(); j++) {
			r = 0;
			HSSFRow row = sheet.createRow(i);
			try {
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(records.get(j).getDistrict());
				r++;
				row.createCell(r).setCellValue(records.get(j).getSubDistrict());
				r++;
				row.createCell(r).setCellValue(records.get(j).getVolumeNumber());
				r++;
				row.createCell(r).setCellValue(records.get(j).getNoOfDocuments());
				r++;
				row.createCell(r).setCellValue(records.get(j).getDocumentNumber());
				r++;
				row.createCell(r).setCellValue(records.get(j).getTotalPages());
				r++;
				row.createCell(r).setCellValue(records.get(j).getPageSize());
				r++;
				row.createCell(r).setCellValue(records.get(j).getCollectedFrom());
				r++;
				row.createCell(r).setCellValue(records.get(j).getOfficialsNameCollector());
				r++;
				row.createCell(r).setCellValue(records.get(j).getDesignationCollector());

				r++;
				row.createCell(r).setCellValue(records.get(j).getCollectionDate());
				r++;
				row.createCell(r).setCellValue(records.get(j).getVendorName());
				r++;
				row.createCell(r).setCellValue(records.get(j).getVendorDesignation());
				r++;
				row.createCell(r).setCellValue(records.get(j).getDesignationReturner());
				r++;
				row.createCell(r).setCellValue(records.get(j).getReturnedTo());
				r++;
				row.createCell(r).setCellValue(records.get(j).getOfficialsNameReturner());
				r++;
				row.createCell(r).setCellValue(records.get(j).getReturnDate());
				r++;
				row.createCell(r).setCellValue(records.get(j).getComments());
			} catch (Exception e) {
				System.out.println("Error Generate Report");
			}
			i++;
		}
		adjustSheetSize(sheet);

		try {
			FileOutputStream out = new FileOutputStream(location + "Search Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Search Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/*
	 * Author Name: kamal Api note:- this method Generate Excel file of logs data
	 * using userId AND document no Date :-03/12/2021
	 */

	public void generateLogsReport(List<Logs> logs, String location, HttpServletResponse response) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 4));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (logs.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			titleCell.setCellValue("Software generated report of " + logs.get(0).getUserId());

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("User Id.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("Activity.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Date.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("TIME.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("MAC Address.");
			cell = rowHead.createCell(5);
			cell.setCellValue("Device Name.");

			int r = 0, i = 3;
			for (int j = 0; j < logs.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(logs.get(j).getUserId());
				r++;
				row.createCell(r).setCellValue(logUtils.decodeNumber(logs.get(j).getActivity()));
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDate());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getTime());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getMacId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDeviceName());
				i++;
			}

			adjustSheetSize(sheet);

		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");
		}

		try {
			FileOutputStream out = new FileOutputStream(location + "Logs Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Logs Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateBalodaBazarReport(ArrayList<BalodaBazar> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateBastarReport(ArrayList<Bastar> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateBemetaraReport(ArrayList<Bemetara> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateDantewadaReport(ArrayList<Dantewada> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateBilaspurReport(ArrayList<Bilaspur> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateDhamtariReport(ArrayList<Dhamtari> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateDurgReport(ArrayList<Durg> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateGariyabandReport(ArrayList<Gariyaband> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateJanjgirChampaReport(ArrayList<JanjgirChampa> records, String location,
			HttpServletResponse response, String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateJashpurReport(ArrayList<Jashpur> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateKankerReport(ArrayList<Kanker> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateKawardhaReport(ArrayList<Kawardha> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				rowHead.createCell(cellCount++);
				cell.setCellValue("FILE ID");
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateKorbaReport(ArrayList<Korba> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateKoriyaReport(ArrayList<Koriya> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateMahasamundReport(ArrayList<Mahasamund> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateMungeliReport(ArrayList<Mungeli> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateRaigarhReport(ArrayList<Raigarh> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateRaipurReport(ArrayList<Raipur> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateRajnandgaonReport(ArrayList<Rajnandgaon> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateSargujaReport(ArrayList<Sarguja> records, String location, HttpServletResponse response,
			String status, String district) {

		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			HSSFRow rowHead = sheet.createRow(2);
			int cellCount = 0;
			HSSFCell cell = rowHead.createCell(cellCount++);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			// update by ankush
			if (status.equals("A")) {
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);
			}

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
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("TEHSIL");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);
			/*
			 * cell = rowHead.createCell(cellCount++); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(cellCount++);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(cellCount++); cell.setCellValue("AREA NAME");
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
			 * cell = rowHead.createCell(40); cell.setCellValue("ADDRESS 1 (Hindi)");
			 */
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
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */
			/*
			 * cell = rowHead.createCell(51); cell.setCellValue("ADDRESS 2 (Hindi)");
			 */
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					if (!records.get(j).getFileId().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getFileId());

						// update by ankush >> only if condition
						if (status.equalsIgnoreCase("A")) {
							r++;
							String message = "";
							String path = records.get(j).getLocation() + records.get(j).getFileId() + ".pdf";
							if (new File(path).exists())
								message = "Done";
							else
								message = "PDF File Not Uploaded.";
							row.createCell(r).setCellValue(message);
						}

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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 * row.createCell(r).setCellValue(records.get(j).getCaste2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2().split(",")[0]); }
					 * else { row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
					int partyName1count = Arrays.asList(records.get(j).getPartyName1().split(",")).size();
					int partyName2count = Arrays.asList(records.get(j).getPartyName2().split(",")).size();
					int columnValue = (partyName1count > partyName2count) ? partyName1count : partyName2count;

					for (int l = 1; l < columnValue; l++) {
						int r2 = r3;
						i++;
						HSSFRow row1 = sheet.createRow(i);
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

						/*
						 * // update by ankush if
						 * (Arrays.asList(records.get(j).getRelativeType1().split(",")).size() >= index)
						 * { String value =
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

						/*
						 * if (Arrays.asList(records.get(j).getAddress2Hindi().split(",")).size() >=
						 * index) {
						 * row1.createCell(r2).setCellValue(records.get(j).getAddress2Hindi().split(",")
						 * [l]); } else { row1.createCell(r2).setCellValue("NA"); } r2++;
						 */

					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			// String District = records.get(0).getDistrict();
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateReport(ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts, String location,
			HttpServletResponse response, String userType, String uid, String string2) {
		{
			/* by @Ankush *//* sort arraylist using districtName */
			Collections.sort(allFilesStatusOneByOneDistricts, (Map<String, String> m1, Map<String, String> m2) -> m1
					.get("districtName").compareTo(m2.get("districtName")));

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
			sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
			sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

			HSSFCell titleCell = titleRow.createCell(0);
			titleCell.setCellStyle(titleStyle);
			titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
			if (allFilesStatusOneByOneDistricts.size() > 0) {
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
				cell.setCellValue("TOTAL UPLOADED FILE BY NEEL");
				cell.setCellStyle(style);

				cell = rowHead.createCell(cellCount++);
				cell.setCellValue("APPROVED FILE BY IGRS");
				cell.setCellStyle(style);

				/*
				 * cell = rowHead.createCell(cellCount++);
				 * cell.setCellValue("PENDING FILE FOR IGRS"); cell.setCellStyle(style);
				 */

				if (uid.equals("root")) {
					cell = rowHead.createCell(cellCount++);
					cell.setCellValue("QC BY NEEL");
					cell.setCellStyle(style);
				}

				cell = rowHead.createCell(cellCount++);
				cell.setCellValue("REJECTED FILE BY IGRS");
				cell.setCellStyle(style);

				cell = rowHead.createCell(cellCount++);
				cell.setCellValue("TOTAL PAGES");
				cell.setCellStyle(style);

				int r = 0, i = 3;

				for (int j = 0; j < allFilesStatusOneByOneDistricts.size(); j++) {
					Map<String, String> mapData = allFilesStatusOneByOneDistricts.get(j);
					r = 0;
					HSSFRow row = sheet.createRow(i);
					try {
						row.setRowStyle(style1);

						// sno
						row.createCell(r++).setCellValue(j + 1);
						// district name
						row.createCell(r++).setCellValue(mapData.get("districtName"));

						// subDistrict name
						row.createCell(r++).setCellValue(mapData.get("subDistrictName"));

						// total uploaded
						row.createCell(r++).setCellValue(mapData.get("totalDataSubDistrictWise"));

						// approve by IGRS
						String approvedCount = mapData.get("approvedCount");
						row.createCell(r++).setCellValue(approvedCount);

						// pending by IGRS Count
						// NOTE-> totalData-(A+R) /// for IGRS pending
						String totalData = mapData.get("totalDataSubDistrictWise");
						BigInteger totalData1 = new BigInteger(totalData);

						// reject by IGRS count
						BigInteger rejectCount = new BigInteger(mapData.get("rejectedCount"));
						BigInteger approvedCount1 = new BigInteger(approvedCount);

						// pending by IGRS
						/*
						 * String pendingIGRS =
						 * totalData1.subtract(rejectCount.add(approvedCount1)).toString();
						 * row.createCell(r++).setCellValue(pendingIGRS);
						 */

						if (uid.equals("root")) {
							// neel Approve
							/* pendingCount have sum of status 'A' And status 'P' */
							String approveByNeel = mapData.get("pendingCount");
							row.createCell(r++).setCellValue(approveByNeel);
						}
						// Reject By IGRS
						row.createCell(r++).setCellValue(rejectCount.toString());

						// total Pages
						row.createCell(r++).setCellValue(mapData.get("totalPageCount"));

					} catch (Exception e) {
						System.out.println("Error Generate Report");
					}
					row.createCell(r);
					i++;
				}

				adjustSheetSize(sheet);
			} else {
				HSSFRow row = sheet.createRow(3);
				row.setRowStyle(style1);
				row.createCell(1).setCellValue("No Records");

			}
			try {
				FileOutputStream out = new FileOutputStream(location + "Activity Report.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "Activity Report.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void generateReportForUploadedUser(ArrayList<Map<String, String>> allFilesStatusOneByOneDistricts,
            String location, HttpServletResponse response, String userType, String string) {

        /* by ankush *//* sort arraylist using districtName */
        Collections.sort(allFilesStatusOneByOneDistricts, (Map<String, String> m1, Map<String, String> m2) -> m1
                .get("districtName").compareTo(m2.get("districtName")));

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
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

        HSSFCell titleCell = titleRow.createCell(0);
        titleCell.setCellStyle(titleStyle);
        titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
        if (allFilesStatusOneByOneDistricts.size() > 0) {
            int headCount=1;
            titleRow = sheet.createRow(1);
            titleCell = titleRow.createCell(1);
            titleFont.setFontHeightInPoints((short) 13);
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);

            titleCell.setCellValue("Software generated report");

            HSSFRow rowHead = sheet.createRow(2);
            HSSFCell cell = rowHead.createCell(0);
            cell.setCellValue("S.No");
            cell.setCellStyle(style);
            cell = rowHead.createCell(headCount++);
            cell.setCellValue("DISTRICTS NAME");
            cell.setCellStyle(style);
            cell = rowHead.createCell(headCount++);
            cell.setCellValue("SUB-DISTRICTS NAME");
            cell.setCellStyle(style);
            
            // update by ankush
            cell = rowHead.createCell(headCount++); 
            cell.setCellValue("UPLOADED FILES");
            cell.setCellStyle(style);
             
            cell = rowHead.createCell(headCount++);
            cell.setCellValue("PENDING FILES ");
            cell.setCellStyle(style);
            cell = rowHead.createCell(headCount++);
            cell.setCellValue("APPROVED FILES");

            cell.setCellStyle(style);
            cell = rowHead.createCell(headCount++);
            cell.setCellValue("REJECTED");
            cell.setCellStyle(style);

            cell = rowHead.createCell(headCount++);
            cell.setCellValue("TOTAL PAGES");
            cell.setCellStyle(style);

            int r = 0, i = 3;
            // upload by ankush
            for (int j = 0; j < allFilesStatusOneByOneDistricts.size(); j++) {
                Map<String, String> mapData = allFilesStatusOneByOneDistricts.get(j);
                r = 0;
                HSSFRow row = sheet.createRow(i);
                try {
                    row.setRowStyle(style1);
                    row.createCell(r).setCellValue(j + 1);
                    r++;
                    row.createCell(r).setCellValue(mapData.get("districtName"));
                    r++;
                    row.createCell(r).setCellValue(mapData.get("subDistrictName"));
                    r++;

                    row.createCell(r).setCellValue(mapData.get("fileCount"));
                    r++;

                    row.createCell(r).setCellValue(mapData.get("pendingCount"));
                    r++;
                    row.createCell(r).setCellValue(mapData.get("approvedCount"));
                    r++;
                    row.createCell(r).setCellValue(mapData.get("rejectedCount"));
                    r++;
                    row.createCell(r).setCellValue(mapData.get("totalPageCount"));
                    r++;
                } catch (Exception e) {
                    System.out.println("Error Generate Report");
                }
                row.createCell(r);
                i++;
            }

            adjustSheetSize(sheet);
        } else {
            HSSFRow row = sheet.createRow(3);
            row.setRowStyle(style1);
            row.createCell(1).setCellValue("No Records");

        }
        try {
            FileOutputStream out = new FileOutputStream(location + "Activity Report.xls");
            workBook.write(out);
            out.close();
            workBook.close();
            downloadFile(response, "Activity Report.xls", location, false, "", "");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


	public void generateUploadedReport(ArrayList<DocumentUploaded> records, String location,
			HttpServletResponse response) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 5));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software uploaded file generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("UPLOADED BY");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("TOTAL FILE NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("UPLOADED DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("UPLOADED TIME");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(records.get(j).getDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getSubDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getUserId());
					r++;
					row.createCell(r).setCellValue(records.get(j).getNoOfFiles());
					r++;
					row.createCell(r).setCellValue(records.get(j).getUploadedDate());
					r++;
					row.createCell(r).setCellValue(records.get(j).getUploadedTime());
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "Upload Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Upload Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static int pageCount(String fileId, String fileLocation) {
		PDDocument doc = null;
		try {
			doc = PDDocument.load(new File(fileLocation + "\\" + fileId));
		} catch (IOException e3) {
			e3.printStackTrace();
		}
		int count = doc.getNumberOfPages();
		try {
			doc.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return count;
	}

	public void csvTemplate1(String regsiter, String uId) {

		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		File csvTemplate = new File(path + regsiter + "_Template.csv");
		String[] csvHeader = getHeader(regsiter);

		String officeLevel = commonService.getOfficeLevelByUserId(uId);
		if (officeLevel.equals("District Registrar Office") || officeLevel.equals("Deputy Registrar Office")) {

		}

		try {
			String data = null;
			for (int j = 0; j < 2; j++) {
				if (j == 0) {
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
				}
				if (j == 1) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (csvHeader[i] == "District")
							data = csvHeader[i] + ",";
						if (csvHeader[i] == "SubDistrict")
							data = csvHeader[i] + ",";

					}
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

	public void generateProReport(ArrayList<Register> records, String location, HttpServletResponse response) {
		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = workBook.createSheet("Bulk Return Excel");
		HSSFFont font = workBook.createFont();
		font.setBold(true);
		HSSFCellStyle style = workBook.createCellStyle();
		style.setLocked(true);
		style.setFont(font);
		HSSFRow rowHead = sheet.createRow(0);
		HSSFCell cell = rowHead.createCell(0);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);
		cell = rowHead.createCell(1);
		cell.setCellValue("District");
		cell.setCellStyle(style);
		cell = rowHead.createCell(2);
		cell.setCellValue("SubDistrict");
		cell.setCellStyle(style);
		cell = rowHead.createCell(3);
		cell.setCellValue("Volume No.");
		cell.setCellStyle(style);
		cell = rowHead.createCell(4);
		cell.setCellValue("No. of document");

		cell.setCellStyle(style);
		cell = rowHead.createCell(5);
		cell.setCellValue("Documents No.");
		cell.setCellStyle(style);
		cell = rowHead.createCell(6);
		cell.setCellValue("Total Pages");
		cell.setCellStyle(style);
		cell = rowHead.createCell(7);
		cell.setCellValue("Page Size");
		cell.setCellStyle(style);
		cell = rowHead.createCell(8);
		cell.setCellValue("Collected From");
		cell.setCellStyle(style);

		cell = rowHead.createCell(9);
		cell.setCellValue("Officials Name Collector");
		cell.setCellStyle(style);
		cell = rowHead.createCell(10);
		cell.setCellValue("Designation Collector");
		cell.setCellStyle(style);
		cell = rowHead.createCell(11);
		cell.setCellValue("Collection Date");
		cell.setCellStyle(style);
		cell = rowHead.createCell(12);
		cell.setCellValue("Vendor Name");
		cell.setCellStyle(style);
		cell = rowHead.createCell(13);
		cell.setCellValue("Vendor Designation");
		cell.setCellStyle(style);
		cell = rowHead.createCell(14);
		cell.setCellValue("comments");
		cell.setCellStyle(style);

		cell = rowHead.createCell(15);
		cell.setCellValue("Return To");
		cell.setCellStyle(style);
		cell = rowHead.createCell(16);
		cell.setCellValue("Return Official Name");
		cell.setCellStyle(style);
		cell = rowHead.createCell(17);
		cell.setCellValue("Return designation");
		cell.setCellStyle(style);
		cell = rowHead.createCell(18);
		cell.setCellValue("Return Date");
		cell.setCellStyle(style);

		int r = 0, i = 1;
		for (int j = 0; j < records.size(); j++) {
			r = 0;
			HSSFRow row = sheet.createRow(i);
			row.createCell(r).setCellValue(i);
			r++;
			row.createCell(r).setCellValue(records.get(j).getDistrict());
			r++;
			row.createCell(r).setCellValue(records.get(j).getSubDistrict());
			r++;
			row.createCell(r).setCellValue(records.get(j).getVolumeNumber());
			r++;
			row.createCell(r).setCellValue(records.get(j).getNoOfDocuments());
			r++;
			row.createCell(r).setCellValue(records.get(j).getDocumentNumber());
			r++;
			row.createCell(r).setCellValue(records.get(j).getTotalPages());
			r++;
			row.createCell(r).setCellValue(records.get(j).getPageSize());
			r++;
			row.createCell(r).setCellValue(records.get(j).getCollectedFrom());
			r++;
			row.createCell(r).setCellValue(records.get(j).getOfficialsNameCollector());
			r++;
			row.createCell(r).setCellValue(records.get(j).getDesignationCollector());
			r++;
			row.createCell(r).setCellValue(records.get(j).getCollectionDate());
			r++;
			/*
			 * if(records.get(j).getCollectionDate().contains("-"))
			 * if(records.get(j).getCollectionDate().split("-")[2].length() == 2)
			 */

			// row.createCell(r).setCellValue(String.join("-",records.get(j).getCollectionDate().split("-")[2],records.get(j).getCollectionDate().split("-")[1],records.get(j).getCollectionDate().split("-")[0]
			// )); r++;
			row.createCell(r).setCellValue(records.get(j).getVendorName());
			r++;
			row.createCell(r).setCellValue(records.get(j).getVendorDesignation());
			r++;
			row.createCell(r).setCellValue(records.get(j).getComments());
			i++;

		}

		adjustSheetSize1(sheet);
		try {
			FileOutputStream out = new FileOutputStream(location + "Generated Form Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();

			downloadFile(response, "Generated Form Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private HSSFSheet adjustSheetSize1(HSSFSheet sheet) {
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

		return sheet;
	}

	public void generateAllMissingPDFReport(ArrayList<Map<String, String>> allMissingPDFOneByOneDistricts,
			String location, HttpServletResponse response, String userType, String string) {

		/* by ankush *//* sort arraylist using districtName */
		Collections.sort(allMissingPDFOneByOneDistricts, (Map<String, String> m1, Map<String, String> m2) -> m1
				.get("districtName").compareTo(m2.get("districtName")));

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (allMissingPDFOneByOneDistricts.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("Missing PDF");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			// upload by ankush
			for (int j = 0; j < allMissingPDFOneByOneDistricts.size(); j++) {
				Map<String, String> mapData = allMissingPDFOneByOneDistricts.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("districtName"));
					r++;
					row.createCell(r).setCellValue(mapData.get("subDistrictName"));
					r++;
					row.createCell(r).setCellValue(mapData.get("missingPdfFileId"));
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "Missing PDF Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Missing PDF Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void viewFile(String webLocation, String fileLocation, String fileName) {
		File copyFrom = new File(fileLocation + fileName);
		File copyTo = new File(webLocation + fileName);
		FileInputStream fin = null;
		BufferedInputStream bin = null;
		FileOutputStream fout = null;
		BufferedOutputStream bout = null;
		try {
			fin = new FileInputStream(copyFrom);
			bin = new BufferedInputStream(fin);
			fout = new FileOutputStream(copyTo);
			bout = new BufferedOutputStream(fout);
			byte[] buff = new byte[8192];
			int numChars;
			while ((numChars = bin.read(buff, 0, buff.length)) != -1)
				bout.write(buff, 0, numChars);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				bout.flush();// ???????????
				bout.close();
				fout.flush();
				fout.close();
				bin.close();
				fin.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void generateSoftwareTrakingReport(
			ArrayList<Map<String, String>> allFilesStatusOneByOneSubDistrictsForSoftwareTracking, String location,
			HttpServletResponse response, String userType, String string) {

		/* by ankush *//* sort arraylist using districtName */
		Collections.sort(allFilesStatusOneByOneSubDistrictsForSoftwareTracking, (Map<String, String> m1,
				Map<String, String> m2) -> m1.get("districtName").compareTo(m2.get("districtName")));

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (allFilesStatusOneByOneSubDistrictsForSoftwareTracking.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("PDF Scanning");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("PDF Upload");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("Total Page");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("Data Entry");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			// upload by ankush
			for (int j = 0; j < allFilesStatusOneByOneSubDistrictsForSoftwareTracking.size(); j++) {
				Map<String, String> mapData = allFilesStatusOneByOneSubDistrictsForSoftwareTracking.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("districtName"));
					r++;
					row.createCell(r).setCellValue(mapData.get("subDistrictName"));
					r++;
					row.createCell(r).setCellValue(mapData.get("pdfUpload"));
					r++;
					row.createCell(r).setCellValue(mapData.get("pdfUpload"));
					r++;
					row.createCell(r).setCellValue(mapData.get("totalPageCount"));
					r++;
					row.createCell(r).setCellValue(mapData.get("fileCount"));

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "Software Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Software Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateReportDistrict(HttpServletResponse response, ArrayList<Map<String, String>> records) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("District Wise  generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("District");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Pdf Received");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("Data Entry");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("Scanned Pdf");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("Quality Check");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("Blind DataEntry");
			cell.setCellStyle(style);
			cell = rowHead.createCell(7);
			cell.setCellValue("Uploading");
			cell.setCellStyle(style);
			cell = rowHead.createCell(8);
			cell.setCellValue("Verify By Vendor");
			cell.setCellStyle(style);
			cell = rowHead.createCell(9);
			cell.setCellValue("Verify By Neel");
			cell.setCellStyle(style);
			cell = rowHead.createCell(10);
			cell.setCellValue("Qc Percentage");
			cell.setCellStyle(style);
			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.createCell(r).setCellValue(i - 2);
				r++;
				row.createCell(r).setCellValue(records.get(j).get("districtName"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfReceivedDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("dataEntry"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfScanDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("qcCheck"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("bDataEntry"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfUploadDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("QcNeelDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("QcIgrsDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("percDistrictwise"));
				i++;

			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}

		try {

			FileOutputStream out = new FileOutputStream(keys.getReportLocation() + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(keys.getReportLocation(), "Report.xls", response, false);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateReportSubDistrict(HttpServletResponse response, ArrayList<Map<String, String>> records) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Sub District Wise  generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("District");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Sub District");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("Pdf Received");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("Data Entry");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("Scanned");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("Quality Check");
			cell.setCellStyle(style);
			cell = rowHead.createCell(7);
			cell.setCellValue("Blind DataEntry");
			cell.setCellStyle(style);
			cell = rowHead.createCell(8);
			cell.setCellValue("Uploading");
			cell.setCellStyle(style);
			cell = rowHead.createCell(9);
			cell.setCellValue("Verify By Vendor");
			cell.setCellStyle(style);
			cell = rowHead.createCell(10);
			cell.setCellValue("Verify By Neel");
			cell.setCellStyle(style);

			cell = rowHead.createCell(11);
			cell.setCellValue("Qc Percentage");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.createCell(r).setCellValue(i - 2);
				r++;
				row.createCell(r).setCellValue(records.get(j).get("district"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("subDistrictName"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfReceivedSubDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("dataEntry"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfScanSubDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("qcCheck"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("bDataEntry"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfUploadSubDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("QcNeelSubDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("QcIgrsSubDistrictwise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("percSubDistrictwise"));
				i++;

			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}

		try {

			FileOutputStream out = new FileOutputStream(keys.getReportLocation() + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(keys.getReportLocation(), "Report.xls", response, false);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateReportVolume(HttpServletResponse response, ArrayList<Map<String, String>> records) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Volume wise  generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("District");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Sub District");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("Volume No.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("Pdf Received");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("Data Entry");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("Scanned File");
			cell.setCellStyle(style);
			cell = rowHead.createCell(7);
			cell.setCellValue("Quality Check");
			cell.setCellStyle(style);
			cell = rowHead.createCell(8);
			cell.setCellValue("Blind DataEntry");
			cell.setCellStyle(style);
			cell = rowHead.createCell(9);
			cell.setCellValue("Uploading");
			cell.setCellStyle(style);
			cell = rowHead.createCell(10);
			cell.setCellValue("Verify By Vendor");
			cell.setCellStyle(style);
			cell = rowHead.createCell(11);
			cell.setCellValue("Verify By Neel");
			cell.setCellStyle(style);

			cell = rowHead.createCell(12);
			cell.setCellValue("Qc Percentage");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.createCell(r).setCellValue(i - 2);
				r++;

				row.createCell(r).setCellValue(records.get(j).get("district"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("subDistrictName"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("volumeNo"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfReceivedVolumewise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("dataEntry"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfScanVolumewise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("qcCheck"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("bDataEntry"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("pdfUploadVolumewise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("QcNeelVolumewise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("QcIgrsVolumewise"));
				r++;
				row.createCell(r).setCellValue(records.get(j).get("percVolumewise"));
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}

		try {

			FileOutputStream out = new FileOutputStream(keys.getReportLocation() + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(keys.getReportLocation(), "Report.xls", response, false);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/*
	 * updated by:- kamal Api Note:- by using this method we generated a report of
	 * missing volumen files Date:- 11-12-2021
	 */
	public void generateMissingVolumeReport(ArrayList<String> volumeList, String location, HttpServletRequest request,
			HttpServletResponse response, String District, String SubDistrict, String string) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (volumeList.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report Of " + District + " District ");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < volumeList.size(); j++) {
				String data = volumeList.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(District);
					r++;
					row.createCell(r).setCellValue(SubDistrict);
					r++;
					row.createCell(r).setCellValue(data);

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}

		try {
			FileOutputStream out = new FileOutputStream(location + "Missing Volume Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Missing Volume Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateMismatchVolumeReport(ArrayList<String> volumeList, String location, HttpServletRequest request,
			HttpServletResponse response, String District, String SubDistrict, String string) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (volumeList.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report Of " + District + " District ");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < volumeList.size(); j++) {
				String data = volumeList.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(District);
					r++;
					row.createCell(r).setCellValue(SubDistrict);
					r++;
					row.createCell(r).setCellValue(data);
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}

		try {
			FileOutputStream out = new FileOutputStream(location + "Mismatch PDF Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Mismatch PDF Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	// create by ankush on 20-12-2021
	public void generateReportForAllDistrict(ArrayList<CommonModal> records, String location,
			HttpServletResponse response, String status, String district) {

		XSSFWorkbook workBook = new XSSFWorkbook();
		XSSFSheet sheet = null;
		if (status.equals("")) {
			sheet = workBook.createSheet("Records");
		}
		if (status.equals("A")) {
			sheet = workBook.createSheet("Approval Records");
		}
		if (status.equals("R")) {
			sheet = workBook.createSheet("Reject Records");
		}
		if (status.equals("P")) {
			sheet = workBook.createSheet("Pending Records");
		}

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
			int cellCount=1;
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(4);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			if (status.equals(""))
				titleCell.setCellValue("Software generated report of " + records.get(0).getSubDistrict());
			if (status.equals("A"))
				titleCell.setCellValue("Software generated approval report of " + records.get(0).getSubDistrict());
			if (status.equals("R"))
				titleCell.setCellValue("Software generated rejected report of " + records.get(0).getSubDistrict());
			if (status.equals("P"))
				titleCell.setCellValue("Software generated pending report of " + records.get(0).getSubDistrict());

			XSSFRow rowHead = sheet.createRow(2);
			XSSFCell cell = rowHead.createCell(0);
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
			 * cell = rowHead.createCell(13); cell.setCellValue("MARKET VALUE");
			 * cell.setCellStyle(style); cell = rowHead.createCell(14);
			 * cell.setCellValue("SALE VALUE"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(15); cell.setCellValue("STAMP DUTY");
			 * cell.setCellStyle(style); cell = rowHead.createCell(16);
			 * cell.setCellValue("REGISTRATION FEE"); cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("TEHSIL");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(18);
			 * cell.setCellValue("AREA TYPE (NN/NP/NPP/Janpad)"); cell.setCellStyle(style);
			 */
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VILLAGE NAME (Hindi)");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(21); cell.setCellValue("WARD NAME");
			 * cell.setCellStyle(style); cell = rowHead.createCell(22);
			 * cell.setCellValue("WARD NAME (Hindi)"); cell.setCellStyle(style); cell =
			 * rowHead.createCell(23); cell.setCellValue("AREA NAME");
			 * cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("HOUSE NO./PLOT NO./FLAT NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("WARD/HALKA NO.");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(26); cell.setCellValue("VILLAGE CODE");
			 * cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("KHASRA NO.");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(28); cell.setCellValue("AREA");
			 * cell.setCellStyle(style);
			 */

			/*
			 * cell = rowHead.createCell(29); cell.setCellValue("AREA UNITS");
			 * cell.setCellStyle(style);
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
			 * cell = rowHead.createCell(33); cell.setCellValue("RELATIVE TYPE 1");
			 * cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 1");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 1 (Hindi)");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(36); cell.setCellValue("SEX 1");
			 * cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAN 1");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(38); cell.setCellValue("CASTE 1");
			 * cell.setCellStyle(style); cell = rowHead.createCell(39);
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
			 * cell = rowHead.createCell(43); cell.setCellValue("RELATIVE TYPE 2");
			 * cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("RELATIVE NAME 2 (Hindi)");
			cell.setCellStyle(style);

			/*
			 * cell = rowHead.createCell(46); cell.setCellValue("SEX 2");
			 * cell.setCellStyle(style);
			 */

			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("PAN 2");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			/*
			 * cell = rowHead.createCell(48); cell.setCellValue("CASTE 2");
			 * cell.setCellStyle(style); cell = rowHead.createCell(49);
			 * cell.setCellValue("ADDRESS 2"); cell.setCellStyle(style);
			 */

			/* cell = rowHead.createCell(31); */
			// updated by kamal
			// for adding reasons column in reject file report
			if (status.equals("R")) {
				cell.setCellStyle(style);
				cell.setCellValue("Comments");
				cell = rowHead.createCell(cellCount++);
				cell.setCellStyle(style);

			}
			
			cell.setCellValue("Status");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);

			cell.setCellValue("Verified By");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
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
					 */

					/*
					 * if (!records.get(j).getSaleValue().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getSaleValue()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
					 * if (!records.get(j).getStampDuty().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getStampDuty()); } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
					 */

					/*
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
					 */

					/*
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
					 */

					/*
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
					 * if (!records.get(j).getSex1().equals("")) { try {
					 * row.createCell(r).setCellValue(records.get(j).getSex1().split(",")[0]); }
					 * catch (Exception e) { row.createCell(r).setCellValue("N.A"); } } else {
					 * row.createCell(r).setCellValue("NA"); } r++;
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

					if (status.equals("R")) {
						if (!records.get(j).getReasons().equals("")) {
							row.createCell(r).setCellValue(records.get(j).getComments().split(",")[0]);
						} else {
							row.createCell(r).setCellValue("NA");
						}
						r++;
					}

					/*
					 * if (!records.get(j).getAddress2Hindi().equals("")) {
					 * row.createCell(r).setCellValue(records.get(j).getAddress2Hindi().split(",")[0
					 * ]); } else { row.createCell(r).setCellValue("NA"); } r++;
					 */
					// count party column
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

					if (!records.get(j).getStatus().equals("")) {

						row.createCell(r).setCellValue(records.get(j).getStatus().split(",")[0]);
					} else {
						row.createCell(r).setCellValue("NA");
					}

					  r++;
	                    
	                    /*
	                     * @update  By Mitesh - 22-02-22
	                    */
	                    RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
	                    String uid =(String) requestAttributes.getAttribute("uId", 1);
	                    
	                    
	                    if (!records.get(j).getVerifiedBy().equals("")) {

	                      if(uid.contains("root") || uid.contains("uploadUser") )
	                        row.createCell(r).setCellValue(records.get(j).getVerifiedBy().split(",")[0]);
	                     
	                      else {
	                          if(records.get(j).getVerifiedBy().split(",")[0].contains("Bulk") || records.get(j).getVerifiedBy().split(",")[0].contains("Neel") || records.get(j).getVerifiedBy().split(",")[0].contains("root"))
	                              row.createCell(r).setCellValue("-");
	                          
	                          else
	                            row.createCell(r).setCellValue(records.get(j).getVerifiedBy().split(",")[0]);
	                      }
	                         
	                    } else {
	                        row.createCell(r).setCellValue("NA");
	                    }

	                    r++;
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
			FileOutputStream out = new FileOutputStream(location + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateUnAssignPDFReport(List<DataEntry> records, String location, HttpServletResponse response,
			String string, String string2) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 5));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software Un-Assign PDF generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("PDF Name");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.createCell(r).setCellValue(j + 1);
				r++;
				try {
					row.createCell(r).setCellValue(records.get(j).getDistricts());
					r++;
					row.createCell(r).setCellValue(records.get(j).getSubDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getFileId());
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "Un-Assign Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Un-Assign Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateDataEntryReport(ArrayList<DataEntry> attribute, String location, HttpServletRequest request,
			HttpServletResponse response, String district, String subDistrict) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (attribute.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report Of " + district + " District ");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("ASSIGN USER");
			cell.setCellStyle(style);

			cell = rowHead.createCell(4);
			cell.setCellValue("FILE ID");
			cell.setCellStyle(style);

			cell = rowHead.createCell(5);
			cell.setCellValue("UPLOADED DATE");
			cell.setCellStyle(style);

			cell = rowHead.createCell(6);
			cell.setCellValue("DELETE DATE");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < attribute.size(); j++) {
				// String data = attribute.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(attribute.get(j).getAssignUser());
					r++;
					row.createCell(r).setCellValue(attribute.get(j).getFileId());

					r++;
					row.createCell(r).setCellValue(attribute.get(j).getUploadDate());

					r++;
					row.createCell(r).setCellValue(attribute.get(j).getDeleteDate());
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}

		try {
			FileOutputStream out = new FileOutputStream(location + "DataEntry Track Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "DataEntry Track Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/*
	 * kamal Date:-30/12/2021 Api Note:- This method generate report for main logs
	 * of Data Entry Module
	 * 
	 */
	public void generateLogsReportForDataEntry(List<UploadLog> logs, String location, HttpServletResponse response) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 10));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (logs.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			titleCell.setCellValue("Software generated report of " + logs.get(0).getUserId());

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("User Id.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("Activity.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Date.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("TIME.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("MAC Address.");
			cell = rowHead.createCell(5);
			cell.setCellValue("Device Name.");

			int r = 0, i = 3;
			for (int j = 0; j < logs.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(logs.get(j).getUserId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getActivity());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDate());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getTime());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getMacId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDeviceName());
				i++;
			}

			adjustSheetSize(sheet);

		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");
		}

		try {
			FileOutputStream out = new FileOutputStream(
					location + "MainLogsDataEntry_" + logs.get(0).getUserId() + ".xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "MainLogsDataEntry_" + logs.get(0).getUserId() + ".xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/*
	 * kamal Date:-31/12/2021 Api Note:- This method generate report for main logs
	 * of Verify Module
	 * 
	 */
	public void generateLogsReportForTesting(List<VerifyLog> logs, String location, HttpServletResponse response) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 10));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (logs.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			titleCell.setCellValue("Software generated report of " + logs.get(0).getUserId());

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("User Id.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("FileId.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Activity.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("Date.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("TIME.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("MAC Address.");
			cell = rowHead.createCell(6);
			cell.setCellValue("Device Name.");

			int r = 0, i = 3;
			for (int j = 0; j < logs.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(logs.get(j).getUserId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getFileId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getActivity());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDate());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getTime());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getMacId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDeviceName());
				i++;
			}

			adjustSheetSize(sheet);

		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");
		}

		try {
			FileOutputStream out = new FileOutputStream(location + "MainLogs_" + logs.get(0).getUserId() + ".xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "MainLogs_" + logs.get(0).getUserId() + ".xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/*
	 * kamal Date:-31/12/2021 Api Note:- This method generate report of Update logs
	 * for tracking Verify User in QC Module
	 * 
	 */
	public void generateLogsReportForTestingUpdate(List<UpdateTrackLogs> logs, String location,
			HttpServletResponse response) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 2));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (logs.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			titleCell.setCellValue("Software generated report of " + logs.get(0).getUserId());

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("User Id.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("FileId.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("Activity.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("Date.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("TIME.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("MAC Address.");
			cell = rowHead.createCell(6);
			cell.setCellValue("Device Name.");

			int r = 0, i = 3;
			for (int j = 0; j < logs.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(logs.get(j).getUserId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getFileId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getActivity());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDate());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getTime());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getMacId());
				r++;
				row.createCell(r).setCellValue(logs.get(j).getDeviceName());
				i++;
			}

			adjustSheetSize(sheet);

		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");
		}

		try {
			FileOutputStream out = new FileOutputStream(location + "UpdateLogs_" + logs.get(0).getUserId() + ".xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "UpdateLogs_" + logs.get(0).getUserId() + ".xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/*
	 * kamal Date:-31/12/2021 Api Note:- This method generate report of Work Report
	 * of Verify QC Module
	 * 
	 */
	public void generateReportForVerifyDetails(List<Map<String, String>> verifyUserDetails, String district,
			String subDistrict, String userid, String location, HttpServletResponse response) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (verifyUserDetails.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report of " + userid);

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.NO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB DISTRICTS");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("USER-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("APPROVE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("REJECT");
			cell.setCellStyle(style);
			int r = 0, i = 3;
			for (int j = 0; j < verifyUserDetails.size(); j++) {
				Map<String, String> mapData = verifyUserDetails.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(userid);
					r++;
					row.createCell(r).setCellValue(mapData.get("date"));
					r++;
					row.createCell(r).setCellValue(mapData.get("neelApprove"));
					r++;
					row.createCell(r).setCellValue(mapData.get("neelReject"));
					r++;
					row.createCell(r);
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + userid + "_WorkReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, userid + "_WorkReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/*
	 * kamal Date:-31/12/2021 Api Note:- This method generate report of Work Report
	 * of Verify QC Module
	 * 
	 */
	public void missingDocumentReportForPdf(HttpServletRequest request, ArrayList<Map<String, String>> records,
			String location, HttpServletResponse response, String string, String district, String subDistrict) {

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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated Missing PDF report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICTS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("PDF NO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				Map<String, String> mapData = records.get(j);
				String[] split = mapData.get("missingData").split("@");
				if (split[0].equals("null"))
					continue;
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(string);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(split[0]);
					r++;
					row.createCell(r).setCellValue(split[1]);
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "Missing PDF Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Missing PDF Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateAllApproveReportByIgrs(ArrayList<Map<String, String>> data, String location, String district,
			String subDistrict, String status, HttpServletResponse response) {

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

			titleCell.setCellValue("Software generated " + status.toUpperCase() + " Report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.NO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("STATUS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("SUB-DISTRICT.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			if (status.equals("Pending")) {
				cell.setCellValue("UPLOAD DATE.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(5);
			} else if (status.equals("Rejected")) {
				cell.setCellValue("REJECTED DATE.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(5);
			} else if (status.equals("ApprovedByNeel")) {
				cell.setCellValue("APPROVE DATE.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(5);
			} else {
				cell.setCellValue("APPROVE DATE.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(5);
			}

			if (status.equals("Pending")) {
				cell.setCellValue("UPLOADED BY.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(6);
			} else if (status.equals("Rejected")) {
				cell.setCellValue("REJECTED BY.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(6);
			} else if (status.equals("ApprovedByNeel")) {
				cell.setCellValue("APPROVE BY.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(6);
			} else {
				cell.setCellValue("APPROVE BY.");
				cell.setCellStyle(style);
				cell = rowHead.createCell(6);
			}

			if (status.equals("Pending")) {
				cell.setCellValue("PENDING TOTAL PDF.");
				cell.setCellStyle(style);
			} else if (status.equals("Rejected")) {
				cell.setCellValue("REJECTED TOTAL PDF.");
				cell.setCellStyle(style);
			} else if (status.equals("ApprovedByNeel")) {
				cell.setCellValue("APPROVE TOTAL PDF.");
				cell.setCellStyle(style);
			} else {
				cell.setCellValue("APPROVE TOTAL PDF.");
				cell.setCellStyle(style);
			}

			int r = 0, i = 3;
			for (int j = 0; j < data.size(); j++) {
				Map<String, String> mapData = data.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(status);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					if (status.equals("Pending")) {
						row.createCell(r).setCellValue(mapData.get("pendingUploadData"));
						r++;
					} else if (status.equals("Rejected")) {
						row.createCell(r).setCellValue(mapData.get("rejectedData"));
						r++;
					} else if (status.equals("ApprovedByNeel")) {
						row.createCell(r).setCellValue(mapData.get("pendingUploadData"));
						r++;
					} else {
						row.createCell(r).setCellValue(mapData.get("approvedData"));
						r++;
					}

					if (status.equals("Pending")) {
						row.createCell(r).setCellValue(mapData.get("pendingUploadedBy"));
						r++;
					} else if (status.equals("Rejected")) {
						row.createCell(r).setCellValue(mapData.get("rejectedBy"));
						r++;
					}

					else if (status.equals("ApprovedByNeel")) {
						row.createCell(r).setCellValue(mapData.get("pendingUploadedBy"));
						r++;
					}

					else {
						row.createCell(r).setCellValue(mapData.get("approvedBy"));
						r++;
					}

					if (status.equals("Pending")) {
						row.createCell(r).setCellValue(mapData.get("pandingFiles"));
					} else if (status.equals("Rejected")) {
						row.createCell(r).setCellValue(mapData.get("rejectedFiles"));
					}

					else if (status.equals("ApprovedByNeel")) {
						row.createCell(r).setCellValue(mapData.get("pandingFiles"));
						r++;
					} else {
						row.createCell(r).setCellValue(mapData.get("approvedFiles"));
					}
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + status + "Report.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, status + "Report.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateBulkDeleteReport(HttpServletResponse response, List<CommonModal> commonModals) {

		XSSFWorkbook workbook = new XSSFWorkbook();

		XSSFSheet sheet = workbook.createSheet("Delete Record");

		XSSFCellStyle style = workbook.createCellStyle();
		XSSFFont font = workbook.createFont();
		font.setBold(true);
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);

		int rowCount = 0;
		int cellCount = 0;
		XSSFRow rowHead = sheet.createRow(rowCount++);
		XSSFCell cell = rowHead.createCell(cellCount++);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("District");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("SubDistrict");
		cell.setCellStyle(style);
		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("FileId");
		cell.setCellStyle(style);

		int snoCount = 1;
		for (CommonModal modal : commonModals) {
			cellCount = 0;
			XSSFRow row = sheet.createRow(rowCount++);

			row.setRowStyle(style);
			row.createCell(cellCount++).setCellValue(snoCount++);

			row.createCell(cellCount++).setCellValue(modal.getDistrict());
			row.createCell(cellCount++).setCellValue(modal.getSubDistrict());
			row.createCell(cellCount++).setCellValue(modal.getFileId());
		}

		try {
			ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
			workbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=Bulk Delete Report.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			workbook.close();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateBulkDeleteRegisterReport(String location, HttpServletResponse response, int k, String snos,
			int length) {

		Register record = new Register();

		FileInputStream file = null;
		try {
			file = new FileInputStream(new File(location + "DeleteRegister.xls"));
		} catch (FileNotFoundException e1) {

			e1.printStackTrace();
		}

		HSSFWorkbook workbook = null;
		try {
			workbook = new HSSFWorkbook(file);
		} catch (IOException e1) {

			e1.printStackTrace();
		}
		HSSFSheet sheet = workbook.getSheetAt(0);

		HSSFCellStyle style = workbook.createCellStyle();
		HSSFFont font = workbook.createFont();
		font.setBold(true);

		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);

		record = districtService.retrieveRegisterRecords(snos);

		if (record != null) {
			if (k == 0) {

				HSSFRow rowHead = sheet.createRow(0);
				HSSFCell cell = rowHead.createCell(0);
				cell.setCellValue("S.No");
				cell.setCellStyle(style);
				cell = rowHead.createCell(1);
				cell.setCellValue("District");
				cell.setCellStyle(style);
				cell = rowHead.createCell(2);
				cell.setCellValue("SubDistrict");
				cell.setCellStyle(style);
				cell = rowHead.createCell(3);
				cell.setCellValue("VolumeNumber");
				cell.setCellStyle(style);
			}

			int r = 0;

			HSSFRow row = sheet.createRow(++k);
			row.setRowStyle(style);
			row.createCell(r).setCellValue(k);
			r++;
			row.createCell(r).setCellValue(record.getDistrict());
			r++;
			row.createCell(r).setCellValue(record.getSubDistrict());
			r++;
			row.createCell(r).setCellValue(record.getVolumeNumber());
		}
		adjustSheetSize(sheet);

		try {
			FileOutputStream out = new FileOutputStream(location + "DeleteRegister.xls");
			workbook.write(out);
			out.close();
			workbook.close();
			if (k == length)
				downloadFile(response, "DeleteRegister.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/*
	 * kamal Date:-28-01-2022 Api note:- Generate Report for un assign pdf
	 */

	public void generateUnassignPdf(List<DataEntry> list, String location, String district, String subDistrict,
			HttpServletResponse response) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 10));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (list.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);
			titleCell.setCellValue("Software generated report of " + list.get(0).getUserId());

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("SUB-DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("FILE-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);

			int r = 0, i = 3;
			for (int j = 0; j < list.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(district);
				r++;
				row.createCell(r).setCellValue(subDistrict);
				r++;
				row.createCell(r).setCellValue(list.get(j).getFileId());
				i++;
			}

			adjustSheetSize(sheet);

		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");
		}

		try {
			FileOutputStream out = new FileOutputStream(location + "UnassignData_" + list.get(0).getUserId() + ".xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "UnassignData_" + list.get(0).getUserId() + ".xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateDataEntryWorkReport(List<Map<String, String>> userWorkReport, String location,
			HttpServletResponse response) {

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
		if (userWorkReport.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated Work report of " + userWorkReport.get(0).get("userId"));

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
			cell.setCellValue("USER-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("TOTAL DATA ENTRY.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < userWorkReport.size(); j++) {
				Map<String, String> mapData = userWorkReport.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(mapData.get("District"));
				r++;
				row.createCell(r).setCellValue(mapData.get("subDistrict"));
				r++;
				row.createCell(r).setCellValue(mapData.get("userId"));
				r++;
				row.createCell(r).setCellValue(mapData.get("date"));
				r++;
				row.createCell(r).setCellValue(mapData.get("DataEntryFile"));

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(
					location + "Data_Entry_" + userWorkReport.get(0).get("userId") + ".xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "Data_Entry_" + userWorkReport.get(0).get("userId") + ".xls", location, false, "",
					"");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void mismatchDocumentReportForPdf(HttpServletRequest request, List<CommonModal> reportData, String location,
			HttpServletResponse response, String string) {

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
		if (reportData.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of Mismatch Document  no ");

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
			cell.setCellValue("FILE-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("DOCUMENT NO");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < reportData.size(); j++) {
				CommonModal commonModal = reportData.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(commonModal.getDistrict());
				r++;
				row.createCell(r).setCellValue(commonModal.getSubDistrict());
				r++;
				row.createCell(r).setCellValue(commonModal.getFileId());
				r++;
				row.createCell(r).setCellValue(commonModal.getDocumentNo());

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "mismatchDocumentReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "mismatchDocumentReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void mismatchVolumeReportForPdf(HttpServletRequest request, List<CommonModal> reportData, String location,
			HttpServletResponse response, String string) {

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
		if (reportData.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report of Mismatch Document no");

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
			cell.setCellValue("FILE-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("VOLUME NO");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < reportData.size(); j++) {
				CommonModal commonModal = reportData.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(commonModal.getDistrict());
				r++;
				row.createCell(r).setCellValue(commonModal.getSubDistrict());
				r++;
				row.createCell(r).setCellValue(commonModal.getFileId());
				r++;
				row.createCell(r).setCellValue(commonModal.getVolumeNo());

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "mismatchVolumeReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "mismatchVolumeReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void mismatchNoOfDocumentReport(HttpServletRequest request, ArrayList<Map<String, String>> reportData,
			String location, HttpServletResponse response, String string) {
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
		if (reportData.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report of mismatch no of documents");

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
			cell.setCellValue("VOLUME NO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("DOCUMENT NO IN MAIN");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("DOCUMENT NO REGISTER");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < reportData.size(); j++) {
				Map<String, String> mapData = reportData.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(mapData.get("district"));
				r++;
				row.createCell(r).setCellValue(mapData.get("subDistrict"));
				r++;
				row.createCell(r).setCellValue(mapData.get("VolumeNo"));
				r++;
				row.createCell(r).setCellValue(mapData.get("documentMain"));
				r++;
				row.createCell(r).setCellValue(mapData.get("documentRegister"));

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "mismatchNoOfDocumentReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "mismatchNoOfDocumentReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateTotalDataEntryWorkReport(List<Map<String, String>> userWorkReport, String location,
			HttpServletResponse response) {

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
		if (userWorkReport.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated Work report of Total Work ");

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
			cell.setCellValue("USER-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("TOTAL DATA ENTRY.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < userWorkReport.size(); j++) {
				Map<String, String> mapData = userWorkReport.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(mapData.get("District"));
				r++;
				row.createCell(r).setCellValue(mapData.get("subDistrict"));
				r++;
				row.createCell(r).setCellValue(mapData.get("userId"));
				r++;
				row.createCell(r).setCellValue(mapData.get("date"));
				r++;
				row.createCell(r).setCellValue(mapData.get("DataEntryFile"));

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "TotalWorkReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "TotalWorkReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateMonthlyWorkReport(List<Map<String, String>> userWorkReport, String location,
			HttpServletResponse response) {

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
		if (userWorkReport.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated Work report of Monthly Work ");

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
			cell.setCellValue("USER-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("FROM DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("TO DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("TOTAL DATA ENTRY.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < userWorkReport.size(); j++) {
				Map<String, String> mapData = userWorkReport.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(mapData.get("District"));
				r++;
				row.createCell(r).setCellValue(mapData.get("subDistrict"));
				r++;
				row.createCell(r).setCellValue(mapData.get("userId"));
				r++;
				row.createCell(r).setCellValue(mapData.get("fromDate"));
				r++;
				row.createCell(r).setCellValue(mapData.get("toDate"));
				r++;
				row.createCell(r).setCellValue(mapData.get("DataEntryFile"));

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "MonthlyReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "MonthlyReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void mismatchVolumeSequence(HttpServletRequest request, List<CommonModal> reportData, String location,
			HttpServletResponse response, String string) {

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
		if (reportData.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of Mismatch Volume Sequence ");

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
			cell.setCellValue("FILE-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("VOLUME NO");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("DOR");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < reportData.size(); j++) {
				CommonModal commonModal = reportData.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				row.setRowStyle(style1);
				row.createCell(r).setCellValue(j + 1);
				r++;
				row.createCell(r).setCellValue(commonModal.getDistrict());
				r++;
				row.createCell(r).setCellValue(commonModal.getSubDistrict());
				r++;
				row.createCell(r).setCellValue(commonModal.getFileId());
				r++;
				row.createCell(r).setCellValue(commonModal.getVolumeNo());
				r++;
				row.createCell(r).setCellValue(commonModal.getDateOfRegistration());

				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "mismatchVolumeSequenceReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "mismatchVolumeSequenceReport.xls", location, false, "", "");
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

	public void volumeCSVTemplate(String district) {

		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		File csvTemplate = new File(path + district + "_Template.csv");
		String[] csvHeader = keys.getVolumeCSVHeader();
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

	public void generateVolumeSequenceReport(HttpServletRequest request, List<VolumeSequenceData> records,
			String location, HttpServletResponse response, String string) {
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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Volume Sequence Data");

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
			cell.setCellValue("FromYear");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("ToYear");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("FromVolume");
			cell.setCellStyle(style);
			
			cell = rowHead.createCell(6);
			cell.setCellValue("ToVolume");
			cell.setCellStyle(style);
			
			cell = rowHead.createCell(7);
			cell.setCellValue("FromDoc");
			cell.setCellStyle(style);
			cell = rowHead.createCell(8);
			cell.setCellValue("ToDoc");
			cell.setCellStyle(style);


			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(records.get(j).getDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getSubDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getFromYear());
					r++;
					row.createCell(r).setCellValue(records.get(j).getToYear());
					r++;
					row.createCell(r).setCellValue(records.get(j).getFromVolume());
					r++;
					row.createCell(r).setCellValue(records.get(j).getToVolume());
					r++;
					row.createCell(r).setCellValue(records.get(j).getFromDoc());
					r++;
					row.createCell(r).setCellValue(records.get(j).getToDoc());
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				
			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "Volume Sequence Report.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "Volume Sequence Report.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
	}

	public void generateBulkDeleteVolumeSequenceReport(String location, HttpServletResponse response, int k,
			String snos, int length) {

		VolumeSequenceData record = new VolumeSequenceData();

		FileInputStream file = null;
		try {
			file = new FileInputStream(new File(location + "DeleteVolumeSequenceReport.xls"));
		} catch (FileNotFoundException e1) {

			e1.printStackTrace();
		}

		HSSFWorkbook workbook = null;
		try {
			workbook = new HSSFWorkbook(file);
		} catch (IOException e1) {

			e1.printStackTrace();
		}
		HSSFSheet sheet = workbook.getSheetAt(0);

		HSSFCellStyle style = workbook.createCellStyle();
		HSSFFont font = workbook.createFont();
		font.setBold(true);

		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);

		record = districtService.retrieveVolumeSequenceDataRecords(snos);

		if (record != null) {
			if (k == 0) {

				HSSFRow rowHead = sheet.createRow(0);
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
				cell.setCellValue("FromYear");
				cell.setCellStyle(style);
				cell = rowHead.createCell(4);
				cell.setCellValue("ToYear");
				cell.setCellStyle(style);
				cell = rowHead.createCell(5);
				cell.setCellValue("FromVolume");
				cell.setCellStyle(style);
				cell = rowHead.createCell(6);
				cell.setCellValue("FromDoc");
				cell.setCellStyle(style);
				cell = rowHead.createCell(7);
				cell.setCellValue("ToDoc");

			}

			int r = 0;

			HSSFRow row = sheet.createRow(++k);
			row.setRowStyle(style);
			row.createCell(r).setCellValue(k);
			r++;
			row.createCell(r).setCellValue(record.getDistrict());
			r++;
			row.createCell(r).setCellValue(record.getSubDistrict());
			r++;
			row.createCell(r).setCellValue(record.getFromYear());
			r++;
			row.createCell(r).setCellValue(record.getToYear());
			r++;
			row.createCell(r).setCellValue(record.getFromVolume());
			r++;
			row.createCell(r).setCellValue(record.getFromDoc());
			r++;
			row.createCell(r).setCellValue(record.getToDoc());
		}
		adjustSheetSize(sheet);

		try {
			FileOutputStream out = new FileOutputStream(location + "DeleteVolumeSequenceReport.xls");
			workbook.write(out);
			out.close();
			workbook.close();
			if (k == length)
				downloadFile(response, "DeleteVolumeSequenceReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateLotsFileReport(HttpServletRequest request, List<CommonModelLotsFile> records, String location,
			HttpServletResponse response, String string) {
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
		if (records.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Volume Sequence Data");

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
			cell.setCellValue("LotsFileId");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("FromYear");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("ToYear");
			cell.setCellStyle(style);
			cell = rowHead.createCell(6);
			cell.setCellValue("FileId");
			cell.setCellStyle(style);
			cell = rowHead.createCell(7);
			cell.setCellValue("Status");
			cell.setCellStyle(style);
			cell = rowHead.createCell(8);
			cell.setCellValue("VerifiedBy");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < records.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(records.get(j).getDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getSubDistrict());
					r++;
					row.createCell(r).setCellValue(records.get(j).getLotsFileId());
					r++;
					row.createCell(r).setCellValue(records.get(j).getFromYear());
					r++;
					row.createCell(r).setCellValue(records.get(j).getToYear());
					r++;
					row.createCell(r).setCellValue(records.get(j).getFileId());
					r++;
					row.createCell(r).setCellValue(records.get(j).getStatus());
					r++;
					row.createCell(r).setCellValue(records.get(j).getVerifiedBy());
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "Lots File Report.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "Lots File Report.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
	}

	public void generateReportDeleteDuplicateFiles(HttpServletRequest request, Set<Integer> duplicates, String district,
			String subDistrict, String location, HttpServletResponse response, String string) {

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

		Iterator<Integer> iterator = duplicates.iterator();

		if (duplicates.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Volume Sequence Data");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICT");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("FILEIDS");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);

			int r = 0, i = 3;
			for (int j = 0; j < duplicates.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(district);
					r++;
					row.createCell(r).setCellValue(subDistrict);
					r++;
					row.createCell(r).setCellValue(iterator.next());

					i++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "Duplicate Lots File.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "Duplicate Lots File.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateCreateMissingLotsReport(HttpServletRequest request, List<CommonModal> data, String location,
			HttpServletResponse response, String string) {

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

			titleCell.setCellValue("Software generated  report of  Create Missing Lots");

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
			cell.setCellValue("LotsFileId");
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
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "CreateMissingLots.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "CreateMissingLots.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
	}

	public void generateFilesStatusReport(HttpServletRequest request, List<String> fileIds, String location,
			HttpServletResponse response, String string, String district, String subDistrict, String status) {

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

			titleCell.setCellValue("Software generated  report of  Files Status ");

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
			cell.setCellValue("STATUS.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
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
				FileOutputStream out = new FileOutputStream(location + "FileStatusReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "FileStatusReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateMissingPdfReport(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<MissingDocumentNo> missingDocumentList) {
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
		if (missingDocumentList == null || missingDocumentList.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated  report of  Missing Pdf Report ");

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
			cell.setCellValue("DATE.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("VOLUME NO.");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("DOCUMENT NO.");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			for (int j = 0; j < missingDocumentList.size(); j++) {
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(missingDocumentList.get(j).getDistrict());
					r++;
					row.createCell(r).setCellValue(missingDocumentList.get(j).getSubDistrict());
					r++;
					row.createCell(r).setCellValue(missingDocumentList.get(j).getDateOfRegistration());
					r++;
					row.createCell(r).setCellValue(missingDocumentList.get(j).getVolumeNo());
					r++;
					row.createCell(r).setCellValue(missingDocumentList.get(j).getDocumentNo());
					i++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
					e.printStackTrace();
				}

			}
			adjustSheetSize(sheet);

			try {
				FileOutputStream out = new FileOutputStream(location + "MissingPdfReport.xls");
				workBook.write(out);
				out.close();
				workBook.close();
				downloadFile(response, "MissingPdfReport.xls", location, false, "", "");
			} catch (Exception e) {
				e.printStackTrace();
			}

		}

	}

	public void generateClientReport(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> data) {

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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("SUB-DISTRICTS NAME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("TODAY REMAINING FILES ");
			cell.setCellStyle(style);
			cell = rowHead.createCell(4);
			cell.setCellValue("YESTERDAY APPROVED FILES");
			cell.setCellStyle(style);
			cell = rowHead.createCell(5);
			cell.setCellValue("YESTERDAY REJECTED FILES");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			// upload by ankush
			for (int j = 0; j < data.size(); j++) {
				Map<String, String> mapData = data.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("district"));
					r++;
					row.createCell(r).setCellValue(mapData.get("subDistrict"));
					r++;
					row.createCell(r).setCellValue(mapData.get("todayRemainingFiles"));
					r++;
					row.createCell(r).setCellValue(mapData.get("yesterdayApprovedFiles"));
					r++;
					row.createCell(r).setCellValue(mapData.get("yesterdayRejectedFiles"));
					r++;
				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "ClientWorkReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "ClientWorkReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void generateQcTimeReport(String location, HttpServletRequest request, HttpServletResponse response,
			ArrayList<Map<String, String>> data) {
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
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, 7));

		HSSFCell titleCell = titleRow.createCell(0);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		if (data.size() > 0) {
			titleRow = sheet.createRow(1);
			titleCell = titleRow.createCell(1);
			titleFont.setFontHeightInPoints((short) 13);
			titleStyle.setFont(titleFont);
			titleCell.setCellStyle(titleStyle);

			titleCell.setCellValue("Software generated report");

			HSSFRow rowHead = sheet.createRow(2);
			HSSFCell cell = rowHead.createCell(0);
			cell.setCellValue("S.No");
			cell.setCellStyle(style);
			cell = rowHead.createCell(1);
			cell.setCellValue("USER-ID");
			cell.setCellStyle(style);
			cell = rowHead.createCell(2);
			cell.setCellValue("TODAY LOGIN TIME");
			cell.setCellStyle(style);
			cell = rowHead.createCell(3);
			cell.setCellValue("YESTERDAY LOGOUT TIME ");
			cell.setCellStyle(style);

			int r = 0, i = 3;
			// upload by ankush
			for (int j = 0; j < data.size(); j++) {
				Map<String, String> mapData = data.get(j);
				r = 0;
				HSSFRow row = sheet.createRow(i);
				try {
					row.setRowStyle(style1);
					row.createCell(r).setCellValue(j + 1);
					r++;
					row.createCell(r).setCellValue(mapData.get("userId"));
					r++;
					row.createCell(r).setCellValue(mapData.get("LoginTime"));
					r++;
					row.createCell(r).setCellValue(mapData.get("LogoutTime"));
					r++;

				} catch (Exception e) {
					System.out.println("Error Generate Report");
				}
				row.createCell(r);
				i++;
			}

			adjustSheetSize(sheet);
		} else {
			HSSFRow row = sheet.createRow(3);
			row.setRowStyle(style1);
			row.createCell(1).setCellValue("No Records");

		}
		try {
			FileOutputStream out = new FileOutputStream(location + "QcTimingReport.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, "QcTimingReport.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void generateVolumeApproveReport(String location, HttpServletRequest request, HttpServletResponse response,
			List<CommonModal> records, String district, String subDistrict, String volumeNo) {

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
			cell.setCellValue("STATUS");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VERIFIED BY");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("VERIFIED DATE");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("REASONS");
			cell.setCellStyle(style);
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("COMMENTS");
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
					
					if (!records.get(j).getVerifiedBy().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVerifiedBy());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getVerifiedDate().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getVerifiedDate());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getReasons().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getReasons());
					} else {
						row.createCell(r).setCellValue("NA");
					}
					r++;

					if (!records.get(j).getComments().equals("")) {
						row.createCell(r).setCellValue(records.get(j).getComments());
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
			FileOutputStream out = new FileOutputStream(location + subDistrict + volumeNo + "BulkApprove.xls");
			workBook.write(out);
			out.close();
			workBook.close();
			downloadFile(response, subDistrict + volumeNo + "BulkApprove.xls", location, false, "", "");
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
	
	
	

}

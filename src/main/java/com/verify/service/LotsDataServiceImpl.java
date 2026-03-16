package com.verify.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.swing.text.AttributeSet.ColorAttribute;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Color;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.services.CommonService;
import com.ak.services.LotsDataMainService;
import com.verify.modals.LotsAccessBean;
import com.verify.modals.LotsPercentageAccessBean;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.repository.LotsFileRepo;
import com.verify.repository.LotsPercentageRepo;
import com.verify.repository.LotsRepo;
import com.verify.repository.MasterAndPercentagerFileRepo;

@Component
public class LotsDataServiceImpl implements LotsDataService {

	@Autowired
	private CommonService commonService;

	@Autowired
	private LotsRepo lotsRepo;

	@Autowired
	private LotsDataMainService lotsDataMainService;

	@Autowired
	private LotsFileRepo lotsFileRepo;

	@Autowired
	private LotsPercentageRepo lotsPercentageFileRepo;

	@Autowired
	private MasterAndPercentagerFileRepo masterAndLotsPercentageDao;

	@Autowired
	private FreezeActivitesService freezeActivitesService;
	private static final DecimalFormat df = new DecimalFormat("0.000");

	@Override
	public ArrayList<Map<String, String>> retrieveLotsNoByDistrictAndSubDistrict(String district, String subDistrict) {

		ArrayList<Map<String, String>> lotsDataList = new ArrayList<Map<String, String>>();

		List<LotsAccessBean> lotsAccessBeanList = lotsRepo.findLotsNoByDistrictAndSubDistrict(district, subDistrict);
		if (lotsAccessBeanList != null) {
			for (LotsAccessBean lotsAccessBean : lotsAccessBeanList) {
				Map<String, String> lotsData = new HashMap<String, String>();
				// List<LotsFileAccessBean> lotsFileAccessBean=
				// lotsFileRepo.findByLotsNo(lotsAccessBean.getLotsNo());
				lotsData.put("lotsNo", lotsAccessBean.getLotsNo());

				Long totalFilesCount = lotsFileRepo.countByLotsNo(lotsAccessBean.getLotsNo());
				lotsData.put("totalFilesCount", totalFilesCount.toString());

				Long totalApprovedFilesCount = lotsFileRepo.countByLotsNoAndStatus(lotsAccessBean.getLotsNo(), "A");
				lotsData.put("totalApprovedFilesCount", totalApprovedFilesCount.toString());

				Long totalRejectedFilesCount = lotsFileRepo.countByLotsNoAndStatus(lotsAccessBean.getLotsNo(), "R");
				lotsData.put("totalRejectedFilesCount", totalRejectedFilesCount.toString());

				Long totalPendingFilesCount = totalFilesCount - (totalApprovedFilesCount + totalRejectedFilesCount);
				lotsData.put("totalPendingFilesCount", totalPendingFilesCount.toString());

				try {
					int dataCorrectPercentge = (int) ((totalApprovedFilesCount * 100) / totalFilesCount + 0.5);
					lotsData.put("dataCorrectPercentge", Integer.toString(dataCorrectPercentge));
				} catch (Exception e) {
					lotsData.put("dataCorrectPercentge", "0");
				}
				int dataQCPercentge = 0;
				try {
					dataQCPercentge = (int) ((totalFilesCount * 100) / 20 + 0.5);
					lotsData.put("dataQCPercentge", Integer.toString(dataQCPercentge));
				} catch (Exception e) {
					lotsData.put("dataQCPercentge", "0");
				}

				List<String> verifiedByList = lotsFileRepo.findDistinctVerifiedByByLotsNo(lotsAccessBean.getLotsNo());
				String verifiedBy = verifiedByList.stream().map(Object::toString)
						.filter(e -> !(e.equalsIgnoreCase("root") || e.equalsIgnoreCase("NEEL"))).distinct()
						.collect(Collectors.joining(","));
				lotsData.put("verifiedBy", verifiedBy);

				lotsDataList.add(lotsData);

				// save data for easy retrieve in home page
				LotsPercentageAccessBean lotsPercentageAccessBean = new LotsPercentageAccessBean();
				lotsPercentageAccessBean.setLotsId(lotsAccessBean.getLotsNo());// Wrong name By mistake
				lotsPercentageAccessBean.setPercentageIgrs(Integer.toString(dataQCPercentge));
				lotsPercentageFileRepo.save(lotsPercentageAccessBean);
			}
		}
		return lotsDataList;
	}

	@Override
	public List<String> fileListBylots(String lotsNo) {
		return lotsFileRepo.findFileIdByLotsNoAndStatus(lotsNo, "P");
	}

	@Override
	public void updateFileIdStatus(String fileId, String status, String uId, String district) {
		lotsFileRepo.updateStatusAndVerifiedByByFileIdAndDistrict(fileId, status, uId, district);
	}

	@Override
	public void refreshLotsPercentage() {
		List<String> allDistricts = commonService.getAllDistricts();

		// allDistricts = Arrays.asList("Mungeli");

		for (String district : allDistricts) {
			ArrayList<String> allSubDistrict = commonService.getAllSubDistrictByDistrict(district);
			for (String subDistrict : allSubDistrict) {

				ArrayList<Map<String, String>> retrieveLotsNoWithQC = lotsDataMainService.retrieveLotsNoWithQC(district,
						subDistrict, "", true);
				for (Map<String, String> map : retrieveLotsNoWithQC) {
					String lotsNo = map.get("lotsNo");
					/*
					 * String totalFilesCount = map.get("totalFilesCount"); String
					 * totalPendingFilesCount = map.get("totalPendingFilesCount");
					 */

					// IGRS QC IN percentage
					String dataQCPercentge = map.get("dataQCPercentge");
					String neelQCpercentage = map.get("neelQCpercentage");
					LotsPercentageAccessBean accessBean = new LotsPercentageAccessBean();
					accessBean.setDistrict(district);
					accessBean.setSubDistrict(subDistrict);
					accessBean.setPercentageIgrs(dataQCPercentge);
					accessBean.setPercentageNeel(neelQCpercentage);
					accessBean.setLotsId(lotsNo);
					saveOrUpadteLotsPercentage(accessBean);
				}

			}

		}
	}

	private void saveOrUpadteLotsPercentage(LotsPercentageAccessBean accessBean) {

		// check lost exits or not
		LotsPercentageAccessBean dBAccessBean = this.lotsPercentageFileRepo.findByDistrictAndSubDistrictAndLotsId(
				accessBean.getDistrict(), accessBean.getSubDistrict(), accessBean.getLotsId());
		dBAccessBean = dBAccessBean == null ? accessBean : dBAccessBean;

		// set updated data
		dBAccessBean.setPercentageIgrs(accessBean.getPercentageIgrs());
		dBAccessBean.setPercentageNeel(accessBean.getPercentageNeel());
		lotsPercentageFileRepo.save(dBAccessBean);

	}

	@Override
	public List<String> getAllLotsNameByDistrictNameSubDistrict(String district, String subDistrict, String type) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;
		List<MasterAndPercentagerAccessBean> masterAccesBean = new ArrayList<>();
		if (type.equalsIgnoreCase("Retrieve")) {
			masterAccesBean = masterAndLotsPercentageDao.findAllBySubDistrictAndPercentageIgrs(district, subDistrict,
					"0");
		} else if (type.equalsIgnoreCase("Verify")) {
			masterAccesBean = masterAndLotsPercentageDao.findAllBySubDistrictAndPercentageIgrs(district, subDistrict,
					"100");
		}

		List<String> collect = masterAccesBean.stream().map(masterBean -> masterBean.getYear())
				.collect(Collectors.toList());
		return collect;

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Map<String, String>> getTrackIGRS(String uId, HttpServletRequest request) {

		List<Map<String, String>> result = new ArrayList<Map<String, String>>();

		List<String> allDistricts = (ArrayList<String>) request.getSession(false).getAttribute("allDistricts");

		/*
		 * if (uId.equals("root")) { allDistricts = commonService.getAllDistricts(); }
		 * else allDistricts = commonService.getAllDistricts(uId);
		 */

		for (String district : allDistricts) {
			Map<String, String> map = new HashMap<String, String>();

			Double districtAVGIGRS = lotsPercentageFileRepo.findIGRSAvgByDistrict(district);

			Double districtAVGNeel = lotsPercentageFileRepo.findNeelAvgByDistrict(district);

			if (districtAVGNeel == null) {

				// total file in district
				long totalUploadedInSubDistrict = commonService.getTotalUploadedInSubDistrict(district, null, false);

				long totalIGRSQCCount = commonService.getTotalIGRSQCCount(district, null);
				long totalNeelQCCount = commonService.getTotalNeelQCCount(district, null);

				districtAVGIGRS = ((double) totalIGRSQCCount * 100) / (double) totalUploadedInSubDistrict;

				districtAVGNeel = ((double) totalNeelQCCount * 100) / (double) totalUploadedInSubDistrict;

				if (districtAVGNeel.isNaN())
					districtAVGNeel = 0d;

				if (districtAVGIGRS.isNaN())
					districtAVGIGRS = 0d;

				map.put("isLotsExtis", String.valueOf(false));

			} else {
				map.put("isLotsExtis", String.valueOf(true));
			}

			if (districtAVGIGRS == null)
				districtAVGIGRS = 0d;

			map.put("districtName", district);
			map.put("qcIGRS", String.valueOf(df.format(districtAVGIGRS)));
			map.put("qcNeel", String.valueOf(df.format(districtAVGNeel)));

			result.add(map);
		}

		return result;
	}

	@Override
	public List<Map<String, String>> getTrackDistrict(String uId, String district) {
		// TODO Auto-generated method stub
		List<Map<String, String>> result = new ArrayList<Map<String, String>>();
		ArrayList<String> allSubDistrict = commonService.getAllSubDistrictByUserId(uId, district);

		for (String subDistrict : allSubDistrict) {
			Map<String, String> map = new HashMap<String, String>();

			Double districtAVGIGRS = lotsPercentageFileRepo.findIGRSAvgByDistrictAndSubDistrict(district, subDistrict);
			Double districtAVGNeel = lotsPercentageFileRepo.findNeelAvgByDistrictAndSubDistrict(district, subDistrict);

			if (districtAVGNeel == null) {

				// total file in district
				long totalUploadedInSubDistrict = commonService.getTotalUploadedInSubDistrict(district, subDistrict,
						false);

				long totalIGRSQCCount = commonService.getTotalIGRSQCCount(district, subDistrict);
				long totalNeelQCCount = commonService.getTotalNeelQCCount(district, subDistrict);

				districtAVGIGRS = ((double) totalIGRSQCCount * 100) / (double) totalUploadedInSubDistrict;

				districtAVGNeel = ((double) totalNeelQCCount * 100) / (double) totalUploadedInSubDistrict;

				if (districtAVGNeel.isNaN())
					districtAVGNeel = 0d;

				if (districtAVGIGRS.isNaN())
					districtAVGIGRS = 0d;

				map.put("isLotsExtis", String.valueOf(false));
			} else {
				map.put("isLotsExtis", String.valueOf(true));
			}

			if (districtAVGIGRS == null)
				districtAVGIGRS = 0d;

			map.put("districtName", district);
			map.put("subDistrictName", subDistrict);

			map.put("qcIGRS", String.valueOf(df.format(districtAVGIGRS)));
			map.put("qcNeel", String.valueOf(df.format(districtAVGNeel)));

			result.add(map);
		}

		return result;
	}

	@Override
	public List<LotsPercentageAccessBean> getTrackSubDistrict(String uId, String district, String subDistrict) {

		List<LotsPercentageAccessBean> result = this.lotsPercentageFileRepo.findByDistrictAndSubDistrict(district,
				subDistrict);

		try {
			// sort by @Ankush
			result.sort((e1, e2) -> {
				String[] split1 = e1.getLotsId().split("-");
				String[] split2 = e2.getLotsId().split("-");

				Integer firstObj = Integer.parseInt(split1[1]);
				Integer secondObj = Integer.parseInt(split2[1]);

				Integer compareTo = firstObj.compareTo(secondObj) * (-1);

				Integer firstLast = Integer.parseInt(split1[2]);
				Integer secondLast = Integer.parseInt(split2[2]);

				if (compareTo == 0)
					return firstLast.compareTo(secondLast);

				return compareTo;

			});
		} catch (Exception ex) {
		}

		return result;
	}

	@SuppressWarnings({ "unchecked" })
	@Override
	public ByteArrayInputStream generateTrackingReport(String uId, String key, HttpServletRequest request) {
		Workbook workbook = null;

		switch (key) {
		case "IGRS": {
			List<Map<String, Object>> trackData = (List<Map<String, Object>>) request.getSession(false)
					.getAttribute("trackData");
			workbook = generateIGRSTrackReport(trackData, uId, true);
		}
			break;

		case "District": {
			List<Map<String, String>> trackData = (List<Map<String, String>>) request.getSession(false)
					.getAttribute("trackDistrictData");

			// workbook = generateIGRSTrackReport(trackData, uId, true);

		}
			break;
		case "SubDistrict": {
			List<MasterAndPercentagerAccessBean> trackData = (List<MasterAndPercentagerAccessBean>) request
					.getSession(false).getAttribute("trackSubDistrictData");

			workbook = generateSubDistrictTrackReport(trackData, uId);

		}
			break;
		case "lots": {

			List<Map<String, String>> trackData = (List<Map<String, String>>) request.getSession(false)
					.getAttribute("trackLotsData");
			workbook = generateLotsTrackReport(trackData);
		}
			break;
		default:
			workbook = new HSSFWorkbook();
			workbook.createSheet("Records").createRow(5).createCell(3).setCellValue("No Data Found");

			break;

		}

		try {

			if (workbook == null) {
				workbook = new HSSFWorkbook();
				workbook.createSheet("Records").createRow(5).createCell(3).setCellValue("No Data Found");
			}

			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			// write workbook to the output-stream
			workbook.write(outputStream);
			workbook.close();
			// Convert output-stream to the input-stream and return it
			return new ByteArrayInputStream(outputStream.toByteArray());
		} catch (IOException e) {
			// an exception when workbook not be write to the output-stream successfully
			e.printStackTrace();
		}

		return null;
	}

	private Workbook generateLotsTrackReport(List<Map<String, String>> trackData) {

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

		titleCell.setCellValue("Software Generated Tracking Report");

		HSSFRow rowHead = sheet.createRow(2);

		int cellCount = 0;
		HSSFCell cell = rowHead.createCell(cellCount++);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Distrct");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Sub-Distrct");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Year");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("File Id");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Main Status");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Bulk QC Status");
		cell.setCellStyle(style);

		int rowCount = 3;
		for (Map<String, String> data : trackData) {

			cellCount = 0;
			HSSFRow rowData = sheet.createRow(rowCount);
			rowCount++;
			HSSFCell cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(rowCount - 3);

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(data.get("district"));

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(data.get("subDistrict"));

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(data.get("lotsId"));

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(data.get("fileId"));

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(data.get("mainStatus"));

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(data.get("pageStatus"));
		}

		// adjust sheet column
		freezeActivitesService.adjustSheetSize(sheet);
		return workBook;

	}

	private Workbook generateSubDistrictTrackReport(List<MasterAndPercentagerAccessBean> trackData, String uId) {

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

		titleCell.setCellValue("Software Generated Tracking Report");

		HSSFRow rowHead = sheet.createRow(2);

		int cellCount = 0;
		HSSFCell cell = rowHead.createCell(cellCount++);
		cell.setCellValue("S.No");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Distrct");
		cell.setCellStyle(style);

		/*
		 * cell = rowHead.createCell(2); cell.setCellValue("QC By Neel");
		 * cell.setCellStyle(style);
		 */

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Sub-Distrct");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Year");
		cell.setCellStyle(style);

		if (uId.equals("root")) {
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("QC By NEEL");
			cell.setCellStyle(style);
		}

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("QC By IGRS");
		cell.setCellStyle(style);

		int rowCount = 3;
		for (MasterAndPercentagerAccessBean accessBean : trackData) {
			cellCount = 0;
			HSSFRow rowData = sheet.createRow(rowCount);
			rowCount++;
			HSSFCell cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(rowCount - 3);

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(accessBean.getDistrict());

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(accessBean.getSubDistrict());

			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(accessBean.getYear());

			if (uId.equals("root")) {
				cell0 = rowData.createCell(cellCount++);
				cell0.setCellValue(accessBean.getPercentageNeel() + "%");
			}
			cell0 = rowData.createCell(cellCount++);
			cell0.setCellValue(accessBean.getPercentageIgrs() + "%");
		}

		// adjust sheet column
		freezeActivitesService.adjustSheetSize(sheet);
		return workBook;

	}

	@SuppressWarnings("unchecked")
	private Workbook generateIGRSTrackReport(List<Map<String, Object>> trackData, String uId,
			boolean isIncludeSubDistrict) {
		HSSFWorkbook workBook = new HSSFWorkbook();
		HSSFSheet sheet = workBook.createSheet("Records");

		//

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
		style.setVerticalAlignment(VerticalAlignment.CENTER);

		HSSFCellStyle style1 = workBook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);

		HSSFCellStyle rowStyle = workBook.createCellStyle();
		rowStyle.setAlignment(HorizontalAlignment.CENTER);
		rowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		rowStyle.setFont(font);
		rowStyle.setFillForegroundColor(HSSFColor.HSSFColorPredefined.GOLD.getIndex());
		rowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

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

		titleCell.setCellValue("Software Generated Tracking Report");

		HSSFRow rowHead = sheet.createRow(2);

		int cellCount = 0;

		HSSFCell cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Registration District");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Revenue District");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Sub-District");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Total Volumes for Digitization");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Completed Volumes");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Total Documents for Digitization");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Scanned Documents");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("DataEntry Completed Documents");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("No. of Documents Uploaded");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Percentage of Uploaded Documents");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Verification (QC) Done by Department");
		cell.setCellStyle(style);

		cell = rowHead.createCell(cellCount++);
		cell.setCellValue("Verification (QC) Percentage");
		cell.setCellStyle(style);

		if (uId.equals("root")) {
			cell = rowHead.createCell(cellCount++);
			cell.setCellValue("NEEL QC");
			cell.setCellStyle(style);
		}

		int rowCount = 3;
		for (Map<String, Object> districtData : trackData) {
			cellCount = 0;

			List<Map<String, String>> subDistrictDataList = (List<Map<String, String>>) districtData
					.get("subDistrictData");
			// loop for Sub District
			for (int i = 0; i < subDistrictDataList.size(); i++) {
				Map<String, String> subDistrictData = subDistrictDataList.get(i);
				cellCount = 0;
				HSSFRow rowData = sheet.createRow(rowCount++);

				HSSFCell cell0;
				Object districtName = districtData.get("districtName");
				if (i == 0) {
					int size = subDistrictDataList.size();
					if (size > 1)
						sheet.addMergedRegion(new CellRangeAddress((rowCount - 1), (rowCount + size - 2), 0, 0));

					cell0 = rowData.createCell(cellCount++);
					cell0.setCellStyle(style);
					cell0.setCellValue(districtName.toString());
				} else {
					cellCount++;
				}
				cell0 = rowData.createCell(cellCount++);
				cell0.setCellValue(districtName.toString());

				cell0 = rowData.createCell(cellCount++);
				String subDistrictName = subDistrictData.get("subDistrictName");
				cell0.setCellValue(subDistrictName);

				cell0 = rowData.createCell(cellCount++);
				String totalVolumes = subDistrictData.get("totalVolumes");
				cell0.setCellValue(totalVolumes);

				cell0 = rowData.createCell(cellCount++);
				String totalUploadedVolumes = subDistrictData.get("totalUploadedVolumes");
				cell0.setCellValue(totalUploadedVolumes);

				cell0 = rowData.createCell(cellCount++);
				String totalDocument = subDistrictData.get("totalDocument");
				cell0.setCellValue(totalDocument);

				cell0 = rowData.createCell(cellCount++);
				String totalScannedDocument = subDistrictData.get("totalScannedDocument");
				cell0.setCellValue(totalScannedDocument);

				cell0 = rowData.createCell(cellCount++);
				String totalDataEntry = subDistrictData.get("totalDataEntry");
				cell0.setCellValue(totalDataEntry);

				cell0 = rowData.createCell(cellCount++);
				String totalUploadedDocument = subDistrictData.get("totalUploadedDocument");
				cell0.setCellValue(totalUploadedDocument);

				cell0 = rowData.createCell(cellCount++);
				String percentageOfUploadedDocument = subDistrictData.get("percentageOfUploadedDocument");
				cell0.setCellValue(percentageOfUploadedDocument);

				cell0 = rowData.createCell(cellCount++);
				String qcIGRS = subDistrictData.get("qcIGRS");
				cell0.setCellValue(qcIGRS);

				cell0 = rowData.createCell(cellCount++);
				String qcIGRSPercentage = subDistrictData.get("qcIGRSPercentage");
				cell0.setCellValue(qcIGRSPercentage);

				if (uId.equals("root")) {
					cell0 = rowData.createCell(cellCount++);
					String qcNeelPercentage = subDistrictData.get("qcNeelPercentage");
					cell0.setCellValue(qcNeelPercentage);
				}
			} // subDistrict loop end

			cellCount = 0;
			HSSFRow totalRowData = sheet.createRow(rowCount++);
			totalRowData.setRowStyle(rowStyle);
			sheet.addMergedRegion(new CellRangeAddress(rowCount - 1, rowCount - 1, 0, 2));

			HSSFCell cell1 = totalRowData.createCell(cellCount++);
			cell1.setCellValue("Total");
			cell1.setCellStyle(rowStyle);

			cellCount = 3;
			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalVolume = districtData.get("sumOfTotalVolume");
			cell1.setCellValue(sumOfTotalVolume.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalUploadedVolumes = districtData.get("sumOfTotalUploadedVolumes");
			cell1.setCellValue(sumOfTotalUploadedVolumes.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalDocument = districtData.get("sumOfTotalDocument");
			cell1.setCellValue(sumOfTotalDocument.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalScannedDocument = districtData.get("sumOfTotalScannedDocument");
			cell1.setCellValue(sumOfTotalScannedDocument.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalDataEntry = districtData.get("sumOfTotalDataEntry");
			cell1.setCellValue(sumOfTotalDataEntry.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalUploadedDocument = districtData.get("sumOfTotalUploadedDocument");
			cell1.setCellValue(sumOfTotalUploadedDocument.toString());
			cell1.setCellStyle(rowStyle);

			//
			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfPercentageOfUploadedDocument = districtData.get("sumOfPercentageOfUploadedDocument");
			cell1.setCellValue(sumOfPercentageOfUploadedDocument.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfTotalIGRSApprove = districtData.get("sumOfTotalIGRSApprove");
			cell1.setCellValue(sumOfTotalIGRSApprove.toString());
			cell1.setCellStyle(rowStyle);

			cell1 = totalRowData.createCell(cellCount++);
			Object sumOfQcIGRSPercentage = districtData.get("sumOfQcIGRSPercentage");
			cell1.setCellValue(sumOfQcIGRSPercentage.toString());
			cell1.setCellStyle(rowStyle);

			if (uId.equals("root")) {
				cell1 = totalRowData.createCell(cellCount++);
				Object sumQcNeelPercentage = districtData.get("sumQcNeelPercentage");
				cell1.setCellValue(sumQcNeelPercentage.toString());
				cell1.setCellStyle(rowStyle);
			}

			rowCount++;
		}

		// adjust sheet column
		freezeActivitesService.adjustSheetSize(sheet);
		return workBook;
	}

	@Override
	public List<Map<String, String>> getTrackLotsByLotName(String uId, String district, String subDistrict,
			String lotName) {
		return this.lotsDataMainService.getAllDestailsOfLotsByLotId(district, subDistrict, lotName);
	}

	@Override
	public List<LotsPercentageAccessBean> getTrackSubDistrictFromLotsPercentage(String uId, String district,
			String subDistrict) {
		List<LotsPercentageAccessBean> result = this.lotsPercentageFileRepo.findByDistrictAndSubDistrict(district,
				subDistrict);

		try {
			// sort by @Ankush
			result.sort((e1, e2) -> {
				String[] split1 = e1.getLotsId().split("-");
				String[] split2 = e2.getLotsId().split("-");

				Integer firstObj = Integer.parseInt(split1[1]);
				Integer secondObj = Integer.parseInt(split2[1]);

				Integer compareTo = firstObj.compareTo(secondObj) * (-1);

				Integer firstLast = Integer.parseInt(split1[2]);
				Integer secondLast = Integer.parseInt(split2[2]);

				if (compareTo == 0)
					return firstLast.compareTo(secondLast);

				return compareTo;

			});
		} catch (Exception ex) {
		}

		return result;
	}

}

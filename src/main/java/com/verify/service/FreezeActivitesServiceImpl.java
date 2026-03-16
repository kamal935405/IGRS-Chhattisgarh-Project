package com.verify.service;

import java.math.BigInteger;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import org.springframework.stereotype.Component;

import com.verify.modals.FreezeActivites;
import com.verify.repository.FreezeActivitesRepository;

@Component
public class FreezeActivitesServiceImpl implements FreezeActivitesService {
	@Autowired
	private FreezeActivitesRepository freezeActivitesRepository;

	@Override
	public void saveFreezeActivite(List<FreezeActivites> activites) {
		this.freezeActivitesRepository.saveAll(activites);
	}

	@Override
	public List<FreezeActivites> createFreezeActivites(List<Map<String, String>> activites) {
		List<FreezeActivites> data = new ArrayList<>();

		for (Map<String, String> map : activites) {
			String district = map.get("districtName");

			if (district == null)
				continue;

			FreezeActivites acti = new FreezeActivites();
			acti.setDistrict(district);
			acti.setSubDistrict(map.get("subDistrictName"));

			String totalCount = map.get("totalDataSubDistrictWise");
			acti.setUploadedFile(totalCount);

			BigInteger totalCount1 = new BigInteger(totalCount);
			
			//Contains sum of status 'P' and 'A'
			String pendingCount = map.get("pendingCount");

			acti.setApproveFile(pendingCount);
			
			
            acti.setQcIgrs( map.get("approvedCount"));
            acti.setQcNeel(pendingCount);
			acti.setPendingFile((totalCount1.subtract(new BigInteger(pendingCount))).toString());
			acti.setRejectedFile(map.get("rejectedCount"));
			acti.setTotalPages(map.get("totalPageCount"));
			data.add(acti);
		}
		return data;
	}

	@Override
	public List<FreezeActivites> findFreezeActiviteByDate(String date) {
		return this.freezeActivitesRepository.findByDate(date);
	}

	@Override
	public List<String> allActivitiesHistoryDates() {
		List<String> findAllHistoryData = this.freezeActivitesRepository.findAllHistoryData();
		return findAllHistoryData;
	}

	@Override
	public FreezeActivites findFreezeActivitesByDistrictAndSubDistrictAndDate(String district, String subDistrict,
			String date) {
		
		return this.freezeActivitesRepository.findByDistrictAndSubDistrictAndDate(district, subDistrict, date);
	}
	@Override
	public HSSFSheet adjustSheetSize(HSSFSheet sheet) {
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

	@Override
    public Workbook exportAllFreezeActivies() {
        List<FreezeActivites> freezeActivites = this.freezeActivitesRepository.findAll();

        HSSFWorkbook workBook = new HSSFWorkbook();
        HSSFSheet sheet = workBook.createSheet("All Records");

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

        titleCell.setCellValue("Software generated report");

        HSSFRow rowHead = sheet.createRow(2);

        HSSFCell cell = rowHead.createCell(0);
        cell.setCellValue("S.No");
        cell.setCellStyle(style);

        cell = rowHead.createCell(1);
        cell.setCellValue("Month");
        cell.setCellStyle(style);

        cell = rowHead.createCell(2);
        cell.setCellValue("Total File Upload");
        cell.setCellStyle(style);

        cell = rowHead.createCell(3);
        cell.setCellValue("Total Pages");
        cell.setCellStyle(style);

        List<String> dates = freezeActivites.stream().map(e -> e.getDate()).distinct().collect(Collectors.toList());

        int count = 3;
        for (String date : dates) {

			String monthName = null;
			try {
				monthName = getMonthName(date, true);
			} catch (ParseException e1) {
				monthName = date;
				e1.printStackTrace();
			}

            long totalUploadedFile = freezeActivites.stream().filter(e -> e.getDate().equalsIgnoreCase(date))
                    .map(e -> Long.parseLong(e.getUploadedFile())).mapToLong(e -> e).sum();

            long totalUpladedPages = freezeActivites.stream().filter(e -> e.getDate().equalsIgnoreCase(date))
                    .map(e -> Long.parseLong(e.getTotalPages())).mapToLong(e -> e).sum();

            HSSFRow row_3 = sheet.createRow(count++);
            // sno
            HSSFCell newCell0 = row_3.createCell(0);
            newCell0.setCellValue(count - 3);

            // Month
            HSSFCell newCell = row_3.createCell(1);
            newCell.setCellValue(monthName);

            // Total File
            HSSFCell newCell2 = row_3.createCell(2);
            newCell2.setCellValue(totalUploadedFile);

            // uploaded total pages
            HSSFCell newCell3 = row_3.createCell(3);
            newCell3.setCellValue(totalUpladedPages);
        }

        adjustSheetSize(sheet);

        return workBook;

    }

	private String getMonthName(String date, boolean minusOneMonth) throws ParseException {

		return minusOneMonth
				? LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy")).minusMonths(1).getMonth().name()
				: LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy")).getMonth().name();

    }

	@Override
	public void saveFreezeActivite(FreezeActivites activites) {
		this.freezeActivitesRepository.save(activites);
	}

	@Override
	public String getDateBefore(String date2,List<String> allActivitiesHistoryDates) throws ParseException {
		/* List<String> allActivitiesHistoryDates = allActivitiesHistoryDates(); */

		DateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");

		Date biggerDate = simpleDateFormat.parse(date2);
		List<Date> dateList = allActivitiesHistoryDates.stream().map(e -> {

			try {
				return simpleDateFormat.parse(e);
			} catch (ParseException e1) {
				e1.printStackTrace();
			}
			return null;
		}).filter(e -> e != null).sorted().collect(Collectors.toList());

		int indexOf = dateList.indexOf(biggerDate);
		if (indexOf == 0) {
			return null;
		} else {
			return simpleDateFormat.format(dateList.get(indexOf - 1));
		}

	}
	
	
	@Override
	public String getDateBefore(String date2) throws ParseException {
		List<String> allActivitiesHistoryDates = allActivitiesHistoryDates();

		DateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");
		
		Date biggerDate = simpleDateFormat.parse(date2);
		List<Date> dateList = allActivitiesHistoryDates.stream().map(e -> {

			try {
				return simpleDateFormat.parse(e);
			} catch (ParseException e1) {
				e1.printStackTrace();
			}
			return null;
		}).filter(e -> e != null).sorted().collect(Collectors.toList());

		int indexOf = dateList.indexOf(biggerDate);
		if (indexOf == 0) {
			return null;
		} else {
			return simpleDateFormat.format(dateList.get(indexOf - 1));
		}

	}

	@Override
	public List<FreezeActivites> findAll() {
		return this.freezeActivitesRepository.findAll();
	}

	@Override
	public Double sumOfIGRSQC(String date) {

		return freezeActivitesRepository.sumOfIGRSQC(date);
	}

	@Override
	public Double sumOfIGRSReject(String date) {
		return freezeActivitesRepository.sumOfIGRSReject(date);
	}

	@Override
	public Double sumOfTotalUploadedFile(String date) {
		return freezeActivitesRepository.sumOfTotalUploadedFile(date);
	}
}

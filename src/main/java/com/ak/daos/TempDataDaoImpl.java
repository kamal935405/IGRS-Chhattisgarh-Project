package com.ak.daos;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Iterator;
import java.util.List;

import javax.crypto.SecretKey;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.modals.tempModals.BalodTempData;
import com.ak.modals.tempModals.CommonModalTempData;
import com.ak.services.CommonService;
import com.ak.utils.StringEncoderUtils;
import com.verify.service.FreezeActivitesService;

/**
 * @author @Ankush
 * @since 07-10-2022
 */

@Component
@Transactional
public class TempDataDaoImpl implements TempDataDao {
	@Autowired
	private SessionFactory sessionFactory;

	@Autowired
	private StringEncoderUtils stringEncoderUtils;

	@Autowired
	private FreezeActivitesService freezeActivitesService;

	@Autowired
	private CommonService commonService;

	@SuppressWarnings("unchecked")
	@Override
	public void createTempData() {

		// get All District
		List<String> districts = commonService.getAllDistricts();

		for (String district : districts) {
			// get all SubDistric by district
			district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;

			List<String> subDistricts = commonService.getAllSubDistrictByDistrict(district);
			for (String subDistrict : subDistricts) {
				subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("("))
						: subDistrict;

				String query = "Select d.fileId,d.totalPage from " + district + " d where d.subDistrict='" + subDistrict
						+ "'";

				List<Object[]> list = sessionFactory.getCurrentSession().createQuery(query).list();

				// totalSum in temp table
				long totalSum = totalSumBySubdistrict(district, subDistrict);

				// select all fileId from temp table for check duplicate
				query = "SELECT t.fileId FROM " + district + "TempData t WHERE  t.subDistrict='" + subDistrict + "'";
				List<String> tempTableFileId = sessionFactory.getCurrentSession().createQuery(query).list();

				// select frieze data date of 03-10-2022
				String totalPagesFreeze1 = freezeActivitesService
						.findFreezeActivitesByDistrictAndSubDistrictAndDate(district, subDistrict, "01-11-2022")
						.getTotalPages();

				long totalPagesFreeze = Long.parseLong(totalPagesFreeze1);

				for (Object[] modal : list) {
					//
					// System.out.println("check for file Id =" + modal[0]);
					if (tempTableFileId.contains(modal[0].toString()))
						continue;

					// add fileId in to list
					tempTableFileId.add(modal[0].toString());
					// check total sum in this district subDistrict
					int totalPage = Integer.parseInt(modal[1].toString());
					/*
					 * if (totalSum > 7500 && totalSum <= totalPagesFreeze) { totalPage += 2; }
					 */

					totalSum += totalPage;
					if (totalPagesFreeze > 7500 && totalPagesFreeze >= totalSum) {
						totalSum += 2;
						// save old data into database
						saveOldDataIntoTempTable(district, subDistrict, modal[0].toString(), totalPage + 2);

					} else {
						// save data into database
						saveDataIntoTempTable(district, subDistrict, modal[0].toString(), totalPage);
					}
				}

			} // end subDistrict loop

		} // end district loop
	}

	// save data with encode
	private void saveOldDataIntoTempTable(String district, String subDistrict, String fileId, int totalPage) {
		// create object
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		BalodTempData balodTempData = new BalodTempData();
		balodTempData.setFileId(fileId);
		balodTempData.setSubDistrict(subDistrict);
		balodTempData.setSecret(stringEncoderUtils.generateKey());
		// encode
		String tempData = stringEncoderUtils.encodeString(String.valueOf(totalPage), balodTempData.getSecret());
		balodTempData.setTempData(tempData);

		// copy data into main class
		try {
			CommonModalTempData entity = (CommonModalTempData) Class
					.forName("com.ak.modals.tempModals." + district + "TempData").getDeclaredConstructor()
					.newInstance();

			BeanUtils.copyProperties(entity, balodTempData);
			// save into database
			sessionFactory.getCurrentSession().save(entity);
		} catch (IllegalAccessException | InvocationTargetException | InstantiationException | ClassNotFoundException
				| IllegalArgumentException | NoSuchMethodException | SecurityException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

	}

	@SuppressWarnings("unchecked")
	@Override
	public long totalSumBySubdistrict(String district, String subDistrict) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = "SELECT t.tempData,t.secret FROM " + district + "TempData t WHERE t.subDistrict='" + subDistrict
				+ "'";

		long sum = 0;
		List<Object[]> list = sessionFactory.getCurrentSession().createQuery(query).list();

		for (Iterator<Object[]> iterator = list.iterator(); iterator.hasNext();) {

			Object[] next = iterator.next();

			String decodeString = next[0].toString();
			if (next[1] != null) {
				decodeString = stringEncoderUtils.decodeString(next[0].toString(), (SecretKey) next[1]);
			}
			try {
				sum += Long.parseLong(decodeString);
			} catch (NumberFormatException exception) {
				exception.printStackTrace();
			}
		}
		return sum;
	}

	// save data without encode
	private void saveDataIntoTempTable(String district, String subDistrict, String fileId, int totalPage) {
		// create object
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		BalodTempData balodTempData = new BalodTempData();
		balodTempData.setFileId(fileId);
		balodTempData.setSubDistrict(subDistrict);
		balodTempData.setTempData(String.valueOf(totalPage));

		// secret is null
		balodTempData.setSecret(null);
		// copy data into main class
		try {
			CommonModalTempData entity = (CommonModalTempData) Class
					.forName("com.ak.modals.tempModals." + district + "TempData").getDeclaredConstructor()
					.newInstance();

			BeanUtils.copyProperties(entity, balodTempData);
			// save into database
			sessionFactory.getCurrentSession().save(entity);
		} catch (IllegalAccessException | InvocationTargetException | InstantiationException | ClassNotFoundException
				| IllegalArgumentException | NoSuchMethodException | SecurityException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

	}

	@Override
	public void generateTempReport(HttpServletResponse response) {

		/// create excel template
		XSSFWorkbook workBook = new XSSFWorkbook();
		XSSFSheet sheet = workBook.createSheet("Records");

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

		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(1);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);

		titleCell.setCellValue("Software generated  report of Temp Data");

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
		cell.setCellValue("Total Pages");
		cell.setCellStyle(style);

		// get All District
		List<String> districts = commonService.getAllDistricts();

		// sort according district name
		districts.sort(null);

		int row = 2;
		for (String district : districts) {
			// get all SubDistric by district
			district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;

			List<String> subDistricts = commonService.getAllSubDistrictByDistrict(district);
			for (String subDistrict : subDistricts) {
				subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("("))
						: subDistrict;

				// create excel data
				row++;
				XSSFRow rowData = sheet.createRow(row);
				rowData.createCell(0).setCellValue(row - 2);
				rowData.createCell(1).setCellValue(district);
				rowData.createCell(2).setCellValue(subDistrict);

				// total sum
				rowData.createCell(3).setCellValue(totalSumBySubdistrict(district, subDistrict));

			}
		}

		adjustSheetSize(sheet);

		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			workBook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "Attachment; filename=\"TempReportData.xlsx");
			response.setHeader("Pragma", "public");
			response.setHeader("Cache-Control", "max-age=-1");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			workBook.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private XSSFSheet adjustSheetSize(XSSFSheet sheet) {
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
		sheet.autoSizeColumn(53);
		sheet.autoSizeColumn(54);

		return sheet;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void updateDataIntoTempTable(String district, String subDistrict, String fileId, int totalPage) {
	
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = "SELECT t FROM " + district + "TempData t WHERE t.subDistrict='" + subDistrict
				+ "' and t.fileId='" + fileId + "'";

		
		List<CommonModalTempData> dataList = sessionFactory.getCurrentSession().createQuery(query).list();

		if (dataList == null || dataList.isEmpty()) {
			// create a new Object and save into database
			saveDataIntoTempTable(district, subDistrict, fileId, totalPage);
		} else {
			// update Data
			CommonModalTempData commonModalTempData = dataList.get(0);
			SecretKey secret = commonModalTempData.getSecret();
			String tempData = String.valueOf(totalPage);
			if (secret != null) {
				// encode if secret key not null
				tempData = stringEncoderUtils.encodeString(String.valueOf(totalPage), secret);
			}
			// set
			commonModalTempData.setTempData(tempData);
			sessionFactory.getCurrentSession().update(commonModalTempData);
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public long totalSumByDistrict(String district) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;

		String query = "SELECT t.tempData,t.secret FROM " + district + "TempData t";

		long sum = 0;
		List<Object[]> list = sessionFactory.getCurrentSession().createQuery(query).list();

		for (Iterator<Object[]> iterator = list.iterator(); iterator.hasNext();) {

			Object[] next = iterator.next();

			String decodeString = next[0].toString();

			if (next[1] != null)
				decodeString = stringEncoderUtils.decodeString(next[0].toString(), (SecretKey) next[1]);
			try {
				sum += Long.parseLong(decodeString);
			} catch (NumberFormatException exception) {
				exception.printStackTrace();
			}
		}
		return sum;
	}

	@Override
	public void deleteDataFromTemp(String district, String subDistrict, String fileId) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = "Delete From " + district + "TempData where subDistrict='" + subDistrict + "' and fileId='"
				+ fileId + "'";
		sessionFactory.getCurrentSession().createQuery(query).executeUpdate();
	}

	@SuppressWarnings("unchecked")
	@Override
	public String increasePages(String district, String subDistrict, Integer pages) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		List<String> list = null;
		int pageLimit = 20;
		while (pageLimit > 0) {
			String query = "Select d.fileId from " + district + " d where d.subDistrict='" + subDistrict
					+ "' and (d.status='A' OR d.status='P') and d.totalPage >" + pageLimit + " order by d.status";
			list = sessionFactory.getCurrentSession().createQuery(query).list();

			if (list.size() >= pages)
				break;
			else
				pageLimit = pageLimit - 2;
		}

		if (pageLimit <= 0)
			return "Invalid Parameter's";

		int increaseTotal = 0;
		try {
			// update pages
			for (int i = 0; i < pages; i++) {

				String fileId = list.get(i);
				String query = "Select d from " + district + "TempData d where d.subDistrict='" + subDistrict
						+ "' and d.fileId='" + fileId + "'";
				List<CommonModalTempData> tempData = sessionFactory.getCurrentSession().createQuery(query).list();
				CommonModalTempData commonModalTempData = tempData.get(0);

				// decodeString
				String decodeString = stringEncoderUtils.decodeString(commonModalTempData.getTempData(),
						commonModalTempData.getSecret());

				Integer totalPages = Integer.parseInt(decodeString) + 1;

				// encodeString
				String encodeString = stringEncoderUtils.encodeString(String.valueOf(totalPages),
						commonModalTempData.getSecret());

				// update in to Database
				commonModalTempData.setTempData(encodeString);
				sessionFactory.getCurrentSession().save(commonModalTempData);
				increaseTotal++;
			}
		} catch (Exception ex) {
		}
		return String.valueOf(increaseTotal);
	}

	@Override
	public String syncTempTable(String district, String subDistrict) {

		if (district == null || subDistrict == null || district.trim().equals("") || subDistrict.trim().equals(""))
			return " District/Sub-District is null/empty , ";

		if (district.equals("*")) {
			// for all district
			List<String> districts = commonService.getAllDistricts();
			String result = "";
			for (String districtName : districts)
				result += syncTempTable(districtName, "*");
			return result;
		} else if (subDistrict==null || subDistrict.equals("*")) {
			// for All Sub_district for District
			List<String> subDistricts = commonService.getAllSubDistrictByDistrict(district);
			String result = "";
			for (String subDistrictName : subDistricts) {
				subDistrictName = subDistrictName.contains("(")
						? subDistrictName.substring(0, subDistrictName.lastIndexOf("("))
						: subDistrictName;
				result += syncTempTable(district, subDistrictName);
			}
			return result;
		} else {
			return doSync(district, subDistrict);
		}
	}

	@SuppressWarnings("unchecked")
	private String doSync(String district, String subDistrict) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		// validate District name and validate Sub-District Name
		String query = "Select count(s.sno) from SubRegistrar s where s.district='" + district
				+ "' and  s.subDistrict='" + subDistrict + "'";
		long countSubRegistrar = (long) sessionFactory.getCurrentSession().createQuery(query).uniqueResult();

		if (countSubRegistrar != 1)
			return " Invalid District/Sub-District , ";

		query = "Select count(d.sno) from " + district + " d where d.subDistrict='" + subDistrict + "'";

		long countInMain = (long) sessionFactory.getCurrentSession().createQuery(query).uniqueResult();

		query = "SELECT count(t.sno) FROM " + district + "TempData t WHERE  t.subDistrict='" + subDistrict + "'";
		long countInTemp = (long) sessionFactory.getCurrentSession().createQuery(query).uniqueResult();

		if (countInMain == countInTemp)
			return " District=" + district + " & Sub-District=" + subDistrict + " => Equal data as Main Table , ";

		query = "Select d.fileId,d.totalPage from " + district + " d where d.subDistrict='" + subDistrict+"'";

		// main table record by sub-district
		List<Object[]> mainRecordList = sessionFactory.getCurrentSession().createQuery(query).list();

		for (Object[] mainRecord : mainRecordList) {

			query = "SELECT t FROM " + district + "TempData t WHERE  t.subDistrict='" + subDistrict + "' and t.fileId='"
					+ mainRecord[0].toString() + "'";

			List<CommonModalTempData> tempTableRecord = sessionFactory.getCurrentSession().createQuery(query).list();

			switch (tempTableRecord.size()) {
			case 0:
				// file not found in temp table

				// create tamp data

				String totalPages = mainRecord[1].toString();
				saveDataIntoTempTable(district, subDistrict, mainRecord[0].toString(), Integer.parseInt(totalPages));
				break;

			case 1:
				// single file found in temp table
				// so no need create or update table
				break;

			default:
				// file find more then one

				// delete data from Temp Table
				for (CommonModalTempData tempData : tempTableRecord) {
					sessionFactory.getCurrentSession().delete(tempData);
				}
				// now create again
				String totalPages1 = mainRecord[1].toString();
				saveDataIntoTempTable(district, subDistrict, mainRecord[0].toString(), Integer.parseInt(totalPages1));
				break;
			}

		}
		return "District=" + district + " & Sub-District=" + subDistrict + " => Data Sync Success , ";
	}
}
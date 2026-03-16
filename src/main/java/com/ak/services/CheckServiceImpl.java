package com.ak.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.CheckDao;
import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;
import com.upload.modals.DataEntry;
import com.verify.service.FreezeActivitesService;

@Service("CheckService")
@Transactional
public class CheckServiceImpl implements CheckService{
	
	@Autowired
	private CheckDao checkDao;
	
	@Autowired
	private FreezeActivitesService freezeActivitesService;

	@Override
	public List<CommonModal> getAllData(String district, String subDistrict) {
		return checkDao.getAllData(district,subDistrict);
	}

	@Override
	public List<CommonModal> getAllDataByYear(String district, String subDistrict, String year) {
		return checkDao.getAllDataByYear(district,subDistrict,year);
	}

	@Override
	public List<Register> getAllRegisterData(String district, String subDistrict) {
		return checkDao.getAllRegisterData(district,subDistrict);
	}

	@Override
	public BigInteger getCountOfVolume(String volumeno, String district, String subDistrict) {
		return checkDao.getCountOfVolume(volumeno,district,subDistrict);
	}

	@Override
	public String getNoofDocumentRegister(String volumeno, String district, String subDistrict) {
		return checkDao.getNoofDocumentRegister(volumeno,district,subDistrict);
	}

	@Override
	public List<String> getVolumeFromMain(String district, String subDistrict) {
		return checkDao.getVolumeFromMain(district,subDistrict);
	}

	@Override
	public List<String> getVolumeFromMainByYear(String district, String subDistrict, String year) {
		return checkDao.getVolumeFromMainByYear(district,subDistrict,year);
	}

	@Override
	public List<DataEntry> getAllDataFromDataEntry(String district, String subDistrict) {	
		return checkDao.getAllDataFromDataEntry(district,subDistrict);
	}

	@Override
	public List<String> getFileLocationUsingFileId(String district, String subDistrict, String fileName1) {
		return checkDao.getFileLocationUsingFileId(district,subDistrict,fileName1);
	}

	@Override
	public List<MissingDocumentNo> getMissingDocuments(String district, String subDistrict, String year) {
	return checkDao.getMissingDocuments(district,subDistrict,year);
		
	}

	@Override
	public List<String> getCompareFileIdInMainTable(List<String> fileId,String district) {
	return checkDao.getCompareFileIdInMainTable(fileId,district);
	}

	@Override
	public int  deleteFileInMissingDocuments(String volumeNo ,String district,String subDistrict,String documentNo) {
		return checkDao.deleteByFileIdInMissingDoucments(volumeNo ,district,subDistrict,documentNo);
		
	}

	@Override
	public List<String> getAllDataByDistrictSubDistrictAndYear(String district, String subDistrict, String year) {
		
		return checkDao.getAllDataByDistrictSubDistrictAndYear(district,subDistrict,year);
	}

	@Override
	public List<VolumeSequenceData> getDataFromVolumeOfSequence(String district, String subDistrict, String year) {
		return checkDao.getDataFromVolumeOfSequence(district,subDistrict,year);
	}

	@Override
	public List<String> getFileIdByVolumeNo(String district, String subDistrict, List<String> volumesList) {
		return checkDao.getFileIdByVolumeNo(district,subDistrict,volumesList);
	}

	@Override
	public List<String> getFileIdFromLotsTable(String district, String subDistrict, List<String> fileIds) {
		return checkDao.getFileIdFromLotsTable(district,subDistrict,fileIds);
		
	}

	@Override
	public Map<String, Integer> getFilesStatusByDistrictSubDistrict(String district, String subDistrict) {
		return checkDao.getFilesStatusByDistrictSubDistrict(district,subDistrict);
	}

	@Override
	public List<String> getFileIdByStatus(String status, String district, String subDistrict) {
		return checkDao.getFileIdByStatus(status,district,subDistrict);
	}

	@Override
	public void deleteDataInVolumeSequence(String snos) {
		checkDao.deleteDataInVolumeSequence(snos);
	}

	@Override
	public List<CommonModelLotsFile> getAllDataLotsFile(String district, String subDistrict,String year) {
		return checkDao.getAllDataLotsFile(district,subDistrict,year);
	}

	@Override
	public int deleteFromLotsFileId(String district, String subDistrict, Set<Integer> duplicates) {
		return checkDao.deleteFromLotsFileId(district,subDistrict,duplicates);
		
	}

	@Override
	public List<CommonModal> getDataByFileIds(String district, String subDistrict, String[] fileids) {

		return checkDao.getDataByFileIds(district,subDistrict,fileids);
	}

	@Override
	public String getLotsYearHelp(String help, String key, String value, String uId) {
		return checkDao.getLotsYearHelp(help,key,value,uId);
	}

	@Override
	public Map<String, String> getLotFileIdsStatus(String district, String subDistrict, String lotsyear) {
		return checkDao.getLotFileIdsStatus(district,subDistrict,lotsyear);
	}

	@Override
	public List<String> getlotsFileIdByStatus(String status, String district, String subDistrict,String lot) {
		return checkDao.getlotsFileIdByStatus(status,district,subDistrict,lot);
	}

	@Override
	public List<VolumeSequenceData> getVolumeOfSequenceData(String district, String subDistrict) {
		return checkDao.getVolumeOfSequenceData(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getBulkApprovedCount() {
		return checkDao.getBulkApprovedCount();
	}

	@Override
	public String getTodayRemainingFiles(String district, String subDistrict) {
		return checkDao.getTodayRemainingFiles(district,subDistrict);
	}

	@Override
	public String getYesterdayApprovedFiles(String district, String subDistrict) {
		return checkDao.getYesterdayApprovedFiles(district,subDistrict);
	}

	@Override
	public String getYesterdayRejectedFiles(String district, String subDistrict) {
		return checkDao.getYesterdayRejectedFiles(district,subDistrict);
	}
	@Override
	public ArrayList<Map<String, String>>  getVolumesByDistrictAndSubDistirct(String district, String subDistrict) {
		
		return checkDao.getVolumesByDistrictAndSubDistirct(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getDeedByDistrictAndSubDistrict(String district, String subDistrict) {
		return checkDao.getDeedByDistrictAndSubDistrict(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getDeedByDistrictAndSubDistrictWithOutLimit(String district,
			String subDistrict) {
		return checkDao.getDeedByDistrictAndSubDistrictWithOutLimit(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getDateOfRegistrationByDistrictAndSubDistrict(String district,
			String subDistrict) {
	return checkDao.getDateOfRegistrationByDistrictAndSubDistrict(district,subDistrict);

	}

	@Override
	public ArrayList<Map<String, String>> getDateOfRegistrationByDistrictAndSubDistrictNoLimit(String district,
			String subDistrict) {
		
		return checkDao.getDateOfRegistrationByDistrictAndSubDistrictNoLimit(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getVerifiedByDistrictAndSubDistrict(String district, String subDistrict) {
		return checkDao.getVerifiedByDistrictAndSubDistrict(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getUploadedDataDistrictAndSubDistrict(String district, String subDistrict) {
		return checkDao.getUploadedDataDistrictAndSubDistrict(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getUploadedDataByDistrictAndSubDistrictNoLimit(String district,
			String subDistrict) {
		
		return checkDao.getUploadedDataByDistrictAndSubDistrictNoLimit(district,subDistrict);
	}

	@Override
	public List<String> getTotalVolumesByYear(String district, String subDistrict, String year) {
		
		return checkDao.getTotalVolumesByYear(district,subDistrict,year);
	}

	@Override
	public ArrayList<Map<String, String>> getAllLotFileIdsStatus(String district, String subDistrict) {
		return checkDao.getAllLotFileIdsStatus(district,subDistrict);
	}

	@Override
	public void deleteDataFormMainLotsTable(VolumeSequenceData data) {
		 checkDao.deleteDataFormMainLotsTable(data);
		
	}

	@Override
	public void deleteMissingVolumeData(VolumeSequenceData data) {
		checkDao.deleteMissingVolumeData(data);
	}

	@Override
	public void deleteMissingDocumentData(VolumeSequenceData data) {
		checkDao.deleteMissingDocumentData(data);
		
	}

	@Override
	public String getApprovedFilesBetweenDates(String district, String subDistrict, String toDate, String fromDate) {
		return checkDao.getApprovedFilesBetweenDates(district,subDistrict,toDate,fromDate);
	}

	@Override
	public String getRejectedFilesBetweenDates(String district, String subDistrict, String toDate, String fromDate) {
		return checkDao.getRejectedFilesBetweenDates(district,subDistrict,toDate,fromDate);
	}

	@Override
	public List<Map<String, String>> getFileCountsBetweenDates(ArrayList<String> allDistricts, String toDate, String fromDate) {
		return checkDao.getFileCountsBetweenDates(allDistricts,toDate,fromDate);
	}

	@Override
	public InputStream ClientWorkReportBetweenDates(ArrayList<Map<String, String>> data) {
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

		titleCell.setCellValue("Software Generated IGRS Work Report");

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
		cell.setCellValue("Approve Files");
		cell.setCellStyle(style);

		cell = rowHead.createCell(4);
		cell.setCellValue("Reject Files");
		cell.setCellStyle(style);


		int count = 3;
		for (Map<String, String> month : data) {

			HSSFRow row_3 = sheet.createRow(count++);
			// sno
			HSSFCell newCell0 = row_3.createCell(0);
			newCell0.setCellValue(count - 3);
			// user-id
			HSSFCell newCell = row_3.createCell(1);
			newCell.setCellValue(month.get("district"));

			// dates
			HSSFCell newCell2 = row_3.createCell(2);
			newCell2.setCellValue(month.get("subDistrict"));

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
	

}

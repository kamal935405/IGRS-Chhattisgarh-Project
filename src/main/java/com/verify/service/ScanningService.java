package com.verify.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ak.modals.Users;

@Service
public interface ScanningService {

	ByteArrayInputStream downloadScanningHeaderTemplate();

	ByteArrayInputStream downloadDailyProgressReport(List<Map<String, String>> dailyProgressData);

	boolean hasCSVFormat(MultipartFile file);

	StringBuffer saveCSVFile(MultipartFile csvFile, HttpServletRequest request);

	List<Map<String, String>> findScanningDataByUserID(String userId);

	List<Map<String, String>> findScanningDataWithMonth(Users userDetails) throws ParseException;

	List<Map<String, String>> getMonthlyWiseAllDistrictData(String firstDate,String secondDate);

	InputStream downloadMonthlyWiseReport(List<Map<String, String>> monthlyWiseData, String monthName);

	List<Map<String, String>> getMonthlyWiseData(String firstDate, String secondDate, ArrayList<String> district,
			ArrayList<String> subDistrict);

	List<Map<String, String>> findScanningDataWithCurrentMonth(Users userDetails);

	

	List<Map<String, String>> findScanningDataWithMonth() throws ParseException;

	InputStream downloadclientWiseTableDataReport(List<Map<String, String>> clientWiseData, String monthName);

	InputStream downloadUserIdWiseDataReport(List<Map<String, String>> useridWiseData, String monthName,String clientName);

	List<Map<String, String>> findScanningDataWithCurrentMonth();

}

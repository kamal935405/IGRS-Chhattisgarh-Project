package com.verify.service;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;

import com.verify.modals.FreezeActivites;

@Service
public interface FreezeActivitesService {

	void saveFreezeActivite(List<FreezeActivites> activites);

	List<FreezeActivites> createFreezeActivites(List<Map<String, String>> activites);

	List<FreezeActivites> findFreezeActiviteByDate(String date);

	List<String> allActivitiesHistoryDates();

	FreezeActivites findFreezeActivitesByDistrictAndSubDistrictAndDate(String district, String subDistrict,
			String date);

	HSSFSheet adjustSheetSize(HSSFSheet sheet);

	Workbook exportAllFreezeActivies();

	void saveFreezeActivite(FreezeActivites f);

	String getDateBefore(String date2,List<String> allDates) throws ParseException;

	List<FreezeActivites> findAll();

	Double sumOfIGRSQC(String date);

	Double sumOfIGRSReject(String date);

	Double sumOfTotalUploadedFile(String date) throws ParseException;
	String getDateBefore(String date2) throws ParseException;
}

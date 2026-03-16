package com.ak.services;

import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.daos.TrackVerificationDao;

@Component
public class TrackVerificationServiceImpl implements TrackVerificationService{
	
	@Autowired
	private TrackVerificationDao trackVerificationDao;

	@Override
	public ArrayList<Map<String, String>> getTotalVerificationDataByDistrict(String uId, HttpServletRequest request) {
		return trackVerificationDao.getTotalVerificationDataByDistrict(uId,request);
		
	}
	
	@Override
	public ArrayList<Map<String, String>> getTotalSubDistrictWiseVerificationData(String district) {
		return trackVerificationDao.getTotalSubDistrictWiseVerificationData(district);
	}

	

	

}

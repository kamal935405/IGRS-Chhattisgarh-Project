package com.ak.services;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

@Service
public interface DailyProgressReportService {

	ArrayList<Map<String, String>>[] getDailyProgressReportData(String uId, HttpServletRequest request);

	InputStream downloadDailyProgressReport(ArrayList<Map<String, String>> dailyData,ArrayList<Map<String, String>> totalDailyData);

}

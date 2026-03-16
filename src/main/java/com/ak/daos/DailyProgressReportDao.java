package com.ak.daos;

import java.util.ArrayList;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

public interface DailyProgressReportDao {

	ArrayList<Map<String, String>>[] getDailyProgressReportData(String uId, HttpServletRequest request);

}

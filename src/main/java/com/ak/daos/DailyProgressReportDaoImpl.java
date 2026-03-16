package com.ak.daos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.services.CheckService;
import com.ak.services.CommonService;
import com.ak.services.TempDataService;

@Repository("DailyProgressReportDao")
@Transactional
public class DailyProgressReportDaoImpl implements DailyProgressReportDao {
	
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private TempDataService tempDataService;
	
	@Autowired
	private CommonDaoImpl commonDaoImpl;
	
	@Autowired
	private CheckService checkService;
	

	@Override
    public ArrayList<Map<String, String>>[] getDailyProgressReportData(String uId, HttpServletRequest request) {

        ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
        ArrayList<Map<String, String>> totalData = new ArrayList<Map<String, String>>();
        ArrayList<String> subDistricts = null;
        List<String> districts = commonService.getAllDistricts(); 

		
		/*
		 * List<String> districts = new ArrayList<String>();
		 * districts.add("BalodaBazar");
		 */
		 
		 
		int totalFileCount = 0;
		int totalApprovedCount = 0;
		int totalPendingCount = 0;
		int totalRejectedCount = 0;
		int totalYesterdayApprovedFiles = 0;
		int totalYesterdayRejectedFiles = 0;
		int totalPagesCount=0;
		Double totalApprovePercentage;
		Double totalRejectPercentage;
      
      
        for (String district : districts) {

            subDistricts = commonService.getAllSubDistrictByUserId(uId, district);
            for (int i = 0; i < subDistricts.size(); i++) {
                Map<String, String> mapData = new HashMap<String, String>();
                

                List<Object[]> countAllTypeStatusOfSubDistrict = commonDaoImpl
                        .getCountAllTypeStatusOfSubDistrict(subDistricts.get(i), district);

                for (Object[] ob : countAllTypeStatusOfSubDistrict) {

                    String fileCount = ob[0].toString();
                    String approvedCount = ob[0].toString().equals("0") ? "0" : ob[1].toString();
                    String pendingCount = ob[0].toString().equals("0") ? "0" : ob[2].toString();
                    String rejectedCount = ob[0].toString().equals("0") ? "0" : ob[3].toString();
                    
                    
                    totalFileCount=totalFileCount+Integer.parseInt(fileCount);
                    totalApprovedCount=totalApprovedCount+Integer.parseInt(approvedCount);
                    totalPendingCount=totalPendingCount+Integer.parseInt(pendingCount);
                    totalRejectedCount=totalRejectedCount+Integer.parseInt(rejectedCount);
                    
                    mapData.put("districtName", district);
                    mapData.put("subDistrictName", subDistricts.get(i));

                    // putting subDistrict size
                    mapData.put("subDistrictCount", String.valueOf(subDistricts.size()));
                    
                    // previous day approve count
                    String yesterdayApprovedFiles = checkService.getYesterdayApprovedFiles(district, subDistricts.get(i));
                    mapData.put("yesterdayApprovedFiles",yesterdayApprovedFiles);
                    totalYesterdayApprovedFiles=totalYesterdayApprovedFiles+Integer.parseInt(yesterdayApprovedFiles);       
                    
                    
                    // Previous day reject count
                    String yesterdayRejectedFiles = checkService.getYesterdayRejectedFiles(district, subDistricts.get(i));
                    mapData.put("yesterdayRejectedFiles",yesterdayRejectedFiles);
                    totalYesterdayRejectedFiles=totalYesterdayRejectedFiles+Integer.parseInt(yesterdayRejectedFiles);        

                        // total pending file count
                        mapData.put("pendingCount", pendingCount);

                        // Approved by igrs department
                        mapData.put("approvedCount", approvedCount);

                    // Approved Percentage by IGRS
                    Double igrsApprove = (Double.parseDouble(approvedCount) * 100) / Double.parseDouble(fileCount);
                    igrsApprove = igrsApprove.isNaN() || igrsApprove.isInfinite() ? Double.valueOf("0") : igrsApprove;
                    String igrsA = String.format("%.2f", igrsApprove);
                    mapData.put("approvedPercentageByIgrs", igrsA + "%");

                        // Reject By IGRS Department
                        mapData.put("rejectedCount", rejectedCount);

                        // reject Percentage by IGRS
                        Double igrsReject = (Double.parseDouble(rejectedCount) * 100) / Double.parseDouble(fileCount);
                        igrsReject = igrsReject.isNaN() || igrsReject.isInfinite() ? Double.valueOf("0") : igrsReject;
                        String igrsR = String.format("%.2f", igrsReject);
                        mapData.put("rejectPercentageByIgrs", igrsR + "%");

                        // Total uploaded data entry over portal
                        mapData.put("fileCount", fileCount);

                        // total pages district and subDistrict wise
                        // total pages
                        BigDecimal total = BigDecimal.ZERO;

                    // total page count
                    long totalSumBySubdistrict = this.tempDataService.totalSumBySubdistrict(district,
                            subDistricts.get(i));
                    total = BigDecimal.valueOf(totalSumBySubdistrict);
                    totalPagesCount=totalPagesCount+total.intValue();
                    
                    mapData.put("totalPageCount", total.toString());

                    data.add(mapData);
                }
            }

        }
       
        Map<String, String> mapData = new HashMap<String, String>();
        mapData.put("totalFileCount", Integer.toString(totalFileCount));
        mapData.put("totalApprovedCount", Integer.toString(totalApprovedCount));
        mapData.put("totalPendingCount", Integer.toString(totalPendingCount));
        mapData.put("totalRejectedCount", Integer.toString(totalRejectedCount));
        mapData.put("totalYesterdayApprovedFiles", Integer.toString(totalYesterdayApprovedFiles));
        mapData.put("totalYesterdayRejectedFiles", Integer.toString(totalYesterdayRejectedFiles));
        mapData.put("totalPagesCount", Integer.toString(totalPagesCount));
        
     // Total Approved Percentage by IGRS
        totalApprovePercentage = (Double.parseDouble(Integer.toString(totalApprovedCount)) * 100) / Double.parseDouble(Integer.toString(totalFileCount));
        totalApprovePercentage = totalApprovePercentage.isNaN() || totalApprovePercentage.isInfinite() ? Double.valueOf("0") : totalApprovePercentage;
        String igrsA = String.format("%.2f", totalApprovePercentage);
        mapData.put("totalApprovePercentage", igrsA + "%");
        
        
     // Total reject Percentage by IGRS
        totalRejectPercentage = (Double.parseDouble(Integer.toString(totalRejectedCount)) * 100) / Double.parseDouble(Integer.toString(totalFileCount));
        totalRejectPercentage = totalRejectPercentage.isNaN() || totalRejectPercentage.isInfinite() ? Double.valueOf("0") : totalRejectPercentage;
        String igrsR = String.format("%.2f", totalRejectPercentage);
        mapData.put("totalRejectPercentage", igrsR + "%");
      
    //adding data     
        totalData.add(mapData);
        
        
        @SuppressWarnings("unchecked")
		ArrayList<Map<String, String>>[] result = new ArrayList[2];
        result[0]=data;
        result[1]=totalData;
       
        return result;
    }

}


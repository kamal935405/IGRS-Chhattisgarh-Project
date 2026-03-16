package com.ak.daos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.services.CheckService;
import com.ak.services.CommonService;
import com.ak.services.TempDataService;

@Component
@Transactional
public class TrackVerificationDaoImpl implements TrackVerificationDao {

	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Autowired
	private CommonService commonService;

	@Autowired
	private TempDataService tempDataService;

	@Autowired
	private CommonDaoImpl commonDaoImpl;

	@Autowired
	private CheckService checkService;

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<Map<String, String>> getTotalVerificationDataByDistrict(String uId, HttpServletRequest request) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();

		
		  List<String> districts = (List<String>)
		  request.getSession(false).getAttribute("allDistricts");
		 

		for (String district : districts) {

			Map<String, String> mapData = new HashMap<String, String>();

			List<Object[]> countAllTypeStatusOfSubDistrict = this.getCountAllTypeStatusDistrict(district);

			for (Object[] ob : countAllTypeStatusOfSubDistrict) {

				String fileCount = ob[0].toString();
				String approvedCount = ob[0].toString().equals("0") ? "0" : ob[1].toString();
				String pendingCount = ob[0].toString().equals("0") ? "0" : ob[2].toString();
				String rejectedCount = ob[0].toString().equals("0") ? "0" : ob[3].toString();

				
				
				int sum=Integer.parseInt(approvedCount)+Integer.parseInt(rejectedCount);
				String totalVerifyCount = Integer.toString(sum);
						
				mapData.put("districtName", district);

				// previous day approve count
				String yesterdayApprovedFiles = this.getYesterdayApprovedFiles(district);
				mapData.put("yesterdayApprovedFiles", yesterdayApprovedFiles);

				// Previous day reject count
				String yesterdayRejectedFiles = this.getYesterdayRejectedFiles(district);
				mapData.put("yesterdayRejectedFiles", yesterdayRejectedFiles);

				// total pending file count
				mapData.put("pendingCount", pendingCount);

				// Approved by igrs department
				mapData.put("approvedCount", totalVerifyCount);

				// Approved Percentage by IGRS
				Double igrsApprove = (Double.parseDouble(totalVerifyCount) * 100) / Double.parseDouble(fileCount);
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

				data.add(mapData);
			}

		}
		return data;

	}

	private List<Object[]> getCountAllTypeStatusDistrict(String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		String q = "select count(sno),sum(if(status='A',1,0)),sum(if(status='P',1,0)),sum(if(status='R',1,0)) from "
				+ district ;
		@SuppressWarnings("unchecked")
		List<Object[]> qsd = sessionFactory.getCurrentSession().createSQLQuery(q).list();

		return qsd;
	}

	private String getYesterdayRejectedFiles(String district) {
		LocalDate today = LocalDate.now();
		String yesterdayDate = (today.minusDays(1)).format(DateTimeFormatter.ISO_DATE);
		String yesterday = yesterdayDate.split("-")[2] + "-" + yesterdayDate.split("-")[1] + "-"
				+ yesterdayDate.split("-")[0];

		String query = "Select count(*) from rejectfiles where  verifiedDate='" + yesterday
				+ "' and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')";
		Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();

		return singleResult.toString();
	}

	private String getYesterdayApprovedFiles(String district) {
		// In string format
		LocalDate today = LocalDate.now();
		String yesterdayDate = (today.minusDays(1)).format(DateTimeFormatter.ISO_DATE);
		String yesterday = yesterdayDate.split("-")[2] + "-" + yesterdayDate.split("-")[1] + "-"
				+ yesterdayDate.split("-")[0];

		String query = "Select count(*) from " + district + " where status='A' and verifiedDate='" + yesterday
				+ "' and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%' or verifiedBy like'%LotsApproved%')";

		Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();

		return singleResult.toString();
	}

	@Override
	public ArrayList<Map<String, String>> getTotalSubDistrictWiseVerificationData(String district) {
		
		 ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		 ArrayList<String> subDistricts = commonService.getAllSubDistrictByDistrict(district);
		 
		 for (int i = 0; i < subDistricts.size(); i++) {
			 Map<String, String> mapData = new HashMap<String, String>();
			 
			 List<Object[]> countAllTypeStatusOfSubDistrict = commonDaoImpl
                     .getCountAllTypeStatusOfSubDistrict(subDistricts.get(i), district);
			 
			 for (Object[] ob : countAllTypeStatusOfSubDistrict) {

                 String fileCount = ob[0].toString();
                 String approvedCount = ob[0].toString().equals("0") ? "0" : ob[1].toString();
                 String pendingCount = ob[0].toString().equals("0") ? "0" : ob[2].toString();
                 String rejectedCount = ob[0].toString().equals("0") ? "0" : ob[3].toString();

                 
                 
                 int sum=Integer.parseInt(approvedCount)+Integer.parseInt(rejectedCount);
 				 String totalVerifyCount = Integer.toString(sum);
 						
 				mapData.put("districtName", district);
                 
                 mapData.put("subDistrictName", subDistricts.get(i));

                
                 // previous day approve count
                 String yesterdayApprovedFiles = checkService.getYesterdayApprovedFiles(district, subDistricts.get(i));
                 mapData.put("yesterdayApprovedFiles",yesterdayApprovedFiles);
                 
                 
                 
                 // Previous day reject count
                 String yesterdayRejectedFiles = checkService.getYesterdayRejectedFiles(district, subDistricts.get(i));
                 mapData.put("yesterdayRejectedFiles",yesterdayRejectedFiles);
                

                     // total pending file count
                     mapData.put("pendingCount", pendingCount);

                     // Approved by igrs department
                     mapData.put("approvedCount", totalVerifyCount);

                 // Approved Percentage by IGRS
                 Double igrsApprove = (Double.parseDouble(totalVerifyCount) * 100) / Double.parseDouble(fileCount);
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

                     

                 data.add(mapData);
             }
		 }
		
		return data;
	}

}

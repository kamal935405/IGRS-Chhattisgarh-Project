package com.ak.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.modals.CommonModal;
import com.ak.modals.VolumeSequenceData;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.repository.MasterAndPercentagerFileRepo;

@Service("masterService")
@Transactional
public class MasterAndLotsPercentageServiceImpl implements MasterAndLotsPercentageService {

	@Autowired
	CommonService commonService;

	@Autowired
	MasterAndPercentagerFileRepo masterAndPercentagerFileRepo;

	@Autowired
	SessionFactory sessionFactory;

	@Override
	public String RefreshMasterAndLotsPercenTageDataTable() {

		ArrayList<String> allDistricts = commonService.getAllDistricts();

		for (String distrct : allDistricts) {

			ArrayList<String> subDistrictByDistrictAndUserId = commonService.getAllSubDistrictByDistrict(distrct);
			for (String subDistrict : subDistrictByDistrictAndUserId) {

				String getDataFromVolumeSequence = "Select u from VolumeSequenceData u where u.district='" + distrct
						+ "' and u.subDistrict='" + subDistrict + "'";

				List<VolumeSequenceData> volumeSequence = sessionFactory.getCurrentSession()
						.createQuery(getDataFromVolumeSequence).list();

				if (volumeSequence.size() == 0) {
					saveOrupdateIfVolumeIsNotPresent(distrct, subDistrict);

				} else {
					for (VolumeSequenceData volumData : volumeSequence) {
						saveOrupdateIfVolumeIsPresent(volumData, distrct, subDistrict);
					}
				}

			}

		}
		return null;
	}

	private MasterAndPercentagerAccessBean saveOrupdateIfVolumeIsPresent(VolumeSequenceData volumData, String distrct,
			String subDistrict) {

		String from = volumData.getFromYear();
		String to = volumData.getToYear();

		String getDataBasedOnFromYearAndToYear = "Select u from " + distrct.trim() + " u where u.district='"
				+ distrct.trim() + "' and u.subDistrict='" + subDistrict.trim()
				+ "'  and   str_to_date(u.dateOfRegistration,'%d-%m-%Y') between '" + to + "-04-01'  and '" + from
				+ "-03-31'";

		List<CommonModal> commanModalList = sessionFactory.getCurrentSession()
				.createQuery(getDataBasedOnFromYearAndToYear).list();

		// Status A
		long countA = commanModalList.stream()
				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("A")).count();

		// Status P
		long countP = commanModalList.stream()
				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("P")).count();

		// Status Np
		long countNP = commanModalList.stream()
				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("NP")).count();

		// Status R
		long countR = commanModalList.stream()
				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("R")).count();

		// Status NR
		long countNR = commanModalList.stream()
				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("NR")).count();

		// Status PdfCount
		long pdfCount = commanModalList.stream().filter(e -> e.getLocation() != null && !e.getLocation().isEmpty())
				.count();

		// Total Files
		long totalFiles = Long.valueOf(commanModalList.size());
		// PercentageIGRS

		BigDecimal bigDecimalTotalFiles = getBigDecimalByLong(totalFiles);
		BigDecimal bigDecimalCountA = getBigDecimalByLong(countA);
		BigDecimal bigDecimalCountR = getBigDecimalByLong(countR);
		BigDecimal bigDecimalCountNP = getBigDecimalByLong(countNP);
		BigDecimal bigDecimalCountP = getBigDecimalByLong(countP);
		BigDecimal bigDecimalCountNR = getBigDecimalByLong(countNR);
		BigDecimal mPercentage = new BigDecimal(100.0);

		// IGRS_APRROVE_Percentage
		BigDecimal Igrs_Aprove_Percentage = new BigDecimal(0);
		if (bigDecimalCountA.compareTo(BigDecimal.ZERO) != 0) {
			Igrs_Aprove_Percentage =bigDecimalTotalFiles.divide(bigDecimalCountA.multiply(mPercentage), 2,
					RoundingMode.HALF_UP);
		}

		BigDecimal Igrs_Reject_Percentage = new BigDecimal(0);
		if (bigDecimalCountR.compareTo(BigDecimal.ZERO) != 0) {
			// IGRS_REJECT_Percentage
			Igrs_Reject_Percentage =bigDecimalTotalFiles .divide(bigDecimalCountR.multiply(mPercentage), 2,
					RoundingMode.HALF_UP);
		}

		BigDecimal Neel_Approve_Percentage = new BigDecimal(0);
		if (bigDecimalCountA.compareTo(BigDecimal.ZERO) != 0) {
			// IGRS_REJECT_Percentage
			BigDecimal CountAP = bigDecimalCountA.add(bigDecimalCountP);
			Neel_Approve_Percentage =bigDecimalTotalFiles  .divide(CountAP.multiply(mPercentage), 2,
					RoundingMode.HALF_UP);

		}
		BigDecimal Neel_Reject_Percentage = new BigDecimal(0);
		if (bigDecimalCountP.compareTo(BigDecimal.ZERO) != 0) {
			// IGRS_REJECT_Percentage
			Neel_Reject_Percentage =bigDecimalTotalFiles.divide(bigDecimalCountP.multiply(mPercentage), 2,
					RoundingMode.HALF_UP);
		}

		// year
		String year = to + "-" + from;

		// TotalVolumes
		String totlVolume = String
				.valueOf(Integer.parseInt(volumData.getToVolume()) - Integer.parseInt(volumData.getFromVolume()));

		MasterAndPercentagerAccessBean masterBean = new MasterAndPercentagerAccessBean();
		masterBean.setACount(bigDecimalCountA.toString());
		masterBean.setRCount(bigDecimalCountR.toString());
		masterBean.setPCount(bigDecimalCountP.toString());
		masterBean.setNPCount(bigDecimalCountNP.toString());
		masterBean.setNRCount(bigDecimalCountNR.toString());
		masterBean.setPercentageIgrs(Igrs_Aprove_Percentage.toString());
		masterBean.setPercentageNeel(Neel_Approve_Percentage.toString());
		masterBean.setPercentageIgrsReject(Igrs_Reject_Percentage.toString());
		masterBean.setPercentageNeelReject(Neel_Reject_Percentage.toString());
		masterBean.setTotalFiles(String.valueOf(totalFiles));
		masterBean.setTotalVolume(totlVolume);
		masterBean.setYear(year);
		masterBean.setDistrict(distrct);
		masterBean.setSubDistrict(subDistrict);
		masterBean.setPdfCount(String.valueOf(pdfCount));

		//MasterAndPercentagerAccessBean masterObject = daoImp.findByDistrictAndSubDistrictAndYear(distrct,subDistrict,year);
		masterAndPercentagerFileRepo.save(masterBean);
	   return masterBean;

	}
	
	
	
	
	private MasterAndPercentagerAccessBean saveOrupdateIfVolumeIsNotPresent(String distrct,	String subDistrict) {

		

		String getDataByDistrictAndSubDistrict = "Select u.dateOfRegistration from " + distrct.trim() + " u where u.district='"
				+ distrct.trim() + "' and u.subDistrict='" + subDistrict.trim()+"'";

		List<CommonModal> getYearList = sessionFactory.getCurrentSession()
				.createQuery(getDataByDistrictAndSubDistrict).list();

		
		List<String> yearList = getYearList.stream().filter(p-> p.getDateOfRegistration() != null && !p.getDateOfRegistration().trim().equals("")).map(e->e.getDateOfRegistration().split("-")[2]+"-"+(Integer.valueOf(e.getDateOfRegistration().split("-")[2])-1) ).distinct().collect(Collectors.toList());	

		
		for(String yearSplit :yearList) {
			
			String from =yearSplit.split("-")[0];
			String to =yearSplit.split("-")[1];
			
			String getMaxMinVolume="Select max(u.volumeNo),min(volumeNo) from " + distrct.trim() + " u where u.district='"
					+ distrct.trim() + "' and u.subDistrict='" + subDistrict.trim()+"' and  str_to_date(u.dateOfRegistration,'%d-%m-%Y') between '"+to+ "-04-01'  and '" + from+"-03-31'";
			
	
			
			  String getDataBasedOnFromYearAndToYear = "Select u from " + distrct.trim() +
			  " u where u.district='" + distrct.trim() + "' and u.subDistrict='" +
			  subDistrict.trim() +
			  "'  and   str_to_date(u.dateOfRegistration,'%d-%m-%Y') between '" + to +
			  "-04-01'  and '" + from + "-03-31'";
			 
		
			  List<CommonModal> commanModalList = sessionFactory.getCurrentSession().createQuery(getDataBasedOnFromYearAndToYear).list();
			  
			
			
         List<Object[]> maxAndminVolume=  sessionFactory.getCurrentSession().createQuery(getMaxMinVolume).list();
			
			
		
     	// Status A
 		long countA = commanModalList.stream()
 				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("A")).count();

 		// Status P
 		long countP = commanModalList.stream()
 				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("P")).count();

 		// Status Np
 		long countNP = commanModalList.stream()
 				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("NP")).count();

 		// Status R
 		long countR = commanModalList.stream()
 				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("R")).count();

 		// Status NR
 		long countNR = commanModalList.stream()
 				.filter(e -> e.getStatus() != null && e.getStatus().trim().equalsIgnoreCase("NR")).count();

 		// Status PdfCount
 		long pdfCount = commanModalList.stream().filter(e -> e.getLocation() != null && !e.getLocation().isEmpty())
 				.count();

 		// Total Files
 		long totalFiles = Long.valueOf(commanModalList.size());
 		// PercentageIGRS

 		BigDecimal bigDecimalTotalFiles = getBigDecimalByLong(totalFiles);
 		BigDecimal bigDecimalCountA = getBigDecimalByLong(countA);
 		BigDecimal bigDecimalCountR = getBigDecimalByLong(countR);
 		BigDecimal bigDecimalCountNP = getBigDecimalByLong(countNP);
 		BigDecimal bigDecimalCountP = getBigDecimalByLong(countP);
 		BigDecimal bigDecimalCountNR = getBigDecimalByLong(countNR);
 		BigDecimal mPercentage = new BigDecimal(100.0);

 		// IGRS_APRROVE_Percentage
 		BigDecimal Igrs_Aprove_Percentage = new BigDecimal(0);
 		if (bigDecimalCountA.compareTo(BigDecimal.ZERO) != 0) {
 			Igrs_Aprove_Percentage =bigDecimalTotalFiles.divide(bigDecimalCountA.multiply(mPercentage), 2,
 					RoundingMode.HALF_UP);
 		}

 		BigDecimal Igrs_Reject_Percentage = new BigDecimal(0);
 		if (bigDecimalCountR.compareTo(BigDecimal.ZERO) != 0) {
 			// IGRS_REJECT_Percentage
 			Igrs_Reject_Percentage =bigDecimalTotalFiles .divide(bigDecimalCountR.multiply(mPercentage), 2,
 					RoundingMode.HALF_UP);
 		}

 		BigDecimal Neel_Approve_Percentage = new BigDecimal(0);
 		if (bigDecimalCountA.compareTo(BigDecimal.ZERO) != 0) {
 			// IGRS_REJECT_Percentage
 			BigDecimal CountAP = bigDecimalCountA.add(bigDecimalCountP);
 			Neel_Approve_Percentage =bigDecimalTotalFiles  .divide(CountAP.multiply(mPercentage), 2,
 					RoundingMode.HALF_UP);

 		}
 		BigDecimal Neel_Reject_Percentage = new BigDecimal(0);
 		if (bigDecimalCountP.compareTo(BigDecimal.ZERO) != 0) {
 			// IGRS_REJECT_Percentage
 			Neel_Reject_Percentage =bigDecimalTotalFiles.divide(bigDecimalCountP.multiply(mPercentage), 2,
 					RoundingMode.HALF_UP);
 		}

 		// year
 		String year = to + "-" + from;

 		// TotalVolumes
 		String totlVolume = String
 				.valueOf(Integer.parseInt(String.valueOf(maxAndminVolume.get(0)[0])) - Integer.parseInt(String.valueOf(maxAndminVolume.get(0)[0])));

 		MasterAndPercentagerAccessBean masterBean = new MasterAndPercentagerAccessBean();
 		masterBean.setACount(bigDecimalCountA.toString());
 		masterBean.setRCount(bigDecimalCountR.toString());
 		masterBean.setPCount(bigDecimalCountP.toString());
 		masterBean.setNPCount(bigDecimalCountNP.toString());
 		masterBean.setNRCount(bigDecimalCountNR.toString());
 		masterBean.setPercentageIgrs(Igrs_Aprove_Percentage.toString());
 		masterBean.setPercentageNeel(Neel_Approve_Percentage.toString());
 		masterBean.setPercentageIgrsReject(Igrs_Reject_Percentage.toString());
 		masterBean.setPercentageNeelReject(Neel_Reject_Percentage.toString());
 		masterBean.setTotalFiles(String.valueOf(totalFiles));
 		masterBean.setTotalVolume(totlVolume);
 		masterBean.setYear(year);
 		masterBean.setDistrict(distrct);
 		masterBean.setSubDistrict(subDistrict);
 		masterBean.setPdfCount(String.valueOf(pdfCount));

 		masterAndPercentagerFileRepo.save(masterBean);
	   return masterBean;
		}
		return null;

	}

	

	private BigDecimal getBigDecimalByLong(long longValue) {
		BigDecimal bigDecimal = new BigDecimal(Double.valueOf(String.valueOf(longValue)));
		return bigDecimal;

	}

}

package com.ak.daos;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ak.services.CommonService;
import com.ak.services.SoftDistrictSubDistrictService;
import com.ak.services.UserService;

@Repository("SoftDistrictSubDistrictDao")
@SuppressWarnings("rawtypes")
@Transactional
public class SoftDistrictSubDistrictDaoImpl implements SoftDistrictSubDistrictDao {
	@Autowired
	private SessionFactory sessionFactory;


	@Autowired
	UserService userService;
	@Autowired
	CommonService commonService;

	@Autowired
	SoftDistrictSubDistrictService softDistrictSubDistrictService;

	@Override
	public ArrayList<String> getAllVolumeFromSubDistrict(String district, String subDistrict, String type, int pageNo,
			String count11) {
		ArrayList<String> records = new ArrayList<String>();
		List list1 = null;
	
		String q1 = "select distinct VolumeNo  from  " + district + "  where district='" + district
				+ "' and subdistrict='" + subDistrict + "' ORDER BY VolumeNo ASC";
		if (type.equals("tableData")) {
			list1 = sessionFactory.getCurrentSession().createSQLQuery(q1).setMaxResults(200).list();
		}
		if (type.equals("reportData")) {
			list1 = sessionFactory.getCurrentSession().createSQLQuery(q1).list();
		}
		for (Iterator it = list1.iterator(); it.hasNext();) {
			records.add((String) it.next());
		}

		Collections.sort(records);
		return records;
	}

	@Override
	public ArrayList<Map<String, String>> getAllDataStatusDistrictwise(String officeLevel, String userType,
			String uId) {
		double percentage = 0.0;
		double percentageIGRS = 0.0;
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> districts = null;
		if (officeLevel.equals("Headquarters / Head Office")) {
			districts = commonService.getAllDistricts();
		} else
			districts = commonService.getAllDistricts(uId);

		if (officeLevel.equals("Headquarters / Head Office") || officeLevel.equals("District Registrar Office")) {
			for (int i = 0; i < districts.size(); i++) {

				Map<String, String> mapData = new HashMap<String, String>();

				BigInteger csvUploadDistrictwise = softDistrictSubDistrictService
						.getTotalCsvUploadedDistrictwise(districts.get(i));
				BigInteger pdfUploadDistrictwise = softDistrictSubDistrictService
						.getTotalFileUploadedDistrictwise(districts.get(i));
				BigInteger QcNeelDistrictwise = softDistrictSubDistrictService
						.getTotalFileQcNeelDistrictwise(districts.get(i));
				BigInteger QcIgrsDistrictwise = softDistrictSubDistrictService
						.getTotalFileQcIgrsDistrictwise(districts.get(i));
				int k = 0;

				if (pdfUploadDistrictwise == null) {
					pdfUploadDistrictwise = BigInteger.valueOf(k);

				}
				if (QcNeelDistrictwise == null) {
					QcNeelDistrictwise = BigInteger.valueOf(k);
					;
				}
				if (QcIgrsDistrictwise == null) {
					QcIgrsDistrictwise = BigInteger.valueOf(k);
					;

				}

				percentage = (QcNeelDistrictwise.doubleValue() * 100) / pdfUploadDistrictwise.doubleValue();
				if (String.valueOf(percentage).equals("NaN")) {
					percentage = 0.0;

				}	
				percentage=round(percentage,2);

				// update by ankush
				percentageIGRS = (QcIgrsDistrictwise.doubleValue() * 100) / pdfUploadDistrictwise.doubleValue();
				if (String.valueOf(percentageIGRS).equals("NaN")) {
					percentageIGRS = 0.0;

				}
				percentageIGRS=round(percentageIGRS,2);

				mapData.put("sNo", String.valueOf(i + 1));
				mapData.put("districtName", districts.get(i));
				mapData.put("pdfReceivedDistrictwise", csvUploadDistrictwise.toString());
				mapData.put("dataEntry", csvUploadDistrictwise.toString());
				mapData.put("pdfScanDistrictwise", csvUploadDistrictwise.toString());
				mapData.put("qcCheck", csvUploadDistrictwise.toString());
				mapData.put("bDataEntry", csvUploadDistrictwise.toString());
				mapData.put("pdfUploadDistrictwise", pdfUploadDistrictwise.toString());
				mapData.put("QcNeelDistrictwise", QcNeelDistrictwise.toString());
				mapData.put("QcIgrsDistrictwise", QcIgrsDistrictwise.toString());
				mapData.put("percDistrictwise", String.valueOf(percentage));
				mapData.put("percDistrictwiseIGRS", String.valueOf(percentageIGRS));

				data.add(mapData);

			}
		} else {
			for (int i = 0; i < districts.size(); i++) {

				Map<String, String> mapData = new HashMap<String, String>();

				BigInteger csvUploadDistrictwise = getTotalCsvUploadedDistrictwiseForDeputy(districts.get(i), uId);
				BigInteger pdfUploadDistrictwise = getTotalFileUploadedDistrictwiseForDeputy(districts.get(i), uId);
				BigInteger QcNeelDistrictwise = getTotalFileQcNeelDistrictwiseForDeputy(districts.get(i), uId);
				BigInteger QcIgrsDistrictwise = getTotalFileQcIgrsDistrictwiseForDeputy(districts.get(i), uId);
				int k = 0;

				if (pdfUploadDistrictwise == null) {
					pdfUploadDistrictwise = BigInteger.valueOf(k);

				}
				if (QcNeelDistrictwise == null) {
					QcNeelDistrictwise = BigInteger.valueOf(k);
					;
				}
				if (QcIgrsDistrictwise == null) {
					QcIgrsDistrictwise = BigInteger.valueOf(k);
					;

				}

				percentage = (QcIgrsDistrictwise.doubleValue() * 100) / QcNeelDistrictwise.doubleValue();
				if (String.valueOf(percentage).equals("NaN")) {
					percentage = 0.0;

				}
				percentage=round(percentage,2);

				mapData.put("sNo", String.valueOf(i + 1));
				mapData.put("districtName", districts.get(i));
				mapData.put("pdfReceivedDistrictwise", csvUploadDistrictwise.toString());
				mapData.put("dataEntry", csvUploadDistrictwise.toString());
				mapData.put("pdfScanDistrictwise", csvUploadDistrictwise.toString());
				mapData.put("qcCheck", csvUploadDistrictwise.toString());
				mapData.put("bDataEntry", csvUploadDistrictwise.toString());
				mapData.put("pdfUploadDistrictwise", pdfUploadDistrictwise.toString());
				mapData.put("QcNeelDistrictwise", QcNeelDistrictwise.toString());
				mapData.put("QcIgrsDistrictwise", QcIgrsDistrictwise.toString());
				mapData.put("percDistrictwise", String.valueOf(percentage));

				data.add(mapData);

			}
		}

		return data;

	}

	@Override
	public ArrayList<Map<String, String>> getAllDataStatusSubDistrictwise(String officeLevel, String userType,
			String uId, String district) {
		double percentage = 0.0;
		double percentageIGRS = 0.0;
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> SubDistricts;
		if (officeLevel.equals("Headquarters / Head Office")) {
			SubDistricts = softDistrictSubDistrictService.getAllSubDistrictByDistrict(district);
		} else
			SubDistricts = commonService.getSubDistrictByDistrictAndUserId(district, uId);

		for (int i = 0; i < SubDistricts.size(); i++) {

			Map<String, String> mapData = new HashMap<String, String>();

			BigInteger csvUploadSubDistrictwise = softDistrictSubDistrictService
					.getTotalCsvUploadedSubDistrictwise(district, SubDistricts.get(i));
			BigInteger pdfUploadSubDistrictwise = softDistrictSubDistrictService
					.getTotalFileUploadedSubDistrictwise(district, SubDistricts.get(i));
			BigInteger QcNeelSubDistrictwise = softDistrictSubDistrictService
					.getTotalFileQcNeelSubDistrictwise(district, SubDistricts.get(i));
			BigInteger QcIgrsSubDistrictwise = softDistrictSubDistrictService
					.getTotalFileQcIgrsSubDistrictwise(district, SubDistricts.get(i));
			int k = 0;

			if (pdfUploadSubDistrictwise == null) {
				pdfUploadSubDistrictwise = BigInteger.valueOf(k);

			}
			if (QcNeelSubDistrictwise == null) {
				QcNeelSubDistrictwise = BigInteger.valueOf(k);
				;
			}
			if (QcIgrsSubDistrictwise == null) {
				QcIgrsSubDistrictwise = BigInteger.valueOf(k);

			}

			percentage = (QcNeelSubDistrictwise.doubleValue() * 100) / pdfUploadSubDistrictwise.doubleValue();

			if (String.valueOf(percentage).equals("NaN")) {
				percentage = 0.0;

			}
			percentage=round(percentage,2);
			// update by ankush
			percentageIGRS = (QcIgrsSubDistrictwise.doubleValue() * 100) / pdfUploadSubDistrictwise.doubleValue();

			if (String.valueOf(percentageIGRS).equals("NaN")) {
				percentageIGRS = 0.0;

			}
			percentage=round(percentageIGRS,2);

			mapData.put("sNo", String.valueOf(i + 1));
			mapData.put("district", district);
			mapData.put("subDistrictName", SubDistricts.get(i));
			mapData.put("pdfReceivedSubDistrictwise", csvUploadSubDistrictwise.toString());
			mapData.put("dataEntry", csvUploadSubDistrictwise.toString());
			mapData.put("pdfScanSubDistrictwise", csvUploadSubDistrictwise.toString());
			mapData.put("qcCheck", csvUploadSubDistrictwise.toString());
			mapData.put("bDataEntry", csvUploadSubDistrictwise.toString());
			mapData.put("pdfUploadSubDistrictwise", pdfUploadSubDistrictwise.toString());
			mapData.put("QcNeelSubDistrictwise", QcNeelSubDistrictwise.toString());
			mapData.put("QcIgrsSubDistrictwise", QcIgrsSubDistrictwise.toString());
			mapData.put("percSubDistrictwise", String.valueOf(percentage));
			mapData.put("percSubDistrictwiseIGRS", String.valueOf(percentageIGRS));

			data.add(mapData);

		}

		return data;

	}

	@Override
	public ArrayList<Map<String, String>> getAllDataStatusVolumewise(String uId, String district, String subDistrict,
			String type, int pageNo) {

		double percentage = 0.0;
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> Volumes;
		String volumeCount = String.valueOf(getAllVolumeCount(district, subDistrict));

		Volumes = softDistrictSubDistrictService.getAllVolumeFromSubDistrict(district, subDistrict, type, pageNo,
				volumeCount);

		for (int i = 0; i < Volumes.size(); i++) {

			Map<String, String> mapData = new HashMap<String, String>();

			BigInteger csvUploadVolumewise = softDistrictSubDistrictService.getTotalCsvUploadedVolumewise(district,
					subDistrict, Volumes.get(i));
			BigInteger pdfUploadVolumewise = softDistrictSubDistrictService.getTotalFileUploadedVolumewise(district,
					subDistrict, Volumes.get(i));
			BigInteger QcNeelVolumewise = softDistrictSubDistrictService.getTotalFileQcNeelVolumewise(district,
					subDistrict, Volumes.get(i));
			BigInteger QcIgrsVolumewise = softDistrictSubDistrictService.getTotalFileQcIgrsVolumewise(district,
					subDistrict, Volumes.get(i));
			int k = 0;

			if (pdfUploadVolumewise == null) {
				pdfUploadVolumewise = BigInteger.valueOf(k);

			}
			if (QcNeelVolumewise == null) {
				QcNeelVolumewise = BigInteger.valueOf(k);
				;
			}
			if (QcIgrsVolumewise == null) {
				QcIgrsVolumewise = BigInteger.valueOf(k);
				;

			}

			percentage = (QcIgrsVolumewise.doubleValue() * 100) / QcNeelVolumewise.doubleValue();
			if (String.valueOf(percentage).equals("NaN")) {
				percentage = 0.0;

			}
			percentage=round(percentage,2);
			

			mapData.put("sNo", String.valueOf(i + 1));
			mapData.put("district", district);
			mapData.put("subDistrictName", subDistrict);
			mapData.put("volumeNo", Volumes.get(i));
			mapData.put("pdfReceivedVolumewise", csvUploadVolumewise.toString());
			mapData.put("dataEntry", csvUploadVolumewise.toString());
			mapData.put("pdfScanVolumewise", csvUploadVolumewise.toString());
			mapData.put("qcCheck", csvUploadVolumewise.toString());
			mapData.put("bDataEntry", csvUploadVolumewise.toString());
			mapData.put("pdfUploadVolumewise", pdfUploadVolumewise.toString());
			mapData.put("QcNeelVolumewise", QcNeelVolumewise.toString());
			mapData.put("QcIgrsVolumewise", QcIgrsVolumewise.toString());
			mapData.put("percVolumewise", String.valueOf(percentage));

			data.add(mapData);

		}

		return data;
	}

	@Override
	public BigInteger getTotalCsvUploadedDistrictwise(String district) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select count(*) FROM " + district).list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileUploadedDistrictwise(String district) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) FROM " + district + " WHERE LENGTH(Location)>2").list().iterator(); it
						.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalCsvUploadedSubDistrictwise(String district, String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) FROM " + district + "  where subDistrict='" + subDistrict + "'")
				.setMaxResults(10).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileUploadedSubDistrictwise(String district, String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
				"select count(*) FROM " + district + " where subDistrict='" + subDistrict + "' AND LENGTH(Location)>2")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalCsvUploadedVolumewise(String district, String subDistrict, String VolumeNo) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select count(*) FROM " + district
				+ "  where subDistrict='" + subDistrict + "' and VolumeNo='" + VolumeNo + "'").list().iterator(); it
						.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileUploadedVolumewise(String district, String subDistrict, String VolumeNo) {
		for (Iterator it = sessionFactory
				.getCurrentSession().createSQLQuery("select count(*) FROM " + district + " where subDistrict='"
						+ subDistrict + "' and VolumeNo='" + VolumeNo + "' and LENGTH(Location)>2")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileQcNeelDistrictwise(String district) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) FROM " + district + "  where status='A'  OR status='P'").list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileQcNeelSubDistrictwise(String district, String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) FROM " + district
						+ "  where ((status='A' OR status='P')) and subDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileQcNeelVolumewise(String district, String subDistrict, String volumeNo) {
		for (Iterator it = sessionFactory
				.getCurrentSession().createSQLQuery("select count(*) FROM " + district
						+ "  where status='A' and subDistrict='" + subDistrict + "' and volumeNo='" + volumeNo + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileQcIgrsDistrictwise(String district) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) FROM " + district + "  where status='A'").list().iterator(); it
						.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileQcIgrsSubDistrictwise(String district, String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"select count(*) FROM " + district + "  where status='A' and subDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	@Override
	public BigInteger getTotalFileQcIgrsVolumewise(String district, String subDistrict, String volumeNo) {
		for (Iterator it = sessionFactory
				.getCurrentSession().createSQLQuery("select count(*) FROM " + district
						+ "  where status='NP' and subDistrict='" + subDistrict + "' and VolumeNo='" + volumeNo + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	public ArrayList<String> getAllSubDistrictByDistrict(String district) {

		ArrayList<String> records = new ArrayList<String>();

		String q1 = "select subdistrict  from  subregistrar  where district='" + district + "'";

		List list1 = sessionFactory.getCurrentSession().createSQLQuery(q1).list();
		for (Iterator it = list1.iterator(); it.hasNext();) {
			records.add((String) it.next());
		}

		return records;

	}

	public BigInteger getTotalCsvUploadedDistrictwiseForDeputy(String district, String uId) {
		ArrayList<String> subDistricts = commonService.getSubDistrictByDistrictAndUserId(district, uId);
		BigInteger count = new BigInteger("0");
		for (String subDistrict : subDistricts) {
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("select count(*) FROM " + district + " where subdistrict='" + subDistrict + "';")
					.list().iterator(); it.hasNext();)
				count = count.add((BigInteger) it.next());
		}
		return count;
	}

	public BigInteger getTotalFileUploadedDistrictwiseForDeputy(String district, String uId) {
		ArrayList<String> subDistricts = commonService.getSubDistrictByDistrictAndUserId(district, uId);
		BigInteger count = new BigInteger("0");
		for (String subDistrict : subDistricts) {
			for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select count(*) FROM " + district
					+ " WHERE LENGTH(Location)>2 and subdistrict='" + subDistrict + "';").list().iterator(); it
							.hasNext();)
				count = count.add((BigInteger) it.next());
		}
		return count;
	}

	public BigInteger getTotalFileQcNeelDistrictwiseForDeputy(String district, String uId) {
		ArrayList<String> subDistricts = commonService.getSubDistrictByDistrictAndUserId(district, uId);
		BigInteger count = new BigInteger("0");
		for (String subDistrict : subDistricts) {

			for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
					"select count(*) FROM " + district + "  where status='A' and subdistrict='" + subDistrict + "';")
					.list().iterator(); it.hasNext();)
				count = count.add((BigInteger) it.next());
		}
		return count;
	}

	public BigInteger getTotalFileQcIgrsDistrictwiseForDeputy(String district, String uId) {

		ArrayList<String> subDistricts = commonService.getSubDistrictByDistrictAndUserId(district, uId);
		BigInteger count = new BigInteger("0");
		for (String subDistrict : subDistricts) {
			for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
					"select count(*) FROM " + district + "  where status='NP' and subdistrict='" + subDistrict + "';")
					.list().iterator(); it.hasNext();)
				count = count.add((BigInteger) it.next());
		}
		return count;
	}

	@Override
	public BigInteger getAllVolumeCount(String district, String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
				"select count(distinct VolumeNo) FROM " + district + "  where  subDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;

	}

	
	public static double round(double value, int places) {
	    if (places < 0) throw new IllegalArgumentException();
	    BigDecimal bd = BigDecimal.valueOf(value);
	    bd = bd.setScale(places, RoundingMode.HALF_UP);
	    return bd.doubleValue();
	}
}
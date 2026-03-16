package com.ak.daos;

import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.transaction.Transactional;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Sarguja;
import com.ak.services.CommonService;

@Transactional
@Repository
public class FileInfoDaoImpl implements FileInfoDao {

	@Autowired
	private SessionFactory sessionFactory;

	@Autowired
	CommonService commonService;

	@SuppressWarnings("null")
	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel, String userName, String fromDate,
			String toDate) {

		ArrayList<Map<String, String>> data1 = new ArrayList<>();
		ArrayList<Map<String, String>> data = new ArrayList<>();

		try {
			if (district.equals("Balod")) {

				ArrayList<Balod> balodData = getFilesDetailsByBalodByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Balod balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", negativeValueCheck(totalData).toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			}

			else if (district.equals("BalodaBazar")) {

				ArrayList<BalodaBazar> balodData = getFilesDetailsByBalodBazarByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<>();
				for (BalodaBazar balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBalodaBazarApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Bastar")) {

				ArrayList<Bastar> balodData = getFilesDetailsByBastarByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Bastar balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBastarApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Bemetara")) {
				ArrayList<Bemetara> balodData = getFilesDetailsByBemetaraByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Bemetara balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBemetaraApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Bilaspur")) {

				ArrayList<Bilaspur> balodData = getFilesDetailsByBilaspurByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Bilaspur balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBilaspurApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Dantewada")) {

				ArrayList<Dantewada> balodData = getFilesDetailsByDantewadaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Dantewada balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountDantewadaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = getFilesDetailsByDhamtariByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Dhamtari balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountDhamtariApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = getFilesDetailsByDurgByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Durg balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountDurgApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = getFilesDetailsByGariyabandByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Gariyaband balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountGariyabandApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = getFilesDetailsByJanjgirChampaByUser(status, userName, fromDate,
						toDate, subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (JanjgirChampa balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountJanjgirChampaApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = getFilesDetailsByJashpurByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Jashpur balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountJashpurApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = getFilesDetailsByKankerByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Kanker balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKankerApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = getFilesDetailsByKawardhaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Kawardha balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKawardhaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = getFilesDetailsByKorbaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Korba balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKorbaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = getFilesDetailsByKoriyaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Koriya balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKoriyaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = getFilesDetailsByMahasamundByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Mahasamund balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountMahasamundApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Mungeli")) {

				ArrayList<Mungeli> balodData = getFilesDetailsByMungeliByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Mungeli balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountMungeliApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = getFilesDetailsByRaigarhByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Raigarh balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountRaigarhApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = getFilesDetailsByRaipurByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Raipur balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountRaipurApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = getFilesDetailsByRajnandgaonByUser(status, userName, fromDate,
						toDate, subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Rajnandgaon balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountRajnandgaonApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = getFilesDetailsBySargujaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Sarguja balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountSargujaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			}

			HashSet<Map<String, String>> hs = new HashSet<>(data);
			for (int i = 0; i < hs.size(); i++) {
				Iterator<Map<String, String>> dataItr = hs.iterator();
				while (dataItr.hasNext()) {
					Map<String, String> data2 = dataItr.next();
					if (data2.get("approvedFiles").equals("0")) {
						dataItr.remove();
					}
				}
			}
			data1 = new ArrayList<>(hs);

			return data1;

		} catch (Exception e) {
			System.out.println("Error" + e);
			return new ArrayList<>(new HashSet<>(new ArrayList<>()));
		}
	}

	private ArrayList<Balod> getFilesDetailsByBalodByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Balod balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Balod balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());
		return records;
	}

	private ArrayList<BalodaBazar> getFilesDetailsByBalodBazarByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {

		ArrayList<BalodaBazar> records = new ArrayList<>();
		String q;
		if (!userName.equals("")) {
			q = "From BalodaBazar balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From BalodaBazar balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}

		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());
		return records;
	}

	private ArrayList<Sarguja> getFilesDetailsBySargujaByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Sarguja balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Sarguja balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Sarguja> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Sarguja) it.next());
		return records;
	}

	private ArrayList<Rajnandgaon> getFilesDetailsByRajnandgaonByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Rajnandgaon balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Rajnandgaon balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Rajnandgaon> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());
		return records;
	}

	private ArrayList<Raipur> getFilesDetailsByRaipurByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Raipur balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Raipur balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Raipur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raipur) it.next());
		return records;
	}

	private ArrayList<Raigarh> getFilesDetailsByRaigarhByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Raigarh balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Raigarh balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Raigarh> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raigarh) it.next());
		return records;
	}

	private ArrayList<Mungeli> getFilesDetailsByMungeliByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Mungeli balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Mungeli balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Mungeli> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mungeli) it.next());
		return records;
	}

	private ArrayList<Mahasamund> getFilesDetailsByMahasamundByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Mahasamund balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Mahasamund balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Mahasamund> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());
		return records;
	}

	private ArrayList<Koriya> getFilesDetailsByKoriyaByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Koriya balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Koriya balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Koriya> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Koriya) it.next());
		return records;
	}

	private ArrayList<Korba> getFilesDetailsByKorbaByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Korba balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Korba balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Korba> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Korba) it.next());
		return records;
	}

	private ArrayList<Kawardha> getFilesDetailsByKawardhaByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Kawardha balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Kawardha balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Kawardha> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kawardha) it.next());
		return records;
	}

	private ArrayList<Kanker> getFilesDetailsByKankerByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Kanker balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Kanker balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Kanker> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kanker) it.next());
		return records;
	}

	private ArrayList<Jashpur> getFilesDetailsByJashpurByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Jashpur balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Jashpur balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Jashpur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Jashpur) it.next());
		return records;
	}

	private ArrayList<JanjgirChampa> getFilesDetailsByJanjgirChampaByUser(String status, String userName,
			String fromDate, String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From JanjgirChampa balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From JanjgirChampa balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<JanjgirChampa> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());
		return records;
	}

	private ArrayList<Gariyaband> getFilesDetailsByGariyabandByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Gariyaband balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Gariyaband balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Gariyaband> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());
		return records;
	}

	private ArrayList<Durg> getFilesDetailsByDurgByUser(String status, String userName, String fromDate, String toDate,
			String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Durg balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Durg balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Durg> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Durg) it.next());
		return records;
	}

	private ArrayList<Dhamtari> getFilesDetailsByDhamtariByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Dhamtari balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Dhamtari balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Dhamtari> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());
		return records;
	}

	private ArrayList<Dantewada> getFilesDetailsByDantewadaByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Dantewada balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Dantewada balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Dantewada> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dantewada) it.next());
		return records;
	}

	private ArrayList<Bilaspur> getFilesDetailsByBilaspurByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Bilaspur balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Bilaspur balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Bilaspur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());
		return records;
	}

	private ArrayList<Bemetara> getFilesDetailsByBemetaraByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Bemetara balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Bemetara balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Bemetara> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bemetara) it.next());
		return records;
	}

	private ArrayList<Bastar> getFilesDetailsByBastarByUser(String status, String userName, String fromDate,
			String toDate, String subDistrict) {
		String q;
		if (!userName.equals("")) {
			q = "From Bastar balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND balod.verifiedBy='" + userName
					+ "' AND (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		} else {
			q = "From Bastar balod where balod.status='" + status + "' AND balod.subDistrict='" + subDistrict
					+ "' AND  (STR_TO_DATE(balod.verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "')";
		}
		ArrayList<Bastar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bastar) it.next());
		return records;
	}

	private BigInteger getCountSargujaApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Sarguja> balodData,
			String date, String status) {
		int counter = 0;
		for (Sarguja balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountRajnandgaonApprovedFileByUploadedDateWithsubDistrictByUser(
			ArrayList<Rajnandgaon> balodData, String date, String status) {
		int counter = 0;
		for (Rajnandgaon balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountRaipurApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Raipur> balodData,
			String date, String status) {
		int counter = 0;
		for (Raipur balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountRaigarhApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Raigarh> balodData,
			String date, String status) {
		int counter = 0;
		for (Raigarh balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountMungeliApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Mungeli> balodData,
			String date, String status) {
		int counter = 0;
		for (Mungeli balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountMahasamundApprovedFileByUploadedDateWithsubDistrictByUser(
			ArrayList<Mahasamund> balodData, String date, String status) {
		int counter = 0;
		for (Mahasamund balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountKoriyaApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Koriya> balodData,
			String date, String status) {
		int counter = 0;
		for (Koriya balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountKorbaApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Korba> balodData,
			String date, String status) {
		int counter = 0;
		for (Korba balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountKawardhaApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Kawardha> balodData,
			String date, String status) {
		int counter = 0;
		for (Kawardha balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountKankerApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Kanker> balodData,
			String date, String status) {
		int counter = 0;
		for (Kanker balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountJashpurApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Jashpur> balodData,
			String date, String status) {
		int counter = 0;
		for (Jashpur balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountJanjgirChampaApprovedFileByUploadedDateWithsubDistrictByUser(
			ArrayList<JanjgirChampa> balodData, String date, String status) {
		int counter = 0;
		for (JanjgirChampa balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountGariyabandApprovedFileByUploadedDateWithsubDistrictByUser(
			ArrayList<Gariyaband> balodData, String date, String status) {
		int counter = 0;
		for (Gariyaband balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountDurgApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Durg> balodData,
			String date, String status) {
		int counter = 0;
		for (Durg balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountDhamtariApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Dhamtari> balodData,
			String date, String status) {
		int counter = 0;
		for (Dhamtari balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountDantewadaApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Dantewada> balodData,
			String date, String status) {
		int counter = 0;
		for (Dantewada balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountBilaspurApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Bilaspur> balodData,
			String date, String status) {
		int counter = 0;
		for (Bilaspur balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountBemetaraApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Bemetara> balodData,
			String date, String status) {
		int counter = 0;
		for (Bemetara balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountBastarApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Bastar> balodData,
			String date, String status) {
		int counter = 0;
		for (Bastar balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountBalodaBazarApprovedFileByUploadedDateWithsubDistrictByUser(
			ArrayList<BalodaBazar> balodData, String date, String status) {
		int counter = 0;
		for (BalodaBazar balod : balodData) {

			if (date.equals(balod.getVerifiedDate()) && status.equals(balod.getStatus())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	private BigInteger getCountApprovedFileByUploadedDateWithsubDistrictByUser(ArrayList<Balod> balodData, String date,
			String status) {
		int counter = 0;
		for (Balod balod : balodData) {

			if (date.equals(balod.getVerifiedDate())) {
				counter++;
			}
		}
		return BigInteger.valueOf(Integer.valueOf(counter).intValue());
	}

	// For Root,IGRS,CHIPS
	// District only

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDate(String district, String toDate,
			String fromDate) {

		// by ankush
		if (fromDate.equals("01-01-2017")) {
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			toDate = dateFormat.format(new Date());
			String uniqueResult = (String) sessionFactory.getCurrentSession().createQuery(
					"SELECT  MIN(verifiedDate)" + "FROM " + district + " where status='P' and verifiedDate!='-'")
					.uniqueResult();

			Date date = null;
			try {
				date = dateFormat.parse(uniqueResult);
			} catch (ParseException e) {

				e.printStackTrace();
			}
			fromDate = dateFormat.format(date);

			ArrayList<Map<String, String>> data = new ArrayList<>();

			BigInteger dayPending;
			// Date Loop
			dayPending = findApprovedFileByDistrict(district, "P");

			for (; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", "-");
				map.put("approvedData", fromDate);
				map.put("approvedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, "A", fromDate);
				map.put("approvedFiles", negativeValueCheck(dayApproved).toString());
				dayPending = dayPending.subtract(dayApproved);

				map.put("pendingFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + 1);

				fromDate = dateFormat.format(date);

				if (dayApproved == BigInteger.ZERO)
					continue;

				data.add(map);

			}
			return data;
		} // end ankush

		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		ArrayList<Map<String, String>> data = new ArrayList<>();

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPending;
			// Date Loop
			dayPending = findApprovedFileByDistrict(district, "P");
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", "-");
				map.put("approvedData", fromDate);
				map.put("approvedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, "A", fromDate);
				map.put("approvedFiles", negativeValueCheck(dayApproved).toString());
				dayPending = dayPending.subtract(dayApproved);
				map.put("pendingFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);

				data.add(map);

			}

		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("approvedDistrictName", district);
			map.put("approvedSubDistrictName", "-");
			map.put("approvedData", "-");
			map.put("approvedBy", "-");
			BigInteger dayApproved = getAllIGRSDataByDays(district, "A", fromDate, toDate);
			map.put("approvedFiles", dayApproved.toString());
			map.put("pendingFiles", "-");

			data.add(map);
		}

		return data;
	}

	private BigInteger getAllIGRSDataByDays(String district, String status, String fromDate) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("Select count(*) from " + district
				+ "  where status='" + status + "' and verifiedDate='" + fromDate + "'").list().iterator(); it
						.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	private BigInteger findApprovedFileByDistrict(String district, String status) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select count(*) from " + district + "  where status='" + status + "'").list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	// For Root,IGRS,CHIPS
	// District and subDistrict only

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String district, String subDistrict,
			String toDate, String fromDate) {
		ArrayList<Map<String, String>> data = new ArrayList<>();

		// by ankush
		if (fromDate.equals("01-01-2017")) {
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			toDate = dateFormat.format(new Date());
			String uniqueResult = (String) sessionFactory.getCurrentSession()
					.createQuery("SELECT  MIN(verifiedDate)" + "FROM " + district
							+ " where status='P' and verifiedDate!='-' and subDistrict='" + subDistrict + "'")
					.uniqueResult();

			Date date = null;
			try {
				uniqueResult = uniqueResult == null ? fromDate : uniqueResult;
				date = dateFormat.parse(uniqueResult);
			} catch (ParseException e) {

				e.printStackTrace();
			}
			fromDate = dateFormat.format(date);

			// Date Loop
			BigInteger dayPending = findApprovedFileByDistrict(district, subDistrict, "P");

			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", subDistrict);
				map.put("approvedData", fromDate);
				map.put("approvedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, "A", fromDate);
				map.put("approvedFiles", negativeValueCheck(dayApproved).toString());
				dayPending = dayPending.subtract(dayApproved);

				map.put("pendingFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + 1);

				fromDate = dateFormat.format(date);

				if (dayApproved == BigInteger.ZERO)
					continue;

				data.add(map);

			}
			return data;
		} // end ankush

		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPending = findApprovedFileByDistrict(district, subDistrict, "P");
			// Date Loop
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", subDistrict);
				map.put("approvedData", fromDate);
				map.put("approvedBy", "-");
				BigInteger dataByDays = getAllDistrictDataByDays(district, subDistrict, "A", fromDate);
				map.put("approvedFiles", negativeValueCheck(dataByDays).toString());
				dayPending = dayPending.subtract(dataByDays);
				map.put("pendingFiles", negativeValueCheck(dayPending).toString());
				data.add(map);

				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);
			}

		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("approvedDistrictName", district);
			map.put("approvedSubDistrictName", subDistrict);
			map.put("approvedData", "-");
			map.put("approvedBy", "-");
			BigInteger dayApproved = getAllIGRSDataByDays(district, subDistrict, "A", fromDate, toDate);
			map.put("approvedFiles", dayApproved.toString());
			map.put("pendingFiles", "-");

			data.add(map);
		}

		return data;
	}

	private BigInteger getAllIGRSDataByDays(String district, String subDistrict, String status, String fromDate,
			String toDate) {
		BigInteger records = new BigInteger("0");
		String q;
		if ((toDate.equals("SELECT") || toDate.equals("")))
			q = "Select count(*) from " + district + "  where status='" + status + "' and subDistrict='" + subDistrict
					+ "'  and verifiedDate='" + fromDate + "'";
		else
			q = "Select count(*) from " + district + "  where status='" + status + "' and subDistrict='" + subDistrict
					+ "'  AND (STR_TO_DATE(verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate + "')";
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	private BigInteger getAllDistrictDataByDays(String district, String subDistrict, String status, String fromDate) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory
				.getCurrentSession().createSQLQuery("Select count(*) from " + district + "  where status='" + status
						+ "' and subDistrict='" + subDistrict + "'  and verifiedDate='" + fromDate + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	private BigInteger findApprovedFileByDistrict(String district, String subDistrict, String status) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("Select count(*) from " + district
				+ "  where status='" + status + "' and subDistrict='" + subDistrict + "'").list().iterator(); it
						.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String district, String subDistrict,
			String userName, String toDate, String fromDate) {
		ArrayList<Map<String, String>> data = new ArrayList<>();

		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPending = findApprovedFileByDistrict(district, subDistrict, userName, "P");
			// Date Loop
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", subDistrict);
				map.put("approvedData", fromDate);
				map.put("approvedBy", userName);
				BigInteger approvedFiles = findApprovedFileByDistrict(district, subDistrict, userName, "A", fromDate);
				map.put("approvedFiles", negativeValueCheck(approvedFiles).toString());
				dayPending = dayPending.subtract(approvedFiles);
				map.put("pendingFiles", negativeValueCheck(dayPending).toString());
				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);

				data.add(map);

			}
		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("approvedDistrictName", district);
			map.put("approvedSubDistrictName", subDistrict);
			map.put("approvedData", "-");
			map.put("approvedBy", userName);
			BigInteger dayApproved = getAllIGRSDataByDays(district, subDistrict, userName, "A", fromDate, toDate);
			map.put("approvedFiles", negativeValueCheck(dayApproved).toString());
			map.put("pendingFiles", "-");

			data.add(map);
		}
		return data;
	}

	private BigInteger getAllIGRSDataByDays(String district, String subDistrict, String userName, String status,
			String fromDate, String toDate) {
		BigInteger records = new BigInteger("0");

		String q = "Select count(*) from " + district + "  where status='" + status + "' and subDistrict='"
				+ subDistrict + "'  AND (STR_TO_DATE(verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
				+ "')";
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	private BigInteger findApprovedFileByDistrict(String district, String subDistrict, String userName, String status,
			String fromDate) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select count(*) from " + district + "  where status='" + status + "' and subDistrict='"
						+ subDistrict + "' and verifiedBy='" + userName + "' and verifiedDate='" + fromDate + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district, String toDate,
			String fromDate) {
		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		ArrayList<Map<String, String>> data = new ArrayList<>();

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayNeelPending = findApprovedFileByDistrict(district, "NP");
			// Date Loop
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", "-");
				map.put("approvedData", fromDate);
				map.put("approvedBy", "-");
				BigInteger approvedFiles = findApprovedFileByDistrict(district, "A", fromDate);
				BigInteger pendingFiles = findApprovedFileByDistrict(district, "P", fromDate);
				BigInteger approvedFilesTotal = approvedFiles.add(pendingFiles);
				map.put("approvedFiles", approvedFilesTotal.toString());
				dayNeelPending = dayNeelPending.subtract(approvedFilesTotal);
				map.put("pendingFiles", dayNeelPending.toString());
				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);
				data.add(map);
			}
		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("approvedDistrictName", district);
			map.put("approvedSubDistrictName", "-");
			map.put("approvedData", "-");
			map.put("approvedBy", "-");
			BigInteger dayApproved = getAllIGRSDataByDays(district, "A", fromDate, toDate);
			map.put("approvedFiles", dayApproved.toString());
			map.put("pendingFiles", "-");

			data.add(map);
		}
		return data;
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district,
			String subDistrict, String toDate, String fromDate) {
		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		ArrayList<Map<String, String>> data = new ArrayList<>();

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPendingNeel = findApprovedFileByDistrict(district, "P");
			// Date Loop
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", subDistrict);
				map.put("approvedData", fromDate);
				map.put("approvedBy", "-");
				BigInteger approvedFiles = findApprovedFileByDistrict(district, subDistrict, "A", fromDate);
				BigInteger pendingFiles = findApprovedFileByDistrict(district, subDistrict, "P", fromDate);
				BigInteger approvedFilesTotal = approvedFiles.add(pendingFiles);
				map.put("approvedFiles", approvedFilesTotal.toString());
				dayPendingNeel = dayPendingNeel.subtract(approvedFilesTotal);
				map.put("pendingFiles", dayPendingNeel.toString());

				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);

				data.add(map);

			}

		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("approvedDistrictName", district);
			map.put("approvedSubDistrictName", subDistrict);
			map.put("approvedData", "-");
			map.put("approvedBy", "-");
			BigInteger approvedFiles = findApprovedFileByDistrict(district, subDistrict, "A", fromDate, toDate);
			BigInteger pendingFiles = findApprovedFileByDistrict(district, subDistrict, "P", fromDate, toDate);
			map.put("approvedFiles", approvedFiles.add(pendingFiles).toString());
			map.put("pendingFiles", "-");

			data.add(map);
		}
		return data;
	}

	private BigInteger findApprovedFileByDistrict(String district, String subDistrict, String status, String fromDate) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory
				.getCurrentSession().createSQLQuery("Select count(*) from " + district + "  where status='" + status
						+ "' and subDistrict='" + subDistrict + "'  and verifiedDate='" + fromDate + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district,
			String subDistrict, String userName, String toDate, String fromDate) {
		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		ArrayList<Map<String, String>> data = new ArrayList<>();

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPending = findApprovedFileByDistrict(district, "P");
			// Date Loop
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", subDistrict);
				map.put("approvedData", "-");
				map.put("approvedBy", userName);
				BigInteger approvedFiles = findApprovedFileByDistrict(district, subDistrict, userName, "A", fromDate);
				BigInteger pendingFiles = findApprovedFileByDistrict(district, subDistrict, userName, "P", fromDate);
				BigInteger dayApproved = approvedFiles.add(pendingFiles);
				map.put("approvedFiles", dayApproved.toString());
				dayPending = dayPending.subtract(dayApproved);
				map.put("pendingFiles", dayPending.subtract(dayApproved).toString());
				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);

				data.add(map);

			}

		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("approvedDistrictName", district);
			map.put("approvedSubDistrictName", subDistrict);
			map.put("approvedData", "-");
			map.put("approvedBy", userName);
			BigInteger approvedFiles = findApprovedFileByDistrict(district, subDistrict, "A", fromDate, toDate);
			BigInteger pendingFiles = findApprovedFileByDistrict(district, subDistrict, "P", fromDate, toDate);
			map.put("approvedFiles", approvedFiles.add(pendingFiles).toString());
			map.put("pendingFiles", "-");

			data.add(map);
		}

		return data;

	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel, String userName, String fromDate,
			String toDate) {

		ArrayList<Map<String, String>> data1 = new ArrayList<>();
		ArrayList<Map<String, String>> data = new ArrayList<>();

		try {
			if (district.equals("Balod")) {

				ArrayList<Balod> balodData = getFilesDetailsByBalodByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Balod balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			}

			else if (district.equals("BalodaBazar")) {

				ArrayList<BalodaBazar> balodData = getFilesDetailsByBalodBazarByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<>();
				for (BalodaBazar balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBalodaBazarApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Bastar")) {

				ArrayList<Bastar> balodData = getFilesDetailsByBastarByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Bastar balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBastarApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Bemetara")) {
				ArrayList<Bemetara> balodData = getFilesDetailsByBemetaraByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Bemetara balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBemetaraApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Bilaspur")) {

				ArrayList<Bilaspur> balodData = getFilesDetailsByBilaspurByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Bilaspur balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountBilaspurApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Dantewada")) {

				ArrayList<Dantewada> balodData = getFilesDetailsByDantewadaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Dantewada balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountDantewadaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = getFilesDetailsByDhamtariByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Dhamtari balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountDhamtariApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = getFilesDetailsByDurgByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Durg balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountDurgApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = getFilesDetailsByGariyabandByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Gariyaband balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountGariyabandApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = getFilesDetailsByJanjgirChampaByUser(status, userName, fromDate,
						toDate, subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (JanjgirChampa balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountJanjgirChampaApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}

			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = getFilesDetailsByJashpurByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Jashpur balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountJashpurApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = getFilesDetailsByKankerByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Kanker balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKankerApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = getFilesDetailsByKawardhaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Kawardha balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKawardhaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = getFilesDetailsByKorbaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Korba balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKorbaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = getFilesDetailsByKoriyaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Koriya balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountKoriyaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = getFilesDetailsByMahasamundByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Mahasamund balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountMahasamundApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Mungeli")) {

				ArrayList<Mungeli> balodData = getFilesDetailsByMungeliByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Mungeli balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountMungeliApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = getFilesDetailsByRaigarhByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Raigarh balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountRaigarhApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = getFilesDetailsByRaipurByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Raipur balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountRaipurApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = getFilesDetailsByRajnandgaonByUser(status, userName, fromDate,
						toDate, subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Rajnandgaon balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountRajnandgaonApprovedFileByUploadedDateWithsubDistrictByUser(balodData,
							date.get(i), "A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = getFilesDetailsBySargujaByUser(status, userName, fromDate, toDate,
						subDistrict);

				// update by ankush

				// Get Unique Date from object
				ArrayList<String> date = new ArrayList<String>();
				for (Sarguja balod : balodData) {
					if (!date.contains(balod.getVerifiedDate())) {
						date.add(balod.getVerifiedDate());
					}

				}

				for (int i = 0; i < date.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					totalData = getCountSargujaApprovedFileByUploadedDateWithsubDistrictByUser(balodData, date.get(i),
							"A");

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", date.get(i));
					map.put("approvedBy", userName);
					map.put("approvedFiles", totalData.toString());
					map.put("pendingFiles", "-");
					data.add(map);

				}
			}

			HashSet<Map<String, String>> hs = new HashSet<>(data);
			for (int i = 0; i < hs.size(); i++) {
				Iterator<Map<String, String>> dataItr = hs.iterator();
				while (dataItr.hasNext()) {
					Map<String, String> data2 = dataItr.next();
					if (data2.get("approvedFiles").equals("0")) {
						dataItr.remove();
					}
				}
			}
			data1 = new ArrayList<>(hs);

			return data1;

		} catch (Exception e) {
			System.out.println("Error" + e);
			return new ArrayList<>(new HashSet<>(new ArrayList<>()));
		}
	}

	@Override
	public ArrayList<Map<String, String>> getAllIGRSDataByDays(String officeLevel) {
		ArrayList<Map<String, String>> data = new ArrayList<>();
		ArrayList<String> districts;

		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyy-MM-dd");
		Date date = new Date();
		date.setDate(date.getDate() - 5);
		String toDate = dateFormat.format(new Date());
		String fromDate = dateFormat.format(date);

		if (officeLevel.equals("Headquarters / Head Office")) {

			districts = commonService.getAllDistricts();
			for (String district : districts) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", "-");
				map.put("approvedData", "-");
				map.put("approvedBy", "-");
				BigInteger approvedFiles = getAllIGRSDataByDays(district, "A", toDate, fromDate);
				BigInteger pendingFiles = findApprovedFileByDistrict(district, "P");
				map.put("approvedFiles", approvedFiles.toString());
				map.put("pendingFiles", pendingFiles.subtract(approvedFiles).toString());

				data.add(map);
			}
		}
		return data;
	}

	private BigInteger getAllIGRSDataByDays(String district, String status, String toDate, String fromDate) {
		BigInteger records = new BigInteger("0");
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select count(*) from " + district + "  where status='" + status
						+ "'  AND (STR_TO_DATE(verifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
						+ "')")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

//check bigInteger negative or not
	public BigInteger negativeValueCheck(BigInteger b) {
		if (b.signum() != 1) {
			return b.multiply(new BigInteger("-1"));
		} else if (b.signum() == 0) {
			return new BigInteger("0");
		}
		return b;
	}

	@Override
	public ArrayList<Map<String, String>> getAllIGRSDataByAllDays(String officeLevel) {

		ArrayList<Map<String, String>> data = new ArrayList<>();
		ArrayList<String> districts;
		
		BigInteger allPendingIGRSData=new BigInteger("0");
		BigInteger allApprovedIGRSData=new BigInteger("0");

		if (officeLevel.equals("Headquarters / Head Office")) {
			
			
			
			districts = commonService.getAllDistricts();
			for (String district : districts) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", "-");
				map.put("approvedData", "-");
				map.put("approvedBy", "-");
				BigInteger approvedFiles = findApprovedFileByDistrict(district, "A");
				BigInteger pendingFiles = findApprovedFileByDistrict(district, "P");
				map.put("approvedFiles", approvedFiles.toString());
				map.put("pendingFiles", pendingFiles.toString());
				
				//For allApprovedIGRSData & allPendingIGRSData
				allApprovedIGRSData=allApprovedIGRSData.add(approvedFiles);
				allPendingIGRSData=allPendingIGRSData.add(pendingFiles);
				
				

				data.add(map);
			}
		}
		Map<String, String> map1 = new HashMap<String, String>();
		map1.put("allApprovedIGRSData", allApprovedIGRSData.toString());
		map1.put("allPendingIGRSData", allPendingIGRSData.toString());
		data.add(map1);
		return data;

	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDateReject(String district,
			String toDate, String fromDate) {

		// by ankush
		if (fromDate.equals("01-01-2017")) {
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			toDate = dateFormat.format(new Date());
			String uniqueResult = (String) sessionFactory.getCurrentSession().createQuery(
					"SELECT  MIN(verifiedDate)" + "FROM " + district + " where status='R' and verifiedDate!='-'")
					.uniqueResult();

			Date date = null;
			try {
				date = dateFormat.parse(uniqueResult);
			} catch (ParseException e) {

				e.printStackTrace();
			}
			fromDate = dateFormat.format(date);

			ArrayList<Map<String, String>> data = new ArrayList<>();

			BigInteger dayPending;
			// Date Loop
			dayPending = findApprovedFileByDistrict(district, "P");

			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("rejectedDistrictName", district);
				map.put("rejectedSubDistrictName", "-");
				map.put("rejectedData", fromDate);
				map.put("rejectedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, "R", fromDate);
				map.put("rejectedFiles", negativeValueCheck(dayApproved).toString());
				// dayPending = dayPending.subtract(dayApproved);

				// map.put("rejectedFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + 1);

				fromDate = dateFormat.format(date);

				if (dayApproved == BigInteger.ZERO)
					continue;

				data.add(map);

			}
			return data;
		} // end ankush

		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		ArrayList<Map<String, String>> data = new ArrayList<>();

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPending;
			// Date Loop
			dayPending = findApprovedFileByDistrict(district, "P");
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("rejectedDistrictName", district);
				map.put("rejectedSubDistrictName", "-");
				map.put("rejectedData", fromDate);
				map.put("rejectedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, "R", fromDate);
				map.put("rejectedFiles", negativeValueCheck(dayApproved).toString());
				dayPending = dayPending.subtract(dayApproved);
				// map.put("pendingFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);

				data.add(map);

			}

		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("rejectedDistrictName", district);
			map.put("rejectedSubDistrictName", "-");
			map.put("rejectedData", "-");
			map.put("rejectedBy", "-");
			BigInteger dayApproved = getAllIGRSDataByDays(district, "R", fromDate, toDate);
			map.put("rejectedFiles", dayApproved.toString());
			// map.put("pendingFiles", "-");

			data.add(map);
		}

		return data;
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDateReject(String district,
			String subDistrict, String toDate, String fromDate) {

		// by ankush
		if (fromDate.equals("01-01-2017")) {
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			toDate = dateFormat.format(new Date());
			String uniqueResult = (String) sessionFactory.getCurrentSession()
					.createQuery("SELECT  MIN(verifiedDate)" + "FROM " + district
							+ " where status='R' and verifiedDate!='-' and subDistrict='" + subDistrict + "'")
					.uniqueResult();

			Date date = null;
			try {
				date = dateFormat.parse(uniqueResult);
			} catch (ParseException e) {

				e.printStackTrace();
			}
			fromDate = dateFormat.format(date);

			ArrayList<Map<String, String>> data = new ArrayList<>();

			BigInteger dayPending;
			// Date Loop
			dayPending = findApprovedFileByDistrict(district, "P");

			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("rejectedDistrictName", district);
				map.put("rejectedSubDistrictName", subDistrict);
				map.put("rejectedData", fromDate);
				map.put("rejectedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, subDistrict, "R", fromDate);
				map.put("rejectedFiles", negativeValueCheck(dayApproved).toString());
				// dayPending = dayPending.subtract(dayApproved);

				// map.put("rejectedFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + 1);

				fromDate = dateFormat.format(date);

				if (dayApproved == BigInteger.ZERO)
					continue;

				data.add(map);

			}
			return data;
		} // end ankush

		Date date = new Date();
		// Today Date
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

		ArrayList<Map<String, String>> data = new ArrayList<>();

		if ((toDate.equals("SELECT") || toDate.equals("")) && (fromDate.equals("SELECT") || fromDate.equals(""))) {
			date.setDate(date.getDate() - 5);
			toDate = dateFormat.format(new Date());
			fromDate = dateFormat.format(date);
			BigInteger dayPending;
			// Date Loop
			dayPending = findApprovedFileByDistrict(district, "P");
			for (int i = 1; !toDate.equals(fromDate);) {
				Map<String, String> map = new HashMap<String, String>();
				map.put("rejectedDistrictName", district);
				map.put("rejectedSubDistrictName", subDistrict);
				map.put("rejectedData", fromDate);
				map.put("rejectedBy", "-");
				BigInteger dayApproved = getAllIGRSDataByDays(district, subDistrict, "R", fromDate);
				map.put("rejectedFiles", negativeValueCheck(dayApproved).toString());
				dayPending = dayPending.subtract(dayApproved);
				// map.put("pendingFiles", negativeValueCheck(dayPending).toString());

				date.setDate(date.getDate() + i);
				fromDate = dateFormat.format(date);

				data.add(map);

			}

		} else {
			Map<String, String> map = new HashMap<String, String>();
			map.put("rejectedDistrictName", district);
			map.put("rejectedSubDistrictName", subDistrict);
			map.put("rejectedData", "-");
			map.put("rejectedBy", "-");
			BigInteger dayApproved = getAllIGRSDataByDays(district, subDistrict, "R", fromDate, toDate);
			map.put("rejectedFiles", dayApproved.toString());
			// map.put("pendingFiles", "-");

			data.add(map);
		}

		return data;
	}

}

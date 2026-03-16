package com.ak.daos;

import java.lang.reflect.InvocationTargetException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.apache.commons.beanutils.BeanUtils;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.ak.controllers.CheckController;
import com.ak.modals.BalodLotsFile;
import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.VolumeDetails;
import com.ak.modals.VolumeSequenceData;

@Repository("LotsDataMainDao")
@Component
@Transactional
public class LotsDataMainDaoImpl implements LotsDataMainDao {

	@Autowired
	private SessionFactory sessionFactory;

	@Autowired
	VolumeSequenceDaoImpl volumeSequenceDaoImpl;
	@Autowired
	private CheckController checkController;

	@SuppressWarnings("unchecked")
	@Override
	public List<String> getFileDetailsByFileId(String uId, List<String> fileIds, String district, String subDistrict,
			String status) {

		String allFileId = fileIds.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));
		String sql = "";
		// @Update Preeti -> Client Requirement
		if (status.equalsIgnoreCase("A")) {
			sql = "select distinct(u.volumeNo) from " + district + " u where u.subDistrict='" + subDistrict
					+ "' and u.status='A' and u.fileId IN ( " + allFileId + " )";
		} else {
			sql = "select distinct(u.volumeNo) from " + district + " u where u.subDistrict='" + subDistrict
					+ "' and  u.fileId IN ( " + allFileId + " ) ";
		}
		// sql += " ORDER BY STR_TO_DATE(u.dateOfRegistration,'%d-%m-%Y') DESC";

		sql += " ORDER BY u.volumeNo DESC";

		List<String> data = sessionFactory.getCurrentSession().createQuery(sql).list();
		return data;
	}

	@Override
	public void updateFileIdStatus(String fileId, String status, String verifyUId, String district) {
		String sql = "update " + district.trim() + "LotsFile u SET u.status='" + status + "', u.verifiedBy='"
				+ verifyUId + "'  WHERE u.fileId='" + fileId + "' and u.district='" + district + "'";
		try {
			sessionFactory.getCurrentSession().createQuery(sql).executeUpdate();
		} catch (Exception ex) {
		}
	}

	// @Ankush
	// @Api-Note -> create lots for all district when upload data via CSV
	// Data 24-06-2022
	@Override
	public void createLots(CommonModal commonModal) {
		// first check lots exits or not
		String sql = "select u from " + commonModal.getDistrict().trim() + "LotsFile u where u.subDistrict='"
				+ commonModal.getSubDistrict() + "' and u.fileId='" + commonModal.getFileId() + "'";

		List<?> list = sessionFactory.getCurrentSession().createQuery(sql).list();

		if (list == null || list.isEmpty()) {
			// lost not found
			// create lots for this file

			// find volume No. Year
			String volumeNo = commonModal.getVolumeNo();
			int volumeNo1 = Integer.parseInt(volumeNo);
			sql = "select u from VolumeSequenceData u where u.district='" + commonModal.getDistrict()
					+ "' and subDistrict='" + commonModal.getSubDistrict() + "'";

			List<VolumeSequenceData> volumeSequenceData = sessionFactory.getCurrentSession().createQuery(sql).list();

			VolumeSequenceData findvolumeSequenceData = null;

			// find the volume Sequence
			outer: for (Iterator<VolumeSequenceData> it = volumeSequenceData.iterator(); it.hasNext();) {
				VolumeSequenceData next = it.next();
				String fromVolume = next.getFromVolume();
				String toVolume = next.getToVolume();
				try {
					int fromVolume1 = Integer.parseInt(fromVolume);
					int toVolume1 = Integer.parseInt(toVolume);
										
					for (int i = fromVolume1; i <= toVolume1; i++) {

						if (volumeNo1 == i) {
							findvolumeSequenceData = next;
							break outer;
						}
					}
				} catch (Exception ex) {
				}
			}
			// end for

			if (findvolumeSequenceData != null) {
				savelotsFile(commonModal, findvolumeSequenceData.getFromYear(), findvolumeSequenceData.getToYear());
			}

		} else {
			// lost found >>>/ do nothing
		}
	}

	@SuppressWarnings({ "unchecked", "deprecation" })
	private <T extends CommonModelLotsFile> void savelotsFile(CommonModal commonModal, String fromYear, String toYear) {// create
																														// lots
																														// and
																														// save
																														// to
																														// database
		BalodLotsFile balodLotsFile = new BalodLotsFile();
		// set data in to instance
		balodLotsFile.setDistrict(commonModal.getDistrict());
		balodLotsFile.setSubDistrict(commonModal.getSubDistrict());
		balodLotsFile.setFileId(commonModal.getFileId());

		if (Integer.parseInt(toYear) < Integer.parseInt(fromYear)) {
			balodLotsFile.setFromYear(toYear);
			balodLotsFile.setToYear(fromYear);
		} else {
			balodLotsFile.setFromYear(fromYear);
			balodLotsFile.setToYear(toYear);
		}

		balodLotsFile.setStatus(commonModal.getStatus());

		balodLotsFile.setVerifiedBy("-");

		// create dynamic lots file id
		/**
		 * @update @Ankush
		 * @since 09-12-2022
		 * @api_Hint fromYearInt=2015,toYearInt=2016
		 */
		int toYearInt = Integer.parseInt(toYear);
		int fromYearInt = Integer.parseInt(fromYear);

		if (toYearInt < fromYearInt) {
			// form year is bigger
			int temp = toYearInt;
			toYearInt = fromYearInt;
			fromYearInt = temp;
		}

		/**
		 * @update @Ankush
		 * @since 16-12-2022
		 */

		String dyanamicLotFileId = getSpecialCode(commonModal.getDistrict(), commonModal.getSubDistrict()) + "-"
				+ fromYearInt + toYearInt + "-";

		int tempCount = 1;
		while (true) {

			String sql = "select count(*) from " + commonModal.getDistrict().trim() + "LotsFile where subDistrict='"
					+ commonModal.getSubDistrict() + "' and lotsFileId='" + dyanamicLotFileId + tempCount + "'";
			BigInteger count = (BigInteger) sessionFactory.getCurrentSession().createSQLQuery(sql).uniqueResult();

			if (count.intValue() < 1000)
				break;
			tempCount++;
		}
		// create Now

		/* FileId like= DH-20152016-2 */

		balodLotsFile.setLotsFileId(dyanamicLotFileId + tempCount);

		try {
			// create object of main district lots class
			T newentity = (T) Class.forName("com.ak.modals." + commonModal.getDistrict().trim() + "LotsFile")
					.newInstance();
			// copy data
			BeanUtils.copyProperties(newentity, balodLotsFile);
			// save into DataBase
			sessionFactory.getCurrentSession().save(newentity);

		} catch (InstantiationException | IllegalAccessException | ClassNotFoundException
				| InvocationTargetException e) {
			e.printStackTrace();
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private String getSpecialCode(String district, String subDistrict) {

		if (subDistrict.equalsIgnoreCase("RAIPUR_SR1-SR2-SR3-SR4")) {
			return "RA";

		} else if (subDistrict.equalsIgnoreCase("Tilda")) {
			return "TI";

		} else if (subDistrict.equalsIgnoreCase("Abhanpur")) {
			return "AB";
		} else if (subDistrict.equalsIgnoreCase("Arang")) {
			return "AR";

		}

		else if (subDistrict.equalsIgnoreCase("Balodabazar")) {
			return "BB";
		}

		else if (subDistrict.equalsIgnoreCase("Kasdol")) {
			return "KA";
		}

		else if (subDistrict.equalsIgnoreCase("Bilaigarh")) {
			return "BI";

		} else if (subDistrict.equalsIgnoreCase("Simga")) {
			return "SG";

		} else if (subDistrict.equalsIgnoreCase("Bhatapara")) {
			return "BH";

		} else if (subDistrict.equalsIgnoreCase("Mahasamund")) {
			return "MA";

		} else if (subDistrict.equalsIgnoreCase("Saraipali")) {
			return "SA";

		} else if (subDistrict.equalsIgnoreCase("Bilaspur_Sr1-Sr2-Sr3")) {
			return "BP";
		}

		else if (subDistrict.equalsIgnoreCase("Kota")) {
			return "KO";

		} else if (subDistrict.equalsIgnoreCase("Marwahi")) {
			return "MR";

		} else if (subDistrict.equalsIgnoreCase("Masturi")) {
			return "MS";

		} else if (subDistrict.equalsIgnoreCase("Mungeli")) {
			return "MU";
		} else if (subDistrict.equalsIgnoreCase("Lormi")) {
			return "LO";
		} else if (subDistrict.equalsIgnoreCase("Patharia") || subDistrict.equalsIgnoreCase("PATHRIYA")) {
			return "PA";

		} else if (subDistrict.equalsIgnoreCase("Durg")) {
			return "DU";

		} else if (subDistrict.equalsIgnoreCase("Dhamdha")) {
			return "DH";
		} else if (subDistrict.equalsIgnoreCase("Patan")) {
			return "PT";

		} else if (subDistrict.equalsIgnoreCase("Balod")) {
			return "BA";
		} else if (subDistrict.equalsIgnoreCase("Dondilohara")) {
			return "DO";

		} else if (subDistrict.equalsIgnoreCase("Dallirajhara")) {
			return "DA";

		} else if (subDistrict.equalsIgnoreCase("Gurur")) {
			return "GU";
		} else if (subDistrict.equalsIgnoreCase("Rajnandgaon")) {
			return "RG";
		} else if (subDistrict.equalsIgnoreCase("Khairagarh")) {
			return "KH";
		} else if (subDistrict.equalsIgnoreCase("Mohla")) {

			return "MO";
		} else if (subDistrict.equalsIgnoreCase("Dangargaon") || subDistrict.equalsIgnoreCase("DONGARGAON")) {
			return "DN";
		} else if (subDistrict.equalsIgnoreCase("Dongargarh")) {
			return "DG";

		} else if (subDistrict.equalsIgnoreCase("Chhuikhadan")) {
			return "CH";
		} else if (subDistrict.equalsIgnoreCase("Chhuriya")) {
			return "CR";
		} else if (subDistrict.equalsIgnoreCase("Chouki")) {
			return "CU";
		} else if (subDistrict.equalsIgnoreCase("Kawardha")) {
			return "KW";

		} else if (subDistrict.equalsIgnoreCase("Pandaria") || subDistrict.equalsIgnoreCase("PANDARIYA")) {
			return "PN";
		} else if (subDistrict.equalsIgnoreCase("Dharamjaigarh")) {
			return "DJ";

		}

		else if (subDistrict.equalsIgnoreCase("Kharsia")) {
			return "KS";
		} else if (subDistrict.equalsIgnoreCase("Jashpur")) {
			return "JA";

		} else if (subDistrict.equalsIgnoreCase("Bageecha")) {
			return "BG";

		} else if (subDistrict.equalsIgnoreCase("Kunkuri")) {
			return "KU";

		} else if (subDistrict.equalsIgnoreCase("Pathalgaon") || subDistrict.equalsIgnoreCase("PATTHALGAON")) {
			return "PG";

		} else if (subDistrict.equalsIgnoreCase("Ambikapur") || subDistrict.equalsIgnoreCase("Ambikar")) {
			return "AM";

		} else if (subDistrict.equalsIgnoreCase("Surajpur")) {
			return "SU";

		} else if (subDistrict.equalsIgnoreCase("Pratappur")) {
			return "PR";

		}

		else if (subDistrict.equalsIgnoreCase("Balrampur")) {
			return "BAL";

		} else if (subDistrict.equalsIgnoreCase("Sitapur")) {
			return "SI";

		} else if (subDistrict.equalsIgnoreCase("Kusmi")) {
			return "KM";

		} else if (subDistrict.equalsIgnoreCase("Ramanujganj")) {
			return "RM";

		} else if (subDistrict.equalsIgnoreCase("Manendragarh") || subDistrict.equalsIgnoreCase("Manedragarh")) {
			return "MN";
		} else if (subDistrict.equalsIgnoreCase("Baikunthpur")) {
			return "BK";

		} else if (subDistrict.equalsIgnoreCase("Bharatpur")) {
			return "BHT";

		} else if (subDistrict.equalsIgnoreCase("Malkharoda") || subDistrict.equalsIgnoreCase("MALKHAROUDA")) {
			return "ML";

		} else if (subDistrict.equalsIgnoreCase("Palmgarh") || subDistrict.equalsIgnoreCase("PAMGARH")) {
			return "PM";
		} else if (subDistrict.equalsIgnoreCase("Sakti")) {
			return "SK";

		} else if (subDistrict.equalsIgnoreCase("Dabhara") || subDistrict.equalsIgnoreCase("DABHRA")) {
			return "DB";

		} else if (subDistrict.equalsIgnoreCase("Champa")) {
			return "CA";

		} else if (subDistrict.equalsIgnoreCase("Janjgir")) {
			return "JN";

		} else if (subDistrict.equalsIgnoreCase("Jajaipur")) {
			return "JI";

		} else if (district.equalsIgnoreCase("JANJGIRCHAMPA") && subDistrict.equalsIgnoreCase("Nawagarh")) {
			return "NA";

		} else if (subDistrict.equalsIgnoreCase("Akaltara")) {
			return "AK";

		} else if (subDistrict.equalsIgnoreCase("Jagdalpur")) {
			return "JG";

		} else if (subDistrict.equalsIgnoreCase("Kondagaon")) {
			return "KN";

		} else if (subDistrict.equalsIgnoreCase("Kanker")) {
			return "KK";
		} else if (subDistrict.equalsIgnoreCase("Bhanupratapur")) {
			return "BN";

		} else if (subDistrict.equalsIgnoreCase("Pankhajur")) {
			return "PK";

		} else if (subDistrict.equalsIgnoreCase("Antagarh")) {
			return "AN";

		} else if (subDistrict.equalsIgnoreCase("Narayanpur")) {
			return "NR";

		} else if (subDistrict.equalsIgnoreCase("Dantewada")) {
			return "DW";

		} else if (subDistrict.equalsIgnoreCase("Bijapur")) {
			return "BJ";

		} else if (subDistrict.equalsIgnoreCase("Sukma")) {
			return "SM";

		} else if (subDistrict.equalsIgnoreCase("konta")) {
			return "KT";

		} else if (subDistrict.equalsIgnoreCase("Korba")) {
			return "KR";

		} else if (subDistrict.equalsIgnoreCase("Pali")) {
			return "PL";
		} else if (subDistrict.equalsIgnoreCase("Hardibazar")) {
			return "HA";

		} else if (subDistrict.equalsIgnoreCase("Katghora")) {
			return "KG";
		} else if (subDistrict.equalsIgnoreCase("Dhamtari")) {
			return "DT";
		} else if (subDistrict.equalsIgnoreCase("Kurud")) {
			return "KD";

		} else if (subDistrict.equalsIgnoreCase("Nagri")) {
			return "NG";

		} else if (subDistrict.equalsIgnoreCase("Gariyaband")) {
			return "GA";
		}

		else if (subDistrict.equalsIgnoreCase("Devbhog")) {
			return "DE";

		} else if (subDistrict.equalsIgnoreCase("Rajim")) {
			return "RJ";

		} else if (subDistrict.equalsIgnoreCase("Bilha")) {
			return "BL";

		} else if (subDistrict.equalsIgnoreCase("Pendraroad")) {
			return "PE";
		} else if (subDistrict.equalsIgnoreCase("Takhatpur")) {
			return "TA";

		} else if (subDistrict.equalsIgnoreCase("Gundardehi")) {
			return "GN";

		} else if (subDistrict.equalsIgnoreCase("Bemetara")) {
			return "BE";

		} else if (subDistrict.equalsIgnoreCase("Berla")) {
			return "BR";

		} else if (subDistrict.equalsIgnoreCase("Saja")) {
			return "SJ";
		} else if (district.equalsIgnoreCase("BEMETARA") && subDistrict.equalsIgnoreCase("Nawagarh")) {
			return "NW";

		} else if (subDistrict.equalsIgnoreCase("Raigarh")) {
			return "RI";

		} else if (subDistrict.equalsIgnoreCase("Dharmjaigarh")) {
			return "DJ";

		} else if (subDistrict.equalsIgnoreCase("Gharghora")) {
			return "GH";

		} else if (subDistrict.equalsIgnoreCase("Kharsiya")) {
			return "KS";

		} else if (subDistrict.equalsIgnoreCase("Saranggarh")) {
			return "SR";

		} else if (subDistrict.equalsIgnoreCase("Keshkal")) {
			return "KE";

		}

		else if (subDistrict.equalsIgnoreCase("Palari")) {
			return "PI";

		} else if (subDistrict.equalsIgnoreCase("Basna")) {
			return "BS";

		} else if (subDistrict.equalsIgnoreCase("Pithora")) {
			return "PH";

		} else if (subDistrict.equalsIgnoreCase("Gandi")) {
			return "GD";

		} else if (subDistrict.equalsIgnoreCase("Bodla")) {
			return "BO";

		}
		return "001";

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<String> getAllLotsNameByDistrictNameSubDistrict(String district, String subDistrict, String type) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		List<String> lotsFileIds = sessionFactory.getCurrentSession().createSQLQuery("select distinct(lotsFileId) FROM "
				+ district.trim() + "LotsFile where subDistrict='" + subDistrict + "'").list();
		return lotsFileIds;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<Map<String, String>> retrieveLotsNoWithQC(String district, String subDistrict, String page,
			boolean verifyPermission) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		// get All lots by district
		// List<String> allLots =
		// lotsDataService.getAllLotsNameByDistrictNameSubDistrict(district,
		// subDistrict, page);

		String sql = "select u FROM " + district.trim() + "LotsFile u where u.subDistrict='" + subDistrict + "'";

		List<CommonModelLotsFile> commonModelLotsFiles = sessionFactory.getCurrentSession().createQuery(sql).list();

		// @Update by Mitesh Client Reqiurement
		List<String> yearList = commonModelLotsFiles.stream().map(e -> e.getFromYear() + "-" + e.getToYear()).distinct()
				.collect(Collectors.toList());

		// @Update Preeti -> Client Requirement
		/*
		 * List<String> newAllLots=allLots.stream() .map(m -> m.split("-")[1])
		 * .distinct() .collect(Collectors.toList());
		 */

		Map<String, Map<String, Integer>> map = new HashMap<>();
		for (String lotsName : yearList) {
			Map<String, Integer> counts = new HashMap<String, Integer>();

			counts.put("totalFiles", 0);
			counts.put("totalApprove", 0);
			counts.put("totalReject", 0);
			counts.put("totalPending", 0);
			counts.put("totalBulkApprove", 0);

			for (CommonModelLotsFile lotsFile : commonModelLotsFiles) {
				if (lotsFile.getFromYear().contains(lotsName.split("-")[0])
						&& lotsFile.getToYear().contains(lotsName.split("-")[1])) {
					counts.put("totalFiles", counts.get("totalFiles") + 1);

					// count approve files
					if (lotsFile.getStatus() != null && lotsFile.getStatus().equalsIgnoreCase("A")) {
						if (lotsFile.getFromYear().contains(lotsName.split("-")[0])
								&& lotsFile.getToYear().contains(lotsName.split("-")[1])) {
							counts.put("totalBulkApprove", counts.get("totalBulkApprove") + 1);

						} else {
							counts.put("totalApprove", counts.get("totalApprove") + 1);
						}
					}
					// count reject files
					if (lotsFile.getStatus() != null && lotsFile.getStatus().equalsIgnoreCase("R"))
						counts.put("totalReject", counts.get("totalReject") + 1);
					// count pending files
					if (lotsFile.getStatus() != null && lotsFile.getStatus().equalsIgnoreCase("P"))
						counts.put("totalPending", counts.get("totalPending") + 1);

				}
			}
			map.put(lotsName, counts);
		}

		// merge the data
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();

		for (String lotsName : yearList) {
			Map<String, Integer> counts = map.get(lotsName);

			Integer totalFiles = counts.get("totalFiles");
			Integer totalApprove = counts.get("totalApprove");

			Integer totalReject = counts.get("totalReject");

			Integer totalPending = counts.get("totalPending");
			Integer totalBulkApprove = counts.get("totalBulkApprove");

			// System.out.println(Integer.compare(totalFiles, totalPending));
			if (totalFiles != 0) {
				// map the data whit there key
				Map<String, String> map1 = new HashMap<String, String>();
				map1.put("lotsNo", lotsName);
				map1.put("totalApprovedFilesCount", totalApprove.toString());
				map1.put("totalFilesCount", totalFiles.toString());
				map1.put("totalPendingFilesCount", totalPending.toString());
				map1.put("totalApprove", totalApprove.toString());
				map1.put("totalReject", totalReject.toString());
				map1.put("totalBulkApprove", totalBulkApprove.toString());

				// calculate QC of IGRS

				long totat70presentFilesCount = (totalFiles * 70) / 100;
				if (totat70presentFilesCount < (totalPending + totalApprove)) {
					totat70presentFilesCount = totalFiles;
				}

				float QCpercentage = (((float) totalApprove + (float) totalReject) * 100)
						/ (float) totat70presentFilesCount;

				map1.put("dataQCPercentge", String.valueOf(String.format("%.2f", QCpercentage)));
				// calculate QC by NEEL
				float neelQCpercentage = (((float) totalPending + (float) totalApprove) * 100) / (float) totalFiles;
				map1.put("neelQCpercentage", String.valueOf(String.format("%.2f", neelQCpercentage)));
				// find verify by for all lots name
				sql = "select distinct(verifiedBy) FROM " + district.trim() + "LotsFile where subDistrict='"
						+ subDistrict + "' and lotsFileId like '" + lotsName + "'";
				List<String> verifiedByList = sessionFactory.getCurrentSession().createSQLQuery(sql).list();
				String verifiedBy = verifiedByList
						.stream().filter(e -> (e != null && !e.equals("root") && !e.contains("Neel")
								&& !e.contains("NEEL") && !e.equals("-")))
						.map(Object::toString).distinct().collect(Collectors.joining(","));
				map1.put("verifiedBy", verifiedBy);

				// bulk QC file of SR
				float qcPercentageOfBulkIGRS = ((float) totalBulkApprove * 100) / (float) totat70presentFilesCount;
				map1.put("qcPercentageOfBulkIGRS", String.valueOf(String.format("%.2f", qcPercentageOfBulkIGRS)));

				if (verifyPermission)
					map1.put("BulkApproveButton", "1");

				// add data into list
				data.add(map1);
				//
			}
		}

		data.sort((e1, e2) -> {
			Integer firstObj = Integer.parseInt(e2.get("lotsNo").replaceAll("[^0-9]", ""));

			Integer secondObj = Integer.parseInt(e2.get("lotsNo").replaceAll("[^0-9]", ""));

			if (firstObj > secondObj) {
				return 1;
			}
			if (secondObj > firstObj) {
				return -1;
			} else {
				return 0;
			}
		});

		return data;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<String> fileListBylots(String district, String subDistrict, String lotsNumber, String status) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;
		// @Update Preeti -> Client Requirement
		String sql;
		if (status.equals("A")) {
			sql = "select fileId from " + district.trim() + "LotsFile where subDistrict='" + subDistrict
					+ "' and lotsFileId like '%" + lotsNumber + "%' and status='A'";
		} else {
			sql = "select fileId from " + district.trim() + "LotsFile where subDistrict='" + subDistrict
					+ "' and lotsFileId like '%" + lotsNumber + "%'";
		}

		return sessionFactory.getCurrentSession().createSQLQuery(sql).list();

	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String, String> retrieveQcOfLotsByLotName(String district, String subDistrict, String lotsNo) {

		Map<String, String> result = new HashMap<>();
		// @Update Preeti -> Client Requirement
		String sql = "select u.status,u.verifiedBy,u.fileId FROM " + district.trim()
				+ "LotsFile u where u.subDistrict='" + subDistrict + "' and u.lotsFileId like '%" + lotsNo + "%'";

		List<Object[]> commonModelLotsFiles = sessionFactory.getCurrentSession().createQuery(sql).list();

		// getting fileids
		List<String> volumes = new ArrayList<>();

		// Getting District spacial Code
		String districtSpacialCode = checkController.getSpacialCode(subDistrict, district);

		int totalFiles = commonModelLotsFiles.size();
		int statusA = 0;
		/* int statusP = 0; */
		int statusR = 0;
		int bulkApprove = 0;
		/*
		 * int statusNP = 0; int statusNR = 0;
		 */
		for (Object[] object : commonModelLotsFiles) {

			String status = (String) object[0];
			String volume = (String) object[2];
			String[] split = volume.split(districtSpacialCode);

			volumes.add(split[0]);

			if (status == null)
				continue;
			if (status.equalsIgnoreCase("A")) {
				String verifiedBy = (String) object[1];

				if (verifiedBy.contains("LotsApproved")) {
					bulkApprove++;
				} else
					statusA++;
			} else if (status.equalsIgnoreCase("R")) {
				statusR++;
			}

		}

		// remove duplicates
		Set<String> set = new HashSet<>(volumes);
		volumes.clear();
		volumes.addAll(set);

		int totalVolumesCount = volumes.size();

		/*
		 * //@Update Kamal -> Client Requiremnt String allFileId =
		 * fileId.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e
		 * + "'") .distinct().collect(Collectors.joining(",")); String query =
		 * "select count(distinct(u.volumeNo)) from " + district +
		 * " u where u.subDistrict='" + subDistrict + "' and  u.fileId IN ( " +
		 * allFileId + " )";
		 */

		/*
		 * int totalVolumes=((BigInteger)
		 * sessionFactory.getCurrentSession().createQuery(query).list()).intValue();
		 */

		result.put("totalVolumesCount", String.valueOf(totalVolumesCount));

		float qCpercentageOfIgrs = (((float) statusA + (float) statusR) * 100) / (float) totalFiles;
		result.put("dataQCPercentge", String.valueOf(String.format("%.2f", qCpercentageOfIgrs)));
		result.put("totalFilesCount", String.valueOf(totalFiles));

		float bulkQCPercentge = ((float) bulkApprove * 100) / (float) totalFiles;

		result.put("bulkQCPercentge", String.valueOf(String.format("%.2f", bulkQCPercentge)));

		return result;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Map<String, String>> getAllDestailsOfLotsByLotId(String district, String subDistrict, String lotId) {
		String sql = "select u.fileId, u.status FROM " + district.trim() + "LotsFile u where u.subDistrict='"
				+ subDistrict + "' and u.fromYear ='" + lotId.split("-")[0] + "' and  u.toYear='" + lotId.split("-")[1]
				+ "'";

		List<Object[]> listLotsTable = sessionFactory.getCurrentSession().createQuery(sql).list();

		String fileIds = listLotsTable.stream().filter(e -> e != null).map(e -> e[0]).map(Object::toString)
				.map(e -> "'" + e + "'").collect(Collectors.joining(","));

		sql = "select balod.fileId, balod.status, balod.page from " + district + " balod where balod.subDistrict='"
				+ subDistrict + "' and balod.fileId IN (" + fileIds + ")";

		List<Object[]> listMainTable = sessionFactory.getCurrentSession().createQuery(sql).list();

		List<Map<String, String>> result = new ArrayList<Map<String, String>>();

		for (Object[] data : listLotsTable) {
			Map<String, String> map = new HashMap<>();
			map.put("lotsId", lotId);

			Object[] findDataViaFileId = findDataViaFileId(listMainTable, String.valueOf(data[0]));
			map.put("fileId", String.valueOf(data[0]));
			map.put("lotsStatus", String.valueOf(data[1]));

			if (findDataViaFileId == null) {
				map.put("mainStatus", "Not found");
				map.put("pageStatus", "Not found");
			} else {
				map.put("mainStatus", String.valueOf(findDataViaFileId[1]));
				map.put("pageStatus", String.valueOf(findDataViaFileId[2]));
			}

			map.put("district", district);
			map.put("subDistrict", subDistrict);

			result.add(map);
		}

		return result;
	}

	private Object[] findDataViaFileId(List<Object[]> data, String fileId) {

		Object[] object = null;
		Iterator<Object[]> iterator = data.iterator();
		while (iterator.hasNext()) {
			Object[] next = iterator.next();
			String valueOf = String.valueOf(next[0]);
			if (valueOf.equalsIgnoreCase(fileId)) {
				object = next;
				iterator.remove();
				break;
			}
		}
		return object;
	}

	@Override
	public void updateFileIdStatusInMainLots(String district, String subDistrict, String uId,
			List<String> fileIdMainLotsWise) {

		String allFileId = fileIdMainLotsWise.stream().filter(e -> e != null).map(Object::toString)
				.map(e -> "'" + e + "'").distinct().collect(Collectors.joining(","));

		String sql = "update " + district.trim() + "LotsFile u SET u.status='A', u.verifiedBy='" + uId
				+ "-VolumeApproved'  WHERE  u.district='" + district + "' and u.fileId In(" + allFileId + ")";
		try {
			sessionFactory.getCurrentSession().createQuery(sql).executeUpdate();
		} catch (Exception ex) {
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CommonModal> getFileDetailsByFileId(String uId, List<String> fileIds, String district,
			String subDistrict) {

		String allFileId = fileIds.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));

		String sql = "";
		if (uId.equals("root"))
			sql = "select u from " + district + " u where u.subDistrict='" + subDistrict
					+ "' and u.status != 'A' and u.fileId IN ( " + allFileId + " )";
		else
			sql = "select u from " + district + " u where u.subDistrict='" + subDistrict
					+ "' and u.status='P' and u.page='NL' and u.fileId IN ( " + allFileId + " )";

		List<CommonModal> data = sessionFactory.getCurrentSession().createQuery(sql).list();

		return data;
	}

	@Override
	public Integer updateLotsFileStatus(String district, String SubDistrict, String Status, String fileId,
			String lotsFileId) {
		String query = "update " + district.trim() + "LotsFile set status='" + Status + "'  Where district= '"
				+ district.trim() + "' and subDistrict='" + SubDistrict.trim() + "' and fileId='" + fileId
				+ "'  and lotsFileId='" + lotsFileId + "'";
		int isUpdtaed = sessionFactory.getCurrentSession().createQuery(query).executeUpdate();
		return isUpdtaed;

	}

	@Override
	public String getStattusOfFileByFileIdAndDistrictAndSubDistrict(String district, String subDistrict,
			String lotsId) {

		String fromYear = lotsId.split("-")[0];
		String ToYear = lotsId.split("-")[1];

		String sql = "update " + district + "lotsfile b, " + district
				+ " b2  set b.status=b2.status, b.verifiedBy=b2.verifiedBy where b.fileID=b2.fileId and b.FromYear='"
				+ fromYear + "' and b.ToYear='" + ToYear + "'";
		int executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(sql).executeUpdate();
		return String.valueOf(executeUpdate);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<String> fileListBylots(String district, String subDistrict, String lotsNumber) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;
		String sql = "select fileId from " + district.trim() + "LotsFile where subDistrict='" + subDistrict
				+ "' and lotsFileId='" + lotsNumber + "'";
		return sessionFactory.getCurrentSession().createSQLQuery(sql).list();

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<String> getFileDetailsByYears(String district, String subDistrict, String lotsNum, String status) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;
		// @Update Preeti -> Client Requirement

		String[] lotsNumArray = lotsNum.split("(?<=\\G.{4})");
		List<String> result = new ArrayList<>();
		String sql;
		if (status.equals("A")) {
			sql = "select min(volumeNo),max(volumeNo) from " + district.trim() + " where subDistrict='" + subDistrict
					+ "' and   ( str_to_date(dateofregistration,'%d-%m-%Y') between '" + lotsNumArray[0]
					+ "-04-01' and  '" + lotsNumArray[1] + "-03-31')  and status='A'";
		} else {
			sql = "select min(volumeNo),max(volumeNo) from " + district.trim() + " where subDistrict='" + subDistrict
					+ "' and   ( str_to_date(dateofregistration,'%d-%m-%Y') between '" + lotsNumArray[0]
					+ "-04-01' and  '" + lotsNumArray[1] + "-03-31')";
		}

		List<Object[]> records = sessionFactory.getCurrentSession().createSQLQuery(sql).list();
		if (!records.isEmpty()) {
			for (Object[] obj : records) {
				if (Objects.nonNull(obj)) {
					result.add(obj[0].toString());
					result.add(obj[1].toString());
				}
			}
		}
		return result;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<VolumeDetails> getVolumeDestailsByVolume(String district, String subDistrict, List<String> volumeList,
			String status) {

		List<VolumeDetails> volumeDetailsList = new ArrayList<VolumeDetails>();

		if (!volumeList.isEmpty()) {
			String fromVolume = volumeList.get(0);
			String toVolume = volumeList.get(1);

			List<Object[]> list;
			if (status.equalsIgnoreCase("A")) {
				String sql = "SELECT b.volumeNo,b.status,b.page,count(b.sno) FROM " + district
						+ " b where b.subDistrict='" + subDistrict
						+ "' and b.status='A' and  (b.volumeNo BETWEEN convert('" + fromVolume
						+ "', unsigned) AND convert('" + toVolume
						+ "', unsigned))  group by b.volumeNo,b.status,b.page";

				list = sessionFactory.getCurrentSession().createQuery(sql).list();

			} else {

				String sql = "SELECT b.volumeNo,b.status,b.page,count(b.sno) FROM " + district
						+ " b where b.subDistrict='" + subDistrict + "' and (b.volumeNo BETWEEN convert('" + fromVolume
						+ "', unsigned) AND convert('" + toVolume
						+ "', unsigned))  group by b.volumeNo,b.status,b.page";
				// select volumeno,status,page ,count(Sno) from Bilaspur where
				// subdistrict="Bilaspur_Sr1-Sr2-Sr3" and (volumeNo BETWEEN convert('22659' ,
				// unsigned) AND convert('29337', unsigned)) group by VolumeNo , Status , page;
				list = sessionFactory.getCurrentSession().createQuery(sql).list();
			}

			if (list == null || list.isEmpty())
				return volumeDetailsList;

			List<String> uniqueVolume = list.stream().filter(e -> e != null).map(e -> e[0]).map(Object::toString)
					.distinct().collect(Collectors.toList());

			for (String volume : uniqueVolume) {
				//
				int other = 0;
				int ACount = 0;
				int PCount = 0;
				int RCount = 0;
				int NRCount = 0;
				int NPCount = 0;

				// count data

				for (Iterator<Object[]> iterator = list.iterator(); iterator.hasNext();) {
					Object[] object = iterator.next();

					String volumeNo = String.valueOf(object[0]);
					String statuss = String.valueOf(object[1]);
					String page = String.valueOf(object[2]);
					String count = String.valueOf(object[3]);

					if (volume.equalsIgnoreCase(volumeNo)) {

						switch (statuss) {
						case "A":
							try {
								ACount = ACount + Integer.parseInt(count);
							} catch (NumberFormatException exception) {
								System.err.println("Error : " + exception.getMessage());
							}
							break;
						case "P":
							try {

								int tempCount = Integer.parseInt(count);
								if (page.equalsIgnoreCase("NL"))
									PCount = PCount + tempCount;
								else
									other = other + tempCount;

							} catch (NumberFormatException exception) {
								System.err.println("Error : " + exception.getMessage());
							}
							break;
						case "R":
							try {
								RCount = RCount + Integer.parseInt(count);
							} catch (NumberFormatException exception) {
								System.err.println("Error : " + exception.getMessage());
							}
							break;
						case "NP":
							try {
								NPCount = NPCount + Integer.parseInt(count);
							} catch (NumberFormatException exception) {
								System.err.println("Error : " + exception.getMessage());
							}
							break;
						case "NR":
							try {
								NRCount = NRCount + Integer.parseInt(count);
							} catch (NumberFormatException exception) {
								System.err.println("Error : " + exception.getMessage());
							}
							break;
						default:

							try {
								other = other + Integer.parseInt(count);
							} catch (NumberFormatException exception) {
								System.err.println("Error : " + exception.getMessage());
							}
							break;
						}

						// remove current object
						iterator.remove();

					} // if close
				} // count for loop close

				VolumeDetails details = new VolumeDetails(volume);
				details.setACount(ACount);
				details.setPCount(PCount);
				details.setRCount(RCount);
				details.setNPCount(NPCount);
				details.setNRCount(NRCount);
				details.setTotalFiles(ACount + PCount + RCount + NPCount + NRCount + other);
				volumeDetailsList.add(details);

			} // volume for loop close
				// sort the data
			volumeDetailsList.sort(Comparator.comparing(VolumeDetails::getVolumeAsInteger));

		}
		return volumeDetailsList;
	}

}

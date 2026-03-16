package com.ak.daos;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;

import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.beans.UserVerifyBean;
import com.ak.modals.Balod;
import com.ak.modals.CommonModal;
import com.ak.modals.DocumentReject;
import com.upload.modals.UploadLog;
import com.verify.modals.DataVerifyRejectTrack;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;
import com.verify.service.DataVerifyUserService;

/*For Upload Data Form Module - 22-11-2021*/

@Repository("dataVerifyDao")
@Transactional
@SuppressWarnings({ "rawtypes", "unchecked" })
public class DataVerifyDaoImpl implements DataVerifyDao {

	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Autowired
	private DataVerifyUserService dataVerifyUserService;

	private Session session1;

	@Override
	public void insertVerifyLogs(String userId, String activity, String fileId, HttpServletRequest request) {
		VerifyLog log = new VerifyLog(userId, activity, request);
		log.setFileId(fileId);
		sessionFactory.getCurrentSession().save(log);
	}

	@Override
	public ArrayList<String> getAllDistricts(String uId) {
		ArrayList<String> district = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select district From QCUserDistrict where userId='" + uId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			district.add((String) it.next());
		return district;
	}

	@Override
	public String getUploadHelp(String help, String key, String value, String userId) {

		session1 = sessionFactory.getCurrentSession();
		String helpBox = "", q = null;

		if (help.equals("getUser")) {
			for (String subDistrict : value.split(",")) {
				String[] subDistricts = subDistrict.split("\\(");
				// For all userId
				q = "Select userId from QCUserDistrict  where subDistrict='" + subDistricts[0] + "'";
				List<String> list = session1.createSQLQuery(q).list();
				Collections.sort(list);
				for (Iterator it = list.iterator(); it.hasNext();) {
					helpBox = helpBox + (String) it.next() + "(" + subDistricts[0] + ")<@>";
				}
			}
			return helpBox;
		} else if (help.equals("getSubDistrict")) {

			String subDistrict = "";
			q = "select d.subDistrict from QCUserDistrict d where d.district='" + value + "' and d.userId='" + userId
					+ "'";
			List<String> list = session1.createQuery(q).list();
			for (String subDistrict1 : list) {
				subDistrict = subDistrict + subDistrict1 + "<@>";
			}
			return subDistrict;
		}

		return q;

	}

	@Override
	public void insertOrUpdateUser(VerifyUsers qCUsers) {
		sessionFactory.getCurrentSession().saveOrUpdate(qCUsers);

	}

	@Override
	public String authQCUser(String userId, String password) {
		String flage = "Null";
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"Select disable from VerifyUsers where userId='" + userId + "' and password='" + password + "'")
				.list().iterator(); it.hasNext();) {
			if ((Boolean) it.next())
				flage = "Disabled";
			else
				flage = "Success";
		}
		return flage;
	}

	@Override
	public UserVerifyBean getQCUserBean(String userId) {
		UserVerifyBean uBean = new UserVerifyBean();
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From VerifyUsers user where user.userId='" + userId + "'").list().iterator(); it
						.hasNext();) {
			VerifyUsers user = (VerifyUsers) it.next();
			uBean.setUserId(user.getUserId());
			uBean.setUserType(user.getUserType());
		}
		return uBean;
	}

	@Override
	public boolean isQCUserIdExists(String userId) {

		if (!sessionFactory.getCurrentSession()
				.createSQLQuery("Select sno from VerifyUsers where userId='" + userId + "'").list().isEmpty())
			return true;
		return false;
	}

	public <E extends CommonModal> List<Map<String, String>> getAllDataByDistrictAndsubDistrict(String district,
			String subDistrict, String status) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		List<E> allData = sessionFactory.getCurrentSession()
				.createQuery("select data from " + district + " data where data.subDistrict='" + subDistrict
						+ "' and (data.status='" + status + "') and LENGTH(Location)>2 ORDER BY status ASC")
				.setMaxResults(200).list();

		List<Map<String, String>> list = new ArrayList<>();

		for (E b : allData) {
			Map<String, String> map = new HashMap<>();
			map.put("fileId", b.getFileId());
			map.put("sno", String.valueOf(b.getSno()));
			map.put("district", b.getDistrict());
			map.put("subDistrict", b.getSubDistrict());
			map.put("status", b.getStatus());
			list.add(map);
		}
		return list;

	}

	@Override
	public void insertOrUpdateQCUserDistrict(QCUserDistrict qCUserDistrict) {
		sessionFactory.getCurrentSession().saveOrUpdate(qCUserDistrict);
	}

	@Override
	public ArrayList<VerifyUsers> getAllVerifyUser() {
		ArrayList<VerifyUsers> records = new ArrayList<VerifyUsers>();
		String q1 = "From VerifyUsers r";

		List list1 = sessionFactory.getCurrentSession().createQuery(q1).list();
		for (Iterator it = list1.iterator(); it.hasNext();) {
			records.add((VerifyUsers) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Map<String, String>> getAllPendingDistrictsWithAssignUser(String district, String subDistrict,
			String userId) {

		ArrayList<Map<String, String>> data = new ArrayList<>();

		Map<String, String> map = new HashMap<String, String>();

		BigInteger totalData = getCountPendingFileWithSubDistrict(district, subDistrict);
		map.put("districtName", district);
		map.put("subDistrictName", subDistrict);
		map.put("userId", userId);
		map.put("totalData", totalData.toString());
		data.add(map);

		return data;

	}

	private BigInteger getCountPendingFileWithSubDistrict(String district, String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
				"select count(*) from " + district + " where SubDistrict='" + subDistrict + "' and status='NP';").list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	@Override
	public List<Map<String, String>> getVerifyUserDetails(String district, String subDistrict, String userId) {

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		if (userId.contains("(")) {
			userId = userId.substring(0, userId.lastIndexOf("("));
		}

		// update by ankush on 16-12-2021

		String query = "select d from VerifyLog d where d.userId='" + userId + "' and d.activity like '%" + district
				+ "%' and d.activity like '%" + subDistrict + "%'";

		List<VerifyLog> list = sessionFactory.getCurrentSession().createQuery(query).list();

		// getAll date
		ArrayList<String> dateList = new ArrayList<>();
		for (VerifyLog data : list) {
			if (data.getActivity().contains("Rejected by") || data.getActivity().contains("Approve by")) {
				String verifiedDate = data.getDate();
				if (!dateList.contains(verifiedDate)) {
					dateList.add(verifiedDate);
				}
			}
		}

		List<Map<String, String>> allData = new ArrayList<Map<String, String>>();

		for (String date : dateList) {
			int neelApprove = 0;
			int neelReject = 0;
			Map<String, String> map = new HashMap<>();
			for (VerifyLog data : list) {
				String verifiedDate = data.getDate();
				if (date.equalsIgnoreCase(verifiedDate))
					if (data.getActivity().contains("Approve by"))
						neelApprove++;
					else if (data.getActivity().contains("Rejected by"))
						neelReject++;

			}

			map.put("neelApprove", String.valueOf(neelApprove));
			map.put("neelReject", String.valueOf(neelReject));
			map.put("date", date);
			allData.add(map);
		}

		return allData;
	}

	/*
	 * Author:- kamal date:-08/12/2021
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<UploadLog> retrieveLogsAsLimitForQC(String user1, int i) {
		return sessionFactory.getCurrentSession().createQuery("From VerifyLog log where log.userId='" + user1 + "'")
				.setMaxResults(i).list();

	}

	/*
	 * Author:- kamal date:-08/12/2021
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<UploadLog> retrieveLogsByDateForQcUser(String user1, String fromDate, String toDate) {
		String query = "from VerifyLog log where log.userId='" + user1
				+ "' and STR_TO_DATE(log.date,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate + "'";

		return sessionFactory.getCurrentSession().createQuery(query).list();
	}

	@Override
	public ArrayList<VerifyLog> retrieveLogsByDocForQcUser(String district, String subDistrict, String fileNo) {
		String SubDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		ArrayList<VerifyLog> logs = new ArrayList<VerifyLog>();
		String q = null;

		q = "From VerifyLog log where (log.activity LIKE '%" + district + "%') and  (log.activity LIKE '%" + SubDistrict
				+ "%') and (log.fileId LIKE '%" + fileNo + "%')";
		q = q + " order by sno desc";
		List list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(100).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			logs.add((VerifyLog) it.next());
		return logs;
	}

	@Override
	public void deleteVerifyUser(String userId, String disable) {
		sessionFactory.getCurrentSession()
				.createQuery("update VerifyUsers set disable=" + disable + " where userId='" + userId + "'")
				.executeUpdate();
	}

	@SuppressWarnings("unchecked")
	@Override
	public void dataVerifyRejectTrack(String[] columnName, String[] columnValue, String columnId,
			DocumentReject documentReject) {
		List<DataVerifyRejectTrack> list = new ArrayList<DataVerifyRejectTrack>();

		ArrayList<CommonModal> modal = (ArrayList<CommonModal>) sessionFactory.getCurrentSession()
				.createQuery("select d from " + documentReject.getDistrict() + " d where d.fileId='"
						+ documentReject.getFileNum() + "'")
				.list();

		if (modal.isEmpty()) {
			throw new RuntimeException("File Details not found in Main DB");
		}
		for (int i = 0; i < columnName.length; i++) {
			DataVerifyRejectTrack rejectTrack = new DataVerifyRejectTrack();
			rejectTrack.setFileId(documentReject.getFileNum());
			rejectTrack.setColumnName(columnName[i]);

			if (columnName[i].contains("khasra") || columnName[i].contains("pan"))
				rejectTrack.setColumnValue(columnValue[i].replaceAll(";", ","));
			else
				rejectTrack.setColumnValue(columnValue[i]);
			rejectTrack.setDistrict(documentReject.getDistrict());
			rejectTrack.setRejectBy(documentReject.getUserId());
			rejectTrack.setSubDistrict(modal.get(0).getSubDistrict());
			rejectTrack.setUploadedBy(modal.get(0).getUploadedBy());
			rejectTrack.setColumnId(columnId.split(",")[i].replace(";", ","));
			list.add(rejectTrack);
		}

		list.forEach(data -> {
			dataVerifyUserService.saveDataVerifyRejectTrack(data);
		});
	}

	@Override
	public List<String> getDataVerifyRejectTrackByDistrictAndSubDistrict(String district, String subDistrict,
			String fileId) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		List<DataVerifyRejectTrack> list = this.dataVerifyUserService
				.findRejectTrackByDistrictAndSubDistrictFileId(district, subDistrict, fileId);

		/*
		 * List<DataVerifyRejectTrack> list = sessionFactory.getCurrentSession()
		 * .createQuery("select d from DataVerifyRejectTrack d where d.district='" +
		 * district + "' and d.subDistrict='" + subDistrict + "' and d.fileId='" +
		 * fileId + "'") .list();
		 */

		ArrayList<String> columnIdList = new ArrayList<>();
		list.forEach(data -> {
			if (!columnIdList.contains(data.getColumnName())) {
				columnIdList.add(data.getColumnId());
			}
		});
		return columnIdList;
	}

	@Override
	public String updateRejectTrack(Balod balod) {

		String district = balod.getDistrict();
		String subDistrict = balod.getSubDistrict();
		String fileId = balod.getFileId();

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		/*
		 * List<DataVerifyRejectTrack> list = sessionFactory.getCurrentSession()
		 * .createQuery("select d from DataVerifyRejectTrack d where d.district='" +
		 * district + "' and d.subDistrict='" + subDistrict + "' and d.fileId='" +
		 * fileId + "'") .list();
		 */

		List<DataVerifyRejectTrack> list = this.dataVerifyUserService
				.findRejectTrackByDistrictAndSubDistrictFileId(district, subDistrict, fileId);

		for (DataVerifyRejectTrack data : list) {
			String columnName = data.getColumnName();
			if (columnName.contains("aadhar")) {
				columnName = columnName.replace("aadhar", "panNo");
			}
			String columnValue = data.getColumnValue();

			String columnId = data.getColumnId();

			try {
				Field field = balod.getClass().getDeclaredField(columnName);
				field.setAccessible(true);
				String updatedValue = (String) field.get(balod);

				if (columnId.contains("_")) {
					columnId = columnId.substring(columnId.indexOf("_") + 1);
				}

				int index;
				try {
					index = Integer.parseInt(columnId);
				} catch (NumberFormatException ex) {
					index = 0;
				}

				if (columnName.contains("khasra")) {
					if (!updatedValue.equals(columnValue)) {
						this.dataVerifyUserService.deleteRejectTrack(data);
						// sessionFactory.getCurrentSession().delete(data);
					}
				} else if (columnName.contains("panNo")) {
					/* if (tempColumbnId.contains("adhaar")) { */
					boolean flg = true;
					inner: for (String str : updatedValue.split(",")) {
						if (str.equals(columnValue)) {
							flg = false;
							break inner;
						}
					}
					if (flg) {
						this.dataVerifyUserService.deleteRejectTrack(data);

						// sessionFactory.getCurrentSession().delete(data);
					}
					/*
					 * else if ((columnValue.equals("")) || updatedValue.equals(columnValue) ||
					 * !updatedValue.contains(columnValue)) {
					 * sessionFactory.getCurrentSession().delete(data); }
					 */

				} else {
					updatedValue = updatedValue.split(",")[index];
					if (!columnValue.equals(updatedValue)) {
						this.dataVerifyUserService.deleteRejectTrack(data);
						// sessionFactory.getCurrentSession().delete(data);
					}
				}

			} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException
					| ArrayIndexOutOfBoundsException e) {
				e.printStackTrace();
			} catch (Exception e) {

			}

		}

		/*
		 * List<DataVerifyRejectTrack> list1 = sessionFactory.getCurrentSession()
		 * .createQuery("select d from DataVerifyRejectTrack d where d.district='" +
		 * district + "' and d.subDistrict='" + subDistrict + "' and d.fileId='" +
		 * fileId + "'") .list();
		 */
		
		List<DataVerifyRejectTrack> list1 = this.dataVerifyUserService
				.findRejectTrackByDistrictAndSubDistrictFileId(district, subDistrict, fileId);

		if (list1 == null || list1.isEmpty() || list.size() == 0) {
			return "NP";
		}

		return "NR";
	}

	@Override
	public ArrayList<String> getSubDistrictOfVerifyUserByUId(String uId) {
		ArrayList<String> subDistrict = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select subDistrict From QCUserDistrict where userId='" + uId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subDistrict.add((String) it.next());
		return subDistrict;
	}

	@Override
	public <S extends CommonModal> void trackUpdateForVerifyUser(Balod balod, String uid) {
		try {
			// get old data from database
			S oldEntity = (S) sessionFactory.getCurrentSession()
					.createQuery("from " + balod.getDistrict() + " d  where d.sno='" + balod.getSno() + "'")
					.uniqueResult();

			// track update
			dataVerifyUserService.trackUpdateColumn(balod, oldEntity, uid);
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		}

	}

	// for track update column
	// first object have updated value and 2nd object have old value
	private <S extends CommonModal> void trackUpdateColumn(S entity, S oldEntity, String userId)
			throws IllegalArgumentException, IllegalAccessException {

		// remove extra coma's from old values
		Field[] declaredFields1 = oldEntity.getClass().getDeclaredFields();

		for (Field field : declaredFields1) {
			field.setAccessible(true);
			if (!(field.getType().isAssignableFrom(String.class)))
				continue;

			String name = field.getName();

			String defaultValue = name.contains("Hindi") ? "??" : "NA";
			/* String defaultValue = " "; */

			field.set(oldEntity,
					removeExtraComa(field.get(oldEntity) != null ? (String) field.get(oldEntity) : defaultValue));

		}

		// track update
		String activity = "";
		Field[] declaredFields = entity.getClass().getDeclaredFields();

		int newParty1Count = 0;
		int newParty2Count = 0;
		// add new Party count logic
		newParty1Count = entity.getPartyName1().split(",").length - oldEntity.getPartyName1().split(",").length;
		newParty2Count = entity.getPartyName2().split(",").length - oldEntity.getPartyName2().split(",").length;

		// track update logic
		for (Field field : declaredFields) {

			field.setAccessible(true);
			if (!(field.getType().isAssignableFrom(String.class)))
				continue;
			String name = field.getName();

			if (name.equalsIgnoreCase("page") || name.equalsIgnoreCase("fromRegistrationDate")
					|| name.equalsIgnoreCase("toRegistrationDate") || name.equalsIgnoreCase("trackUpdateRequest")) {
				continue;
			}
			try {
				Field oldField = oldEntity.getClass().getDeclaredField(name);
				oldField.setAccessible(true);
				String newValue = (String) field.get(entity);
				String oldValue = (String) oldField.get(oldEntity);

				if (name.contains("1")) {
					// execute for party-2 details
					if (name.contains("address") && name.contains("Hindi"))
						// skip these column for party-1
						continue;

					String[] newValuesArray = newValue.split(",");

					for (int i = 0; i < newValuesArray.length - newParty1Count; i++) {

						String oldValue1 = getValueFromArray(oldValue.split(","), i, name.contains("Hindi")).trim();
						activity = newValuesArray[i].trim().equalsIgnoreCase(oldValue1.trim()) ? activity
								: activity + " " + name + "_" + i + " : " + oldValue1.trim() + " => "
										+ newValuesArray[i] + "@";
					}
				}

				else if (name.contains("2")) {
					// execute for party-2 details
					if (name.contains("address") && name.contains("Hindi"))
						// skip these column for party-2
						continue;

					String[] newValuesArray = newValue.split(",");

					for (int i = 0; i < newValuesArray.length - newParty2Count; i++) {

						String oldValue1 = getValueFromArray(oldValue.split(","), i, name.contains("Hindi")).trim();
						activity = newValuesArray[i].trim().equalsIgnoreCase(oldValue1.trim()) ? activity
								: activity + " " + name + "_" + i + " : " + oldValue1.trim() + " => "
										+ newValuesArray[i] + "@";
					}
				} else {
					if (name.contains("verified") || name.contains("status") || name.equalsIgnoreCase("page")
							|| name.equalsIgnoreCase("mobileVerifyUserId"))
						// skip these column
						continue;
					else
						// execute for deed details and property details
						activity = newValue.trim().equalsIgnoreCase(oldValue.trim()) ? activity
								: activity + " " + name + " : " + oldValue.trim() + " => " + newValue.trim() + "@";
				}

			} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
				e.printStackTrace();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		} // stop loop

		// save update track log's
		if (activity.length() > 1) {
			UpdateTrackLogs logs = new UpdateTrackLogs();
			logs.setFileId(entity.getFileId());
			logs.setUserId(userId);

			String tempActivity = " Add new Party Details, ";
			if (newParty1Count > 0)
				tempActivity += " Party-1 => " + newParty1Count + ", ";
			if (newParty2Count > 0)
				tempActivity += " Party-2 => " + newParty2Count;

			if (newParty1Count > 0 || newParty2Count > 0)
				logs.setActivity("Update Column :: " + activity + tempActivity);
			else
				logs.setActivity("Update Column :: " + activity);

			logs.setDistrict(entity.getDistrict());
			logs.setSubDistrict(entity.getSubDistrict());
			// save update log into database
			sessionFactory.getCurrentSession().save(logs);

		} else if (newParty1Count > 0 || newParty2Count > 0) {
			UpdateTrackLogs logs = new UpdateTrackLogs();
			logs.setFileId(entity.getFileId());
			logs.setUserId(userId);

			String tempActivity = " Add new Party Details, ";
			if (newParty1Count > 0)
				tempActivity += " Party-1 => " + newParty1Count + ", ";
			if (newParty2Count > 0)
				tempActivity += " Party-2 => " + newParty2Count;

			logs.setActivity(tempActivity);

			logs.setDistrict(entity.getDistrict());
			logs.setSubDistrict(entity.getSubDistrict());
			// save update log into database
			sessionFactory.getCurrentSession().save(logs);
		}
	}

	// create by ankush on 26-04-2022
	// api note get last party details value for update track
	private String getValueFromArray(String[] array, int index, boolean isHindi) {
		try {
			if (array[index].equalsIgnoreCase("@"))
				return getValueFromArray(array, index - 1, isHindi);
			return array[index].trim();
		} catch (ArrayIndexOutOfBoundsException ex) {
			// return isHindi ? "??" : "NA";
			// last value
			return getValueFromArray(array, index - 1, isHindi);
		}
	}

	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsAsLimitForQC(String user1, int limit) {
		return sessionFactory.getCurrentSession()
				.createQuery("From UpdateTrackLogs log where log.userId='" + user1 + "'").setMaxResults(limit).list();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsByDateForQcUser(String user1, String fromDate, String toDate) {
		String query = "from UpdateTrackLogs log where log.userId='" + user1
				+ "' and STR_TO_DATE(log.date,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate + "'";

		return sessionFactory.getCurrentSession().createQuery(query).list();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsByDocForQcUser(String district, String subDistrict, String fileNo) {
		subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		String q = null;

		q = "From UpdateTrackLogs log where log.fileId='" + fileNo + "' and log.district='" + district
				+ "' and log.subDistrict='" + subDistrict + "'";
		q = q + " order by sno desc";
		return sessionFactory.getCurrentSession().createQuery(q).setMaxResults(100).list();

	}

	@Override
	public Long verifyUserWorkPerDay(String district, String timeStamp, String subDistrict, String userId) {
		String q = "select count(*) from VerifyLog d where d.userId='" + userId + "' and (d.activity like '%" + district
				+ "%' and d.activity like '%" + subDistrict
				+ "%') and (d.activity like '%Approve%' or d.activity like '%Reject%') and d.date='" + timeStamp + "'";
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			return (Long) it.next();
		return null;
	}

	@Override
	public VerifyUsers verifyUserDetail(String sno) {

		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From VerifyUsers user where user.sno='" + sno + "'").list().iterator(); it.hasNext();)
			return (VerifyUsers) it.next();
		return null;

	}

	/*
	 * @Override public void deleteUserbyId( String userId) { SQLQuery query =
	 * sessionFactory.getCurrentSession()
	 * .createSQLQuery("DELETE FROM qcuserdistrict WHERE userId='" + userId + "';");
	 * query.executeUpdate(); }
	 */

	/*
	 * Update:-kamal Date:-01/02/2022 Api Note:-this method is used for getting
	 * Reject files of Status R and NR
	 * 
	 */
	@Override
	public <E extends CommonModal> List<Map<String, String>> getAllDataByDistrictAndsubDistrictForReject(
			String district, String subDistrict, String reject) {

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));

		List<E> allData = sessionFactory.getCurrentSession()
				.createQuery("select data from " + district + " data where data.subDistrict='" + subDistrict
						+ "' and (data.status like'%" + reject + "%') and LENGTH(Location)>2 ORDER BY status ASC")
				.setMaxResults(1000).list();

		List<Map<String, String>> list = new ArrayList<>();

		for (E b : allData) {
			Map<String, String> map = new HashMap<>();
			map.put("fileId", b.getFileId());
			map.put("sno", String.valueOf(b.getSno()));
			map.put("district", b.getDistrict());
			map.put("subDistrict", b.getSubDistrict());
			map.put("status", b.getStatus());
			list.add(map);
		}
		return list;

	}

	@Override
	public void deleteUserbyIdForQc(String userId) {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("DELETE FROM VerifyUsers WHERE userId='" + userId + "';");
		query.executeUpdate();
	}

	@Override
	public void deleteUserFromQcUserDistrict(String uName) {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("DELETE FROM QCUserDistrict WHERE userId='" + uName + "';");
		query.executeUpdate();

	}

	@Override
	public void setIncorrectDataPermission(boolean setIncorrectDataPermission, String uName) {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("UPDATE VerifyUsers SET IncorrectData=1 WHERE userId='" + uName + "';");
		query.executeUpdate();
	}

	@Override
	public boolean checkIncorrectDataPermission(String uId) {
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select IncorrectData from VerifyUsers where userId='" + uId + "';").list();
		boolean test = (boolean) list.get(0);
		if (test) {
			return true;
		} else
			return false;
	}

	// remove extra Coma's create by ankush
	private String removeExtraComa(String value) {

		// remove extra space
		while (value.contains("\\s+"))
			value = value.replaceAll("\\s+", " ");

		// remove extra comma
		while (value.contains(",,"))
			value = value.replaceAll(",,", ",");

		while (value.contains(", ,"))
			value = value.replaceAll(", ,", ",");
		// remove first comma
		value = value.startsWith(",") ? value.substring(1) : value;

		// remove last comma
		value = value.endsWith(",") ? value.substring(0, value.length() - 1) : value;
		return value.trim();
	}

	@Override
	public String getVerifyUserHelp() {
		session = sessionFactory.getCurrentSession();
		String helpBox = "", q = null;
		
				q = "SELECT distinct(userid) from verifyusers";
					for (Iterator it1 = session.createSQLQuery(q).list().iterator(); it1.hasNext();) {
						helpBox = helpBox + (String) it1.next() + "<@>";
				}
				return helpBox;
	}

	@Override
	public List<HashMap<String, String>> getVerifyUsersWorkReport(String[] verifyUserid, String month) {
		
		List<String> asList = Arrays.asList(verifyUserid);
		List<HashMap<String, String>> mapList = new ArrayList<HashMap<String, String>>();
		int approve = 0;
		int reject = 0;
		
		String allverifyUserid = asList.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));
		
		try {
			
				
			String query = "SELECT Activity FROM verifylog where (Activity like '%Approve by%' or Activity like '%Rejected by%') and date like '%"+month+"' and UserId IN (" + allverifyUserid + ")" ;

				List<String> list = sessionFactory.getCurrentSession().createSQLQuery(query).list();
				if (!list.isEmpty()) {
					for (String data : list) {

						if (data.contains("Approve by")) {
							++approve;
						} else if (data.contains("Rejected by")) {
							++reject;
						}

					}
					
					HashMap<String, String> map = new HashMap<String, String>();
					map.put("Approved",approve + "" );
					map.put("Reject", reject + "");
					map.put("Total", reject + approve + "");
					mapList.add(map);
				}

			
		} catch (Exception e) {
			System.out.println(e);

		}
		return mapList;
	}
}
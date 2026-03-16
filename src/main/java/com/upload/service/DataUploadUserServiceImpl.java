package com.upload.service;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.ak.beans.UserUploadBean;
import com.ak.services.CommonService;
import com.ak.services.DataEntryService;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUserDistrict;
import com.upload.modals.UploadUsers;
import com.upload.repository.DataEntryRepository;
import com.upload.repository.UploadLogRepository;
import com.upload.repository.UploadUserDistrictRepository;
import com.upload.repository.UploadUserRepository;

@Service("DataUploadUserService")
@EnableTransactionManagement
public class DataUploadUserServiceImpl implements DataUploadUserService {

	@Autowired
	private UploadLogRepository uploadLogRepository;

	@Autowired
	private UploadUserRepository uploadUserRepository;

	@Autowired
	private DataEntryRepository dataEntryRepository;
	@Autowired
	private UploadUserDistrictRepository uploadUserDistrictRepository;

	@Autowired
	private CommonService commonService;

	@Autowired
	private DataEntryService dataEntryService;

	@Override
	public List<UploadLog> retrieveLogsByDate(String user1, String fromDate, String toDate) {
		return uploadLogRepository.findByUserIdAndFromDateAndToDate(user1, fromDate, toDate);
	}

	@Override
	public boolean isUploadUserIdExists(String userId) {
		return uploadUserRepository.existsByUserId(userId);
	}

	@Override
	public void insertOrUpdateUser(UploadUsers uploadUser) {
		uploadUserRepository.save(uploadUser);
	}

	@Override
	public void insertOrUpdateUploadUserDistrict(UploadUserDistrict uploadUserDistrict) {
		uploadUserDistrictRepository.save(uploadUserDistrict);
	}

	@Override
	public void insertUploadLogs(String uId, String activity, String assignUser, String fileId,
			HttpServletRequest request) {
		UploadLog log = new UploadLog(uId, activity, assignUser, fileId, request);
		uploadLogRepository.save(log);
	}

	@Override
	public List<UploadLog> retrieveLogsByDoc(String district, String subDistrict, String fileId) {
		String districtLike = "%" + district + "%";
		if(subDistrict.contains("("))
		subDistrict=subDistrict.substring(0,subDistrict.lastIndexOf("("));
	
		String subDistrictLike = "%" + subDistrict + "%";
		String fileIdLike = "%" + fileId + "%";
		return uploadLogRepository.findByActivityLike(districtLike + subDistrictLike + fileIdLike);
	}

	@Override
	public List<String> getAllDistricts(String uId) {

		return uploadUserDistrictRepository.findAllDistrictByUserId(uId);
	}

	@Override
	public List<UploadLog> retrieveLogsAsLimit(String userId, int i) {
		return uploadLogRepository.findTop500ByUserId(userId);
	}

	@Override
	public String getUploadHelp(String help, String key, String value, String userId) {
		String helpBox = userId + "<@>";

		for (String subDistrict : value.split(",")) {
			String[] subDistricts = subDistrict.split("\\(");
			// For all userId
			List<UploadUserDistrict> list = uploadUserDistrictRepository.findAllUserIdBySubDistrict(subDistricts[0]);
			
			List<String> userList = list.stream()
				    .map(UploadUserDistrict::getUserId)
				    .collect(Collectors.toList());
			Collections.sort(userList);
			
			for (Iterator<String> it = userList.iterator(); it.hasNext();) {
				helpBox = helpBox + it.next() + "(" + subDistricts[0] + ")<@>";
			}
		}
		return helpBox;
	}

	@Override
	public String authUploadUser(String userId, String password) {
		UploadUsers uploadUser = uploadUserRepository.findByUserIdAndPassword(userId, password);
		if (!uploadUser.isDisable())
			return "Disabled";
		else
			return "Success";
	}

	@Override
	public UserUploadBean getUploadUserBean(String userId) {
		UserUploadBean uBean = new UserUploadBean();
		UploadUsers uploadUser = uploadUserRepository.findByUserId(userId);
		uBean.setUserId(uploadUser.getUserId());
		uBean.setUserType(uploadUser.getUserType());
		uBean.setUpload(uploadUser.getUpload());
		return uBean;
	}

	// body by ankush on 12-05-2022
	@Override
	public UploadUserDistrict getAssignUserData(String uId) {
		List<UploadUserDistrict> findByUserId = this.uploadUserDistrictRepository.findByUserId(uId);
		return findByUserId == null ? null : findByUserId.get(0);
	}

	@Override
	public ArrayList<Map<String, String>> getDataEntryDataForTable(String uId) {

		// all Data
		/*
		 * List<DataEntry> list = sessionFactory.getCurrentSession()
		 * .createQuery("select d from DataEntry d where assignUser != '-'").list();
		 */

		List<DataEntry> list = this.dataEntryRepository.findByAssignUserNot("-");
		// assignUserList
		ArrayList<String> assignUserList = new ArrayList<>();
		list.forEach(dEntry -> {
			if (!assignUserList.contains(dEntry.getAssignUser()))
				assignUserList.add(dEntry.getAssignUser());
		});

		// for pending count
		Map<String, Integer> pendingMap = new HashMap<>();

		for (String assignUser : assignUserList) {
			Integer totalPending = 0;
			for (DataEntry dEntry : list)
				if (assignUser.equals(dEntry.getAssignUser()))
					totalPending++;

			pendingMap.put(assignUser, totalPending);
		}

		// for all details
		Map<String, String> districtMap = new HashMap<>();
		Map<String, String> userIdMap = new HashMap<>();
		Map<String, String> subDistrictMap = new HashMap<>();
		for (String assignUser : assignUserList) {
			for (DataEntry dEntry : list) {
				if (assignUser.equals(dEntry.getAssignUser())) {
					districtMap.put(assignUser, dEntry.getDistricts());
					userIdMap.put(assignUser, dEntry.getUserId());
					subDistrictMap.put(assignUser, dEntry.getSubDistrict());
					break;
				}
			}

		}

		/// merge data
		ArrayList<Map<String, String>> data = new ArrayList<>();
		if (uId.equalsIgnoreCase("root")) {
			assignUserList.forEach(assignUser -> {
				Map<String, String> map = new HashMap<>();

				map.put("district", districtMap.get(assignUser));
				map.put("userId", userIdMap.get(assignUser));
				map.put("assignUser", assignUser);
				map.put("pending", pendingMap.get(assignUser).toString());
				map.put("subDistrict", subDistrictMap.get(assignUser));
				data.add(map);
			});
		} else {
			ArrayList<String> allDistricts = commonService.getAllDistricts(uId);
			assignUserList.forEach(assignUser -> {

				String district = districtMap.get(assignUser);

				allDistricts.forEach(allDist -> {
					if (district.equalsIgnoreCase(allDist)) {
						Map<String, String> map = new HashMap<>();
						map.put("district", district);
						map.put("userId", userIdMap.get(assignUser));
						map.put("assignUser", assignUser);
						map.put("pending", pendingMap.get(assignUser).toString());
						map.put("subDistrict", subDistrictMap.get(assignUser));
						data.add(map);
					}
				});
			});

		}

		return data;
	}

	@Override
	public List<DataEntry> getUnAssignDataForTable(String uId) {

		/*
		 * List<DataEntry> list1 = new ArrayList<DataEntry>(); List<DataEntry> list;
		 */
		// all Data
		if (uId.equals("root")) {
			return this.dataEntryRepository.findByAssignUser("-");
			// list = sessionFactory.getCurrentSession().createQuery("select d from
			// DataEntry d where assignUser= '-'").list();
		} else
			return this.dataEntryRepository.findByAssignUserAndUserId("-", uId);
		/*
		 * list = sessionFactory.getCurrentSession()
		 * .createQuery("select d from DataEntry d where assignUser= '-' and userId='" +
		 * uId + "'").list();
		 */
		/*
		 * for (Iterator it = list.iterator(); it.hasNext();) list1.add((DataEntry)
		 * it.next());
		 * 
		 * return list1;
		 */
	}

	@Override
	public String getLocation(int parseInt) {

		Optional<DataEntry> findById = this.dataEntryRepository.findById(parseInt);

		return findById.isPresent() ?findById.get().getLocation():null;
		/*
		 * String q = "select location from dataentry where sno='" + parseInt + "'";
		 * List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		 * return (String) list.get(0); return null;
		 */
	}

	@Override
	public List<DataEntry> getDistrictByFileId(String userId) {

		List<DataEntry> findByFileId = this.dataEntryRepository.findByFileId(userId);

		return findByFileId.isEmpty() ? null : findByFileId;
		/*
		 * String q="From DataEntry d where d.fileId='" + userId + "'"; Session
		 * currentSession = sessionFactory.getCurrentSession(); List<DataEntry> list =
		 * currentSession.createQuery(q).list(); if (list.isEmpty()) return null; return
		 * list;
		 */
	}

	@Override
	public boolean checkFileExistInMainTable(String district, String userId) {
		// call main DB
		return this.dataEntryService.checkFileExistInMainTable(district, userId);

		/*
		 * String q="From "+ district+ " d where d.fileId='"+ userId +"'"; //String
		 * q="select * from '"+ district +"' where FileId='"+ userId +"'"; List list =
		 * sessionFactory.getCurrentSession().createQuery(q).list(); if (list.isEmpty())
		 * return false; return true;
		 */
	}

	@Override
	public void deleteFile(String sno) {

		try {
			this.dataEntryRepository.deleteById(Integer.parseInt(sno));
		} catch (NumberFormatException exception) {
			exception.printStackTrace();
		} /*
			 * SQLQuery createSQLQuery = sessionFactory.getCurrentSession().
			 * createSQLQuery("Delete from dataentry where Sno='"+sno+"'"); int
			 * executeUpdate = createSQLQuery.executeUpdate(); return executeUpdate;
			 */
	}

	@Override
	public List<DataEntry> getDataEntryDatAssignUser(String district, String subDistrict, String assignUser) {

		return this.dataEntryRepository.findByAssignUserAndDistricts(assignUser, district);

		/*
		 * ArrayList<DataEntry> logs = new ArrayList<DataEntry>(); List list =
		 * sessionFactory.getCurrentSession()
		 * .createQuery("From DataEntry DataEntry where DataEntry.assignUser='" +
		 * assignUser + "' and DataEntry.districts='" + district + "'").list(); for
		 * (Iterator it = list.iterator(); it.hasNext();) logs.add((DataEntry)
		 * it.next()); return logs;
		 */
	}

	@Override
	public Object getAllUploadedUserBySubDistrictsFromDataEntry(String subDistrict) {

		ArrayList<String> userList = new ArrayList<String>();

		List<UploadUserDistrict> findBySubDistrictOrderByUserIdAsc = this.uploadUserDistrictRepository
				.findBySubDistrictOrderByUserIdAsc(subDistrict);

		for (UploadUserDistrict uploadUserDistrict : findBySubDistrictOrderByUserIdAsc) {
			String userId = uploadUserDistrict.getUserId();

			long count = this.dataEntryRepository.countByAssignUserAndSubDistrict(userId, subDistrict);

			if (BigInteger.valueOf(150).compareTo(BigInteger.valueOf(count)) > 0) {
				userList.add(userId);
			}
		}

		/*
		 * List list = sessionFactory.getCurrentSession().createSQLQuery(
		 * "Select UserId From UploadUserdistrict  where SubDistrict='" + subDistrict +
		 * "' order by UserId asc") .list(); for (Iterator it = list.iterator();
		 * it.hasNext();) { String userId = (String) it.next(); List list1 =
		 * sessionFactory.getCurrentSession()
		 * .createSQLQuery("SELECT count(*) FROM dataentry where AssignUser='" + userId
		 * + "' and SubDistrict='" + subDistrict + "'") .list(); if
		 * (BigInteger.valueOf(150).compareTo((BigInteger) list1.get(0)) > 0) {
		 * userList.add(userId); } }
		 */

		return userList;

	}

	@Override
	public List<DataEntry> getUnAssignDataForTableBySubDistrict(String uId, String subDistrict) {

		/*
		 * List<DataEntry> list1 = new ArrayList<DataEntry>(); List list ;
		 */
		// all Data
		if (uId.equals("root")) {
			return this.dataEntryRepository.findByAssignUserAndSubDistrict("-", subDistrict);
			// list = sessionFactory.getCurrentSession().createQuery("select d from
			// DataEntry d where assignUser= '-' and subDistrict='"+subDistrict+"'").list();
		} else
			return this.dataEntryRepository.findByAssignUserAndUserIdAndSubDistrict("-", uId, subDistrict);
		/*
		 * list = sessionFactory.getCurrentSession().
		 * createQuery("select d from DataEntry d where assignUser= '-' and userId='"
		 * +uId+"' and subDistrict='"+subDistrict+"'").list();
		 * 
		 * for (Iterator it = list.iterator(); it.hasNext();) list1.add((DataEntry)
		 * it.next());
		 * 
		 * return list;
		 */
	}

	@Override
	public BigInteger checkAssignUserFileRemaining(String assignUserId, String district, String subDistrict,
			String uId) {

		long count = this.dataEntryRepository.countByAssignUserAndSubDistrictAndUserId(assignUserId, subDistrict, uId);

		return BigInteger.valueOf(count);
		/*
		 * List list = sessionFactory.getCurrentSession()
		 * .createSQLQuery("SELECT count(*) FROM dataentry where AssignUser='"
		 * +assignUserId+"' and SubDistrict='" + subDistrict +
		 * "' and userId='"+uId+"'").list(); for (Iterator it = list.iterator();
		 * it.hasNext();) return (BigInteger) it.next(); return null;
		 */
	}

	@SuppressWarnings("deprecation")
	@Override
	public boolean assignFile(String fileId, String assignUserId, String subDistrict, String uId) {

		// Date also update
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		Date date = new Date();
		date.setDate(date.getDate() + 7);
		String uploadDate = dateFormat.format(new Date());
		String deleteDate = dateFormat.format(date);

		// update data entry

		List<DataEntry> finded = this.dataEntryRepository.findByFileIdAndSubDistrictAndUserId(fileId, subDistrict, uId);

		if (finded.isEmpty()) {
			return false;
		}

		DataEntry dataEntry = finded.get(0);
		dataEntry.setAssignUser(assignUserId);
		dataEntry.setUploadDate(uploadDate);
		dataEntry.setDeleteDate(deleteDate);

		this.dataEntryRepository.save(dataEntry);
		return true;
		/*
		 * try { SQLQuery query = sessionFactory.getCurrentSession()
		 * .createSQLQuery("Update dataentry set AssignUser='" + assignUserId +
		 * "', uploadDate='" + uploadDate + "', deleteDate='" + deleteDate +
		 * "' where fileId='" + fileId + "' and subDistrict='" + subDistrict +
		 * "' and userId='" + uId + "'"); query.executeUpdate(); return true;
		 * 
		 * } catch (Exception e) { return false; }
		 */
	}

	@Override
	public UploadUsers getUploadUserDetailsByUserID(String uId) {

		return this.uploadUserRepository.findByUserId(uId);
		/*
		 * for (Iterator it = sessionFactory.getCurrentSession()
		 * .createQuery("From UploadUsers user where user.userId='" + uId +
		 * "'").list().iterator(); it .hasNext();) { return (UploadUsers) it.next(); }
		 * return null;
		 */
	}

	@Override
	public BigInteger assignDataBySelf(UploadUsers user) {

		BigInteger unAssignCount = null, assignCount = null;
		String subDistrict = user.getSubDistrict().get(0).substring(0, user.getSubDistrict().get(0).lastIndexOf("("));
		String district = user.getDistrict().get(0);

		// unAssign count
		long count = this.dataEntryRepository.countByAssignUserAndDistrictsAndSubDistrict("-", district, subDistrict);
		unAssignCount = BigInteger.valueOf(count);

		// Assign Count
		count = this.dataEntryRepository.countByAssignUserAndDistrictsAndSubDistrict(user.getUserId(), district,
				subDistrict);
		assignCount = BigInteger.valueOf(count);

		// Create Limit
		BigInteger limit = BigInteger.valueOf(150).subtract(assignCount);

		if (limit == BigInteger.valueOf(0)) {
			return limit;
		} else {

			// Date also update
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			Date date = new Date();
			date.setDate(date.getDate() + 7);
			String uploadDate = dateFormat.format(new Date());
			String deleteDate = dateFormat.format(date);

			if (unAssignCount.compareTo(BigInteger.valueOf(150)) == 1) {
				/*
				 * q = "Update dataentry SET AssignUser='" + user.getUserId() +
				 * "', uploadDate='" + uploadDate + "', deleteDate='" + deleteDate +
				 * "' where AssignUser='-' and districts='" + district + "' and subdistrict='" +
				 * subDistrict + "' LIMIT " + limit + "";
				 */this.dataEntryRepository.update(user.getUserId(), uploadDate, deleteDate, "-", district, subDistrict,
						Integer.valueOf(limit.toString()));

			} else if (unAssignCount.compareTo(BigInteger.valueOf(150)) == -1) {
				if (unAssignCount.compareTo(limit) == -1) {
					limit = unAssignCount;
					/*
					 * q = "Update dataentry SET AssignUser='" + user.getUserId() +
					 * "', uploadDate='" + uploadDate + "', deleteDate='" + deleteDate +
					 * "' where AssignUser='-' and districts='" + district + "' and subdistrict='" +
					 * subDistrict + "' LIMIT " + limit + "";
					 */
					this.dataEntryRepository.update(user.getUserId(), uploadDate, deleteDate, "-", district,
							subDistrict, Integer.valueOf(limit.toString()));

				} else {
					/*
					 * q = "Update dataentry SET AssignUser='" + user.getUserId() +
					 * "', uploadDate= '" + uploadDate + "', deleteDate='" + deleteDate +
					 * "' where AssignUser='-' and districts='" + district + "' and subdistrict='" +
					 * subDistrict + "' LIMIT " + limit + "";
					 * 
					 */this.dataEntryRepository.update(user.getUserId(), uploadDate, deleteDate, "-", district,
							subDistrict, Integer.valueOf(limit.toString()));
				}
			}
		}
		return limit;

	}

	@Override
	public List<DataEntry> getAllDataFromDataEntry() {

		return this.dataEntryRepository.findAll();

		/*
		 * List<DataEntry> list =
		 * sessionFactory.getCurrentSession().createQuery("select d from DataEntry d").
		 * list();
		 * 
		 * if (list.isEmpty()) return null; return list;
		 */
	}

	@Override
	public void deleteDataAfterTimeOver(DataEntry dataEntry) {

		dataEntry.setAssignUser("-");
		dataEntry.setDeleteDate("-");
		dataEntry.setUploadDate("-");
		this.dataEntryRepository.save(dataEntry);
	}

	@Override
	public void insertUploadLogsForDeleteFile(DataEntry dEntry) {
		UploadLog log = new UploadLog("Convert into UnAssign file : " + dEntry.getFileId(), dEntry.getFileId(),
				dEntry.getAssignUser(), dEntry.getUserId());
		this.uploadLogRepository.save(log);

	}

	@Override
	public void unAssignFile(String[] sno) {

		List<Integer> list = new ArrayList<Integer>();
		for (String s : sno)
			list.add(Integer.parseInt(s));

		List<DataEntry> findAllById = this.dataEntryRepository.findAllById(list);

		for (DataEntry dataEntry : findAllById)
			dataEntry.setAssignUser("-");

		this.dataEntryRepository.saveAll(findAllById);
		/*
		 * String query =
		 * "update DataEntry data set data.assignUser='-' where data.sno=" + sno[0]; for
		 * (int i = 1; i < sno.length; i++) { query = query + " OR  data.sno=" + sno[i];
		 * } sessionFactory.getCurrentSession().createQuery(query).executeUpdate();
		 * 
		 */
	}

	// update by ankush on 13-05-2022
	@Override
	public boolean isFileExistForDataEntry(String district, String subDistrict, String fileId) {
		// for data entry table

		List<DataEntry> findBy = this.dataEntryRepository.findByFileIdAndDistrictsAndSubDistrict(fileId, district,
				subDistrict);

		return !findBy.isEmpty();

		/*
		 * List<?> list = sessionFactory.getCurrentSession().
		 * createQuery("select e.sno from DataEntry e where e.fileId='" + fileId +
		 * "' and e.districts='" + district + "' and  e.subDistrict='" + subDistrict +
		 * "'").list(); if (list.isEmpty()) { return false; } return true;
		 */
	}

	@Override
	public void saveDataForDataEntry(DataEntry dataEntry) {
		this.dataEntryRepository.save(dataEntry);

	}

	@Override
	public String getTempLocation(String fileId, String string) {

		List<String> findLocation = this.dataEntryRepository.findLocationOnlyByFileId(fileId);

		return findLocation.isEmpty() ? null : findLocation.get(0);

		/*
		 * for (Iterator it = sessionFactory.getCurrentSession()
		 * .createSQLQuery("Select location from DataEntry where fileId='" + fileId +
		 * "'").list().iterator(); it .hasNext();) return (String) it.next(); return
		 * null;
		 */
	}

	@Override
	public List<UploadUsers> getUplodUserDistrict(String district, String userId) {

		List<UploadUsers> findByDistrictLike = this.uploadUserRepository.findByDistrictLike("%" + district + "%");

		return findByDistrictLike;

		/*
		 * ArrayList<UploadUsers> records = new ArrayList<UploadUsers>(); session =
		 * sessionFactory.getCurrentSession(); String q1 =
		 * "From UploadUsers r where r.district like '%" + district + "%'";
		 * 
		 * List list1 = sessionFactory.getCurrentSession().createQuery(q1).list(); for
		 * (Iterator it = list1.iterator(); it.hasNext();) { records.add((UploadUsers)
		 * it.next()); } return records;
		 */

	}

	@Override
	public List<UploadUsers> getALLUploadUser() {

		return this.uploadUserRepository.findAll();
		/*
		 * ArrayList<UploadUsers> records = new ArrayList<UploadUsers>(); session =
		 * sessionFactory.getCurrentSession(); String q =
		 * " SELECT a FROM UploadUsers a";
		 * 
		 * List list = sessionFactory.getCurrentSession().createQuery(q).list(); for
		 * (Iterator it = list.iterator(); it.hasNext();) { records.add((UploadUsers)
		 * it.next()); } return records;
		 */
	}

	@Override
	public int getUploadUserDiable(String user) {

		Integer executeUpdate = this.uploadUserRepository.deleteByUserId(user);

		/*
		 * session = sessionFactory.getCurrentSession(); SQLQuery query =
		 * sessionFactory.getCurrentSession()
		 * .createSQLQuery("DELETE FROM uploadusers WHERE userid= '" + user + "'"); int
		 * executeUpdate = query.executeUpdate();
		 */

		this.dataEntryRepository.updateAssignUserByAssignUser("-", user);
		/*
		 * SQLQuery query1 = sessionFactory.getCurrentSession()
		 * .createSQLQuery("update dataentry set AssignUser='-' WHERE assignUser= '" +
		 * user + "'");
		 * 
		 * query1.executeUpdate();
		 */

		this.uploadUserDistrictRepository.deleteByUserId(user);
		/*
		 * SQLQuery query2 = sessionFactory.getCurrentSession()
		 * .createSQLQuery("DELETE FROM uploaduserdistrict WHERE userid= '" + user +
		 * "'");
		 * 
		 * query2.executeUpdate();
		 */

		return executeUpdate;
	}

	@Override
	public List<Map<String, String>> getUserWorkReport(String district, String subDistrict, String userId) {

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		if (userId.contains("(")) {
			userId = userId.substring(0, userId.lastIndexOf("("));
		}

		List<UploadLog> list = this.uploadLogRepository.findByUserIdAndActivityLike(userId,
				"%" + district + "%%" + subDistrict + "%");

		// List<UploadLog> list =
		// sessionFactory.getCurrentSession().createQuery(query).list();

		// getAll date
		ArrayList<String> dateList = new ArrayList<>();
		for (UploadLog data : list) {
			if (data.getActivity().contains("Uploaded Record with DataEntry of District")) {
				String uploadDate = data.getDate();
				if (!dateList.contains(uploadDate)) {
					dateList.add(uploadDate);
				}
			}
		}

		List<Map<String, String>> allData = new ArrayList<Map<String, String>>();

		for (String date : dateList) {
			int dataEntryFiles = 0;
			Map<String, String> map = new HashMap<>();
			for (UploadLog data : list) {
				String verifiedDate = data.getDate();
				if (date.equalsIgnoreCase(verifiedDate))
					if (data.getActivity().contains("Uploaded Record with DataEntry of District"))
						dataEntryFiles++;

			}
			map.put("District", district);
			map.put("subDistrict", subDistrict);
			map.put("userId", userId);
			map.put("DataEntryFile", String.valueOf(dataEntryFiles));
			map.put("date", date);
			allData.add(map);
		}

		return allData;

	}

	@Override
	public List<Map<String, String>> getTotalWorkReport(String district, String subDistrict, String[] userId,
			String date) {

		String newDate = String.join("-", date.split("-")[2], date.split("-")[1], date.split("-")[0]);
		String work = "Uploaded Record with DataEntry of District";

		List<Map<String, String>> allData = new ArrayList<Map<String, String>>();

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		try {
			for (int i = 0; i < userId.length; i++) {
				if (userId[i].contains("(")) {
					userId[i] = userId[i].substring(0, userId[i].lastIndexOf("("));
				}

				long count = this.uploadLogRepository.countByUserIdAndDateAndActivityLike(userId[i], newDate,
						"%" + work + "%");
				/*
				 * String query = "select count(*) from UploadLog d where d.userId='" +
				 * userId[i] + "' and (d.activity like '%" + work + "%' and d.date ='" + newDate
				 * + "')";
				 * 
				 */

				if (count > 0) {
					Map<String, String> map = new HashMap<>();
					map.put("District", district);
					map.put("subDistrict", subDistrict);
					map.put("userId", userId[i]);
					map.put("DataEntryFile", String.valueOf(count));
					map.put("date", newDate);
					allData.add(map);
				}
				// List list = sessionFactory.getCurrentSession().createQuery(query).list();
				/*
				 * if (!list.isEmpty()) { Map<String, String> map = new HashMap<>();
				 * map.put("District", district); map.put("subDistrict", subDistrict);
				 * map.put("userId", userId[i]); map.put("DataEntryFile",
				 * String.valueOf(list.get(0))); map.put("date", newDate); allData.add(map); }
				 */

			}
		} catch (Exception e) {
			System.out.println(e);
		}

		return allData;

	}

	@Override
	public List<Map<String, String>> getMonthlyWorkReport(String district, String subDistrict, String[] userId,
			String fromDate, String lastDayofMonth) {

		String work = "Uploaded Record with DataEntry of District";

		// formatting date in dd-mm-yyyy
		String fromDateFormated = String.join("-", fromDate.split("-")[2], fromDate.split("-")[1],
				fromDate.split("-")[0]);
		String lastDayofMonthFormated = String.join("-", lastDayofMonth.split("-")[2], lastDayofMonth.split("-")[1],
				lastDayofMonth.split("-")[0]);

		List<Map<String, String>> allData = new ArrayList<Map<String, String>>();

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		try {
			for (int i = 0; i < userId.length; i++) {
				if (userId[i].contains("(")) {
					userId[i] = userId[i].substring(0, userId[i].lastIndexOf("("));
				}

				long count = this.uploadLogRepository.countByUserIdAndActivityLikeAndDateBetween(userId[i],
						"%" + work + "%", fromDate, lastDayofMonth);
				/*
				 * String query = "select count(*) from UploadLog d where d.userId='" +
				 * userId[i] + "' and (d.activity like '%" + work +
				 * "%' and STR_TO_DATE(d.date,'%d-%m-%Y') BETWEEN '" + fromDate + "' and '" +
				 * lastDayofMonth + "' )";
				 */
				// List list = sessionFactory.getCurrentSession().createQuery(query).list();

				if (count > 0) {
					Map<String, String> map = new HashMap<>();
					map.put("District", district);
					map.put("subDistrict", subDistrict);
					map.put("userId", userId[i]);
					map.put("DataEntryFile", String.valueOf(count));
					map.put("fromDate", fromDateFormated);
					map.put("toDate", lastDayofMonthFormated);
					allData.add(map);
				}

				/*
				 * if (!list.isEmpty()) { Map<String, String> map = new HashMap<>();
				 * map.put("District", district); map.put("subDistrict", subDistrict);
				 * map.put("userId", userId[i]); map.put("DataEntryFile",
				 * String.valueOf(list.get(0))); map.put("fromDate", fromDateFormated);
				 * map.put("toDate", lastDayofMonthFormated); allData.add(map); }
				 */

			}
		} catch (Exception e) {
			System.out.println(e);
		}
		return allData;
	}

	@Override
	public int getUploadUserDiableDataEntry(String user) {
		this.uploadUserRepository.updateDisableByUserid(true, user);
		return 1;
		/*
		 * session = sessionFactory.getCurrentSession(); SQLQuery query =
		 * sessionFactory.getCurrentSession()
		 * .createSQLQuery("update uploadusers set Disable=1 where userid= '" + user +
		 * "'"); int executeUpdate = query.executeUpdate(); return executeUpdate;
		 */
	}

	@Override
	public int getUploadUserUnableDataEntry(String user) {

		this.uploadUserRepository.updateDisableByUserid(false, user);
		return 1;
		/*
		 * session = sessionFactory.getCurrentSession(); SQLQuery query =
		 * sessionFactory.getCurrentSession()
		 * .createSQLQuery("update uploadusers set Disable=0 where userid= '" + user +
		 * "'"); int executeUpdate = query.executeUpdate(); return executeUpdate;
		 */

	}

	@Override
	public List<DataEntry> retrieveDataRecords(ArrayList<String> params, String userId) {

		String q = null;
		if (params.isEmpty()) {

			return userId.equals("root") ? this.dataEntryRepository.findAll()
					: this.dataEntryRepository.findByUserId(userId);

			
		} else {
			for (String param : params) {
				if (q == null)
					q = "From DataEntry data where (data." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "') and  data.userId='" + userId + "'";
				else
					q = q + "and (data." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "') and  data.userId='" + userId + "'";
			}
		}

		
		return null;
	}

	@Override
	public String getLocationForDataEntryFile(String sno, String fileId) {

		return this.getTempLocation(fileId, "");
	}

	@Override
	public List<DataEntry> getDataByFileId(String fileid) {
		
		return this.dataEntryRepository.findByFileId(fileid);
	}

	

}
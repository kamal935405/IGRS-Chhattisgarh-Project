package com.ak.daos;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.beans.UserUploadBean;
import com.ak.services.CommonService;
import com.ak.services.UserService;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUserDistrict;
import com.upload.modals.UploadUsers;

/*For Upload Data Form Module - 22-11-2021*/

@Repository("dataEntryDao")
@SuppressWarnings("rawtypes")
public class DataEntryDaoImpl implements DataEntryDao {

	@Autowired
	private SessionFactory sessionFactory;

	@Autowired
	UserService userService;

	@Autowired
	CommonService commonService;

	private Session session1;

	@Override
	public void insertUploadLogs(String userId, String activity, String assignUser, String fileId,
			HttpServletRequest request) {
		UploadLog log = new UploadLog(userId, activity, assignUser, fileId, request);
		sessionFactory.getCurrentSession().save(log);
	}

	@Override
	public ArrayList<String> getAllDistricts(String uId) {
		ArrayList<String> district = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select distinct(district) From UploadUserDistrict  where userId='" + uId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			district.add((String) it.next());
		return district;
	}

	@Override
	public String getUploadHelp(String help, String key, String value, String userId) {

		session1 = sessionFactory.getCurrentSession();
		String helpBox = userId + "<@>", q = null;

		if (help.equals("getUser")) {
			for (String subDistrict : value.split(",")) {
				String[] subDistricts = subDistrict.split("\\(");
				// For all userId
				q = "Select userId from UploadUserDistrict where subDistrict='" + subDistricts[0] + "'";
				@SuppressWarnings("unchecked")
				List<String> list = session1.createSQLQuery(q).list();
				Collections.sort(list);
				for (Iterator it = list.iterator(); it.hasNext();) {
					helpBox = helpBox + (String) it.next() + "(" + subDistricts[0] + ")<@>";
				}
			}
			return helpBox;
		}

		return q;

	}

	@Override
	@SuppressWarnings("unchecked")
	public List<UploadLog> retrieveLogsAsLimit(String userId, int i) {
		return sessionFactory.getCurrentSession().createQuery("From UploadLog log where log.userId='" + userId + "'")
				.setMaxResults(i).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<UploadLog> retrieveLogsByDate(String userId, String fromDate, String toDate) {
		String query = "from UploadLog log where log.userId='" + userId
				+ "' and STR_TO_DATE(log.date,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate + "'";
		return sessionFactory.getCurrentSession().createQuery(query).list();
	}

	@Override
	public ArrayList<UploadLog> retrieveLogsByDoc(String district, String subDistrict, String fileNo) {
		String SubDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		ArrayList<UploadLog> logs = new ArrayList<UploadLog>();
		String q = null;

		q = "From UploadLog log where (log.activity LIKE '%" + district + "%') and  (log.activity LIKE '%" + SubDistrict
				+ "%') and (log.activity LIKE '%" + fileNo + "%')";
		q = q + " order by sno desc";
		List list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(100).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			logs.add((UploadLog) it.next());
		return logs;
	}

	@Override
	public boolean isUploadUserIdExists(String userId) {

		if (!sessionFactory.getCurrentSession()
				.createSQLQuery("Select sno from UploadUsers where userId='" + userId + "'").list().isEmpty())
			return true;
		return false;
	}

	@Override
	public void insertOrUpdateUser(UploadUsers uploadUser) {
		sessionFactory.getCurrentSession().saveOrUpdate(uploadUser);

	}

	@Override
	public void insertOrUpdateUploadUserDistrict(UploadUserDistrict uploadUserDistrict) {
		sessionFactory.getCurrentSession().saveOrUpdate(uploadUserDistrict);

	}

	@Override
	public String authUploadUser(String userId, String password) {
		String flage = "Null";
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"Select disable from UploadUsers where userId='" + userId + "' and password='" + password + "'")
				.list().iterator(); it.hasNext();) {
			if ((Boolean) it.next())
				flage = "Disabled";
			else
				flage = "Success";
		}
		return flage;
	}

	@Override
	public UserUploadBean getUploadUserBean(String userId) {
		UserUploadBean uBean = new UserUploadBean();
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From UploadUsers user where user.userId='" + userId + "'").list().iterator(); it
						.hasNext();) {
			UploadUsers user = (UploadUsers) it.next();
			uBean.setUserId(user.getUserId());
			uBean.setUserType(user.getUserType());
			uBean.setUpload(user.getUpload());
		}
		return uBean;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<Map<String, String>> getDataEntryDataForTable(String uId) {

		// all Data
		List<DataEntry> list = sessionFactory.getCurrentSession().createQuery("select d from DataEntry d where assignUser != '-'").list();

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
	public void deleteDataAfterTimeOver(DataEntry dataEntry) {
		dataEntry.setAssignUser("-");
		dataEntry.setDeleteDate("-");
		dataEntry.setUploadDate("-");
		sessionFactory.getCurrentSession().update(dataEntry);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<DataEntry> getAllDataFromDataEntry() {
		List<DataEntry> list = sessionFactory.getCurrentSession().createQuery("select d from DataEntry d").list();

		if (list.isEmpty())
			return null;
		return list;
	}

	/* update by ankush >> 02-12-2021 */
	@Override
	public void insertUploadLogsForDeleteFile(DataEntry dEntry) {

		/*
		 * use this public UploadLog(String activity, String fileId, String assignUser,
		 * String userId);
		 */

		UploadLog log = new UploadLog("Convert into UnAssign file : " + dEntry.getFileId(), dEntry.getFileId(),
				dEntry.getAssignUser(), dEntry.getUserId());
		sessionFactory.getCurrentSession().save(log);
	}


	@SuppressWarnings("unchecked")
	@Override
	public List<DataEntry> getDistrictByFileId(String userId) {
		
		String q="From DataEntry d where d.fileId='" + userId + "'";
		
		Session currentSession = sessionFactory.getCurrentSession();
		List<DataEntry> list = currentSession.createQuery(q).list();
		if (list.isEmpty())
			return null;
		return list;
	}

	@Override
	public boolean checkFileExistInMainTable(String district, String userId) {
		
		String q="From "+ district+ " d where d.fileId='"+ userId +"'";
		//String q="select * from '"+ district +"' where FileId='"+ userId +"'";
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		if (list.isEmpty())
			return false;
		return true;
		
	}

	@Override
	public int deleteFile(String sno) {
		/* String q="Delete From DataEntry d where d.fileId='" + userId + "' "; */
		
		
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery("Delete from dataentry where Sno='"+sno+"'");
		int executeUpdate = createSQLQuery.executeUpdate();
		return executeUpdate;
	}

	@Override
	public ArrayList<DataEntry> getDataEntryDatAssignUser(String district, String subDistrict,
			String assignUser) {
		ArrayList<DataEntry> logs = new ArrayList<DataEntry>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From DataEntry DataEntry where DataEntry.assignUser='" + assignUser + "' and DataEntry.districts='" + district + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			logs.add((DataEntry) it.next());
		return logs;
	}

	@Override
	public List<DataEntry> getUnAssignDataForTable(String uId) {

		List<DataEntry> list1 = new ArrayList<DataEntry>();
		List list ;
		// all Data
		if(uId.equals("root")) {
			 list = sessionFactory.getCurrentSession().createQuery("select d from DataEntry d where assignUser= '-'").list();
		}
		else
		  list = sessionFactory.getCurrentSession().createQuery("select d from DataEntry d where assignUser= '-' and userId='"+uId+"'").list();

		for (Iterator it = list.iterator(); it.hasNext();)
			list1.add((DataEntry) it.next());
		
		return list1;
	
	}

	@Override
	public List<DataEntry> getUnAssignDataForTableBySubDistrict(String uId,String subDistrict) {

		List<DataEntry> list1 = new ArrayList<DataEntry>();
		List list ;
		// all Data
		if(uId.equals("root")) {
			 list = sessionFactory.getCurrentSession().createQuery("select d from DataEntry d where assignUser= '-' and subDistrict='"+subDistrict+"'").list();
		}
		else
		  list = sessionFactory.getCurrentSession().createQuery("select d from DataEntry d where assignUser= '-' and userId='"+uId+"' and subDistrict='"+subDistrict+"'").list();

		for (Iterator it = list.iterator(); it.hasNext();)
			list1.add((DataEntry) it.next());
		
		return list;
	}

	@Override
	public ArrayList<String> getAllUploadedUserBySubDistrictsFromDataEntry(String subDistrict) {
		ArrayList<String> userList = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select UserId From UploadUserdistrict  where SubDistrict='" + subDistrict + "' order by UserId asc").list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			String userId=(String) it.next();
			List list1 = sessionFactory.getCurrentSession()
					.createSQLQuery("SELECT count(*) FROM dataentry where AssignUser='"+userId+"' and SubDistrict='" + subDistrict + "'").list();
				if(BigInteger.valueOf(150).compareTo((BigInteger)list1.get(0)) > 0) {
					userList.add(userId);
				}
		}
		
		return userList;
	}

	@Override
	public BigInteger checkAssignUserFileRemaining(String assignUserId, String district, String subDistrict,String uId) {
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("SELECT count(*) FROM dataentry where AssignUser='"+assignUserId+"' and SubDistrict='" + subDistrict + "' and userId='"+uId+"'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	@SuppressWarnings("deprecation")
	@Override
	public boolean assignFile(String fileId, String assignUserId, String subDistrict,String uId) {
		//Date also update
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		Date date = new Date();
		date.setDate(date.getDate() + 7);
		String uploadDate=dateFormat.format(new Date());
		String deleteDate=dateFormat.format(date);
		
		try {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("Update dataentry set AssignUser='" + assignUserId
						+ "', uploadDate='"+uploadDate+"', deleteDate='"+deleteDate+"' where fileId='" + fileId + "' and subDistrict='"+subDistrict+"' and userId='"+ uId +"'");
			query.executeUpdate();
			return  true;
			
			
		}
		catch(Exception e) {
			return  false;
		}
	}	
	
	
	
	
		@SuppressWarnings("deprecation")
		@Override
		public BigInteger assignDataBySelf(UploadUsers user) {
			BigInteger unAssignCount=null,assignCount = null;
			String subDistrict= user.getSubDistrict().get(0).substring(0, user.getSubDistrict().get(0).lastIndexOf("("));
			String district=user.getDistrict().get(0);
			String q=null;
			
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("SELECT count(*) FROM dataentry where districts='"+district+"' and subdistrict='"+subDistrict+"' and AssignUser='-'").list().iterator(); it
							.hasNext();) {
				unAssignCount=(BigInteger) it.next();
			}
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("SELECT count(*) FROM dataentry where districts='"+district+"' and subdistrict='"+subDistrict+"' and AssignUser='"+user.getUserId()+"'").list().iterator(); it
							.hasNext();) {
				assignCount=(BigInteger) it.next();
			}
			//Create Limit
			BigInteger limit=BigInteger.valueOf(150).subtract(assignCount);
			
			if(limit==BigInteger.valueOf(0)) {
				return limit;
			}
			else {

				//Date also update
						SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
						Date date = new Date();
						date.setDate(date.getDate() + 7);
						String uploadDate=dateFormat.format(new Date());
						String deleteDate=dateFormat.format(date);
						
						
				if(unAssignCount.compareTo(BigInteger.valueOf(150)) == 1) {
					
					q="Update dataentry SET AssignUser='"+ user.getUserId() +"', uploadDate='"+uploadDate+"', deleteDate='"+deleteDate+"' where AssignUser='-' and districts='"+district+"' and subdistrict='"+subDistrict+"' LIMIT "+limit+"";				
				}
				else if(unAssignCount.compareTo(BigInteger.valueOf(150)) == -1){
					 if(unAssignCount.compareTo(limit) == -1) {
						 limit=unAssignCount;
						 q="Update dataentry SET AssignUser='"+ user.getUserId() +"', uploadDate='"+uploadDate+"', deleteDate='"+deleteDate+"' where AssignUser='-' and districts='"+district+"' and subdistrict='"+subDistrict+"' LIMIT "+limit+"";
					 }
					 else
					 {
						 q="Update dataentry SET AssignUser='"+ user.getUserId() +"', uploadDate= '"+uploadDate+"', deleteDate='"+deleteDate+"' where AssignUser='-' and districts='"+district+"' and subdistrict='"+subDistrict+"' LIMIT "+limit+"";
					 }
				 }
			}
			try {
				SQLQuery query = sessionFactory.getCurrentSession()
						.createSQLQuery(q);
				query.getQueryString();
					query.executeUpdate();
					return  limit;
					
					
				}
				catch(Exception e) {
					return  limit;
				}
		}

		@Override
		public UploadUsers getUploadUserDetailsByUserID(String uId) {
			for (Iterator it = sessionFactory.getCurrentSession()
					.createQuery("From UploadUsers user where user.userId='" + uId + "'").list().iterator(); it
							.hasNext();) {
				return (UploadUsers) it.next();
			}
			return null;
		}

		@Override
		public String getLocation(int parseInt) {
			String q="select location from dataentry where sno='"+parseInt+"'"; 
			 List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
			return (String) list.get(0);
		}
	@Override
	public void unAssignFile(String[] sno) {
		String query = "update DataEntry data set data.assignUser='-' where data.sno=" + sno[0];
		for (int i = 1; i < sno.length; i++) {
			query = query + " OR  data.sno=" + sno[i];
		}
		sessionFactory.getCurrentSession().createQuery(query).executeUpdate();
	}

	@Override
	public UploadUserDistrict getAssignUserData(String uId) {
		String q="From UploadUserDistrict user where user.userId='" + uId + "'";
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery(q).list().iterator(); it.hasNext();)
			return (UploadUserDistrict) it.next();
		return null;
		
	}
	
	
	
	
	
	
	
	
}
package com.ak.daos;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import com.ak.beans.Keys;
import com.ak.controllers.CommonController;
import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Logs;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Register;
import com.ak.modals.Sarguja;
import com.ak.modals.Users;
import com.ak.modals.VolumeSequenceData;
import com.ak.services.CommonService;
import com.ak.services.TempDataService;
import com.ak.services.UserService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;
import com.google.common.io.Files;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUsers;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;

/*
 * 
 * this class is used for data base connectivity this is common class for all the data connection
 *	@Author
 *	Preeti Rani
*/

@Repository("commonDao")
@SuppressWarnings({ "rawtypes", "unchecked" })
public class CommonDaoImpl implements CommonDao {

	private static final String FETCH_DISTINCT_NAME_FROM_DISTRICT = "Select distinct dName from district";

	private static final String FETCH_DEPARTMENT_FROM_DEPARTMENTS = "Select distinct department from Departments";
	
	private static final String FETCH_USERID_FROM_USERS = "Select userId from Users";
	
	private static final String FETCH_SUBDISTRICT_FROM_SUBREGISTRAR ="Select SubDistrict From SubRegistrar";
	
	private static final String FETCH_UPLOADUSERS_FROM_UPLOADUSERS ="SELECT a FROM UploadUsers a";
	
	

	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Autowired
	private TempDataService tempDataService;
	@Autowired
	UserService userService;
	@Autowired
	private CommonController commonController;

	@Autowired
	private Keys keys;

	@Autowired
	private CommonService commonService;

	@Autowired
	private Utils utils;

	@Override
	public ArrayList<String> getAllDepartments() {

		List<?> list = sessionFactory.getCurrentSession().createSQLQuery(FETCH_DEPARTMENT_FROM_DEPARTMENTS).list();

		ArrayList<String> departments = new ArrayList<String>();
		for (Iterator<?> it = list.iterator(); it.hasNext();) {
			departments.add((String) it.next());
		}

		return departments;
	}

	@Override
	public ArrayList<String> getAllDistricts() {
		ArrayList<String> districts = new ArrayList<String>();
		List<?> list = sessionFactory.getCurrentSession().createSQLQuery(FETCH_DISTINCT_NAME_FROM_DISTRICT).list();
		for (Iterator<?> it = list.iterator(); it.hasNext();)
			districts.add((String) it.next());
		return districts;
	}

	@Override
	public ArrayList<String> getHelpWithUserId(String obj, String key, String value, String userId) {

		session = sessionFactory.getCurrentSession();
		String q = null;
		ArrayList<String> subDistrictList = new ArrayList<String>();

		if (obj.equals("getSubDistrict")) {
			q = "Select subregistrar from usersubregistrar where district='" + value + "' and userId='" + userId + "'";
			for (Iterator<?> it = session.createSQLQuery(q).list().iterator(); it.hasNext();) {
				subDistrictList.add((String) it.next());
			}
			return subDistrictList;
		}
		return subDistrictList;
	}

	@Override
	public void insertLogs(String userId, String activity, HttpServletRequest request) {
		Logs log = new Logs(userId, activity, request);
		sessionFactory.getCurrentSession().save(log);
	}

	@Override
	public ArrayList<Logs> retrieveLogs(String userId) {
		ArrayList<Logs> logs = new ArrayList<Logs>();
		List<?> list = sessionFactory.getCurrentSession().createQuery("From Logs log where log.userId='" + userId + "'")
				.list();
		for (Iterator<?> it = list.iterator(); it.hasNext();)
			logs.add((Logs) it.next());
		return logs;
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<Logs> retrieveLogsAsLimit(String userId, String subDistrict, Integer limit) {
		return sessionFactory.getCurrentSession().createQuery(
				"From Logs log where log.userId='" + userId + "'  and log.activity LIKE '%" + subDistrict + "%'  order by str_to_date(Date,'%d-%m-%Y') desc, str_to_date(Time,'%h:%i:%s')  desc")
				.setMaxResults(limit).list();

	}

	@Override
	@SuppressWarnings("unchecked")
	public List<Logs> retrieveLogsByDate(String userId, String subDistrict, String fromDate, String toDate) {

		String query = "from Logs log where log.userId='" + userId + "' and STR_TO_DATE(log.date,'%d-%m-%Y') BETWEEN '"
				+ fromDate + "' AND '" + toDate + "' and log.activity LIKE '%" + subDistrict + "%' order by str_to_date(Date,'%d-%m-%Y') desc, str_to_date(Time,'%h:%i:%s')  desc";
		return sessionFactory.getCurrentSession().createQuery(query).list();

	}

	@Override
	public ArrayList<Logs> retrieveLogsByDoc(String district, String subDistrict, String fileNo) {

		// add by @Ankush for remove unwanted string from query parameters.
		while (fileNo.contains("'"))
			fileNo = fileNo.replace("'", "");
		String SubDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		ArrayList<Logs> logs = new ArrayList<Logs>();
		String q = null;

		q = "From Logs log where (log.activity LIKE '%" + district + "%') and  (log.activity LIKE '%" + SubDistrict
				+ "%') and (log.activity LIKE '%" + fileNo + "%')";
		q = q + " order by sno desc";
		List<?> list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(100).list();
		for (Iterator<?> it = list.iterator(); it.hasNext();)
			logs.add((Logs) it.next());
		return logs;
	}

	@Override
	public boolean isExists(String fileNo, String name, String column) {
		if (!sessionFactory.getCurrentSession().createSQLQuery(
				"Select " + column + " from balod where " + column + "='" + fileNo + "' AND district='" + name + "'")
				.list().isEmpty())
			return true;
		return false;
	}

	@Override
	public String getLocation(int parseInt, String subdistrict, String district, String param) {

		for (Iterator<?> it = sessionFactory.getCurrentSession().createSQLQuery("Select location from " + district
				+ " where " + param + "='" + parseInt + "' and subdistrict='" + subdistrict + "'").list().iterator(); it
						.hasNext();)
			return (String) it.next();
		return null;
	}

	@Override
	public ArrayList<String> getAllUsers() {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(FETCH_USERID_FROM_USERS).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	@Override
	public ArrayList<String> getAllDistricts(String userId) {

		/* add by ankush on 24-11-2022 */
		if (userId.equals("root"))
			return getAllDistricts();

		ArrayList<String> district = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select district From UserDistrict  where userId='" + userId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			district.add((String) it.next());
		return district;
	}

	@Override
	public ArrayList<String> getAllSubDistrict() {
		ArrayList<String> subdistrict = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(FETCH_SUBDISTRICT_FROM_SUBREGISTRAR).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subdistrict.add((String) it.next());
		return subdistrict;
	}

	@Override
	public ArrayList<String> getAllSubDistrictByUserId(String userId, String district) {

		/**
		 * @update @Ankush
		 * @since 24-11-2022
		 */
		if (userId.equals("root"))
			return getAllSubDistrictByDistrict(district);

		ArrayList<String> subdistrict = new ArrayList<String>();
		String query = "";
		query = district.equalsIgnoreCase("")
				? "Select subregistrar From userSubRegistrar where userId='" + userId + "'"
				: "Select subregistrar From userSubRegistrar where userId='" + userId + "' and district='" + district
						+ "'";

		List list = sessionFactory.getCurrentSession().createSQLQuery(query).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subdistrict.add((String) it.next());
		return subdistrict;
	}

	@Override
	public ArrayList<String> getAllSubDistrictByDistrict(String district) {
		ArrayList<String> subdistrict = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select subdistrict From subregistrar where district='" + district + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subdistrict.add((String) it.next());
		return subdistrict;
	}

	@Override
	public ArrayList<String> getSubDistrictByDistrictAndUserId(String userDis, String userId) {
		ArrayList<String> subdistrict = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select subregistrar From usersubregistrar where district='" + userDis
						+ "' And userId='" + userId + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subdistrict.add((String) it.next());
		return subdistrict;
	}

	@Override
	public ArrayList<String> getAllUsersBySubDistrict(String subDistrict) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select userid From usersubregistrar where subregistrar='" + subDistrict + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	@Override
	public String getOfficeLevelByUserId(String user) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select OfficeLevel from users where userid='" + user + "'").list().iterator(); it
						.hasNext();)
			return (String) it.next();
		return null;
	}

	@Override
	public String getUserTypeByUserId(String user) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select UserType from users where userid='" + user + "'").list().iterator(); it
						.hasNext();)
			return (String) it.next();
		return null;
	}

	@Override
	public ArrayList<String> getAllUsersByDistrict(String district) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select userid From userdistrict where district='" + district + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	/*
	 * edit by :-kamal date:17-11-2021 Api note : like query doesn't differentiat
	 * boload and balodbazer district . so we have to s specify differences Change
	 * in line:- 479 - 487
	 */

	@Override
	public ArrayList<Register> retrieveFileSerachRecords(ArrayList<String> params) {
		ArrayList<Register> records = new ArrayList<Register>();
		String q = null;
		if (!params.isEmpty()) {
			for (String param : params) {
				if (q == null) {
					if (params.contains("Balod@district") || params.contains("Balod@subDistrict")) {
						q = "From Register register where (register." + param.substring(param.indexOf("@") + 1) + " = '"
								+ param.substring(0, param.indexOf("@")) + "' or register."
								+ param.substring(param.indexOf("@") + 1) + " = '"
								+ param.substring(0, param.indexOf("@")) + "' or register."
								+ param.substring(param.indexOf("@") + 1) + " = '"
								+ param.substring(0, param.indexOf("@")) + "')";
					} else
						q = "From Register register where (register." + param.substring(param.indexOf("@") + 1)
								+ " like '" + param.substring(0, param.indexOf("@")) + "%' or register."
								+ param.substring(param.indexOf("@") + 1) + " like '%"
								+ param.substring(0, param.indexOf("@")) + "' or register."
								+ param.substring(param.indexOf("@") + 1) + " like '%"
								+ param.substring(0, param.indexOf("@")) + "%')";
				} else
					q = q + " and (register." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%')";
			}
		} else
			q = "From Register register";
		List<?> list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(100).list();
		for (Iterator<?> it = list.iterator(); it.hasNext();) {
			records.add((Register) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Register> retrieveFileSerachRecords1(ArrayList<String> params) {
		ArrayList<Register> records = new ArrayList<Register>();
		String q = null;
		if (!params.isEmpty()) {
			for (String param : params) {
				if (q == null)
					q = "From Register register where (register." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%')";
				else
					q = q + " and (register." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%')";
			}
			q = q + " and returnDate != 'null'";
		} else
			q = "From Register register where returnDate != 'null'";
		List list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(500).list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			records.add((Register) it.next());
		}
		return records;
	}

	@Override
	public void saveRegisterFile(Register register) {
		sessionFactory.getCurrentSession().saveOrUpdate(register);
	}

	@Override
	public boolean isVolumnNumberExists(String volumeNo, String district, String subDistrict) {
		//For Case fileid :- 1479RA123 A 
		
		// Fetching only numbers in volume no
				char[] chars = volumeNo.toCharArray();
				StringBuilder sb = new StringBuilder();
				for (char c : chars) {
					if (Character.isDigit(c)) {
						sb.append(c);
					}
				}
				if(!sb.isEmpty())
					volumeNo=sb.toString();
				
		if (!sessionFactory
				.getCurrentSession().createSQLQuery("Select volumeNumber from register where volumeNumber='"
						+ volumeNo + "' and district='" + district + "' and SubDistrict='" + subDistrict + "'")
				.list().isEmpty())
			return true;
		return false;
	}

	@Override
	public List<Register> retrieveFileRecords(String district, String subDistrict) {
		if (subDistrict.indexOf("(") != -1) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		List<Register> list = sessionFactory.getCurrentSession()
				.createQuery("From Register register where register.district='" + district
						+ "' AND register.subDistrict='" + subDistrict + "' AND register.returnDate IS NULL")
				.list();

		return list;
	}

	@Override
	public ArrayList<Register> returnFileData(String volumeNumber) {
		ArrayList<Register> registerData = new ArrayList<Register>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Register register where  register.volumeNumber='" + volumeNumber + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			registerData.add((Register) it.next());
		return registerData;
	}

	@Override
	public void insertOrUpdateRecord(Balod balod) {
		sessionFactory.getCurrentSession().saveOrUpdate(balod);
	}

	@Override
	public void insertOrUpdateRecord(BalodaBazar balodaBazar) {
		sessionFactory.getCurrentSession().saveOrUpdate(balodaBazar);
	}

	@Override
	public String getHelp(String help, String key, String value, String userId) {
		session = sessionFactory.getCurrentSession();
		String helpBox = "", q = null;
		String helpBox1 = "";

		String officeLevelByUserId = getOfficeLevelByUserId(userId);
		String userType = getUserTypeByUserId(userId);

		if (help.equals("getUser")) {
			for (String subDistrict : value.split(",")) {
				String[] subDistricts = subDistrict.split("\\(");
				// For all userId
				q = "Select userId from usersubregistrar where subregistrar='" + subDistricts[0] + "'";
				if (userType.equals("Administrator")) {
					List<String> list = session.createSQLQuery(q).list();
					Collections.sort(list);
					for (Iterator it = list.iterator(); it.hasNext();) {
						if (!officeLevelByUserId.equals("Headquarters / Head Office")) {
							if (officeLevelByUserId.equals("District Registrar Office")) {
								q = "Select userId from users where (officelevel='District Registrar Office' or officelevel='Deputy Registrar Office') and userid='"
										+ it.next() + "'";
							}
							if (officeLevelByUserId.equals("Deputy Registrar Office")) {
								q = "Select userId from users where officelevel='Deputy Registrar Office' and userid='"
										+ it.next() + "'";
							}
							List<String> list2 = session.createSQLQuery(q).list();
							Collections.sort(list2);
							for (Iterator it1 = list2.iterator(); it1.hasNext();) {
								helpBox = helpBox + (String) it1.next() + "(" + subDistricts[0] + ")<@>";
							}

						} else {
							helpBox = helpBox + (String) it.next() + "(" + subDistricts[0] + ")<@>";
						}
					}
					if (userId.equals("root")) {
						helpBox1 = helpBox;
					} else if (userId.equals("CHIPS") || userId.equals("IGRS")) {
						String[] helpbox = helpBox.split("<@>");
						for (int i = 0; i < helpbox.length; i++) {
							if ((helpbox[i].contains("sruser") || helpbox[i].contains("DistrictAdmin"))
									|| helpbox[i].contains("AdminSubRegistrar")) {
								if (helpbox[i].equals("katghorasruser(Katghora)")
										|| helpbox[i].equals("hardibazarsruser(Hardibazar)")) {
									continue;
								}
								helpBox1 = helpBox1 + helpbox[i] + "<@>";
							}
						}

					} else if (!officeLevelByUserId.equals("Headquarters / Head Office")) {
						if (officeLevelByUserId.equals("District Registrar Office")) {
							String[] helpbox = helpBox.split("<@>");
							for (int i = 0; i < helpbox.length; i++) {
								if ((helpbox[i].contains("sruser") || helpbox[i].contains("DistrictAdmin"))
										|| helpbox[i].contains("AdminSubRegistrar")) {
									if (helpbox[i].equals("katghorasruser(Katghora)")
											|| helpbox[i].equals("hardibazarsruser(Hardibazar)")) {
										continue;
									}
									helpBox1 = helpBox1 + helpbox[i] + "<@>";
								}
							}
						}
						if (officeLevelByUserId.equals("Deputy Registrar Office")) {
							String[] helpbox = helpBox.split("<@>");
							for (int i = 0; i < helpbox.length; i++) {
								if ((helpbox[i].contains("sruser") || helpbox[i].contains("DistrictAdmin"))
										|| helpbox[i].contains("AdminSubRegistrar")) {
									if (helpbox[i].equals("katghorasruser(Katghora)")
											|| helpbox[i].equals("hardibazarsruser(Hardibazar)")) {
										continue;
									}
									helpBox1 = helpBox1 + helpbox[i] + "<@>";
								}
							}
						}
					}

					return helpBox1;
				} else {

					helpBox = helpBox + userId + "(" + subDistricts[0] + ")<@>";
				}
				return helpBox;
			}
			return helpBox;
		}
		if (help.equals("getSubDistrict")) {
			for (String district : value.split(",")) {
				String[] districts = district.split("\\(");
				if (officeLevelByUserId != null) {
					if (!officeLevelByUserId.equals("Headquarters / Head Office")) {
						q = "Select subregistrar From usersubregistrar where district='" + districts[0]
								+ "' and userId='" + userId + "'";
						for (Iterator it = session.createSQLQuery(q).list().iterator(); it.hasNext();) {
							helpBox = helpBox + (String) it.next() + "(" + districts[0] + ")<@>";

						}
						return helpBox;
					} else {
						q = "Select subdistrict From subregistrar where district='" + districts[0] + "'";
						for (Iterator it = session.createSQLQuery(q).list().iterator(); it.hasNext();) {
							helpBox = helpBox + (String) it.next() + "(" + districts[0] + ")<@>";

						}

					}
				} else {
					q = "Select subdistrict From subregistrar where district='" + districts[0] + "'";
					for (Iterator it = session.createSQLQuery(q).list().iterator(); it.hasNext();) {
						helpBox = helpBox + (String) it.next() + "(" + districts[0] + ")<@>";

					}
				}
			}
			return helpBox;
		}
		return q;
	}

	@Override
	public BigDecimal getAllStatusFiles(String status) {
		if (status.contains("+")) {
			status = "R' OR status='NR";
		}
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
				+ "select count(*) as EachTableCount from Balod where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from BalodaBazar where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Bastar where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Bemetara where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Bilaspur where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Dantewada where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Dhamtari where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Durg where 	status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Gariyaband where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from JanjgirChampa where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Jashpur where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Kanker where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Kawardha where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Korba where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Koriya where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Mahasamund where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Mungeli where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Raigarh where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Raipur where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Rajnandgaon where status='" + status + "' UNION ALL \r\n"
				+ "select count(*) as EachTableCount from Sarguja where status='" + status + "'\r\n" + "    )tbl;")
				.list().iterator(); it.hasNext();)
			return (BigDecimal) it.next();
		return new BigDecimal("0");
	}

	@Override
	public BigDecimal getTotalUploadFilesByUid(String uId, String officeLevel) {
		if (officeLevel.equals("District Registrar Office")) {
			List list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {

				if (q == null) {
					q = "select count(*) as EachTableCount from " + it.next();
				} else
					q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next();
			}
			for (Iterator it2 = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
							.hasNext();)
				return (BigDecimal) it2.next();
		}
		if (officeLevel.equals("Deputy Registrar Office")) {
			List list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {
				String subDistrict = (String) it.next();
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
						.list().iterator(); it2.hasNext();)
					if (q == null) {
						q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
								+ subDistrict + "'";
					} else
						q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
								+ " where subdistrict='" + subDistrict + "'";

			}
			for (Iterator it2 = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
							.hasNext();)
				return (BigDecimal) it2.next();
		}
		return null;
	}

	@Override
	public BigDecimal getAllStatusFiles(String status, String uId, String officeLevel) {
		if (officeLevel.equals("District Registrar Office")) {
			List list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {
				if (q == null) {
					q = "select count(*) as EachTableCount from " + it.next() + " where status='" + status + "'";
				} else
					q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next() + " where status='"
							+ status + "'";
			}

			for (Iterator it2 = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
							.hasNext();)
				return (BigDecimal) it2.next();
		}
		if (officeLevel.equals("Deputy Registrar Office")) {
			List<?> list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
			String q = null;
			for (Iterator<?> it = list.iterator(); it.hasNext();) {
				String subDistrict = (String) it.next();
				for (Iterator<?> it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
						.list().iterator(); it2.hasNext();)
					if (q == null) {
						q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
								+ subDistrict + "' and status='" + status + "'";
					} else
						q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
								+ " where subdistrict='" + subDistrict + "' and status='" + status + "'";

			}
			for (Iterator it2 = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
							.hasNext();)
				return (BigDecimal) it2.next();
		}
		return null;
	}

	@Override
	public ArrayList<Register> returnFileDataBySno(String[] snos) {
		ArrayList<Register> records = new ArrayList<Register>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From Register register where register.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((Register) it.next());
		}
		return records;
	}

	@Override
	public String getHelpForAddUser(String help, String key, String value, String uId, String officeLevel1) {
		session = sessionFactory.getCurrentSession();
		String helpBox = "", q = null;
		if (help.equals("getSubDistrict")) {
			for (String subDistrict : value.split(",")) {
				String[] subDistricts = subDistrict.split("\\(");
				q = "Select userId from usersubregistrar where subregistrar='" + subDistricts[0] + "'";
				for (Iterator it = session.createSQLQuery(q).list().iterator(); it.hasNext();) {
					q = "Select userId from users where userid='" + it.next() + "'";
					for (Iterator it1 = session.createSQLQuery(q).list().iterator(); it1.hasNext();) {
						helpBox = helpBox + (String) it1.next() + "(" + subDistricts[0] + ")<@>";
					}

				}
				return helpBox;
			}
		}
		if (help.equals("getDistrict")) {
			String officeLevel = getOfficeLevelByUserId(uId);
			if (!officeLevel.equals("Headquarters / Head Office")) {
				q = "Select district from userdistrict where userid='" + uId + "'";
				for (Iterator it1 = session.createSQLQuery(q).list().iterator(); it1.hasNext();) {
					helpBox = helpBox + (String) it1.next() + "(" + officeLevel1 + ")<@>";
				}

				return helpBox;
			} else {
				q = "Select dName from district ";
				for (Iterator it1 = session.createSQLQuery(q).list().iterator(); it1.hasNext();) {
					helpBox = helpBox + (String) it1.next() + "(" + officeLevel1 + ")<@>";
				}

				return helpBox;
			}
		}

		return helpBox;

	}

	@Override
	public String getLocation(String id, String subDistrict, String district, String param) {

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
				"Select location from " + district + " where fileId='" + id + "' and subdistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (String) it.next();
		return null;
	}

	private BigInteger getCountPendingFileByUploadedDateWithSubDistrict(String uploadDate, String district,
			String uploadedBy, String userId, String subDistrict) {

		String q = null;

		q = "select count(*) from " + district + " where UploadDate='" + uploadDate
				+ "' and status='P' and UploadedBy='" + uploadedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigInteger getCountPendingFileByUploadedDate(String date, String district, String uploadedBy,
			String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) from " + district + " where UploadDate='" + date
						+ "' and status='P' and UploadedBy='" + uploadedBy + "' and SubDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	// Find user to check user table for upload right
	ArrayList<String> getAllUplopadedUsersByDistrict(String district) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select distinct(UploadedBy) from " + district + "").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	ArrayList<String> getAllUplopadedUsersByDistrict(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(UploadedBy) from " + district + " Where (subdistrict='" + subDistrict.get(i)
						+ "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	public ArrayList<Balod> getFilesDetailsByBalod(String status, String userId, String col) {

		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Balod balod where status='" + status + "' AND " + col + "='" + userId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());
		return records;
	}

	public ArrayList<Balod> getFilesDetailsByBalod(String status) {
		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery("From Balod balod where status='" + status + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());
		return records;
	}

	@Override
	public void insertOrUpdateRecord(Bastar copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Bemetara copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Bilaspur copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Dantewada copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Dhamtari copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Durg copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Gariyaband copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(JanjgirChampa copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Jashpur copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Kanker copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Kawardha copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Korba copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Koriya copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Mahasamund copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Mungeli copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Raigarh copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Raipur copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Rajnandgaon copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateRecord(Sarguja copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public BigDecimal getTotalUploadFilesByUser(String uId, String userType, String officeLevel) {
		Users user = null;
		for (Iterator its = sessionFactory.getCurrentSession()
				.createQuery("From Users user where user.userId='" + uId + "'").list().iterator(); its.hasNext();) {
			user = (Users) its.next();
		}
		Boolean uploadRights = user.getUpload();
		Boolean verifyRights = user.getVerify();

		if (uploadRights == true && verifyRights == true) {

			if (officeLevel.equals("Headquarters / Head Office")) {
				for (Iterator it = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
								+ "select count(*) as EachTableCount from Balod UNION ALL \r\n"
								+ "select count(*) as EachTableCount from BalodaBazar UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bastar UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bemetara UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bilaspur UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dantewada UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dhamtari UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Durg UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Gariyaband UNION ALL \r\n"
								+ "select count(*) as EachTableCount from JanjgirChampa UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Jashpur UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kanker UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kawardha UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Korba UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Koriya UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mahasamund UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mungeli UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raigarh UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raipur UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Rajnandgaon UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Sarguja \r\n" + "    )tbl;")
						.list().iterator(); it.hasNext();)
					return (BigDecimal) it.next();
			} else if (officeLevel.equals("District Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {

					if (q == null) {
						q = "select count(*) as EachTableCount from " + it.next() + " where  LENGTH(Location)>2";
					} else
						q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
								+ " where  LENGTH(Location)>2";
				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}
			if (officeLevel.equals("Deputy Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {
					String subDistrict = (String) it.next();
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
							.list().iterator(); it2.hasNext();)
						if (q == null) {
							q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
									+ subDistrict + "' ";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
									+ " where subdistrict='" + subDistrict + "'";

				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}

		} else if (uploadRights == true && verifyRights == false) {

			if (officeLevel.equals("Headquarters / Head Office")) {
				for (Iterator it = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
								+ "select count(*) as EachTableCount from Balod where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from BalodaBazar  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bastar  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bemetara  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bilaspur  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dantewada  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dhamtari  where UploadedBy='" + uId
								+ "' UNION ALL \r\n" + "select count(*) as EachTableCount from Durg  where UploadedBy='"
								+ uId + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Gariyaband  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from JanjgirChampa  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Jashpur  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kanker  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kawardha  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Korba  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Koriya  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mahasamund  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mungeli  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raigarh  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raipur  where UploadedBy='" + uId
								+ "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Rajnandgaon  where UploadedBy='" + uId
								+ "' UNION ALL \r\n" + "select count(*) as EachTableCount from Sarguja \r\n"
								+ "    )tbl;")
						.list().iterator(); it.hasNext();)
					return (BigDecimal) it.next();
			} else if (officeLevel.equals("District Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {

					if (q == null) {
						q = "select count(*) as EachTableCount from " + it.next() + " where UploadedBy='" + uId
								+ "'  and location!='-'";
					} else
						q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
								+ " where UploadedBy='" + uId + "'";
				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}
			if (officeLevel.equals("Deputy Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {
					String subDistrict = (String) it.next();
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
							.list().iterator(); it2.hasNext();)
						if (q == null) {
							q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
									+ subDistrict + "' and UploadedBy='" + uId + "'";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
									+ " where subdistrict='" + subDistrict + "' and UploadedBy='" + uId + "'";

				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}

		} else if (verifyRights == true && uploadRights == false) {

			if (officeLevel.equals("Headquarters / Head Office")) {
				for (Iterator it = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
								+ "select count(*) as EachTableCount from Balod UNION ALL \r\n"
								+ "select count(*) as EachTableCount from BalodaBazar UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bastar UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bemetara UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bilaspur UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dantewada UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dhamtari UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Durg UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Gariyaband UNION ALL \r\n"
								+ "select count(*) as EachTableCount from JanjgirChampa UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Jashpur UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kanker UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kawardha UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Korba UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Koriya UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mahasamund UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mungeli UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raigarh UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raipur UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Rajnandgaon UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Sarguja \r\n" + "    )tbl;")
						.list().iterator(); it.hasNext();)
					return (BigDecimal) it.next();
			} else if (officeLevel.equals("District Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {

					if (q == null) {
						q = "select count(*) as EachTableCount from " + it.next();
					} else
						q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next();
				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}
			if (officeLevel.equals("Deputy Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {
					String subDistrict = (String) it.next();
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
							.list().iterator(); it2.hasNext();)
						if (q == null) {
							q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
									+ subDistrict + "' and LENGTH(Location)>2";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
									+ " where subdistrict='" + subDistrict + "' and LENGTH(Location)>2";

				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}
		}

		return new BigDecimal("0");
	}

	@Override
	public BigDecimal getTotalUploadFilesByUser(String status, String uId, String userType, String officeLevel) {

		Users user = null;
		for (Iterator its = sessionFactory.getCurrentSession()
				.createQuery("From Users user where user.userId='" + uId + "'").list().iterator(); its.hasNext();) {
			user = (Users) its.next();
		}
		Boolean uploadRights = user.getUpload();
		Boolean verifyRights = user.getVerify();

		if (uploadRights == true && verifyRights == true) {

			if (officeLevel.equals("Headquarters / Head Office")) {
				if (status.equals("R") || status.equals("A")) {
					for (Iterator it = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
									+ "select count(*) as EachTableCount from Balod where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from BalodaBazar where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bastar where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bemetara where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bilaspur where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dantewada where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dhamtari where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Durg where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Gariyaband where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from JanjgirChampa where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Jashpur where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kanker where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kawardha where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Korba where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Koriya where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mahasamund where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mungeli where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raigarh where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raipur where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Rajnandgaon where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "') UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Sarguja where status='" + status
									+ "' and (UploadedBy='" + uId + "' OR  VerifiedBy='" + uId + "')  \r\n"
									+ "    )tbl;")
							.list().iterator(); it.hasNext();)
						return (BigDecimal) it.next();
					return new BigDecimal("0");
				}
				if (status.equals("P")) {
					for (Iterator it = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
									+ "select count(*) as EachTableCount from Balod where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from BalodaBazar  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bastar  where  status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bemetara  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bilaspur  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dantewada  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dhamtari  where  status='" + status
									+ "' UNION ALL \r\n" + "select count(*) as EachTableCount from Durg  where status='"
									+ status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Gariyaband  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from JanjgirChampa  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Jashpur  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kanker  where  status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kawardha  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Korba  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Koriya  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mahasamund  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mungeli  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raigarh  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raipur  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Rajnandgaon  where  status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Sarguja where status='" + status
									+ "' \r\n" + "    )tbl;")
							.list().iterator(); it.hasNext();)
						return (BigDecimal) it.next();
					return new BigDecimal("0");
				}

			} else if (officeLevel.equals("District Registrar Office")) {
				if (userType.equals("Administrator")) {
					List list = sessionFactory.getCurrentSession()
							.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
					String q = null;
					for (Iterator it = list.iterator(); it.hasNext();) {

						if (q == null) {
							q = "select count(*) as EachTableCount from " + it.next() + "  where status='" + status
									+ "' and LENGTH(Location)>2";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
									+ " where status='" + status + "' and LENGTH(Location)>2";
					}
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list()
							.iterator(); it2.hasNext();)
						return (BigDecimal) it2.next();
				} else {

				}

			} else if (officeLevel.equals("Deputy Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {
					String subDistrict = (String) it.next();
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
							.list().iterator(); it2.hasNext();)
						if (q == null) {
							q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
									+ subDistrict + "' and status='" + status + "'";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
									+ " where subdistrict='" + subDistrict + "' and status='" + status + "'";

				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}

		} else if (uploadRights == true && verifyRights == false) {
			if (officeLevel.equals("Headquarters / Head Office")) {
				for (Iterator it = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
								+ "select count(*) as EachTableCount from Balod where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from BalodaBazar  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bastar  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bemetara  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Bilaspur  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dantewada  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Dhamtari  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Durg  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Gariyaband  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from JanjgirChampa  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Jashpur  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kanker  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Kawardha  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Korba  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Koriya  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mahasamund  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Mungeli  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raigarh  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Raipur  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Rajnandgaon  where UploadedBy='" + uId
								+ "' and status='" + status + "' UNION ALL \r\n"
								+ "select count(*) as EachTableCount from Sarguja where UploadedBy='" + uId
								+ "' and status='" + status + "' \r\n" + "    )tbl;")
						.list().iterator(); it.hasNext();)
					return (BigDecimal) it.next();
			} else if (officeLevel.equals("District Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {

					if (q == null) {
						q = "select count(*) as EachTableCount from " + it.next() + " where UploadedBy='" + uId
								+ "' and status='" + status + "'";
					} else
						q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
								+ " where UploadedBy='" + uId + "' and status='" + status + "'";
				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}
			if (officeLevel.equals("Deputy Registrar Office")) {
				List list = sessionFactory.getCurrentSession()
						.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'").list();
				String q = null;
				for (Iterator it = list.iterator(); it.hasNext();) {
					String subDistrict = (String) it.next();
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select district From subregistrar where subdistrict='" + subDistrict + "'")
							.list().iterator(); it2.hasNext();)
						if (q == null) {
							q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
									+ subDistrict + "' and UploadedBy='" + uId + "' and status='" + status + "'";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
									+ " where subdistrict='" + subDistrict + "' and UploadedBy='" + uId
									+ "' and status='" + status + "'";

				}
				for (Iterator it2 = sessionFactory.getCurrentSession()
						.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
								.hasNext();)
					return (BigDecimal) it2.next();
			}

		} else if (verifyRights == true && uploadRights == false) {
			if (status.equals("P")) {

				if (officeLevel.equals("Headquarters / Head Office")) {
					for (Iterator it = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
									+ "select count(*) as EachTableCount from Balod where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from BalodaBazar  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bastar  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bemetara  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bilaspur  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dantewada  where  status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dhamtari  where status='" + status
									+ "' UNION ALL \r\n" + "select count(*) as EachTableCount from Durg  where status='"
									+ status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Gariyaband  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from JanjgirChampa  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Jashpur  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kanker  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kawardha  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Korba  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Koriya  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mahasamund  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mungeli  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raigarh  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raipur  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Rajnandgaon  where status='" + status
									+ "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Sarguja where status='" + status
									+ "' \r\n" + "    )tbl;")
							.list().iterator(); it.hasNext();)
						return (BigDecimal) it.next();
				} else if (officeLevel.equals("District Registrar Office")) {
					List list = sessionFactory.getCurrentSession()
							.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
					String q = null;
					for (Iterator it = list.iterator(); it.hasNext();) {

						if (q == null) {
							q = "select count(*) as EachTableCount from " + it.next() + " where status='" + status
									+ "'";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
									+ " where status='" + status + "'";
					}
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list()
							.iterator(); it2.hasNext();)
						return (BigDecimal) it2.next();
				}
				if (officeLevel.equals("Deputy Registrar Office")) {
					List list = sessionFactory.getCurrentSession()
							.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'")
							.list();
					String q = null;
					for (Iterator it = list.iterator(); it.hasNext();) {
						String subDistrict = (String) it.next();
						for (Iterator it2 = sessionFactory.getCurrentSession()
								.createSQLQuery(
										"select district From subregistrar where subdistrict='" + subDistrict + "'")
								.list().iterator(); it2.hasNext();)
							if (q == null) {
								q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
										+ subDistrict + "' and status='" + status + "'";
							} else
								q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
										+ " where subdistrict='" + subDistrict + "' and status='" + status + "'";

					}
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list()
							.iterator(); it2.hasNext();)
						return (BigDecimal) it2.next();
				}

			}

			else {
				if (officeLevel.equals("Headquarters / Head Office")) {
					for (Iterator it = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
									+ "select count(*) as EachTableCount from Balod where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from BalodaBazar  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bastar  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bemetara  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Bilaspur  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dantewada  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Dhamtari  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Durg  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Gariyaband  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from JanjgirChampa  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Jashpur  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kanker  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Kawardha  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Korba  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Koriya  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mahasamund  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Mungeli  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raigarh  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Raipur  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Rajnandgaon  where VerifiedBy='" + uId
									+ "' and status='" + status + "' UNION ALL \r\n"
									+ "select count(*) as EachTableCount from Sarguja where VerifiedBy='" + uId
									+ "' and status='" + status + "' \r\n" + "    )tbl;")
							.list().iterator(); it.hasNext();)
						return (BigDecimal) it.next();
				} else if (officeLevel.equals("District Registrar Office")) {
					List list = sessionFactory.getCurrentSession()
							.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
					String q = null;
					for (Iterator it = list.iterator(); it.hasNext();) {

						if (q == null) {
							q = "select count(*) as EachTableCount from " + it.next() + " where VerifiedBy='" + uId
									+ "' and status='" + status + "'";
						} else
							q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
									+ " where VerifiedBy='" + uId + "' and status='" + status + "'";
					}
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list()
							.iterator(); it2.hasNext();)
						return (BigDecimal) it2.next();
				}
				if (officeLevel.equals("Deputy Registrar Office")) {
					List list = sessionFactory.getCurrentSession()
							.createSQLQuery("Select subregistrar From usersubregistrar where userId='" + uId + "'")
							.list();
					String q = null;
					for (Iterator it = list.iterator(); it.hasNext();) {
						String subDistrict = (String) it.next();
						for (Iterator it2 = sessionFactory.getCurrentSession()
								.createSQLQuery(
										"select district From subregistrar where subdistrict='" + subDistrict + "'")
								.list().iterator(); it2.hasNext();)
							if (q == null) {
								q = "select count(*) as EachTableCount from " + it2.next() + " where subdistrict='"
										+ subDistrict + "' and status='" + status + "' and LENGTH(Location)>2";
							} else
								q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it2.next()
										+ " where subdistrict='" + subDistrict + "' and status='" + status
										+ "' and LENGTH(Location)>2";

					}
					for (Iterator it2 = sessionFactory.getCurrentSession()
							.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list()
							.iterator(); it2.hasNext();)
						return (BigDecimal) it2.next();
				}

			}

		}

		return new BigDecimal("0");
	}

	@Override
	public <S extends CommonModal> ArrayList<Map<String, String>> getAllFilesStatusOneByOneDistricts(String officeLevel,
			String userType, String uId) {
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> districts;
		if (officeLevel.equals("Headquarters / Head Office")) {
			districts = getAllDistricts();
		} else
			districts = getAllDistricts(uId);

		BigDecimal totalFiles = BigDecimal.ZERO;

		for (int i = 0; i < districts.size(); i++) {
			BigDecimal total = BigDecimal.ZERO;
			Map<String, String> mapData = new HashMap<String, String>();
			mapData.put("districtName", districts.get(i));
			BigInteger fileCount = BigInteger.ZERO;
			// By Preeti for only root
			if ((uId.equals("root") && officeLevel.equals("Headquarters / Head Office"))) {
				fileCount = getCountFilesOfDistrict(districts.get(i));

				// get total page from new Temp table
				total = getTotalPageCountFilesOfDistrict(districts.get(i));
				if (total == null) {
					total = BigDecimal.valueOf(0);
				}
			}
			mapData.put("fileCount", fileCount.toString());
			mapData.put("totalPageCount", total.toString());
			// update by ankush
			BigInteger pdfCount = getCountPdfFilesOfDistrict(districts.get(i));
			mapData.put("pdfUpload", pdfCount.toString());
			String str = pdfCount.toString();
			BigDecimal _value = new BigDecimal(str);
			totalFiles = totalFiles.add(_value);
			data.add(mapData);
		}

		Map<String, String> mapData1 = new HashMap<String, String>();
		mapData1.put("totalUploadedFiles", totalFiles.toString());

		data.add(mapData1);

		return data;
	}

	private BigDecimal getTotalPageCountFilesOfDistrict(String district) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select SUM(TotalPage) from " + district)
				.list().iterator(); it.hasNext();) {
			return (BigDecimal) it.next();
		}
		return null;
	}

	private BigInteger getCountFilesOfDistrict(String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select count(*) from " + district).list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	@Override
	public ArrayList<DocumentUploaded> getUploadFileDataByFromDateAndToDate(String district, String subdDistrict,
			String fromDate, String toDate) {

		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		if (subdDistrict.equals("Janjgir-Champa")) {
			subdDistrict = "JanjgirChampa";
		}

		ArrayList<DocumentUploaded> documentUploadeds = new ArrayList<DocumentUploaded>();

		documentUploadeds = searchUploadDataByDateBalod(district, subdDistrict, fromDate, toDate);

		return documentUploadeds;
	}

	private ArrayList<DocumentUploaded> searchUploadDataByDateBalod(String district, String subdDistrict,
			String dateStart, String dateEnd) {

		String driverClass = keys.getDatabasedriver();
		String url = keys.getDatabaseurl();
		String username = keys.getDatabaseuser();
		String password = keys.getDatabasepassword();

		try {
			Class.forName(driverClass);
		} catch (ClassNotFoundException e1) {
			e1.printStackTrace();
		}
		Connection con = null;
		try {
			con = DriverManager.getConnection(url, username, password);
		} catch (SQLException e1) {
			e1.printStackTrace();
		}

		if (con != null) {
			System.out.println("connection created successfully using properties file");
		}

		else {
			System.out.println(" unable to create connection");
		}

		ArrayList<DocumentUploaded> datas = new ArrayList<DocumentUploaded>();

		try {
			Statement stmt = con.createStatement();
			stmt.setMaxRows(100);
			String q = "Select * from DocumentUploaded where subDistrict='" + subdDistrict
					+ "' and STR_TO_DATE(uploadedDate,'%d-%m-%Y') BETWEEN '" + dateStart + "' AND '" + dateEnd + "';";
			// String q="Select * from DocumentUploaded where subDistrict='"+subdDistrict+"'
			// and STR_TO_DATE(LEFT(uploadedDate,LOCATE(' ',uploadedDate)),'%d-%m-%Y')
			// BETWEEN '2011-08-10' AND '2011-09-10';";
			ResultSet rs = stmt.executeQuery(q);
			while (rs.next()) {
				DocumentUploaded data = new DocumentUploaded();
				data.setSno(rs.getInt(1));
				data.setDistrict(rs.getString("District"));
				data.setNoOfFiles(rs.getInt("NoOfFiles"));
				data.setSubDistrict(rs.getString("SubDistrict"));
				data.setUploadedDate(rs.getString("UploadedDate"));
				data.setUserId(rs.getString("UserId"));
				data.setUploadedTime(rs.getString("UploadedTime"));
				datas.add(data);
			}
			con.close();
		} catch (Exception e) {
			System.out.println(e);
		}

		return datas;
	}

	@Override
	public void saveRegisterFileAgain(Register register) {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("Update register set ReturnedTo='" + register.getReturnedTo()
						+ "', OfficialsNameReturner='" + register.getOfficialsNameReturner() + "', ReturnDate='"
						+ register.getReturnDate() + "', DesignationReturner='" + register.getDesignationReturner()
						+ "' where sno='" + register.getSno() + "'");
		query.executeUpdate();
	}

	/*
	 * edit by :-kamal date:22-11-2021 Api note : like query doesn't differentiate
	 * boload and balodbazer district in generate all report . so we have to s
	 * specify differences in between balod and balodBazer district Change in line:-
	 * 8661 - 8678
	 */

	/**
	 * @update @Ankush
	 * @apiNote change total page from new temp table
	 * @since 14-10-2022
	 */
	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistricts(String officeLevel, String userType,
			String uId, boolean rights) {
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> subDistricts;// ??
		List<String> districts = null;
		if (getOfficeLevelByUserId(uId).equals("Headquarters / Head Office")) {
			// subDistricts = getAllSubDistrict();
			// update by ankush on 25-04-2022
			// get all district
			districts = getAllDistricts();
		} else
			// subDistricts = getAllSubDistrictByUserId(uId);
			districts = getDistrictByUserId(uId);

		if (districts == null)
			districts = new ArrayList<String>();
		// logic
		for (String district : districts) {
			if (officeLevel.equals("Headquarters / Head Office"))
				subDistricts = getAllSubDistrictByDistrict(district);
			else
				subDistricts = getAllSubDistrictByUserId(uId, district);
			for (int i = 0; i < subDistricts.size(); i++) {
				BigDecimal total = BigDecimal.ZERO;
				Map<String, String> mapData = new HashMap<String, String>();
				// String district = getDistrictBySubDistrict(subDistricts.get(i));
				mapData.put("districtName", district);
				mapData.put("subDistrictName", subDistricts.get(i));

			
				// update by ankush
				/*
				 * mapData.put("pendingCount",
				 * getCountStatusFilesOfSubDistrict(subDistricts.get(i), "P",
				 * district).toString());
				 */
				
				List<Object[]> countAllTypeStatusOfSubDistrict=getCountAllTypeStatusOfSubDistrict(subDistricts.get(i),district);
				
				for(Object[] ob:countAllTypeStatusOfSubDistrict) {
					
					  String fileCount = ob[0].toString(); 
					  String approvedCount = ob[0].toString().equals("0")?"0":ob[1].toString();
					  String  pendingCount = (new BigInteger(ob[0].toString().equals("0")?"0":ob[2].toString()).add(new BigInteger(ob[0].toString().equals("0")?"0":ob[1].toString()))).toString();
					  String rejectedCount = ob[0].toString().equals("0")?"0":ob[3].toString();
						
						  mapData.put("pendingCount", pendingCount);
						  mapData.put("approvedCount", approvedCount);
						  mapData.put("rejectedCount",rejectedCount);
						  mapData.put("fileCount", fileCount);
						  mapData.put("totalDataSubDistrictWise", fileCount);
						  
							/**
							 * @update @Ankush
							 * @since 20-10-2022
							 * @ApiNote -> find data into temp table
							 */
						  
						  if(!fileCount.equals("0")) {
								if (rights) {
									long totalSumBySubdistrict = tempDataService.totalSumBySubdistrict(district, subDistricts.get(i));
									total = BigDecimal.valueOf(totalSumBySubdistrict);
								} else {
									total = getTotalPageCountFilesOfSubDistrict(subDistricts.get(i), district, rights);
	
								}
						  }
							total = total == null ? BigDecimal.valueOf(0) : total;
							// end update by ankush

							mapData.put("totalPageCount", total.toString());
						  
						  data.add(mapData);
					 
				}
				
				
				
			}
		}

		return data;
	}

	private Map<String, String> setCountAllTypeStatusOfSubDistrict(List<BigInteger> countAllTypeStatusOfSubDistrict) {
		
		return null;
	}

	public List<Object[]> getCountAllTypeStatusOfSubDistrict(String subDistrict, String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		String q="select count(sno),sum(if(status='A',1,0)),sum(if(status='P',1,0)),sum(if(status='R',1,0)) from " + district + " where subDistrict='" + subDistrict + "'";
		List<Object[]>  qsd=sessionFactory.getCurrentSession().createSQLQuery(q).list();
		
	
		return qsd;
	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistrictsForUploadUser(String officeLevel,
			String userType, String uId, boolean rights) {
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> subDistricts;
		List<String> districts = null;
		if (getOfficeLevelByUserId(uId).equals("Headquarters / Head Office")) {
			// subDistricts = getAllSubDistrict();
			// update by ankush on 25-04-2022
			// get all district
			districts = getAllDistricts();
		} else
			// subDistricts = getAllSubDistrictByUserId(uId);
			districts = getDistrictByUserId(uId);

		if (districts == null)
			districts = new ArrayList<String>();

		// logic
		for (String district : districts) {
			// get district by user id, and district
			subDistricts = getAllSubDistrictByUserId(uId, district);

			for (int i = 0; i < subDistricts.size(); i++) {
				BigDecimal total = BigDecimal.ZERO;
				Map<String, String> mapData = new HashMap<String, String>();
				// String district = getDistrictBySubDistrict(subDistricts.get(i));
				mapData.put("districtName", district);
				mapData.put("subDistrictName", subDistricts.get(i));

				total = getTotalPageCountFilesOfSubDistrict(subDistricts.get(i), district, rights);
				if (total == null) {
					total = BigDecimal.valueOf(0);
				}
				mapData.put("totalPageCount", total.toString());
				mapData.put("pendingCount",
						getCountStatusFilesOfSubDistrict(subDistricts.get(i), "NP", district).toString());
				mapData.put("approvedCount", (getCountStatusFilesOfSubDistrict(subDistricts.get(i), "P", district)
						.add(getCountStatusFilesOfSubDistrict(subDistricts.get(i), "A", district)).toString()));
				mapData.put("rejectedCount",
						getCountStatusFilesOfSubDistrict(subDistricts.get(i), "NR", district).toString());
				mapData.put("fileCount", getCountFilesOfSubDistrict(subDistricts.get(i), district).toString());
				mapData.put("totalDataSubDistrictWise",
						getAllCountFilesOfSubDistrict(subDistricts.get(i), district).toString());
				data.add(mapData);
			}
		}
		return data;
	}

	public BigInteger getCountFilesOfSubDistrict(String subDistrict, String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) from " + district + " where subDistrict='" + subDistrict + "'").list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	public BigInteger getCountStatusFilesOfSubDistrict(String subDistrict, String status, String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select count(*) from " + district
				+ " where Status='" + status + "' and subDistrict='" + subDistrict + "'").list().iterator(); it
						.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigInteger getAllCountFilesOfSubDistrict(String subDistrict, String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) from " + district + " where subDistrict='" + subDistrict + "'").list()
				.iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigDecimal getTotalPageCountFilesOfSubDistrict(String subDistrict, String district, boolean rights) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select SUM(TotalPage) from " + district + " where subDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (BigDecimal) it.next();
		return BigDecimal.ZERO;
	}

	@Override
	public ArrayList<Map<String, String>> getAllDistrictsWithInformation(String uId, String status, String district,
			String subDistrict, String userType, String officeLevel) {

		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		// Find all users in this district in userdistrict table
		ArrayList<String> allUploadedUsersIdInDistrict;

		if (!officeLevel.equals("Deputy Registrar Office"))
			allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrictAndSubDistrict(district, subDistrict);
		else
			allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrict(district, uId);

		for (int j = 0; j < allUploadedUsersIdInDistrict.size(); j++) {
			if (district.equals("Balod")) {

				ArrayList<Balod> balodData = null;

				balodData = getFilesDetailsByBalodWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			}

			else if (district.equals("BalodaBazar")) {
				ArrayList<BalodaBazar> balodData = null;

				balodData = getFilesDetailsByBalodaBazarWithSubDistrict(status, uId,
						allUploadedUsersIdInDistrict.get(j), "UploadedBy", subDistrict);

				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bastar")) {
				ArrayList<Bastar> balodData = null;
				balodData = getFilesDetailsByBastarWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bemetara")) {

				ArrayList<Bemetara> balodData = null;
				balodData = getFilesDetailsByBemetaraWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bilaspur")) {
				ArrayList<Bilaspur> balodData = null;
				balodData = getFilesDetailsByBilaspurWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dantewada")) {
				ArrayList<Dantewada> balodData = null;
				balodData = getFilesDetailsByDantewadaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = null;
				balodData = getFilesDetailsByDhamtariWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = null;
				balodData = getFilesDetailsByDurgWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = null;
				balodData = getFilesDetailsByGariyabandWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = null;
				balodData = getFilesDetailsByJanjgirChampaWithSubDistrict(status, uId,
						allUploadedUsersIdInDistrict.get(j), "UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = null;
				balodData = getFilesDetailsByJashpurWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = null;
				balodData = getFilesDetailsByKankerWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = null;
				balodData = getFilesDetailsByKawardhaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = null;
				balodData = getFilesDetailsByKorbaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = null;
				balodData = getFilesDetailsByKoriyaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = null;
				balodData = getFilesDetailsByMahasamundWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mungeli")) {
				ArrayList<Mungeli> balodData = null;
				balodData = getFilesDetailsByMungeliWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = null;
				balodData = getFilesDetailsByRaigarhWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = null;
				balodData = getFilesDetailsByRaipurWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = null;
				balodData = getFilesDetailsByRajnandgaonWithSubDistrict(status, uId,
						allUploadedUsersIdInDistrict.get(j), "UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = null;
				balodData = getFilesDetailsBySargujaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
						"UploadedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
								allUploadedUsersIdInDistrict.get(j), subDistrict);
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", subDistrict);
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			}

		}

		HashSet<Map<String, String>> hs = new HashSet<>(data);
		for (int i = 0; i < hs.size(); i++) {
			Iterator<Map<String, String>> dataItr = hs.iterator();
			while (dataItr.hasNext()) {
				Map<String, String> data2 = dataItr.next();
				if (data2.get("pandingFiles").equals("0")) {
					dataItr.remove();
				}
			}
		}

		// HashSet<Map<String, String>> hs=new HashSet<>(data);

		data1 = new ArrayList<>(hs);

		return data1;

	}

	private ArrayList<Sarguja> getFilesDetailsBySargujaWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Sarguja balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Sarguja> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Sarguja) it.next());

		return records;
	}

	private ArrayList<Rajnandgaon> getFilesDetailsByRajnandgaonWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Rajnandgaon balod where status='" + status + "' AND " + string2 + "='" + string
				+ "' AND subdistrict='" + subDistrict + "'";

		ArrayList<Rajnandgaon> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());

		return records;
	}

	private ArrayList<Raipur> getFilesDetailsByRaipurWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Raipur balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Raipur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raipur) it.next());

		return records;
	}

	private ArrayList<Raigarh> getFilesDetailsByRaigarhWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Raigarh balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Raigarh> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raigarh) it.next());

		return records;
	}

	private ArrayList<Mungeli> getFilesDetailsByMungeliWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Mungeli balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Mungeli> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mungeli) it.next());

		return records;
	}

	private ArrayList<Mahasamund> getFilesDetailsByMahasamundWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Mahasamund balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Mahasamund> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());

		return records;
	}

	private ArrayList<Koriya> getFilesDetailsByKoriyaWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Koriya balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Koriya> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Koriya) it.next());

		return records;
	}

	private ArrayList<Korba> getFilesDetailsByKorbaWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Korba balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Korba> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Korba) it.next());

		return records;
	}

	private ArrayList<Kawardha> getFilesDetailsByKawardhaWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Kawardha balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Kawardha> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kawardha) it.next());

		return records;
	}

	private ArrayList<Kanker> getFilesDetailsByKankerWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Kanker balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Kanker> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kanker) it.next());

		return records;
	}

	private ArrayList<Jashpur> getFilesDetailsByJashpurWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Jashpur balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Jashpur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Jashpur) it.next());

		return records;
	}

	private ArrayList<JanjgirChampa> getFilesDetailsByJanjgirChampaWithSubDistrict(String status, String uId,
			String string, String string2, String subDistrict) {
		String q = null;
		q = "From JanjgirChampa balod where status='" + status + "' AND " + string2 + "='" + string
				+ "' AND subdistrict='" + subDistrict + "'";

		ArrayList<JanjgirChampa> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());

		return records;
	}

	private ArrayList<Gariyaband> getFilesDetailsByGariyabandWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Gariyaband balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Gariyaband> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());

		return records;
	}

	private ArrayList<Durg> getFilesDetailsByDurgWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Durg balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Durg> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Durg) it.next());

		return records;
	}

	private ArrayList<Dhamtari> getFilesDetailsByDhamtariWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Dhamtari balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Dhamtari> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());

		return records;
	}

	private ArrayList<Dantewada> getFilesDetailsByDantewadaWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Dantewada balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Dantewada> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dantewada) it.next());

		return records;
	}

	private ArrayList<Bilaspur> getFilesDetailsByBilaspurWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Bilaspur balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Bilaspur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());

		return records;
	}

	private ArrayList<Bemetara> getFilesDetailsByBemetaraWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Bemetara balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Bemetara> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bemetara) it.next());

		return records;
	}

	private ArrayList<Bastar> getFilesDetailsByBastarWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Bastar balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Bastar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bastar) it.next());

		return records;
	}

	private ArrayList<Balod> getFilesDetailsByBalodWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From Balod balod where status='" + status + "' AND " + string2 + "='" + string + "' AND subdistrict='"
				+ subDistrict + "'";

		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());

		return records;
	}

	private ArrayList<BalodaBazar> getFilesDetailsByBalodaBazarWithSubDistrict(String status, String uId, String string,
			String string2, String subDistrict) {
		String q = null;
		q = "From BalodaBazar balod where status='" + status + "' AND " + string2 + "='" + string
				+ "' AND subdistrict='" + subDistrict + "'";

		ArrayList<BalodaBazar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());

		return records;
	}

	private ArrayList<String> getAllUplopadedUsersByDistrictAndSubDistrict(String district, String subDistrict) {
		// Find user to check user table for upload right
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"Select distinct(UploadedBy) from " + district + " where subDistrict='" + subDistrict + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	@Override
	public ArrayList<Register> retrieveAllFileRecords(String district, String subDistrict) {
		ArrayList<Register> registerData = new ArrayList<Register>();
		List list = sessionFactory.getCurrentSession().createQuery("From Register register where register.district='"
				+ district + "' and register.subDistrict='" + subDistrict + "' and register.returnDate IS NULL").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			registerData.add((Register) it.next());
		return registerData;
	}

	@Override
	public String savePdfFileIntoDB(MultipartFile pdfFile, String fileName, String district, String subDistrict,
			Integer currentRequest) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String fileName1 = fileName.substring(0, fileName.lastIndexOf("."));
		String query = "select e.sno from " + district + " e where e.fileId='" + fileName1 + "' and e.subDistrict='"+subDistrict+"'";
		List sno = sessionFactory.getCurrentSession().createQuery(query).list();

		if (sno != null && sno.size() > 0) {

			/* check file already exits or not */

			String[] arrayOfFilename = fileName1.split("[A-Z]");
			String volumeNo = arrayOfFilename[0];

			boolean volumeExistsInVolumeSequence = commonService.isVolumeExistsInVolumeSequence(district, subDistrict,
					volumeNo);

			if (volumeExistsInVolumeSequence)
				return "The Volume of File Id :" + fileName1 + " does not exist ";

			query = "select e.location from " + district + " e where e.sno=" + sno.get(0) + "";

			List list = sessionFactory.getCurrentSession().createQuery(query).list();

			String already = list.get(0).toString();

			if (already.length() > 3) {
				/// file allready exits
				return "Allready Uploaded";
			}

			query = "select e.uploadDate from " + district + " e where e.sno=" + sno.get(0) + "";
			List uploadDate = sessionFactory.getCurrentSession().createQuery(query).list();
			String date = uploadDate.get(0).toString();

			String fileLocation = utils.generateFilePath2(date, subDistrict);

			try {

				Files.write(pdfFile.getBytes(), new File(fileLocation + fileName));

				if (!new File(fileLocation + fileName).exists()) {
					Files.write(pdfFile.getBytes(), new File(fileLocation + fileName));
				}

				int pageCount = FileUtils.pageCount(fileName, fileLocation);

				query = "Update " + district + " e set e.location='" + fileLocation + "', e.totalPage=" + pageCount
						+ " where e.sno=" + sno.get(0) + "";
				int executeUpdate = sessionFactory.getCurrentSession().createQuery(query).executeUpdate();
				if (executeUpdate > 0) {
					///// all result success

					// save in to Temp Data Table
					try {

						/**
						 * @updateBy @Ankush
						 * @since 10-10-2022
						 * @ApiNote update data into Temp Pages table
						 */
						tempDataService.updateDataIntoTempTable(district, subDistrict, fileName1, pageCount);
					} catch (Exception exception) {
						exception.printStackTrace();
					}
					return "Success";
				} else {
					return "Try Again.!!";
				}
			} catch (IOException e) {
				e.printStackTrace();
				return "Try again.!!";
			}
		} else {
			// pdf name not matched
			return "invalid PDF Name";
		}

	}

	/* create by ankush 15-11-2021 */
	private <E> ArrayList<E> removeDuplicate(ArrayList<E> list, String fieldName) {
		ArrayList<E> arrayList = new ArrayList<>();
		for (E element : list) {
			boolean isDuplicat = false;
			for (E newElement : arrayList) {
				try {
					Field field = element.getClass().getDeclaredField(fieldName);
					field.setAccessible(true);
					String oldValue = (String) field.get(element);

					field = newElement.getClass().getDeclaredField(fieldName);
					field.setAccessible(true);
					String newValue = (String) field.get(newElement);
					if (oldValue.equals(newValue)) {
						isDuplicat = true;
					}
				} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
					e.printStackTrace();
					return list;
				}    catch (Exception e) {
					return list;
				}

			}
			if (!isDuplicat) {
				arrayList.add(element);
			}
		}
		return arrayList;
	}

	// create by ankush
	private BigInteger getCountPdfFilesOfDistrict(String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		return (BigInteger) sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) from " + district + " where LENGTH(Location)>2").list().get(0);

	}

	/**
	 * @updated By Mitesh Sharma
	 * @update date 21-04-2023
	 */
	@Override
	public ArrayList<Map<String, String>> getAllMissingPDFOneByOneSubDistricts(final String officeLevel, List<String> listOfDistrict) {
		
		Supplier<Map<String, String>> mapSuplier=()-> new HashMap<>(); 		
		
		Function<Object[],Map<String, String>> mapFunction=(listOfObjectArray)->{
		Map<String,String> childMap = mapSuplier.get();
		childMap.put("districtName", listOfObjectArray[0].toString());
		childMap.put("subDistrictName", listOfObjectArray[1].toString());
		childMap.put("missingPdfFileId",listOfObjectArray[2].toString());
		return childMap;
		};
		
		Function<String, String> getData=dis ->  dis.contains("(")?dis.substring(0,dis.lastIndexOf("(")):dis;
	   
	   if(listOfDistrict.isEmpty())
		   listOfDistrict= getAllDistricts();
	  
	   return   listOfDistrict.stream().map(m-> getData.apply(m))
							    .flatMap(d-> getAllMissingPDF(d).stream())
							    .map(g->mapFunction.apply(g))
							    .collect(Collectors.toCollection(ArrayList::new)); 
	     
		
	}
	
	private List<Object[]> getAllMissingPDF(String district) {
		String	q = "select district,subdistrict,fileId  from "+district+" where location='-'  order by subdistrict asc";
		List<Object[]> records = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		
		return records;
	}





	@Override
	public String getTempLocation(String fileId, String department) {

		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select location from DataEntry where fileId='" + fileId + "'").list().iterator(); it
						.hasNext();)
			return (String) it.next();
		return null;
	}

	@Override
	public boolean isRecordExists(String fileNo, String district, String column) {
		if (!sessionFactory.getCurrentSession().createSQLQuery("Select fileId from " + district + " where " + column
				+ "='" + fileNo + "' AND district='" + district + "'").list().isEmpty())
			return true;
		return false;
	}

	@Override
	public boolean isFileExists(String district, String subDistrict, String fileId) {
		// for main table
		List<?> list = sessionFactory.getCurrentSession().createQuery("select e.sno from " + district
				+ " e where e.fileId='" + fileId + "' and subDistrict='" + subDistrict + "'").list();
		if (list.isEmpty()) {
			return false;
		}
		return true;
	}

	@Override
	public boolean isFileExistForDataEntry(String district, String subDistrict, String fileId) {
		// for data entry table
		List<?> list = sessionFactory.getCurrentSession().createQuery("select e.sno from DataEntry e where e.fileId='"
				+ fileId + "' and e.districts='" + district + "' and  e.subDistrict='" + subDistrict + "'").list();
		if (list.isEmpty()) {
			return false;
		}
		return true;
	}

	@Override
	public void saveDataForDataEntry(DataEntry dataEntry) {
		sessionFactory.getCurrentSession().saveOrUpdate(dataEntry);
	}

	@Override
	public ArrayList<Register> returnFileDataByValidation(String district, String subDistrict) {
		ArrayList<Register> records = new ArrayList<Register>();
		session = sessionFactory.getCurrentSession();
		String q = "From Register register where register.subDistrict='" + subDistrict + "' and register.district='"
				+ district + "' and register.returnDate!='null'";
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			records.add((Register) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<UploadUsers> getALLUploadUser() {
		ArrayList<UploadUsers> records = new ArrayList<UploadUsers>();
		session = sessionFactory.getCurrentSession();
		String q = FETCH_UPLOADUSERS_FROM_UPLOADUSERS;

		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			records.add((UploadUsers) it.next());
		}
		return records;
	}

	@Override
	public int getUploadUserDisable(String user) {
		session = sessionFactory.getCurrentSession();
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("DELETE FROM uploadusers WHERE userid= '" + user + "'");
		int executeUpdate = query.executeUpdate();
		/*
		 * SQLQuery query1 = sessionFactory.getCurrentSession()
		 * .createSQLQuery("update dataentry set AssignUser='-' WHERE assignUser= '" +
		 * user + "'");
		 * 
		 * query1.executeUpdate();
		 * 
		 */

		SQLQuery query1 = sessionFactory.getCurrentSession()
				.createSQLQuery("DELETE FROM dataentry WHERE assignUser= '" + user + "'");

		query1.executeUpdate();

		SQLQuery query2 = sessionFactory.getCurrentSession()
				.createSQLQuery("DELETE FROM uploaduserdistrict WHERE userid= '" + user + "'");

		query2.executeUpdate();

		return executeUpdate;
	}

	@Override
	public ArrayList<UploadUsers> getUploadUserDistrict(String district, String userid) {
		ArrayList<UploadUsers> records = new ArrayList<UploadUsers>();
		session = sessionFactory.getCurrentSession();
		String q1 = "From UploadUsers r where r.district like '%" + district + "%'";

		List list1 = sessionFactory.getCurrentSession().createQuery(q1).list();
		for (Iterator it = list1.iterator(); it.hasNext();) {
			records.add((UploadUsers) it.next());
		}
		return records;

	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(String officeLevel,
			String userType, String uId) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> subDistricts;
		List<String> districts = null;

		if (getOfficeLevelByUserId(uId).equals("Headquarters / Head Office")) {
			// update by ankush on 25-04-2022
			// get all district
			districts = getAllDistricts();
		} else
			districts = getDistrictByUserId(uId);

		if (districts == null)
			districts = new ArrayList<String>();
		// logic
		for (String district : districts) {
			// get district by user id, and district
			subDistricts = getAllSubDistrictByUserId(uId, district);
			for (int i = 0; i < subDistricts.size(); i++) {
				BigDecimal total = BigDecimal.ZERO;
				Map<String, String> mapData = new HashMap<String, String>();
				mapData.put("districtName", district);
				mapData.put("subDistrictName", subDistricts.get(i));

				total = getTotalPageCountFilesOfSubDistrict(subDistricts.get(i), district, false);
				if (total == null) {
					total = BigDecimal.valueOf(0);
				}
				mapData.put("totalPageCount", total.toString());
				mapData.put("pendingCount",
						getCountStatusFilesOfSubDistrict(subDistricts.get(i), "P", district).toString());
				mapData.put("pdfUpload", getCountPdfFilesOfDistrict(district, subDistricts.get(i)).toString());
				mapData.put("fileCount", getCountFilesOfSubDistrict(subDistricts.get(i), district).toString());
				data.add(mapData);
			}
		}
		return data;

	}

	// create by ankush
	private BigInteger getCountPdfFilesOfDistrict(String district, String subDistrict) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		return (BigInteger) sessionFactory.getCurrentSession().createSQLQuery(
				"select count(*) from " + district + " where subDistrict='" + subDistrict + "' and LENGTH(Location)>2")
				.list().get(0);

	}

	@Override
	public ArrayList<Register> returnFileDataByParam(ArrayList<String> params) {
		ArrayList<Register> records = new ArrayList<Register>();
		String q = null;
		if (!params.isEmpty()) {
			for (String param : params) {
				if (q == null) {
					if (params.contains("Balod@district") || params.contains("Balod@subDistrict")) {
						q = "From Register register where (register." + param.substring(param.indexOf("@") + 1) + " = '"
								+ param.substring(0, param.indexOf("@")) + "' or register."
								+ param.substring(param.indexOf("@") + 1) + " = '"
								+ param.substring(0, param.indexOf("@")) + "' or register."
								+ param.substring(param.indexOf("@") + 1) + " = '"
								+ param.substring(0, param.indexOf("@")) + "')";
					} else
						q = "From Register register where (register." + param.substring(param.indexOf("@") + 1)
								+ " like '" + param.substring(0, param.indexOf("@")) + "%' or register."
								+ param.substring(param.indexOf("@") + 1) + " like '%"
								+ param.substring(0, param.indexOf("@")) + "' or register."
								+ param.substring(param.indexOf("@") + 1) + " like '%"
								+ param.substring(0, param.indexOf("@")) + "%')";
				} else
					q = q + " and (register." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "' or register."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%')";
			}
		} else
			q = "From Register register";
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			records.add((Register) it.next());
		}
		return records;
	}

	@Override
	public String getVerifyUserHelp(String obj, String key, String value, String uId) {
		session = sessionFactory.getCurrentSession();
		String helpBox = "", q = null;
		if (obj.equals("getUser")) {
			for (String subDistrict : value.split(",")) {
				String[] subDistricts = subDistrict.split("\\(");
				q = "Select userId from qCUserDistrict where SubDistrict like '" + subDistricts[0] + "'";
				for (Iterator it = session.createSQLQuery(q).list().iterator(); it.hasNext();) {
					helpBox = helpBox + (String) it.next() + "(" + subDistricts[0] + ")<@>";
				}
			}
			return helpBox;
		}
		return null;
	}

	@Override
	public List<Logs> generateLogsReportByUserId(String userId) {
		return sessionFactory.getCurrentSession().createQuery("From Logs log where log.userId='" + userId + "'").list();
	}

	@Override
	public List<Logs> generateLogsReportByDocno(String userId, String docno) {
		String q = "From Logs log where (log.userId LIKE '%" + userId + "%')  and (log.activity LIKE '%" + docno
				+ "%')";
		return sessionFactory.getCurrentSession().createQuery(q).list();
	}

	@Override
	public void deleteFileByFileIdAndDistrict(String son, String district) {
		String q = "Delete From " + district + "  where Sno='" + son + "'";
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery(q);
		createSQLQuery.executeUpdate();
	}

	@Override
	public List<UploadLog> generateLogsReportByUserIdForDataEntry(String userId) {
		return sessionFactory.getCurrentSession().createQuery("From UploadLog log where log.userId='" + userId + "'")
				.list();
	}

	@Override
	public List<VerifyLog> generateLogsReportByUserIdForTesting(String userId) {
		return sessionFactory.getCurrentSession().createQuery("From VerifyLog log where log.userId='" + userId + "'")
				.list();
	}

	@Override
	public List<VerifyLog> generateLogsReportByDocNoForTesting(String userId, String docno) {
		String q = "From VerifyLog log where (log.userId LIKE '%" + userId + "%')  and (log.activity LIKE '%" + docno
				+ "%')";
		return sessionFactory.getCurrentSession().createQuery(q).list();
	}

	@Override
	public List<UpdateTrackLogs> generateLogsReportByUserIdForTestingUpdate(String userId) {
		return sessionFactory.getCurrentSession()
				.createQuery("From UpdateTrackLogs log where log.userId='" + userId + "'").list();
	}

	@Override
	public void deleteVolumeFromRegister(String sno) {
		String q = "Delete From Register  where Sno='" + sno + "'";
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery(q);
		createSQLQuery.executeUpdate();
	}

	@Override
	public CommonModal getSnoFromFileId(String fileId, String district, String subDistrict) {
		String q = null;

		q = " From " + district + " b where b.fileId='" + fileId + "' AND b.subDistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createQuery(q).list().iterator(); it.hasNext();)
			return (CommonModal) it.next();
		return null;

	}

	// create by ankush on 28-01-2022
	@Override
	public ArrayList<Map<String, String>> getAllFilesOneByOneSubDistrictByUserId(String officeLevel, String userType,
			String uId, boolean rights) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> subDistricts = null;
		List<String> districts = null;

		if (officeLevel.equals("Headquarters / Head Office")) {
			// subDistricts = getAllSubDistrict();

			// update by ankush on 25-04-2022
			// get all district
			districts = getAllDistricts();
		} else
			districts = getDistrictByUserId(uId);

		if (districts == null)
			districts = new ArrayList<String>();
		// logic
		for (String district : districts) {
			// get district by user id, and district
			if (officeLevel.equals("Headquarters / Head Office"))
				subDistricts = getAllSubDistrictByDistrict(district);
			else
				subDistricts = getAllSubDistrictByUserId(uId, district);
			for (int i = 0; i < subDistricts.size(); i++) {
				BigDecimal total = BigDecimal.ZERO;
				Map<String, String> mapData = new HashMap<String, String>();
				// String district = getDistrictBySubDistrict(subDistricts.get(i));
				mapData.put("districtName", district);
				mapData.put("subDistrictName", subDistricts.get(i));

				// total pages

				/**
				 * @update @Ankush
				 * @since 20-10-2022
				 * @apiNote -> find data into Temp table
				 */
				List<Object[]> countAllTypeStatusOfSubDistrict=getCountAllTypeStatusOfSubDistrictAndUserId(subDistricts.get(i),district, uId);

				for(Object[] ob:countAllTypeStatusOfSubDistrict) {
					//count,NP,P,A,NR
					  String fileCount = ob[0].toString(); 
					  String  pendingCount = ob[0].toString().equals("0")?"0":ob[1].toString(); 
					  String approvedCount = (new BigInteger(ob[0].toString().equals("0")?"0":ob[2].toString()).add(new BigInteger(ob[0].toString().equals("0")?"0":ob[3].toString()))).toString();
					  String rejectedCount = ob[0].toString().equals("0")?"0":ob[4].toString();
					  
						  mapData.put("pendingCount", pendingCount);
						  mapData.put("approvedCount", approvedCount);
						  mapData.put("rejectedCount",rejectedCount);
						  mapData.put("fileCount", fileCount);
						  mapData.put("totalDataSubDistrictWise", fileCount);
						  
							/**
							 * @update @Ankush
							 * @since 20-10-2022
							 * @ApiNote -> find data into temp table
							 */
						  
						  if(!fileCount.equals("0")) {
							  if (rights) {
									long totalSumBySubdistrict = this.tempDataService.totalSumBySubdistrict(district,
											subDistricts.get(i));
									total = BigDecimal.valueOf(totalSumBySubdistrict);
								} else {
									total = getTotalPageCountFilesOfSubDistrictByUId(subDistricts.get(i), district, rights, uId);
								}
						  }
							total = total == null ? BigDecimal.valueOf(0) : total;
							// end update by ankush

							mapData.put("totalPageCount", total.toString());
						  
						  data.add(mapData);
			}
		}
		}
		return data;
	}

	private List<Object[]> getCountAllTypeStatusOfSubDistrictAndUserId(String subDistrict, String district, String uId) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		String q="select count(sno),sum(if(status='NP',1,0)),sum(if(status='P',1,0)),sum(if(status='A',1,0)),sum(if(status='NR',1,0)) from " + district + " where subDistrict='" + subDistrict + "' and UploadedBy='" + uId + "'";
		List<Object[]>  qsd=sessionFactory.getCurrentSession().createSQLQuery(q).list();
		return qsd;
	}


	private BigDecimal getTotalPageCountFilesOfSubDistrictByUId(String subDistrict, String district, boolean rights,
			String uId) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("select SUM(TotalPage) from " + district
				+ " where subDistrict='" + subDistrict + "' and UploadedBy='" + uId + "'").list().iterator(); it
						.hasNext();)
			return (BigDecimal) it.next();
		return BigDecimal.ZERO;
	}

	@Override
	public List<Map<String, String>> getUserWorkReport(String district, String subDistrict, String userId) {

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		if (userId.contains("(")) {
			userId = userId.substring(0, userId.lastIndexOf("("));
		}

		String query = "select d from UploadLog d where d.userId='" + userId + "' and d.activity like '%" + district
				+ "%' and d.activity like '%" + subDistrict + "%'";

		List<UploadLog> list = sessionFactory.getCurrentSession().createQuery(query).list();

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
	public String getFileIdBySno(int parseInt, String subDistrict, String district) {
		for (Iterator<?> it = sessionFactory.getCurrentSession().createSQLQuery("Select fileId from " + district
				+ " where sno='" + parseInt + "' and subdistrict='" + subDistrict + "'").list().iterator(); it
						.hasNext();)
			return (String) it.next();
		return null;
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

				String query = "select count(*) from UploadLog d where d.userId='" + userId[i]
						+ "' and (d.activity like '%" + work + "%' and d.date ='" + newDate + "')";

				List list = sessionFactory.getCurrentSession().createQuery(query).list();
				if (!list.isEmpty()) {
					Map<String, String> map = new HashMap<>();
					map.put("District", district);
					map.put("subDistrict", subDistrict);
					map.put("userId", userId[i]);
					map.put("DataEntryFile", String.valueOf(list.get(0)));
					map.put("date", newDate);
					allData.add(map);
				}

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

				String query = "select count(*) from UploadLog d where d.userId='" + userId[i]
						+ "' and (d.activity like '%" + work + "%' and STR_TO_DATE(d.date,'%d-%m-%Y') BETWEEN '"
						+ fromDate + "' and '" + lastDayofMonth + "' )";

				List list = sessionFactory.getCurrentSession().createQuery(query).list();

				if (!list.isEmpty()) {
					Map<String, String> map = new HashMap<>();
					map.put("District", district);
					map.put("subDistrict", subDistrict);
					map.put("userId", userId[i]);
					map.put("DataEntryFile", String.valueOf(list.get(0)));
					map.put("fromDate", fromDateFormated);
					map.put("toDate", lastDayofMonthFormated);
					allData.add(map);
				}

			}
		} catch (Exception e) {
			System.out.println(e);
		}

		return allData;
	}

	// For Approved
	@SuppressWarnings("unlikely-arg-type")
	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status) {
		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		ArrayList<String> districts = null;
		if (getOfficeLevelByUserId(uId).equals("Headquarters / Head Office")) {
			districts = getAllDistricts();
		} else
			districts = getAllDistricts(uId);

		String officeLevel = getOfficeLevelByUserId(uId);

		Iterator<String> districtsIterator = districts.iterator();
		while (districtsIterator.hasNext()) {
			String district = districtsIterator.next();
			if (district.equals("Janjgir-Champa")) {
				district = "JanjgirChampa";
			}
			// Find all users in this district in userdistrict table
			ArrayList<String> allApprovedUsersIdInDistrict = null;
			if (!officeLevel.equals("Deputy Registrar Office"))
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrict(district);
			else
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrict(district, uId);

			for (int j = 0; j < allApprovedUsersIdInDistrict.size(); j++) {
				if (district.equals("Balod")) {

					ArrayList<Balod> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBalod(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByBalodWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}

				}

				else if (district.equals("BalodaBazar")) {

					ArrayList<BalodaBazar> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBalodaBazar(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByBalodaBazarWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Bastar")) {

					ArrayList<Bastar> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBastar(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByBastarWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Bemetara")) {
					ArrayList<Bemetara> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBemetara(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByBemetaraWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Bilaspur")) {

					ArrayList<Bilaspur> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBilaspur(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByBilaspurWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Dantewada")) {

					ArrayList<Dantewada> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByDantewada(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByDantewadaWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Dhamtari")) {

					ArrayList<Dhamtari> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByDhamtari(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByDhamtariWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Durg")) {

					ArrayList<Durg> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByDurg(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByDurgWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Gariyaband")) {

					ArrayList<Gariyaband> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByGariyaband(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByGariyabandWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("JanjgirChampa")) {

					ArrayList<JanjgirChampa> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByJanjgirChampa(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByJanjgirChampaWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Jashpur")) {

					ArrayList<Jashpur> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByJashpur(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByJashpurWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Kanker")) {

					ArrayList<Kanker> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKanker(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByKankerWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Kawardha")) {

					ArrayList<Kawardha> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKawardha(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByKawardhaWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Korba")) {

					ArrayList<Korba> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKorba(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByKorbaWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Koriya")) {

					ArrayList<Koriya> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKoriya(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByKoriyaWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Mahasamund")) {

					ArrayList<Mahasamund> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByMahasamund(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByMahasamundWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Mungeli")) {

					ArrayList<Mungeli> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByMungeli(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByMungeliWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Raigarh")) {

					ArrayList<Raigarh> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByRaigarh(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByRaigarhWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Raipur")) {

					ArrayList<Raipur> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByRaipur(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsByRaipurWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Rajnandgaon")) {

					ArrayList<Rajnandgaon> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByRajnandgaon(status, allApprovedUsersIdInDistrict.get(j),
								"VerifiedBy");
					else
						balodData = getFilesDetailsByRajnandgaonWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Sarguja")) {

					ArrayList<Sarguja> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsBySarguja(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy");
					else
						balodData = getFilesDetailsBySargujaWithSubDistrict(status, uId,
								allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						if (!officeLevel.equals("Deputy Registrar Office")) {
							subDistrictList = getAllSubDistrictByDistrict(district);
							for (int k = 0; k < subDistrictList.size(); k++) {
								Map<String, String> map = new HashMap<String, String>();
								totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(),
										district, allApprovedUsersIdInDistrict.get(j), subDistrictList.get(k));
								map.put("approvedDistrictName", district);
								map.put("approvedSubDistrictName", subDistrictList.get(k));
								map.put("approvedData", balodData.get(i).getVerifiedDate());
								map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
								map.put("approvedFiles", totalData.toString());
								data.add(map);
							}
						} else {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, balodData.get(i).getSubDistrict());

							map.put("approvedDistrictName", district);
							map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
							map.put("approvedData", balodData.get(i).getVerifiedDate());
							map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
							map.put("approvedFiles", totalData.toString());
							data.add(map);
						}

					}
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
		}

		return data1;
	}

	private ArrayList<String> getAllApprovedUsersByDistrict(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(VerifiedBy) from " + district + " Where (subdistrict='" + subDistrict.get(i)
						+ "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		users.remove("-");
		return users;
	}

	private ArrayList<String> getAllApprovedUsersByDistrict(String district) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select distinct(VerifiedBy) from " + district + " where status='A'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<Balod> getFilesDetailsByBalodWithSubDistrict(String status, String userId, String uploadedUser,
			String string2) {

		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Balod", userId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Balod balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());

		return records;
	}

	private BigInteger getCountApprovedFileByApprovedDate(String date, String district, String verifiedBy,
			String subDistrict) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("select count(*) from " + district + " where VerifiedDate='" + date
						+ "' and status='A' and VerifiedBy='" + verifiedBy + "' and SubDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigInteger getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(String verifiedDate,
			String district, String uploadUser, String uId, String subDistrict) {
		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='A' and (VerifiedBy='" + uId + "' OR uploadedBy='" + uId + "') AND subdistrict='"
				+ subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigInteger getCountApprovedFileByUploadedDateWithSubDistrict(String verifiedDate, String district,
			String VerifiedBy, String userId, String subDistrict) {

		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='A' and VerifiedBy='" + VerifiedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private ArrayList<BalodaBazar> getFilesDetailsByBalodaBazar(String status, String string, String string2) {
		ArrayList<BalodaBazar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery(
						"From BalodaBazar balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());
		return records;
	}

	private ArrayList<Bastar> getFilesDetailsByBastar(String status, String string, String string2) {
		ArrayList<Bastar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Bastar balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bastar) it.next());
		return records;
	}

	private ArrayList<Bemetara> getFilesDetailsByBemetara(String status, String string, String string2) {
		ArrayList<Bemetara> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Bemetara balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bemetara) it.next());
		return records;
	}

	private ArrayList<Bilaspur> getFilesDetailsByBilaspur(String status, String string, String string2) {
		ArrayList<Bilaspur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Bilaspur balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());
		return records;
	}

	private ArrayList<Dantewada> getFilesDetailsByDantewada(String status, String string, String string2) {
		ArrayList<Dantewada> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Dantewada balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dantewada) it.next());
		return records;
	}

	private ArrayList<Dhamtari> getFilesDetailsByDhamtari(String status, String string, String string2) {
		ArrayList<Dhamtari> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Dhamtari balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());
		return records;
	}

	private ArrayList<Durg> getFilesDetailsByDurg(String status, String string, String string2) {
		ArrayList<Durg> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Durg balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Durg) it.next());
		return records;
	}

	private ArrayList<Gariyaband> getFilesDetailsByGariyaband(String status, String string, String string2) {
		ArrayList<Gariyaband> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Gariyaband balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());
		return records;
	}

	private ArrayList<JanjgirChampa> getFilesDetailsByJanjgirChampa(String status, String string, String string2) {
		ArrayList<JanjgirChampa> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery(
						"From JanjgirChampa balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());
		return records;
	}

	private ArrayList<Jashpur> getFilesDetailsByJashpur(String status, String string, String string2) {
		ArrayList<Jashpur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Jashpur balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Jashpur) it.next());
		return records;
	}

	private ArrayList<Kanker> getFilesDetailsByKanker(String status, String string, String string2) {
		ArrayList<Kanker> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Kanker balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kanker) it.next());
		return records;
	}

	private ArrayList<Kawardha> getFilesDetailsByKawardha(String status, String string, String string2) {
		ArrayList<Kawardha> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Kawardha balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kawardha) it.next());
		return records;
	}

	private ArrayList<Korba> getFilesDetailsByKorba(String status, String string, String string2) {
		ArrayList<Korba> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Korba balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Korba) it.next());
		return records;
	}

	private ArrayList<Koriya> getFilesDetailsByKoriya(String status, String string, String string2) {
		ArrayList<Koriya> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Koriya balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Koriya) it.next());
		return records;
	}

	private ArrayList<Mahasamund> getFilesDetailsByMahasamund(String status, String string, String string2) {
		ArrayList<Mahasamund> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Mahasamund balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());
		return records;
	}

	private ArrayList<Mungeli> getFilesDetailsByMungeli(String status, String string, String string2) {
		ArrayList<Mungeli> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Mungeli balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mungeli) it.next());
		return records;
	}

	private ArrayList<Raigarh> getFilesDetailsByRaigarh(String status, String string, String string2) {
		ArrayList<Raigarh> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Raigarh balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raigarh) it.next());
		return records;
	}

	private ArrayList<Raipur> getFilesDetailsByRaipur(String status, String string, String string2) {
		ArrayList<Raipur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Raipur balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raipur) it.next());
		return records;
	}

	private ArrayList<Rajnandgaon> getFilesDetailsByRajnandgaon(String status, String string, String string2) {
		ArrayList<Rajnandgaon> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery(
						"From Rajnandgaon balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());
		return records;
	}

	private ArrayList<Sarguja> getFilesDetailsBySarguja(String status, String string, String string2) {
		ArrayList<Sarguja> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Sarguja balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Sarguja) it.next());
		return records;
	}

	private ArrayList<Sarguja> getFilesDetailsBySargujaWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Sarguja", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Sarguja balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Sarguja> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Sarguja) it.next());

		return records;
	}

	private ArrayList<Rajnandgaon> getFilesDetailsByRajnandgaonWithSubDistrict(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Rajnandgaon", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Rajnandgaon balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Rajnandgaon> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());

		return records;
	}

	private ArrayList<Raipur> getFilesDetailsByRaipurWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Raipur", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Raipur balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Raipur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raipur) it.next());

		return records;
	}

	private ArrayList<Raigarh> getFilesDetailsByRaigarhWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Raigarh", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Raigarh balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Raigarh> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raigarh) it.next());

		return records;
	}

	private ArrayList<Mungeli> getFilesDetailsByMungeliWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Mungeli", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Mungeli balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Mungeli> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mungeli) it.next());

		return records;
	}

	private ArrayList<Mahasamund> getFilesDetailsByMahasamundWithSubDistrict(String status, String userId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Mahasamund", userId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Mahasamund balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Mahasamund> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());

		return records;
	}

	private ArrayList<Koriya> getFilesDetailsByKoriyaWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Koriya", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Koriya balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Koriya> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Koriya) it.next());

		return records;
	}

	private ArrayList<Korba> getFilesDetailsByKorbaWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Korba", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Korba balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Korba> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Korba) it.next());

		return records;
	}

	private ArrayList<Kawardha> getFilesDetailsByKawardhaWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Kawardha", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Kawardha balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Kawardha> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kawardha) it.next());

		return records;
	}

	private ArrayList<Kanker> getFilesDetailsByKankerWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Kanker", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Kanker balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Kanker> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kanker) it.next());

		return records;
	}

	private ArrayList<Jashpur> getFilesDetailsByJashpurWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Jashpur", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Jashpur balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Jashpur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Jashpur) it.next());

		return records;
	}

	private ArrayList<JanjgirChampa> getFilesDetailsByJanjgirChampaWithSubDistrict(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("JanjgirChampa", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From JanjgirChampa balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<JanjgirChampa> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());

		return records;
	}

	private ArrayList<Gariyaband> getFilesDetailsByGariyabandWithSubDistrict(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Gariyaband", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Gariyaband balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Gariyaband> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());

		return records;
	}

	private ArrayList<Durg> getFilesDetailsByDurgWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Durg", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Durg balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Durg> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Durg) it.next());

		return records;
	}

	private ArrayList<Dhamtari> getFilesDetailsByDhamtariWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Dhamtari", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Dhamtari balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Dhamtari> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());

		return records;
	}

	private ArrayList<Dantewada> getFilesDetailsByDantewadaWithSubDistrict(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Dantewada", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Dantewada balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Dantewada> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dantewada) it.next());

		return records;
	}

	private ArrayList<Bilaspur> getFilesDetailsByBilaspurWithSubDistrict(String status, String userId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Bilaspur", userId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Bilaspur balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Bilaspur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());

		return records;
	}

	private ArrayList<Bemetara> getFilesDetailsByBemetaraWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Bemetara", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Bemetara balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Bemetara> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bemetara) it.next());

		return records;
	}

	private ArrayList<Bastar> getFilesDetailsByBastarWithSubDistrict(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Bastar", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Bastar balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Bastar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bastar) it.next());

		return records;
	}

	private ArrayList<BalodaBazar> getFilesDetailsByBalodaBazarWithSubDistrict(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("BalodaBazar", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From BalodaBazar balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<BalodaBazar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());

		return records;
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict) {

		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		String officeLevel = getOfficeLevelByUserId(uId);

		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		// Find all users in this district in userdistrict table
		ArrayList<String> allApprovedUsersIdInDistrict = null;
		if (!officeLevel.equals("Deputy Registrar Office"))
			allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrictAndSubDistrict(district, subDistrict);
		else
			allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrict(district, uId);

		for (int j = 0; j < allApprovedUsersIdInDistrict.size(); j++) {
			if (district.equals("Balod")) {

				ArrayList<Balod> balodData = null;
				balodData = getFilesDetailsByBalodWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}

			}

			else if (district.equals("BalodaBazar")) {

				ArrayList<BalodaBazar> balodData = null;
				balodData = getFilesDetailsByBalodaBazarWithSubDistrict(status, uId,
						allApprovedUsersIdInDistrict.get(j), "VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bastar")) {

				ArrayList<Bastar> balodData = null;
				balodData = getFilesDetailsByBastarWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bemetara")) {
				ArrayList<Bemetara> balodData = null;
				balodData = getFilesDetailsByBemetaraWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bilaspur")) {

				ArrayList<Bilaspur> balodData = null;
				balodData = getFilesDetailsByBilaspurWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Dantewada")) {

				ArrayList<Dantewada> balodData = null;
				balodData = getFilesDetailsByDantewadaWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = null;
				balodData = getFilesDetailsByDhamtariWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = null;
				balodData = getFilesDetailsByDurgWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = null;
				balodData = getFilesDetailsByGariyabandWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = null;
				balodData = getFilesDetailsByJanjgirChampaWithSubDistrict(status, uId,
						allApprovedUsersIdInDistrict.get(j), "VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = null;
				balodData = getFilesDetailsByJashpurWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = null;
				balodData = getFilesDetailsByKankerWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = null;
				balodData = getFilesDetailsByKawardhaWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = null;
				balodData = getFilesDetailsByKorbaWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = null;
				balodData = getFilesDetailsByKoriyaWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = null;
				balodData = getFilesDetailsByMahasamundWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mungeli")) {

				ArrayList<Mungeli> balodData = null;
				balodData = getFilesDetailsByMungeliWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = null;
				balodData = getFilesDetailsByRaigarhWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = null;
				balodData = getFilesDetailsByRaipurWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = null;
				balodData = getFilesDetailsByRajnandgaonWithSubDistrict(status, uId,
						allApprovedUsersIdInDistrict.get(j), "VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = null;
				balodData = getFilesDetailsBySargujaWithSubDistrict(status, uId, allApprovedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByApprovedDate(balodData.get(i).getVerifiedDate(), district,
								allApprovedUsersIdInDistrict.get(j), subDistrict);
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountApprovedFileByUploadedDateWithSubDistrict(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								balodData.get(i).getSubDistrict());

						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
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

	}

	@Override
	public ArrayList<Map<String, String>> getAllRejectedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict) {

		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		String officeLevel = getOfficeLevelByUserId(uId);

		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		// Find all users in this district in userdistrict table

		ArrayList<String> allRejectedUsersIdInDistrict = null;
		if (!officeLevel.equals("Deputy Registrar Office"))
			allRejectedUsersIdInDistrict = getAllRejectedUsersByDistrictAndSubDistrict(district, subDistrict);
		else
			allRejectedUsersIdInDistrict = getAllRejectedUsersByDistrict(district, uId);

		for (int j = 0; j < allRejectedUsersIdInDistrict.size(); j++) {

			if (district.equals("Balod")) {
				ArrayList<Balod> balodData = null;
				balodData = getFilesDetailsByBalodWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}

			}

			else if (district.equals("BalodaBazar")) {

				ArrayList<BalodaBazar> balodData = null;
				balodData = getFilesDetailsByBalodaBazarWithSubDistrict(status, uId,
						allRejectedUsersIdInDistrict.get(j), "VerifiedBy", subDistrict);

				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bastar")) {

				ArrayList<Bastar> balodData = null;
				balodData = getFilesDetailsByBastarWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bemetara")) {

				ArrayList<Bemetara> balodData = null;
				balodData = getFilesDetailsByBemetaraWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bilaspur")) {

				ArrayList<Bilaspur> balodData = null;
				balodData = getFilesDetailsByBilaspurWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dantewada")) {

				ArrayList<Dantewada> balodData = null;
				balodData = getFilesDetailsByDantewadaWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = null;
				balodData = getFilesDetailsByDhamtariWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = null;
				balodData = getFilesDetailsByDurgWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = null;
				balodData = getFilesDetailsByGariyabandWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = null;
				balodData = getFilesDetailsByJanjgirChampaWithSubDistrict(status, uId,
						allRejectedUsersIdInDistrict.get(j), "VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = null;
				balodData = getFilesDetailsByJashpurWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = null;

				balodData = getFilesDetailsByKankerWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {

						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = null;
				balodData = getFilesDetailsByKawardhaWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = null;

				balodData = getFilesDetailsByKorbaWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = null;
				balodData = getFilesDetailsByKoriyaWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = null;
				balodData = getFilesDetailsByMahasamundWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mungeli")) {

				ArrayList<Mungeli> balodData = null;
				balodData = getFilesDetailsByMungeliWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = null;
				balodData = getFilesDetailsByRaigarhWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = null;
				balodData = getFilesDetailsByRaipurWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = null;

				balodData = getFilesDetailsByRajnandgaonWithSubDistrict(status, uId,
						allRejectedUsersIdInDistrict.get(j), "VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = null;
				balodData = getFilesDetailsBySargujaWithSubDistrict(status, uId, allRejectedUsersIdInDistrict.get(j),
						"VerifiedBy", subDistrict);

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, subDistrict);

						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", subDistrict);
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountRejectedFileByRejectedDate(balodData.get(i).getVerifiedDate(), district,
								allRejectedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("rejectedDistrictName", district);
						map.put("rejectedSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("rejectedData", balodData.get(i).getVerifiedDate());
						map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
						map.put("rejectedFiles", totalData.toString());
						data.add(map);
					}

				}
			}

		}

		HashSet<Map<String, String>> hs = new HashSet<>(data);
		for (int i = 0; i < hs.size(); i++) {
			Iterator<Map<String, String>> dataItr = hs.iterator();
			while (dataItr.hasNext()) {
				Map<String, String> data2 = dataItr.next();
				if (data2.get("rejectedFiles").equals("0")) {
					dataItr.remove();
				}
			}
		}
		data1 = new ArrayList<>(hs);

		return data1;

	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByUser(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel) {

		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		Users user = null;
		for (Iterator its = sessionFactory.getCurrentSession()
				.createQuery("From Users user where user.userId='" + uId + "'").list().iterator(); its.hasNext();) {
			user = (Users) its.next();
		}
		Boolean uploadRights = user.getUpload();
		Boolean verifyRights = user.getVerify();

		// Find all users in this district in userdistrict table
		ArrayList<String> allApprovedUsersIdInDistrict = null;
		if (uploadRights == true && verifyRights == false) {
			if (!officeLevel.equals("Deputy Registrar Office"))
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrictByUser(district, uId, false);
			else
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrictByUser(district, uId);
		} else if (verifyRights == true && uploadRights == false) {
			if (!officeLevel.equals("Deputy Registrar Office"))
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrictByVerifiedUser(district, uId, false);
			else
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistrictByVerifiedUser(district, uId);
		} else if (verifyRights == true && uploadRights == true) {
			if (!officeLevel.equals("Deputy Registrar Office"))
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistricttByVerifiedUserAndUser(district, uId);
			else
				allApprovedUsersIdInDistrict = getAllApprovedUsersByDistricttByVerifiedUserAndUser(district, uId);

		}

		for (int j = 0; j < allApprovedUsersIdInDistrict.size(); j++) {
			if (district.equals("Balod")) {

				ArrayList<Balod> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBalodByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByBalodWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}

					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}

			}

			else if (district.equals("BalodaBazar")) {

				ArrayList<BalodaBazar> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBalodaBazarByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByBalodaBazarWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}

			} else if (district.equals("Bastar")) {

				ArrayList<Bastar> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBastarByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByBastarWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}

			} else if (district.equals("Bemetara")) {
				ArrayList<Bemetara> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBemetaraByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByBemetaraWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}

			} else if (district.equals("Bilaspur")) {

				ArrayList<Bilaspur> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBilaspurByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByBilaspurWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}

			} else if (district.equals("Dantewada")) {

				ArrayList<Dantewada> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByDantewadaByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByDantewadaWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByDhamtariByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByDhamtariWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByDurgByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByDurgWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByGariyabandByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByGariyabandWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = new BigInteger("0");
					subDistrictList = getAllSubDistrictByDistrict(district);
					for (int k = 0; k < subDistrictList.size(); k++) {
						Map<String, String> map = new HashMap<String, String>();
						if (uploadRights == true && verifyRights == false) {
							totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, subDistrict);
						} else if (verifyRights == true && uploadRights == false) {
							totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, subDistrict);
						} else if (verifyRights == true && uploadRights == true) {
							totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
									balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j),
									uId, subDistrict);
						}
						map.put("approvedDistrictName", district);
						map.put("approvedSubDistrictName", subDistrict);
						map.put("approvedData", balodData.get(i).getVerifiedDate());
						map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
						map.put("approvedFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByJanjgirChampaByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByJanjgirChampaWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}

			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByJashpurByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByJashpurWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKankerByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByKankerWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKawardhaByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByKawardhaWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKorbaByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByKorbaWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKoriyaByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByKoriyaWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByMahasamundByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByMahasamundWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Mungeli")) {

				ArrayList<Mungeli> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByMungeliByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByMungeliWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByRaigarhByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByRaigarhWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByRaipurByUser(status, allApprovedUsersIdInDistrict.get(j), "VerifiedBy",
							uId);
				else
					balodData = getFilesDetailsByRaipurWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByRajnandgaonByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsByRajnandgaonWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsBySargujaByUser(status, allApprovedUsersIdInDistrict.get(j),
							"VerifiedBy", uId);
				else
					balodData = getFilesDetailsBySargujaWithSubDistrictByUser(status, uId,
							allApprovedUsersIdInDistrict.get(j), "VerifiedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "verifiedDate");
				for (int i = 0; i < balodData.size(); i++) {

					BigInteger totalData = new BigInteger("0");
					Map<String, String> map = new HashMap<String, String>();
					if (uploadRights == true && verifyRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == false) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					} else if (verifyRights == true && uploadRights == true) {
						totalData = getCountApprovedFileByUploadedDateWithSubDistrictByUserAndVerifiedUser(
								balodData.get(i).getVerifiedDate(), district, allApprovedUsersIdInDistrict.get(j), uId,
								subDistrict);
					}
					map.put("approvedDistrictName", district);
					map.put("approvedSubDistrictName", subDistrict);
					map.put("approvedData", balodData.get(i).getVerifiedDate());
					map.put("approvedBy", allApprovedUsersIdInDistrict.get(j));
					map.put("approvedFiles", totalData.toString());
					data.add(map);

				}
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

	}

	// For Rejected
	@SuppressWarnings("unlikely-arg-type")
	@Override
	public ArrayList<Map<String, String>> getAllRejectedDistrictsWithInformationByUser(String uId, String status) {
		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		ArrayList<String> districts = null;
		if (getOfficeLevelByUserId(uId).equals("Headquarters / Head Office")) {
			districts = getAllDistricts();
		} else
			districts = getAllDistricts(uId);
		String officeLevel = getOfficeLevelByUserId(uId);

		Iterator<String> districtsIterator = districts.iterator();
		while (districtsIterator.hasNext()) {
			String district = districtsIterator.next();
			if (district.equals("Janjgir-Champa")) {
				district = "JanjgirChampa";
			}
			// Find all users in this district in userdistrict table
			Users user = null;
			for (Iterator its = sessionFactory.getCurrentSession()
					.createQuery("From Users user where user.userId='" + uId + "'").list().iterator(); its.hasNext();) {
				user = (Users) its.next();
			}
			Boolean uploadRights = user.getUpload();
			Boolean verifyRights = user.getVerify();

			// Find all users in this district in userdistrict table
			ArrayList<String> allRejectedUsersIdInDistrict = null;
			if (uploadRights == true && verifyRights == false) {
				if (!officeLevel.equals("Deputy Registrar Office"))
					allRejectedUsersIdInDistrict = getAllRejectedUsersByDistrictByUser(district, uId, false);
				else
					allRejectedUsersIdInDistrict = getAllRejectedUsersByDistrictByUser(district, uId);
			} else if (verifyRights == true && uploadRights == false) {
				if (!officeLevel.equals("Deputy Registrar Office"))
					allRejectedUsersIdInDistrict = getAllRejectedUsersByDistrictByVerifiedUser(district, uId, false);
				else
					allRejectedUsersIdInDistrict = getAllRejectedUsersByDistrictByVerifiedUser(district, uId);
			} else if (verifyRights == true && uploadRights == true) {

			}

			for (int j = 0; j < allRejectedUsersIdInDistrict.size(); j++) {

				if (district.equals("Balod")) {
					ArrayList<Balod> balodData = null;

					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBalodByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByBalodWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");

					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}

				}

				else if (district.equals("BalodaBazar")) {

					ArrayList<BalodaBazar> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBalodaBazarByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByBalodaBazarWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Bastar")) {

					ArrayList<Bastar> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBastarByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByBastarWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Bemetara")) {

					ArrayList<Bemetara> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBemetaraByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByBemetaraWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}

				} else if (district.equals("Bilaspur")) {

					ArrayList<Bilaspur> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByBilaspurByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByBilaspurWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Dantewada")) {

					ArrayList<Dantewada> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByDantewadaByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByDantewadaWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Dhamtari")) {

					ArrayList<Dhamtari> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByDhamtariByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByDhamtariWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Durg")) {

					ArrayList<Durg> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByDurgByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByDurgWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Gariyaband")) {

					ArrayList<Gariyaband> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByGariyabandByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByGariyabandWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("JanjgirChampa")) {

					ArrayList<JanjgirChampa> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByJanjgirChampaByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByJanjgirChampaWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Jashpur")) {

					ArrayList<Jashpur> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByJashpurByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByJashpurWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Kanker")) {

					ArrayList<Kanker> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKankerByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByKankerWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Kawardha")) {

					ArrayList<Kawardha> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKawardhaByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByKawardhaWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Korba")) {

					ArrayList<Korba> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKorbaByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByKorbaWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Koriya")) {

					ArrayList<Koriya> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByKoriyaByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByKoriyaWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Mahasamund")) {

					ArrayList<Mahasamund> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByMahasamundByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByMahasamundWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Mungeli")) {

					ArrayList<Mungeli> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByMungeliByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByMungeliWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Raigarh")) {

					ArrayList<Raigarh> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByRaigarhByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByRaigarhWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Raipur")) {

					ArrayList<Raipur> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByRaipurByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByRaipurWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Rajnandgaon")) {

					ArrayList<Rajnandgaon> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsByRajnandgaonByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsByRajnandgaonWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {
							}

							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				} else if (district.equals("Sarguja")) {

					ArrayList<Sarguja> balodData = null;
					if (!officeLevel.equals("Deputy Registrar Office"))
						balodData = getFilesDetailsBySargujaByUser(status, allRejectedUsersIdInDistrict.get(j),
								"VerifiedBy", uId);
					else
						balodData = getFilesDetailsBySargujaWithSubDistrictByUser(status, uId,
								allRejectedUsersIdInDistrict.get(j), "VerifiedBy");

					// update by ankush
					balodData = removeDuplicate(balodData, "verifiedDate");
					for (int i = 0; i < balodData.size(); i++) {

						ArrayList<String> subDistrictList = null;
						BigInteger totalData = null;
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							if (uploadRights == true && verifyRights == false) {
								totalData = getCountRejectedFileByRejectedDateByUser(balodData.get(i).getVerifiedDate(),
										district, allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == false) {
								totalData = getCountRejectedFileByRejectedDateByVerifiedUser(
										balodData.get(i).getVerifiedDate(), district,
										allRejectedUsersIdInDistrict.get(j), uId, subDistrictList.get(k));
							} else if (verifyRights == true && uploadRights == true) {

							}
							map.put("rejectedDistrictName", district);
							map.put("rejectedSubDistrictName", subDistrictList.get(k));
							map.put("rejectedData", balodData.get(i).getVerifiedDate());
							map.put("rejectedBy", allRejectedUsersIdInDistrict.get(j));
							map.put("rejectedFiles", totalData.toString());
							data.add(map);
						}

					}
				}

			}

			HashSet<Map<String, String>> hs = new HashSet<>(data);
			for (int i = 0; i < hs.size(); i++) {
				Iterator<Map<String, String>> dataItr = hs.iterator();
				while (dataItr.hasNext()) {
					Map<String, String> data2 = dataItr.next();
					if (data2.get("rejectedFiles").equals("0")) {
						dataItr.remove();
					}
				}
			}
			data1 = new ArrayList<>(hs);
		}

		return data1;
	}

	@Override
	public ArrayList<Map<String, String>> getAllDistrictsWithInformationByUser(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel) {
		ArrayList<Map<String, String>> data1 = null;
		ArrayList<Map<String, String>> data = new ArrayList<>();

		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}

		Users user = null;
		for (Iterator its = sessionFactory.getCurrentSession()
				.createQuery("From Users user where user.userId='" + uId + "'").list().iterator(); its.hasNext();) {
			user = (Users) its.next();
		}
		Boolean uploadRights = user.getUpload();
		Boolean verifyRights = user.getVerify();

		// Find all users in this district in userdistrict table
		ArrayList<String> allUploadedUsersIdInDistrict = null;
		if (uploadRights == true && verifyRights == false) {
			if (!officeLevel.equals("Deputy Registrar Office"))
				allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrictByUser(district, uId, false);
			else
				allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrictByUser(district, uId);
		} else if (verifyRights == true && uploadRights == false) {
			if (!officeLevel.equals("Deputy Registrar Office"))
				allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrictByVerifiedUser(district, uId, false);
			else
				allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrictByVerifiedUser(district, uId);
		} else if (verifyRights == true && uploadRights == true) {
			if (!officeLevel.equals("Deputy Registrar Office"))
				allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrict(district);
			else
				allUploadedUsersIdInDistrict = getAllUplopadedUsersByDistrictByVerifiedUserAndUser(district, uId);

		}

		for (int j = 0; j < allUploadedUsersIdInDistrict.size(); j++) {
			if (district.equals("Balod")) {

				ArrayList<Balod> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBalod(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByBalodWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// up date by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			}

			else if (district.equals("BalodaBazar")) {
				ArrayList<BalodaBazar> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBalodaBazar(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByBalodaBazarWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bastar")) {
				ArrayList<Bastar> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBastar(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByBastarWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bemetara")) {

				ArrayList<Bemetara> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBemetara(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByBemetaraWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}

			} else if (district.equals("Bilaspur")) {
				ArrayList<Bilaspur> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByBilaspur(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByBilaspurWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dantewada")) {
				ArrayList<Dantewada> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByDantewada(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByDantewadaWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Dhamtari")) {

				ArrayList<Dhamtari> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByDhamtari(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByDhamtariWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Durg")) {

				ArrayList<Durg> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByDurg(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByDurgWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Gariyaband")) {

				ArrayList<Gariyaband> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByGariyaband(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByGariyabandWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("JanjgirChampa")) {

				ArrayList<JanjgirChampa> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByJanjgirChampa(status, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");
				else
					balodData = getFilesDetailsByJanjgirChampaWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Jashpur")) {

				ArrayList<Jashpur> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByJashpur(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByJashpurWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kanker")) {

				ArrayList<Kanker> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKanker(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByKankerWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Kawardha")) {

				ArrayList<Kawardha> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKawardha(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByKawardhaWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Korba")) {

				ArrayList<Korba> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKorba(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByKorbaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Koriya")) {

				ArrayList<Koriya> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByKoriya(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByKoriyaWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mahasamund")) {

				ArrayList<Mahasamund> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByMahasamund(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByMahasamundWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Mungeli")) {
				ArrayList<Mungeli> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByMungeli(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByMungeliWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raigarh")) {

				ArrayList<Raigarh> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByRaigarh(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByRaigarhWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Raipur")) {

				ArrayList<Raipur> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByRaipur(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByRaipurWithSubDistrict(status, uId, allUploadedUsersIdInDistrict.get(j),
							"UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Rajnandgaon")) {

				ArrayList<Rajnandgaon> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsByRajnandgaon(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsByRajnandgaonWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			} else if (district.equals("Sarguja")) {

				ArrayList<Sarguja> balodData = null;
				if (!officeLevel.equals("Deputy Registrar Office"))
					balodData = getFilesDetailsBySarguja(status, allUploadedUsersIdInDistrict.get(j), "UploadedBy");
				else
					balodData = getFilesDetailsBySargujaWithSubDistrict(status, uId,
							allUploadedUsersIdInDistrict.get(j), "UploadedBy");

				// update by ankush
				balodData = removeDuplicate(balodData, "uploadDate");
				for (int i = 0; i < balodData.size(); i++) {

					ArrayList<String> subDistrictList = null;
					BigInteger totalData = null;
					if (!officeLevel.equals("Deputy Registrar Office")) {
						subDistrictList = getAllSubDistrictByDistrict(district);
						for (int k = 0; k < subDistrictList.size(); k++) {
							Map<String, String> map = new HashMap<String, String>();
							totalData = getCountPendingFileByUploadedDate(balodData.get(i).getUploadDate(), district,
									allUploadedUsersIdInDistrict.get(j), subDistrictList.get(k));
							map.put("pendingDistrictName", district);
							map.put("pendingSubDistrictName", subDistrictList.get(k));
							map.put("pendingUploadData", balodData.get(i).getUploadDate());
							map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
							map.put("pandingFiles", totalData.toString());
							data.add(map);
						}
					} else {
						Map<String, String> map = new HashMap<String, String>();
						totalData = getCountPendingFileByUploadedDateWithSubDistrict(balodData.get(i).getUploadDate(),
								district, allUploadedUsersIdInDistrict.get(j), uId, balodData.get(i).getSubDistrict());
						map.put("pendingDistrictName", district);
						map.put("pendingSubDistrictName", balodData.get(i).getSubDistrict());
						map.put("pendingUploadData", balodData.get(i).getUploadDate());
						map.put("pendingUploadedBy", allUploadedUsersIdInDistrict.get(j));
						map.put("pandingFiles", totalData.toString());
						data.add(map);
					}

				}
			}

		}

		HashSet<Map<String, String>> hs = new HashSet<>(data);
		for (int i = 0; i < hs.size(); i++) {
			Iterator<Map<String, String>> dataItr = hs.iterator();
			while (dataItr.hasNext()) {
				Map<String, String> data2 = dataItr.next();
				if (data2.get("pandingFiles").equals("0")) {
					dataItr.remove();
				}
			}
		}
		data1 = new ArrayList<>(hs);

		return data1;
	}

	private ArrayList<String> getAllUplopadedUsersByDistrictByVerifiedUserAndUser(String district, String uId) {
		// TODO Auto-generated method stub
		return null;
	}

	private ArrayList<String> getAllApprovedUsersByDistrictAndSubDistrict(String district, String subDistrict) {
		// Find user to check user table for upload right
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"Select distinct(VerifiedBy) from " + district + " where subDistrict='" + subDistrict + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private BigInteger getCountRejectedFileByRejectedDate(String verifiedDate, String district, String VerifiedBy,
			String uId, String subDistrict) {
		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='R' and VerifiedBy='" + VerifiedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private ArrayList<String> getAllRejectedUsersByDistrict(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(VerifiedBy) from " + district + " Where (subdistrict='" + subDistrict.get(i)
						+ "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		users.remove("-");
		return users;
	}

	private ArrayList<String> getAllRejectedUsersByDistrictAndSubDistrict(String district, String subDistrict) {
		// Find user to check user table for upload right
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"Select distinct(VerifiedBy) from " + district + " where subDistrict='" + subDistrict + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<String> getAllApprovedUsersByDistrictByUser(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(VerifiedBy) from " + district + " Where uploadedBy='" + uId
						+ "'  and (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		users.remove("-");
		return users;
	}

	private ArrayList<String> getAllApprovedUsersByDistrictByVerifiedUser(String district, String uId) {
		ArrayList<String> users = new ArrayList<String>();
		users.add((String) uId);
		return users;
	}

	private ArrayList<String> getAllApprovedUsersByDistrictByUser(String district, String uId, boolean b) {

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(
				"Select distinct(VerifiedBy) from " + district + " where status='A' and uploadedBy='" + uId + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<String> getAllApprovedUsersByDistrictByVerifiedUser(String district, String uId, boolean b) {

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(
				"Select distinct(VerifiedBy) from " + district + " where status='A' and VerifiedBy='" + uId + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<String> getAllApprovedUsersByDistricttByVerifiedUserAndUser(String district, String uId) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery("Select distinct(userId) from " + district
				+ " where status='A' and (uploadedBy='" + uId + "' OR verifiedBy='" + uId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private BigInteger getCountApprovedFileByUploadedDateWithSubDistrictByUser(String verifiedDate, String district,
			String VerifiedBy, String uId, String subDistrict) {
		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='A' and VerifiedBy='" + VerifiedBy + "' AND uploadedBy='" + uId + "' AND subdistrict='"
				+ subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigInteger getCountApprovedFileByUploadedDateWithSubDistrictByVerifiedUser(String verifiedDate,
			String district, String VerifiedBy, String uId, String subDistrict) {
		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='A' and VerifiedBy='" + VerifiedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private ArrayList<Balod> getFilesDetailsByBalodByUser(String status, String string, String string2, String uId) {
		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Balod balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());
		return records;
	}

	private ArrayList<BalodaBazar> getFilesDetailsByBalodaBazarByUser(String status, String string, String string2,
			String uId) {
		ArrayList<BalodaBazar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery(
						"From BalodaBazar balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());
		return records;
	}

	private ArrayList<Bastar> getFilesDetailsByBastarByUser(String status, String string, String string2, String uId) {
		ArrayList<Bastar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Bastar balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bastar) it.next());
		return records;
	}

	private ArrayList<Bemetara> getFilesDetailsByBemetaraByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Bemetara> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Bemetara balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bemetara) it.next());
		return records;
	}

	private ArrayList<Bilaspur> getFilesDetailsByBilaspurByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Bilaspur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery("From Bilaspur balod where status='" + status
				+ "' AND " + string2 + "='" + string + "' AND UploadedBy='" + uId + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());
		return records;
	}

	private ArrayList<Dantewada> getFilesDetailsByDantewadaByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Dantewada> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Dantewada balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dantewada) it.next());
		return records;
	}

	private ArrayList<Dhamtari> getFilesDetailsByDhamtariByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Dhamtari> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Dhamtari balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());
		return records;
	}

	private ArrayList<Durg> getFilesDetailsByDurgByUser(String status, String string, String string2, String uId) {
		ArrayList<Durg> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Durg balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Durg) it.next());
		return records;
	}

	private ArrayList<Gariyaband> getFilesDetailsByGariyabandByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Gariyaband> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Gariyaband balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());
		return records;
	}

	private ArrayList<JanjgirChampa> getFilesDetailsByJanjgirChampaByUser(String status, String string, String string2,
			String uId) {
		ArrayList<JanjgirChampa> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery(
						"From JanjgirChampa balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());
		return records;
	}

	private ArrayList<Jashpur> getFilesDetailsByJashpurByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Jashpur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Jashpur balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Jashpur) it.next());
		return records;
	}

	private ArrayList<Kanker> getFilesDetailsByKankerByUser(String status, String string, String string2, String uId) {
		ArrayList<Kanker> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Kanker balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kanker) it.next());
		return records;
	}

	private ArrayList<Kawardha> getFilesDetailsByKawardhaByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Kawardha> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Kawardha balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kawardha) it.next());
		return records;
	}

	private ArrayList<Korba> getFilesDetailsByKorbaByUser(String status, String string, String string2, String uId) {
		ArrayList<Korba> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Korba balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Korba) it.next());
		return records;
	}

	private ArrayList<Koriya> getFilesDetailsByKoriyaByUser(String status, String string, String string2, String uId) {
		ArrayList<Koriya> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Koriya balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Koriya) it.next());
		return records;
	}

	private ArrayList<Mahasamund> getFilesDetailsByMahasamundByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Mahasamund> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Mahasamund balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());
		return records;
	}

	private ArrayList<Mungeli> getFilesDetailsByMungeliByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Mungeli> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Mungeli balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mungeli) it.next());
		return records;
	}

	private ArrayList<Raigarh> getFilesDetailsByRaigarhByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Raigarh> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Raigarh balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raigarh) it.next());
		return records;
	}

	private ArrayList<Raipur> getFilesDetailsByRaipurByUser(String status, String string, String string2, String uId) {
		ArrayList<Raipur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Raipur balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raipur) it.next());
		return records;
	}

	private ArrayList<Rajnandgaon> getFilesDetailsByRajnandgaonByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Rajnandgaon> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery(
						"From Rajnandgaon balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());
		return records;
	}

	private ArrayList<Sarguja> getFilesDetailsBySargujaByUser(String status, String string, String string2,
			String uId) {
		ArrayList<Sarguja> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession()
				.createQuery("From Sarguja balod where status='" + status + "' AND " + string2 + "='" + string + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Sarguja) it.next());
		return records;
	}

	private ArrayList<Sarguja> getFilesDetailsBySargujaWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Sarguja", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Sarguja balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Sarguja> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Sarguja) it.next());

		return records;
	}

	private ArrayList<Rajnandgaon> getFilesDetailsByRajnandgaonWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Rajnandgaon", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Rajnandgaon balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Rajnandgaon> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());

		return records;
	}

	private ArrayList<Raipur> getFilesDetailsByRaipurWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Raipur", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Raipur balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Raipur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raipur) it.next());

		return records;
	}

	private ArrayList<Raigarh> getFilesDetailsByRaigarhWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Raigarh", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Raigarh balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Raigarh> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Raigarh) it.next());

		return records;
	}

	private ArrayList<Mungeli> getFilesDetailsByMungeliWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Mungeli", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Mungeli balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Mungeli> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mungeli) it.next());

		return records;
	}

	private ArrayList<Mahasamund> getFilesDetailsByMahasamundWithSubDistrictByUser(String status, String userId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Mahasamund", userId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Mahasamund balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + userId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Mahasamund> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());

		return records;
	}

	private ArrayList<Koriya> getFilesDetailsByKoriyaWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Koriya", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Koriya balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Koriya> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Koriya) it.next());

		return records;
	}

	private ArrayList<Korba> getFilesDetailsByKorbaWithSubDistrictByUser(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Korba", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Korba balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Korba> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Korba) it.next());

		return records;
	}

	private ArrayList<Kawardha> getFilesDetailsByKawardhaWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Kawardha", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Kawardha balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Kawardha> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kawardha) it.next());

		return records;
	}

	private ArrayList<Kanker> getFilesDetailsByKankerWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Kanker", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Kanker balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Kanker> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Kanker) it.next());

		return records;
	}

	private ArrayList<Jashpur> getFilesDetailsByJashpurWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Jashpur", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Jashpur balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Jashpur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Jashpur) it.next());

		return records;
	}

	private ArrayList<JanjgirChampa> getFilesDetailsByJanjgirChampaWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("JanjgirChampa", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From JanjgirChampa balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<JanjgirChampa> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());

		return records;
	}

	private ArrayList<Gariyaband> getFilesDetailsByGariyabandWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Gariyaband", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Gariyaband balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Gariyaband> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());

		return records;
	}

	private ArrayList<Durg> getFilesDetailsByDurgWithSubDistrictByUser(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Durg", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Durg balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Durg> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Durg) it.next());

		return records;
	}

	private ArrayList<Dhamtari> getFilesDetailsByDhamtariWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Dhamtari", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Dhamtari balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Dhamtari> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());

		return records;
	}

	private ArrayList<Dantewada> getFilesDetailsByDantewadaWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Dantewada", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Dantewada balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Dantewada> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Dantewada) it.next());

		return records;
	}

	private ArrayList<Bilaspur> getFilesDetailsByBilaspurWithSubDistrictByUser(String status, String userId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Bilaspur", userId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Bilaspur balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + userId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Bilaspur> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());

		return records;
	}

	private ArrayList<Bemetara> getFilesDetailsByBemetaraWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Bemetara", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Bemetara balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Bemetara> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bemetara) it.next());

		return records;
	}

	private ArrayList<Bastar> getFilesDetailsByBastarWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Bastar", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Bastar balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Bastar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Bastar) it.next());

		return records;
	}

	private ArrayList<BalodaBazar> getFilesDetailsByBalodaBazarWithSubDistrictByUser(String status, String uId,
			String uploadedUser, String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("BalodaBazar", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From BalodaBazar balod where status='" + status + "' AND " + string2 + "='" + uploadedUser
						+ "' AND UploadedBy='" + uId + "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<BalodaBazar> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());

		return records;
	}

	private ArrayList<Balod> getFilesDetailsByBalodWithSubDistrictByUser(String status, String uId, String uploadedUser,
			String string2) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId("Balod", uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "From Balod balod where status='" + status + "' AND " + string2 + "='" + uId
						+ "' AND (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<Balod> records = new ArrayList<>();
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((Balod) it.next());

		return records;
	}

	private ArrayList<String> getAllRejectedUsersByDistrictByUser(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(VerifiedBy) from " + district + " Where status='R' and uploadedBy='" + uId
						+ "'  and (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		users.remove("-");
		return users;
	}

	private ArrayList<String> getAllRejectedUsersByDistrictByVerifiedUser(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(VerifiedBy) from " + district + " Where status='R' and VerifiedBy='" + uId
						+ "'  and (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		users.remove("-");
		return users;
	}

	private ArrayList<String> getAllRejectedUsersByDistrictByUser(String district, String uId, boolean b) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(
				"Select distinct(VerifiedBy) from " + district + " where status='R' and uploadedBy='" + uId + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<String> getAllRejectedUsersByDistrictByVerifiedUser(String district, String uId, boolean b) {
		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(
				"Select distinct(VerifiedBy) from " + district + " where status='R' and VerifiedBy='" + uId + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private BigInteger getCountRejectedFileByRejectedDateByUser(String verifiedDate, String district, String VerifiedBy,
			String uId, String subDistrict) {
		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='R' and VerifiedBy='" + VerifiedBy + "' AND uploadedBy='" + uId + "' AND subdistrict='"
				+ subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private BigInteger getCountRejectedFileByRejectedDateByVerifiedUser(String verifiedDate, String district,
			String VerifiedBy, String uId, String subDistrict) {
		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and status='R' and VerifiedBy='" + uId + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	private ArrayList<String> getAllUplopadedUsersByDistrictByUser(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(UploadedBy) from " + district + " Where uploadedBy='" + uId
						+ "' and (subdistrict='" + subDistrict.get(i) + "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<String> getAllUplopadedUsersByDistrictByVerifiedUser(String district, String uId) {
		ArrayList<String> subDistrict = getSubDistrictByDistrictAndUserId(district, uId);
		String q = null;
		for (int i = 0; i < subDistrict.size(); i++) {
			if (q == null) {
				q = "Select distinct(UploadedBy) from " + district + " Where (subdistrict='" + subDistrict.get(i)
						+ "')";
			} else {
				q = q.substring(0, q.lastIndexOf(")")) + " or subdistrict='" + subDistrict.get(i) + "')";
			}
		}

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;
	}

	private ArrayList<String> getAllUplopadedUsersByDistrictByUser(String district, String uId, boolean b) {

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select distinct(UploadedBy) from " + district + " Where uploadedBy='" + uId + "'")
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;

	}

	private ArrayList<String> getAllUplopadedUsersByDistrictByVerifiedUser(String district, String uId, boolean b) {

		ArrayList<String> users = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery("Select distinct(UploadedBy) from " + district)
				.list();
		for (Iterator it = list.iterator(); it.hasNext();)
			users.add((String) it.next());
		return users;

	}

	@Override
	public int getUploadUserDiableDataEntry(String user) {
		session = sessionFactory.getCurrentSession();
		int executeUpdate = sessionFactory.getCurrentSession()
				.createSQLQuery("update uploadusers set Disable=1 where userid= '" + user + "'").executeUpdate();
		return executeUpdate;
	}

	@Override
	public int getUploadUserUnableDataEntry(String user) {
		session = sessionFactory.getCurrentSession();
		int executeUpdate = sessionFactory.getCurrentSession()
				.createSQLQuery("update uploadusers set Disable=0 where userid= '" + user + "'").executeUpdate();
		return executeUpdate;
	}

	private List<String> getDistrictByUserId(String uId) {
		return sessionFactory.getCurrentSession()
				.createSQLQuery("Select distinct(district) From userdistrict where userId='" + uId + "'").list();
	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneDistrictsForUploadUser(String officeLevel,
			String userType, String uId) {
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		ArrayList<String> districts;
		if (officeLevel.equals("Headquarters / Head Office")) {
			districts = getAllDistricts();
		} else
			districts = getAllDistricts(uId);

		BigDecimal totalFiles = BigDecimal.ZERO;

		for (int i = 0; i < districts.size(); i++) {
			BigDecimal total = BigDecimal.ZERO;
			Map<String, String> mapData = new HashMap<String, String>();
			mapData.put("districtName", districts.get(i));
			BigInteger fileCount = BigInteger.ZERO;
			fileCount = getCountFilesOfDistrict(districts.get(i));
			total = getTotalPageCountFilesOfDistrict(districts.get(i));
			if (total == null) {
				total = BigDecimal.valueOf(0);
			}
			mapData.put("fileCount", fileCount.toString());
			mapData.put("totalPageCount", total.toString());
			// update by ankush
			BigInteger pdfCount = getCountPdfFilesOfDistrict(districts.get(i));
			mapData.put("pdfUpload", pdfCount.toString());
			String str = pdfCount.toString();
			BigDecimal _value = new BigDecimal(str);
			totalFiles = totalFiles.add(_value);
			data.add(mapData);
		}

		Map<String, String> mapData1 = new HashMap<String, String>();
		mapData1.put("totalUploadedFiles", totalFiles.toString());

		data.add(mapData1);

		return data;
	}

	@Override
	public List<String> getLotsByDistrict(String district) {
		return sessionFactory.getCurrentSession()
				.createSQLQuery("SELECT LotsNo FROM lots where District='" + district + "'").list();

	}

	@Override
	public BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId) {

		if (officeLevel.equals("Headquarters / Head Office")) {
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(tbl.EachTableCount) from (\r\n"
							+ "select count(*) as EachTableCount from Balod where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from BalodaBazar  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Bastar  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Bemetara  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Bilaspur  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Dantewada  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Dhamtari  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Durg  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Gariyaband  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from JanjgirChampa  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Jashpur  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Kanker  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Kawardha  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Korba  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Koriya  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Mahasamund  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Mungeli  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Raigarh  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Raipur  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Rajnandgaon  where  LENGTH(Location)>2 UNION ALL \r\n"
							+ "select count(*) as EachTableCount from Sarguja where  LENGTH(Location)>2 \r\n"
							+ "    )tbl;")
					.list().iterator(); it.hasNext();)
				return (BigDecimal) it.next();
		} else if (officeLevel.equals("District Registrar Office") || officeLevel.equals("Deputy Registrar Office")) {
			List list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {

				if (q == null) {
					q = "select count(*) as EachTableCount from " + it.next() + " where  LENGTH(Location)>2";
				} else
					q = q + " UNION ALL " + "select count(*) as EachTableCount from " + it.next()
							+ " where  LENGTH(Location)>2";
			}
			for (Iterator it2 = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(tbl.EachTableCount) from (" + q + ") tbl;").list().iterator(); it2
							.hasNext();)
				return (BigDecimal) it2.next();
		}
		return new BigDecimal(0);

	}

	@Override
	public long getTotalUploadedInSubDistrict(String district, String subDistrict, boolean withPDFFile) {

		String query;
		if (subDistrict == null)

			query = withPDFFile ? "select count(sno) from " + district + " where length(location)>2"
					: "select count(sno) from " + district;

		else
			query = withPDFFile
					? "select count(sno) from " + district + " where subDistrict='" + subDistrict
							+ "' and length(location)>2"
					: "select count(sno) from " + district + " where subDistrict='" + subDistrict + "'";

		return (Long) sessionFactory.getCurrentSession().createQuery(query).uniqueResult();
	}

	@Override
	public long getTotalNeelQCCount(String district, String subDistrict) {

		if (subDistrict == null)
			return (Long) sessionFactory.getCurrentSession()
					.createQuery("select count(sno) from " + district + " where status='P' OR status='A'")
					.uniqueResult();

		return (Long) sessionFactory.getCurrentSession().createQuery("select count(sno) from " + district
				+ " where subDistrict='" + subDistrict + "' and (status='P' OR status='A')").uniqueResult();
	}

	@Override
	public long getTotalIGRSQCCount(String district, String subDistrict) {

		if (subDistrict == null)
			return (Long) sessionFactory.getCurrentSession()
					.createQuery("select count(sno) from " + district + " where status='A'").uniqueResult();

		return (Long) sessionFactory.getCurrentSession().createQuery(
				"select count(sno) from " + district + " where subDistrict='" + subDistrict + "' and (status='A')")
				.uniqueResult();

	}

	@Override
	public String replacePdfIntoMainDB(MultipartFile pdfFile, String fileName, String district, String subDistrict)
			throws IOException {

		String fileName1 = fileName.substring(0, fileName.lastIndexOf("."));
		String query = "select e.sno from " + district + " e where e.fileId='" + fileName1 + "'";
		List sno = sessionFactory.getCurrentSession().createQuery(query).list();

		// checking file data entry uploaded or not
		if (sno != null && sno.size() > 0) {

			/* Getting File Location */
			query = "select e.location from " + district + " e where e.sno=" + sno.get(0) + "";
			List list = sessionFactory.getCurrentSession().createQuery(query).list();

			String location = list.get(0).toString();
			File file = new File(location + fileName);

			try {

				if (file.exists()) {
					// deleting file from location
					file.delete();
					// replacing file with new file
					Files.write(pdfFile.getBytes(), new File(location + fileName));
				}
				// In case of pdf location is '-' or blank . than uploading file into new
				// location
				else if (location.equals("-") || location.equals("")) {
					// getting upload date
					query = "select e.uploadDate from " + district + " e where e.sno=" + sno.get(0) + "";
					List uploadDate = sessionFactory.getCurrentSession().createQuery(query).list();
					String date = uploadDate.get(0).toString();

					// creating new location
					String fileLocation = utils.generateFilePath2(date, subDistrict);

					// checking directory exist or not
					File dir = new File(fileLocation);
					if (!dir.exists())
						dir.mkdirs();

					Files.write(pdfFile.getBytes(), new File(fileLocation + fileName));

					// updating location and page count
					int pageCount = FileUtils.pageCount(fileName, fileLocation);
					query = "Update " + district + " e set e.location='" + fileLocation + "', e.totalPage=" + pageCount
							+ " where e.sno=" + sno.get(0) + "";
					int executeUpdate = sessionFactory.getCurrentSession().createQuery(query).executeUpdate();
					if (executeUpdate > 0) {
						return "Success Uploaded new loaction";
					}

				}
				// in case of pdf not found in location
				else {
					// uploading file

					File file2 = new File(location);
					if (!file2.exists())
						file2.mkdirs();

					Files.write(pdfFile.getBytes(), new File(location + fileName));
					return "file not found in location But Uploaded";
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return "Success";
		} else {
			// pdf name not matched (data entry not found in main table)
			return "invalid PDF Name";
		}

	}

	@Override
	public List<CommonModal> getAllPendingFilesClient(String district, String subDistrict) {

		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict
				+ "' AND d.status='P' AND d.page='NL'";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((CommonModal) it.next());
		return records;

	}

	@Override
	public BigInteger getCountStatusFilesOfSubDistrict(String subDistrict, String status, String district,
			String fromDate, String todate) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		if (todate.equals("null")) {
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("select count(*) from " + district + " where Status='" + status
							+ "' and subDistrict='" + subDistrict + "' and  STR_TO_DATE(VerifiedDate, '%d-%m-%Y')  <= '"
							+ fromDate + "' ;")
					.list().iterator(); it.hasNext();)
				return (BigInteger) it.next();
		}
		return null;
	}

	@Override
	public List<String> getDateBaseOnDistrictandSubdistrictIfVolumeIsNotPresent(String district, String subDistrict) {
		String getYearsBasedOnDistrictAndSubDistrict = "SELECT distinct(substring(dateOfRegistration,'7',4))  FROM "
				+ district + " where district='" + district + "'  and subDistrict='" + subDistrict
				+ "' and length( cast( substring(dateOfRegistration,'7',4) as unsigned)) = 4 ";

		List<String> listOfYear = sessionFactory.getCurrentSession()
				.createSQLQuery(getYearsBasedOnDistrictAndSubDistrict).list();

		return listOfYear;

	}

	@Override
	public List<VolumeSequenceData> getAllDataFromVolumeSequenceBasedOnDistrictAndSubDistrict(String district,
			String subDistrict) {
		String getAllData = "Select u from VolumeSequenceData u where u.district='" + district + "' and u.subDistrict='"
				+ subDistrict + "'";

		List<VolumeSequenceData> listOfCommanModal = sessionFactory.getCurrentSession().createQuery(getAllData).list();

		return listOfCommanModal;
	}

	@Override
	public List<CommonModal> getDataBasedOnYearDistrictAndSubDistrict(String district, String subDistrict, String to) {

		String fromYear = to.split("-")[0];
		String toYear = to.split("-")[1];

		String getDataBasedOnFromYearAndToYear = "select u from " + district.trim() + " u where u.subDistrict='"
				+ subDistrict + "' and   ( str_to_date(u.dateOfRegistration,'%d-%m-%Y') between '" + fromYear
				+ "-04-01' and  '" + toYear + "-03-31')";

		List<CommonModal> optionalListOfCommanModel = sessionFactory.getCurrentSession()
				.createQuery(getDataBasedOnFromYearAndToYear).list();

		return optionalListOfCommanModel;

	}

	@Override
	public List<CommonModal> getDataBasedOnYearDistrictAndSubDistrict(String district, String subDistrict, String to,
			String from) {

		String getDataBasedOnFromYearAndToYear = "Select u from  " + district.trim() + "  u where u.district='"
				+ district.trim() + "' and u.subDistrict='" + subDistrict.trim() + "'  and  "
				+ " volumeNo between convert('" + from + "' , unsigned)  and  convert( '" + to + "' ,unsigned)";
		List<CommonModal> optionalListOfCommanModel = sessionFactory.getCurrentSession()
				.createQuery(getDataBasedOnFromYearAndToYear).list();
		return optionalListOfCommanModel;

	}

	@Override
	public List<String> getUploadedVolumes(String district, String subDistrict) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = "select distinct(balod.volumeNo) from " + district + " balod where balod.subDistrict='"
				+ subDistrict + "'";
		List<String> list = sessionFactory.getCurrentSession().createQuery(query).list();

		if (list == null || list.size() == 0)
			return new ArrayList<String>();
		return list;
	}

	@Override
	public boolean isVolumeExistsInVolumeSequence(String subDistrict, String  district, String volumeNo) {
        subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.indexOf("(")) : subDistrict;

        String checkIfVolumeSequencePresentOrNot="SELECT * FROM volumesequencedata  where District='"+district+"' and SubDistrict='"+subDistrict+"'" ;
        List list = sessionFactory.getCurrentSession().createSQLQuery(checkIfVolumeSequencePresentOrNot).list();
        if(list.size()>0) {
        
        try {
            String query="SELECT sno FROM volumesequencedata  where District='"+district+"' and SubDistrict='"+subDistrict+"' and convert( '"+volumeNo+"', unsigned) between convert(FromVolume ,unsigned) and convert(ToVolume, unsigned);";
            String firstResult = String
                    .valueOf(sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult());

            if ( firstResult != null &&  firstResult.isEmpty())
                return true;

            else
                return false;

        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
        }
        return false;

    }

	@Override
	public List<Map<String, String>> getCountFileClientMonthWise(ArrayList<String> users, String subDistrict,
			String district, String firstDate, String secondDate,String totalApproveIGRS,String uid) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		
		int allApproveCount=0;
		long manuallyApproveFile;

		for (String User : users) {

			String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
					+ subDistrict + "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate
					+ "' AND '" + secondDate + "') and (VerifiedBy = '" + User + "' or VerifiedBy = '" + User + "-VolumeApproved')";

		
			String RejectCountQuery = "Select count(*) from rejectfiles where district='" + district + "'and  subDistrict='"
					+ subDistrict + "' and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate + "' AND '"
					+ secondDate
					+ "') and VerifiedBy = '" + User + "'"; 

			Object ApproveCount = sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery)
					.getSingleResult();
			Object RejectCount = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).getSingleResult();

			
			allApproveCount=allApproveCount+Integer.parseInt(ApproveCount.toString());
			
			Map<String, String> map = new HashMap<String, String>();
			map.put("UserId", User);
			map.put("ApproveCount", ApproveCount.toString());
			map.put("RejectCount", RejectCount.toString());
			map.put("firstDate", firstDate);
			map.put("secondDate", secondDate);
			map.put("district", district);
			map.put("subDistrict", subDistrict);

			data.add(map);

		}
		// putting manually count
		int TotalApprove = Integer.parseInt(totalApproveIGRS);

		manuallyApproveFile = (long) TotalApprove - (long) allApproveCount;
		
		//in case of root we showing data of manually approve files 
		if(uid.equals("root")) {
			Map<String, String> map = new HashMap<String, String>();
			map.put("UserId", "Manually Approve By Client");
			map.put("ApproveCount", String.valueOf(manuallyApproveFile));
			map.put("RejectCount", "0");
			data.add(map);
		}
		else {
			int max = Integer.parseInt(data.get(0).get("ApproveCount"));
			int index = 0;
			for (int i = 0; i < data.size(); i++) {
				if (max < Integer.parseInt(data.get(i).get("ApproveCount"))) {
					max = Integer.parseInt(data.get(i).get("ApproveCount"));
					index = i;
				}
			}
			
			//subtracting in case of negative manual approve
			// putting extra count in maximum approve count
			if (manuallyApproveFile <= 0)
				data.get(index).put("ApproveCount", String.valueOf(max + manuallyApproveFile));
			else
				data.get(index).put("ApproveCount", String.valueOf(max + manuallyApproveFile));
		}	
		
		return data;
	}

	@Override
	public List<Map<String, String>> getCountFileClientForSrOnly(String uId, String subDistrict, String district,
			String firstDate, String secondDate) {
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();

		String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
				+ subDistrict + "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate
				+ "' AND '" + secondDate + "') and VerifiedBy = '" + uId + "'";

		String RejectCountQuery = "Select count(*) from rejectfiles where district='" + district + "'and  subDistrict='"
				+ subDistrict + "' and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate + "' AND '"
				+ secondDate + "') and  VerifiedBy = '" + uId + "'";

		Object ApproveCount = sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery).getSingleResult();
		Object RejectCount = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).getSingleResult();

		Map<String, String> map = new HashMap<String, String>();
		map.put("UserId", uId);
		map.put("ApproveCount", ApproveCount.toString());
		map.put("RejectCount", RejectCount.toString());
		map.put("firstDate", firstDate);
		map.put("secondDate", secondDate);
		map.put("district", district);
		map.put("subDistrict", subDistrict);

		data.add(map);
		return data;
	}

	@Override
	public ArrayList<Map<String, String>> getTotalUploadedFilesBetweenDates(String district, String subDistrict, String startDate,
			String currentDate) {
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		String UploadFileCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
				+ subDistrict + "'  and  (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '" + startDate
				+ "' AND '" + currentDate +  "')";
		
		
		String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
				+ subDistrict + "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + startDate
				+ "' AND '" + currentDate +  "')";

		
		String RejectCountQuery = "Select count(*) from rejectfiles where district='" + district + "'and  subDistrict='"
				+ subDistrict + "' and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + startDate + "' AND '"
				+ currentDate +  "')";
		
		Object UploadCount = sessionFactory.getCurrentSession().createSQLQuery(UploadFileCountQuery).getSingleResult();
		Object ApproveCount = sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery).getSingleResult();
		Object RejectCount = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).getSingleResult();

		Map<String, String> map = new HashMap<String, String>();
		map.put("UploadCount", UploadCount.toString());
		map.put("ApproveCount", ApproveCount.toString());
		map.put("RejectCount", RejectCount.toString());

		data.add(map);	
		return data;
	}

	@Override
	public List<Map<String, String>> getFileCountBetweenDates(String startDate, String currentDate,
			ArrayList<String> allDistricts, ArrayList<String> allSubDistrict) {
		
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		for (String district : allDistricts) {
			for (String subDistrict : allSubDistrict) {
				
				Map<String, String> map = new HashMap<String, String>();
				map.put("firstDate", startDate);
				map.put("secondDate", currentDate);
				map.put("district", district.split("\\(")[0]);
				map.put("subDistrict", subDistrict.split("\\(")[0]);

				
				startDate = commonController.formatQueryDate(startDate);
				currentDate = commonController.formatQueryDate(currentDate);
				
				
				/*
				 * Double totalUpload = 0d; Double totalApproveIGRS = 0d; Double totalRejectIGRS
				 * = 0d;
				 */

				String UploadFileCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
						+ subDistrict + "'  and  (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '" + startDate + "' AND '"
						+ currentDate + "')";

				String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
						+ subDistrict + "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
						+ startDate + "' AND '" + currentDate + "')";

				Object UploadCount = sessionFactory.getCurrentSession().createSQLQuery(UploadFileCountQuery)
						.getSingleResult();
				Object ApproveCount = sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery)
						.getSingleResult();

				map.put("totalUpload", UploadCount.toString());
				map.put("totalApproveIGRS", ApproveCount.toString());
				map.put("totalRejectIGRS", "0");

				data.add(map);

			}
			// getting reject count
			String RejectCountQuery = "Select district,subdistrict,count(*) from rejectfiles where (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
					+ startDate + "' AND '" + currentDate
					+ "')  and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')"
					+ " group by district,subdistrict";

			List<Object[]> rejectRecords = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).list();

			for (int i = 0; i < data.size(); i++) {
				for (Object[] reject : rejectRecords) {
					String District = reject[0].toString();
					String SubDistrict = reject[1].toString();

					if (District.equals(data.get(i).get("district"))
							&& SubDistrict.equals(data.get(i).get("subDistrict"))) {
						data.get(i).put("totalRejectIGRS", reject[2].toString());
						break;
					}

				}

			}

		}
		return data;
	}

	@Override
	public Double getApproveCountByDistrictSubDistrictAndDates(String firstDate, String secondDate, String district,
			String subDistrict) {
 
		firstDate=commonController.formatQueryDate(firstDate);
		secondDate=commonController.formatQueryDate(secondDate);
		
		String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
				+ subDistrict + "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate
				+ "' AND '" + secondDate + "') and (verifiedBy like '%sruser%' or  verifiedBy like '%DistrictAdmin%') ";

		BigInteger ApproveCount = (BigInteger) sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery)
				.getSingleResult();

		return ApproveCount.doubleValue();

	}

	@Override
	public ArrayList<Map<String, String>> getTotalUploadedFilesBetweenDates(String district, String startDate,
			String currentDate) {
		
		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		String UploadFileCountQuery = "select count(*) from  " + district.toLowerCase() + " where  (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '" + startDate
				+ "' AND '" + currentDate +  "')";
		
		
		String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + startDate
				+ "' AND '" + currentDate +  "')";

		
		/*
		 * String RejectCountQuery = "Select count(*) from rejectfiles where district='"
		 * + district + "' and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" +
		 * startDate + "' AND '" + currentDate + "')";
		 */
		
		Object UploadCount = sessionFactory.getCurrentSession().createSQLQuery(UploadFileCountQuery).getSingleResult();
		Object ApproveCount = sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery).getSingleResult();
		/*
		 * Object RejectCount =
		 * sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).
		 * getSingleResult();
		 */

		Map<String, String> map = new HashMap<String, String>();
		map.put("UploadCount", UploadCount.toString());
		map.put("ApproveCount", ApproveCount.toString());
		map.put("RejectCount", "0");

		data.add(map);	
		return data;
	}

	//
	@Override
	public List<Map<String, String>> getFileCountBetweenDates(String startDate, String currentDate,
			ArrayList<String> allDistricts, String uId) {

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();
		for (String district : allDistricts) {
			ArrayList<String> allSubDistrict = commonService.getAllSubDistrictByUserId(uId, district);
			for (String subDistrict : allSubDistrict) {

				Map<String, String> map = new HashMap<String, String>();
				map.put("firstDate", startDate);
				map.put("secondDate", currentDate);
				map.put("district", district.split("\\(")[0]);
				map.put("subDistrict", subDistrict.split("\\(")[0]);

				startDate = commonController.formatQueryDate(startDate);
				currentDate = commonController.formatQueryDate(currentDate);

				/*
				 * Double totalUpload = 0d; Double totalApproveIGRS = 0d; Double totalRejectIGRS
				 * = 0d;
				 */

				String UploadFileCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
						+ subDistrict + "'  and  (STR_TO_DATE(UploadDate,'%d-%m-%Y') BETWEEN '" + startDate + "' AND '"
						+ currentDate + "')";

				String ApproveCountQuery = "select count(*) from  " + district.toLowerCase() + " where subDistrict='"
						+ subDistrict + "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
						+ startDate + "' AND '" + currentDate + "')";

				Object UploadCount = sessionFactory.getCurrentSession().createSQLQuery(UploadFileCountQuery)
						.getSingleResult();
				Object ApproveCount = sessionFactory.getCurrentSession().createSQLQuery(ApproveCountQuery)
						.getSingleResult();

				map.put("totalUpload", UploadCount.toString());
				map.put("totalApproveIGRS", ApproveCount.toString());
				map.put("totalRejectIGRS", "0");

				data.add(map);

			}
			// getting reject count
			String RejectCountQuery = "Select district,subdistrict,count(*) from rejectfiles where (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
					+ startDate + "' AND '" + currentDate
					+ "')  and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')"
					+ " group by district,subdistrict";

			List<Object[]> rejectRecords = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).list();

			for (int i = 0; i < data.size(); i++) {
				for (Object[] reject : rejectRecords) {
					String District = reject[0].toString();
					String SubDistrict = reject[1].toString();

					if (District.equals(data.get(i).get("district"))
							&& SubDistrict.equals(data.get(i).get("subDistrict"))) {
						data.get(i).put("totalRejectIGRS", reject[2].toString());
						break;
					}

				}

			}

		}
		return data;
	}

	@Override
	public List<Map<String, String>> getUserWorkReportWithDate(String district, String subDistrict, String date) {
		// TODO Auto-generated method stub
		return null;
	}

}
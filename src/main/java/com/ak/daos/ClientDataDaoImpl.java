package com.ak.daos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

@Repository("ClientDataDao")
@SuppressWarnings({ "rawtypes", "unchecked" })
public class ClientDataDaoImpl  implements ClientDataDao{

	@Autowired
	private SessionFactory sessionFactory;
	private Session session;
	
	// add by kamal
		// client requirement
		@Override
		public List<Map<String, String>> getClientDataByUserid(String firstDate, String secondDate, String district,
				String subDistrict, String userId) {

			ArrayList<Map<String, String>> files = new ArrayList<>();

			String ApproveCountQuery = "select VerifiedDate,count(*) from  " + district.toLowerCase()
					+ " where subDistrict='" + subDistrict
					+ "' and Status='A' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate + "' AND '"
					+ secondDate + "') and (VerifiedBy = '" + userId + "' or VerifiedBy = '" + userId
					+ "-VolumeApproved') group by VerifiedDate";

			String RejectCountQuery = "Select VerifiedDate,count(*) from rejectfiles where  district='" + district
					+ "' and  subDistrict='" + subDistrict + "' and  (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
					+ firstDate + "' AND '" + secondDate + "') and  verifiedBy ='" + userId + "' group by VerifiedDate";

			session = sessionFactory.getCurrentSession();
			List<Object[]> approveRecords = session.createSQLQuery(ApproveCountQuery).list();

			session = sessionFactory.getCurrentSession();
			List<Object[]> rejectRecords = session.createSQLQuery(RejectCountQuery).list();

			List<Object[]> data1 = new ArrayList<Object[]>();
			data1.addAll(approveRecords);
			data1.addAll(rejectRecords);

			List<String> collect = data1.stream().filter(e -> e != null).map(e -> e[0]).map(Object::toString).distinct()
					.collect(Collectors.toList());

			try {

				for (String date : collect) {
					Map<String, String> map = new HashMap<>();
					map.put("userid", userId);
					map.put("date", date);

					String approveCount = "0";
					String rejectCount = "0";

					for (Object[] approve : approveRecords) {
						String approveDate = approve[0].toString();
						if (approveDate.equals(date)) {
							approveCount = approve[1].toString();
							break;
						}
					}

					for (Object[] reject : rejectRecords) {
						String rejectDate = reject[0].toString();
						if (rejectDate.equals(date)) {
							rejectCount = reject[1].toString();
							break;
						}
					}

					map.put("approveCount", approveCount);
					map.put("rejectCount", rejectCount);

					files.add(map);
				}

			} catch (Exception e) {
				System.out.println(e);
			}
			return files;

		}
}

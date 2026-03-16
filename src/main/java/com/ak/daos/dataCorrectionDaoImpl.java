package com.ak.daos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.modals.CommonModal;

@Repository("dataCorrectionDao")
public class dataCorrectionDaoImpl implements dataCorrectionDao {

	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Override
	public List<CommonModal> getFileIdsData(String district, String subDistrict) {

		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' ";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((CommonModal) it.next());

		return records;

	}

	@Override
	public int updateVolumeNoAndDocumentNo(String volumeNo, String documentNo, String fileId, String district,
			String subDistrict) {
		String query = "update " + district + " set volumeNo='" + volumeNo + "',documentNo='" + documentNo
				+ "' where fileid='" + fileId + "' and subDistrict='" + subDistrict + "' ";

		int executeUpdate = 0;
		try {
			executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();
		} catch (HibernateException hibernateException) {
			hibernateException.getStackTrace();
		}

		return executeUpdate;
	}

	@Override
	public int updateSrLoctionMain(String district, String subDistrict, String file) {
		String query = "update " + district + " set srlocation='" + subDistrict.toUpperCase() + "', registrationDistrict='" + district.toUpperCase() + "',revenueDistrict='" + district.toUpperCase() + "' where fileid='" + file + "' and subDistrict='" + subDistrict + "'";

		int executeUpdate = 0;
		try {
			executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();
		} catch (HibernateException hibernateException) {
			hibernateException.getStackTrace();
		}
		return executeUpdate;
	}

	@Override
	public ArrayList<Map<String, String>> getIncorrectDataOfRegistration(String district, String subDistrict) {
		
		ArrayList<Map<String, String>> files = new ArrayList<>();
		
		
		
		List<Object> records = new ArrayList<Object>();
		String query="select dateOfRegistration,fileId from " + district + " where  subDistrict='" + subDistrict + "' and LENGTH(dateOfRegistration) != 10";
		
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add( it.next());
		
		
		for(Object data:records) {
			 Object[] row = (Object[]) data;
			 Map<String, String> map = new HashMap<>();
			 
		     map.put("FileId", row[1].toString());
		     map.put("DateOfRegistration", row[0].toString());
		     map.put("District", district);
		     map.put("SubDistrict", subDistrict);
		     files.add(map);
		     
		}

		return files;

	}

}

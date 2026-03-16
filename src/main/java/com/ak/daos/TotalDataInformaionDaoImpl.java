package com.ak.daos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.transaction.Transactional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Transactional
@Repository
public class TotalDataInformaionDaoImpl implements  TotalDataInformaionDao{
	
	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@SuppressWarnings("rawtypes")
	@Override
	public ArrayList<Map<String, String>> getTotalVolumeByDistrictAndSubDistirct(String[] district, String[] subDistrict) {
		String dis = null;
		String query=null;
	
		ArrayList<Map<String, String>> files = new ArrayList<>();
		
		for(String subDis:subDistrict) {
			List<Object> records = new ArrayList<Object>();
				if (subDis.contains("(")) {
					dis=subDis.substring(subDis.indexOf("(")+1, subDis.indexOf(")"));
					subDis=	subDis.substring(0, subDis.indexOf("("));
					
					query="select count(distinct(volumeNo)) from "+dis+" where SubDistrict='"+subDis+"'";
					session = sessionFactory.getCurrentSession();
					for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
						records.add(it.next());
					Map<String, String> map = new HashMap<>();
					
					map.put("District", dis);
					map.put("SubDistrict", subDis);
					map.put("Volumes",records.get(0).toString() );
					files.add(map);
				}

		}
		
		return files;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public ArrayList<Map<String, String>> getTotalFilesByDistrictAndSubDistrict(String[] district,
			String[] subDistrict) {
		String dis = null;
		String query=null;
	
		ArrayList<Map<String, String>> files = new ArrayList<>();
		
		for(String subDis:subDistrict) {
			List<Object> records = new ArrayList<Object>();
				if (subDis.contains("(")) {
					dis=subDis.substring(subDis.indexOf("(")+1, subDis.indexOf(")"));
					subDis=	subDis.substring(0, subDis.indexOf("("));
					
					query="select count(distinct(FileId)) from "+dis+" where SubDistrict='"+subDis+"'";
					session = sessionFactory.getCurrentSession();
					for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
						records.add(it.next());
					Map<String, String> map = new HashMap<>();
					
					map.put("District", dis);
					map.put("SubDistrict", subDis);
					map.put("Files",records.get(0).toString() );
					files.add(map);
				}
		}
		return files;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public List<Object> getTotalDataInExcel(String[] district, String[] subDistrict) {
		
		String dis=null;
		String query=null;
		List<Object> records = new ArrayList<Object>();; 
	
		for(String subDis:subDistrict) {
		    
			
			dis=subDis.substring(subDis.indexOf("(")+1, subDis.indexOf(")"));
			subDis=	subDis.substring(0, subDis.indexOf("("));
			
			query="select * from  "+dis+" where SubDistrict='"+subDis+"'";
			session = sessionFactory.getCurrentSession();
			for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
				records.add(it.next());
			
			
			
			
		}
		return records;
	}
}

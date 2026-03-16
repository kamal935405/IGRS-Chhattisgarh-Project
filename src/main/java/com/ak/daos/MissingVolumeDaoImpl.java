package com.ak.daos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository("MissingVolumeDao")
@SuppressWarnings("rawtypes")
@Transactional
public class MissingVolumeDaoImpl implements MissingVolumeDao {
	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public ArrayList<String> getVolumeNoByDistrictSubDistrictYear(String district, String subDistrict) {
		ArrayList<String> volumeList = new ArrayList<String>();
		String query="Select distinct(VolumeNo) from missingVolume where subDistrict='"+subDistrict+"' and district='"+district+"' ORDER BY VolumeNo ASC;";
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery(query).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			volumeList.add((String) it.next());
		
		return volumeList;
	}
	
	@Override
	public ArrayList<String> getVolumeMismatchByDistrictSubDistrictYear(String district, String subDistrict, String year) {
		
		
		ArrayList<String> volumeListInRegister = new ArrayList<String>();
		
		//ArrayList<String> volumeList = new ArrayList<String>();
		//String query="Select distinct(VolumeNo) from " + district + " where subDistrict='"+subDistrict+"' and DateOfRegistration like '%"+year+"' ORDER BY VolumeNo DESC;";
		String query="Select distinct(VolumeNumber) from  register  where subDistrict=Upper('"+subDistrict+"') ORDER BY VolumeNumber DESC;";
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery(query).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			volumeListInRegister.add((String) it.next());
		return volumeListInRegister;
		
	}
	

	

}
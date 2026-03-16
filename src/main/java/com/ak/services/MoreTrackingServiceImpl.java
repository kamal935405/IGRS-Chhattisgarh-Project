package com.ak.services;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.MoreTrackingDao;

/* 
KAMAL
Date:-12/01/2022
*/

@Service("MoreTrackingService")
@Transactional
public class MoreTrackingServiceImpl implements MoreTreackingService
{

  @Autowired
  private MoreTrackingDao moreTrackingDao;
	
	
	@Override
	public ArrayList<Map<String, String>> getApprovedDistrictsInformation(String status, String district,
			String subDistrict) {
		
		return moreTrackingDao.getApprovedDistrictsInformation(status,district,subDistrict);
	}


	@Override
	public ArrayList<Map<String, String>> getPandingDistrictsInformation(String status, String district,
			String subDistrict) {
	
		return moreTrackingDao.getPandingDistrictsInformation(status,district,subDistrict);
	}


	@Override
	public ArrayList<Map<String, String>> getRejectedDistrictsInformation(String status, String district,
			String subDistrict) {
		
		return moreTrackingDao.getRejectedDistrictsInformation(status,district,subDistrict);
	}


	@Override
	public ArrayList<Map<String, String>> getPandingByNeelUploadUser(String status, String district,
			String subDistrict) {
		return moreTrackingDao.getPandingByNeelUploadUser(status,district,subDistrict);
	}

}

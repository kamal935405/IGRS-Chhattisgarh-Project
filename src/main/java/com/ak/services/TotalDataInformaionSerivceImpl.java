package com.ak.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ak.daos.TotalDataInformaionDao;

@Service
public class TotalDataInformaionSerivceImpl implements TotalDataInformaionSerivce{
	
	@Autowired
	private TotalDataInformaionDao  totalDataInformaionDao;

	@Override
	public ArrayList<Map<String, String>> getTotalVolumeByDistrictAndSubDistirct(String[] district, String[] subDistrict) {
		return totalDataInformaionDao.getTotalVolumeByDistrictAndSubDistirct(district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getTotalFilesByDistrictAndSubDistrict(String[] district,
			String[] subDistrict) {
		return totalDataInformaionDao.getTotalFilesByDistrictAndSubDistrict(district, subDistrict);
	}

	@Override
	public List<Object> getTotalDataInExcel(String[] district, String[] subDistrict) {
		return totalDataInformaionDao.getTotalDataInExcel(district,subDistrict);
		
	}

	
	
	
	

}

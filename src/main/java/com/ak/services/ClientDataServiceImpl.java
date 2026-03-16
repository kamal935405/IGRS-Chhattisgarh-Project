package com.ak.services;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.ClientDataDao;


@Service("ClientDataService")
@Transactional
public class ClientDataServiceImpl implements ClientDataService{

	@Autowired
	private ClientDataDao clientDataDao;
	
	@Override
	public List<Map<String, String>> getClientDataByUserid(String firstDate, String secondDate, String district,
			String subDistrict, String userId) {
		
		return clientDataDao.getClientDataByUserid(firstDate,secondDate,district,subDistrict,userId);
	}

}

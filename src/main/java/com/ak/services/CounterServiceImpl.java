package com.ak.services;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.CounterDao;

@Service("CounterService")
@Transactional
public class CounterServiceImpl implements CounterService{
	
	@Autowired
	private CounterDao counterDao;

	@Override
	public void saveAllDataInMasterDataTable() {
		counterDao.saveAllDataInMasterDataTable();
	}

	@Override
	public BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId) {
		return counterDao.getAllFilesDistricts(officeLevel, userType, uId);
	}

	@Override
	public BigDecimal getAllStatusFiles(String officeLevel, String userType, String uId, String status) {
		return counterDao.getAllStatusFiles(officeLevel, userType, uId, status);
	}


}

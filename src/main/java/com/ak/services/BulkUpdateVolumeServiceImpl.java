package com.ak.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.BulkUpdateVolumeDao;
import com.ak.modals.Register;

@Service("bulkUpdateVolumeService")
@Transactional
public class BulkUpdateVolumeServiceImpl implements BulkUpdateVolumeService {
	
	
	
	@Autowired
	private BulkUpdateVolumeDao bulkUpdateVolumeDao;

	
	
	
	@Override
	public void UpdateVolume(String  [] data, String district, String subDistrict,Register reg) {
	 bulkUpdateVolumeDao.UpdateVolume( data, district, subDistrict,reg);
	}

	@Override
	public Register getAlldata(String [] data, String district, String subDistrict) {
		return bulkUpdateVolumeDao.getAlldata( data, district, subDistrict);
		
	}
	
	@Override
	public boolean isContainAlphabetOrDash(String [] data) {
		return bulkUpdateVolumeDao.isContainAlphabetOrDash(data);	
	}
	
	@Override
	public void changeStatus(String fileId,String sno,String status,String SubDistrict,String district) {
		bulkUpdateVolumeDao.changeStatus(fileId,sno,status,SubDistrict,district);	
	}
}
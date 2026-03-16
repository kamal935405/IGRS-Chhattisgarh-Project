package com.ak.services;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.SoftDistrictSubDistrictDao;

@Service("SoftDistrictSubDistrictService")
@Transactional

public class SoftDistrictSubDistrictServiceImpl implements SoftDistrictSubDistrictService {
	@Autowired
	private SoftDistrictSubDistrictDao softDistrictSubDistrictDao;


	

	@Override
	public ArrayList<String> getAllVolumeFromSubDistrict(String district, String subDistrict,String type,int pageNo,String count) {
		return softDistrictSubDistrictDao.getAllVolumeFromSubDistrict(district, subDistrict,type,pageNo,count);
	}
	
	@Override
	public  ArrayList<Map<String,String>> getAllDataStatusDistrictwise(String officeLevel, String userType, String uId){
		return softDistrictSubDistrictDao.getAllDataStatusDistrictwise(officeLevel, userType,uId);
		
	}
	
	
	@Override
	public  ArrayList<Map<String,String>> getAllDataStatusSubDistrictwise(String officeLevel, String userType, String uId,String district){
		return softDistrictSubDistrictDao.getAllDataStatusSubDistrictwise(officeLevel, userType,uId,district);
	}
	
	@Override
	public  ArrayList<Map<String,String>> getAllDataStatusVolumewise( String uId,String district,String subDistrict, String type,int pageNo){
		return softDistrictSubDistrictDao.getAllDataStatusVolumewise(uId, district,subDistrict,type, pageNo);
	}
	
	@Override
	public BigInteger getTotalFileUploadedDistrictwise(String district) {
		return softDistrictSubDistrictDao.getTotalFileUploadedDistrictwise(district);
	}
	
	@Override
	public BigInteger getTotalCsvUploadedDistrictwise(String district) {
		return softDistrictSubDistrictDao.getTotalCsvUploadedDistrictwise(district);
	}
	
	@Override
	public BigInteger getTotalFileQcNeelDistrictwise(String district) {
		return softDistrictSubDistrictDao.getTotalFileQcNeelDistrictwise(district);
		
	}
	
	@Override
	public BigInteger getTotalFileQcIgrsDistrictwise(String district) {
		return softDistrictSubDistrictDao.getTotalFileQcIgrsDistrictwise(district);
		
	}
	
	@Override
	public ArrayList<String> getAllSubDistrictByDistrict(String district){
		return softDistrictSubDistrictDao.getAllSubDistrictByDistrict(district);
	}
	
	@Override
	public BigInteger getTotalFileUploadedSubDistrictwise(String district, String subDistrict) {
		return softDistrictSubDistrictDao.getTotalFileUploadedSubDistrictwise(district, subDistrict);

	}
	
	@Override
	public BigInteger getTotalCsvUploadedSubDistrictwise(String district,String subDistrict) {
		return softDistrictSubDistrictDao.getTotalCsvUploadedSubDistrictwise(district,subDistrict);
		
	}
	@Override
	public BigInteger getTotalFileQcNeelSubDistrictwise(String district,String subDistrict) {
		return softDistrictSubDistrictDao.getTotalFileQcNeelSubDistrictwise(district,subDistrict);
		
	}
	@Override
	public BigInteger getTotalFileQcIgrsSubDistrictwise(String district, String subDistrict) {
		return softDistrictSubDistrictDao.getTotalFileQcIgrsSubDistrictwise(district,subDistrict);
	}
	
	
	@Override
	public BigInteger getTotalFileUploadedVolumewise(String district, String subDistrict, String volumeNo) {
		return softDistrictSubDistrictDao.getTotalFileUploadedVolumewise(district, subDistrict, volumeNo);

	}
	
	@Override
	public BigInteger getTotalCsvUploadedVolumewise(String district,String subDistrict,String volumeNo) {
		return softDistrictSubDistrictDao.getTotalCsvUploadedVolumewise(district,subDistrict,volumeNo);
		
	}
	@Override
	public BigInteger getTotalFileQcNeelVolumewise(String district,String subDistrict,String volumeNo) {
		return softDistrictSubDistrictDao.getTotalFileQcNeelVolumewise(district,subDistrict,volumeNo);
		
	}
	@Override
	public BigInteger getTotalFileQcIgrsVolumewise(String district, String subDistrict,String volumeNo) {
		return softDistrictSubDistrictDao.getTotalFileQcIgrsVolumewise(district,subDistrict,volumeNo);
	}
	
	@Override
	public BigInteger getAllVolumeCount(String district, String subDistrict ) {
		return softDistrictSubDistrictDao.getAllVolumeCount(district,subDistrict);
	}
	
	

}
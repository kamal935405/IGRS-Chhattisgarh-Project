package com.ak.services;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Map;

/*For Upload Data Form Module - 22-11-2021*/
public interface SoftDistrictSubDistrictService {
	
	public ArrayList<String> getAllVolumeFromSubDistrict(String district,String subDistrict,String type,int pageNo,String count);
	
	public  ArrayList<Map<String,String>> getAllDataStatusDistrictwise(String officeLevel, String userType, String uId);
	
	public  ArrayList<Map<String,String>> getAllDataStatusSubDistrictwise(String officeLevel, String userType, String uId,String district);
	
	public  ArrayList<Map<String,String>> getAllDataStatusVolumewise( String uId,String district,String subDistrict,String type,int pageNo);
	
	public  BigInteger getTotalFileUploadedDistrictwise(String district);
	public  BigInteger getTotalCsvUploadedDistrictwise(String district);
	
	public BigInteger getTotalFileQcNeelDistrictwise(String district);
	public BigInteger getTotalFileQcIgrsDistrictwise(String district);
	public ArrayList<String> getAllSubDistrictByDistrict(String district);
	
	public BigInteger getTotalFileUploadedSubDistrictwise(String district,String subDistrict);
	public BigInteger getTotalCsvUploadedSubDistrictwise(String district,String subDistrict);
	
	public BigInteger getTotalFileQcNeelSubDistrictwise(String district,String subDistrict);
	public BigInteger getTotalFileQcIgrsSubDistrictwise(String district, String subDistrict);
		
	public BigInteger getTotalFileUploadedVolumewise(String district,String subDistrict,String volumeNo);
	public BigInteger getTotalCsvUploadedVolumewise(String district,String subDistrict,String volumeNo);
	
	public BigInteger getTotalFileQcNeelVolumewise(String district,String subDistrict,String volumeNo);
	public BigInteger getTotalFileQcIgrsVolumewise(String district, String subDistrict,String volumeNo);
	
	public BigInteger getAllVolumeCount(String district, String subDistrict );
	
	
	
	
}

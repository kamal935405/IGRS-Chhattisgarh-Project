package com.ak.services;

import com.ak.modals.Register;

public interface BulkUpdateVolumeService {
	
	
	
	public void UpdateVolume(String [] data, String district, String subDistrict,Register register);
	
	public Register getAlldata(String [] data, String district, String subDistrict);
	
	public boolean isContainAlphabetOrDash(String [] data);
	
	public void changeStatus(String fileId,String sno,String status,String SubDistrict,String district);
}

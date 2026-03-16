package com.ak.daos;

import com.ak.modals.Register;

public interface BulkUpdateVolumeDao {
	
	
	
	public void UpdateVolume(String [] data, String district, String subDistrict,Register reg);
	
	public Register getAlldata(String [] data, String district, String subDistrict);
	
	public boolean isContainAlphabetOrDash(String [] data);
	
	public void changeStatus(String fileId,String sno,String status,String SubDistrict,String district);
}

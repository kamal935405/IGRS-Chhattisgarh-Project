package com.ak.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.LotsDataMainDao;
import com.ak.modals.CommonModal;
import com.ak.modals.VolumeDetails;
import com.ak.modals.VolumeSequenceData;

@Service("LotsDataMainService")
@Transactional
public class LotsDataMainServiceImpl implements LotsDataMainService {

	@Autowired
	private LotsDataMainDao lotsDataMainDao;

	@Override
	public List<String> getFileDetailsByFileId(String uId,List<String> fileId, String district, String subDistrict,String status) {
		return lotsDataMainDao.getFileDetailsByFileId(uId,fileId, district, subDistrict,status);
	}

	@Override
	public void updateFileIdStatus(String fileId, String status, String uId, String district) {
		this.lotsDataMainDao.updateFileIdStatus(fileId, status, uId, district);
	}

	@Override
	public void createLots(CommonModal commonModal) {
		this.lotsDataMainDao.createLots(commonModal);
	}

	@Override
	public List<String> getAllLotsNameByDistrictNameSubDistrict(String district, String subDistrict, String type) {
		return this.lotsDataMainDao.getAllLotsNameByDistrictNameSubDistrict(district, subDistrict,type);
	}

	@Override
	public ArrayList<Map<String, String>> retrieveLotsNoWithQC(String district, String subDistrict,String page,boolean verifyPermission) {
		return this.lotsDataMainDao.retrieveLotsNoWithQC(district, subDistrict,page,verifyPermission);
	}

	@Override
	public List<String> fileListBylots(String district, String subDitrict, String lotsNumber,String status) {
		return this.lotsDataMainDao.fileListBylots(district, subDitrict, lotsNumber,status);
	}

    @Override
	public Map<String, String> retrieveQcOfLotsByLotName(String district, String subDistrict, String lotsNo){
    	return this.lotsDataMainDao.retrieveQcOfLotsByLotName(district, subDistrict, lotsNo);
    }

	@Override
	public  List<Map<String, String>> getAllDestailsOfLotsByLotId(String district, String subDistrict, String lotId) {
		return this.lotsDataMainDao.getAllDestailsOfLotsByLotId(district, subDistrict, lotId);
	}

	@Override
    public List<CommonModal> getFileDetailsByFileId(String uId,List<String> fileId, String district, String subDistrict) {
        return lotsDataMainDao.getFileDetailsByFileId(uId,fileId, district, subDistrict);
    }
	
	
	@Override
    public void updateFileIdStatusInMainLots(String district, String subDistrict, String uId,
            List<String> fileIdMainLotsWise) {
         this.lotsDataMainDao.updateFileIdStatusInMainLots(district,subDistrict,uId,fileIdMainLotsWise);
        
    }

	@Override
	public void updateLotsFileStatus(String string, String string2, String string3, String string4, String string5) {
		 this.lotsDataMainDao.updateLotsFileStatus(string,string2,string3,string4,string5);
	}

	@Override
	public String getStattusOfFileByFileIdAndDistrictAndSubDistrict(String string, String string2, String fileId) {
	    return	lotsDataMainDao.getStattusOfFileByFileIdAndDistrictAndSubDistrict(string,string2,fileId);
	}

	@Override
    public List<String> getFileListBylots(String uId, String district, String subDitrict, String lotsNumber) {
        return lotsDataMainDao.fileListBylots(district, subDitrict, lotsNumber);
    }

	@Override
	public List<String> getFileDetailsByYears(String district, String subDistrict, String lotsNum, String status) {
		 return lotsDataMainDao.getFileDetailsByYears(district, subDistrict, lotsNum,status);
	}

	@Override
	public List<VolumeDetails> getVolumeDestailsByVolume(String district, String subDistrict, List<String> volumeList,
			String status) {
		return this.lotsDataMainDao.getVolumeDestailsByVolume(district, subDistrict, volumeList, status);
	}
}

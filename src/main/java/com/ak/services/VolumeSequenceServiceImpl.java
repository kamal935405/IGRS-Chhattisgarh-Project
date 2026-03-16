package com.ak.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.VolumeSequecnceDao;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.VolumeSequenceData;

@Service("VolumeSequenceService")
@Transactional
public  class VolumeSequenceServiceImpl implements VolumeSequenceService{

	@Autowired
	private VolumeSequecnceDao volumeSequecnceDao;
	
	@Override
	public void insertOrUpdateVolumeRecord(VolumeSequenceData balod) {
		volumeSequecnceDao.insertOrUpdateVolumeRecord(balod);
	}

	@Override
	public List<String> getVolumeList(String startVolumeNo, String endVolumeNo, String district, String subDistrict,boolean con) {
		return volumeSequecnceDao.getVolumeList(startVolumeNo,endVolumeNo,district,subDistrict,con);
	}

	@Override
	public void saveMissingVolume(List<String> missingVolumeList, String district, String subDistrict) {
		volumeSequecnceDao.saveMissingVolume(missingVolumeList,district,subDistrict);
	}

	@Override
	public List<String> getDocumentList(String startVolumeNo, String endVolumeNo, String district, String subDistrict) {
		return volumeSequecnceDao.getDocumentList(startVolumeNo,endVolumeNo,district,subDistrict);
	}

	@Override
	public List<String> getDocumentListByVolume(String volume, String district, String subDistrict,boolean con) {
		return volumeSequecnceDao.getDocumentListByVolume(volume,district,subDistrict,con);
	}

	@Override
	public void saveMissingDocumentNo(MissingDocumentNo missingDocumentNo) {
		volumeSequecnceDao.saveMissingDocumentNo(missingDocumentNo);
	}

	@Override
	public String getVolumeSequenceYearHelp(String help, String key, String value, String uId) {
		return volumeSequecnceDao.getVolumeSequenceYearHelp(help,key,value,uId);
	}

	@Override
	public void addInLots(String lotsFileId, String district, String subDistrict, String fileId, String fromYear,
			String toYear, boolean con) {
		volumeSequecnceDao.addInLots(lotsFileId,district,subDistrict,fileId,fromYear,toYear,con);
	}

	@Override
	public String getTotalDeedInSubDistrict(String district, String subDistrict) {
		return volumeSequecnceDao.getTotalDeedInSubDistrict(district, subDistrict);
	}

	@Override
	public List<String> getVolumeByYearAndSubDistrict(String year, String district, String subDistrict) {

		return volumeSequecnceDao.getVolumeByYearAndSubDistrict(year, district, subDistrict);
	}

	@Override
	public String getTotalVolumeInSubDistrict(String district, String subDistrict) {
		
		return this.volumeSequecnceDao.getTotalVolumeInSubDistrict(district, subDistrict);
	}

	@Override
	public boolean isVolumeExistsInVolumeSequence(String district, String subDistrict, String volumeNo) {
	 return volumeSequecnceDao.isVolumeExistsInVolumeSequence( district,  subDistrict,  volumeNo);
	}

	@Override
	public List<Object[]> getTotalVolumeAndDeedInSubDistrict(String district, String subDistrict) {
		return volumeSequecnceDao.getTotalVolumeAndDeedInSubDistrict( district,  subDistrict);
	}

	@Override
	public List<VolumeSequenceData> getDataByVolumeNoFromVolumeSequence(String volumeNo, String district,
			String subDistrict) {
		return volumeSequecnceDao.getDataByVolumeNoFromVolumeSequence(volumeNo,district,subDistrict);
	}

}

package com.ak.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.dataCorrectionDao;
import com.ak.modals.CommonModal;

@Service("dataCorrectionService")
@Transactional
public class dataCorrectionServiceImpl  implements DataCorrectionService{
	
	
	@Autowired
	private dataCorrectionDao	datacorrectiondao;

	@Override
	public List<CommonModal> getFileIdsData(String district, String subDistrict) {
		return datacorrectiondao.getFileIdsData(district,subDistrict);
	}

	@Override
	public int updateVolumeNoAndDocumentNo(String volumeNo, String documentNo, String fileId,String district,String subDistrict) {
		 return datacorrectiondao.updateVolumeNoAndDocumentNo(volumeNo,documentNo,fileId,district,subDistrict);
		
	}

	@Override
	public int updateSrLoctionMain(String district, String subDistrict, String file) {
		return datacorrectiondao.updateSrLoctionMain(district,subDistrict,file);
	}

	@Override
	public ArrayList<Map<String, String>> getIncorrectDataOfRegistration(String district, String subDistrict) {
		return datacorrectiondao.getIncorrectDataOfRegistration(district,subDistrict);
	}
	
	
	

}

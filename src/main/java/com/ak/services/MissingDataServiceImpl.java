package com.ak.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.daos.MissingDataDao;
import com.ak.modals.CommonModal;

@Component
public class MissingDataServiceImpl implements MissingDataService {

	@Autowired
	private MissingDataDao missingDataDao;

	@Override
	public void deleteMissingDocumentNo(CommonModal commonModal) {
		this.missingDataDao.deleteMissingDocumentNo(commonModal);
	}

	@Override
	public void deleteMissingVolumeNo(CommonModal commonModal) {
		this.missingDataDao.deleteMissingVolumeNo(commonModal);
	}

}

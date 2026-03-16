package com.ak.daos;

import org.springframework.stereotype.Service;

import com.ak.modals.CommonModal;

@Service
public interface MissingDataDao {

	void deleteMissingDocumentNo(CommonModal commonModal);

	void deleteMissingVolumeNo(CommonModal commonModal);
 
}

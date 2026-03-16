package com.ak.services;

import org.springframework.stereotype.Service;

import com.ak.modals.CommonModal;

@Service
public interface MissingDataService {

	void deleteMissingDocumentNo(CommonModal commonModal);
	void deleteMissingVolumeNo(CommonModal commonModal);

}

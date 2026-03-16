package com.ak.services;

import java.math.BigDecimal;

public interface CounterService {

	void saveAllDataInMasterDataTable();

	BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId);

	BigDecimal getAllStatusFiles(String officeLevel, String userType, String uId, String status);


}

package com.ak.daos;

import java.math.BigDecimal;

public interface CounterDao {

	void saveAllDataInMasterDataTable();

	BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId);

	BigDecimal getAllStatusFiles(String officeLevel, String userType, String uId, String status);


}

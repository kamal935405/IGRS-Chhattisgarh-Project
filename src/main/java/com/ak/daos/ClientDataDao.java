package com.ak.daos;

import java.util.List;
import java.util.Map;

public interface ClientDataDao {

	List<Map<String, String>> getClientDataByUserid(String firstDate, String secondDate, String district,
			String subDistrict, String userId);

}

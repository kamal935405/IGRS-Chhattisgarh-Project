package com.ak.services;


import java.util.List;
import java.util.Map;


public interface ClientDataService {
	
	public List<Map<String, String>> getClientDataByUserid(String firstDate, String secondDate, String district,
			String subDistrict, String userId);

}

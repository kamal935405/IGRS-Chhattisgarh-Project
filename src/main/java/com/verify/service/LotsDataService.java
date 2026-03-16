package com.verify.service;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.verify.modals.LotsPercentageAccessBean;


@Service
public interface LotsDataService {

	ArrayList<Map<String, String>> retrieveLotsNoByDistrictAndSubDistrict(String district, String subDistrict);

	List<String> fileListBylots(String lotsNo);

	void updateFileIdStatus(String fileId, String status, String uId, String district);

	void refreshLotsPercentage();

	List<String> getAllLotsNameByDistrictNameSubDistrict(String district, String subDistrict, String string);

	List<Map<String, String>> getTrackIGRS(String uId, HttpServletRequest request);

	List<Map<String, String>> getTrackDistrict(String uId, String district);

	List<LotsPercentageAccessBean> getTrackSubDistrict(String uId, String district, String subDistrict);

	List<Map<String, String>> getTrackLotsByLotName(String uId, String district, String subDistrict, String lotName);

	ByteArrayInputStream generateTrackingReport(String uId, String key, HttpServletRequest request);

	List<LotsPercentageAccessBean> getTrackSubDistrictFromLotsPercentage(String uId, String district,
			String subDistrict);

}

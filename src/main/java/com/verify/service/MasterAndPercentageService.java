package com.verify.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.verify.modals.MasterAndPercentagerAccessBean;

@Service
public interface MasterAndPercentageService {

	List<MasterAndPercentagerAccessBean> getTrackSubDistrict(String uId, String district, String subDistrict,String type);

	Map<String, String> retrieveQcLotsByNameFromMastarTable(String district, String subDistrict, String lotsNum);

	void saveMasterAndPercentagerAccessBean(MasterAndPercentagerAccessBean masterAndPercentagerAccessBean);

	MasterAndPercentagerAccessBean findByDistrictAndSubDistrictAndYear(String distrct, String subDistrict, String year);

	void RefreshMasterAndLotsPercenTageDataTable();

	Double findAvgApproveOfNeelDitrict(String district);

	List<MasterAndPercentagerAccessBean> findAllByDistrict(String district);

	Double findAvgAproveOfIgrsByDitrict(String district);

	List<Map<String, Object>> setAprovePercentageOfNeelAndIgrsInDistricts(String userId, HttpServletRequest request);

	List<MasterAndPercentagerAccessBean> findByDistrictAndSubDistrict(String district, String subDistrict);

	List<Map<String, String>> setAprovePercentageOfNeelAndIgrsInSubDistricts(String district);

	List<MasterAndPercentagerAccessBean> setAprovePercentageOfNeelAndIgrsInYear(String district, String subdistrict);

	List<Map<String, String>> setFilesByDistrictAndSubdistrictAndYear(String district, String subDistrict,
			String lotName);

	void deleteAllData();

}

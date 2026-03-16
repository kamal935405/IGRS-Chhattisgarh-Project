package com.ak.services;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ak.daos.FileInfoDao;

@Service
public class FileInfoServiceImpl implements FileInfoService {

	@Autowired
	private FileInfoDao fileInfoDao;

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status,
			String district, String subdistrict, String userType, String officeLevel, String userName, String fromDate,
			String toDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformation(uId, status, district, subdistrict, userType,
				officeLevel, userName, fromDate, toDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDate(String district, String toDate,
			String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationDate(district, toDate, fromDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String district, String subDistrict,
			String toDate, String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformation(district, subDistrict, toDate, fromDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String district, String subDistrict,
			String userName, String toDate, String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformation(district, subDistrict, userName, toDate, fromDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district, String toDate,
			String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationByNeel(district, toDate, fromDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district,
			String subDistrict, String toDate, String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, toDate, fromDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String district,
			String subDistrict, String userName, String toDate, String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, userName, toDate,
				fromDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByNeel(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel, String userName, String fromDate,
			String toDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationByNeel(uId, status, district, subDistrict, userType,
				officeLevel, userName, fromDate, toDate);
	}

	@Override
	public ArrayList<Map<String, String>> getAllIGRSDataByDays(String officeLevel) {
		return fileInfoDao.getAllIGRSDataByDays(officeLevel);
	}

	@Override
	public ArrayList<Map<String, String>> getAllIGRSDataByAllDays(String officeLevel) {
		return fileInfoDao.getAllIGRSDataByAllDays(officeLevel);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDateReject(String district,
			String toDate, String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationDateReject(district, toDate, fromDate);

	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationDateReject(String district,
			String subDistrict, String toDate, String fromDate) {
		return fileInfoDao.getAllApprovedDistrictsWithInformationDateReject(district, subDistrict, toDate, fromDate);

	}
}

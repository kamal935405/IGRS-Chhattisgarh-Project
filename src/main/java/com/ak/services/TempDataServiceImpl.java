package com.ak.services;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.daos.TempDataDao;

/**
 * @author @Ankush
 * @since 07-10-2022
 *
 */

@Component
public class TempDataServiceImpl implements TempDataService {

	@Autowired
	private TempDataDao tempDataDao;

	@Override
	public void createTempData() {
		tempDataDao.createTempData();
	}

	@Override
	public long totalSumBySubdistrict(String district, String subDistrict) {
		return this.tempDataDao.totalSumBySubdistrict(district, subDistrict);
	}

	@Override
	public void generateTempReport(HttpServletResponse response) {
		this.tempDataDao.generateTempReport(response);
	}

	@Override
	public void updateDataIntoTempTable(String district, String subDistrict, String fileId, int totalPage) {
		this.tempDataDao.updateDataIntoTempTable(district, subDistrict, fileId, totalPage);
	}

	@Override
	public long totalSumByDistrict(String district) {
		return this.tempDataDao.totalSumByDistrict(district);
	}

	@Override
	public void deleteDataFromTemp(String district, String subDistrict, String fileId) {
		this.tempDataDao.deleteDataFromTemp(district, subDistrict, fileId);
	}

	@Override
	public String increasePages(String district, String subDistrict, Integer pages) {
		return this.tempDataDao.increasePages(district, subDistrict, pages);
	}

	@Override
	public String syncTempTable(String district, String subDistrict) {
		return this.tempDataDao.syncTempTable(district, subDistrict);
	}

}

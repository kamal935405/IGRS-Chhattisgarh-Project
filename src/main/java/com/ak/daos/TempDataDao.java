package com.ak.daos;

import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Service;

/**
 * @author @Ankush
 * @since 07-10-2022
 *
 */

@Service
public interface TempDataDao {
	void createTempData();

	long totalSumBySubdistrict(String district, String subDistrict);

	long totalSumByDistrict(String district);

	void generateTempReport(HttpServletResponse response);

	void updateDataIntoTempTable(String district, String subDistrict, String fileId, int totalPage);

	void deleteDataFromTemp(String district, String subDistrict, String fileId);

	String increasePages(String district, String subDistrict, Integer pages);

	String syncTempTable(String district, String subDistrict);

}

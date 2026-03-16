package com.ak.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.daos.RejectFileDao;
import com.ak.modals.RejectFiles;
import com.verify.modals.FreezeActivites;

/**
 * @author @Ankush
 * @since 30-11-2022
 * @see Client reject opeeration and handled the comment's
 */
@Component
public class RejectFileServiceImpl implements RejectFileService {

	@Autowired
	private RejectFileDao rejectFileDao;

	@Override
	public void saveRejectFile(RejectFiles rejectFiles) {
		this.rejectFileDao.saveRejectFile(rejectFiles);

	}

	@Override
	public List<RejectFiles> getAllRejectFilesByverifiedBy(String district, String subDistrict, List<String> fileIds) {
		return this.rejectFileDao.getAllRejectFilesByverifiedBy(district, subDistrict, fileIds);
	}

	@Override
	public Double getRejectFileCountByVerfiedByAndVerfiedDate(String firstDate, String secondDate,String district, String subDistrict) {
		return this.rejectFileDao.getRejectFileCountByVerfiedByAndVerfiedDate(firstDate, secondDate,district,subDistrict);
	}

	@Override
	public List<Object[]> getRejectFileCount(String firstDate, String secondDate) {
		
		return this.rejectFileDao.getRejectFileCount(firstDate,secondDate);
	}

	@Override
	public Double getRejectFileCountBetweenDates(String firstDate, String secondDate) {
		return this.rejectFileDao.getRejectFileCountBetweenDates(firstDate,secondDate);
	}
}

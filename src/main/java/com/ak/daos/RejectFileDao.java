package com.ak.daos;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ak.modals.RejectFiles;

/**
 * @author @Ankush
 * @since 30-11-2022
 * @see Client reject opeeration and handled the comment's
 */ 

@Service
public interface RejectFileDao {
	void saveRejectFile(RejectFiles rejectFiles);
	List<RejectFiles> getAllRejectFilesByverifiedBy(String district, String subDistrict, List<String> fileIds);
	
	Double getRejectFileCountByVerfiedByAndVerfiedDate(String firstDate, String secondDate,String district, String subDistrict);

	List<Object[]> getRejectFileCount(String firstDate, String secondDate);

	Double getRejectFileCountBetweenDates(String firstDate, String secondDate);

}

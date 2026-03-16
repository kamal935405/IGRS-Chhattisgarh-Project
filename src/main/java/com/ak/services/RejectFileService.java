package com.ak.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ak.modals.RejectFiles;
import com.verify.modals.FreezeActivites;

/**
 * @author @Ankush
 * @since 30-11-2022
 * @see Client reject opeeration and handled the comment's
 */

@Service
public interface RejectFileService {

	void saveRejectFile(RejectFiles rejectFiles);

	List<RejectFiles> getAllRejectFilesByverifiedBy(String district, String subDistrict, List<String> fileIds);

	Double getRejectFileCountByVerfiedByAndVerfiedDate(String firstDate, String secondDate,String district, String subDistrict);

	List<Object[]> getRejectFileCount(String firstDate, String secondDate);

	Double getRejectFileCountBetweenDates(String firstDate, String secondDate);
}

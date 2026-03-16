package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.UpdateTrackLogs;

@Repository
public interface UpdateTrackLogRepository extends JpaRepository<UpdateTrackLogs, Integer> {

	@Query("SELECT u FROM UpdateTrackLogs u WHERE u.userId = :userId and STR_TO_DATE(u.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<UpdateTrackLogs> findAllByUserIdAndFromDateAndToDate(String userId, String fromDate, String toDate);

	List<UpdateTrackLogs> findTop200ByUserId(String userId);

	List<UpdateTrackLogs> findByDistrictAndSubDistrictAndFileIdOrderBySnoDesc(String district, String subDistrict,
			String fileId);

	List<UpdateTrackLogs> findByUserId(String userId);
}

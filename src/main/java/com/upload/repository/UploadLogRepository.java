package com.upload.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.upload.modals.UploadLog;

@Repository
public interface UploadLogRepository extends JpaRepository<UploadLog, Integer> {

	@Query("SELECT u FROM UploadLog u WHERE u.userId = :userId and STR_TO_DATE(u.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<UploadLog> findByUserIdAndFromDateAndToDate(String userId, String fromDate, String toDate);

	// ArrayList<UploadLog> findByDistrictAndSubDistrictAndFileId(String district,
	// String subDistrict, String fileId);

	List<UploadLog> findTop500ByUserIdOrderByUserIdAsc(String userId);

	List<UploadLog> findTop500ByUserId(String userId);

	List<UploadLog> findByUserIdAndActivityLike(String userId, String activity);

	long countByUserIdAndDateAndActivityLike(String userId, String date, String activity);

	@Query("select count(u) from UploadLog u where u.userId=:userId and u.activity like:activity and STR_TO_DATE(u.date,'%d-%m-%Y') BETWEEN :startDate AND :endDate")
	long countByUserIdAndActivityLikeAndDateBetween(String userId, String activity, String startDate, String endDate);

	@Query(value = "SELECT * FROM UploadLog WHERE activity like :activity order by sno desc", nativeQuery = true)
	List<UploadLog> findByActivityLike(String activity);
}

package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.VerifyLog;

@Repository
public interface VerifyLogRepository extends JpaRepository<VerifyLog, Integer> {

	List<VerifyLog> findTop500ByUserId(String user1);

	@Query("SELECT u FROM VerifyLog u WHERE u.userId = :userId and STR_TO_DATE(u.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<VerifyLog> findAllByUserIdAndFromDateAndToDate(String userId, String fromDate, String toDate);

	@Query("SELECT u FROM VerifyLog u WHERE (u.activity like :district) and (u.activity like :subDistrict) and (u.activity like :userId)")
	List<VerifyLog> findVerifyLogByActivity(String userId, String district, String subDistrict);

	@Query("SELECT u FROM VerifyLog u WHERE (u.activity like :districtLike) and (u.activity like :subDistrictLike) and (u.activity like :approveLike) and (u.activity like :rejectLike) and u.userId= :userId and u.date= :timeStamp")
	Long countByUserIdAndActivityAndDate(String userId, String districtLike, String subDistrictLike, String timeStamp,
			String approveLike, String rejectLike);

	@Query("SELECT u FROM VerifyLog u WHERE (u.activity like :districtLike) and (u.activity like :subDistrictLike) and (u.activity like :fileIdLike)")
	List<VerifyLog> findVerifyLogByActivityAndFileId(String fileIdLike, String districtLike, String subDistrictLike);

	List<VerifyLog> findByUserId(String userId);
	
	@Query("SELECT u FROM VerifyLog u WHERE (u.activity like :act) and u.date = :date")
	List<VerifyLog> findLoginTimeByDate(String act,String date);

	@Query( value ="SELECT * FROM verifylog where date IN (:Date)" ,nativeQuery = true)
	List<VerifyLog> findVerifyLogByDate(List<String> Date);

}

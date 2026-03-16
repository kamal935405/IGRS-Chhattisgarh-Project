package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.VendorVerifyLog;


@Repository
public interface VendorVerifyLogRepo extends JpaRepository<VendorVerifyLog, Long> {

	@Query("SELECT u FROM VendorVerifyLog u WHERE u.userId = :userId and u.date like :date  and (u.activity like :activity OR u.activity like :activity1)")
	List<VendorVerifyLog> getReportByUserIdAndDate(String userId, String date, String activity,
			String activity1);

	List<VendorVerifyLog> findTop500ByUserId(String userId);
	

	@Query( value= "SELECT u FROM VendorVerifyLog u WHERE u.userId = :userId and STR_TO_DATE(u.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<VendorVerifyLog> findAllByUserIdAndFromDate(String userId, String fromDate, String toDate);
	
	@Query( value= "SELECT * FROM VendorVerifyLog WHERE userId = :vendorId and "
			+ "date like %:month AND (activity  like %:Approve%  OR activity "
			+ "like %:Reject%)",nativeQuery = true)
	List<VendorVerifyLog> findBySubDistrictAndMonthAndVendorid(String vendorId, String month,String Approve,String Reject);
	
	
	
	
}

package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.verify.modals.VendorUpdateTrackLogs;

public interface VendorUpdateTrackRepository extends JpaRepository<VendorUpdateTrackLogs, Long> {
	
	List<VendorUpdateTrackLogs> findTop200ByUserId(String userId);
	
	@Query( value= "SELECT u FROM VendorUpdateTrackLogs u WHERE u.userId = :userId and STR_TO_DATE(u.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<VendorUpdateTrackLogs> findAllByUserIdAndFromDate(String userId, String fromDate, String toDate);

}

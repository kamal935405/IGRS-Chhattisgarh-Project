package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.VendorQCTrack;

/*
 *	@Author
 *	@Ankush_Kumar
 *  @Api-Note => for VendorQCTrack table connect to DataBase and DataBase Query method's
*/
@Repository
public interface VendorQCTrackRepository extends JpaRepository<VendorQCTrack, Long> {

	@Query("SELECT v FROM VendorQCTrack v WHERE v.vendorID = :vendorId and STR_TO_DATE(v.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<VendorQCTrack> vendorReportByVendorId(String vendorId, String fromDate, String toDate);

	@Query("SELECT v FROM VendorQCTrack v WHERE v.qcUserID = :qcUserID and v.vendorID= :vendorID and STR_TO_DATE(v.date,'%d-%m-%Y') BETWEEN :fromDate and :toDate")
	List<VendorQCTrack> qcUserReportByQcUserIdAndvendorID(String qcUserID, String vendorID, String fromDate,
			String toDate);
}

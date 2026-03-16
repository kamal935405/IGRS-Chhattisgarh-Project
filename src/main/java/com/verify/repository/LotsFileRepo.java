package com.verify.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.LotsFileAccessBean;
import org.springframework.data.jpa.repository.Modifying;

@Repository
public interface LotsFileRepo extends JpaRepository<LotsFileAccessBean, Long> {

	 @Transactional
	Long countByLotsNo(String lotsNo);

	boolean existsByFileId(String fileId);

	List<LotsFileAccessBean> findByLotsNo(String lotsNo);

	Long countByLotsNoAndStatus(String lotsNo, String status);

	@Query(nativeQuery = true,value="select Distinct(verifiedBy) FROM lotsfile u WHERE u.lotsNo = :lotsNo")
	List<String> findDistinctVerifiedByByLotsNo(String lotsNo);

	@Query(nativeQuery = true,value="select FileId FROM lotsfile u WHERE u.lotsNo = :lotsNo")
	List<String> findFileIdByLotsNo(String lotsNo);

	@Query(nativeQuery = true, value = "update lotsfile u SET u.status =:status and u.verifiedBy=:uId  WHERE u.fileId = :fileId and u.district=:district")
	@Modifying
	@Transactional
	void updateStatusAndVerifiedByByFileIdAndDistrict(String fileId, String status, String uId, String district);

	@Query(nativeQuery = true,value="select FileId FROM lotsfile u WHERE u.lotsNo = :lotsNo and (u.status=:status or u.status='R')")
	List<String> findFileIdByLotsNoAndStatus(String lotsNo, String status);

}
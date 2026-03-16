package com.upload.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.upload.modals.UploadUserDistrict;

@Repository
public interface UploadUserDistrictRepository extends JpaRepository<UploadUserDistrict, Integer> {

	Boolean existsByUserId(String userId);

	List<String> findAllDistrictByUserId(String userId);

	List<UploadUserDistrict> findAllUserIdBySubDistrict(String subDistrict);

	// by ankush
	List<UploadUserDistrict> findByUserId(String userId);

	List<UploadUserDistrict> findBySubDistrictOrderByUserIdAsc(String subDistrict);

	@Transactional
	@Modifying
	Integer deleteByUserId(String userId);
}

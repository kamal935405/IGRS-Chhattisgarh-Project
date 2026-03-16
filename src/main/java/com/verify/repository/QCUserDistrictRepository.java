package com.verify.repository;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.QCUserDistrict;

@Transactional
@Repository
public interface QCUserDistrictRepository extends JpaRepository<QCUserDistrict, Integer>{

	ArrayList<String> findAllDistrictByUserId(String userId);

	String findSubDistrictByUserId(String userId);

	@Query("SELECT u.userId FROM QCUserDistrict u WHERE u.subDistrict = :subDistrict")
	List<String> findUserIdBySubDistrict(String subDistrict);

	List<String> findAllSubDistrictByDistrictAndUserId(String value, String userId);

	@Modifying
	void deleteByUserId(String userId);

}

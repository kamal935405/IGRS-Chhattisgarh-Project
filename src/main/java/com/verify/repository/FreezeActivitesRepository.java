package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.verify.modals.FreezeActivites;

@Repository
public interface FreezeActivitesRepository extends JpaRepository<FreezeActivites, Integer> {

	List<FreezeActivites> findByDate(String date);

	@Query(value = "select distinct(u.date) FROM FreezeActivites u")
	List<String> findAllHistoryData();

	FreezeActivites findByDistrictAndSubDistrictAndDate(String district, String subDistrict, String date);

	@Query(value = "select sum(u.qcIgrs) FROM FreezeActivites u where u.date=:date")
	Double sumOfIGRSQC(String date);

	@Query(value = "select sum(u.rejectedFile) FROM FreezeActivites u where u.date=:date")
	Double sumOfIGRSReject(String date);

	@Query(value = "select sum(u.uploadedFile) FROM FreezeActivites u where u.date=:date")
	Double sumOfTotalUploadedFile(String date);
}

package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.verify.modals.LotsPercentageAccessBean;

@Repository
public interface LotsPercentageRepo extends JpaRepository<LotsPercentageAccessBean, Long> {

	LotsPercentageAccessBean findByDistrictAndSubDistrictAndLotsId(String district, String subDistrict, String lotsId);

	List<LotsPercentageAccessBean> findByDistrictAndSubDistrict(String district, String subDistrict);

	@Query("SELECT avg(u.percentageIgrs) FROM LotsPercentageAccessBean u where u.district=:district")
	Double findIGRSAvgByDistrict(String district);

	@Query("SELECT avg(u.percentageIgrs) FROM LotsPercentageAccessBean u where u.district=:district and u.subDistrict=:subDistrict")
	Double findIGRSAvgByDistrictAndSubDistrict(String district, String subDistrict);

	@Query("SELECT avg(u.percentageNeel) FROM LotsPercentageAccessBean u where u.district=:district")
	Double findNeelAvgByDistrict(String district);

	@Query("SELECT avg(u.percentageNeel) FROM LotsPercentageAccessBean u where u.district=:district and u.subDistrict=:subDistrict")
	Double findNeelAvgByDistrictAndSubDistrict(String district, String subDistrict);

	@Query("select u.lotsId FROM LotsPercentageAccessBean u where u.subDistrict= :subDistrict and u.percentageIgrs != :percentageIgrs")
	List<String> findLotsIdBySubDistrictAndPercentageIgrs(@Param("subDistrict") String subDistrict,@Param("percentageIgrs") String percentageIgrs);

	/*
	 * @Query("select u.lotsId FROM LotsPercentageAccessBean u where u.subDistrict= :subDistrict and u.percentageIgrs < :percentageIgrs"
	 * ) List<String> findLotsIdBySubDistrictAndPercentageIgrs(String
	 * subDistrict,String percentageIgrs);
	 */

}
package com.verify.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.verify.modals.MasterAndPercentagerAccessBean;

@Repository
@Transactional
public interface MasterAndPercentagerFileRepo extends JpaRepository<MasterAndPercentagerAccessBean, Long> {

	List<MasterAndPercentagerAccessBean> findByDistrictAndSubDistrictOrderByYearDesc(String district,
			String subDistrict);

	MasterAndPercentagerAccessBean findByDistrictAndSubDistrictAndYear(String district, String subDistrict,
			String lotsNum);

	@Query("select u FROM MasterAndPercentagerAccessBean u where u.district=:district and  u.subDistrict= :subDistrict and u.percentageIgrs != :percentageIgrs and u.year!='OTHER'  order by u.year Desc")
	List<MasterAndPercentagerAccessBean> findAllBySubDistrictAndPercentageIgrs(@Param("district") String district,
			@Param("subDistrict") String subDistrict, @Param("percentageIgrs") String percentageIgrs);

	List<MasterAndPercentagerAccessBean> findAllByDistrict(String district);

	@Query("select avg(u.percentageIgrs) from MasterAndPercentagerAccessBean u where u.district=:district")
	Double findAvgAproveOfIgrsByDitrict(String district);

	@Query("select avg(u.percentageNeel) from MasterAndPercentagerAccessBean u where u.district=:district")
	Double findAvgApproveOfNeelDitrict(String district);

	@Query("select avg(u.percentageIgrs) from MasterAndPercentagerAccessBean u where u.district=:district and u.subDistrict=:subDistrict")
	Double findAvgAproveOfIgrsBySubdistricAndtDitrict(String district, String subDistrict);

	@Query("select avg(u.percentageNeel) from MasterAndPercentagerAccessBean u where u.district=:district and  u.subDistrict=:subDistrict")
	Double findAvgAproveOfNeelBySubdistricAndtDitrict(String district, String subDistrict);

	@Query(value = "select sum(m.TotalFiles) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict", nativeQuery = true)
	Long sumOfTotalFilesSubDistrict(String district, String subDistrict);

	@Query(value = "select sum(m.TotalFiles) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict and m.year !='OTHER'", nativeQuery = true)
	Long sumOfTotalFilesSubDistrictWithoutYear(String district, String subDistrict);
	
	@Query(value = "select sum(m.pdfCount) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict", nativeQuery = true)
	Long sumOfTotalPDFSubDistrict(String district, String subDistrict);

	@Query(value = "select sum(m.ACount) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict", nativeQuery = true)
	Long sumOfTotalIGRSApproveSubDistrict(String district, String subDistrict);

	@Query(value = "select sum(m.ACount) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict and m.year !='OTHER'", nativeQuery = true)
	Long sumOfTotalIGRSApproveSubDistrictWithoutYear(String district, String subDistrict);

	@Query(value = "select sum(m.PCount) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict", nativeQuery = true)
	Long sumOfTotalIGRSPendingSubDistrict(String district, String subDistrict);

	@Query(value = "select sum(m.PCount) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict and m.year !='OTHER'", nativeQuery = true)
	Long sumOfTotalIGRSPendingSubDistrictWithoutYear(String district, String subDistrict);

	@Query(value = "select sum(m.TotalFiles) from MasterAndLotsPercentage m where m.district=:district ", nativeQuery = true)
	Long sumOfTotalFiles(String district);

	@Query(value = "select sum(m.ACount) from MasterAndLotsPercentage m where m.district=:district  ", nativeQuery = true)
	Long sumOfTotalIGRSApprove(String district);

	@Query(value = "select sum(m.PCount) from MasterAndLotsPercentage m where m.district=:district", nativeQuery = true)
	Long sumOfTotalIGRSPending(String district);

	@Query(value = "select sum(m.PCount),sum(m.ACount),sum(m.pdfCount),sum(m.TotalFiles) from MasterAndLotsPercentage m where m.district=:district and m.subDistrict=:subDistrict", nativeQuery = true)
    List<Long[]> allCountsByDistrictandSubdistrict(String district,String subDistrict);
}

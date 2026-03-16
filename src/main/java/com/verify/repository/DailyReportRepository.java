package com.verify.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.verify.modals.DailyReport;

@Repository
public interface DailyReportRepository extends JpaRepository<DailyReport, Long> {

	DailyReport findByDistrictAndSubDistrict(String district, String subDistrict);

}

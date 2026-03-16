package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.verify.modals.DataVerifyRejectTrack;

@Repository
public interface DataVerifyRejectTrackRepository extends JpaRepository<DataVerifyRejectTrack, Integer> {

	List<DataVerifyRejectTrack> findByDistrictAndSubDistrictAndFileId(String district, String subDistrict, String fileId);
}

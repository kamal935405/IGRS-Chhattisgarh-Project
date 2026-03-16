package com.upload.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.upload.modals.DataEntry;

@Repository
public interface DataEntryRepository extends JpaRepository<DataEntry, Integer> {

	List<DataEntry> findByUserId(String userId);

	List<DataEntry> findByAssignUserNot(String assignUser);

	List<DataEntry> findByAssignUser(String assignUser);

	List<DataEntry> findByAssignUserAndUserId(String assignUser, String userId);

	List<DataEntry> findByFileId(String fileId);

	List<DataEntry> findByAssignUserAndDistricts(String assignUser, String districts);

	List<DataEntry> findByAssignUserAndSubDistrict(String assignUser, String subDistricts);

	List<DataEntry> findByAssignUserAndUserIdAndSubDistrict(String assignUser, String userId, String subDistrict);

	long countByAssignUserAndSubDistrict(String assignUser, String subDistrict);

	long countByAssignUserAndSubDistrictAndUserId(String assignUser, String subDistrict, String userId);

	long countByAssignUserAndDistrictsAndSubDistrict(String assignUser, String districts, String subDistrict);

	List<DataEntry> findByFileIdAndSubDistrictAndUserId(String fileId, String subDistrict, String userId);

	@Transactional
	@Modifying
	@Query("UPDATE DataEntry d SET d.assignUser=:assignUser, d.uploadDate=:uploadDate, d.deleteDate=:deleteDate where d.assignUser=:assignUser1 and d.districts=:districts and d.subDistrict=:subDistrict and LIMIT=:limit")
	void update(String assignUser, String uploadDate, String deleteDate, String assignUser1, String districts,
			String subDistrict, Integer limit);

	List<DataEntry> findByFileIdAndDistrictsAndSubDistrict(String fileId, String districts, String subDistrict);

	@Query(value = "select location from DataEntry", nativeQuery = true)
	List<String> findLocationOnlyByFileId(String fileId);

	@Transactional
	@Modifying
	@Query("UPDATE DataEntry d SET d.assignUser=:assignUser where d.assignUser=:assignUser1")
	void updateAssignUserByAssignUser(String assignUser, String assignUser1);

	List<DataEntry> findTop20BySubDistrictAndFileIdLike(String subDistrict, String string);
	
	List<DataEntry> findByDistrictsAndSubDistrict(String District, String SubDistrict);

}

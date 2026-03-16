package com.upload.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.upload.modals.UploadUsers;

@Repository
public interface UploadUserRepository extends JpaRepository<UploadUsers, Integer> {

	Boolean existsByUserId(String userId);

	UploadUsers findByUserIdAndPassword(String userId, String password);

	UploadUsers findByUserId(String userId);

	@Query(value = "select * from UploadUsers  where district like :district", nativeQuery = true)
	List<UploadUsers> findByDistrictLike(String district);

	@Transactional
	@Modifying
	Integer deleteByUserId(String userId);

	@Transactional
	@Modifying
	@Query("UPDATE UploadUsers u SET u.disable=:disable where u.userId=:userId")
	void updateDisableByUserid(boolean disable, String userId);
}

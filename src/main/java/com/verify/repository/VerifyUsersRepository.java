package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.verify.modals.VerifyUsers;

@Transactional
@Repository
public interface VerifyUsersRepository extends JpaRepository<VerifyUsers, Integer>{

	Boolean existsByUserId(String userId);

	 @Modifying
	void deleteByUserId(String userId);

	 @Modifying
	@Query("update VerifyUsers v set v.disable = :disable where v.userId = :userId")
	void disableUserId(String userId, boolean disable);

	boolean findIncorrectDataByUserId(String userId);

	VerifyUsers findBySno(int sno);

	VerifyUsers findByUserId(String userId);

	VerifyUsers findByUserIdAndPassword(String userId, String password);

	 @Modifying
	@Query("update VerifyUsers v set v.incorrectData = :incorrectData where v.userId = :userId")
	void updateIncorrectDataPermission(boolean incorrectData, String userId);

	List<String> findUserIdBySubDistrict(String subDistrict);
	 
	@Query( value ="SELECT userId FROM verifyusers  WHERE SubDistrict like %:subDistrict% ", nativeQuery = true)
	List<String> findByDistrictContaining(String subDistrict);
	
	 @Query(value="Select UserId from VerifyUsers  where isvendor=true and vendorid='root' and subDistrict like %:subDistrict%  and district like %:district% ",nativeQuery = true)
	List<String> findByDistrictContaining(String subDistrict,String district);

	 @Query( value ="SELECT userId FROM verifyusers  WHERE SubDistrict like %:subDistrict%  and isvendor=true and vendorid='root' ", nativeQuery = true)
		List<String> findVendorId(String subDistrict);
	 
	 List<VerifyUsers> findByVendorId(String vendorId);

	 @Query( value ="SELECT * FROM verifyusers WHERE SubDistrict like %:subDistrict% ",nativeQuery = true)
	 List<VerifyUsers> findBySubDistrictContaining(String subDistrict);

	 @Query( value ="SELECT distinct(userid) from verifyusers",nativeQuery = true)
	List<String> findVerifyUsers();

	 
	 @Query( value ="SELECT Activity FROM verifylog where (Activity like '%Approve by%' or Activity like '%Rejected by%') and date like %:date%  and UserId IN (:allverifyUserid)" ,nativeQuery = true)
	List<String> findByUserIdsAndMonth( String date,List<String> allverifyUserid);
	 
}

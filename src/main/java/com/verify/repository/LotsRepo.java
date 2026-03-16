package com.verify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.verify.modals.LotsAccessBean;

@Repository
public interface LotsRepo extends JpaRepository<LotsAccessBean, Long> {

	List<LotsAccessBean> findLotsNoByDistrictAndSubDistrict(String district, String subDistrict);

	

}
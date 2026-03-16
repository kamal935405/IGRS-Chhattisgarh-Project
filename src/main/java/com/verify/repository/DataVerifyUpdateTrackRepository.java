package com.verify.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.verify.modals.DataVerifyUpdateTrack;

@Repository
public interface DataVerifyUpdateTrackRepository extends JpaRepository<DataVerifyUpdateTrack, Integer>{

}

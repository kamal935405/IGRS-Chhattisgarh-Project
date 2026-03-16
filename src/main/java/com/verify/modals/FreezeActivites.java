package com.verify.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ak.utils.Utils;

/*
 *	@Author @Ankush_Kumar
 */

@Entity
public class FreezeActivites {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "sno")
	private int sno;

	
	@Column(name = "qcIgrs")
	private String qcIgrs;
	
	
	@Column(name = "qcNeel")
	private String qcNeel;
	
	
	@Column(name = "district")
	private String district;

	@Column(name = "subDistrict")
	private String subDistrict;

	@Column(name = "uploadedFile")
	private String uploadedFile;

	@Column(name = "approveFile")
	private String approveFile;

	@Column(name = "pendingFile")
	private String pendingFile;

	@Column(name = "rejectedFile")
	private String rejectedFile;

	@Column(name = "totalPages")
	private String totalPages;

	@Column(name = "date")
	private String date;

	public FreezeActivites() {
		this.date = Utils.getDate();
	}

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
	}

	public String getDistrict() {
		return district;
	}

	public void setDistrict(String district) {
		this.district = district;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getSubDistrict() {
		return subDistrict;
	}

	public void setSubDistrict(String subDistrict) {
		this.subDistrict = subDistrict;
	}

	public String getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(String uploadedFile) {
		this.uploadedFile = uploadedFile;
	}

	public String getApproveFile() {
		return approveFile;
	}

	public void setApproveFile(String approveFile) {
		this.approveFile = approveFile;
	}

	public String getPendingFile() {
		return pendingFile;
	}

	public void setPendingFile(String pendingFile) {
		this.pendingFile = pendingFile;
	}

	public String getRejectedFile() {
		return rejectedFile;
	}

	public void setRejectedFile(String rejectedFile) {
		this.rejectedFile = rejectedFile;
	}

	public String getTotalPages() {
		return totalPages;
	}

	public void setTotalPages(String totalPages) {
		this.totalPages = totalPages;
	}

	public String getQcIgrs() {
		return qcIgrs;
	}

	public void setQcIgrs(String qcIgrs) {
		this.qcIgrs = qcIgrs;
	}

	public String getQcNeel() {
		return qcNeel;
	}

	public void setQcNeel(String qcNeel) {
		this.qcNeel = qcNeel;
	}



	
}

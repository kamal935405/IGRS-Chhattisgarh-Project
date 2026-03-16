package com.ak.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.springframework.beans.factory.annotation.Autowired;

/*
 *	@Author
 *	Preeti Rani 28/11/2022
*/

@Entity
@Table(name = "rejectFiles")
public class RejectFiles {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "FileId")
	private String fileId;

	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;

	@Column(name = "VerifiedBy")
	private String verifiedBy;

	@Column(name = "Comments")
	private String comments;

	@Column(name = "Reasons")
	private String reasons;

	@Column(name = "VerifiedDate")
	private String verifiedDate;

	public RejectFiles() {
		this.comments = "-";
		this.verifiedDate = "-";
		this.reasons = "-";
		this.verifiedBy = "-";
	}

	public RejectFiles(String fileId) {
		this();
		this.fileId=fileId;
	}

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getDistrict() {
		return district;
	}

	public void setDistrict(String district) {
		this.district = district;
	}

	public String getSubDistrict() {
		return subDistrict;
	}

	public void setSubDistrict(String subDistrict) {
		this.subDistrict = subDistrict;
	}

	public String getVerifiedBy() {
		return verifiedBy;
	}

	public void setVerifiedBy(String verifiedBy) {
		this.verifiedBy = verifiedBy;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getReasons() {
		return reasons;
	}

	public void setReasons(String reasons) {
		this.reasons = reasons;
	}

	public String getVerifiedDate() {
		return verifiedDate;
	}

	public void setVerifiedDate(String verifiedDate) {
		this.verifiedDate = verifiedDate;
	}

}
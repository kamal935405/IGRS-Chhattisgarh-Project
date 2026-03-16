package com.verify.modals;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/*
 *	@Author
 *	Preeti Rani
*/

@Entity
@Table(name = "lotsFile")
public class LotsFileAccessBean implements Serializable {

	private static final long serialVersionUID = -3727071889094233894L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LotsFileId")
	private long lotsFileId;

	@Column(name = "LotsNo")
	private String lotsNo;

	@Column(name = "FileId")
	private String fileId;

	@Column(name = "VerifiedBy")
	private String verifiedBy;

	@Column(name = "Status")
	private String status;

	@Column(name = "Year")
	private String year;

	public long getLotsFileId() {
		return lotsFileId;
	}

	public void setLotsFileId(long lotsFileId) {
		this.lotsFileId = lotsFileId;
	}

	public String getLotsNo() {
		return lotsNo;
	}

	public void setLotsNo(String lotsNo) {
		this.lotsNo = lotsNo;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getVerifiedBy() {
		return verifiedBy;
	}

	public void setVerifiedBy(String verifiedBy) {
		this.verifiedBy = verifiedBy;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

}
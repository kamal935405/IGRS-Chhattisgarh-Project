package com.verify.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/*
 *	@Author
 *	Ankush kumar
 *  api-note => use for track  Vendor QC and QC User.
*/
@Entity
@Table(name = "VendorQCTrack")
public class VendorQCTrack {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "sno")
	private long sno;
	@Column(name = "vendorid")
	private String vendorID;
	@Column(name = "qcUserID")
	private String qcUserID;
	@Column(name = "fileid")
	private String fileId;
	@Column(name = "district")
	private String district;
	@Column(name = "subdistrict")
	private String subDistrict;
	@Column(name = "date")
	private String date;

	@Column(name = "status")
	private String status;

	public long getSno() {
		return sno;
	}

	public void setSno(long sno) {
		this.sno = sno;
	}

	public String getVendorID() {
		return vendorID;
	}

	public void setVendorID(String vendorID) {
		this.vendorID = vendorID;
	}

	public String getQcUserID() {
		return qcUserID;
	}

	public void setQcUserID(String qcUserID) {
		this.qcUserID = qcUserID;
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

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}

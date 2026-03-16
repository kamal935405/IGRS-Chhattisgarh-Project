package com.ak.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "MahasamundLotsFile")
public class MahasamundLotsFile implements CommonModelLotsFile{
	
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LotNo")
	private int lotno;
	
	
	@Column(name = "LotsFileId")
	private String lotsFileId;
	
	@Column(name="District")
	private String district;
	
	@Column(name = "SubDistrict")
	private String subDistrict;
	
	@Column(name = "ToYear")
	private String toYear;
	
	@Column(name = "FromYear")
	private String fromYear;
	
	@Column(name = "FileId")
	private String fileId;
	
	@Column(name = "Status")
	private String status;
	
	@Column(name = "VerifiedBy")
	private String verifiedBy;
	
	@Column(name = "Field1")
	private String field1;
	
	@Column(name = "Field2")
	private String field2;
	

	@Column(name = "Field3")
	private String fileld3;
	
	
	public int getLotno() {
		return lotno;
	}

	public void setLotno(int lotno) {
		this.lotno = lotno;
	}

	public String getLotsFileId() {
		return lotsFileId;
	}

	public void setLotsFileId(String lotsFileId) {
		this.lotsFileId = lotsFileId;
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

	public String getToYear() {
		return toYear;
	}

	public void setToYear(String toYear) {
		this.toYear = toYear;
	}

	public String getFromYear() {
		return fromYear;
	}

	public void setFromYear(String fromYear) {
		this.fromYear = fromYear;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getVerifiedBy() {
		return verifiedBy;
	}

	public void setVerifiedBy(String verifiedBy) {
		this.verifiedBy = verifiedBy;
	}

	public String getField1() {
		return field1;
	}

	public void setField1(String field1) {
		this.field1 = field1;
	}

	public String getField2() {
		return field2;
	}

	public void setField2(String field2) {
		this.field2 = field2;
	}

	public String getFileld3() {
		return fileld3;
	}

	public void setFileld3(String fileld3) {
		this.fileld3 = fileld3;
	}
	

}

package com.verify.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="VolumeSequenceData")
public class VolumeSequenceData {
	
	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(name="Sno")
	private int sno;
	
	@Column(name="District")
	private String district;
	
	@Column(name="SubDistrict")
	private String subDistrict;
	
	@Column(name="FromYear")
	private String fromYear;
	
	@Column(name="ToYear")
	private String toYear;
	
	@Column(name="FromVolume")
	private String fromVolume;
	
	@Column(name="ToVolume")
	private String toVolume;
	
	@Column(name="FromDoc")
	private String fromDoc;
	
	@Column(name="ToDoc")
	private String toDoc;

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

	public String getSubDistrict() {
		return subDistrict;
	}

	public void setSubDistrict(String subDistrict) {
		this.subDistrict = subDistrict;
	}

	public String getFromYear() {
		return fromYear;
	}

	public void setFromYear(String fromYear) {
		this.fromYear = fromYear;
	}

	public String getToYear() {
		return toYear;
	}

	public void setToYear(String toYear) {
		this.toYear = toYear;
	}

	public String getFromVolume() {
		return fromVolume;
	}

	public void setFromVolume(String fromVolume) {
		this.fromVolume = fromVolume;
	}

	public String getToVolume() {
		return toVolume;
	}

	public void setToVolume(String toVolume) {
		this.toVolume = toVolume;
	}

	public String getFromDoc() {
		return fromDoc;
	}

	public void setFromDoc(String fromDoc) {
		this.fromDoc = fromDoc;
	}

	public String getToDoc() {
		return toDoc;
	}

	public void setToDoc(String toDoc) {
		this.toDoc = toDoc;
	}

	
	
	
}

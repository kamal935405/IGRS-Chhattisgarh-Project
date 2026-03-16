package com.ak.modals;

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
	private String FromYear;
	
	@Column(name="ToYear")
	private String ToYear;
	
	@Column(name="FromVolume")
	private String FromVolume;
	
	@Column(name="ToVolume")
	private String ToVolume;
	
	@Column(name="FromDoc")
	private String FromDoc;
	
	@Column(name="ToDoc")
	private String ToDoc;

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

	public String getToYear() {
		return ToYear;
	}

	public void setToYear(String toYear) {
		ToYear = toYear;
	}

	public String getFromVolume() {
		return FromVolume;
	}

	public void setFromVolume(String fromVolume) {
		FromVolume = fromVolume;
	}

	public String getToVolume() {
		return ToVolume;
	}

	public void setToVolume(String toVolume) {
		ToVolume = toVolume;
	}

	public String getFromDoc() {
		return FromDoc;
	}

	public void setFromDoc(String fromDoc) {
		FromDoc = fromDoc;
	}

	public String getToDoc() {
		return ToDoc;
	}

	public String getFromYear() {
		return FromYear;
	}

	public void setFromYear(String fromYear) {
		FromYear = fromYear;
	}

	public void setToDoc(String toDoc) {
		ToDoc = toDoc;
	}

	
	
	
}

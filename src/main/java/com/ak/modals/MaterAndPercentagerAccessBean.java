package com.ak.modals;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
/*
 * @author Mitesh Sharma
 * 
 * */

@Entity
@Table(name = "MaterAndLotsPercentage")
public class MaterAndPercentagerAccessBean implements Serializable {
	
	private static final long serialVersionUID = 9201746879997571888L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MasterAndPercentageId")
	private long lotsPercentageId;

	@Column(name = "Year")
	private String year;

	@Column(name = "PercentageIgrs")
	private String percentageIgrs;

	@Column(name = "PercentageNeel")
	private String percentageNeel;
	
	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;
	

	@Column(name = "ACount")
	private String ACount;
		

	@Column(name = "NPCount")
	private String NPCount;
	

	@Column(name = "RCount")
	private String RCount;
	
	

	@Column(name = "TotalVolume")
	private String TotalVolume;
	
	// Counting without pdf
	@Column(name = "TotalFiles")
	private String TotalFiles;
	

	@Column(name = "NRCount")
	private String NRCount;
	
	

	@Column(name = "PCount")
	private String PCount;
	
	// Counting with pdf and csv both
	@Column(name = "pdfCount")
	private String pdfCount;
	
	
	@Column(name = "percentageIgrsReject")
	private String percentageIgrsReject;
	
	@Column(name = "percentageNeelReject")
	private String percentageNeelReject;
	

	public long getLotsPercentageId() {
		return lotsPercentageId;
	}

	public void setLotsPercentageId(long lotsPercentageId) {
		this.lotsPercentageId = lotsPercentageId;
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

	public String getPercentageIgrs() {
		return percentageIgrs;
	}

	public void setPercentageIgrs(String percentageIgrs) {
		this.percentageIgrs = percentageIgrs;
	}

	public String getPercentageNeel() {
		return percentageNeel;
	}

	public void setPercentageNeel(String percentageNeel) {
		this.percentageNeel = percentageNeel;
	}

	public String getACount() {
		return ACount;
	}

	public void setACount(String aCount) {
		ACount = aCount;
	}

	public String getNPCount() {
		return NPCount;
	}

	public void setNPCount(String nPCount) {
		NPCount = nPCount;
	}

	public String getTotalVolume() {
		return TotalVolume;
	}

	public void setTotalVolume(String totalVolume) {
		TotalVolume = totalVolume;
	}

	public String getTotalFiles() {
		return TotalFiles;
	}

	public void setTotalFiles(String totalFiles) {
		TotalFiles = totalFiles;
	}

	public String getNRCount() {
		return NRCount;
	}

	public void setNRCount(String nRCount) {
		NRCount = nRCount;
	}

	public String getPCount() {
		return PCount;
	}

	public void setPCount(String pCount) {
		PCount = pCount;
	}

	public String getPdfCount() {
		return pdfCount;
	}

	public void setPdfCount(String pdfCount) {
		this.pdfCount = pdfCount;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
	}

	public String getRCount() {
		return RCount;
	}

	public void setRCount(String rCount) {
		RCount = rCount;
	}

	public String getPercentageIgrsReject() {
		return percentageIgrsReject;
	}

	public void setPercentageIgrsReject(String percentageIgrsReject) {
		this.percentageIgrsReject = percentageIgrsReject;
	}

	public String getPercentageNeelReject() {
		return percentageNeelReject;
	}

	public void setPercentageNeelReject(String percentageNeelReject) {
		this.percentageNeelReject = percentageNeelReject;
	}


	
	
	
	
	
	
	
	
}
package com.ak.modals;

import java.math.BigDecimal;
import java.math.BigInteger;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "MasterDataTable")
public class MasterDataTable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private BigInteger Sno;

	@Column(name = "ACount")
	private BigInteger aCount;

	@Column(name = "NPCount")
	private BigInteger nPCount;

	@Column(name = "NRCount")
	private BigInteger nRCount;

	@Column(name = "PCount")
	private BigInteger pCount;

	@Column(name = "RCount")
	private BigInteger rCount;

	@Column(name = "totalPages")
	private BigDecimal totalPages;

	@Column(name = "pdfCount")
	private BigInteger pdfCount;

	@Column(name = "district")
	private String district;

	@Column(name = "subDistrict")
	private String subDistrict;

	public BigInteger getSno() {
		return Sno;
	}

	public void setSno(BigInteger sno) {
		Sno = sno;
	}

	public BigInteger getaCount() {
		return aCount;
	}

	public void setaCount(BigInteger aCount) {
		this.aCount = aCount;
	}

	public BigInteger getnPCount() {
		return nPCount;
	}

	public void setnPCount(BigInteger nPCount) {
		this.nPCount = nPCount;
	}

	public BigInteger getnRCount() {
		return nRCount;
	}

	public void setnRCount(BigInteger nRCount) {
		this.nRCount = nRCount;
	}

	public BigInteger getpCount() {
		return pCount;
	}

	public void setpCount(BigInteger pCount) {
		this.pCount = pCount;
	}

	public BigInteger getrCount() {
		return rCount;
	}

	public void setrCount(BigInteger rCount) {
		this.rCount = rCount;
	}

	public BigDecimal getTotalPages() {
		return totalPages;
	}

	public void setTotalPages(BigDecimal totalPages) {
		this.totalPages = totalPages;
	}

	public BigInteger getPdfCount() {
		return pdfCount;
	}

	public void setPdfCount(BigInteger pdfCount) {
		this.pdfCount = pdfCount;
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

}

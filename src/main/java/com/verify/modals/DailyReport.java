package com.verify.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "DailyReport")
public class DailyReport {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long sno;

	@Column(name = "district")
	private String district;

	@Column(name = "subDistrict")
	private String subDistrict;

	@Column(name = "totalScanning")
	private Long totalScanning;

	public DailyReport() {
	}

	public DailyReport(String district, String subDistrict, Long totalScanning) {
		this.district = district;
		this.subDistrict = subDistrict;
		this.totalScanning = totalScanning;
	}

	public Long getSno() {
		return sno;
	}

	public void setSno(Long sno) {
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

	public Long getTotalScanning() {
		return totalScanning;
	}

	public void setTotalScanning(Long totalScanning) {
		this.totalScanning = totalScanning;
	}

}

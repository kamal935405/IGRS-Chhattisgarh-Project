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
@Table(name = "lotspercentage")
public class LotsPercentageAccessBean implements Serializable {
	
	private static final long serialVersionUID = 9201746879997571888L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LotsPercentageId")
	private long lotsPercentageId;

	@Column(name = "LotsId")
	private String lotsId;

	@Column(name = "PercentageIgrs")
	private String percentageIgrs;

	@Column(name = "PercentageNeel")
	private String percentageNeel;
	
	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;

	public String getLotsId() {
		return lotsId;
	}

	public void setLotsId(String lotsId) {
		this.lotsId = lotsId;
	}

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

}
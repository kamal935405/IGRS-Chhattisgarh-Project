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
@Table(name = "lots")
public class LotsAccessBean implements Serializable {

	private static final long serialVersionUID = -4272026957751726398L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LotsId")
	private Long lotsId;

	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;

	@Column(name = "LotsNo")
	private String lotsNo;

	/*
	 * @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy =
	 * "lotsAccessBean")
	 * 
	 * @Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE) private
	 * Set<LotsFileAccessBean> lotsFileAccessBean = new HashSet<>();
	 */

	public Long getLotsId() {
		return lotsId;
	}

	public void setLotsId(Long lotsId) {
		this.lotsId = lotsId;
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

	public String getLotsNo() {
		return lotsNo;
	}

	public void setLotsNo(String lotsNo) {
		this.lotsNo = lotsNo;
	}
	/*
	 * public Set<LotsFileAccessBean> getLotsFileAccessBean() { return
	 * lotsFileAccessBean; }
	 * 
	 * public void setLotsFileAccessBean(Set<LotsFileAccessBean> lotsFileAccessBean)
	 * { this.lotsFileAccessBean = lotsFileAccessBean; }
	 */

}
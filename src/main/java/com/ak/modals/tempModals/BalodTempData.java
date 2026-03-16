package com.ak.modals.tempModals;

import java.io.Serializable;

import javax.crypto.SecretKey;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.ak.utils.Utils;

/**
 * @author @Ankush
 * @since 07-10-2022
 */

@Entity
@Table(name = "BalodTempData")
public class BalodTempData implements CommonModalTempData, Serializable {
	private static final long serialVersionUID = -3988475248118944699L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "FileId")
	private String fileId;

	@Column(name = "SubDistrict")
	private String subDistrict;

	@Column(name = "TempData")
	private String tempData;

	@Column(name = "secret")
	private SecretKey secret;

	@Column(name = "CreationDate", unique = true)
	private String creationDate = Utils.getDate();

	public String getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(String creationDate) {
		this.creationDate = creationDate;
	}

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getSubDistrict() {
		return subDistrict;
	}

	public void setSubDistrict(String subDistrict) {
		this.subDistrict = subDistrict;
	}

	public String getTempData() {
		return tempData;
	}

	public void setTempData(String tempData) {
		this.tempData = tempData;
	}

	public SecretKey getSecret() {
		return secret;
	}

	public void setSecret(SecretKey secret) {
		this.secret = secret;
	}

}

package com.verify.modals;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.ak.utils.Utils;

/*
 *	@Author
 *	Ankush kumar
 *  api-note => use for track update by QC user
*/

@Entity
@Table(name = "UpdateTrackLogs")
public class UpdateTrackLogs implements Serializable{

	
	private static final long serialVersionUID = -4369871466001906583L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private Long sno;

	@Column(name = "FileId")
	private String fileId;
	
	@Column(name = "UserId")
	private String userId;

	@Column(name = "Activity", columnDefinition = "LONGTEXT", length = 4096)
	private String activity;
	
	@Column(name = "Date")
	private String date;
	
	@Column(name = "Time")
	private String time;

	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;
	
	@Column(name = "MACId")
	private String macId;

	@Column(name = "DeviceName")
	private String deviceName;

	public UpdateTrackLogs() {
		this.date = Utils.getDate();
		this.time = Utils.getTime();
		setMacId(Utils.getClientMACAddress(Utils.getMacAddress1()));
		setDeviceName(Utils.getDeviceName1());
	}

	public Long getSno() {
		return sno;
	}

	public void setSno(Long sno) {
		this.sno = sno;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getActivity() {
		return activity;
	}

	public void setActivity(String activity) {
		this.activity = activity;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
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

	public String getMacId() {
		return macId;
	}

	public void setMacId(String macId) {
		this.macId = macId;
	}

	public String getDeviceName() {
		return deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}
}
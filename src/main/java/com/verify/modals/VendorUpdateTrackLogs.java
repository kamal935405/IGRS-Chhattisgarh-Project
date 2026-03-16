package com.verify.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.ak.utils.Utils;



/*
 *	@Author @Ankush kumar
 *  @apiNote => use for track update by Vendor User
*/

@Entity
@Table(name = "VendorUpdateTrackLogs")
public class VendorUpdateTrackLogs {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "sno")
	private Long sno;

	@Column(name = "fileid")
	private String fileId;
	@Column(name = "userid")
	private String userId;

	@Column(name = "activity", columnDefinition = "TEXT")
	private String activity;
	@Column(name = "date")
	private String date;
	@Column(name = "time")
	private String time;

	@Column(name = "district")
	private String district;

	@Column(name = "subdistrict")
	private String subDistrict;
	@Column(name = "macid")
	private String macId;

	@Column(name = "devicename")
	private String deviceName;

	public VendorUpdateTrackLogs() {
		this.date = Utils.getDate();
		this.time = Utils.getTime();
		setMacId(Utils.getMacAddress());
		setDeviceName(Utils.getDeviceName() + " : android");
	}

	public VendorUpdateTrackLogs(UpdateTrackLogs trackLogs) {
		this();
		this.fileId = trackLogs.getFileId();
		this.userId = trackLogs.getUserId();
		this.activity = trackLogs.getActivity();
		this.district = trackLogs.getDistrict();
		this.subDistrict = trackLogs.getSubDistrict();
		this.userId = trackLogs.getUserId();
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

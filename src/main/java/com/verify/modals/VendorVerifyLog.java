package com.verify.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import com.ak.utils.Utils;


/*
 *	@Author @Ankush
 * @ApiNote contain Vendor update Logs
*/

@Entity
@Table(name = "VendorVerifyLog")
public class VendorVerifyLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "sno")
	private long sno;

	@Column(name = "userid")
	private String userId;

	@Column(name = "fileid")
	private String fileId = "NA";

	@Column(name = "activity")
	private String activity;

	@Column(name = "date")
	private String date;

	@Column(name = "time")
	private String time;

	@Column(name = "macid")
	private String macId;

	@Column(name = "devicename")
	private String deviceName;

	
	
	public VendorVerifyLog() {
		super();
		// TODO Auto-generated constructor stub
	}

	public VendorVerifyLog(String userId, String fileId, String activity, HttpServletRequest request) {
		this(userId, activity, request);
		this.fileId = fileId;
	}

	public VendorVerifyLog(String userId, String activity, HttpServletRequest request) {
		setUserId(userId);
		setActivity(activity);
		setDate(Utils.getDate());
		setTime(Utils.getTime());
		setMacId(Utils.getMacAddress());
		String header = request.getHeader("User-Agent");
		System.out.println(header);
		if (header.contains("Android"))
			setDeviceName(Utils.getDeviceName() + ": android");
		else
			setDeviceName(Utils.getDeviceName() + ": angular");

	}

	public long getSno() {
		return sno;
	}

	public void setSno(long sno) {
		this.sno = sno;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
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

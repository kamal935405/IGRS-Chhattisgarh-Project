package com.upload.modals;

import java.io.Serializable;
import java.net.UnknownHostException;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import com.ak.utils.Utils;

/*For Upload Data Form Module - 22-11-2021*/

@Entity
@Table(name = "UploadLog")
public class UploadLog implements Serializable{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "UserId")
	private String userId;

	@Column(name = "Activity")
	private String activity;

	@Column(name = "Date")
	private String date;

	@Column(name = "Time")
	private String time;

	@Column(name = "MACId")
	private String macId;

	@Column(name = "DeviceName")
	private String deviceName;
	
	@Column(name = "fileId")
	private String fileId;
	
	@Column(name = "assignUser")
	private String  assignUser;
	
	

	public UploadLog() {

	}

	public UploadLog(String userId, String activity,String assignUser, String fileid, HttpServletRequest request) {
		setUserId(userId);
		setActivity(activity);
		setDate(Utils.getDate());
		setTime(Utils.getTime());
		setFileId(fileid);
		setAssignUser(assignUser);
		
		HttpSession session = request.getSession(false);
		String ip = (String) session.getAttribute("ip");
		if (!"0:0:0:0:0:0:0:1".equals(ip)) {
			setMacId(Utils.getClientMACAddress(ip));
			try {
				setDeviceName(Utils.getClientDeviceName(ip));
			} catch (UnknownHostException e) {
				e.printStackTrace();
			}
		} else {
			setMacId(Utils.getMacAddress());
			setDeviceName(Utils.getDeviceName());
		}
	}

	// update by ankush >> 02-12-2021
	public UploadLog(String activity, String fileId, String assignUser, String userId) {
		setFileId(fileId);
		setActivity(activity);
		setDate(Utils.getDate());
		setTime(Utils.getTime());
		setAssignUser(assignUser);
		setUserId(userId);
		// HttpSession session = request.getSession(false);
		// String ip = (String) session.getAttribute("ip");

		setMacId(Utils.getClientMACAddress(Utils.getMacAddress1()));
		setDeviceName(Utils.getDeviceName1());

	}

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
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

	public void setMacId(String macId) {
		this.macId = macId;
	}

	public String getMacId() {
		return macId;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDeviceName() {
		return deviceName;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getAssignUser() {
		return assignUser;
	}

	public void setAssignUser(String assignUser) {
		this.assignUser = assignUser;
	}
	
}
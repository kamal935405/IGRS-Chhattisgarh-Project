package com.verify.modals;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import com.ak.utils.Utils;

/*
 *	@Author
 *	Preeti Rani
*/

@Entity
@Table(name = "VerifyLog")
public class VerifyLog implements Serializable{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "UserId")
	private String userId;
	
	@Column(name = "fileId")
	private String fileId;

	@Column(name = "Activity", length = 20000)
	private String activity;

	@Column(name = "Date")
	private String date;

	@Column(name = "Time")
	private String time;

	@Column(name = "MACId")
	private String macId;

	@Column(name = "DeviceName")
	private String deviceName;
	
	

	public VerifyLog() {

	}

	
	
	public  VerifyLog(String userId, String activity, HttpServletRequest request) {
		setUserId(userId);
		setActivity(activity);
		setDate(Utils.getDate());
		setTime(Utils.getTime());
		//HttpSession session = request.getSession(false);
		//String ip = (String) session.getAttribute("ip");
		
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
	
}
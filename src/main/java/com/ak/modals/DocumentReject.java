package com.ak.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "documentreject")
public class DocumentReject {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "UserId")
	private String userId;

	@Column(name = "FileNo")
	private String fileNum;

	@Column(name = "LeftPage")
	private String leftPage;

	@Column(name = "RightPage")
	private String rightPage;

	@Column(name = "Comments")
	private String comments;

	@Column(name = "District")
	private String district;

	//SubDistrict
	@Column(name = "Type")
	private String type;
	
	@Column(name = "Reasons")
	private String reasons;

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

	public String getFileNum() {
		return fileNum;
	}

	public void setFileNum(String fileNum) {
		this.fileNum = fileNum;
	}

	public String getLeftPage() {
		return leftPage;
	}

	public void setLeftPage(String leftPage) {
		this.leftPage = leftPage;
	}

	public String getRightPage() {
		return rightPage;
	}

	public void setRightPage(String rightPage) {
		this.rightPage = rightPage;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDistrict() {
		return district;
	}

	public void setDistrict(String district) {
		this.district = district;
	}

	public String getReasons() {
		return reasons;
	}

	public void setReasons(String reasons) {
		this.reasons = reasons;
	}
	
	

}

package com.ak.modals.tempModals;

import javax.crypto.SecretKey;

public interface CommonModalTempData {

	public int getSno();

	public void setSno(int sno);

	public String getFileId();

	public void setFileId(String fileId);

	public String getSubDistrict();

	public void setSubDistrict(String subDistrict);

	public String getTempData();

	public void setTempData(String tempData);

	public SecretKey getSecret();

	public void setSecret(SecretKey secret);

	public String getCreationDate();

	public void setCreationDate(String creationDate);
}

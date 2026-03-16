package com.ak.modals;

/**
 * 
 * @author @Ankush
 * @since 03-02-2023
 *
 */

public class VolumeDetails {

	String volumeNo;
	int totalFiles;
	int ACount;
	int PCount;
	int Page;
	int RCount;
	int NRCount;
	int NPCount;

	public VolumeDetails(String volumeNo) {
		this.volumeNo = volumeNo;
	}

	public String getVolumeNo() {
		return volumeNo;
	}

	public void setVolumeNo(String volumeNo) {
		this.volumeNo = volumeNo;
	}

	public int getTotalFiles() {
		return totalFiles;
	}

	public void setTotalFiles(int totalFiles) {
		this.totalFiles = totalFiles;
	}

	public int getACount() {
		return ACount;
	}

	public void setACount(int aCount) {
		ACount = aCount;
	}

	public int getPCount() {
		return PCount;
	}

	public void setPCount(int pCount) {
		PCount = pCount;
	}

	public int getRCount() {
		return RCount;
	}

	public void setRCount(int rCount) {
		RCount = rCount;
	}

	public int getNRCount() {
		return NRCount;
	}

	public void setNRCount(int nRCount) {
		NRCount = nRCount;
	}

	public int getNPCount() {
		return NPCount;
	}

	public void setNPCount(int nPCount) {
		NPCount = nPCount;
	}

	public int getPage() {
		return Page;
	}

	public void setPage(int page) {
		Page = page;
	}

	public Integer getVolumeAsInteger() {
		String replaceAll = this.volumeNo.replaceAll("[A-Za-z]", "").trim();

		try {
			return Integer.parseInt(replaceAll);
		} catch (NumberFormatException ex) {
			ex.printStackTrace();
			return null;
		}
	}

}

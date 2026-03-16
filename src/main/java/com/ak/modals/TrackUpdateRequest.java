package com.ak.modals;

import org.springframework.stereotype.Component;

@Component
public class TrackUpdateRequest {

	public Integer getNewParty1Count() {
		return newParty1Count;
	}

	public void setNewParty1Count(Integer newParty1Count) {
		this.newParty1Count = newParty1Count;
	}

	public Integer getNewParty2Count() {
		return newParty2Count;
	}

	public void setNewParty2Count(Integer newParty2Count) {
		this.newParty2Count = newParty2Count;
	}

	String[] trackColumnsValue;

	String[] columnName;

	String[] columnId;

	Integer newParty1Count;
	Integer newParty2Count;

	public String[] getTrackColumnsValue() {
		return trackColumnsValue;
	}

	public void setTrackColumnsValue(String[] trackColumnsValue) {
		this.trackColumnsValue = trackColumnsValue;
	}

	public String[] getColumnName() {
		return columnName;
	}

	public void setColumnName(String[] columnName) {
		this.columnName = columnName;
	}

	public String[] getColumnId() {
		return columnId;
	}

	public void setColumnId(String[] columnId) {
		this.columnId = columnId;
	}
}

package com.ak.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/*
 *	@Author
 *	Preeti Rani
*/

@Entity
@Table(name = "register")
public class Register {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "VolumeNumber")
	private String volumeNumber;

	@Column(name = "NoOfDocuments")
	private String noOfDocuments;

	@Column(name = "DocumentNumber")
	private String documentNumber;

	@Column(name = "TotalPages")
	private String totalPages;

	@Column(name = "PageSize")
	private String pageSize;

	@Column(name = "CollectedFrom")
	private String collectedFrom;

	@Column(name = "OfficialsNameCollector")
	private String officialsNameCollector;

	@Column(name = "DesignationCollector")
	private String designationCollector;

	@Column(name = "SignatureCollector")
	private String signatureCollector;

	@Column(name = "CollectionDate")
	private String collectionDate;

	@Column(name = "ReturnedTo")
	private String returnedTo;

	@Column(name = "OfficialsNameReturner")
	private String officialsNameReturner;

	@Column(name = "DesignationReturner")
	private String designationReturner;

	@Column(name = "SignatureReturner")
	private String signatureReturner;

	@Column(name = "VendorName")
	private String vendorName;

	@Column(name = "VendorDesignation")
	private String vendorDesignation;

	@Column(name = "VendorSignature")
	private String vendorSignature;

	@Column(name = "ReturnDate")
	private String returnDate;

	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;

	@Column(name = "Comments")
	private String comments;

	@Column(name = "Disable")
	private String disable;

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
	}

	public String getVolumeNumber() {
		return volumeNumber;
	}

	public void setVolumeNumber(String volumeNumber) {
		this.volumeNumber = volumeNumber;
	}

	public String getNoOfDocuments() {
		return noOfDocuments;
	}

	public void setNoOfDocuments(String noOfDocuments) {
		this.noOfDocuments = noOfDocuments;
	}

	public String getDocumentNumber() {
		return documentNumber;
	}

	public void setDocumentNumber(String documentNumber) {
		this.documentNumber = documentNumber;
	}

	public String getTotalPages() {
		return totalPages;
	}

	public void setTotalPages(String totalPages) {
		this.totalPages = totalPages;
	}

	public String getPageSize() {
		return pageSize;
	}

	public void setPageSize(String pageSize) {
		this.pageSize = pageSize;
	}

	public String getCollectedFrom() {
		return collectedFrom;
	}

	public void setCollectedFrom(String collectedFrom) {
		this.collectedFrom = collectedFrom;
	}

	public String getOfficialsNameCollector() {
		return officialsNameCollector;
	}

	public void setOfficialsNameCollector(String officialsNameCollector) {
		this.officialsNameCollector = officialsNameCollector;
	}

	public String getDesignationCollector() {
		return designationCollector;
	}

	public void setDesignationCollector(String designationCollector) {
		this.designationCollector = designationCollector;
	}

	public String getSignatureCollector() {
		return signatureCollector;
	}

	public void setSignatureCollector(String signatureCollector) {
		this.signatureCollector = signatureCollector;
	}

	public String getCollectionDate() {
		return collectionDate;
	}

	public void setCollectionDate(String collectionDate) {
		this.collectionDate = collectionDate;
	}

	public String getReturnedTo() {
		return returnedTo;
	}

	public void setReturnedTo(String returnedTo) {
		this.returnedTo = returnedTo;
	}

	public String getOfficialsNameReturner() {
		return officialsNameReturner;
	}

	public void setOfficialsNameReturner(String officialsNameReturner) {
		this.officialsNameReturner = officialsNameReturner;
	}

	public String getDesignationReturner() {
		return designationReturner;
	}

	public void setDesignationReturner(String designationReturner) {
		this.designationReturner = designationReturner;
	}

	public String getSignatureReturner() {
		return signatureReturner;
	}

	public void setSignatureReturner(String signatureReturner) {
		this.signatureReturner = signatureReturner;
	}

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getVendorDesignation() {
		return vendorDesignation;
	}

	public void setVendorDesignation(String vendorDesignation) {
		this.vendorDesignation = vendorDesignation;
	}

	public String getVendorSignature() {
		return vendorSignature;
	}

	public void setVendorSignature(String vendorSignature) {
		this.vendorSignature = vendorSignature;
	}

	public String getReturnDate() {
		return returnDate;
	}

	public void setReturnDate(String returnDate) {
		this.returnDate = returnDate;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getDisable() {
		return disable;
	}

	public void setDisable(String disable) {
		this.disable = disable;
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

}
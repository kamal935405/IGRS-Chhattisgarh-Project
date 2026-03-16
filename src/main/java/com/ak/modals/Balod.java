package com.ak.modals;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.springframework.beans.factory.annotation.Autowired;

/*
 *	@Author
 *	Preeti Rani 06/04/2021
*/

@Entity
@Table(name = "balod")
public class Balod implements CommonModal{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "Sno")
	private int sno;

	@Column(name = "FileId")
	private String fileId;

	@Column(name = "District")
	private String district;

	@Column(name = "SubDistrict")
	private String subDistrict;

	@Column(name = "Location")
	private String location;

	@Column(name = "UploadDate")
	private String uploadDate;

	@Column(name = "BookNo")
	private String bookNo;

	@Column(name = "VolumeNo")
	private String volumeNo;

	@Column(name = "DocumentNo")
	private String documentNo;

	@Column(name = "PageFrom")
	private String pageFrom;

	@Column(name = "PageTo")
	private String pageTo;

	@Column(name = "DateOfRegistration")
	private String dateOfRegistration;

	@Column(name = "DocumentType")
	private String documentType;

	@Column(name = "RegistrationDistrict")
	private String registrationDistrict;

	@Column(name = "SRLocation")
	private String srLocation;

	@Column(name = "RevenueDistrict")
	private String revenueDistrict;

	@Column(name = "MarketValue")
	private String marketValue;

	@Column(name = "SaleValue")
	private String saleValue;

	@Column(name = "StampDuty")
	private String stampDuty;

	@Column(name = "RegistrationFee")
	private String registrationFee;

	@Column(name = "Tehsil")
	private String tehsil;

	@Column(name = "AreaType")
	private String areaType;

	@Column(name = "VillageName")
	private String villageName;

	@Column(name = "VillageNameHindi")
	private String villageNameHindi;

	@Column(name = "WardName")
	private String wardName;

	@Column(name = "WardNameHindi")
	private String wardNameHindi;

	@Column(name = "AreaName")
	private String areaName;

	@Column(name = "HouseNo")
	private String houseNo;

	@Column(name = "HalkaNo")
	private String halkaNo;

	@Column(name = "VillageCode")
	private String villageCode;

	@Column(name = "KhasraNo")
	private String khasraNo;

	@Column(name = "Area")
	private String area;

	@Column(name = "AreaUnit")
	private String areaUnit;

	@Column(name = "PartyType1")
	private String partyType1;

	@Column(name = "PartyType2")
	private String partyType2;

	@Column(name = "RelativeType1")
	private String relativeType1;

	@Column(name = "RelativeName1")
	private String relativeName1;

	@Column(name = "RelativeName1Hindi")
	private String relativeName1Hindi;

	@Column(name = "RelativeType2")
	private String relativeType2;

	@Column(name = "RelativeName2")
	private String relativeName2;

	@Column(name = "RelativeName2Hindi")
	private String relativeName2Hindi;

	@Column(name = "PartyName1")
	private String partyName1;

	@Column(name = "PartyName1Hindi")
	private String partyName1Hindi;

	@Column(name = "PartyName2")
	private String partyName2;

	@Column(name = "PartyName2Hindi")
	private String partyName2Hindi;

	@Column(name = "Sex1")
	private String sex1;

	@Column(name = "Sex2")
	private String sex2;

	@Column(name = "PanNo1")
	private String panNo1;

	@Column(name = "PanNo2")
	private String panNo2;

	@Column(name = "Caste1")
	private String caste1;

	@Column(name = "Caste2")
	private String caste2;

	@Column(name = "Address1")
	private String address1;

	@Column(name = "Address2")
	private String address2;

	@Column(name = "Address1Hindi")
	private String address1Hindi;

	@Column(name = "Address2Hindi")
	private String address2Hindi;

	@Column(name = "VerifiedBy")
	private String verifiedBy;

	@Column(name = "Status")
	private String status;

	@Column(name = "Comments")
	private String comments;

	@Column(name = "Reasons")
	private String reasons;

	@Column(name = "UploadedBy")
	private String uploadedBy;

	@Column(name = "VerifiedDate")
	private String verifiedDate;

	private String page;

	@Transient
	private String fromRegistrationDate;

	@Transient
	private String toRegistrationDate;

	@Column(name = "TotalPage")
	private int totalPage;

	@Transient
	@Autowired
	private TrackUpdateRequest trackUpdateRequest;

	public int getTotalPage() {
		return totalPage;
	}

	public void setTotalPage(int totalPage) {
		this.totalPage = totalPage;
	}

	public String getVerifiedDate() {
		return verifiedDate;
	}

	public void setVerifiedDate(String verifiedDate) {
		this.verifiedDate = verifiedDate;
	}

	public int getSno() {
		return sno;
	}

	public void setSno(int sno) {
		this.sno = sno;
	}

	public String getRegistrationDistrict() {
		return registrationDistrict;
	}

	public void setRegistrationDistrict(String registrationDistrict) {
		this.registrationDistrict = registrationDistrict;
	}

	public String getSrLocation() {
		return srLocation;
	}

	public void setSrLocation(String srLocation) {
		this.srLocation = srLocation;
	}

	public String getBookNo() {
		return bookNo;
	}

	public void setBookNo(String bookNo) {
		this.bookNo = bookNo;
	}

	public String getVolumeNo() {
		return volumeNo;
	}

	public void setVolumeNo(String volumeNo) {
		this.volumeNo = volumeNo;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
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

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getUploadDate() {
		return uploadDate;
	}

	public void setUploadDate(String uploadDate) {
		this.uploadDate = uploadDate;
	}

	public String getDocumentNo() {
		return documentNo;
	}

	public void setDocumentNo(String documentNo) {
		this.documentNo = documentNo;
	}

	public String getPageFrom() {
		return pageFrom;
	}

	public void setPageFrom(String pageFrom) {
		this.pageFrom = pageFrom;
	}

	public String getPageTo() {
		return pageTo;
	}

	public void setPageTo(String pageTo) {
		this.pageTo = pageTo;
	}

	public String getDateOfRegistration() {
		return dateOfRegistration;
	}

	public void setDateOfRegistration(String dateOfRegistration) {
		this.dateOfRegistration = dateOfRegistration;
	}

	public String getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}

	public String getRevenueDistrict() {
		return revenueDistrict;
	}

	public void setRevenueDistrict(String revenueDistrict) {
		this.revenueDistrict = revenueDistrict;
	}

	public String getMarketValue() {
		return marketValue;
	}

	public void setMarketValue(String marketValue) {
		this.marketValue = marketValue;
	}

	public String getSaleValue() {
		return saleValue;
	}

	public void setSaleValue(String saleValue) {
		this.saleValue = saleValue;
	}

	public String getStampDuty() {
		return stampDuty;
	}

	public void setStampDuty(String stampDuty) {
		this.stampDuty = stampDuty;
	}

	public String getRegistrationFee() {
		return registrationFee;
	}

	public void setRegistrationFee(String registrationFee) {
		this.registrationFee = registrationFee;
	}

	public String getTehsil() {
		return tehsil;
	}

	public void setTehsil(String tehsil) {
		this.tehsil = tehsil;
	}

	public String getAreaType() {
		return areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getVillageName() {
		return villageName;
	}

	public void setVillageName(String villageName) {
		this.villageName = villageName;
	}

	public String getWardName() {
		return wardName;
	}

	public void setWardName(String wardName) {
		this.wardName = wardName;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getHouseNo() {
		return houseNo;
	}

	public void setHouseNo(String houseNo) {
		this.houseNo = houseNo;
	}

	public String getHalkaNo() {
		return halkaNo;
	}

	public void setHalkaNo(String halkaNo) {
		this.halkaNo = halkaNo;
	}

	public String getVillageCode() {
		return villageCode;
	}

	public void setVillageCode(String villageCode) {
		this.villageCode = villageCode;
	}

	public String getKhasraNo() {
		return khasraNo;
	}

	public void setKhasraNo(String khasraNo) {
		this.khasraNo = khasraNo;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getAreaUnit() {
		return areaUnit;
	}

	public void setAreaUnit(String areaUnit) {
		this.areaUnit = areaUnit;
	}

	public String getPartyType1() {
		return partyType1;
	}

	public void setPartyType1(String partyType1) {
		this.partyType1 = partyType1;
	}

	public String getPartyType2() {
		return partyType2;
	}

	public void setPartyType2(String partyType2) {
		this.partyType2 = partyType2;
	}

	public String getRelativeType1() {
		return relativeType1;
	}

	public void setRelativeType1(String relativeType1) {
		this.relativeType1 = relativeType1;
	}

	public String getRelativeName1() {
		return relativeName1;
	}

	public void setRelativeName1(String relativeName1) {
		this.relativeName1 = relativeName1;
	}

	public String getRelativeType2() {
		return relativeType2;
	}

	public void setRelativeType2(String relativeType2) {
		this.relativeType2 = relativeType2;
	}

	public String getRelativeName2() {
		return relativeName2;
	}

	public void setRelativeName2(String relativeName2) {
		this.relativeName2 = relativeName2;
	}

	public String getPartyName1() {
		return partyName1;
	}

	public void setPartyName1(String partyName1) {
		this.partyName1 = partyName1;
	}

	public String getPartyName2() {
		return partyName2;
	}

	public void setPartyName2(String partyName2) {
		this.partyName2 = partyName2;
	}

	public String getSex1() {
		return sex1;
	}

	public void setSex1(String sex1) {
		this.sex1 = sex1;
	}

	public String getSex2() {
		return sex2;
	}

	public void setSex2(String sex2) {
		this.sex2 = sex2;
	}

	public String getPanNo1() {
		return panNo1;
	}

	public void setPanNo1(String panNo1) {
		this.panNo1 = panNo1;
	}

	public String getPanNo2() {
		return panNo2;
	}

	public void setPanNo2(String panNo2) {
		this.panNo2 = panNo2;
	}

	public String getCaste1() {
		return caste1;
	}

	public void setCaste1(String caste1) {
		this.caste1 = caste1;
	}

	public String getCaste2() {
		return caste2;
	}

	public void setCaste2(String caste2) {
		this.caste2 = caste2;
	}

	public String getAddress1() {
		return address1;
	}

	public void setAddress1(String address1) {
		this.address1 = address1;
	}

	public String getAddress2() {
		return address2;
	}

	public void setAddress2(String address2) {
		this.address2 = address2;
	}

	public String getVerifiedBy() {
		return verifiedBy;
	}

	public void setVerifiedBy(String verifiedBy) {
		this.verifiedBy = verifiedBy;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getRelativeName1Hindi() {
		return relativeName1Hindi;
	}

	public void setRelativeName1Hindi(String relativeName1Hindi) {
		this.relativeName1Hindi = relativeName1Hindi;
	}

	public String getRelativeName2Hindi() {
		return relativeName2Hindi;
	}

	public void setRelativeName2Hindi(String relativeName2Hindi) {
		this.relativeName2Hindi = relativeName2Hindi;
	}

	public String getPartyName1Hindi() {
		return partyName1Hindi;
	}

	public void setPartyName1Hindi(String partyName1Hindi) {
		this.partyName1Hindi = partyName1Hindi;
	}

	public String getPartyName2Hindi() {
		return partyName2Hindi;
	}

	public void setPartyName2Hindi(String partyName2Hindi) {
		this.partyName2Hindi = partyName2Hindi;
	}

	public String getAddress1Hindi() {
		return address1Hindi;
	}

	public void setAddress1Hindi(String address1Hindi) {
		this.address1Hindi = address1Hindi;
	}

	public String getAddress2Hindi() {
		return address2Hindi;
	}

	public void setAddress2Hindi(String address2Hindi) {
		this.address2Hindi = address2Hindi;
	}

	public String getVillageNameHindi() {
		return villageNameHindi;
	}

	public void setVillageNameHindi(String villageNameHindi) {
		this.villageNameHindi = villageNameHindi;
	}

	public String getWardNameHindi() {
		return wardNameHindi;
	}

	public void setWardNameHindi(String wardNameHindi) {
		this.wardNameHindi = wardNameHindi;
	}

	public String getUploadedBy() {
		return uploadedBy;
	}

	public void setUploadedBy(String uploadedBy) {
		this.uploadedBy = uploadedBy;
	}

	public String getPage() {
		return page;
	}

	public void setPage(String page) {
		this.page = page;
	}

	public String getReasons() {
		return reasons;
	}

	public void setReasons(String reasons) {
		this.reasons = reasons;
	}

	public String getFromRegistrationDate() {
		return fromRegistrationDate;
	}

	public void setFromRegistrationDate(String fromRegistrationDate) {
		this.fromRegistrationDate = fromRegistrationDate;
	}

	public String getToRegistrationDate() {
		return toRegistrationDate;
	}

	public void setToRegistrationDate(String toRegistrationDate) {
		this.toRegistrationDate = toRegistrationDate;
	}

	public TrackUpdateRequest getTrackUpdateRequest() {
		return trackUpdateRequest;
	}

	public void setTrackUpdateRequest(TrackUpdateRequest trackUpdateRequest) {
		this.trackUpdateRequest = trackUpdateRequest;
	}

}
package com.ak.utils;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.beans.Keys;
import com.ak.modals.Balod;
import com.ak.modals.Register;
import com.upload.modals.DataEntry;

/*
 *	@Author
 *	Preeti Rani
 *  Started 03-11-2020 to till
*/

@Component("utils")
public class Utils {
	@Autowired
	private Keys keys;

	public static String getDate() {
		DateFormat df = new SimpleDateFormat("dd-MM-yyyy");
		Date today = Calendar.getInstance().getTime();
		return df.format(today);
	}

	private String getYear() {
		String year = null;
		year = getDate().substring(getDate().lastIndexOf("/") + 1);
		return year;
	}

	private String getMonth() {
		String mon = getDate().substring(getDate().indexOf("-") + 1, getDate().lastIndexOf("-"));
		if (mon.equals("01"))
			return "Jan";
		else if (mon.equals("02"))
			return "Feb";
		else if (mon.equals("03"))
			return "Mar";
		else if (mon.equals("04"))
			return "Apr";
		else if (mon.equals("05"))
			return "May";
		else if (mon.equals("06"))
			return "June";
		else if (mon.equals("07"))
			return "July";
		else if (mon.equals("08"))
			return "Aug";
		else if (mon.equals("09"))
			return "Sep";
		else if (mon.equals("10"))
			return "Oct";
		else if (mon.equals("11"))
			return "Nov";
		else
			return "Dec";
	}

	public static String getTime() {
		DateFormat df = new SimpleDateFormat("hh:mm:ss");
		Date today = Calendar.getInstance().getTime();
		return df.format(today);
	}

	public static String getMacAddress() {
		String mac = null;
		try {

			InetAddress ip = InetAddress.getLocalHost();
			ip = InetAddress.getLocalHost();
			
			
			NetworkInterface network = NetworkInterface.getByInetAddress(ip);
			byte[] m = network.getHardwareAddress();
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < m.length; i++)
				sb.append(String.format("%02X%s", m[i], (i < m.length - 1) ? "-" : ""));
			mac = sb.toString();
		} catch (Exception e) {
			mac = "N.A.";
		}
		return mac;
	}

	public static String getDeviceName1() {
		return System.getProperty("user.name");
	}

	public static String getMacAddress1() {
		String mac = null;
		try {
			InetAddress ip = InetAddress.getLocalHost();
			NetworkInterface network = NetworkInterface.getByInetAddress(ip);
			byte[] m = network.getHardwareAddress();
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < m.length; i++)
				sb.append(String.format("%02X%s", m[i], (i < m.length - 1) ? "-" : ""));
			mac = sb.toString();
		} catch (Exception e) {
			mac = "N.A.";
		}
		return mac;
	}

	public static String getClientMACAddress(String clientIp) {
		String str = "";
		String macAddress = "";
		try {
			Process p = Runtime.getRuntime().exec("nbtstat -A " + clientIp);
			InputStreamReader ir = new InputStreamReader(p.getInputStream());
			LineNumberReader input = new LineNumberReader(ir);
			for (int i = 1; i < 100; i++) {
				str = input.readLine();
				if (str != null) {
					if (str.indexOf("MAC Address") > 1) {
						macAddress = str.substring(str.indexOf("MAC Address") + 14, str.length());
						break;
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace(System.out);
		}
		return macAddress;
	}

	public static String getClientDeviceName(String ip) throws UnknownHostException {
		String hostname = InetAddress.getLocalHost().getHostName().toString();
		return hostname;
	}

	public static String getDeviceName() {
		return System.getProperty("user.name");
	}

	public String[] getHeader(String value) {
		if (value.indexOf("(") != -1) {
			if (value.substring(value.lastIndexOf("(") + 1, value.lastIndexOf(")")).equals("Balod"))
				return keys.getBalodHeader();
			else if (!value.substring(value.lastIndexOf("(") + 1, value.lastIndexOf(")")).equals("Balod"))
				return keys.getBalodHeader();
		}
		return keys.getBalodHeader();
	}

	public String[] getHeader1(String value) {
		return keys.getBalodHeader();
	}

	public String[] getHeader2() {
		return keys.getReturnFileHeader();
	}

	public String generateFilePath(String district, String status) {
		String path = null;
		if (status.equals("U"))
			path = keys.getDataLocation();
		if (status.equals("R"))
			path = keys.getRejectFileLocation();
		if (status.equals("A"))
			path = keys.getApproveFileLocation();
		if (status.equals("NR")) {
			path = keys.getQcUserRejectLocation();
		}
		if (status.equals("P")) {
			path = keys.getDataLocation();
		}
		if (status.equals("NP"))
			path = keys.getTempData();

		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + district + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + getYear() + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + getMonth() + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();

		return path;
		}

	public String generateFilePath2(String status, String subDistrict) {

		String path = keys.getDataLocation();
		;
		if (status == "U")
			path = keys.getDataLocation();
		if (status == "R")
			path = keys.getRejectFileLocation();
		if (status == "A")
			path = keys.getApproveFileLocation();
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + "/" + subDistrict + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();

		/* edit by ankush */
		if (status.length() > 3)
			path = path + status + "/";
		else
			path = path + getYear() + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		path = path + getMonth() + "/";
		dir = new File(path);
		if (!dir.exists())
			dir.mkdir();

		return path;
	}

	@SuppressWarnings("unlikely-arg-type")
	public ArrayList<String> generateBalodParams(Balod balod) {
		ArrayList<String> params = new ArrayList<String>();

		if (balod.getStatus() != null && balod.getStatus().trim().length() > 0) {
			params.add(balod.getStatus() + "@status");
		}
		if (balod.getVerifiedBy() != null && balod.getVerifiedBy().trim().length() > 0)
			params.add(balod.getVerifiedBy() + "@verifiedBy");
		if (balod.getDistrict() != null && balod.getDistrict().trim().length() > 0) {
			params.add(balod.getDistrict() + "@district");
		}
		if (balod.getSubDistrict() != null && balod.getSubDistrict().trim().length() > 0)
			params.add(balod.getSubDistrict() + "@subDistrict");
		if (balod.getFileId() != null && balod.getFileId().trim().length() > 0)
			params.add(balod.getFileId() + "@fileId");
		if (balod.getUploadDate() != null && balod.getUploadDate().trim().length() > 0)
			params.add(balod.getUploadDate() + "@uploadDate");
		if (balod.getUploadedBy() != null && balod.getUploadedBy().trim().length() > 0)
			params.add(balod.getUploadedBy() + "@uploadedBy");

		if (balod.getVolumeNo() != null && balod.getVolumeNo().trim().length() > 0)
			params.add(balod.getVolumeNo() + "@volumeNo");
		if (balod.getBookNo() != null && balod.getBookNo().trim().length() > 0)
			params.add(balod.getBookNo() + "@bookNo");
		if (balod.getDocumentNo() != null && balod.getDocumentNo().trim().length() > 0)
			params.add(balod.getDocumentNo() + "@documentNo");
		if (balod.getPageFrom() != null && balod.getPageFrom().trim().length() > 0)
			params.add(balod.getPageFrom() + "@pageFrom");
		if (balod.getPageTo() != null && balod.getPageTo().trim().length() > 0)
			params.add(balod.getPageTo() + "@pageTo");
		if (balod.getDateOfRegistration() != null && balod.getDateOfRegistration().trim().length() > 0)
			params.add(balod.getDateOfRegistration() + "@dateOfRegistration");


		if (balod.getDocumentType() != null && balod.getDocumentType().trim().length() > 0) {
			params.add(balod.getDocumentType() + "@documentType");
		}

		if (balod.getRegistrationDistrict() != null && balod.getRegistrationDistrict().trim().length() > 0)
			params.add(balod.getRegistrationDistrict() + "@registrationDistrict");

		if (balod.getRegistrationFee() != null && balod.getRegistrationFee().trim().length() > 0)
			params.add(balod.getRegistrationFee() + "@registrationFee");

		if (balod.getSrLocation() != null && balod.getSrLocation().trim().length() > 0)
			params.add(balod.getSrLocation() + "@srLocation");
		if (balod.getRevenueDistrict() != null && balod.getRevenueDistrict().trim().length() > 0)
			params.add(balod.getRevenueDistrict() + "@revenueDistrict");
		if (balod.getMarketValue() != null && balod.getMarketValue().trim().length() > 0)
			params.add(balod.getMarketValue() + "@marketValue");
		if (balod.getSaleValue() != null && balod.getSaleValue().trim().length() > 0)
			params.add(balod.getSaleValue() + "@saleValue");
		if (balod.getStampDuty() != null && balod.getStampDuty().trim().length() > 0)
			params.add(balod.getStampDuty() + "@stampDuty");
		if (balod.getTehsil() != null && balod.getTehsil().trim().length() > 0)
			params.add(balod.getTehsil() + "@tehsil");
		if (balod.getAreaType() != null && balod.getAreaType().trim().length() > 0)
			params.add(balod.getAreaType() + "@areaType");
		if (balod.getVillageName() != null && balod.getVillageName().trim().length() > 0)
			params.add(balod.getVillageName() + "@villageName");
		if (balod.getWardName() != null && balod.getWardName().trim().length() > 0)
			params.add(balod.getWardName() + "@wardName");
		if (balod.getAreaName() != null && balod.getAreaName().trim().length() > 0)
			params.add(balod.getAreaName() + "@areaName");

		if (balod.getWardNameHindi() != null && balod.getWardNameHindi().trim().length() > 0)
			params.add(balod.getWardNameHindi() + "@wardNameHindi");
		if (balod.getVillageNameHindi() != null && balod.getVillageNameHindi().trim().length() > 0)
			params.add(balod.getVillageNameHindi() + "@villageNameHindi");

		if (balod.getHouseNo() != null && balod.getHouseNo().trim().length() > 0)
			params.add(balod.getHouseNo() + "@houseNo");
		if (balod.getHalkaNo() != null && balod.getHalkaNo().trim().length() > 0)
			params.add(balod.getHalkaNo() + "@halkaNo");
		if (balod.getVillageCode() != null && balod.getVillageCode().trim().length() > 0)
			params.add(balod.getVillageCode() + "@villageCode");
		if (balod.getKhasraNo() != null && balod.getKhasraNo().trim().length() > 0)
			params.add(balod.getKhasraNo() + "@khasraNo");
		if (balod.getAreaUnit() != null && balod.getAreaUnit().trim().length() > 0)
			params.add(balod.getAreaUnit() + "@areaUnit");
		if (balod.getArea() != null && balod.getArea().trim().length() > 0)
			params.add(balod.getArea() + "@area");

		if (balod.getAddress1() != null && balod.getAddress1().trim().length() > 0)
			params.add(balod.getAddress1() + "@address1");
		if (balod.getAddress2() != null && balod.getAddress2().trim().length() > 0)
			params.add(balod.getAddress2() + "@address2");
		if (balod.getPartyName1() != null && balod.getPartyName1().trim().length() > 0)
			params.add(balod.getPartyName1() + "@partyName1");
		if (balod.getPartyName2() != null && balod.getPartyName2().trim().length() > 0)
			params.add(balod.getPartyName2() + "@partyName2");

		if (balod.getAddress1Hindi() != null && balod.getAddress1Hindi().trim().length() > 0)
			params.add(balod.getAddress1Hindi() + "@address1Hindi");
		if (balod.getAddress2Hindi() != null && balod.getAddress2Hindi().trim().length() > 0)
			params.add(balod.getAddress2Hindi() + "@address2Hindi");
		if (balod.getPartyName1Hindi() != null && balod.getPartyName1Hindi().trim().length() > 0)
			params.add(balod.getPartyName1Hindi() + "@partyName1Hindi");
		if (balod.getPartyName2Hindi() != null && balod.getPartyName2Hindi().trim().length() > 0)
			params.add(balod.getPartyName2Hindi() + "@partyName2Hindi");

		if (balod.getPartyType1() != null && balod.getPartyType1().trim().length() > 0)
			params.add(balod.getPartyType1() + "@partyType1");
		if (balod.getPartyType2() != null && balod.getPartyType2().trim().length() > 0)
			params.add(balod.getPartyType2() + "@partyType2");
		if (balod.getPanNo1() != null && balod.getPanNo1().trim().length() > 0)
			params.add(balod.getPanNo1() + "@panNo1");
		if (balod.getPanNo2() != null && balod.getPanNo2().trim().length() > 0)
			params.add(balod.getPanNo2() + "@panNo2");
		if (balod.getSex1() != null && balod.getSex1().trim().length() > 0)
			params.add(balod.getSex1() + "@sex1");
		if (balod.getSex2() != null && balod.getSex2().trim().length() > 0)
			params.add(balod.getSex2() + "@sex2");
		if (balod.getCaste1() != null && balod.getCaste1().trim().length() > 0)
			params.add(balod.getCaste1() + "@caste1");
		if (balod.getCaste2() != null && balod.getCaste2().trim().length() > 0)
			params.add(balod.getCaste2() + "@caste2");
		if (balod.getRelativeName1() != null && balod.getRelativeName1().trim().length() > 0)
			params.add(balod.getRelativeName1() + "@relativeName1");

		if (balod.getRelativeName1Hindi() != null && balod.getRelativeName1Hindi().trim().length() > 0)
			params.add(balod.getRelativeName1Hindi() + "@relativeName1Hindi");

		if (balod.getRelativeType1() != null && balod.getRelativeType1().trim().length() > 0)
			params.add(balod.getRelativeType1() + "@relativeType1");
		if (balod.getRelativeName2() != null && balod.getRelativeName2().trim().length() > 0)
			params.add(balod.getRelativeName2() + "@relativeName2");

		if (balod.getRelativeName2Hindi() != null && balod.getRelativeName2Hindi().trim().length() > 0)
			params.add(balod.getRelativeName2Hindi() + "@relativeName2Hindi");

		if (balod.getRelativeType2() != null && balod.getRelativeType2().trim().length() > 0)
			params.add(balod.getRelativeType2() + "@relativeType2");

		// add by @Ankush for remove unwanted string from query parameters.
		List<String> collect = params.stream().filter(e -> e != null).map(e -> {
			while (e.contains("'"))
				e = e.replace("'", "");
			return e;
		}).collect(Collectors.toList());

		return new ArrayList<>(collect);
	}

	@SuppressWarnings("unlikely-arg-type")
	public ArrayList<String> generateFileSearchParams(Register register) {
		ArrayList<String> params = new ArrayList<String>();

		if (register.getDistrict() != null && register.getDistrict().trim().length() > 0)
			params.add(register.getDistrict() + "@district");
		if (register.getSubDistrict().indexOf("(") != -1) {
			register.setSubDistrict(register.getSubDistrict().substring(0, register.getSubDistrict().lastIndexOf("(")));
		}
		if (register.getSubDistrict() != null && register.getSubDistrict().trim().length() > 0)
			params.add(register.getSubDistrict() + "@subDistrict");

		if (register.getVolumeNumber() != null && register.getVolumeNumber().trim().length() > 0)
			params.add(register.getVolumeNumber() + "@volumeNumber");
		if (register.getNoOfDocuments() != null && register.getNoOfDocuments().trim().length() > 0)
			params.add(register.getNoOfDocuments() + "@noOfDocuments");
		if (register.getDocumentNumber() != null && register.getDocumentNumber().trim().length() > 0)
			params.add(register.getDocumentNumber() + "@documentNumber");
		if (register.getTotalPages() != null && register.getTotalPages().trim().length() > 0)
			params.add(register.getTotalPages() + "@totalPages");
		if (register.getPageSize() != null && register.getPageSize().trim().length() > 0)
			params.add(register.getPageSize() + "@pageSize");
		if (register.getCollectedFrom() != null && register.getCollectedFrom().trim().length() > 0)
			params.add(register.getCollectedFrom() + "@collectedFrom");
		if (register.getOfficialsNameCollector() != null && register.getOfficialsNameCollector().trim().length() > 0)
			params.add(register.getOfficialsNameCollector() + "@officialsNameCollector");
		if (register.getDesignationCollector() != null && register.getDesignationCollector().trim().length() > 0)
			params.add(register.getDesignationCollector() + "@designationCollector");
		if (register.getCollectionDate() != null && register.getCollectionDate().trim().length() > 0)
			params.add(register.getCollectionDate() + "@collectionDate");
		if (register.getReturnedTo() != null && register.getReturnedTo().trim().length() > 0)
			params.add(register.getReturnedTo() + "@returnedTo");
		if (register.getOfficialsNameReturner() != null && register.getOfficialsNameReturner().trim().length() > 0)
			params.add(register.getOfficialsNameReturner() + "@officialsNameReturner");
		if (register.getDesignationReturner() != null && register.getDesignationReturner().trim().length() > 0)
			params.add(register.getDesignationReturner() + "@designationReturner");
		if (register.getVendorName() != null && register.getVendorName().trim().length() > 0)
			params.add(register.getVendorName() + "@vendorName");
		if (register.getVendorDesignation() != null && register.getVendorDesignation().trim().length() > 0)
			params.add(register.getVendorDesignation() + "@vendorDesignation");
		if (register.getReturnDate() != null && register.getReturnDate().trim().length() > 0) {
			String[] split = register.getReturnDate().split("-");
			if (split[0].length() == 2) {
				String yyyy = split[2];
				String mm = split[1];
				String dd = split[0];

				String newData = (new StringBuilder()).append(yyyy).append("-").append(mm).append("-").append(dd)
						.toString();
				params.add(newData + "@returnDate");
			} else
				params.add(register.getReturnDate() + "@returnDate");

		}
		if (register.getComments() != null && register.getComments().trim().length() > 0)
			params.add(register.getComments() + "@comments");

		// add by @Ankush for remove unwanted string from query parameters.
		List<String> collect = params.stream().filter(e -> e != null).map(e -> {
			while (e.contains("'"))
				e = e.replace("'", "");
			return e;
		}).collect(Collectors.toList());

		return new ArrayList<>(collect);
	}

	public String generateFileLocation(String department) {
		String path = keys.getDataLocation() + department + "/" + getDate() + "/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdirs();
		return path;
	}

	public ArrayList<String> generateUploadedParams(String fromDate, String toDate, String district,
			String subDistrict) {
		ArrayList<String> params = new ArrayList<String>();

		params.add(fromDate + "@fromDate");
		params.add(toDate + "@toDate");
		params.add(district + "@district");
		params.add(subDistrict + "@subDistrict");

		return params;
	}

	public String generateFileLocation1(String department) {
		String path = keys.getTempData() + "/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdirs();
		return path;
	}

	public ArrayList<String> generateParams(DataEntry data) {
		ArrayList<String> params = new ArrayList<String>();
		if (data.getFileId() != null && data.getFileId().trim().length() > 0)
			params.add(data.getFileId() + "@fileId");

		return params;

	}

	public String[] getDataEntryHeader() {
		return keys.getDataEntryHeader();
	}

	public String generateFileLocationForDataEntry(String district, String subDistrict) {
		SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
		String today = format.format(new Date());
		String path = keys.getTempData() + "/" + district + "//" + subDistrict + "//" + today + "//";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdirs();
		return path;
	}

	public String[] getScanningHeader() {
		return this.keys.getScanningHeader();
	}
}
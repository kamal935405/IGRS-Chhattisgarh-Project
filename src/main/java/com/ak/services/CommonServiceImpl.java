package com.ak.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ak.beans.Keys;
import com.ak.daos.CommonDao;
import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Logs;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Register;
import com.ak.modals.Sarguja;
import com.ak.modals.VolumeSequenceData;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;
import com.upload.modals.DataEntry;
import com.upload.modals.UploadLog;
import com.upload.modals.UploadUsers;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VerifyLog;

/*
 *	@Author
 *	Preeti Rani
*/

@Service("commonService")
@Transactional
public class CommonServiceImpl implements CommonService {
	@Autowired
	private CommonDao commonDao;

	@Autowired
	private Utils utils;
	@Autowired
	private FileUtils fileUtils;
	@Autowired
	private Keys keys;

	@Autowired
	private TempDataService tempDataService;

	@Override
	public ArrayList<String> getAllDepartments() {
		return commonDao.getAllDepartments();
	}

	@Override
	public ArrayList<String> getAllDistricts() {
		return commonDao.getAllDistricts();
	}


	@Override
	public ArrayList<String> getHelpWithUserId(String obj, String key, String value, String userId) {
		return commonDao.getHelpWithUserId(obj, key, value, userId);
	}

	@Override
	public void insertLogs(String userId, String activity, HttpServletRequest request) {
		commonDao.insertLogs(userId, activity, request);
	}

	@Override
	public ArrayList<Logs> retrieveLogs(String userId) {
		return commonDao.retrieveLogs(userId);
	}

	@Override
	public List<Logs> retrieveLogsAsLimit(String userId, String subDistrict, Integer limit) {
		return commonDao.retrieveLogsAsLimit(userId, subDistrict,limit);
	}

	@Override
	public List<Logs> retrieveLogsByDate(String userId,String subDistrict, String fromDate, String toDate) {

		return commonDao.retrieveLogsByDate(userId, subDistrict,fromDate, toDate);
	}

	@Override
	public ArrayList<Logs> retrieveLogsByDoc(String district, String subDistrict, String fileNo) {
		return commonDao.retrieveLogsByDoc(district, subDistrict, fileNo);
	}

	@Override
	public String getLocation(int parseInt, String department, String district, String param) {
		return commonDao.getLocation(parseInt, department, district, param);
	}


	@Override
	public ArrayList<String> getAllUsers() {
		return commonDao.getAllUsers();
	}

	@Override
	public ArrayList<String> getAllDistricts(String userId) {
		return commonDao.getAllDistricts(userId);
	}

	@Override
	public ArrayList<String> getAllSubDistrict() {
		return commonDao.getAllSubDistrict();
	}

	@Override
	public ArrayList<String> getAllSubDistrictByUserId(String userId, String district) {
		return commonDao.getAllSubDistrictByUserId(userId,district);
	}

	@Override
	public ArrayList<String> getAllSubDistrictByDistrict(String userDis) {
		return commonDao.getAllSubDistrictByDistrict(userDis);
	}

	@Override
	public ArrayList<String> getSubDistrictByDistrictAndUserId(String userDis, String userId) {
		return commonDao.getSubDistrictByDistrictAndUserId(userDis, userId);
	}

	@Override
	public ArrayList<String> getAllUsersBySubDistrict(String subDistrict) {
		return commonDao.getAllUsersBySubDistrict(subDistrict);
	}

	@Override
	public String getOfficeLevelByUserId(String user) {
		return commonDao.getOfficeLevelByUserId(user);
	}

	@Override
	public String getUserTypeByUserId(String user) {
		return commonDao.getUserTypeByUserId(user);
	}

	@Override
	public ArrayList<String> getAllUsersByDistrict(String district) {
		return commonDao.getAllUsersByDistrict(district);
	}


	@Override
	public ArrayList<Register> retrieveFileSerachRecords(ArrayList<String> params) {
		return commonDao.retrieveFileSerachRecords(params);
	}

	@Override
	public void saveRegisterFile(Register register) {
		commonDao.saveRegisterFile(register);
	}

	@Override
	public boolean isVolumnNumberExists(String volumeNumber, String district, String subDistrict) {
		return commonDao.isVolumnNumberExists(volumeNumber, district, subDistrict);
	}

	public String dateFormatForDate(String cDate) {

		String strDate = "";
		String dd = "";
		String mm = "";
		String yyyy = "";
		String yyyy1 = "";

		if (cDate == null || cDate.contains("n") || cDate.contains("N") || cDate.contains("a") || cDate.contains("A"))
			return "NA";
		else {

			cDate = cDate.trim();
			if (cDate.contains("/"))
				cDate = cDate.replaceAll("/", "-");

			String dateArr[] = cDate.split("-");

			if (dateArr.length == 4 || dateArr.length == 5) {
				dd = cDate.substring(0, cDate.indexOf("-"));
				char dash = '-';
				if ((cDate.charAt(cDate.indexOf("-")) == dash) && (cDate.charAt(cDate.indexOf("-") + 1) != dash)) {
					mm = cDate.substring(cDate.indexOf("-") + 1, cDate.indexOf("-") + 1);

				} else if (cDate.charAt(cDate.indexOf("-") + 1) == dash
						&& cDate.charAt(cDate.indexOf("-") + 2) != dash) {

					mm = cDate.substring(cDate.indexOf("-") + 2, cDate.indexOf("-") + 4);
				} else if (cDate.charAt(cDate.indexOf("-") + 1) == dash
						&& cDate.charAt(cDate.indexOf("-") + 2) == dash) {
					mm = cDate.substring(cDate.indexOf("-") + 2, cDate.lastIndexOf("-"));
				}

				String year = cDate.substring(cDate.lastIndexOf("-") + 1, cDate.length());

				if (year.length() == 3)
					yyyy = year.charAt(0) + "0" + year.substring(1);

				else if (year.length() == 5)
					yyyy = year.substring(0, 4);
				else

					yyyy = year;

			} else if (dateArr.length == 3) {
				if (dateArr[0].length() == 1)
					dd = "0" + dateArr[0];
				else
					dd = dateArr[0];

				if (dateArr[1].length() == 1)
					mm = "0" + dateArr[1];
				else
					mm = dateArr[1];

				if (dateArr[2].length() == 3)
					yyyy = dateArr[2].indexOf(0) + "0" + dateArr[2].substring(1);

				else if (dateArr[2].length() == 5)
					yyyy = dateArr[2].substring(0, 4);
				else

					yyyy = dateArr[2];

			}

			else if (dateArr.length == 2) {

				if (dateArr[0].length() == 1) {
					dd = "0" + dateArr[0];
					mm = cDate.substring(2, 4);
					yyyy = cDate.substring(cDate.lastIndexOf("-") + 1, cDate.length());
				}

				else if (dateArr[0].length() == 4) {
					dd = dateArr[0].substring(0, 2);
					mm = dateArr[0].substring(2, 4);
					yyyy1 = cDate.substring(cDate.lastIndexOf("-") + 1, cDate.length());
					if (yyyy1.length() == 3)
						yyyy = yyyy1.indexOf(0) + "0" + yyyy1.substring(1);

					else if (yyyy1.length() == 5)
						yyyy = yyyy1.substring(0, 4);
					else

						yyyy = yyyy1;

				} else {
					dd = dateArr[0];
					mm = cDate.substring(3, 5);

					yyyy1 = cDate.substring(cDate.lastIndexOf("-") + 3, cDate.length());
					if (yyyy1.length() == 3)
						yyyy = yyyy1.indexOf(0) + "0" + yyyy1.substring(1);

					else if (yyyy1.length() == 5)
						yyyy = yyyy1.substring(0, 4);
					else

						yyyy = yyyy1;

				}

			}
		}

		strDate = dd + "-" + mm + "-" + yyyy;

		return strDate;

	}


	@Override
	public List<Register> retrieveFileRecords(String district, String subDistrict) {
		return commonDao.retrieveFileRecords(district, subDistrict);
	}

	@Override
	public ArrayList<Register> returnFileData(String volumnNo) {
		return commonDao.returnFileData(volumnNo);
	}

	@Override
	public boolean insertOrUpdateRecord(String name, Balod balod, boolean b, MultipartFile file) {
		String filePath = null;
		if (!b) {
			if (commonDao.isExists(balod.getFileId(), name, "fileId"))
				return false;
			filePath = utils.generateFileLocation(name);
			balod.setLocation(filePath);
			balod.setUploadDate(Utils.getDate());
		}
		if (file != null) {
			try {
				if (!b) {
					Files.write(Paths.get(keys.getRepository() + balod.getFileId() + ".pdf"), file.getBytes());
					if(!new File(keys.getRepository() + balod.getFileId() + ".pdf").exists()) {
						Files.write(Paths.get(keys.getRepository() + balod.getFileId() + ".pdf"), file.getBytes());
					}
					fileUtils.addAttributes(keys.getRepository(), balod);

				} else {
					Files.write(Paths.get(keys.getRepository() + balod.getFileId() + "-1.pdf"), file.getBytes());
					if(!new File(keys.getRepository() + balod.getFileId() + ".pdf").exists()) {
						Files.write(Paths.get(keys.getRepository() + balod.getFileId() + "-1.pdf"), file.getBytes());
					}
					new File(balod.getLocation() + balod.getFileId() + ".pdf")
							.renameTo(new File(keys.getRepository() + balod.getFileId() + ".pdf"));
					
					if(!new File(keys.getRepository() + balod.getFileId() + ".pdf").exists()) {
						new File(balod.getLocation() + balod.getFileId() + ".pdf")
						.renameTo(new File(keys.getRepository() + balod.getFileId() + ".pdf"));
					}
					
					fileUtils.mergeFiles(keys.getRepository() + balod.getFileId() + ".pdf",
							keys.getRepository() + balod.getFileId() + "-1.pdf",
							balod.getLocation() + balod.getFileId() + ".pdf");
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		// For Page Count in File
		int count = FileUtils.pageCount(balod.getFileId() + ".pdf", filePath);
		balod.setTotalPage(count);

		balod.setStatus("P");
		balod.setComments("-");
		balod.setReasons("-");
		balod.setVerifiedBy("-");
		balod.setVerifiedDate("-");
		if (balod.getDistrict().equals("Balod")) {
			Balod copybean = new Balod();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(balod);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}

		} else if (balod.getDistrict().equals("BalodaBazar")) {
			BalodaBazar copybean = new BalodaBazar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Bastar")) {
			Bastar copybean = new Bastar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Bemetara")) {
			Bemetara copybean = new Bemetara();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Bilaspur")) {
			Bilaspur copybean = new Bilaspur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Dantewada")) {
			Dantewada copybean = new Dantewada();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Dhamtari")) {
			Dhamtari copybean = new Dhamtari();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Durg")) {
			Durg copybean = new Durg();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Gariyaband")) {
			Gariyaband copybean = new Gariyaband();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("JanjgirChampa")) {
			JanjgirChampa copybean = new JanjgirChampa();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Jashpur")) {
			Jashpur copybean = new Jashpur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Kanker")) {
			Kanker copybean = new Kanker();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Kawardha")) {
			Kawardha copybean = new Kawardha();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Korba")) {
			Korba copybean = new Korba();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Koriya")) {
			Koriya copybean = new Koriya();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Mahasamund")) {
			Mahasamund copybean = new Mahasamund();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Mungeli")) {
			Mungeli copybean = new Mungeli();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Raigarh")) {
			Raigarh copybean = new Raigarh();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Raipur")) {
			Raipur copybean = new Raipur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Rajnandgaon")) {
			Rajnandgaon copybean = new Rajnandgaon();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Sarguja")) {
			Sarguja copybean = new Sarguja();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		}

		// save data into Temp Table
		tempDataService.updateDataIntoTempTable(balod.getDistrict(), balod.getSubDistrict(), balod.getFileId(),
				balod.getTotalPage());
		return true;
	}


	@Override
	public String getHelp(String help, String key, String value, String userId) {
		return commonDao.getHelp(help, key, value, userId);
	}

	@Override
	public BigDecimal getAllStatusFiles(String status) {
		return commonDao.getAllStatusFiles(status);
	}

	@Override
	public BigDecimal getTotalUploadFilesByUid(String uId, String officeLevel) {
		return commonDao.getTotalUploadFilesByUid(uId, officeLevel);
	}

	@Override
	public BigDecimal getAllStatusFiles(String status, String uId, String officeLevel) {
		return commonDao.getAllStatusFiles(status, uId, officeLevel);
	}

	@Override
	public ArrayList<Register> returnFileDataBySno(String[] snos) {
		return commonDao.returnFileDataBySno(snos);
	}

	@Override
	public ArrayList<Register> returnFileDataValidatation(String district, String subDistrict) {
		return commonDao.returnFileDataByValidation(district, subDistrict);
	}


	@Override
	public String getHelpForAddUser(String help, String key, String value, String uId, String officeLevel) {
		return commonDao.getHelpForAddUser(help, key, value, uId, officeLevel);
	}

	@Override
	public ArrayList<Register> retrieveFileSerachRecords1(ArrayList<String> params) {
		return commonDao.retrieveFileSerachRecords1(params);
	}

	@Override
	public String getLocation(String id, String subdistrict, String district, String param) {
		return commonDao.getLocation(id, subdistrict, district, param);
	}


	@Override
	public BigDecimal getTotalUploadFilesByUser(String uId, String userType, String officeLevel) {
		return commonDao.getTotalUploadFilesByUser(uId, userType, officeLevel);
	}

	@Override
	public BigDecimal getTotalUploadFilesByUser(String status, String uId, String userType, String officeLevel) {
		return commonDao.getTotalUploadFilesByUser(status, uId, userType, officeLevel);
	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneDistricts(String officeLevel, String userType,
			String uId) {
		return commonDao.getAllFilesStatusOneByOneDistricts(officeLevel, userType, uId);
	}


	@Override
	public ArrayList<DocumentUploaded> getUploadFileDataByFromDateAndToDate(String district, String subdDistrict,
			String fromDate, String toDate) {
		return commonDao.getUploadFileDataByFromDateAndToDate(district, subdDistrict, fromDate, toDate);
	}

	@Override
	public void saveRegisterFileAgain(Register register) {
		commonDao.saveRegisterFileAgain(register);
	}

	@Override
	public ArrayList<Register> returnFileDataByParam(ArrayList<String> params) {
		return commonDao.returnFileDataByParam(params);
	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistricts(String officeLevel, String userType,
			String uId, boolean rights) {

		return commonDao.getAllFilesStatusOneByOneSubDistricts(officeLevel, userType, uId, rights);
	}
	
	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistrictsForUploadUser(String officeLevel, String userType,
			String uId, boolean rights){
		return commonDao.getAllFilesStatusOneByOneSubDistrictsForUploadUser(officeLevel, userType, uId, rights);
	}

	@Override
	public ArrayList<Map<String, String>> getAllDistrictsWithInformation(String uId, String status, String district,
			String subDistrict, String userType, String officeLevel) {
		return commonDao.getAllDistrictsWithInformation(uId, status, district, subDistrict, userType, officeLevel);
	}


	@Override
	public ArrayList<Register> retrieveAllFileRecords(String district, String subDistrict) {
		return commonDao.retrieveAllFileRecords(district, subDistrict);
	}

	// create By Ankush
	@Override
	public String savePdfFileIntoDB(MultipartFile pdfFile, String fileName, String district, String subDistrict,
			Integer currentRequest) {

		return commonDao.savePdfFileIntoDB(pdfFile, fileName, district, subDistrict, currentRequest);
	}



	@Override
	public boolean insertOrUpdateRecordData(String name, Balod balod, boolean b, String TempLocation) {
		String filePath = null;
		if (!b) {
			if (commonDao.isRecordExists(balod.getFileId(), balod.getDistrict(), "fileId"))
				return false;
			filePath = utils.generateFileLocation(name);
			balod.setLocation(filePath);
			balod.setUploadDate(Utils.getDate());
		}

		File source = new File(TempLocation + ".pdf");
		File destination;
		//do {
		 destination = new File(filePath + balod.getFileId() + ".pdf");
		//}
		///while(!destination.exists());
		
		if (source != null) {
			do {
			source.renameTo(destination);
			}
			while(!destination.exists());
		}
		/*
		 * if (file != null) { try { if (!b) {
		 * Files.write(Paths.get(keys.getRepository() + balod.getFileId() + ".pdf"),
		 * file.getBytes()); fileUtils.addAttributes(keys.getRepository(), balod);
		 * 
		 * } else { Files.write(Paths.get(keys.getRepository() + balod.getFileId() +
		 * "-1.pdf"), file.getBytes());
		 * 
		 * new File(balod.getLocation() + balod.getFileId() + ".pdf") .renameTo(new
		 * File(keys.getRepository() + balod.getFileId() + ".pdf"));
		 * 
		 * fileUtils.mergeFiles(keys.getRepository() + balod.getFileId() + ".pdf",
		 * keys.getRepository() + balod.getFileId() + "-1.pdf", balod.getLocation() +
		 * balod.getFileId() + ".pdf"); } } catch (Exception e) { e.printStackTrace(); }
		 * }
		 */
		// For Page Count in File
		int count = FileUtils.pageCount(balod.getFileId() + ".pdf", filePath);
		balod.setTotalPage(count);
		balod.setPartyName1(removeLastCommas(balod.getPartyName1()));
		balod.setPartyName1Hindi(removeLastCommas(balod.getPartyName1Hindi()));
		balod.setRelativeType1(removeLastCommas(balod.getRelativeType1()));
		balod.setRelativeName1(removeLastCommas(balod.getRelativeName1()));
		balod.setRelativeName1Hindi(removeLastCommas(balod.getRelativeName1Hindi()));
		balod.setPanNo1(removeLastCommas(balod.getPanNo1()));
		balod.setSex1(removeLastCommas(balod.getSex1()));
		balod.setCaste1(removeLastCommas(balod.getCaste1()));
		balod.setAddress1(removeLastCommas(balod.getAddress1()));
		/* balod.setAddress1Hindi(removeLastCommas(balod.getAddress1Hindi())); */

		balod.setPartyName2(removeLastCommas(balod.getPartyName2()));
		balod.setPartyName2Hindi(removeLastCommas(balod.getPartyName2Hindi()));
		balod.setRelativeType2(removeLastCommas(balod.getRelativeType2()));
		balod.setRelativeName2(removeLastCommas(balod.getRelativeName2()));
		balod.setRelativeName2Hindi(removeLastCommas(balod.getRelativeName2Hindi()));
		balod.setPanNo2(removeLastCommas(balod.getPanNo2()));
		balod.setSex2(removeLastCommas(balod.getSex2()));
		balod.setCaste2(removeLastCommas(balod.getCaste2()));
		balod.setAddress2(removeLastCommas(balod.getAddress2()));
		/* balod.setAddress2Hindi(removeLastCommas(balod.getAddress2Hindi())); */

		//update by ankush ==>> change status
		balod.setStatus("NP");
		balod.setComments("-");
		balod.setReasons("-");
		balod.setVerifiedBy("-");
		balod.setVerifiedDate("-");
		balod.setAddress1Hindi("ना");
		balod.setAddress2Hindi("ना");
		if (balod.getDistrict().equals("Balod")) {
			Balod copybean = new Balod();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(balod);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}

		} else if (balod.getDistrict().equals("BalodaBazar")) {
			BalodaBazar copybean = new BalodaBazar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Bastar")) {
			Bastar copybean = new Bastar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Bemetara")) {
			Bemetara copybean = new Bemetara();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Bilaspur")) {
			Bilaspur copybean = new Bilaspur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Dantewada")) {
			Dantewada copybean = new Dantewada();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Dhamtari")) {
			Dhamtari copybean = new Dhamtari();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Durg")) {
			Durg copybean = new Durg();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Gariyaband")) {
			Gariyaband copybean = new Gariyaband();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("JanjgirChampa")) {
			JanjgirChampa copybean = new JanjgirChampa();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Jashpur")) {
			Jashpur copybean = new Jashpur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Kanker")) {
			Kanker copybean = new Kanker();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Kawardha")) {
			Kawardha copybean = new Kawardha();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Korba")) {
			Korba copybean = new Korba();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Koriya")) {
			Koriya copybean = new Koriya();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Mahasamund")) {
			Mahasamund copybean = new Mahasamund();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Mungeli")) {
			Mungeli copybean = new Mungeli();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Raigarh")) {
			Raigarh copybean = new Raigarh();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Raipur")) {
			Raipur copybean = new Raipur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Rajnandgaon")) {
			Rajnandgaon copybean = new Rajnandgaon();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		} else if (balod.getDistrict().equals("Sarguja")) {
			Sarguja copybean = new Sarguja();
			try {
				BeanUtils.copyProperties(copybean, balod);
				commonDao.insertOrUpdateRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		}
		return true;
	}

	@Override
	public String getTempLocation(String fileId, String column) {
		return commonDao.getTempLocation(fileId, column);
	}

	public String removeLastCommas(String data) {

		while (data.contains(",,"))
			data = data.replaceAll(",,", ",");

		char firstChar = data.charAt(0);

		if (firstChar == ',')
			data = data.substring(1);

		char lastChar = data.charAt(data.length() - 1);
		if (lastChar == ',')
			data = data.substring(0, data.length() - 1);
		return data;
	}

	// create by ankush 19-11-2021
	// api-->> dataEntry bulkupload
	@Override
	public boolean isFileExists(String district, String subDistrict, String fileId) {
		return commonDao.isFileExists(district, subDistrict, fileId);
	}

	@Override
	public boolean isFileExistForDataEntry(String district, String subDistrict, String fileId) {
		return commonDao.isFileExistForDataEntry(district, subDistrict, fileId);
	}


	@Override
	public void saveDataForDataEntry(DataEntry dataEntry) {
		commonDao.saveDataForDataEntry(dataEntry);
	}

	
	@Override
	public ArrayList<UploadUsers> getALLUploadUser() {
		return commonDao.getALLUploadUser();

	}

	@Override
	public int getUploadUserDiable(String user) {
		return commonDao.getUploadUserDisable(user);

	}

	@Override
	public ArrayList<UploadUsers> getUplodUserDistrict(String district, String user) {
		return commonDao.getUploadUserDistrict(district, user);

	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(String officeLevel,
			String userType, String uId) {
		return commonDao.getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(officeLevel, userType, uId);
	}

	@Override
	public String getVerifyUserHelp(String help, String key, String value, String uId) {
		return commonDao.getVerifyUserHelp(help, key, value, uId);
	}

	@Override
	public List<Logs> generateLogsReportByUserId(String userId) {
		return commonDao.generateLogsReportByUserId(userId);
	}

	@Override
	public List<Logs> generateLogsReportByDocno(String userId, String docno) {
		return commonDao.generateLogsReportByDocno(userId, docno);
	}

	@Override
	public void deleteFileByFileIdAndDistrict(String son, String district) {
		commonDao.deleteFileByFileIdAndDistrict(son, district);
	}

	@Override
	public List<UploadLog> generateLogsReportByUserIdForDataEntry(String userId) {
		return commonDao.generateLogsReportByUserIdForDataEntry(userId);
	}

	

	@Override
	public List<VerifyLog> generateLogsReportByUserIdForTesting(String userId) {
		return commonDao.generateLogsReportByUserIdForTesting(userId);
		
	}

	@Override
	public List<VerifyLog> generateLogsReportByDocNoForTesting(String userId, String docno) {
		return commonDao.generateLogsReportByDocNoForTesting(userId,docno);
		
	}

	@Override
	public List<UpdateTrackLogs> generateLogsReportByUserIdForTestingUpdate(String userId) {
		return commonDao.generateLogsReportByUserIdForTestingUpdate(userId);
	}

	@Override
	public void deleteVolumeFromRegister(String sno) {
		 commonDao.deleteVolumeFromRegister(sno);
	}
	@Override
	public CommonModal getSnoFromFileId(String fileId,String district,String  subDistrict) {
		return commonDao.getSnoFromFileId(fileId,district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesOneByOneSubDistrictByUserId(String officeLevel, String userType,
			String uId, boolean rights) {
		return commonDao.getAllFilesOneByOneSubDistrictByUserId(officeLevel, userType, uId, rights);
	}

	@Override
	public List<Map<String, String>> getUserWorkReport(String district, String subDistrict, String userId) {
	   return commonDao.getUserWorkReport(district,subDistrict,userId);
		
	}

	

	@Override
	public List<Map<String, String>> getUserWorkReportWithDate(String district, String subDistrict,
			String date) {
		   return commonDao.getUserWorkReportWithDate(district,subDistrict,date);
	}

	@Override
	public void splitPdfFile(FileInputStream fileInputStream, OutputStream outputStream1, int i, int j) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getFileIdBySno(int parseInt, String subDistrict, String district) {
		
		return commonDao.getFileIdBySno(parseInt,subDistrict,district);
	}

	@Override
	public List<Map<String, String>> getTotalWorkReport(String district, String subDistrict, String[] userId,
			String date) {
		
		   return commonDao.getTotalWorkReport(district,subDistrict,userId,date);
	}

	@Override
	public List<Map<String, String>> getMonthlyWorkReport(String district, String subDistrict, String[] userId,
			String fromDate, String lastDayofMonth) {
		
		return commonDao.getMonthlyWorkReport(district,subDistrict,userId,fromDate,lastDayofMonth);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status) {
		return commonDao.getAllApprovedDistrictsWithInformation(uId, status);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict) {
		return commonDao.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getAllRejectedDistrictsWithInformation(String uId, String status,
			String district, String subDistrict) {
		return commonDao.getAllRejectedDistrictsWithInformation(uId, status, district, subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getAllApprovedDistrictsWithInformationByUser(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel) {
		return commonDao.getAllApprovedDistrictsWithInformationByUser(uId, status, district, subDistrict, userType,
				officeLevel);
	}

	@Override
	public ArrayList<Map<String, String>> getAllRejectedDistrictsWithInformationByUser(String uId, String status) {
		return commonDao.getAllRejectedDistrictsWithInformationByUser(uId, status);
	}

	@Override
	public ArrayList<Map<String, String>> getAllDistrictsWithInformationByUser(String uId, String status,
			String district, String subDistrict, String userType, String officeLevel) {
		return commonDao.getAllDistrictsWithInformationByUser(uId, status, district, subDistrict, userType,
				officeLevel);
	}

	@Override
	public int getUploadUserDiableDataEntry(String user) {
		return commonDao.getUploadUserDiableDataEntry(user);
	}

	@Override
	public int getUploadUserUnableDataEntry(String user) {
		return commonDao.getUploadUserUnableDataEntry(user);
	}

	@Override
	public ArrayList<Map<String, String>> getAllFilesStatusOneByOneDistrictsForUploadUser(String officeLevel,
			String userType, String uId) {
		return commonDao.getAllFilesStatusOneByOneDistrictsForUploadUser(officeLevel, userType, uId);
	}

	@Override
	public List<String>  getLotsByDistrict(String district) {
		return commonDao.getLotsByDistrict(district);
		
	}

	@Override
	public BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId) {
		return commonDao.getAllFilesDistricts(officeLevel, userType, uId);
	}

	@Override
	public long getTotalUploadedInSubDistrict(String district, String subDistrict, boolean withDataEntry) {
		return commonDao.getTotalUploadedInSubDistrict(district, subDistrict, withDataEntry);
	}

	@Override
	public long getTotalNeelQCCount(String district, String subDistrict) {

		return commonDao.getTotalNeelQCCount(district, subDistrict);
	}

	@Override
	public long getTotalIGRSQCCount(String district, String subDistrict) {
		return commonDao.getTotalIGRSQCCount(district, subDistrict);
	}
	

	@Override
	public String replacePdfIntoMainDB(MultipartFile pdfFile, String fileName, String district, String subDistrict,
			Integer currentRequest) throws IOException {
		return commonDao.replacePdfIntoMainDB(pdfFile,fileName,district,subDistrict);
	}

	@Override
	public List<CommonModal> getAllPendingFilesClient(String district, String subDistrict) {
		return commonDao.getAllPendingFilesClient(district,subDistrict);
	}

	@Override
	public BigInteger getCountStatusFilesOfSubDistrict(String subDistrict, String string, String district,
			String string2, String string3) {
		return commonDao.getCountStatusFilesOfSubDistrict(subDistrict, string, district, string2, string3);
	}

	@Override
	public List<String> getDateBaseOnDistrictandSubdistrictIfVolumeIsNotPresent(String district,
			String subDistrict) {
		List<String> optionalOfListOfYear = commonDao
				.getDateBaseOnDistrictandSubdistrictIfVolumeIsNotPresent(district, subDistrict);

		return optionalOfListOfYear;

	}

	@Override
	public List<VolumeSequenceData> getAllDataFromVolumeSequenceBasedOnDistrictAndSubDistrict(String district, String subDistrict) {
		List<VolumeSequenceData> optionalOfListOfCommanModal = commonDao
				.getAllDataFromVolumeSequenceBasedOnDistrictAndSubDistrict(district, subDistrict);

		return optionalOfListOfCommanModal;
	}

	@Override
	public List<CommonModal> getDataBasedOnYearDistrictAndSubDistrict(String district, String subDistrict,
			String to) {

	
		
		List<CommonModal> optionalOfListOfCommanModal = commonDao
				.getDataBasedOnYearDistrictAndSubDistrict(district, subDistrict, to);

		return optionalOfListOfCommanModal;

	}
	
	@Override
	public List<CommonModal> getDataBasedOnYearDistrictAndSubDistrict(String district, String subDistrict,
			String from,String to) {

	
		
		List<CommonModal> optionalOfListOfCommanModal = commonDao
				.getDataBasedOnYearDistrictAndSubDistrict(district, subDistrict, from,to);

		return optionalOfListOfCommanModal;

	}

	@Override
	public List<String> getUploadedVolumes(String district, String subDistrict) {
		return commonDao.getUploadedVolumes(district, subDistrict);
	}

	@Override
	public boolean isVolumeExistsInVolumeSequence(String district, String subdistrict, String volumeNo) {
	return  commonDao.isVolumeExistsInVolumeSequence(district,subdistrict,volumeNo);
		
	}

	@Override
	public List<Map<String, String>> getCountFileClientMonthWise(ArrayList<String> users, String subDistrict,
			String district, String firstDate, String secondDate ,String totalApproveIGRS,String uid ) {
		
		return commonDao.getCountFileClientMonthWise(users,subDistrict,district,firstDate,secondDate,totalApproveIGRS,uid);
	}

	@Override
	public List<Map<String, String>> getCountFileClientForSrOnly(String uId, String subDistrict, String district,
			String firstDate, String secondDate) {
		return commonDao.getCountFileClientForSrOnly(uId,subDistrict,district,firstDate,secondDate);
	}

	@Override
	public ArrayList<Map<String, String>> getTotalUploadedFilesBetweenDates(String district, String subDistrict, String startDate,
			String currentDate) {
		
		return commonDao.getTotalUploadedFilesBetweenDates(district,subDistrict,startDate,currentDate);
	}

	@Override
	public List<Map<String, String>> getFileCountBetweenDates(String firstDate, String secondDate,
			ArrayList<String> allDistricts, ArrayList<String> allSubDistrict) {
		return commonDao.getFileCountBetweenDates(firstDate,secondDate,allDistricts,allSubDistrict);
	}

	@Override
	public Double getApproveCountByDistrictSubDistrictAndDates(String firstDate, String secondDate, String district,
			String subDistrict) {
		
		return commonDao.getApproveCountByDistrictSubDistrictAndDates(firstDate,secondDate,district,subDistrict);
	}

	@Override
	public ArrayList<Map<String, String>> getTotalUploadedFilesBetweenDates(String district, String startDate,
			String currentDate) {
		
		return commonDao.getTotalUploadedFilesBetweenDates(district,startDate,currentDate);
	}

	@Override
	public List<Map<String, String>> getFileCountBetweenDates(String firstDate, String secondDate,
			ArrayList<String> allDistricts, String uId) {
		return commonDao.getFileCountBetweenDates(firstDate,secondDate,allDistricts,uId);
	}

	@Override
	public ArrayList<Map<String, String>> getAllMissingPDFOneByOneSubDistricts(String officeLevel,
			List<String> district) {
		// TODO Auto-generated method stub
		return commonDao.getAllMissingPDFOneByOneSubDistricts(officeLevel,district);
	}

	

}
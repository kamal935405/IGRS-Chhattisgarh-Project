package com.verify.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

import com.ak.beans.UserVerifyBean;
import com.ak.modals.CommonModal;
import com.ak.modals.DocumentReject;
import com.verify.modals.DataVerifyRejectTrack;
import com.verify.modals.LotsAccessBean;
import com.verify.modals.QCUserDistrict;
import com.verify.modals.UpdateTrackLogs;
import com.verify.modals.VendorUpdateTrackLogs;
import com.verify.modals.VendorVerifyLog;
import com.verify.modals.VerifyLog;
import com.verify.modals.VerifyUsers;
import com.verify.repository.DataVerifyRejectTrackRepository;
import com.verify.repository.LotsRepo;
import com.verify.repository.QCUserDistrictRepository;
import com.verify.repository.UpdateTrackLogRepository;
import com.verify.repository.VendorUpdateTrackRepository;
import com.verify.repository.VendorVerifyLogRepo;
import com.verify.repository.VerifyLogRepository;
import com.verify.repository.VerifyUsersRepository;

@Service("DataVerifyUserService")
@EnableTransactionManagement
@Transactional
public class DataVerifyUserServiceImpl implements DataVerifyUserService {

	@Autowired
	private VerifyUsersRepository verifyUsersRepository;

	@Autowired
	private QCUserDistrictRepository qCUserDistrictRepository;

	@Autowired
	private VerifyLogRepository verifyLogRepository;

	@Autowired
	private UpdateTrackLogRepository updateTrackLogRepository;

	@Autowired
	private DataVerifyRejectTrackRepository dataVerifyRejectTrackRepository;

	@Autowired
	private LotsRepo lotsRepo;

	@Autowired
	private VendorUpdateTrackRepository vendorUpdate;

	@Autowired
	private VendorVerifyLogRepo vendorVerifyLogRepo;

	@Override
	public List<VerifyUsers> getAllVerifyUser() {
		return verifyUsersRepository.findAll();
	}

	@Override
	public boolean isQCUserIdExists(String userId) {
		Boolean exist = verifyUsersRepository.existsByUserId(userId);
		return exist;
	}

	@Override
	public void insertOrUpdateUser(VerifyUsers qCUser) {

		// remove blank or null from district
		List<String> districts = qCUser.getDistrict().stream().filter(Objects::nonNull)
				.filter(e -> (!e.isEmpty()) || (!e.equalsIgnoreCase("null"))).collect(Collectors.toList());

		qCUser.setDistrict(new ArrayList<>(districts));
		// remove district in subDistrict
		List<String> subDistrictList = qCUser.getSubDistrict().stream().filter(Objects::nonNull)
				.map(e -> e.contains("(") ? e.substring(0, e.lastIndexOf("(")) : e).collect(Collectors.toList());

		// only sub-district
		qCUser.setSubDistrict(new ArrayList<>(subDistrictList));

		verifyUsersRepository.save(qCUser);
	}

	@Override
	public void insertOrUpdateQCUserDistrict(QCUserDistrict qCUserDistrict) {
		qCUserDistrictRepository.save(qCUserDistrict);
	}

	@Override
	public void insertVerifyLogs(String userId, String activity, String fileId, HttpServletRequest request) {
		VerifyLog log = new VerifyLog(userId, activity, request);
		log.setFileId(fileId);
		verifyLogRepository.save(log);
	}

	@Override
	public void deleteVerifyUser(String userId, boolean disable) {
		verifyUsersRepository.disableUserId(userId, disable);
	}

	@Override
	public List<?> retrieveLogsAsLimitForQC(String user1, int i) {

		VerifyUsers findByUserId = verifyUsersRepository.findByUserId(user1);

		if (findByUserId.isVendor()
				|| (findByUserId.getVendorId() != null && !findByUserId.getVendorId().equalsIgnoreCase("root"))) {

			List<VendorVerifyLog> vendorVerifyLogs = vendorVerifyLogRepo.findTop500ByUserId(user1);

			return vendorVerifyLogs;

		}
		return verifyLogRepository.findTop500ByUserId(user1);
	}

	@Override
	public List<?> retrieveLogsByDateForQcUser(String userId, String fromDate, String toDate) {
		VerifyUsers findByUserId = verifyUsersRepository.findByUserId(userId);

		if (findByUserId.isVendor()
				|| (findByUserId.getVendorId() != null && !findByUserId.getVendorId().equalsIgnoreCase("root"))) {

			List<VendorVerifyLog> vendorVerifyLogs = vendorVerifyLogRepo.findAllByUserIdAndFromDate(userId, fromDate,
					toDate);
			return vendorVerifyLogs;

		}
		return verifyLogRepository.findAllByUserIdAndFromDateAndToDate(userId, fromDate, toDate);

	}

	@Override
	public ArrayList<String> getAllDistricts(String uId) {
		return qCUserDistrictRepository.findAllDistrictByUserId(uId);
	}

	@Override
	public List<?> retrieveUpdateLogsByDateForQcUser(String userId, String fromDate, String toDate) {
		VerifyUsers findByUserId = verifyUsersRepository.findByUserId(userId);

		if (findByUserId.isVendor()
				|| (findByUserId.getVendorId() != null && !findByUserId.getVendorId().equalsIgnoreCase("root"))) {

			List<VendorUpdateTrackLogs> vendorVerifyLogs = vendorUpdate.findAllByUserIdAndFromDate(userId, fromDate,
					toDate);
			return vendorVerifyLogs;

		}

		return updateTrackLogRepository.findAllByUserIdAndFromDateAndToDate(userId, fromDate, toDate);
	}

	@Override
	public List<Map<String, String>> getVerifyUserDetails(String district, String subDistrict, String userId) {
		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		if (userId.contains("(")) {
			userId = userId.substring(0, userId.lastIndexOf("("));
		}

		String userIdLike = "%" + userId + "%";
		String districtLike = "%" + district + "%";
		String subDistrictLike = "%" + subDistrict + "%";
		List<VerifyLog> list = verifyLogRepository.findVerifyLogByActivity(userIdLike, districtLike, subDistrictLike);

		// getAll date
		ArrayList<String> dateList = new ArrayList<>();
		for (VerifyLog data : list) {
			if (data.getActivity().contains("Rejected by") || data.getActivity().contains("Approve by")) {
				String verifiedDate = data.getDate();
				if (!dateList.contains(verifiedDate)) {
					dateList.add(verifiedDate);
				}
			}
		}

		List<Map<String, String>> allData = new ArrayList<Map<String, String>>();

		for (String date : dateList) {
			int neelApprove = 0;
			int neelReject = 0;
			Map<String, String> map = new HashMap<>();
			for (VerifyLog data : list) {
				String verifiedDate = data.getDate();
				if (date.equalsIgnoreCase(verifiedDate))
					if (data.getActivity().contains("Approve by"))
						neelApprove++;
					else if (data.getActivity().contains("Rejected by"))
						neelReject++;

			}

			map.put("neelApprove", String.valueOf(neelApprove));
			map.put("neelReject", String.valueOf(neelReject));
			map.put("date", date);
			allData.add(map);
		}

		return allData;
	}

	@Override
	public String getSubDistrictOfVerifyUserByUId(String userId) {
		return qCUserDistrictRepository.findSubDistrictByUserId(userId);
	}

	@Override
	public boolean checkIncorrectDataPermission(String userId) {
		return verifyUsersRepository.findIncorrectDataByUserId(userId);
	}

	@Override
	public Long verifyUserWorkPerDay(String district, String timeStamp, String subDistrict, String userId) {

		String districtLike = "%" + district + "%";
		String subDistrictLike = "%" + subDistrict + "%";
		String approveLike = "%Approve%";
		String rejectLike = "%Reject%";

		return verifyLogRepository.countByUserIdAndActivityAndDate(userId, districtLike, subDistrictLike, timeStamp,
				approveLike, rejectLike);
	}

	@Override
	public VerifyUsers verifyUserDetail(int sno) {
		return verifyUsersRepository.findBySno(sno);
	}

	@Override
	public Object getQCUserBean(String userId) {
		UserVerifyBean uBean = new UserVerifyBean();
		VerifyUsers user = verifyUsersRepository.findByUserId(userId);
		uBean.setUserId(user.getUserId());
		uBean.setUserType(user.getUserType());
		return uBean;
	}

	@Override
	public String getUploadHelp(String help, String key, String value, String userId) {
		String helpBox = "", q = "error";

		if (help.equals("getUser")) {
			for (String subDistrict : value.split(",")) {
				String[] subDistricts = subDistrict.split("\\(");
				// Update BY Mitesh 23082022
				List<VerifyUsers> vUsers = verifyUsersRepository.findBySubDistrictContaining(subDistricts[0]);
				List<String> list = vUsers.stream().filter(
						f -> f.getSubDistrict().stream().allMatch(p -> p.split("\\(")[0].equals(subDistricts[0])))
						.map(f -> f.getUserId()).collect(Collectors.toList());
				Collections.sort(list);
				for (Iterator<String> it = list.iterator(); it.hasNext();) {
					helpBox = helpBox + (String) it.next() + "(" + subDistricts[0] + ")<@>";
				}
			}
			return helpBox;
		} else if (help.equals("getSubDistrict")) {

			String subDistrict = "";
			List<String> list = qCUserDistrictRepository.findAllSubDistrictByDistrictAndUserId(value, userId);
			for (String subDistrict1 : list) {
				subDistrict = subDistrict + subDistrict1 + "<@>";
			}
			return subDistrict;
		}

		return q;

	}

	@Override
	public String authQCUser(String userId, String password) {
		VerifyUsers verifyUser = verifyUsersRepository.findByUserIdAndPassword(userId, password);
		if (!verifyUser.isDisable())
			return "Disabled";
		else
			return "Success";
	}

	@Override
	public List<UpdateTrackLogs> retrieveUpdateLogsByDocForQcUser(String district, String subDistrict, String fileId) {
		subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		// Misssing " order by sno desc";
		return updateTrackLogRepository.findByDistrictAndSubDistrictAndFileIdOrderBySnoDesc(district, subDistrict,
				fileId);

	}

	@Override
	public List<?> retrieveUpdateLogsAsLimitForQC(String userId, int i) {

		VerifyUsers findByUserId = verifyUsersRepository.findByUserId(userId);

		if (findByUserId.isVendor()
				|| (findByUserId.getVendorId() != null && !findByUserId.getVendorId().equalsIgnoreCase("root")))

		{

			List<VendorUpdateTrackLogs> updateTrackLogs = vendorUpdate.findTop200ByUserId(userId);
			return updateTrackLogs;
		}

		List<UpdateTrackLogs> findTop200ByUserId = updateTrackLogRepository.findTop200ByUserId(userId);
		return findTop200ByUserId;

	}

	@Override
	public void deleteUserbyId(String userId) {
		verifyUsersRepository.deleteByUserId(userId);
		//delete from district table
		qCUserDistrictRepository.deleteByUserId(userId);
	}

	@Override
	public void setIncorrectDataPermission(boolean incorrectData, String userId) {
		verifyUsersRepository.updateIncorrectDataPermission(incorrectData, userId);
	}

	@Override
	public ArrayList<VerifyLog> retrieveLogsByDocForQcUser(String district, String subDistrict, String fileId) {

		String SubDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		ArrayList<VerifyLog> logs = new ArrayList<VerifyLog>();
		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		String fileIdLike = "%" + fileId + "%";
		String districtLike = "%" + district + "%";
		String subDistrictLike = "%" + SubDistrict + "%";
		List<VerifyLog> list = verifyLogRepository.findVerifyLogByActivityAndFileId(fileIdLike, districtLike,
				subDistrictLike);

		for (Iterator<VerifyLog> it = list.iterator(); it.hasNext();)
			logs.add(it.next());

		return logs;
	}

	@Override
	public void deleteUserFromQcUserDistrict(String userId) {
		qCUserDistrictRepository.deleteByUserId(userId);
	}

	@Override
	public <S extends CommonModal> void trackUpdateColumn(S entity, S oldEntity, String userId) {

		// remove extra coma's from old values
		Field[] declaredFields1 = oldEntity.getClass().getDeclaredFields();

		for (Field field : declaredFields1) {
			field.setAccessible(true);
			if (!(field.getType().isAssignableFrom(String.class)))
				continue;

			String name = field.getName();

			String defaultValue = name.contains("Hindi") ? "??" : "NA";
			/* String defaultValue = " "; */

			try {
				field.set(oldEntity,
						removeExtraComa(field.get(oldEntity) != null ? (String) field.get(oldEntity) : defaultValue));
			} catch (IllegalArgumentException e) {
				e.printStackTrace();
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			}

		}

		// track update
		String activity = "";
		Field[] declaredFields = entity.getClass().getDeclaredFields();

		int newParty1Count = 0;
		int newParty2Count = 0;
		// add new Party count logic
		newParty1Count = entity.getPartyName1().split(",").length - oldEntity.getPartyName1().split(",").length;
		newParty2Count = entity.getPartyName2().split(",").length - oldEntity.getPartyName2().split(",").length;

		// track update logic
		for (Field field : declaredFields) {

			field.setAccessible(true);
			if (!(field.getType().isAssignableFrom(String.class)))
				continue;
			String name = field.getName();

			if (name.equalsIgnoreCase("page") || name.equalsIgnoreCase("fromRegistrationDate")
					|| name.equalsIgnoreCase("toRegistrationDate") || name.equalsIgnoreCase("trackUpdateRequest")) {
				continue;
			}
			try {
				Field oldField = oldEntity.getClass().getDeclaredField(name);
				oldField.setAccessible(true);
				String newValue = (String) field.get(entity);
				String oldValue = (String) oldField.get(oldEntity);

				if (name.contains("1")) {
					// execute for party-2 details
					if (name.contains("address") && name.contains("Hindi"))
						// skip these column for party-1
						continue;

					String[] newValuesArray = newValue.split(",");

					for (int i = 0; i < newValuesArray.length - newParty1Count; i++) {

						String oldValue1 = getValueFromArray(oldValue.split(","), i, name.contains("Hindi")).trim();
						activity = newValuesArray[i].trim().equalsIgnoreCase(oldValue1.trim()) ? activity
								: activity + " " + name + "_" + i + " : " + oldValue1.trim() + " => "
										+ newValuesArray[i] + "@";
					}
				}

				else if (name.contains("2")) {
					// execute for party-2 details
					if (name.contains("address") && name.contains("Hindi"))
						// skip these column for party-2
						continue;

					String[] newValuesArray = newValue.split(",");

					for (int i = 0; i < newValuesArray.length - newParty2Count; i++) {

						String oldValue1 = getValueFromArray(oldValue.split(","), i, name.contains("Hindi")).trim();
						activity = newValuesArray[i].trim().equalsIgnoreCase(oldValue1.trim()) ? activity
								: activity + " " + name + "_" + i + " : " + oldValue1.trim() + " => "
										+ newValuesArray[i] + "@";
					}
				} else {
					if (name.contains("verified") || name.contains("status") || name.equalsIgnoreCase("page")
							|| name.equalsIgnoreCase("mobileVerifyUserId"))
						// skip these column
						continue;
					else
						// execute for deed details and property details
						activity = newValue.trim().equalsIgnoreCase(oldValue.trim()) ? activity
								: activity + " " + name + " : " + oldValue.trim() + " => " + newValue.trim() + "@";
				}

			} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
				e.printStackTrace();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		} // stop loop

		// save update track log's
		if (activity.length() > 1) {
			UpdateTrackLogs logs = new UpdateTrackLogs();
			logs.setFileId(entity.getFileId());
			logs.setUserId(userId);

			String tempActivity = " Add new Party Details, ";
			if (newParty1Count > 0)
				tempActivity += " Party-1 => " + newParty1Count + ", ";
			if (newParty2Count > 0)
				tempActivity += " Party-2 => " + newParty2Count;

			if (newParty1Count > 0 || newParty2Count > 0)
				logs.setActivity("Update Column :: " + activity + tempActivity);
			else
				logs.setActivity("Update Column :: " + activity);

			logs.setDistrict(entity.getDistrict());
			logs.setSubDistrict(entity.getSubDistrict());
			// save update log into database
			updateTrackLogRepository.save(logs);

		} else if (newParty1Count > 0 || newParty2Count > 0) {
			UpdateTrackLogs logs = new UpdateTrackLogs();
			logs.setFileId(entity.getFileId());
			logs.setUserId(userId);

			String tempActivity = " Add new Party Details, ";
			if (newParty1Count > 0)
				tempActivity += " Party-1 => " + newParty1Count + ", ";
			if (newParty2Count > 0)
				tempActivity += " Party-2 => " + newParty2Count;

			logs.setActivity(tempActivity);

			logs.setDistrict(entity.getDistrict());
			logs.setSubDistrict(entity.getSubDistrict());
			// save update log into database
			updateTrackLogRepository.save(logs);
		}

	}

	// remove extra Coma's create by ankush
	private String removeExtraComa(String value) {

		// remove extra space
		while (value.contains("\\s+"))
			value = value.replaceAll("\\s+", " ");

		// remove extra comma
		while (value.contains(",,"))
			value = value.replaceAll(",,", ",");

		while (value.contains(", ,"))
			value = value.replaceAll(", ,", ",");
		// remove first comma
		value = value.startsWith(",") ? value.substring(1) : value;

		// remove last comma
		value = value.endsWith(",") ? value.substring(0, value.length() - 1) : value;
		return value.trim();
	}

	// create by ankush on 26-04-2022
	// api note get last party details value for update track
	private String getValueFromArray(String[] array, int index, boolean isHindi) {
		try {
			if (array[index].equalsIgnoreCase("@"))
				return getValueFromArray(array, index - 1, isHindi);
			return array[index].trim();
		} catch (ArrayIndexOutOfBoundsException ex) {
			// return isHindi ? "??" : "NA";
			// last value
			return getValueFromArray(array, index - 1, isHindi);
		}
	}

	@Override
	public void saveDataVerifyRejectTrack(DataVerifyRejectTrack data) {
		dataVerifyRejectTrackRepository.save(data);
	}

	@Override
	public void dataVerifyRejectTrack(String[] columnNames, String[] columnsValue, String columnId,
			DocumentReject documentReject) {
		// TODO Auto-generated method stub

	}

	@Override
	public List<VerifyLog> generateLogsReportByUserIdForTesting(String userId) {
		return this.verifyLogRepository.findByUserId(userId);
	}

	@Override
	public List<UpdateTrackLogs> generateLogsReportByUserIdForTestingUpdate(String userId) {
		return this.updateTrackLogRepository.findByUserId(userId);
	}

	@Override
	public List<DataVerifyRejectTrack> findRejectTrackByDistrictAndSubDistrictFileId(String district,
			String subDistrict, String fileId) {
		return this.dataVerifyRejectTrackRepository.findByDistrictAndSubDistrictAndFileId(district, subDistrict,
				fileId);
	}

	@Override
	public void deleteRejectTrack(DataVerifyRejectTrack rejectTrack) {
		this.dataVerifyRejectTrackRepository.delete(rejectTrack);

	}

	@Override
	public List<LotsAccessBean> getLotsByDistrict(String district, String subDistrict) {
		return this.lotsRepo.findLotsNoByDistrictAndSubDistrict(district, subDistrict);
	}

	@Override
	public List<String> getUsersWhereVendorIdIsTrue(String subDistrict, String disrict) {
		List<String> list = verifyUsersRepository.findByDistrictContaining(subDistrict);
		return list;
	}

	@Override
	public String getHelpForVendor(String subDistrict, String ditrict) {
		String[] subdistrict = subDistrict.split("\\(");
		List<String> usersList = verifyUsersRepository.findVendorId(subdistrict[0]);
		List<String> collect = usersList.stream().filter(e -> e != null).filter(e -> !e.equals("root")).distinct()
				.collect(Collectors.toList());
		String res = String.join("<@>", collect);
		return res;
	}

	@Override
	public List<HashMap<String, String>> getVendorUsersLogsByVendorId(String vendorId, String date,
			String subdistrict) {

		String Reject = "Reject";
		String Approve = "Approve";

		List<HashMap<String, String>> mapList = new ArrayList<HashMap<String, String>>();

		VerifyUsers mainVendor = verifyUsersRepository.findByUserId(vendorId);
		List<VerifyUsers> verifyUsers = verifyUsersRepository.findByVendorId(vendorId);
		verifyUsers.add(mainVendor);

		List<VendorVerifyLog> vendorlogsList = null;
		for (VerifyUsers verifyUser : verifyUsers) {
			vendorlogsList = vendorVerifyLogRepo.findBySubDistrictAndMonthAndVendorid(verifyUser.getUserId(), date,
					Reject, Approve);

			List<String> allDates = vendorlogsList.stream().filter(e -> e.getDate() != null).map(e -> e.getDate())

					.distinct().collect(Collectors.toList());

			for (String date1 : allDates) {
				int approve = 0;
				int reject = 0;

				for (VendorVerifyLog vendorVerifyLog : vendorlogsList) {

					if (date1.equalsIgnoreCase(vendorVerifyLog.getDate())) {
						boolean contains = vendorVerifyLog.getActivity().contains("Approve");

						if (contains == true) {
							++approve;
						} else {
							++reject;
						}

					}
				}
				HashMap<String, String> map = new HashMap<String, String>();
				map.put("userId", vendorId);
				map.put("userDate", date1);
				map.put("userApproved", approve + "");
				map.put("userReject", reject + "");
				map.put("userTotal", reject + approve + "");
				mapList.add(map);

			}
		}

		List<HashMap<String, String>> result = new ArrayList<HashMap<String, String>>();
		List<String> dates = mapList.stream().map(e -> e.get("userDate")).distinct().collect(Collectors.toList());
		for (String date2 : dates) {
			int approve = 0;
			int reject = 0;
			for (Iterator<HashMap<String, String>> it =

					mapList.iterator(); it.hasNext();) {
				HashMap<String, String> map = it.next();

				String date3 = map.get("userDate");
				if (date3.equals(date2)) {
					String app = map.get("userApproved");
					String rej = map.get("userReject");
					int parseInt = Integer.parseInt(app);
					int parseInt2 = Integer.parseInt(rej);
					approve = approve + parseInt;
					reject = reject + parseInt2;

				}
			}

			HashMap<String, String> map1 = new HashMap<String, String>();
			map1.put("userId", vendorId);
			map1.put("userDate", date2);
			map1.put("userApproved", approve + "");
			map1.put("userReject", reject + "");
			map1.put("userTotal", reject + approve + "");
			result.add(map1);
		}
		return result;

	}

	@Override
	public void downloadVendorReport(List<HashMap<String, String>> maplist, HttpServletResponse response) {
		HSSFWorkbook hssfWorkbook = new HSSFWorkbook();
		HSSFSheet sheet = hssfWorkbook.createSheet("Vendor Report");

		HSSFFont titleFont = hssfWorkbook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		HSSFFont font = hssfWorkbook.createFont();
		font.setBold(true);
		HSSFCellStyle titleStyle = hssfWorkbook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style = hssfWorkbook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style1 = hssfWorkbook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");

		HSSFRow row = sheet.createRow(3);

		HSSFCell cell_0 = row.createCell(8);
		cell_0.setCellValue("Vendor Report");
		cell_0.setCellStyle(style);

		HSSFRow row_1 = sheet.createRow(4);

		HSSFCell Cell = row_1.createCell(5);
		HSSFCell Cell2 = row_1.createCell(6);
		HSSFCell Cell3 = row_1.createCell(7);
		HSSFCell Cell4 = row_1.createCell(8);
		HSSFCell Cell5 = row_1.createCell(9);

		Cell.setCellValue("Vendor-Id");
		Cell2.setCellValue("Date");
		Cell3.setCellValue("Approve Files");
		Cell4.setCellValue("Reject Files");
		Cell5.setCellValue("Total Files");

		int count = 5;

		for (HashMap<String, String> h : maplist) {

			HSSFRow row_3 = sheet.createRow(count++);

			HSSFCell newCell = row_3.createCell(5);
			newCell.setCellValue(h.get("userId"));

			HSSFCell newCell2 = row_3.createCell(6);
			newCell2.setCellValue(h.get("userDate"));

			HSSFCell newCell3 = row_3.createCell(7);
			newCell3.setCellValue(h.get("userApproved"));

			HSSFCell newCell4 = row_3.createCell(8);
			newCell4.setCellValue(h.get("userReject"));

			HSSFCell newCell5 = row_3.createCell(9);
			newCell5.setCellValue(h.get("userTotal"));

		}

		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			hssfWorkbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=Vendor_report.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			hssfWorkbook.close();
		} catch (IOException e) {

			try {
				hssfWorkbook.close();
			} catch (IOException ioException) {
				ioException.printStackTrace();
			}
			e.printStackTrace();
		}

	}

	@Override
	public List<VerifyLog> getTodayLoginTime() {
		LocalDate today = LocalDate.now();
		String todayDate = (today).format(DateTimeFormatter.ISO_DATE);
		String date = todayDate.split("-")[2] + "-" + todayDate.split("-")[1] + "-" + todayDate.split("-")[0];
		return verifyLogRepository.findLoginTimeByDate("%User Login with UserId%", date);
	}

	@SuppressWarnings("null")
	@Override
	public String getVerifyUserHelp() {
		List<String> findVerifyUsers = verifyUsersRepository.findVerifyUsers();
		String helpBox = "";

		for (Iterator<String> it1 = findVerifyUsers.iterator(); it1.hasNext();) {
			helpBox = helpBox + (String) it1.next() + "<@>";
		}
		return helpBox;

	}

	@Override
	public List<HashMap<String, String>> getVerifyUsersWorkReport(String[] verifyUserid, String date) {

		List<String> asList = Arrays.asList(verifyUserid);
		List<HashMap<String, String>> mapList = new ArrayList<HashMap<String, String>>();
		int approve = 0;
		int reject = 0;

		/*
		 * String allverifyUserid = asList.stream().filter(e -> e !=
		 * null).map(Object::toString).map(e -> "'" + e + "'")
		 * .distinct().collect(Collectors.joining(","));
		 */

		try {
			List<String> list = verifyUsersRepository.findByUserIdsAndMonth(date, asList);
			if (!list.isEmpty()) {
				for (String data : list) {

					if (data.contains("Approve by")) {
						++approve;
					} else if (data.contains("Rejected by")) {
						++reject;
					}

				}

				HashMap<String, String> map = new HashMap<String, String>();
				map.put("Approved", approve + "");
				map.put("Reject", reject + "");
				map.put("Total", reject + approve + "");
				map.put("Month", date);
				mapList.add(map);
			}

		} catch (Exception e) {
			System.out.println(e);

		}
		return mapList;
	}

	@Override
	public boolean checkVerifyUserExist(String verifyUser) {
		return verifyUsersRepository.existsByUserId(verifyUser);
	}

	@Override
	public List<VerifyLog> getTodayLoginTime(List<String> asList) {
		return verifyLogRepository.findVerifyLogByDate(asList);
	}

}

package com.ak.controllers;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Sarguja;
import com.ak.services.BulkUpdateVolumeService;
import com.ak.services.CommonService;
import com.ak.services.DistrictService;
import com.ak.services.MissingDataService;
import com.ak.utils.Utils;
import com.upload.controller.DataEntryController;

@Controller
public class BulkUpdateController {

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private CommonService commonService;

	@Autowired
	private DistrictService districtService;

	@Autowired
	private DataEntryController dataEntryController;

	@Autowired
	private FileController fileController;

	@Autowired
	private MissingDataService missingDataService;

	@Autowired
	private Keys keys;

	@Autowired
	private BulkUpdateVolumeService bulkUpdateVolumeService;

	@RequestMapping(value = "/changeStatus", method = RequestMethod.POST)
	public @ResponseBody String changeStatus(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@RequestParam("fileId") String fileId, @RequestParam("sno") String sno,
			@RequestParam("status") String status, @RequestParam("SubDistrict") String SubDistrict,
			@RequestParam("district") String district, RedirectAttributes flashAttributes) throws IOException {

		bulkUpdateVolumeService.changeStatus(fileId, sno, status, SubDistrict, district);

		return null;

	}

	@RequestMapping(value = "/BulkUpdate", method = RequestMethod.GET)
	public String BulkUpdate(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		
		return "departments/bulkUpdate";
	}

	@RequestMapping(value = "/bulkUpdate", method = RequestMethod.POST)
	public String csvUpload(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district,
			@RequestParam("userId") String userId, RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		String flage = null;

		if (uId == null)
			return "error";

		if (csv.getOriginalFilename().indexOf(".csv") == -1) {
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
			flage = "Select a valid csv file.";
		} else {
			flage = uploadCSV(request, csv, subDistrict, district, userId);
			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All files have been updated successfully.");

			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Files couldn't be updated!");
				else {
					flashAttributes.addFlashAttribute("msg", "All files can't be updated successfully!");
				}
			}

		}
		return "redirect:/BulkUpdate";
	}

	private String uploadCSV(HttpServletRequest request, MultipartFile csv, String subDistrict, String district,
			String userId) throws UnsupportedEncodingException, IOException {

		String uId = modelInitializer.getId(request);
		String flage = "Success";
		String flage1 = "Success";
		String errorFile = "Success";

		StringBuffer errors = new StringBuffer("");
		// District has no sub district condition
		String[] csvHeader = null;
		csvHeader = keys.getBulkUpdateHeader();

		// For Hindi Support
		InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(csv.getBytes()), "UTF8");
		BufferedReader csvReader = new BufferedReader(isr);

		String line = "";
		int countLine = 0;
		boolean invalidLine = false;
		List<Integer> lines = new ArrayList<Integer>();
		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				errorFile = "Failed";
				flage1 = "Failed";
				errors.append("\tDepartment " + subDistrict + " can't be instantiated!");
				break;
			}
			String[] data = line.split(",");
			invalidLine = false;

			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					errorFile = "Failed";
					flage1 = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				}

			}
			// update by ankush 01-12-2021>>remove else
			if (data.length == csvHeader.length) {
				if (countLine == 0) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
							flage = "Failed";
							flage1 = "Failed";
							errorFile = "Failed";
							errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
									+ csvHeader[i].trim() + ".\n");
							invalidLine = true;
						}
					}
					if (invalidLine)
						break outer;
				} else if (countLine > 0) {
					if (!invalidLine) {
						// Check sub-registrar speical code in File-Id
						if (!dataEntryController.matchSubDistrictCode(data[1].trim(),
								subDistrict.substring(0, subDistrict.lastIndexOf("(")), district)) {

							flage = "";
							lines.add(countLine);
							errors.append("Pdf special code is not correct in FileId:" + data[1].trim()
									+ " in Line No.:" + countLine + " !\n");
						} else if (!invalidLine) {
							// for Volume Number Exists
							/*
							 * invalidLine = commonService.isVolumnNumberExists(data[3].trim(), district,
							 * subDistrict.substring(0, subDistrict.lastIndexOf("(")));
							 */
							invalidLine = true;
							if (!invalidLine) {
								flage = "";
								lines.add(countLine);
								errors.append("\tNo Entry for Volume No.:" + data[3].trim() + " in Line No.:"
										+ countLine + " in DB, First Fill in Register(Log) Forms then Upload.\n");
							} else {
								invalidLine = false;
								String subDistrictName = subDistrict.substring(0, subDistrict.lastIndexOf("("));
								// for FileId Exists
								boolean fileIdExists = districtService.isFileIdExists(data[1].trim(), district,
										subDistrictName);

								if (fileIdExists) {
									/*--------------------------------------------Check validation-----------------------------------*/

									for (int i = 0; i < data.length; i++) {

										// Blank for extra
										if (data[i].trim().length() == 0) {
											if (i == 20 || i == 22 || i == 32 || i == 35 || i == 42 || i == 45)
												data[i] = "ना";
											else
												data[i] = "NA";
										}

										if (data[i].trim().indexOf(",") != -1) {
											data[i] = data[i].trim().replace(";", ",");
										}
										int columnHindi[] = { 20, 22, 32, 35, 42, 45 };
										int columnGender[] = { 36, 46 };

										// for Hindi Validation
										for (int j = 0; j < columnHindi.length; j++) {
											if (i == columnHindi[j]) {
												if (!(data[i].equals("NA")) || !(data[i].equals(""))) {
													invalidLine = fileController
															.checkHindiCharacterInHindiColumn(data[i]);
												}

												if (!invalidLine)
													i++;
												else {
													flage = "";
													lines.add(countLine);
													errors.append(
															"\tHindi Meta Data contain English Word/Specical character for Line No.:"
																	+ countLine + " and Column No.:" + i + " and Value:"
																	+ data[i] + ".\n");
												}
											}
										}
										
										if (invalidLine)
											break;
									}

									/*--------------------------------------------Check validation------------------------------------*/
									if (!invalidLine) {
										flage = uploadCSVFiles(userId, data, district, subDistrict, uId, request);
										if (flage.contains("Meta Data")) {
											flage = "";
											lines.add(countLine);
											errors.append("\tLarge Size of MetaData for Line No.:" + countLine
													+ " and FileId.:" + data[1].trim() + ".\n");

										}

									}

								} else {
									flage = "";
									lines.add(countLine);
									errors.append("\tFile id does not exists for Line No.:" + countLine
											+ " and FileId.:" + data[1].trim() + ".\n");

								}

							}
						}

					}
				}
			}

			else {
				flage = "";
				errors.append("\tInvalid Line No.:" + countLine + ".\n");
				lines.add(countLine);
				invalidLine = true;
				errorFile = "Failed";
			}

			if (!flage.equals("Success")) {
				fileController.createFailedFileCSV(errors, request, invalidLine);
				errorFile = "Failed";
			}
			countLine++;

		}
		// update by ankush
		if (!flage1.equals("Success")) {
			fileController.createFailedFileCSV(errors, request, invalidLine);
			errorFile = "Failed";
		}

		return errorFile;

	}

	String uploadCSVFiles(String userId, String[] data, String district, String subDistrict, String uId,
			HttpServletRequest request) {

		CommonModal commonModal = commonService.getSnoFromFileId(data[1], district,
				subDistrict.substring(0, subDistrict.lastIndexOf("(")));

		Balod balod = new Balod();
		for (int i = 0; i < data.length; i++) {
			if (data[i].contains(";")) {
				data[i] = data[i].replaceAll(";", ",");
			}
			if (data[i].trim().equalsIgnoreCase("")) {
				data[i] = "NA";
			}
		}

		balod.setSno(commonModal.getSno());

		balod.setDistrict(district);
		if (subDistrict.indexOf("(") != -1) {
			balod.setSubDistrict(subDistrict.substring(0, subDistrict.lastIndexOf("(")));
		} else {
			balod.setSubDistrict(subDistrict);
		}

		if (!data[50].equals("NA")) {

			if (balod.getStatus() != null) {
				if (!balod.getStatus().equals("A")) {
					balod.setStatus(balod.getStatus());
				}
			} else {
				balod.setStatus(data[50]);
			}
		} else {
			balod.setStatus(commonModal.getStatus());
		}

		balod.setFileId(data[1].trim());

		if (!data[2].equals("NA")) {
			data[2] = fileController.modifyDateFormate(data[2]);
			if (data[2].equals("NA"))
				balod.setUploadDate(Utils.getDate());
			else if (data[2].contains("/"))
				balod.setUploadDate(data[2].replaceAll("/", "-"));
			else
				balod.setUploadDate(data[2]);
		}

		else {
			balod.setUploadDate(commonModal.getUploadDate());

		}

		// update by ankush
		balod.setVolumeNo(data[3].equalsIgnoreCase("NA") ? commonModal.getVolumeNo() : data[3]);
		// balod.setVolumeNo(data[3]);
		if (!data[4].equals("NA")) {
			balod.setBookNo(data[4]);
		} else {
			balod.setBookNo(commonModal.getBookNo());
		}
		if (!data[5].equals("NA")) {
			balod.setDocumentNo(data[5]);
		} else {
			balod.setDocumentNo(commonModal.getDocumentNo());
		}
		if (!data[6].equals("NA")) {
			balod.setPageFrom(data[6]);
		} else {
			balod.setPageFrom(commonModal.getPageFrom());
		}
		if (!data[7].equals("NA")) {
			balod.setPageTo(data[7]);
		} else {
			balod.setPageTo(commonModal.getPageTo());
		}
		if (!data[8].equals("NA")) {
			if (data[8].contains(";"))
				balod.setDateOfRegistration(data[8].replaceAll(";", ""));
			if (data[8] != "NA")
				if (data[8].contains("/"))
					balod.setDateOfRegistration(data[8].replaceAll("/", "-"));
				else
					balod.setDateOfRegistration(data[8]);
			else
				balod.setDateOfRegistration(data[8]);
			data[8] = fileController.modifyDateFormate(data[8]);
		} else {
			balod.setDateOfRegistration(commonModal.getDateOfRegistration());
		}
		if (!data[9].equals("NA")) {
			balod.setDocumentType(data[9]);
		} else {
			balod.setDocumentType(commonModal.getDocumentType());
		}
		if (!data[10].equals("NA")) {
			balod.setRegistrationDistrict(data[10]);
		} else {
			balod.setRegistrationDistrict(commonModal.getRegistrationDistrict());
		}
		if (!data[11].equals("NA")) {
			balod.setSrLocation(data[11]);
		} else {
			balod.setSrLocation(commonModal.getSrLocation());
		}
		if (!data[12].equals("NA")) {
			balod.setRevenueDistrict(data[12]);
		} else {
			balod.setRevenueDistrict(commonModal.getRevenueDistrict());
		}
		if (!data[13].equals("NA")) {
			balod.setMarketValue(data[13]);
		} else {
			balod.setMarketValue(commonModal.getMarketValue());
		}
		if (!data[14].equals("NA")) {
			balod.setSaleValue(data[14]);
		} else {
			balod.setSaleValue(commonModal.getSaleValue());
		}
		if (!data[15].equals("NA")) {
			balod.setStampDuty(data[15]);
		} else {
			balod.setStampDuty(commonModal.getStampDuty());
		}
		if (!data[16].equals("NA")) {
			balod.setRegistrationFee(data[16]);
		} else {
			balod.setRegistrationFee(commonModal.getRegistrationFee());
		}
		if (!data[17].equals("NA")) {
			balod.setTehsil(data[17]);
		} else {
			balod.setTehsil(commonModal.getTehsil());
		}
		if (!data[18].equals("NA")) {
			balod.setAreaType(data[18]);
		} else {
			balod.setAreaType(commonModal.getAreaType());
		}
		if (!data[19].equals("NA")) {
			balod.setVillageName(data[19]);
		} else {
			balod.setVillageName(commonModal.getVillageName());
		}
		if (!data[20].equals("ना")) {
			balod.setVillageNameHindi(data[20]);
		} else {
			balod.setVillageNameHindi(commonModal.getVillageNameHindi());
		}
		if (!data[21].equals("NA")) {
			balod.setWardName(data[21]);
		} else {
			balod.setWardName(commonModal.getWardName());
		}
		if (!data[22].equals("ना")) {
			balod.setWardNameHindi(data[22]);
		} else {
			balod.setWardNameHindi(commonModal.getWardNameHindi());
		}
		if (!data[23].equals("NA")) {
			balod.setAreaName(data[23]);
		} else {
			balod.setAreaName(commonModal.getAreaName());
		}
		if (!data[24].equals("NA")) {
			balod.setHouseNo(data[24]);
		} else {
			balod.setHouseNo(commonModal.getHouseNo());
		}
		if (!data[25].equals("NA")) {
			balod.setHalkaNo(data[25]);
		} else {
			balod.setHalkaNo(commonModal.getHalkaNo());
		}
		if (!data[26].equals("NA")) {
			balod.setVillageCode(data[26]);
		} else {
			balod.setVillageCode(commonModal.getVillageCode());
		}
		if (!data[27].equals("NA")) {
			balod.setKhasraNo(data[27]);
		} else {
			balod.setKhasraNo(commonModal.getKhasraNo());
		}
		if (!data[28].equals("NA")) {
			balod.setArea(data[28]);
		} else {
			balod.setArea(commonModal.getArea());
		}
		if (!data[29].equals("NA")) {
			balod.setAreaUnit(data[29]);
		} else {
			balod.setAreaUnit(commonModal.getAreaUnit());
		}
		if (!data[30].equals("NA")) {
			balod.setPartyType1(data[30]);
		} else {
			balod.setPartyType1(commonModal.getPartyType1());
		}

		// String partyName1 = modelInitializer.translte(data[29], "en", "hi");
		if (!data[31].equals("NA")) {
			balod.setPartyName1(data[31]);
		} else {
			balod.setPartyName1(commonModal.getPartyName1());
		}
		if (!data[32].equals("ना")) {
			balod.setPartyName1Hindi(data[32]);
		} else {
			balod.setPartyName1Hindi(commonModal.getPartyName1Hindi());
		}
		if (!data[33].equals("NA")) {
			balod.setRelativeType1(data[33]);
		} else {
			balod.setRelativeType1(commonModal.getRelativeType1());
		}
		if (!data[34].equals("NA")) {
			balod.setRelativeName1(data[34]);
		} else {
			balod.setRelativeName1(commonModal.getRelativeName1());
		}
		if (!data[35].equals("ना")) {
			balod.setRelativeName1Hindi(data[35]);
		} else {
			balod.setRelativeName1Hindi(commonModal.getRelativeName1Hindi());
		}
		if (!data[36].equals("NA")) {
			balod.setSex1(data[36]);
		} else {
			balod.setSex1(commonModal.getSex1());
		}
		if (!data[37].equals("NA")) {
			balod.setPanNo1(data[37]);
		} else {
			balod.setPanNo1(commonModal.getPanNo1());
		}
		if (!data[38].equals("NA")) {
			balod.setCaste1(data[38]);
		} else {
			balod.setCaste1(commonModal.getCaste1());
		}
		if (!data[39].equals("NA")) {
			balod.setAddress1(data[39]);
		} else {
			balod.setAddress1(commonModal.getAddress1());
		}
		/* balod.setAddress1Hindi(data[40]); */
		if (!data[40].equals("NA")) {
			balod.setPartyType2(data[40]);
		} else {
			balod.setPartyType2(commonModal.getPartyType2());
		}

		// String partyName2 = modelInitializer.translte(data[37], "en", "hi");
		if (!data[41].equals("NA")) {
			balod.setPartyName2(data[41]);
		} else {
			balod.setPartyName2(commonModal.getPartyName2());
		}
		if (!data[42].equals("ना")) {
			balod.setPartyName2Hindi(data[42]);
		} else {
			balod.setPartyName2Hindi(commonModal.getPartyName2Hindi());
		}
		if (!data[43].equals("NA")) {

			balod.setRelativeType2(data[43]);
		} else {
			balod.setRelativeType2(commonModal.getRelativeType2());
		}
		if (!data[44].equals("NA")) {

			balod.setRelativeName2(data[44]);
		} else {
			balod.setRelativeName2(commonModal.getRelativeName2());
		}
		if (!data[45].equals("ना")) {
			balod.setRelativeName2Hindi(data[45]);
		} else {
			balod.setRelativeName2Hindi(commonModal.getRelativeName2Hindi());
		}
		if (!data[46].equals("NA")) {

			balod.setSex2(data[46]);
		} else {
			balod.setSex2(commonModal.getSex2());
		}
		if (!data[47].equals("NA")) {
			balod.setPanNo2(data[47]);
		} else {
			balod.setPanNo2(commonModal.getPanNo2());
		}
		if (!data[48].equals("NA")) {
			balod.setCaste2(data[48]);
		} else {
			balod.setCaste2(commonModal.getCaste2());
		}

		if (!data[49].equals("NA")) {
			balod.setAddress2(data[49]);
		} else {
			balod.setAddress2(commonModal.getAddress2());
		}

		// UPDATE BY ANKUSH >>ADD 6 COLUMN
		/* data[50] contain status */
		balod.setUploadedBy(data[51].equalsIgnoreCase("NA") ? commonModal.getUploadedBy() : data[51]);
		balod.setVerifiedBy(data[52].equalsIgnoreCase("NA") ? commonModal.getVerifiedBy() : data[52]);
		balod.setVerifiedDate(data[53].equalsIgnoreCase("NA") ? commonModal.getVerifiedDate() : data[53]);
		balod.setReasons(data[54].equalsIgnoreCase("NA") ? commonModal.getReasons() : data[54]);
		balod.setComments(data[55].equalsIgnoreCase("NA") ? commonModal.getComments() : data[55]);

		if (data[56].equalsIgnoreCase("NA")) {
			balod.setTotalPage(commonModal.getTotalPage());
		} else {
			try {
				balod.setTotalPage(Integer.parseInt(data[56]));
			} catch (NumberFormatException exception) {
				balod.setTotalPage(commonModal.getTotalPage());
			}
		}

		if(data[57].equalsIgnoreCase("NA"))
			balod.setPage(commonModal.getPage());
		else
		  balod.setPage(data[57].trim());
		
		balod.setLocation(commonModal.getLocation());
		balod.setAddress1Hindi(commonModal.getAddress1Hindi());
		balod.setAddress2Hindi(commonModal.getAddress2Hindi());

		String error = "Success";

		// districtService.insertOrUpdateBalodRecord(balod);
		if (district.equals("Balod"))
			districtService.insertOrUpdateBalodRecord(balod);
		else if (district.equals("BalodaBazar")) {
			BalodaBazar copybean = new BalodaBazar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Bastar")) {
			Bastar copybean = new Bastar();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Bemetara")) {
			Bemetara copybean = new Bemetara();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Bilaspur")) {
			Bilaspur copybean = new Bilaspur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Dantewada")) {
			Dantewada copybean = new Dantewada();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Dhamtari")) {
			Dhamtari copybean = new Dhamtari();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Durg")) {
			Durg copybean = new Durg();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Gariyaband")) {
			Gariyaband copybean = new Gariyaband();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("JanjgirChampa")) {
			JanjgirChampa copybean = new JanjgirChampa();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Jashpur")) {
			Jashpur copybean = new Jashpur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Kanker")) {
			Kanker copybean = new Kanker();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		}

		else if (district.equals("Kawardha")) {
			Kawardha copybean = new Kawardha();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Korba")) {
			Korba copybean = new Korba();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Koriya")) {
			Koriya copybean = new Koriya();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Mahasamund")) {
			Mahasamund copybean = new Mahasamund();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Mungeli")) {
			Mungeli copybean = new Mungeli();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Raigarh")) {
			Raigarh copybean = new Raigarh();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Raipur")) {
			Raipur copybean = new Raipur();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Rajnandgaon")) {
			Rajnandgaon copybean = new Rajnandgaon();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		} else if (district.equals("Sarguja")) {
			Sarguja copybean = new Sarguja();
			try {
				BeanUtils.copyProperties(copybean, balod);
				districtService.insertOrUpdateBalodRecord(copybean);
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			} catch (Exception e) {
				System.out.println("Meta Data Large:" + e);
				error = "Meta Data Large:" + e;
			}
		}

		// update by @Ankush
		// delete data from missing table
		// delete missing by documentNo
		missingDataService.deleteMissingDocumentNo(balod);
		// delete missing by volume No
		missingDataService.deleteMissingVolumeNo(balod);

		// 4 -> Uploaded Record of
		commonService.insertLogs(uId, "4 " + balod.getDistrict() + ", SubDistrict: "
				+ balod.getSubDistrict() + " with fileId " + balod.getFileId() + ".", request);

		return error;
	}

}

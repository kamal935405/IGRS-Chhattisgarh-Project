package com.verify.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.modals.CommonModal;
import com.ak.modals.VolumeSequenceData;
import com.ak.services.CommonService;
import com.ak.services.VolumeSequenceService;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.repository.MasterAndPercentagerFileRepo;

@Component
public class MasterAndPercentageServiceImpl implements MasterAndPercentageService {

	@Autowired
	private MasterAndPercentagerFileRepo materAndPercentagerFileRepo;

	@Autowired
	private CommonService commonService;

	@Autowired
	private VolumeSequenceService volumeSequenceService;

	@Override
	public List<MasterAndPercentagerAccessBean> getTrackSubDistrict(String uId, String district, String subDistrict,
			String type) {
		List<MasterAndPercentagerAccessBean> masterAccessBean = new ArrayList<>();
		if (type.equalsIgnoreCase("Retrieve")) {
			masterAccessBean = materAndPercentagerFileRepo.findAllBySubDistrictAndPercentageIgrs(district, subDistrict,
					"0");
		} else if (type.equalsIgnoreCase("Verify")) {
			masterAccessBean = materAndPercentagerFileRepo.findAllBySubDistrictAndPercentageIgrs(district, subDistrict,
					"100");
		}

		return masterAccessBean;
	}

	@Override
	public Map<String, String> retrieveQcLotsByNameFromMastarTable(String district, String subDistrict,
			String lotsNum) {

		Map<String, String> result = new HashMap<>();

		if (lotsNum.length() <= 8) {
			StringBuffer stringBuffer = new StringBuffer(lotsNum);
			stringBuffer.insert(4, "-");
			lotsNum = stringBuffer.toString();
		}

		MasterAndPercentagerAccessBean data = this.materAndPercentagerFileRepo
				.findByDistrictAndSubDistrictAndYear(district, subDistrict, lotsNum);

		if (data != null) {
			result.put("totalFilesCount", data.getTotalFiles());
			result.put("totalVolumesCount", data.getTotalVolume());
			result.put("dataQCPercentge", data.getPercentageIgrs());

		}
		return result;
	}

	@Override
	public void saveMasterAndPercentagerAccessBean(MasterAndPercentagerAccessBean masterAndPercentagerAccessBean) {
		materAndPercentagerFileRepo.save(masterAndPercentagerAccessBean);

	}

	@Override
	public MasterAndPercentagerAccessBean findByDistrictAndSubDistrictAndYear(String distrct, String subDistrict,
			String year) {
		MasterAndPercentagerAccessBean masterAndPercentagerAccessBean = materAndPercentagerFileRepo
				.findByDistrictAndSubDistrictAndYear(distrct, subDistrict, year);
		return masterAndPercentagerAccessBean;

	}

	public MasterAndPercentagerAccessBean mapCommanModalToMasterAccesBean(List<CommonModal> commanModalList,
			String year, boolean isVolumePresent, String totalVolumesIfVolumeIsPresent) {

		Integer countA = 0;
		Integer countR = 0;
		Integer countNR = 0;
		Integer countNP = 0;
		Integer countP = 0;
		Integer countPdf = 0;
		String district = "";
		String subdistrict = "";

		for (CommonModal commonModal : commanModalList) {
			String status = commonModal.getStatus();
			if (!(status == null || status.equals(""))) {
				if (status.equalsIgnoreCase("A"))
					countA++;

				if (status.equalsIgnoreCase("R"))
					countR++;

				if (status.equalsIgnoreCase("NR"))
					countNR++;

				if (status.equalsIgnoreCase("NP"))
					countNP++;

				if (status.equalsIgnoreCase("P"))
					countP++;

			}

			if (commonModal.getLocation() != null && commonModal.getLocation().length() >= 2) {
				countPdf++;
			}

			if (commonModal.getDistrict() != null && commonModal.getDistrict().length() >= 3) {
				district = commonModal.getDistrict();
			}

			if (commonModal.getSubDistrict() != null && commonModal.getSubDistrict().length() >= 3) {
				subdistrict = commonModal.getSubDistrict();

				if (subdistrict.contains("raipur"))
					System.err.println();
			}

		}

		List<Integer> listOfVolume = commanModalList.stream()
				.filter(f -> f.getVolumeNo() != null && !f.getVolumeNo().trim().equals(""))
				.map(m -> m.getVolumeNo().replaceAll("[^0-9]", "")).filter(f -> !f.equals(""))

				.map(Integer::parseInt).distinct().collect(Collectors.toList());

		List<Integer> listVolume = listOfVolume.isEmpty() ? new ArrayList<>() : listOfVolume;

		String totalVolume = isVolumePresent ? totalVolumesIfVolumeIsPresent : String.valueOf(listVolume.size());

		BigDecimal bigDecimalcountPdf = getBigDecimalByInteger(countPdf);
		BigDecimal bigDecimalCountA = getBigDecimalByInteger(countA);
		BigDecimal bigDecimalCountR = getBigDecimalByInteger(countR);
		BigDecimal bigDecimalCountNP = getBigDecimalByInteger(countNP);
		BigDecimal bigDecimalCountP = getBigDecimalByInteger(countP);
		BigDecimal bigDecimalCountNR = getBigDecimalByInteger(countNR);
		BigDecimal mPercentage = new BigDecimal(100.0);

		// IGRS_APRROVE_Percentage
		BigDecimal Igrs_Aprove_Percentage = new BigDecimal(0);
		if (bigDecimalCountA.compareTo(BigDecimal.ZERO) != 0) {
			BigDecimal multiply = bigDecimalCountA.multiply(mPercentage);
			Igrs_Aprove_Percentage = multiply.divide(bigDecimalcountPdf, 3, RoundingMode.HALF_UP);
		}

		BigDecimal Igrs_Reject_Percentage = new BigDecimal(0);
		if (bigDecimalCountR.compareTo(BigDecimal.ZERO) != 0) {
			// IGRS_REJECT_Percentage
			BigDecimal multiply = bigDecimalCountR.multiply(mPercentage);
			Igrs_Reject_Percentage = multiply.divide(bigDecimalcountPdf, 3, RoundingMode.HALF_UP);
		}

		BigDecimal Neel_Approve_Percentage = new BigDecimal(0);
		if (bigDecimalCountA.compareTo(BigDecimal.ZERO) != 0) {
			// IGRS_REJECT_Percentage

			BigDecimal CountAP = bigDecimalCountA.add(bigDecimalCountP);
			BigDecimal multiply = CountAP.multiply(mPercentage);
			Neel_Approve_Percentage = multiply.divide(bigDecimalcountPdf, 3, RoundingMode.HALF_UP);

		}
		BigDecimal Neel_Reject_Percentage = new BigDecimal(0);
		if (bigDecimalCountNR.compareTo(BigDecimal.ZERO) != 0) {
			// IGRS_REJECT_Percentage
			BigDecimal multiply = bigDecimalCountNR.multiply(mPercentage);
			Neel_Reject_Percentage = multiply.divide(bigDecimalcountPdf, 3, RoundingMode.HALF_UP);
		}

		// System.err.println("District : "+distrct+" Subdistrict "+subDistrict+"
		// fromYear "+from+" ToYear "+to);

		MasterAndPercentagerAccessBean masterBean = findByDistrictAndSubDistrictAndYear(district, subdistrict, year);

		masterBean = masterBean == null ? new MasterAndPercentagerAccessBean() : masterBean;

		masterBean.setACount(bigDecimalCountA.toString());
		masterBean.setRCount(bigDecimalCountR.toString());
		masterBean.setPCount(bigDecimalCountP.toString());
		masterBean.setNPCount(bigDecimalCountNP.toString());
		masterBean.setNRCount(bigDecimalCountNR.toString());
		masterBean.setPercentageIgrs(Igrs_Aprove_Percentage.toString());
		masterBean.setPercentageNeel(Neel_Approve_Percentage.toString());
		masterBean.setPercentageIgrsReject(Igrs_Reject_Percentage.toString());
		masterBean.setPercentageNeelReject(Neel_Reject_Percentage.toString());
		masterBean.setTotalFiles(String.valueOf(commanModalList.size()));
		masterBean.setPdfCount(String.valueOf(countPdf));
		masterBean.setSubDistrict(subdistrict);
		masterBean.setDistrict(district);
		masterBean.setTotalVolume(totalVolume);
		masterBean.setYear(year);

		saveMasterAndPercentagerAccessBean(masterBean);

		return masterBean;

	}

	private BigDecimal getBigDecimalByInteger(Integer longValue) {
		BigDecimal bigDecimal = new BigDecimal(Double.valueOf(String.valueOf(longValue)));
		return bigDecimal;

	}

	@Override
	public void RefreshMasterAndLotsPercenTageDataTable() {
		ArrayList<String> allDistricts = commonService.getAllDistricts();

		/*
		 * ArrayList<String> allDistricts =new ArrayList<>();
		 * allDistricts.add("Kawardha");
		 */

		try {

			for (String district : allDistricts) {
				ArrayList<String> subDistrictByDistrictAndUserId = commonService.getAllSubDistrictByDistrict(district);

				try {

					for (String subDistrict : subDistrictByDistrictAndUserId) {
						commonService.getAllDataFromVolumeSequenceBasedOnDistrictAndSubDistrict(district, subDistrict);
						List<VolumeSequenceData> volumeSequenceList = commonService
								.getAllDataFromVolumeSequenceBasedOnDistrictAndSubDistrict(district, subDistrict)
								.stream().filter(volumeList -> volumeList != null).collect(Collectors.toList());

						if (volumeSequenceList.size() > 0) {
							// saveOrupdateIfVolumeIsPresent(volumeSequenceList,district,subDistrict);

							try {
								for (VolumeSequenceData volumeSequenceData : volumeSequenceList) {
									List<CommonModal> commanModalList = this.listCommanModal(volumeSequenceData,
											district, subDistrict);
									if (commanModalList.size() > 0) {
										String year = volumeSequenceData.getToYear() + "-"
												+ volumeSequenceData.getFromYear();

										Integer totalVolume = Integer.parseInt(volumeSequenceData.getToVolume())
												- Integer.parseInt(volumeSequenceData.getFromVolume());
										this.mapCommanModalToMasterAccesBean(commanModalList, year, true,
												String.valueOf(totalVolume + 1));
									}
								}
							} catch (Exception e) {
								e.printStackTrace();
							}

						} else {
							List<String> filteredYear = new ArrayList<>();

							List<String> yearList = commonService
									.getDateBaseOnDistrictandSubdistrictIfVolumeIsNotPresent(district, subDistrict);
							if (yearList.size() > 0) {
								filteredYear = yearList.stream().filter(f -> f.length() >= 4)
										.map(m -> m.replaceAll("[^0-9]", "")).filter(g -> !g.equals(""))
										.map(Integer::parseInt).filter(h -> h > 1983 && h < 2019).map(String::valueOf)
										.collect(Collectors.toList());
							}
							try {

								for (String year : filteredYear) {

									if (year.length() >= 4) {
										Integer nextYear = Integer.parseInt(year) + 1;
										String createdyear = year + "-" + nextYear;
										List<CommonModal> listCommanModal = this.listCommanModal(district, subDistrict,
												createdyear);
										if (listCommanModal.size() > 0) {
											this.mapCommanModalToMasterAccesBean(listCommanModal, createdyear, false,
													"");
										}
									}
								}
							} catch (Exception e) {
								e.printStackTrace();
							}
						}

						/// double verify data of subDistrict for Track IGRS

						doubleVerifyDataIGRSTrack(district, subDistrict);
					}

				}

				catch (Exception e) {
					e.printStackTrace();
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	private void doubleVerifyDataIGRSTrack(String district, String subDistrict) {

		Long totalUploadedInSubDistrict = commonService.getTotalUploadedInSubDistrict(district, subDistrict, false);

		Long sumOfTotalFiles = materAndPercentagerFileRepo.sumOfTotalFilesSubDistrictWithoutYear(district, subDistrict);

		if (sumOfTotalFiles == null) {
			sumOfTotalFiles = Long.valueOf(0);
		}

		if (totalUploadedInSubDistrict == sumOfTotalFiles) {
			// all data find via year so no need other data
			// try to delete other default data

			MasterAndPercentagerAccessBean masterBean = materAndPercentagerFileRepo
					.findByDistrictAndSubDistrictAndYear(district, subDistrict, "OTHER");
			if (masterBean != null)
				materAndPercentagerFileRepo.delete(masterBean);

		} else {

			//

			// from master table
			Long sumOfTotalIGRSApprove = materAndPercentagerFileRepo
					.sumOfTotalIGRSApproveSubDistrictWithoutYear(district, subDistrict);

			if (sumOfTotalIGRSApprove == null) {
				sumOfTotalIGRSApprove = Long.valueOf(0);
			}

			Long sumOfTotalIGRSPending = materAndPercentagerFileRepo
					.sumOfTotalIGRSPendingSubDistrictWithoutYear(district, subDistrict);

			if (sumOfTotalIGRSPending == null) {
				sumOfTotalIGRSPending = Long.valueOf(0);
			}

			// from main table
			Long totalIGRSQCCount = commonService.getTotalIGRSQCCount(district, subDistrict);// sum of status A

			Long totalNeelQCCount = commonService.getTotalNeelQCCount(district, subDistrict); // sum of status A OR P

			// IGRS PENDING
			Long pCount = totalNeelQCCount - totalIGRSQCCount;

			// IGRS APPROVE DIFFRENCE
			totalIGRSQCCount = totalIGRSQCCount - sumOfTotalIGRSApprove;

			// IGRS PENDING DIFFRENCE
			pCount = pCount - sumOfTotalIGRSPending;

			MasterAndPercentagerAccessBean masterBean = materAndPercentagerFileRepo
					.findByDistrictAndSubDistrictAndYear(district, subDistrict, "OTHER");

			totalUploadedInSubDistrict = totalUploadedInSubDistrict - sumOfTotalFiles;
			masterBean = masterBean == null ? new MasterAndPercentagerAccessBean() : masterBean;

			masterBean.setACount(String.valueOf(totalIGRSQCCount));
			masterBean.setRCount("0");
			masterBean.setPCount(pCount.toString());
			masterBean.setNPCount("");
			masterBean.setNRCount("");
			masterBean.setPercentageIgrs("0");
			masterBean.setPercentageNeel("0");
			masterBean.setPercentageIgrsReject("");
			masterBean.setPercentageNeelReject("");
			masterBean.setTotalFiles(String.valueOf(totalUploadedInSubDistrict));
			masterBean.setPdfCount(String.valueOf(totalUploadedInSubDistrict));
			masterBean.setSubDistrict(subDistrict);
			masterBean.setDistrict(district);
			masterBean.setTotalVolume("0");
			masterBean.setYear("OTHER");

			materAndPercentagerFileRepo.save(masterBean);

		}

	}

	public List<CommonModal> listCommanModal(VolumeSequenceData volumeData, String District, String SubDistrcit) {
		List<CommonModal> moldalList = commonService.getDataBasedOnYearDistrictAndSubDistrict(District, SubDistrcit,
				volumeData.getToVolume(), volumeData.getFromVolume());
		return moldalList;
	}

	public List<CommonModal> listCommanModal(String district, String Subdistrict, String to) {
		return commonService.getDataBasedOnYearDistrictAndSubDistrict(district, Subdistrict, to);
	}

	@Override
	public List<MasterAndPercentagerAccessBean> findAllByDistrict(String district) {
		List<MasterAndPercentagerAccessBean> listOfMasterBean = materAndPercentagerFileRepo.findAllByDistrict(district);
		return listOfMasterBean;
	}

	@Override
	public Double findAvgApproveOfNeelDitrict(String district) {
		return materAndPercentagerFileRepo.findAvgApproveOfNeelDitrict(district);

	}

	@Override
	public Double findAvgAproveOfIgrsByDitrict(String district) {
		return materAndPercentagerFileRepo.findAvgAproveOfIgrsByDitrict(district);

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Map<String, Object>> setAprovePercentageOfNeelAndIgrsInDistricts(String userId,
			HttpServletRequest request) {

		List<String> allDistricts = (List<String>) request.getSession(false).getAttribute("allDistricts");

		// List<String> allDistricts = new ArrayList<>(); allDistricts.add("Balod");
		// allDistricts.add("Durg"); allDistricts.add("BalodaBazar");

		List<Map<String, Object>> trackData = new ArrayList<>();

		for (String district : allDistricts) {

			Map<String, Object> districtData = new HashMap<>();
			districtData.put("districtName", district);
			long sumOfTotalVolume = 0;
			long sumOfTotalUploadedVolumes = 0;
			long sumOfTotalDocument = 0;
			long sumOfTotalScannedDocument = 0;
			long sumOfTotalDataEntry = 0;
			long sumOfTotalUploadedDocument = 0;
			long sumOfTotalIGRSApprove = 0;
			long sumOfNeelAprove = 0;
			boolean districtVoluemFlag = true;

			List<Map<String, String>> subDistrictData = new ArrayList<>();
			ArrayList<String> allSubDistrict = commonService.getAllSubDistrictByUserId(userId, district);
			for (String subDistrict : allSubDistrict) {

				// total uploaded volumes in main table
				long totalUploadedVolumes = commonService.getUploadedVolumes(district, subDistrict).size();
				sumOfTotalUploadedVolumes += totalUploadedVolumes;
				Map<String, String> childMap = new HashMap<>();
				// @Updated
				List<Object[]> totalVolumeAndDeedNo = volumeSequenceService.getTotalVolumeAndDeedInSubDistrict(district,
						subDistrict);
				long totalDocument = 0;
				long totalVolumes = 0;
				boolean voluemFlag = true;
				for (Object[] ob : totalVolumeAndDeedNo) {
					try {
						totalVolumes = (long) Double.parseDouble(String.valueOf(ob[0]));
					} catch (NumberFormatException ex) {
						districtVoluemFlag = false;
						voluemFlag = false;
					} finally {
						sumOfTotalVolume += totalVolumes;
					}

					try {
						totalDocument = (long) Double.parseDouble(String.valueOf(ob[1]));
					} catch (NumberFormatException ex) {
						totalDocument = 0;
					} finally {
						sumOfTotalDocument += totalDocument;
					}

				}
				if (totalUploadedVolumes != 0L) {

					List<Long[]> allCountsByDistrictandSubdistrict = materAndPercentagerFileRepo
							.allCountsByDistrictandSubdistrict(district, subDistrict);

					Long totalDataEntry = Long
							.parseLong(allCountsByDistrictandSubdistrict.get(0)[3] == null ? String.valueOf("0")
									: allCountsByDistrictandSubdistrict.get(0)[3].toString());
					Long totalUploadedDocument = Long
							.parseLong(allCountsByDistrictandSubdistrict.get(0)[2] == null ? String.valueOf("0")
									: allCountsByDistrictandSubdistrict.get(0)[2].toString());
					Long totalIGRSApprove = Long
							.parseLong(allCountsByDistrictandSubdistrict.get(0)[1] == null ? String.valueOf("0")
									: allCountsByDistrictandSubdistrict.get(0)[1].toString());
					Long totalIGRSPending = Long
							.parseLong(allCountsByDistrictandSubdistrict.get(0)[0] == null ? String.valueOf("0")
									: allCountsByDistrictandSubdistrict.get(0)[0].toString());

					totalDataEntry = totalDataEntry == null ? Long.valueOf(0) : totalDataEntry;
					sumOfTotalDataEntry += totalDataEntry;

					// total scanned Document
					// same as Total Data Entry
					long totalScannedDocument = totalDataEntry;
					sumOfTotalScannedDocument += totalScannedDocument;

					// total PDF upload in main table OR Master Table

					totalUploadedDocument = totalUploadedDocument == null ? Long.valueOf(0) : totalUploadedDocument;
					sumOfTotalUploadedDocument += totalUploadedDocument;

					// percentage of Uploaded document
					Double percentageOfUploadedDocument = ((double) totalUploadedDocument * 100)
							/ (double) totalDocument;
					percentageOfUploadedDocument = percentageOfUploadedDocument.isNaN()
							|| percentageOfUploadedDocument.isInfinite() ? Double.valueOf(0)
									: percentageOfUploadedDocument;

					// total IGRS Approve in Master Table

					totalIGRSApprove = totalIGRSApprove == null ? Long.valueOf(0) : totalIGRSApprove;
					sumOfTotalIGRSApprove += totalIGRSApprove;

					// IGRS pending in Master Table

					totalIGRSPending = totalIGRSPending == null ? Long.valueOf(0) : totalIGRSPending;

					// Neel Team Approve in Master Table
					long neelApprove = totalIGRSApprove + totalIGRSPending;
					sumOfNeelAprove += neelApprove;

					// percentage of IGRS Approve
					Double igrsAprove = ((double) totalIGRSApprove * 100) / (double) totalDataEntry;
					igrsAprove = igrsAprove.isNaN() || igrsAprove.isInfinite() ? Double.valueOf("0") : igrsAprove;

					// percentage of Neel Team Approve
					Double neelApprovePercentage = ((double) neelApprove * 100) / (double) totalDataEntry;
					neelApprovePercentage = neelApprovePercentage.isNaN() || neelApprovePercentage.isInfinite()
							? Double.valueOf("0")
							: neelApprovePercentage;

					String igrsA = String.format("%.2f", igrsAprove);
					String neelA = String.format("%.2f", neelApprovePercentage);

					// add all data in Map
					childMap.put("districtName", district);
					childMap.put("subDistrictName", subDistrict);

					childMap.put("totalDocument", totalDocument == 0 ? "Not Provided" : String.valueOf(totalDocument));
					// childMap.put("totalScannedDocument", String.valueOf(totalScannedDocument));
					childMap.put("totalScannedDocument", "-");

					childMap.put("totalDataEntry", String.valueOf(totalDataEntry));
					childMap.put("totalUploadedDocument", String.valueOf(totalUploadedDocument));
					childMap.put("percentageOfUploadedDocument",
							percentageOfUploadedDocument > 100d || percentageOfUploadedDocument == 0d ? "-"
									: String.format("%.2f", percentageOfUploadedDocument) + "%");
					childMap.put("qcIGRS", String.valueOf(totalIGRSApprove));
					childMap.put("qcIGRSPercentage", igrsA + "%");
					childMap.put("qcNeelPercentage", neelA + "%");

				} else {

					// add all data in Map
					childMap.put("districtName", district);
					childMap.put("subDistrictName", subDistrict);
					childMap.put("totalDocument", totalDocument == 0 ? "Not Provided" : String.valueOf(totalDocument));
					// childMap.put("totalScannedDocument", String.valueOf(totalScannedDocument));
					childMap.put("totalScannedDocument", "-");

					childMap.put("totalDataEntry", "-");
					childMap.put("totalUploadedDocument", "-");
					childMap.put("percentageOfUploadedDocument", "-");
					childMap.put("qcIGRS", "-");
					childMap.put("qcIGRSPercentage", "-");
					childMap.put("qcNeelPercentage", "-");

				}
				childMap.put("totalVolumes", totalVolumes == 0L ? "Not Provided" : String.valueOf(totalVolumes));
				childMap.put("totalUploadedVolumes", String.valueOf(totalUploadedVolumes));
				subDistrictData.add(childMap);
			}
			// district details
			districtData.put("subDistrictData", subDistrictData);
			districtData.put("sumOfTotalVolume", sumOfTotalVolume);
			districtData.put("sumOfTotalUploadedVolumes", sumOfTotalUploadedVolumes);
			districtData.put("sumOfTotalDocument", sumOfTotalDocument);

			// districtData.put("sumOfTotalScannedDocument", sumOfTotalScannedDocument);
			districtData.put("sumOfTotalScannedDocument", "-");

			districtData.put("sumOfTotalDataEntry", sumOfTotalDataEntry);
			districtData.put("sumOfTotalUploadedDocument", sumOfTotalUploadedDocument);
			districtData.put("sumOfTotalIGRSApprove", sumOfTotalIGRSApprove);
			districtData.put("sumOfNeelAprove", sumOfNeelAprove);

			Double sumOfPercentageOfUploadedDocument = ((double) sumOfTotalUploadedDocument * 100)
					/ (double) sumOfTotalDocument;
			districtData.put("sumOfPercentageOfUploadedDocument",
					sumOfPercentageOfUploadedDocument > 100d || sumOfPercentageOfUploadedDocument == 0d
							? "Invalid Volume Details"
							: String.format("%.2f", sumOfPercentageOfUploadedDocument) + "%");

			Double sumOfQcIGRSPercentage = ((double) sumOfTotalIGRSApprove * 100) / (double) sumOfTotalDataEntry;
			districtData.put("sumOfQcIGRSPercentage",
					sumOfTotalDataEntry == 0 ? "-" : String.format("%.2f", sumOfQcIGRSPercentage) + "%");

			Double sumQcNeelPercentage = ((double) sumOfNeelAprove * 100) / (double) sumOfTotalDataEntry;
			districtData.put("sumQcNeelPercentage",
					sumOfTotalDataEntry == 0 ? "-" : String.format("%.2f", sumQcNeelPercentage) + "%");

			// add into list
			trackData.add(districtData);
		}

		return trackData;
	}

	@Override
	public List<MasterAndPercentagerAccessBean> findByDistrictAndSubDistrict(String district, String subDistrict) {
		return materAndPercentagerFileRepo.findByDistrictAndSubDistrictOrderByYearDesc(district, subDistrict);

	}

	@Override
	public List<Map<String, String>> setAprovePercentageOfNeelAndIgrsInSubDistricts(String district) {
		ArrayList<String> allSubDistrictByDistrict = commonService.getAllSubDistrictByDistrict(district);

		List<Map<String, String>> trackData = new ArrayList<>();

		for (String subdistrict : allSubDistrictByDistrict) {

			Map<String, String> childMap = new HashMap<>();

			Long sumOfTotalFiles = materAndPercentagerFileRepo.sumOfTotalFilesSubDistrict(district, subdistrict);

			if (sumOfTotalFiles == null) {
				sumOfTotalFiles = Long.valueOf(0);
			}

			Long sumOfTotalIGRSApprove = materAndPercentagerFileRepo.sumOfTotalIGRSApproveSubDistrict(district,
					subdistrict);

			if (sumOfTotalIGRSApprove == null) {
				sumOfTotalIGRSApprove = Long.valueOf(0);
			}

			Long sumOfTotalIGRSPending = materAndPercentagerFileRepo.sumOfTotalIGRSPendingSubDistrict(district,
					subdistrict);

			if (sumOfTotalIGRSPending == null) {
				sumOfTotalIGRSPending = Long.valueOf(0);
			}

			long neelAprove = sumOfTotalIGRSApprove + sumOfTotalIGRSPending;

			Double igrsAprove = ((double) sumOfTotalIGRSApprove * 100) / (double) sumOfTotalFiles;
			Double neelApprove = ((double) neelAprove * 100) / (double) sumOfTotalFiles;

			if (igrsAprove.isNaN())
				igrsAprove = Double.valueOf("0");

			if (neelApprove.isNaN())
				neelApprove = Double.valueOf("0");

			childMap.put("districtName", district);
			childMap.put("subDistrictName", subdistrict);
			childMap.put("qcIGRS", String.format("%.2f", igrsAprove));
			childMap.put("qcNeel", String.format("%.2f", neelApprove));
			trackData.add(childMap);

		}

		return trackData;
	}

	@Override
	public List<MasterAndPercentagerAccessBean> setAprovePercentageOfNeelAndIgrsInYear(String district,
			String subdistrict) {

		List<MasterAndPercentagerAccessBean> listOfMasterBean = materAndPercentagerFileRepo
				.findByDistrictAndSubDistrictOrderByYearDesc(district, subdistrict).stream()
				.filter(f -> !f.getYear().equalsIgnoreCase("OTHER")).collect(Collectors.toList());
		;

		return listOfMasterBean;
	}

	@Override
	public List<Map<String, String>> setFilesByDistrictAndSubdistrictAndYear(String district, String subDistrict,
			String lotName) {

		List<CommonModal> allFilesBetweenFromYearAndToYear = commonService
				.getDataBasedOnYearDistrictAndSubDistrict(district, subDistrict, lotName);

		List<Map<String, String>> listOfCommanModalMap = new ArrayList<>();

		for (CommonModal commonModal : allFilesBetweenFromYearAndToYear) {

			Map<String, String> childMap = new HashMap<>();
			childMap.put("fileId", commonModal.getFileId());
			childMap.put("mainStatus", commonModal.getStatus());
			childMap.put("lotsId", lotName);
			childMap.put("pageStatus", commonModal.getPage());

			childMap.put("district", district);
			childMap.put("subDistrict", subDistrict);
			listOfCommanModalMap.add(childMap);

		}

		return listOfCommanModalMap;

	}

	/*
	 * public String RefreshOneDistrictAnd(String district,String subDistrict) {
	 * 
	 * String message =new String();
	 * 
	 * List<VolumeSequenceData> volumeSequenceByDitrcitAndSubdistrict =
	 * commonService.getVolumeSequenceByDitrcitAndSubdistrict(district,
	 * subDistrict); if(volumeSequenceByDitrcitAndSubdistrict.size()>0) { try {
	 * for(VolumeSequenceData volumeSequenceData
	 * :volumeSequenceByDitrcitAndSubdistrict) { List<CommonModal> listCommanModal =
	 * this.listCommanModal(volumeSequenceData, district, subDistrict);
	 * if(listCommanModal.size()>0) { String
	 * year=volumeSequenceData.getToYear()+"-"+volumeSequenceData.getFromYear();
	 * this.mapCommanModalToMasterAccesBean(listCommanModal,year); } } }
	 * catch(Exception e) { e.printStackTrace(); return
	 * message.concat("Something Went Wrong"); } }
	 * 
	 * return message.concat("Updated Succesfully");
	 * 
	 * 
	 * }
	 * 
	 * 
	 */
	@Override
	public void deleteAllData() {
		this.materAndPercentagerFileRepo.deleteAll();
	}

}

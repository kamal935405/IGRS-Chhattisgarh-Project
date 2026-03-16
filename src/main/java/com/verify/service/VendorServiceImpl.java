package com.verify.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.verify.modals.VendorVerifyLog;
import com.verify.modals.VerifyUsers;
import com.verify.repository.VendorVerifyLogRepo;
import com.verify.repository.VerifyUsersRepository;

@Component
public class VendorServiceImpl implements VendorService {

	@Autowired
	private VendorVerifyLogRepo vendorVerifyLogRepo;

	@Autowired
	private VerifyUsersRepository verifyUsersRepository;

	@Override
	public List<Map<String, String>> userWorkReportForVendor(String vendorId, String date) {
		List<Map<String, String>> data = new ArrayList<>();

		VerifyUsers vendor = this.verifyUsersRepository.findByUserId(vendorId);
		if (vendor == null)
			return null;

		List<VerifyUsers> allVerify = this.verifyUsersRepository.findByVendorId(vendor.getUserId());
		// get all vendor's user from VerifyUser Table
		// add current user also
		allVerify.add(vendor);
		for (VerifyUsers users : allVerify) {
			List<VendorVerifyLog> logs = this.vendorVerifyLogRepo.getReportByUserIdAndDate(users.getUserId(),
					"%" + date, "%Approve%", "%Reject%");

			// find working date for user one by one
			List<String> dateList = logs.stream().filter(e -> e.getDate() != null).map(e -> e.getDate()).distinct()
					.collect(Collectors.toList());

			// find data with date
			for (String date1 : dateList) {
				int rejectCount = 0;
				int approveCount = 0;
				for (VendorVerifyLog log : logs) {
					if (log.getDate().equalsIgnoreCase(date1)) {
						if (log.getActivity().contains("Approve"))
							approveCount++;
						else if (log.getActivity().contains("Reject"))
							rejectCount++;
					}
				}

				Map<String, String> map = new HashMap<>();
				map.put("userId", users.getUserId());
				map.put("approve", String.valueOf(approveCount));
				map.put("reject", String.valueOf(rejectCount));
				map.put("total", String.valueOf(rejectCount + approveCount));
				map.put("date", date1);
				data.add(map);
			}
		}

		// sum of all data
		List<Map<String, String>> result = new ArrayList<>();

		// all dates
		List<String> allDates = data.stream().filter(e -> e != null).filter(e -> e.get("date") != null)
				.map(e -> e.get("date")).distinct().collect(Collectors.toList());

		for (String date1 : allDates) {
			int totalCount = 0;
			int approveCount = 0;
			int rejectCount = 0;
			for (Map<String, String> reportData : data) {
				if (reportData.get("date").equalsIgnoreCase(date1)) {
					String total = reportData.get("total");
					String reject = reportData.get("reject");
					String approve = reportData.get("approve");
					try {
						totalCount = totalCount + Integer.parseInt(total);
						approveCount = approveCount + Integer.parseInt(approve);
						rejectCount = rejectCount + Integer.parseInt(reject);
					} catch (NumberFormatException ex) {
					}
				}
			}

			// putting data
			Map<String, String> map = new HashMap<>();
			map.put("count", String.valueOf(totalCount));
			
			map.put("userId", vendorId);
			map.put("date", date1);
			map.put("approve", String.valueOf(approveCount));
			map.put("reject", String.valueOf(rejectCount));
			map.put("total", String.valueOf(rejectCount + approveCount));
			result.add(map);
		}

		return result;
	}

}

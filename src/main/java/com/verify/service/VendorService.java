package com.verify.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public interface VendorService {



	List<Map<String, String>> userWorkReportForVendor(String vendorId, String date);

}

package com.ak.controllers;

import java.io.File;
import java.io.FilenameFilter;
import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import com.ak.beans.Keys;
import com.ak.services.CounterService;
import javax.servlet.ServletContext;

@Controller
public class CounterController {

	@Autowired
	Keys key;

	@Autowired
	CounterService counterService;

	@Autowired
	private ServletContext context;

	/* note:-this method delete files from static resources every day at 3am */
	/* Api note: this method fires at 3am daily */
	@Scheduled(cron = "0 0 3 * * *")
	// Fires at every 2 min
	// @Scheduled(fixedRate = 1000 * 60 * 50)
	public void deletFromStaticResource() {
		String realPath = context.getRealPath("/") + "staticResources\\pdfs";
		deleteDirectory(new File(realPath));
	}

	private void deleteDirectory(File rootFile) {

		if (rootFile.exists())
			for (File file : rootFile.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf")
					|| name.toLowerCase().endsWith(".png") || name.toLowerCase().endsWith(".xls"))) {

				if (file.isDirectory())
					deleteDirectory(file);
				file.delete();
			}
	}

	/* note:-this method count files from database every day at 1am */
	/* Api note: this method fires at 3am daily */
	@Scheduled(cron = "0 0 1 * * ?")
	public void countAllFiles() {
		System.out.println("Start of counting files form Database");
		counterService.saveAllDataInMasterDataTable();
		System.out.println("end of counting files form Database");
	}

	public BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId) {
		return counterService.getAllFilesDistricts(officeLevel, userType, uId);
	}

	public BigDecimal getAllStatusFiles(String officeLevel, String userType, String uId, String status) {
		return counterService.getAllStatusFiles(officeLevel, userType, uId, status);
	}

}

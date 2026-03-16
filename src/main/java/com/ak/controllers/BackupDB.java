package com.ak.controllers;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.security.CodeSource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BackupDB {

	@GetMapping("/backupdbtosql")
	public  void Backupdbtosql() throws URISyntaxException, IOException, InterruptedException {

		
	        /*NOTE: Getting path to the Jar file being executed*/
	        /*NOTE: YourImplementingClass-> replace with the class executing the code*/
	        CodeSource codeSource = BackupDB.class.getProtectionDomain().getCodeSource();
	        File jarFile = new File(codeSource.getLocation().toURI().getPath());
	        String jarDir = jarFile.getParentFile().getPath();


	        /*NOTE: Creating Database Constraints*/
	        String dbName = "igrs";
	        String dbUser = "root";
	      //  String dbPass = "root";

	        /*NOTE: Creating Path Constraints for folder saving*/
	        /*NOTE: Here the backup folder is created for saving inside it*/
	        String folderPath = jarDir + "\\backup";

	        /*NOTE: Creating Folder if it does not exist*/
	        File f1 = new File(folderPath);
	        f1.mkdir();

	        /*NOTE: Creating Path Constraints for backup saving*/
	        /*NOTE: Here the backup is saved in a folder called backup with the name backup.sql*/
	         String savePath = "\"" + jarDir + "\\backup\\" + "backup.sql";

	        /*NOTE: Used to create a cmd command*/
	        String executeCmd = "C:/Program Files/MySQL/MySQL Server 5.7/bin/mysqldump.exe -u " + dbUser + " -p " + dbName +  " -r " + savePath;
	        String[] command = new String[]{executeCmd,"root"};

	        /*NOTE: Executing the command here*/
	        Process runtimeProcess;
//	            System.out.println(executeCmd);//this out put works in mysql shell
	            runtimeProcess = Runtime.getRuntime().exec(command);
	            System.out.println(executeCmd);
//	            runtimeProcess = Runtime.getRuntime().exec(executeCmd);
	            int processComplete = runtimeProcess.waitFor();
	            System.out.println("processComplete" + processComplete);

	        /*NOTE: processComplete=0 if correctly executed, will contain other values if not*/
	        if (processComplete == 0) {
	            System.out.println("Backup Complete");
	        } else {
	            System.out.println("Backup Failure");
	        }


	       

	   
	}
	
	
}

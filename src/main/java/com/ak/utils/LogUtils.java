package com.ak.utils;

import org.springframework.stereotype.Component;

/**
 * 
 * @author Mitesh
 * @
 */

@Component
public class LogUtils {
	
	
	/**
	 * @author Mitesh Sharma
	 */
	
	public String decodeNumber(String activityLine) {		
				
	  	 if (activityLine.startsWith("10"))
			activityLine= "Generate Report with Id: " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("11"))
			activityLine= "Update file with file id : " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("13"))
			activityLine= " Generated Report for assignUser " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("14"))
			activityLine= " Uploaded Record with DataEntry of District: " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("15"))
			activityLine= "Rejected File of District: " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("16"))
			activityLine= "Approved File of District: " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("17"))
			activityLine= "Bulk approved By User-Id: " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("18"))
			activityLine= "Total Bulk File Approve By UserId:- " + activityLine.substring(2, activityLine.length());

		else if (activityLine.startsWith("19"))
			activityLine= "Bulk Approve Volume :- " + activityLine.substring(2, activityLine.length());
	  		
		else if (activityLine.startsWith("1"))
	 			activityLine= "Login " + activityLine.substring(1, activityLine.length());
		else if (activityLine.startsWith("2"))
	     	   activityLine= "Logout " + activityLine.substring(1, activityLine.length());

		else if (activityLine.startsWith("3"))
	 			activityLine ="Updated User with id with user " + activityLine.substring(1, activityLine.length());

	 	else if (activityLine.startsWith("4"))
	 			activityLine= "Uploaded Record of District: " + activityLine.substring(1, activityLine.length());

	 	else if (activityLine.startsWith("5"))
	 			activityLine= " Retrieve File of " + activityLine.substring(1, activityLine.length());

	 	else if (activityLine.startsWith("6"))
	 			activityLine= " Viewed File of " + activityLine.substring(1, activityLine.length());

	 	else if (activityLine.startsWith("7"))
	 			activityLine= " Upload Entry of with Id: " + activityLine.substring(1, activityLine.length());

	 	else if (activityLine.startsWith("8"))
	 			activityLine= "Generated Report of District  " + activityLine.substring(1, activityLine.length());

	 	else if (activityLine.startsWith("9"))
	 			activityLine= "Generated Report of district: " + activityLine.substring(1, activityLine.length());
	
		return activityLine;
	}
	
	

}

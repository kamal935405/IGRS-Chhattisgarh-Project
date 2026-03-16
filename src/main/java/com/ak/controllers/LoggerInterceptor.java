package com.ak.controllers;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.ak.modals.Users;

/*
 *	@Author
 *	Preeti Rani
*/

@Component
public class LoggerInterceptor   extends  HandlerInterceptorAdapter{

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object arg2) throws Exception {
		Users user=new Users();
		user.setUserId(request.getParameter("userId"));
		user.setUserType(request.getParameter("userType"));
		String officelevel=request.getParameter("officeLevel");
		user.setEmailId(request.getParameter("emailId"));
		user.setMobileNo(request.getParameter("mobileNo"));
		user.setFirstName(request.getParameter("firstName"));
		user.setLastName(request.getParameter("lastName"));
		user.setEmployeeId(request.getParameter("employeeId"));
		
		
	boolean verify=	Boolean.parseBoolean(request.getParameter("verify"));
	boolean upload =	Boolean.parseBoolean(request.getParameter("upload"));
	user.setVerify(verify);
	user.setUpload(upload);
	
	  FlashMap flashMap = new FlashMap();
flashMap.put("userForm",user);
	
	
	
	if(user.getUserId()!=null) {
		 
			  if(officelevel.equals("District Registrar Office") && user.getUserType().equals("User")){ 
			  if (user.getUserId().contains("DistrictAdmin") || user.getUserId().contains("UploadUser")  ){
				  if ((user.getUserId().contains("DistrictAdmin")) && ((user.getVerify()!=true || user.getUpload()==true ))) {
	
						flashMap.put("msg", "DistrictAdmin must have only verify rights for office Level District Registrar Office ");

						FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

						flashMapManager.saveOutputFlashMap(flashMap, request, response);
						   
						  response.sendRedirect(request.getContextPath()+"/addUser");
						 
					  return false ;
					  
				  }
				  else  if((user.getUserId().contains("UploadUser")) && ((user.getUpload()!=true || user.getVerify()==true) )) {

						flashMap.put("msg", "UploadUser must have only  upload rights for office Level District Registrar Office ");

						FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

						flashMapManager.saveOutputFlashMap(flashMap, request, response);
						   
						  response.sendRedirect(request.getContextPath()+"/addUser");
						 
					  return false ;
					  
				  }
			  }
			  else {
				  flashMap.put("msg", "UserId must contain DistrictAdmin or UploadUser for office Level District Registrar Office ");

					FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

					flashMapManager.saveOutputFlashMap(flashMap, request, response);
					   
					  response.sendRedirect(request.getContextPath()+"/addUser");
					 
				  return false ;
				  
				  
			  }
			  }		
				
				 else if(officelevel.equals("Deputy Registrar Office") &&
				 user.getUserType().equals("User")){
					 if ((user.getUserId().contains("UploadUser")) || (user.getUserId().contains("sruser")) || (user.getUserId().contains("AdminSubRegistrar")) ){
				         if( ((user.getUserId().contains("UploadUser") ) && (!upload== true)) || verify==true) {
				           flashMap.put("msg", "kindly tick  on Upload rights for Upload User  only");

						
							FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

							
							flashMapManager.saveOutputFlashMap(flashMap, request, response);
							   
							  response.sendRedirect(request.getContextPath()+"/addUser");
						  
						  
						  
						  
				  return false ; }
					 else if( user.getUserId().contains("sruser") && (verify!= true || upload!=true)) {
				  
						
							flashMap.put("msg", "kindly tick  on Verify or upload rights for  sr user");

						
							FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

						
							flashMapManager.saveOutputFlashMap(flashMap, request, response);
							   
							  response.sendRedirect(request.getContextPath()+"/addUser");
						  
						  
				  return false ; }
					 else if( user.getUserId().contains("AdminSubRegistrar") && (verify!= true || upload==true)) {
						  
							
							flashMap.put("msg", "kindly tick  on Verify  rights for AdminSubRegistrar");

						
							FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

						
							flashMapManager.saveOutputFlashMap(flashMap, request, response);
							   
							  response.sendRedirect(request.getContextPath()+"/addUser");
						  
						  
				  return false ; }
					 } 
					 else {

							flashMap.put("msg", "userId must contain UploadUser or sruser or AdminSubRegistrar");

						
							FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);

						
							flashMapManager.saveOutputFlashMap(flashMap, request, response);
							   
							  response.sendRedirect(request.getContextPath()+"/addUser");
					 }
					 }else
						 return true;
				
		  
	}
	return true;}  
		 
}
package com.ak.beans;

import java.io.Serializable;

/*
 *	@Author
 *	Preeti Rani
*/

public class UserVerifyBean implements Serializable {

	private static final long serialVersionUID = 9136627970578044584L;
	private String userId, userType;
	private boolean upload;
	
	public String getUserId() 
	{
		return userId;
	}
	public void setUserId(String userId) 
	{
		this.userId=userId;
	}
	
	public String getUserType() 
	{
		return userType;
	}
	public void setUserType(String userType) 
	{
		this.userType=userType;
	}
	
	public void setUpload(boolean upload)
	{
		this.upload=upload;
	}
	public boolean getUpload()
	{
		return upload;
	}
	
	
	
	
}

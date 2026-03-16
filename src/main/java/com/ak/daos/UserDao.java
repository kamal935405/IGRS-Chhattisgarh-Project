package com.ak.daos;

import java.util.ArrayList;

import com.ak.beans.UserBean;
import com.ak.modals.District;
import com.ak.modals.UserDistrict;
import com.ak.modals.UserSubRegistrar;
import com.ak.modals.Users;

/*
 *	@Author
 *	Preeti Rani
*/

public interface UserDao {
	public String authUser(String userId, String password);

	public UserBean getUserBean(String userId);

	public boolean isUserIdExists(String userId);

	public void insertOrUpdateUser(Users user);

	public Users getUserDetails(String userId);

	public void removeUser(String userId);

	public boolean addNewLocation(District newLocation);

	public ArrayList<String> getDistrict();

	public void insertOrUpdateUserDistricts(ArrayList<UserDistrict> userDistricts);

	public void insertOrUpdateUserSubDistricts(ArrayList<UserSubRegistrar> userSubRegistrars);

}

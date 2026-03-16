package com.ak.services;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.beans.UserBean;
import com.ak.daos.UserDao;
import com.ak.modals.District;
import com.ak.modals.UserDistrict;
import com.ak.modals.UserSubRegistrar;
import com.ak.modals.Users;

/*
 *	@Author
 *	Preeti Rani
*/

@Service("userService")
@Transactional
public class UserServiceImpl implements UserService {
	@Autowired
	private UserDao userDao;

	@Override
	public String authUser(String userId, String password) {
		return userDao.authUser(userId, password);
	}

	@Override
	public UserBean getUserBean(String userId) {
		return userDao.getUserBean(userId);
	}

	@Override
	public boolean isUserIdExists(String userId) {
		return userDao.isUserIdExists(userId);
	}

	@Override
	public void insertOrUpdateUser(Users user) {
		userDao.insertOrUpdateUser(user);
	}

	/* ================================================================= */
	@Override
	public Users getUserDetails(String userId) {
		return userDao.getUserDetails(userId);
	}

	/* ================================================================== */
	@Override
	public void removeUser(String userId) {
		userDao.removeUser(userId);
	}

	@Override
	public boolean addNewLocation(District newLocation) {
		return userDao.addNewLocation(newLocation);
	}

	@Override
	public ArrayList<String> getDistrict() {
		return userDao.getDistrict();
	}

	@Override
	public void insertOrUpdateUserDistricts(ArrayList<UserDistrict> userDistricts) {
		userDao.insertOrUpdateUserDistricts(userDistricts);
	}

	@Override
	public void insertOrUpdateUserSubDistricts(ArrayList<UserSubRegistrar> userSubRegistrars) {
		userDao.insertOrUpdateUserSubDistricts(userSubRegistrars);
	}
}
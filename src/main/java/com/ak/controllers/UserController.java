package com.ak.controllers;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.modals.District;
import com.ak.modals.UserDistrict;
import com.ak.modals.UserSubRegistrar;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.UserService;
import com.ak.utils.Utils;
import com.upload.controller.DataEntryController;

/*
 *	@Author
 *	Preeti Rani
*/

@Controller
public class UserController {
	protected final Log logger = LogFactory.getLog(getClass());

	@Autowired
	private ModelInitializer modelInitializer;
	@Autowired
	private UserService userService;
	@Autowired
	private CommonService commonService;

	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public String authUser(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			@RequestParam("password") String password, @RequestParam("captcha") String captcha) {

		logger.info("Called:- method:/login with UserId:" + userId + " and Password:" + password);
		HttpSession session = request.getSession();

		String captchaStr = (String) session.getAttribute("captchaStr");
		if (!session.isNew()) {
			session.invalidate();
		}
		session = request.getSession(true);
		if (request.getHeader("x-forwarded-for") == null) {
			session.setAttribute("ip", request.getRemoteAddr());
		}
		if (captchaStr.equals(captcha)) {
			String flage = "Disabled";
			try {
				 flage = userService.authUser(userId, password);
				 logger.info("Login with UserId:"+userId+ " and Password:"+password+"");
			}
			catch(Exception e) {
			   logger.error("Error while login user with userId:"+userId+" and Password:"+password+"");
			}
			if (flage.equals("Success")) {
				String mac = null;
				String userAgent = null;

				String remoteip = request.getRemoteAddr();

				if (remoteip.equals("0:0:0:0:0:0:0:1")) {

					mac = Utils.getMacAddress();
				} else {

					mac = Utils.getClientMACAddress(remoteip);
				}

				userAgent = request.getHeader("user-agent");
				session.setAttribute("uBean", userService.getUserBean(userId));
				session.setAttribute("mac", mac);
				session.setAttribute("userAgent", userAgent);
				// 1 -> Logged In
				commonService.insertLogs(userId, "1", request);
				// If Some Things goes wrong..
				/**
				 * @Update @Ankush
				 * @since 06-12-2022
				 */
				// If Some Things goes wrong..
				try {
					if (userId.contains("sruser")) {
						if (DataEntryController.clientLoginInformation == null)
							DataEntryController.clientLoginInformation = new ArrayList<String>();
						// get user subDistrict
						ArrayList<String> allSubDistrictByUserId = commonService.getAllSubDistrictByUserId(userId, "");

						DataEntryController.clientLoginInformation.add(0,
								"SR Login with userId " + userId + " of Sub-District " + allSubDistrictByUserId
										+ " and time " + new SimpleDateFormat("dd-MM-yyyy 'at' HH:mm:ss z")
												.format(new Date(System.currentTimeMillis())));

					} else if (userId.contains("DistrictAdmin")) {
						if (DataEntryController.clientLoginInformation == null)
							DataEntryController.clientLoginInformation = new ArrayList<String>();
						// get user District
						ArrayList<String> allDistricts = commonService.getAllDistricts(userId);
						DataEntryController.clientLoginInformation.add(0,
								"District Admin Login with userId " + userId + " of District " + allDistricts
										+ " and time " + new SimpleDateFormat("dd-MM-yyyy 'at' HH:mm:ss z")
												.format(new Date(System.currentTimeMillis())));
					}
				} catch (Exception e) {
					System.out.println("Error" + e);
				}
				return "redirect:/home";
			} else {
				if (flage.equals("Disabled"))
					model.addAttribute("msg", "Your UserId has been disabled<br>Contact your Administrator");
				else
					model.addAttribute("msg", "Wrong UserId/Password");
				return "index";
			}
		}
		model.addAttribute("msg", "Invalid Captcha");
		return "index";
	}

	/* =========================USERS======1====================== */
	@RequestMapping(value = "/listUser", method = RequestMethod.GET)
	public String users(ModelMap model, HttpServletRequest request) {
		logger.info("Called:- method:/listUser");
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		// set search user district
		List<String> selectedDistrict = commonService.getAllDistricts(uId);
		model.addAttribute("selectedDistrict", selectedDistrict);
		// sub-district
		List<String> selectedSubDistrict = new ArrayList<>();
		for (String district : selectedDistrict) {
			ArrayList<String> allSubDistrictByUserId = commonService.getAllSubDistrictByUserId(uId, district);
			allSubDistrictByUserId.forEach(e -> {
				selectedSubDistrict.add(e + "(" + district + ")");
			});

		}
		model.addAttribute("selectedSubDistrict", selectedSubDistrict);

		// =============Headquarters / Head Office Register Office======================
		model.addAttribute("userForm", userDetails);
		if (userDetails.getOfficeLevel().equals("Headquarters / Head Office")) {
			if (userDetails.getUserType().equals("Administrator")) {
				model.addAttribute("headOfficePermissionAdmin", "1");
				model.addAttribute("userForm", userDetails);

			}
		}
		if (userDetails.getUserType().equals("Administrator")) {
			model.addAttribute("subDistrictUserDataViewPermissionAdmin", "1");
		}

		return "users/userDetailsForUserModule";
	}

	public Set<String> getUserDetailsForAdminHOD(ArrayList<String> district, String officeLevel) {
		logger.info("Called:- method:/getUserDetailsForAdminHOD with District:" + district + " and OfficeLevel:"
				+ officeLevel);
		ArrayList<ArrayList<String>> usersList = new ArrayList<ArrayList<String>>();
		Set<String> usersSet = new HashSet<String>();
		for (int i = 0; i < district.size(); i++) {
			ArrayList<String> users = new ArrayList<>();
			try {
				users = commonService.getAllUsersByDistrict(district.get(i));
				logger.info("Get user list through HOD Admin with District:" + district.get(i));
			} catch (Exception e) {
				logger.error("Error while fetching users list with District:" + district.get(i));
			}
			for (int j = 0; j < users.size(); j++) {
				if (commonService.getOfficeLevelByUserId(users.get(j)).equals(officeLevel)
						&& !commonService.getOfficeLevelByUserId(users.get(j)).equals("Headquarters / Head Office"))
					usersList.add(users);
			}
		}
		// ====================List convert into Set for unique User Id==============
		for (ArrayList<String> x : usersList)
			for (String y : x)
				usersSet.add(y);

		// =============================Check userid role===================
		Iterator<String> it = usersSet.iterator();
		while (it.hasNext()) {
			String item = (String) it.next();
			if (!commonService.getOfficeLevelByUserId(item).equals("Headquarters / Head Office")
					|| commonService.getUserTypeByUserId(item).equals("Administrator"))
				it.remove();
		}

		return usersSet;
	}

	Set<String> getUserDetailsForAdminDistrict(ArrayList<String> allDistrict, String officeLevel) {
		logger.info("Called:- method:/getUserDetailsForAdminDistrict with District:" + allDistrict + " and OfficeLevel:"
				+ officeLevel);
		ArrayList<ArrayList<String>> usersList = new ArrayList<ArrayList<String>>();
		Set<String> usersSet = new HashSet<String>();
		for (int i = 0; i < allDistrict.size(); i++) {
			ArrayList<String> users = null;
			try {
				users = commonService.getAllUsersByDistrict(allDistrict.get(i));
				logger.info("Get user list through District Admin with District:" + allDistrict.get(i));
			} catch (Exception e) {
				logger.error("Error while fetching users list with District:" + allDistrict.get(i));
			}
			for (int j = 0; j < users.size(); j++) {
				if (commonService.getOfficeLevelByUserId(users.get(j)).equals(officeLevel)
						&& !commonService.getOfficeLevelByUserId(users.get(j)).equals("Headquarters / Head Office"))
					usersList.add(users);
			}
		}
		// ====================List convert into Set for unique User Id==============
		for (ArrayList<String> x : usersList)
			for (String y : x)
				usersSet.add(y);

		// =============================Check userid role===================
		Iterator<String> it = usersSet.iterator();
		while (it.hasNext()) {
			String item = (String) it.next();
			if (!commonService.getOfficeLevelByUserId(item).equals("District Registrar Office")
					|| commonService.getUserTypeByUserId(item).equals("Administrator"))
				it.remove();
		}

		return usersSet;
	}

	public Set<String> getUserDetailsForAdminDeputy(ArrayList<String> allSubDistrict, String officeLevel) {
		logger.info("Called:- method:/getUserDetailsForAdminDeputy with District:" + allSubDistrict
				+ " and OfficeLevel:" + officeLevel);
		ArrayList<ArrayList<String>> usersList = new ArrayList<ArrayList<String>>();
		Set<String> usersSet = new HashSet<String>();

		try {
			for (int i = 0; i < allSubDistrict.size(); i++) {
				ArrayList<String> users = null;
				try {
					users = commonService.getAllUsersBySubDistrict(allSubDistrict.get(i));
					logger.info("Get user list through Deputy Admin with District:" + allSubDistrict.get(i));
				} catch (Exception e) {
					logger.error("Error while fetching users list with District:" + allSubDistrict.get(i));
				}
				for (int j = 0; j < users.size(); j++) {
					if (commonService.getOfficeLevelByUserId(users.get(j)).equals(officeLevel))
						usersList.add(users);
				}
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		// ====================List convert into Set for unique userid==============
		for (ArrayList<String> x : usersList)
			for (String y : x)
				usersSet.add(y);

		// =============================Check userid role===================
		Iterator<String> it = usersSet.iterator();
		while (it.hasNext()) {
			String item = (String) it.next();
			if (!commonService.getOfficeLevelByUserId(item).equals("Deputy Registrar Office")
					|| commonService.getUserTypeByUserId(item).equals("Administrator"))
				it.remove();
		}

		return usersSet;
	}

	@RequestMapping(value = "/currentUsers", method = RequestMethod.GET)
	public String currentUsers(ModelMap model, HttpServletRequest request)
			throws UnknownHostException, SocketException {

		String uId = modelInitializer.getId(request);
		if (model == null || uId == null)
			return "error";
		logger.info("Called:- method:/currentUsers with UserId:" + uId);
		Users users = (Users) request.getSession(false).getAttribute("userDetails");

		model.addAttribute("userForm", users);

		// For Verify Data Form Module - 02-12-2021
		if (users.getUserId().equals("root")) {
			model.addAttribute("verifyNewModule", "1");
		}

		return "users/userProfile";
	}

	@RequestMapping(value = "/addUser", method = RequestMethod.GET)
	public String addUser(ModelMap model, HttpServletRequest request) throws UnknownHostException, SocketException {
		String uId = modelInitializer.getId(request);
		if (model == null || uId == null)
			return "error";
		logger.info("Called:- method:/addUser with UserId:" + uId);

		if (!model.containsAttribute("userForm")) {
			model.addAttribute("userForm", new Users());
		}

		/* model.addAttribute("userForm", new Users()); */
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		try {
			// =============Headquarters / Head Office Register Office======================
			if (userDetails.getOfficeLevel().equals("Headquarters / Head Office")) {
				if (userDetails.getUserType().equals("Administrator")) {
					model.addAttribute("allUserDropdownPermissionAdmin", "1");
					model.addAttribute("headOfficePermissionAdmin", "1");
					logger.info(
							"Assign All User Dropdown Permission and Head Office Permission Admin with UserId:" + uId);
				} else {
					model.addAttribute("allUserDropdownPermissionAdmin", "");
					model.addAttribute("headOfficePermissionAdmin", "1");
					logger.info("Assign Head Office Permission Admin with UserId:" + uId);
				}
			}
			// =============District Registrar Office======================
			if (userDetails.getOfficeLevel().equals("District Registrar Office")) {
				if (userDetails.getUserType().equals("Administrator")) {
					model.addAttribute("allUserDropdownPermissionAdmin", "1");
					model.addAttribute("districtRegistrarOfficePermissionAdmin", "1");
					logger.info("Assign All User Dropdown Permission and District Office Permission Admin with UserId:"
							+ uId);

				} else {
					model.addAttribute("userDropdownPermissionAdmin", "");
					model.addAttribute("districtRegistrarOfficePermissionAdmin", "");
					logger.info("Assign No Permission with UserId:" + uId);
				}
			}
			// =============Deputy Registrar Office======================
			if (userDetails.getOfficeLevel().equals("Deputy Registrar Office")) {
				if (userDetails.getUserType().equals("Administrator")) {
					model.addAttribute("allUserDropdownPermissionAdmin", "1");
					model.addAttribute("deputyRegistrarOfficePermissionAdmin", "1");
					logger.info("Assign All User Dropdown Permission and Deputy Office Permission Admin with UserId:"
							+ uId);
				} else {
					model.addAttribute("userDropdownPermissionAdmin", "");
					model.addAttribute("deputyRegistrarOfficePermissionAdmin", "");
					logger.info("Assign No Permission with UserId:" + uId);
				}
			}
		} catch (Exception e) {
			logger.error("Error e:" + e);
		}

		model.addAttribute("subDistrictUserDataViewPermissionAdmin", "1");
		return "users/users";
	}

	/*
	 * === === === == == == === == == === == === == == ====SaveUser===
	 * ================= ======== ===
	 */
	@RequestMapping(value = "/saveUser", method = RequestMethod.POST)
	public String addUser(HttpServletRequest request, @ModelAttribute("userForm") Users user, ModelMap model,
			@RequestParam(value = "subDistrict", required = false) String[] subDistrict,
			@RequestParam(value = "district", required = false) String[] districts,
			RedirectAttributes flashAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		logger.info("Called:- method:/saveUser with Users Object:" + user + " and Districts:" + districts
				+ " and subDistrict:" + subDistrict + " with UserId:" + uId);
		// Validation

		if (districts == null) {
			flashAttributes.addFlashAttribute("msg", "District is mandatory!");
		} else if (subDistrict == null) {
			flashAttributes.addFlashAttribute("msg", "Sub-District is mandatory!");
		} else if (userService.isUserIdExists(user.getUserId()))
			flashAttributes.addFlashAttribute("msg", "This is UserId already exists!");
		else if (user.getUserType().equals(" ") || user.getUserType() == null)
			flashAttributes.addFlashAttribute("msg", "User Type cannot be null");
		else {
			try {
				userService.insertOrUpdateUser(user);
				logger.info("Adding user Details through UserId:" + uId + " with User Details:" + user.getUserId() + ","
						+ user.getFirstName() + "," + user.getLastName() + "," + user.getEmailId() + ","
						+ user.getMobileNo() + "," + user.getUserType() + "," + user.getOfficeLevel() + ","
						+ user.getDistrict() + "," + user.getSubDistrict());
			} catch (Exception e) {
				logger.error("Error while adding user Details through UserId:" + uId + " with User Details:" + user, e);
			}
			if (user.getUserType().equals("Administrator") || user.getUserType().equals("User")) {
				int count1 = 1;
				String[] district = request.getParameterValues("district");
				ArrayList<UserDistrict> userDistricts = new ArrayList<UserDistrict>();
				for (String district2 : district) {
					if (count1 < district2.length()) {
						UserDistrict userDistrict = new UserDistrict();
						userDistrict.setDistrict(district2.substring(0, district2.lastIndexOf("(")));
						userDistricts.add(userDistrict);
						userDistrict.setUserId(user.getUserId());
						count1++;
					}
				}

				String[] subDistricts = request.getParameterValues("subDistrict");
				ArrayList<UserSubRegistrar> userSubRegistrar = new ArrayList<UserSubRegistrar>();
				int count = 1;
				for (String subDistrict2 : subDistricts) {
					if (subDistrict2 != null && subDistrict2.length() > 0 && !subDistrict2.equals("\r\n")) {
						if (count <= subDistricts.length) {
							UserSubRegistrar userSubDistrict = new UserSubRegistrar();
							if (subDistrict2.indexOf("(") != -1) {
								userSubDistrict.setDistrict(subDistrict2.substring(subDistrict2.lastIndexOf("(") + 1,
										subDistrict2.lastIndexOf(")")));
							} else {
								userSubDistrict.setDistrict(subDistrict2);
							}
							if (subDistrict2.indexOf("(") != -1) {
								userSubDistrict
										.setSubregistrar(subDistrict2.substring(0, subDistrict2.lastIndexOf("(")));
							} else {
								userSubDistrict.setSubregistrar(subDistrict2);
							}
							userSubRegistrar.add(userSubDistrict);
							userSubDistrict.setUserId(user.getUserId());
							count++;
						}
					}
				}
				try {
					userService.insertOrUpdateUserDistricts(userDistricts);
					logger.info("Adding Data in UserDistrict Table");
				} catch (Exception e) {
					logger.error("Error While Adding Data in UserDistrict Table");
				}
				try {
					userService.insertOrUpdateUserSubDistricts(userSubRegistrar);
					logger.info("Adding Data in UserSubDistrict Table");
				} catch (Exception e) {
					logger.error("Error While Adding Data in UserSubDistrict Table");
				}
			}

			flashAttributes.addFlashAttribute("msg", "UserId is created successfully.");
			commonService.insertLogs(uId, "Created UserId:" + user.getUserId() + ".", request);

		}
		return "redirect:/addUser";
	}

	@RequestMapping(value = "/userDetails", method = RequestMethod.POST)
	public String userDetails(ModelMap model, HttpServletRequest request, @RequestParam("userId") String userId,
			RedirectAttributes flashAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		logger.info("Called:- method:/userDetails with UserId Object:" + userId);

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		model.addAttribute("subDistrictUserDataViewPermissionAdmin", "1");

		if (userId.contains("("))
			userId = userId.substring(0, userId.lastIndexOf("("));

		if (userId.equals("Select") | userId.equals("\r\n")) {
			flashAttributes.addFlashAttribute("msg", "UserId is not blank.");

			return "redirect:listUser";
		}

		Users user = userService.getUserDetails(userId);

		model.addAttribute("userForm", user);
		if (userId.equals(uId))
			model.addAttribute("read", "false");
		else
			model.addAttribute("read", "true");

		// set search user district

		List<String> selectedDistrict = commonService.getAllDistricts(userId);
		model.addAttribute("selectedDistrict", selectedDistrict);
		// sub-district
		List<String> selectedSubDistrict = new ArrayList<>();
		for (String district : selectedDistrict) {
			ArrayList<String> allSubDistrictByUserId = commonService.getAllSubDistrictByUserId(userId, district);
			allSubDistrictByUserId.forEach(e -> {
				selectedSubDistrict.add(e + "(" + district + ")");
			});

		}
		model.addAttribute("selectedSubDistrict", selectedSubDistrict);

		if (user.getUserType().equals("Administrator") || user.getUserType().equals("User")) {

			if (user.getOfficeLevel().equals("Headquarters / Head Office")) {

				if (userDetails.getUserType().equals("Administrator")) {
					model.addAttribute("headOfficePermissionAdmin", "1");
				} else {
					model.addAttribute("headOfficePermissionAdmin", "");
				}

			}
			if (user.getOfficeLevel().equals("District Registrar Office")) {
				if (userDetails.getUserType().equals("Administrator")) {
					model.addAttribute("districtRegistrarOfficePermissionAdmin", "1");
				} else {
					model.addAttribute("districtRegistrarOfficePermissionAdmin", "");
				}

			}

			if (user.getOfficeLevel().equals("Deputy Registrar Office")) {

				if (userDetails.getUserType().equals("Administrator")) {
					model.addAttribute("deputyRegistrarOfficePermissionAdmin", "1");
				} else {
					model.addAttribute("deputyRegistrarOfficePermissionAdmin", "");
				}

			}
		}

		return "users/userDetailsForUserModule";
	}

	@RequestMapping(value = "/updateUser", method = RequestMethod.POST)
	public String updateUser(HttpServletRequest request, @ModelAttribute("userForm") Users user,
			RedirectAttributes flashAttributes) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		logger.info("Called:- method:/updateUser with UserId:" + uId);

		// Validation
		if (request.getParameterValues("district") == null) {
			flashAttributes.addFlashAttribute("msg", "District is mandatory!");
		} else if (request.getParameterValues("subDistrict") == null) {
			flashAttributes.addFlashAttribute("msg", "Sub-District is mandatory!");
		}
		userService.insertOrUpdateUser(user);
		if (user.getOfficeLevel().equals("Headquarters / Head Office")) {
			flashAttributes.addFlashAttribute("msg", "UserId is updated successfully.");
			commonService.insertLogs(uId, "Updated UserId:" + uId + ".", request);
			return "redirect:/currentUsers";
		}

		else if (user.getUserType().equals("Administrator")) {

			ArrayList<UserDistrict> userDistricts = new ArrayList<UserDistrict>();
			ArrayList<UserSubRegistrar> userSubRegistrars = new ArrayList<UserSubRegistrar>();

			int count1 = 1;
			String[] district = request.getParameterValues("district");
			if (!(district == null)) {
				List<String> districtList = new ArrayList<String>();

				for (String s : district) {
					if (s != null && s.length() > 0) {
						districtList.add(s);
					}
				}

				district = districtList.toArray(new String[districtList.size()]);

				for (String district2 : district) {
					if (count1 < district2.length()) {
						UserDistrict userDistrict = new UserDistrict();
						userDistrict.setDistrict(district2.substring(0, district2.lastIndexOf("(")));
						userDistricts.add(userDistrict);
						userDistrict.setUserId(user.getUserId());
						count1++;
					}
				}

				String[] subDistricts = request.getParameterValues("subDistrict");

				List<String> subDistrictList = new ArrayList<String>();

				for (String s : subDistricts) {
					if (s != null && s.length() > 0 && !s.equals("\r\n")) {
						subDistrictList.add(s);
					}
				}

				district = subDistrictList.toArray(new String[subDistrictList.size()]);

				int count = 0;
				for (String subDistrict2 : subDistrictList) {
					if (subDistrict2 != null && subDistrict2.length() > 0)

						if (count < subDistricts.length) {
							UserSubRegistrar userSubDistrict = new UserSubRegistrar();
							if (subDistrict2.indexOf("(") != -1) {
								userSubDistrict.setDistrict(subDistrict2.substring(subDistrict2.lastIndexOf("(") + 1,
										subDistrict2.lastIndexOf(")")));
							} else
								userSubDistrict.setDistrict(subDistrict2);
							if (subDistrict2.indexOf("(") != -1) {
								userSubDistrict
										.setSubregistrar(subDistrict2.substring(0, subDistrict2.lastIndexOf("(")));
							} else {
								userSubDistrict.setSubregistrar(subDistrict2);
							}
							userSubRegistrars.add(userSubDistrict);
							userSubDistrict.setUserId(user.getUserId());
							count++;
						}

				}
				try {
					userService.insertOrUpdateUserDistricts(userDistricts);
					logger.info("Updating");
				} catch (Exception e) {
					logger.info("Called:- method:/updateUser with UserId:" + uId);
				}

				userService.insertOrUpdateUserSubDistricts(userSubRegistrars);
			} else {
				flashAttributes.addFlashAttribute("msg", "UserId is updated successfully.");
				commonService.insertLogs(uId, "Updated UserId:" + uId + ".", request);
				return "redirect:/currentUsers";
			}
		} else {

			ArrayList<UserDistrict> userDistricts = new ArrayList<UserDistrict>();
			ArrayList<UserSubRegistrar> userSubRegistrars = new ArrayList<UserSubRegistrar>();

			int count1 = 1;
			String[] district = request.getParameterValues("district");
			if (!(district == null)) {
				List<String> districtList = new ArrayList<String>();

				for (String s : district) {
					if (s != null && s.length() > 0) {
						districtList.add(s);
					}
				}

				district = districtList.toArray(new String[districtList.size()]);

				for (String district2 : district) {
					if (count1 < district2.length()) {
						UserDistrict userDistrict = new UserDistrict();
						if (district2.indexOf("(") != -1) {
							userDistrict.setDistrict(district2.substring(0, district2.lastIndexOf("(")));
						} else {
							userDistrict.setDistrict(district2);
						}
						userDistricts.add(userDistrict);
						userDistrict.setUserId(user.getUserId());
						count1++;
					}
				}

				String[] subDistricts = request.getParameterValues("subDistrict");

				List<String> subDistrictList = new ArrayList<String>();

				for (String s : subDistricts) {
					if (s != null && s.length() > 0 && !s.equals("\r\n")) {
						subDistrictList.add(s);
					}
				}

				district = subDistrictList.toArray(new String[subDistrictList.size()]);

				int count = 0;
				for (String subDistrict2 : subDistrictList) {
					if (subDistrict2 != null && subDistrict2.length() > 0)

						if (count < subDistricts.length) {
							UserSubRegistrar userSubDistrict = new UserSubRegistrar();
							if (subDistrict2.indexOf("(") != -1) {
								userSubDistrict.setDistrict(subDistrict2.substring(subDistrict2.lastIndexOf("(") + 1,
										subDistrict2.lastIndexOf(")")));
							} else {
								userSubDistrict.setDistrict(subDistrict2);
							}
							if (subDistrict2.indexOf("(") != -1) {
								userSubDistrict
										.setSubregistrar(subDistrict2.substring(0, subDistrict2.lastIndexOf("(")));
							} else {
								userSubDistrict.setSubregistrar(subDistrict2);
							}
							userSubRegistrars.add(userSubDistrict);
							userSubDistrict.setUserId(user.getUserId());
							count++;
						}

				}
				userService.insertOrUpdateUserDistricts(userDistricts);
				userService.insertOrUpdateUserSubDistricts(userSubRegistrars);
			} else {
				flashAttributes.addFlashAttribute("msg", "UserId is updated successfully.");
				// 3 -> Updated User with id with user +
				commonService.insertLogs(uId, "3 " + user.getUserId() + "", request);

				return "redirect:/currentUsers";
			}

		}

		flashAttributes.addFlashAttribute("msg", "UserId is updated successfully.");
		// 3 -> Updated User with id with user +
		commonService.insertLogs(uId, "3 " + user.getUserId() + "", request);
		return "redirect:/listUser";

	}

	@RequestMapping(value = "/removeUser", method = RequestMethod.GET)
	public String removeUser(HttpServletRequest request, @RequestParam("userId") String userId,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		userService.removeUser(userId);
		commonService.insertLogs(uId, "Removed User with id with user +" + userId + " By User-Id:" + uId, request);

		flashAttributes.addFlashAttribute("msg", "UserId has been removed successfully.");
		return "redirect:/listUser";
	}

	@RequestMapping(value = "/logout", method = RequestMethod.GET)
	public String logout(HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "index";
		// 2-> Logged Out
		commonService.insertLogs(uId, "2", request);
		HttpSession session = request.getSession(false);
		session.removeAttribute("uBean");
		session.invalidate();
		return "index";
	}

	@RequestMapping(value = "/addNewLocation", method = RequestMethod.POST)
	public String addNewLocation(HttpServletRequest request, @ModelAttribute("location") District location,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		boolean flag = userService.addNewLocation(location);
		if (flag == true) {
			commonService.insertLogs(uId, "Add New Location:" + location + ".", request);
			flashAttributes.addFlashAttribute("msg", "New Location has been added successfully.");
		} else {
			flashAttributes.addFlashAttribute("msg", "Location is already exist.");
		}

		return "redirect:/users";
	}
}

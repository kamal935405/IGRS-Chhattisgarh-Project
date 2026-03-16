package com.ak.controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

import javax.net.ssl.HttpsURLConnection;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.ModelMap;

import com.ak.beans.Keys;
import com.ak.beans.UserBean;
import com.ak.beans.UserUploadBean;
import com.ak.beans.UserVerifyBean;
import com.ak.modals.Balod;
import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.UserService;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

/*
 *	@Author
 *	Preeti Rani
*/

@Component("modelInitializer")
public class ModelInitializer {
	@Autowired
	private CommonService commonService;
	@Autowired
	private Keys keys;
	@Autowired
	private UserService userService;

	/*
	 * @InitBinder("BalodForm") public void initBinder7(WebDataBinder
	 * binder, @RequestParam(value = "dateOfRegistration") String
	 * dateOfRegistration,
	 * 
	 * @RequestParam(value = "dateOfExecution") String dateOfExecution) {
	 * SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	 * dateFormat.setLenient(false); if (dateOfRegistration.isEmpty()) {
	 * binder.registerCustomEditor(Date.class, "dateOfRegistration", new
	 * CustomDateEditor(dateFormat, true)); } else {
	 * System.out.println("it is not null"); } if (dateOfExecution.isEmpty()) {
	 * binder.registerCustomEditor(Date.class, "dateOfExecution", new
	 * CustomDateEditor(dateFormat, true)); } else {
	 * System.out.println("it is not null"); } }
	 */

	public ModelMap initializeModel(ModelMap model, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null || getId(request) == null)
			return null;
		model.addAttribute("user", getId(request));
		model = getRights(model, request);

		return model;
	}
	
	public ModelMap initializeModelUpload(ModelMap model, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null || getIdUpload(request) == null)
			return null;
		model.addAttribute("uploadUser", getIdUpload(request));
		model = getUploadRights(model, request);
		return model;
	}
	
	public ModelMap initializeModelVerify(ModelMap model, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null || getIdVerify(request) == null)
			return null;
		model.addAttribute("verifyUser", getIdVerify(request));
		model = getUploadRights(model, request);
		return model;
	}
	
	public ModelMap getUploadRights(ModelMap model, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		UserUploadBean uBean = (UserUploadBean) session.getAttribute("uUploadBean");
		if (uBean.getUpload())
			model.addAttribute("uploadDataEntry", "1");
		return model;
	}

	public String getId(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null)
			return null;
		UserBean uBean = (UserBean) session.getAttribute("uBean");
		if (uBean == null)
			return null;
		return uBean.getUserId();
	}
	
	public String getIdUpload(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null)
			return null;
		UserUploadBean uUploadBean = (UserUploadBean) session.getAttribute("uUploadBean");
		if (uUploadBean == null)
			return null;
		return uUploadBean.getUserId();
	}
	
	public String getIdVerify(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null)
			return null;
		UserVerifyBean uVerifyBean = (UserVerifyBean) session.getAttribute("uVerifyBean");
		if (uVerifyBean == null)
			return null;
		return uVerifyBean.getUserId();
	}

	public String getIdModule(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		UserBean uBean = (UserBean) session.getAttribute("uBean");
		return uBean.getUserType();
	}

	public ModelMap getRights(ModelMap model, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		UserBean uBean = (UserBean) session.getAttribute("uBean");
		if (uBean.getUpload()) {
			model.addAttribute("upload", "1");
			
			//update by ankush on 16-12-2021
			//model.addAttribute("bulkUploadView", "1");
		}
		if (uBean.getView())
			model.addAttribute("view", "1");
		if (uBean.getDownload())
			model.addAttribute("download", "1");
		if (uBean.getPrint())
			model.addAttribute("print", "1");
		if (uBean.getUpdate())
			model.addAttribute("update", "1");
		if (uBean.getVerify())
			model.addAttribute("verify", "1");
		if (uBean.getReport())
			model.addAttribute("report", "1");
		if (uBean.getLogs())
			model.addAttribute("track", "1");
		if (uBean.getRegisterFile())
			model.addAttribute("registerFile", "1");
		if(uBean.getUserType().equals("Administrator") || uBean.getVerify() == true) {
			model.addAttribute("notify", "1");
		}
		return model;
	}

	public ArrayList<String> getDepartments(HttpServletRequest request) {
		

		ArrayList<String> userDepartments = commonService.getAllDepartments();

		return userDepartments;
	}

	
	public ModelMap getSubDistrictObject(ModelMap model, String subDistrict) {
		
			model.addAttribute("BalodForm", new Balod());
			model.addAttribute("RejectForm", new DocumentReject());
			model.addAttribute("ApproveForm", new DocumentApproved());
		
		return model;
	}

	public String getView(String department) {

		if (department.equals("Department1"))
			return "Department1";
		else if (department.equals("Health"))
			return "Health";
		else if (department.equals("Daycare"))
			return "Daycare";
		else
			return "constr";
	}
	
	public String getSubDistrictView(String subDistrict) {

			return "Balod";
	}
	
	/*-----------------------------------------------------------------------
	------------------ Translate Method -----------------------------------
	------------------------------------------------------------------------*/
	@SuppressWarnings("deprecation")
	String translte(String text, String from, String to) {
		String googleKey = keys.getGoogleKey();
		StringBuilder result = new StringBuilder();
		try {
			String encodedText = URLEncoder.encode(text, "UTF-8");
			String urlStr = "https://www.googleapis.com/language/translate/v2?key=" + googleKey + "&q=" + encodedText
					+ "&target=" + to + "&source=" + from;

			URL url = new URL(urlStr);

			HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
			InputStream stream;
			if (conn.getResponseCode() == 200) // success
			{
				stream = conn.getInputStream();
			} else
				stream = conn.getErrorStream();

			BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
			String line;
			while ((line = reader.readLine()) != null) {
				result.append(line);
			}

			JsonParser parser = new JsonParser();

			JsonElement element = parser.parse(result.toString());

			if (element.isJsonObject()) {
				JsonObject obj = element.getAsJsonObject();
				if (obj.get("error") == null) {
					String translatedText = obj.get("data").getAsJsonObject().get("translations").getAsJsonArray()
							.get(0).getAsJsonObject().get("translatedText").getAsString();
					return translatedText;

				}
			}

			if (conn.getResponseCode() != 200) {
				System.err.println(result);
			}

		} catch (IOException | JsonSyntaxException ex) {
			System.err.println(ex.getMessage());
		}

		return null;
	}

	// create by ankush on 18-01-2022
	public void initializeSession(HttpServletRequest request, Users userDetails) {
		HttpSession session = request.getSession(false);

		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();
		String uId = userDetails.getUserId();

		// common data for all users
		session = getRightsForSession(session);
		session = getAuthority(session, userDetails);
		session.setAttribute("userDetails", userDetails);
		session.setAttribute("uId", uId);
		session.setAttribute("user", uId);
		// For Menu Pages Heading
		session.setAttribute("officeLevel", officeLevel);
		session.setAttribute("userType", userType);

		// =============Headquarters / Head Office Register Office======================
		if (officeLevel.equals("Headquarters / Head Office")) {
			session.setAttribute("allDistricts", userService.getDistrict());
			session.setAttribute("allSubDistrict", commonService.getAllSubDistrict());
			/* session.setAttribute("subDistrict", commonService.getAllSubDistrict()); */
			if (userType.equals("Administrator")) {
				session.setAttribute("subDistrictUserDataViewPermissionAdmin", "1");
			} else {
				session.setAttribute("subDistrictUserDataViewPermissionAdmin", "");
			}
		}

		// =============Deputy Register Office======================
		if (officeLevel.equals("District Registrar Office")) {
			session.setAttribute("allDistricts", commonService.getAllDistricts(uId));
			session.setAttribute("allSubDistrict", commonService.getAllSubDistrictByUserId(uId, ""));
			if (userType.equals("Administrator")) {
				session.setAttribute("subDistrictUserDataViewPermissionAdmin", "1");
			} else {
				session.setAttribute("subDistrictUserDataViewPermissionAdmin", "");
			}
		}

		if (officeLevel.equals("Deputy Registrar Office")) {
			ArrayList<String> allSubDistrict = commonService.getAllSubDistrictByUserId(uId, "");
			session.setAttribute("allDistricts", commonService.getAllDistricts(uId));
			session.setAttribute("allSubDistrict", allSubDistrict);
		}
		
		if (userDetails.getUserType().equals("Administrator")) {
			session.setAttribute("admin", "1");
		}

		// for only root
		if (uId.equals("root")) {
			session.setAttribute("DeleteButton", "1");
		}
	}

	private HttpSession getRightsForSession(HttpSession session) {
		UserBean uBean = (UserBean) session.getAttribute("uBean");
		if (uBean.getUpload()) {
			session.setAttribute("upload", "1");
			// update by ankush on 16-12-2021
			// model.addAttribute("bulkUploadView", "1");
		}
		if (uBean.getView())
			session.setAttribute("view", "1");
		if (uBean.getDownload())
			session.setAttribute("download", "1");
		if (uBean.getPrint())
			session.setAttribute("print", "1");
		if (uBean.getUpdate())
			session.setAttribute("update", "1");
		if (uBean.getVerify())
			session.setAttribute("verify", "1");
		if (uBean.getReport())
			session.setAttribute("report", "1");
		if (uBean.getLogs())
			session.setAttribute("track", "1");
		if (uBean.getRegisterFile())
			session.setAttribute("registerFile", "1");
		if (uBean.getUserType().equals("Administrator") || uBean.getVerify() == true) {
			session.setAttribute("notify", "1");
		}
		return session;
	}

	private HttpSession getAuthority(HttpSession model, Users userDetails) {
		if (userDetails.getUserId().equals("root")
				&& userDetails.getOfficeLevel().equals("Headquarters / Head Office")) {
			model.setAttribute("registerReturnForm", "1");
			model.setAttribute("validationReportView", "1");
			model.setAttribute("missingVolumeView", "1");
			model.setAttribute("missingPDFView", "1");
			model.setAttribute("testingModule", "1");
			model.setAttribute("csvUploadView", "1");
			model.setAttribute("bulkUploadView", "1");
			model.setAttribute("verifyUploadDateUser", "1");
			model.setAttribute("allMissingPDF", "1");
			model.setAttribute("upload1", "1");
			model.setAttribute("check", "1");
			// for total Pages+total Pages
			model.setAttribute("totalPages", "1");
			model.setAttribute("totalPage", "1");

			return model;
		} else if (!userDetails.getUserId().equals("root")
				&& userDetails.getOfficeLevel().equals("Headquarters / Head Office")) {
			// IGRS HOD
			model.setAttribute("missingVolumeView", "1");
			// for total Pages+total Pages
			model.setAttribute("totalPages", "1");
			return model;
		} else if (userDetails.getUserId().contains("DistrictAdmin")
				&& userDetails.getOfficeLevel().equals("District Registrar Office")
				&& userDetails.getVerify() == true) {
			// IGRS District
			model.setAttribute("validationReportView", "1");
			model.setAttribute("trackVerification", "1");
			model.setAttribute("missingVolumeView", "1");
			// for total Pages+total Pages
			model.setAttribute("totalPages", "1");
			return model;
		} else if (((userDetails.getUserId().contains("AdminSubRegistrar")
				&& userDetails.getOfficeLevel().equals("Deputy Registrar Office"))
				|| (userDetails.getUserId().contains("sruser")
						&& userDetails.getOfficeLevel().equals("Deputy Registrar Office")
						&& userDetails.getUpload() == false))
				&& userDetails.getVerify() == true) {
			// IGRS Sub-Registrar
			model.setAttribute("validationReportView", "1");
			model.setAttribute("trackVerification", "1");
			model.setAttribute("missingVolumeView", "1");
			// for total Pages+total Pages
			model.setAttribute("totalPages", "1");
			return model;
		} else if ((userDetails.getUserId().contains("UploadUser") && userDetails.getUpload() == true
				&& userDetails.getOfficeLevel().equals("District Registrar Office"))) {
			// NEEL Upload User
			model.setAttribute("registerReturnForm", "1");
			// model.addAttribute("validationReportView", "1");
			model.setAttribute("missingVolumeView", "1");
			model.setAttribute("missingPDFView", "1");
			model.setAttribute("csvUploadView", "1");
			model.setAttribute("bulkUploadView", "1");
			model.setAttribute("allMissingPDF", "1");
			model.setAttribute("upload1", "1");
			model.setAttribute("pendingFilesUser", "1");
			model.setAttribute("check", "1");
			// for total Pages+total Pages
			model.setAttribute("totalPage", "1");

			return model;
		} else if ((userDetails.getOfficeLevel().equals("Deputy Registrar Office")
				&& userDetails.getUserId().contains("USRUser") && userDetails.getUpload() == true)
				|| (userDetails.getOfficeLevel().equals("Deputy Registrar Office")
						&& (userDetails.getUserId().contains("UploadUser")
								|| userDetails.getUserId().contains("sruser"))
						&& userDetails.getUpload() == true)) {
			// NEEL Upload User
			model.setAttribute("registerReturnForm", "1");
			// model.addAttribute("validationReportView", "1");
			model.setAttribute("missingVolumeView", "1");
			model.setAttribute("missingPDFView", "1");
			model.setAttribute("csvUploadView", "1");
			model.setAttribute("bulkUploadView", "1");
			model.setAttribute("allMissingPDF", "1");
			// model.addAttribute("upload1", "1");
			// for total Pages+total Pages
			model.setAttribute("totalPage", "1");

			return model;
		}
		model.setAttribute("pendingFilesUser", "1");
		model.setAttribute("totalPages", "1");
		return model;
	}
}
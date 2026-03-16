package com.ak.controllers;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.beans.UserBean;
import com.ak.daos.DistrictDao;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Register;
import com.ak.modals.Users;
import com.ak.services.CommonService;
import com.ak.services.DistrictService;
import com.ak.services.FileInfoService;
import com.ak.services.UserService;
import com.ak.services.VolumeSequenceService;
import com.ak.utils.FileUtils;
import com.ak.utils.Utils;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

@Controller
@SuppressWarnings("unchecked")
public class FileTracking {

	@Autowired
	ModelInitializer modelInitializer;

	@Autowired
	Utils utils;

	@Autowired
	private FileUtils FileUtils;

	@Autowired
	Keys keys;

	@Autowired
	private VolumeSequenceService volumeSequenceService;
	
	@Autowired
	private CommonService commonService;

	@Autowired
	private CommonController commonController;

	@Autowired
	private UserService userService;

	@Autowired
	private DistrictService districtService;

	@Autowired
	private DistrictDao districtDao;

	@Autowired
	private FileController filecontroller;

	@Autowired
	private FileInfoService fileInfoService;

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Search File
	 * Page----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/searchFile", method = RequestMethod.GET)
	public String searchFile(ModelMap model, HttpServletRequest request, HttpServletResponse response)
			throws IOException {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null)
			return "error";

		model.addAttribute("RegisterForm", new Register());
		return "searchFile";
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for retrieve search file
	 * data----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */
	@RequestMapping(value = "/retrieveFile", method = RequestMethod.POST, consumes = "application/json;charset=UTF-8", produces = "application/json;charset=UTF-8")
	public @ResponseBody ArrayList<Register> retrieveFile(@RequestBody Register register, ModelMap model,
			HttpServletRequest request) {

		String uId = modelInitializer.getId(request);

		if (uId == null) {
			return null;
		}
		ArrayList<String> params = utils.generateFileSearchParams(register);
		// For generate report
		request.getSession(false).setAttribute("params1", params);

		ArrayList<Register> records = null;
		records = commonService.retrieveFileSerachRecords(params);

		for (Register data : records) {
			try {
				String returnDate = data.getReturnDate();
				if (!(returnDate.equals("NA") || returnDate.equals("") || returnDate.equals(null))) {
					if (returnDate.contains("-")) {
						String[] split = returnDate.split("-");
						if (split[0].length() == 2) {
							String yyyy = split[2];
							String mm = split[1];
							String dd = split[0];

							String newDate = (new StringBuilder()).append(yyyy).append("-").append(mm).append("-")
									.append(dd).toString();
							data.setReturnDate(newDate);
						}
					} else if (returnDate.equals("NA") || returnDate.equals("")) {

						data.setReturnDate("  ");
					} else
						data.setReturnDate(returnDate);
				}
			} catch (Exception e) {
			}
		}

		if (records.isEmpty())
			model.addAttribute("msg", "Sorry No Record was Found!");
		else {
			request.getSession(false).setAttribute("params1", params);
			model.addAttribute("records", records);

		}
		return records;

	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for retrieve search file
	 * data----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */
	@RequestMapping(value = "/retrieveFile", method = RequestMethod.POST)
	public String retrieveFile1(@ModelAttribute("RegisterForm") Register register, ModelMap model,
			HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String district = register.getDistrict();
		String subDistrict = register.getSubDistrict();

		request.getSession(false).setAttribute("subDistrict", subDistrict);
		request.getSession(false).setAttribute("district", district);

		if (register.getDistrict().equals("Select"))
			model.addAttribute("msg", "District cannot be null");
		else if (register.getSubDistrict() == null || register.getSubDistrict().equals("Select"))
			model.addAttribute("msg", "Sub-District cannot be null");
		else {

			if (register.getReturnDate().contains("-"))
				register.setReturnDate(String.join("-", register.getReturnDate().split("-")[2],
						register.getReturnDate().split("-")[1], register.getReturnDate().split("-")[0]));
			if (register.getCollectionDate().contains("-"))
				register.setCollectionDate(String.join("-", register.getCollectionDate().split("-")[2],
						register.getCollectionDate().split("-")[1], register.getCollectionDate().split("-")[0]));

			ArrayList<String> params = utils.generateFileSearchParams(register);
			ArrayList<Register> records = null;
			records = commonService.retrieveFileSerachRecords1(params);

			if (records.isEmpty())
				model.addAttribute("msg", "Sorry No Record was Found!");
			else {
				request.getSession(false).setAttribute("params", params);
				model.addAttribute("records", records);

			}

		}

		return "validationReport";

	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Register file data
	 * view----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */

	@RequestMapping(value = "/register", method = RequestMethod.GET)
	public String register(ModelMap model, HttpServletRequest request, HttpServletResponse response)
			throws IOException {

		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getUpload() == false)
			return "error";
		model.addAttribute("RegisterForm", new Register());

		return "register";
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Save Register file
	 * data----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */

	@RequestMapping(value = "/registerFiles", method = RequestMethod.POST)
	public String registerFiles(HttpServletRequest request, @ModelAttribute("RegisterForm") Register register,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		if (register.getSno() == 0) {
		boolean flag=commonService.isVolumnNumberExists(register.getVolumeNumber(), register.getDistrict(),
					register.getSubDistrict().substring(0, register.getSubDistrict().lastIndexOf("(")));
		if(register.getSubDistrict().substring(0, register.getSubDistrict().lastIndexOf("(")).equals("Balrampur") && register.getDistrict().equals("Sarguja"))
		{
			//Due to duplicate Volume in every Year
			flag=false;
			
		}
			if (!flag) {

				// Validation for important input field
				if (register.getNoOfDocuments().equals(""))
					flashAttributes.addFlashAttribute("msg", "No. of document cannot be null");
				else if (register.getVolumeNumber().equals(""))
					flashAttributes.addFlashAttribute("msg", "Volumn No. cannot be null");
				else if (register.getDistrict().equals("") || register.getDistrict().equals("Select"))
					flashAttributes.addFlashAttribute("msg", "District cannot be null");
				else if (register.getSubDistrict() == null || register.getSubDistrict().equals("Select"))
					flashAttributes.addFlashAttribute("msg", "Sub-District cannot be null");
				else if (register.getTotalPages().equals(""))
					flashAttributes.addFlashAttribute("msg", "Total Pages cannot be null");
				else if (register.getReturnedTo().equals(""))
					flashAttributes.addFlashAttribute("msg", "Returned To cannot be null");
				else if (register.getOfficialsNameReturner() == null)
					flashAttributes.addFlashAttribute("msg", "Officials Name Returner cannot be null");
				else if (register.getReturnDate() == "" || register.getReturnDate() == null)
					flashAttributes.addFlashAttribute("msg", "Return Date cannot be null");
				else if (register.getCollectedFrom().equals(""))
					flashAttributes.addFlashAttribute("msg", "Collected From cannot be null");
				else if (register.getOfficialsNameCollector().equals(""))
					flashAttributes.addFlashAttribute("msg", "Officials Name Collector cannot be null");
				else if (register.getVendorName().equals(""))
					flashAttributes.addFlashAttribute("msg", "Vendor Name cannot be null");
				else {
					if (register.getSubDistrict().indexOf("(") != -1) {
						register.setSubDistrict(
								register.getSubDistrict().substring(0, register.getSubDistrict().lastIndexOf("(")));
					} else {
						flashAttributes.addFlashAttribute("msg", "Document Number Invalid");
					}

					if (!register.getCollectionDate().equals("")) {
						// formatting Collection Date to dd/mm/yyyy format
						String date = register.getCollectionDate();

						String[] g = date.split("-");
						String formatedDate = String.join("-", g[2], g[1], g[0]);
						register.setCollectionDate(formatedDate);
					} else
						register.setCollectionDate("NA");
					register = isBlack(register);

					// Fix Vender Name

					commonService.saveRegisterFile(register);
					commonService.insertLogs(uId,
							"Add New File Data with volumn No:" + register.getVolumeNumber() + ".", request);
					flashAttributes.addFlashAttribute("msg", "Add New File Data have been added successfully.");
				}
			} else {
				flashAttributes.addFlashAttribute("msg", "Add New File Data with volumn is already exist.");
			}
		} else {
			// Validation for important input field
			if (register.getReturnedTo().equals(""))
				flashAttributes.addFlashAttribute("msg", "Returned To cannot be null");
			else if (register.getOfficialsNameReturner() == null)
				flashAttributes.addFlashAttribute("msg", "Officials Name Returner cannot be null");
			else if (register.getReturnDate() == "" || register.getReturnDate() == null)
				flashAttributes.addFlashAttribute("msg", "Return Date cannot be null");
			else {

				if (register.getReturnDate().contains("-"))
					if (register.getReturnDate().split("-")[2].length() == 2)
						register.setReturnDate(String.join("-", register.getReturnDate().split("-")[2],
								register.getReturnDate().split("-")[1], register.getReturnDate().split("-")[0]));

				// register = isBlack(register);

				commonService.saveRegisterFileAgain(register);
				flashAttributes.addFlashAttribute("msg", "Return File Data with volumn is successfully saved.");
			}

			return "redirect:/returnFile";
		}
		return "redirect:/register";
	}

	private Register isBlack(Register register) {
		if (register.getCollectedFrom() == "")
			register.setCollectedFrom("NA");
		if (register.getCollectionDate() == "")
			register.setCollectionDate("NA");
		if (register.getComments() == "")
			register.setComments("NA");
		if (register.getDesignationCollector() == "")
			register.setDesignationCollector("NA");
		if (register.getDesignationReturner() == "")
			register.setDesignationReturner("NA");
		if (register.getDocumentNumber() == "")
			register.setDocumentNumber("NA");
		if (register.getNoOfDocuments() == "")
			register.setNoOfDocuments("NA");
		if (register.getOfficialsNameCollector() == "")
			register.setOfficialsNameCollector("NA");
		if (register.getOfficialsNameReturner() == "")
			register.setOfficialsNameReturner("NA");
		if (register.getPageSize() == "")
			register.setPageSize("NA");
		if (register.getReturnedTo() == "")
			register.setReturnedTo("NA");
		if (register.getReturnDate() == "")
			register.setReturnDate("NA");

		if (register.getTotalPages() == "")
			register.setTotalPages("NA");
		if (register.getVendorDesignation() == "")
			register.setVendorDesignation("NA");
		if (register.getVendorName() == "")
			register.setVendorName("NA");

		if (register.getVolumeNumber() == "")
			register.setVolumeNumber("NA");

		return register;
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Save Register file data
	 * by CSV file----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */

	@RequestMapping(value = "/registerFilesByFile", method = RequestMethod.POST)
	public String registerFilesByFile(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			RedirectAttributes flashAttributes) throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		if (csv.getOriginalFilename().indexOf(".csv") == -1)
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
		else {
			// Check conditions

			String flage = uploadFiles(request, csv);

			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All files have been uploaded successfully.");
				//7 -> Upload Entry of with Id:
				commonService.insertLogs(uId, "7" + uId + ".", request);
			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Entry couldn't be uploaded!");
				else
					flashAttributes.addFlashAttribute("msg", "All Entry can't be uploaded successfully!");
			}
		}
		return "redirect:/register";
	}

	private String uploadFiles(HttpServletRequest request, MultipartFile csv) throws IOException {
		String flage = "Success";

		// Pattern pattern = Pattern.compile("[0-9\\sa-zA-Z]"); // pattern to check
		// volume number is only Number and
		// alphabate

		// District has no sub district condition
		String[] csvHeader = keys.getRegisterFiles();

		BufferedReader csvReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csv.getBytes())));
		String line = "";
		int countLine = 0;
		boolean invalidLine = false;
		boolean invalidDistrictLine = false;
		boolean invalidSubDistrictLine = false;
		boolean invalidNoOfDoc = false;
		boolean invalidDocumentNo = false;
		boolean invalidVolumeNumberLine = false;
		boolean invalidTotalPages = false;
		StringBuffer errors = new StringBuffer("Errors: \n");
		List<Integer> lines = new ArrayList<Integer>();
		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				flage = "Failed";
				errors.append("\tDistrict can't be instantiated!");
				break;
			}
			String[] data = line.split(",");
			invalidLine = false;

			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					flage = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				} else {
					flage = "";
					errors.append("\tInvalid Line No.:" + countLine + ".\n");
					lines.add(countLine);
					invalidLine = true;
				}
			} else {
				if (countLine == 0) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
							flage = "Failed";
							errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
									+ csvHeader[i].trim() + ".\n");
							invalidLine = true;
						}
					}
					if (invalidLine)
						break outer;
				} else {
					if (!invalidLine) {
						for (int i = 0; i < data.length; i++) {
							if (data[i].trim().length() == 0) {
								flage = "";
								errors.append("\tLine No.:" + countLine + " contain empty entries.\n");
								invalidLine = true;
								lines.add(countLine);
								break;
							} else if (data[i].trim().indexOf(",") != -1)
								data[i] = data[i].trim().replace(";", ",");
						}

						if (!invalidLine) {									
						     boolean volumeExistsInVolumeSequence=true ;
						     boolean isVolumeContainB3OrB4=false;                         
						     // Special Condition fro Durg Where Book No Is 3 and 4 
						       if(!( data[3].trim().replaceAll("\\s", "").contains("-B3") ||  data[3].trim().replaceAll("\\s", "").contains("-B4")) ) {						    	   
						    	   volumeExistsInVolumeSequence=volumeSequenceService.isVolumeExistsInVolumeSequence(data[1], data[2], data[3]);
								}
						     else{
						    	 data[3]=data[3].split("-")[0];
						    	 isVolumeContainB3OrB4=true;
						    	 volumeExistsInVolumeSequence=false;
						     }
						     
						     
	                            if(volumeExistsInVolumeSequence) {
	                                flage = "";
	                                lines.add(countLine);
	                                errors.append("\t The  Volume No is " + data[3] + " not exists in "+data[1]+"  Line No.:"
	                                        + countLine + ".\n");
	                            }
	                            
	                            else {
								if(data[2].equals("Balrampur") && data[1].equals("Sarguja"))
								{
									//Due to duplicate Volume in every Year
									invalidLine=false;
								}else
								    invalidLine = commonService.isVolumnNumberExists(data[3], data[1], data[2]);
	
								if (invalidLine) {
									flage = "";
									lines.add(countLine);
									errors.append("\tDuplicate Entry for Volume No.:" + data[3] + " in Line No.:"
											+ countLine + ".\n");
								} else {
									if (data[1].equalsIgnoreCase("Balod") || data[1].equalsIgnoreCase("BalodaBazar")
											|| data[1].equalsIgnoreCase("Bastar") || data[1].equalsIgnoreCase("Bilaspur")
											|| data[1].equalsIgnoreCase("Bemetara") || data[1].equalsIgnoreCase("Dantewada")
											|| data[1].equalsIgnoreCase("Dhamtari") || data[1].equalsIgnoreCase("Durg")
											|| data[1].equalsIgnoreCase("Gariyaband")
											|| data[1].equalsIgnoreCase("JanjgirChampa")
											|| data[1].equalsIgnoreCase("Jashpur") || data[1].equalsIgnoreCase("Kanker")
											|| data[1].equalsIgnoreCase("Kawardha") || data[1].equalsIgnoreCase("Korba")
											|| data[1].equalsIgnoreCase("Koriya") || data[1].equalsIgnoreCase("Mahasamund")
											|| data[1].equalsIgnoreCase("Mungeli") || data[1].equalsIgnoreCase("Raigarh")
											|| data[1].equalsIgnoreCase("Raipur") || data[1].equalsIgnoreCase("Rajnandgaon")
											|| data[1].equalsIgnoreCase("Sarguja"))
	
									{
	
										if (data[2].equalsIgnoreCase("RAIPUR_SR1-SR2-SR3-SR4")
												|| data[2].equalsIgnoreCase("Tilda") || data[2].equalsIgnoreCase("Abhanpur")
												|| data[2].equalsIgnoreCase("Balodabazar")
												|| data[2].equalsIgnoreCase("Kasdol")
												|| data[2].equalsIgnoreCase("Bilaigarh")
												|| data[2].equalsIgnoreCase("Bilaigarh")
												|| data[2].equalsIgnoreCase("Simga")
												|| data[2].equalsIgnoreCase("Bhatapara")
												|| data[2].equalsIgnoreCase("Mahasamund")
												|| data[2].equalsIgnoreCase("Saraipali")
												|| data[2].equalsIgnoreCase("Bilaspur_Sr1-Sr2-Sr3")
												|| data[2].equalsIgnoreCase("Kota") || data[2].equalsIgnoreCase("Marwahi")
												|| data[2].equalsIgnoreCase("Masturi")
												|| data[2].equalsIgnoreCase("Mungeli") || data[2].equalsIgnoreCase("Lormi")
												|| data[2].equalsIgnoreCase("Patharia")
												|| data[2].equalsIgnoreCase("Pathriya") || data[2].equalsIgnoreCase("Durg")
												|| data[2].equalsIgnoreCase("Dhamdha") || data[2].equalsIgnoreCase("Patan")
												|| data[2].equalsIgnoreCase("Balod")
												|| data[2].equalsIgnoreCase("Dondilohara")
												|| data[2].equalsIgnoreCase("Dallirajhara")
												|| data[2].equalsIgnoreCase("Gurur")
												|| data[2].equalsIgnoreCase("Rajnandgaon")
												|| data[2].equalsIgnoreCase("Khairagarh")
												|| data[2].equalsIgnoreCase("Mohla")
												|| data[2].equalsIgnoreCase("Dangargaon")
												|| data[2].equalsIgnoreCase("Dongargaon")
												|| data[2].equalsIgnoreCase("Dongargarh")
												|| data[2].equalsIgnoreCase("Chhuikhadan")
												|| data[2].equalsIgnoreCase("Chhuriya")
												|| data[2].equalsIgnoreCase("Chouki")
												|| data[2].equalsIgnoreCase("Kawardha")
												|| data[2].equalsIgnoreCase("Pandaria")
												|| data[2].equalsIgnoreCase("Pandariya")
												|| data[2].equalsIgnoreCase("Raigad")
												|| data[2].equalsIgnoreCase("Sarangarh")
												|| data[2].equalsIgnoreCase("Dharamjaigarh")
												|| data[2].equalsIgnoreCase("Home") || data[2].equalsIgnoreCase("Kharsia")
												|| data[2].equalsIgnoreCase("Jashpur")
												|| data[2].equalsIgnoreCase("Bageecha")
												|| data[2].equalsIgnoreCase("Kunkuri")
												|| data[2].equalsIgnoreCase("Pathalgaon")
												|| data[2].equalsIgnoreCase("Patthalgaon")
												|| data[2].equalsIgnoreCase("Ambikapur")
												|| data[2].equalsIgnoreCase("Ambikar")
												|| data[2].equalsIgnoreCase("Surajpur")
												|| data[2].equalsIgnoreCase("Pratappur")
												|| data[2].equalsIgnoreCase("Balrampur")
												|| data[2].equalsIgnoreCase("Sitapur") || data[2].equalsIgnoreCase("Kusmi")
												|| data[2].equalsIgnoreCase("Ramanujganj")
												|| data[2].equalsIgnoreCase("Manendragarh")
												|| data[2].equalsIgnoreCase("Manedragarh")
												|| data[2].equalsIgnoreCase("Baikunthpur")
												|| data[2].equalsIgnoreCase("Bharatpur")
												|| data[2].equalsIgnoreCase("Malkharoda")
												|| data[2].equalsIgnoreCase("Malkharouda")
												|| data[2].equalsIgnoreCase("Palmgarh")
												|| data[2].equalsIgnoreCase("Pamgarh") || data[2].equalsIgnoreCase("Sakti")
												|| data[2].equalsIgnoreCase("Dabhara") || data[2].equalsIgnoreCase("Dabhra")
												|| data[2].equalsIgnoreCase("Champa") || data[2].equalsIgnoreCase("Janjgir")
												|| data[2].equalsIgnoreCase("Jajaipur")
												|| data[2].equalsIgnoreCase("Nawagarh")
												|| data[2].equalsIgnoreCase("Akaltara")
												|| data[2].equalsIgnoreCase("Jagdalpur")
												|| data[2].equalsIgnoreCase("Kondagaon")
												|| data[2].equalsIgnoreCase("Kanker")
												|| data[2].equalsIgnoreCase("Bhanupratapur")
												|| data[2].equalsIgnoreCase("Pankhajur")
												|| data[2].equalsIgnoreCase("Antagarh")
												|| data[2].equalsIgnoreCase("Narayanpur")
												|| data[2].equalsIgnoreCase("Dantewada")
												|| data[2].equalsIgnoreCase("Bijapur") || data[2].equalsIgnoreCase("Sukma")
												|| data[2].equalsIgnoreCase("konta") || data[2].equalsIgnoreCase("Korba")
												|| data[2].equalsIgnoreCase("Pali")
												|| data[2].equalsIgnoreCase("Hardibazar")
												|| data[2].equalsIgnoreCase("Katghora")
												|| data[2].equalsIgnoreCase("Dhamtari") || data[2].equalsIgnoreCase("Kurud")
												|| data[2].equalsIgnoreCase("Nagri")
												|| data[2].equalsIgnoreCase("Gariyaband")
												|| data[2].equalsIgnoreCase("Devbhog") || data[2].equalsIgnoreCase("Rajim")
												|| data[2].equalsIgnoreCase("Bilha")
												|| data[2].equalsIgnoreCase("Pendraroad")
												|| data[2].equalsIgnoreCase("Takhatpur")
												|| data[2].equalsIgnoreCase("Gundardehi")
												|| data[2].equalsIgnoreCase("Bemetara") || data[2].equalsIgnoreCase("Berla")
												|| data[2].equalsIgnoreCase("Saja") || data[2].equalsIgnoreCase("Nawagarh")
												|| data[2].equalsIgnoreCase("Raigarh")
												|| data[2].equalsIgnoreCase("Dharmjaigarh")
												|| data[2].equalsIgnoreCase("Gharghora")
												|| data[2].equalsIgnoreCase("Kharsiya")
												|| data[2].equalsIgnoreCase("Saranggarh")
												|| data[2].equalsIgnoreCase("Keshkal") || data[2].equalsIgnoreCase("Arang")
												|| data[2].equalsIgnoreCase("Palari") || data[2].equalsIgnoreCase("Basna")
												|| data[2].equalsIgnoreCase("Pithora") || data[2].equalsIgnoreCase("Gandi")
												|| data[2].equalsIgnoreCase("Bodla")) {
											if (data[3].matches("^[0-9A-Za-z\\s]+$") == true || isVolumeContainB3OrB4) {
	
												if (data[4].matches("^[0-9]+$") == true) {
	
													if (data[5].matches("^[0-9-;]+$") == true) {
	
														if (data[6].matches("^[0-9]+$") == true) {
															uploadRegisterFiles(data);
															invalidDistrictLine = false;
	
														} else
															invalidTotalPages = true;
	
													} else
														invalidDocumentNo = true;
												} else
													invalidNoOfDoc = true;
											} else
												invalidVolumeNumberLine = true;
	
										} else
											invalidSubDistrictLine = true;
									}
	
									else
										invalidDistrictLine = true;
	
									if (invalidDistrictLine) {
										flage = "";
										errors.append("\tDistrict name are not correct for line no.:" + countLine
												+ " (Please check above form dropdown).\n");
										lines.add(countLine);
									}
									if (invalidSubDistrictLine) {
										flage = "";
										errors.append("\tSub-Registrar name are not correct for line no.:" + countLine
												+ " (Please check above form dropdown).\n");
										lines.add(countLine);
									}
									if (invalidVolumeNumberLine) {
										flage = "";
										errors.append("\tVolume Number  not correct for line no.:" + countLine + ".\n");
										lines.add(countLine);
									}
	
									if (invalidNoOfDoc) {
										flage = "";
										errors.append("\tNo. Of Document  not correct for line no.:" + countLine + ".\n");
										lines.add(countLine);
									}
									if (invalidDocumentNo) {
										flage = "";
										errors.append("\t Document  No . not correct for line no.:" + countLine + ".\n");
										lines.add(countLine);
									}
	
									if (invalidTotalPages) {
										flage = "";
										errors.append("\t Total Pages  . not correct for line no.:" + countLine + ".\n");
										lines.add(countLine);
									}
								}
						}
						}
					}
				}
			}
			countLine++;
		}
		if (!flage.equals("Success"))
			FileUtils.createFailedFile(errors);
		/*
		 * if (!flage.equals("Failed")) { File file =
		 * File.createTempFile(csv.getOriginalFilename(), ""); csv.transferTo(file);
		 * FileUtils.createErrorFile(file, lines); }
		 */
		return flage;
	}

	private void uploadRegisterFiles(String[] data) {
		Register register = new Register();
		register.setDistrict(data[1]);
		register.setSubDistrict(data[2]);
		register.setVolumeNumber(data[3]);
		register.setNoOfDocuments(data[4]);
		while (data[5].contains("--")) {
			data[5] = data[5].replaceAll("--", "-");
		}
		while (data[5].contains(";;")) {
			data[5] = data[5].replaceAll(";;", ";");
		}
		if (data[5].startsWith("-") || data[5].startsWith(";"))
			data[5] = data[5].substring(1, data[5].length());

		register.setDocumentNumber(data[5]);
		register.setTotalPages(data[6]);
		register.setPageSize(data[7]);
		register.setCollectedFrom(data[8]);
		register.setOfficialsNameCollector(data[9]);
		register.setDesignationCollector(data[10]);
		if (data[11].contains(";"))
			register.setCollectionDate(data[11].replaceAll(";", ""));
		else
			register.setCollectionDate(data[11]);
		register.setVendorName(data[12]);
		register.setVendorDesignation(data[13]);
		register.setComments(data[14]);

		register.setReturnedTo(data[15]);
		register.setOfficialsNameReturner(data[16]);
		register.setDesignationReturner(data[17]);
		if (data[18].contains(";"))
			register.setReturnDate(data[18].replaceAll(";", ""));
		else
			register.setReturnDate(data[18]);
		commonService.saveRegisterFile(register);
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Return file data
	 * view----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */

	/* create by ankush */
	@RequestMapping(value = "returnFiles", method = RequestMethod.GET)
	public String returnFileFilterForm(ModelMap model, HttpServletRequest request) {
		UserBean user = (UserBean) request.getSession(false).getAttribute("uBean");
		String uId = user.getUserId();
		if (uId == null || user.getUpload() == false)
			return "error";

		return "returnFile";
	}

	@RequestMapping(value = "/returnFiles", method = RequestMethod.POST)
	public ModelAndView returnFile1(ModelAndView model, ModelMap model1, HttpServletRequest request,
			HttpServletResponse response, @RequestParam String district, @RequestParam String subDistrict,
			RedirectAttributes redirectAttributes) throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			model.setViewName("error");
		else
			model.setViewName("returnFile");

		// update by ankush
		if (district.equals("Select") || subDistrict.equals("Select")) {
			redirectAttributes.addFlashAttribute("msg", "Please Select District & Sub-Registrar");
			return new ModelAndView("redirect:/returnFiles");
		}
		request.getSession(false).setAttribute("district", district);
		request.getSession(false).setAttribute("subDistrict", subDistrict);

		model.addObject("RegisterForm", new Register());

		List<?> records = commonService.retrieveFileRecords(district, subDistrict);
		if (records.isEmpty())
			model.addObject("msg", "No Record found");
		else
			model.addObject("records", commonService.retrieveFileRecords(district, subDistrict));

		model.setViewName("returnFile");
		return model;
	}

	@RequestMapping(value = "/returnFile", method = RequestMethod.GET)
	public ModelAndView returnFile(ModelAndView model, ModelMap model1, HttpServletRequest request,
			HttpServletResponse response, RedirectAttributes redirectAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null) {
			return new ModelAndView("error");
		}

		String district = (String) request.getSession(false).getAttribute("district");
		String subDistrict = (String) request.getSession(false).getAttribute("subDistrict");

		// System.out.println(district);
		// System.out.println(subDistrict);
		// update by ankush
		if (district == null || subDistrict == null) {
			redirectAttributes.addFlashAttribute("msg", "District & Sub-Registrar can't be null");
			return new ModelAndView("redirect:/returnFiles");
		}

		model.addObject("RegisterForm", new Register());
		model.addObject("records", commonService.retrieveFileRecords(district, subDistrict));

		model.setViewName("returnFile");
		return model;
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method for Return file data
	 * view----------------------------------
	 * -----------------------------------------------------------------------------
	 * ----
	 */

	@RequestMapping(value = "/returnFileData", method = RequestMethod.POST)
	public @ResponseBody ArrayList<Register> returnFileData(ModelAndView model, HttpServletRequest request,
			HttpServletResponse response, @RequestBody String volumeNumber) throws IOException {

		model.addObject("RegisterForm", new Register());
		ArrayList<Register> data = null;
		data = commonService.returnFileData(volumeNumber);
		return data;
	}

	@RequestMapping(value = "/generateSearchReport", method = RequestMethod.POST)
	public String generateSearchReport(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("register") String register, RedirectAttributes flashAttributes) throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String[] snos = request.getParameterValues("snos1");
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		String status = request.getParameter("status");

		if (status.equals("delete")) {
			if (snos != null) {

				for (int i = 0; i < snos.length; i++) {

					if (i == 0) {

						HSSFWorkbook excel_sheet = new HSSFWorkbook();
						File f = new File(location + "DeleteRegister.xls");

						FileOutputStream ostream = new FileOutputStream(f);
						excel_sheet.createSheet("Records");
						excel_sheet.write(ostream);

						ostream.close();
						excel_sheet.close();
					}

					FileUtils.generateBulkDeleteRegisterReport(location, response, i, snos[i], snos.length);
					commonService.deleteVolumeFromRegister(snos[i]);

				}

			} else {
				flashAttributes.addFlashAttribute("msg", "Please select checkbox first");
				return "redirect:searchFile";

			}

		} else {

			if (snos != null && snos.length > 0) {
				FileUtils.generateSearchReport(commonService.returnFileDataBySno(snos), location, response, "");
			} else {

				ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params1");

				if (params == null) {
					flashAttributes.addFlashAttribute("msg", "Please search first");
					return "redirect:searchFile";
				}
				FileUtils.generateSearchReport(commonService.returnFileDataByParam(params), location, response, "");

			}
			// 10 -> Generate Report with Id:
			commonService.insertLogs(uId, "10" + uId + ".", request);
		}
		return null;
	}

	@RequestMapping(value = "/validationReport", method = RequestMethod.GET)
	public String validationReportUI(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		model.addAttribute("RegisterForm", new Register());

		return "validationReport";
	}

	@RequestMapping(value = "/validationReport", method = RequestMethod.POST)
	public String validationReport(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("validation") String validation, RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String[] snos = request.getParameterValues("snos");
		String subDistrict = (String) request.getSession(false).getAttribute("subDistrict");
		String district = (String) request.getSession(false).getAttribute("district");

		// update by ankush 30-11-2021
		if (district == null || subDistrict == null || district.equals("Select") || subDistrict.equals("Select")) {
			flashAttributes.addFlashAttribute("msg", "Please search first !");
			return "redirect:validationReport";
		}

		String split[] = subDistrict.split("\\(");
		String part1 = split[0];

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (snos != null && snos.length > 0) {
			validationReport(commonService.returnFileDataBySno(snos), location, request, response, "");
		} else {
			validationReport(commonService.returnFileDataValidatation(district, part1), location, request, response,
					"");
		}

		//10 -> Generate Report with Id:
		commonService.insertLogs(uId, "10" + uId + ".", request);
		return null;
	}

	public void validationReport(ArrayList<Register> data, String location, HttpServletRequest request,
			HttpServletResponse response, String string) {

		Font catFont = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.NORMAL, BaseColor.BLACK);
		Font blackFont = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.NORMAL, BaseColor.BLACK);

		response.setContentType("application/pdf");
		Document document = new Document();

		try {
			PdfWriter.getInstance(document, response.getOutputStream());
		} catch (DocumentException | IOException e) {
			e.printStackTrace();
		}
		// PdfWriter.getInstance(document, response.getOutputStream());
		document.open();


		Paragraph pTitle = new Paragraph();
		pTitle.add("Location:" + data.get(0).getDistrict());
		try {
			document.add(pTitle);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}

		Paragraph p = new Paragraph();
		p.add("Location:" + data.get(0).getDistrict());
		try {
			document.add(p);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}

		SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();

		Paragraph p2 = new Paragraph();
		p2.add("Date:" + formatter.format(date));
		try {
			document.add(p2);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}

		float[] colsWidth = { 1f, 1f, 1f, 1f, 1f, 1f, 1f };

		PdfPTable table2 = new PdfPTable(colsWidth);
		table2.setWidthPercentage(100); // Code 2
		Phrase dateOfScanWorkComplication = new Phrase("Date Of scan work completion", catFont);
		Phrase district = new Phrase("District", catFont);
		Phrase subRegistrarOffice = new Phrase("Registrar office", catFont);
		Phrase employeesSignature = new Phrase("Sub-Registrar office", catFont);
		Phrase volumnNo = new Phrase("Volumn no", catFont);
		Phrase noOfDocumentInVolume = new Phrase("No of document in volume", catFont);
		Phrase totalNoOfPagesScannedSuccessfully = new Phrase("Total no of pages scanned successfully", catFont);
		try {
			document.add(Chunk.NEWLINE);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}
		table2.addCell(dateOfScanWorkComplication);
		table2.addCell(district);
		table2.addCell(subRegistrarOffice);
		table2.addCell(employeesSignature);
		table2.addCell(volumnNo);
		table2.addCell(noOfDocumentInVolume);
		table2.addCell(totalNoOfPagesScannedSuccessfully);

		for (int i = 0; i < data.size(); i++) {
			table2.addCell(formatter.format(date));
			table2.addCell(data.get(i).getDistrict());
			table2.addCell(data.get(i).getDistrict());
			table2.addCell(data.get(i).getSubDistrict());
			table2.addCell(data.get(i).getVolumeNumber());
			table2.addCell(data.get(i).getNoOfDocuments());
			table2.addCell(data.get(i).getTotalPages());
		}

		try {
			document.add(table2);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}

		Paragraph preface3 = new Paragraph();
		preface3.add(new Paragraph("", blackFont));
		addEmptyLine(preface3, 5);

		Paragraph preface2 = new Paragraph();
		preface2.add(new Paragraph(
				"We hereby certify and validate tha works was  done for above mentioned Volumne no. was verified, was found satisfactory and nothing  is pending at Registrar/Sub-Registrar office.",
				blackFont));
		addEmptyLine(preface2, 8);

		try {
			document.add(preface2);
		} catch (DocumentException e) {
			e.printStackTrace();
		}

		Paragraph preface1 = new Paragraph();
		preface1.add(new Paragraph("(Authorised Signatory/Nodal Officer)"));
		addEmptyLine(preface1, 1);

		try {
			document.add(preface1);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}

		try {
			document.add(Chunk.NEWLINE);
		} catch (DocumentException e3) {
			e3.printStackTrace();
		}

		document.close();

	}

	private static void addEmptyLine(Paragraph paragraph, int number) {
		for (int i = 0; i < number; i++) {
			paragraph.add(new Paragraph(" "));
		}
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method provide information of Files
	 * ----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/filesInfo", method = RequestMethod.GET)
	public String filesInfo(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("uId") String uId, @ModelAttribute("status") String status,
			RedirectAttributes flasAttributes) throws IOException {
		String uId1 = modelInitializer.getId(request);
		if (uId1 == null) {
			return "error";
		}
		model = modelInitializer.initializeModel(model, request);
		Users user = userService.getUserDetails(uId);
		// Get Authority
		model = commonController.getAuthority(model, user);
		String userType = user.getUserType();
		String officeLevel = user.getOfficeLevel();

		model.addAttribute("uId", uId);
		model.addAttribute("status", status);

		// For Menu Pages Heading
		model.addAttribute("officeLevel", officeLevel);
		model.addAttribute("userType", userType);

		if (userType.equals("Administrator")) {
			if (officeLevel.equals("Headquarters / Head Office")) {
				// For All District Filter Drop-down
				model.addAttribute("allDistricts", commonService.getAllDistricts());
				// For All District Uploaded Filter Drop-down
				if(status.equals("A")) {
					
					// update by ankush for export all data
					ArrayList<Map<String, String>> allIGRSDataByDays = fileInfoService
							.getAllIGRSDataByAllDays(officeLevel);
					model.addAttribute("allApprovedDistricts", allIGRSDataByDays);
					request.getSession(false).setAttribute("allFileInfoData", allIGRSDataByDays);
					request.getSession(false).setAttribute("fileInfoData", allIGRSDataByDays);
					 model.addAttribute("districtShow", "IGRS");
					 model.addAttribute("type", "IGRS");
					model.addAttribute("statusTitle", "Pending");
				}
				if(status.equals("P")) {
					 model.addAttribute("allApprovedIGRSData", commonService.getAllStatusFiles("P").add( commonService.getAllStatusFiles("A")));
					 model.addAttribute("allPendingIGRSData", commonService.getAllStatusFiles("NP"));
					 model.addAttribute("districtShow", "NEEL");
					 model.addAttribute("type", "NEEL");
					model.addAttribute("statusTitle", "Pending");
				}
				if (status.equals("R")) {
					model.addAttribute("allApprovedIGRSData", commonService.getAllStatusFiles("A"));
					model.addAttribute("allPendingIGRSData", commonService.getAllStatusFiles("R"));
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("type", "IGRS");
					model.addAttribute("statusTitle", "Reject");
				}
				
				

			} else if (officeLevel.equals("District Registrar Office")
					|| officeLevel.equals("Deputy Registrar Office")) {
				// For All District Filter Drop-down
				model.addAttribute("allDistricts", commonService.getAllDistricts(uId));
				// For All District Uploaded Filter Drop-down
				
				if(status.equals("A")) {
					model.addAttribute("allApprovedIGRSData", commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel));
					model.addAttribute("allPendingIGRSData", commonService.getTotalUploadFilesByUser("P", uId, userType, officeLevel));
					 model.addAttribute("type", "IGRS");
				}
				if(status.equals("P")) {
					 model.addAttribute("allApprovedIGRSData", commonService.getTotalUploadFilesByUser("P", uId, userType, officeLevel).add(commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel)));
					 model.addAttribute("allPendingIGRSData", commonService.getAllStatusFiles("NP"));
					model.addAttribute("type", "IGRS");
				}
				if(status.equals("R")) {
					 model.addAttribute("allRejectedDistricts", commonService.getAllStatusFiles("R"));
					 model.addAttribute("districtShow", "IGRS");
					 model.addAttribute("type", "IGRS");
				}
				if (officeLevel.equals("District Registrar Office"))
				     model.addAttribute("districtShow", commonService.getAllDistricts(uId).get(0));
				else
					 model.addAttribute("districtShow", "Your "+uId);
			}
		} else if (userType.equals("User")) {
			// DecimalFormat df = new DecimalFormat("###.#");
			if (officeLevel.equals("Headquarters / Head Office")) {
				model.addAttribute("allDistricts", commonService.getAllDistricts());

			} else if (officeLevel.equals("District Registrar Office")
					|| officeLevel.equals("Deputy Registrar Office")) {
				ArrayList<String> allDistrict  =commonService.getAllDistricts(uId);
				model.addAttribute("allDistricts", allDistrict);
				// For All District Uploaded Filter Drop-down
				if(status.equals("A")) {
					model.addAttribute("allApprovedIGRSData", commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel));
					model.addAttribute("allPendingIGRSData", commonService.getTotalUploadFilesByUser("P", uId, userType, officeLevel));
					 model.addAttribute("type", "IGRS");
				}
				if(status.equals("P")) {
					 model.addAttribute("allApprovedIGRSData", commonService.getTotalUploadFilesByUser("P", uId, userType, officeLevel).add(commonService.getTotalUploadFilesByUser("A", uId, userType, officeLevel)));
					 model.addAttribute("allPendingIGRSData", commonService.getAllStatusFiles("NP"));
					model.addAttribute("type", "IGRS");
				}
				if(status.equals("R")) {
					 model.addAttribute("allRejectedIGRSData", commonService.getAllStatusFiles("R"));
					model.addAttribute("districtShow", "NEEL");
					model.addAttribute("type", "NEEL");
				}
				if (officeLevel.equals("District Registrar Office"))
				     model.addAttribute("districtShow", commonService.getAllDistricts(uId).get(0));
				else
					 model.addAttribute("districtShow", "Your "+uId);

			}

		}
		//session
		HttpSession session = request.getSession(false);
		session.setAttribute("filesInfo_model", model);

		return "filesInfo";
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method provide information of Files
	 * ----------------------------------
	 * -------------------------------------------------------------------------
	 */
	private String formatQueryDate(String date) {
		String[] split = date.split("-");

		if (split.length != 3) {
			return date;
		}
		if (split[0].length() == 4) {
			return date;
		} else {
			return split[2] + "-" + split[1] + "-" + split[0];
		}

	}

	@RequestMapping(value = "/filesInfo", method = RequestMethod.POST)
	public String getfilesInfo(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("uId") String uId, @ModelAttribute("status") String status,
			@ModelAttribute("district") String district, @ModelAttribute("subDistrict") String subDistrict1,
			@ModelAttribute("userName") String userName1, @ModelAttribute("fromDate") String fromDate,
			@ModelAttribute("toDate") String toDate, RedirectAttributes flasAttributes) throws IOException {
		String uId1 = modelInitializer.getId(request);
		if (uId1 == null) {
			return "error";
		}

		toDate = formatQueryDate(toDate);
		fromDate = formatQueryDate(fromDate);

		String subDistrict = "";
		String userName = "";
		if (subDistrict1.contains("("))
			subDistrict = subDistrict1.substring(0, subDistrict1.lastIndexOf("("));
		if (userName1.contains("("))
			userName = userName1.substring(0, userName1.lastIndexOf("("));

		model = modelInitializer.initializeModel(model, request);
		// update by Preeti on 20-12-2022
		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		Users allDistricts = (Users) request.getSession(false).getAttribute("allDistricts");
		// Get Authority
		model = commonController.getAuthority(model, userDetails);
		
		//get session
				ModelMap filesInfo_model_post =(ModelMap) request.getSession(false).getAttribute("filesInfo_model");
				
				//@Comment :- No need to getAttrbute(filesInfo_model), Get from userDetails session
				
				String userType=userDetails.getUserType();
				String officeLevel=userDetails.getOfficeLevel();
				BigDecimal allApprovedIGRSData=(BigDecimal) filesInfo_model_post.getAttribute("allApprovedIGRSData");
				BigDecimal allPendingIGRSData=(BigDecimal) filesInfo_model_post.getAttribute("allPendingIGRSData");
				

		model.addAttribute("uId", uId);
		model.addAttribute("status", status);
		model.addAttribute("allDistricts", allDistricts);
		model.addAttribute("allApprovedIGRSData", allApprovedIGRSData);
		model.addAttribute("allPendingIGRSData", allPendingIGRSData);
		
		
		
		if (officeLevel.equals("Headquarters / Head Office")) {
		// Action For CHIPS, IGRS, Root

		// Start Select only district
		if (((subDistrict1.equals("SELECT") || subDistrict1.equals(""))
				&& (userName.equals("SELECT") || userName.equals(""))
				
				)) {
			if (status.equals("P")) {
				 model.addAttribute("type", "Neel");
				 model.addAttribute("districtShow", "Neel");
				ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(district,toDate,fromDate);
				if (allDistrictsWithInformation.size() == 0)
					model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);
					}
				} else if (status.equals("A")) {
					model.addAttribute("type", "IGRS");
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDate(district, toDate, fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
					model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
			}

				else if (status.equals("R")) {
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDateReject(district, toDate, fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

		}
		// End Select only district

		// Action For CHIPS, IGRS, Root
		// Start Select only district and subDistrict

		if (((userName.equals("SELECT") || userName.equals("")))) {

			if (status.equals("P")) {
				 model.addAttribute("type", "Neel");
				 model.addAttribute("districtShow", "Neel");
				ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict,toDate,fromDate);
				if (allDistrictsWithInformation.size() == 0)
					model.addAttribute("msg", "Records not found");
					else {
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					model.addAttribute("type", "IGRS");
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, toDate, fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
					model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
			}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDateReject(district, subDistrict, toDate, fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

		}
		// End Select only district and subDistrict

		// Action For CHIPS, IGRS, Root
		// Start Select only district and subDistrict and userName

		if (((fromDate.equals("SELECT") || fromDate.equals("")) && (toDate.equals("SELECT") || toDate.equals("")))) {

			if (status.equals("P")) {
				 model.addAttribute("type", "Neel");
				 model.addAttribute("districtShow", "Neel");
				model.addAttribute("statusTitle", "Pending");
				ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, userName,toDate,fromDate);
				if (allDistrictsWithInformation.size() == 0)
					model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					model.addAttribute("type", "IGRS");
					model.addAttribute("districtShow", "IGRS");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, userName, toDate, fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
					model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, userName, toDate, fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
					}
				}
				return "filesInfo";

		}
		// End Select only district and subDistrict and and userName

		// Action For CHIPS, IGRS, Root
		// Select district,subDistrict,userName,fromDate,toDate
		if (userType.equals("Administrator")) {
			if (status.equals("P")) {
				 model.addAttribute("type", "Neel");
				 model.addAttribute("districtShow", "Neel");
				model.addAttribute("statusTitle", "Pending");
				ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(uId, status, district, subDistrict, userType,
								officeLevel, userName, fromDate, toDate);
				ArrayList<Map<String, String>> allDistrictsWithInformationA = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(uId, "A", district, subDistrict, userType,
								officeLevel, userName, fromDate, toDate);
				if (allDistrictsWithInformation.size() == 0)
					model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts",
								allDistrictsWithInformation.addAll(allDistrictsWithInformationA));
						request.getSession(false).setAttribute("fileInfoData",
								allDistrictsWithInformation.addAll(allDistrictsWithInformationA));

					}
				} else if (status.equals("A")) {
					model.addAttribute("type", "IGRS");
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
					model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
			}

			else if (status.equals("R")) {
				model.addAttribute("districtShow", "IGRS");
				model.addAttribute("type", "IGRS");
				model.addAttribute("statusTitle", "Reject");
				ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
						.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
								officeLevel, userName, fromDate, toDate);
				if (allRejectedDistricts.size() == 0)
					model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
			}
		}
		if(officeLevel.equals("District Registrar Office")) {

			// Action For CHIPS, IGRS, Root

			// Start Select only district
			if (((subDistrict1.equals("SELECT") || subDistrict1.equals(""))
					&& (userName.equals("SELECT") || userName.equals(""))
					
					)) {
				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(district,toDate,fromDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDate(district,toDate,fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				} else if (status.equals("R")) {
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDate(district,toDate,fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

			}
			// End Select only district

			// Action For CHIPS, IGRS, Root
			// Start Select only district and subDistrict

			if (((userName.equals("SELECT") || userName.equals("")))) {

				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict,toDate,fromDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict,toDate,fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict,toDate,fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

			}
			// End Select only district and subDistrict

			// Action For CHIPS, IGRS, Root
			// Start Select only district and subDistrict and userName

			if (((fromDate.equals("SELECT") || fromDate.equals("")) && (toDate.equals("SELECT") || toDate.equals("")))) {

				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, userName,toDate,fromDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, userName,toDate,fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, userName,toDate,fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

			}
			// End Select only district and subDistrict and and userName

			// Action For CHIPS, IGRS, Root
			// Select district,subDistrict,userName,fromDate,toDate
			if (userType.equals("Administrator")) {
				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					ArrayList<Map<String, String>> allDistrictsWithInformationA = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(uId, "A", district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts",
								allDistrictsWithInformation.addAll(allDistrictsWithInformationA));

						request.getSession(false).setAttribute("fileInfoData",
								allDistrictsWithInformation.addAll(allDistrictsWithInformationA));
					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("type", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
			}
			
		}
		if(officeLevel.equals("Deputy Registrar Office")) {

			// Action For CHIPS, IGRS, Root

			// Start Select only district
			if (((subDistrict1.equals("SELECT") || subDistrict1.equals(""))
					&& (userName.equals("SELECT") || userName.equals(""))
					
					)) {
				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(district,toDate,fromDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);
					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDate(district,toDate,fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformationDate(district,toDate,fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

			}
			// End Select only district

			// Action For CHIPS, IGRS, Root
			// Start Select only district and subDistrict

			if (((userName.equals("SELECT") || userName.equals("")))) {

				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict,toDate,fromDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict,toDate,fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict,toDate,fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);
					}
				}
				return "filesInfo";

			}
			// End Select only district and subDistrict

			// Action For CHIPS, IGRS, Root
			// Start Select only district and subDistrict and userName

			if (((fromDate.equals("SELECT") || fromDate.equals("")) && (toDate.equals("SELECT") || toDate.equals("")))) {

				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, userName,toDate,fromDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);
						request.getSession(false).setAttribute("fileInfoData", allDistrictsWithInformation);

					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, userName,toDate,fromDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(district, subDistrict, userName,toDate,fromDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
				return "filesInfo";

			}
			// End Select only district and subDistrict and and userName

			// Action For CHIPS, IGRS, Root
			// Select district,subDistrict,userName,fromDate,toDate
			if (userType.equals("Administrator")) {
				if (status.equals("P")) {
					 model.addAttribute("type", "Neel");
					 model.addAttribute("districtShow", "Neel");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					ArrayList<Map<String, String>> allDistrictsWithInformationA = fileInfoService
							.getAllApprovedDistrictsWithInformationByNeel(uId, "A", district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allDistrictsWithInformation.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts",
								allDistrictsWithInformation.addAll(allDistrictsWithInformationA));
						request.getSession(false).setAttribute("fileInfoData",
								allDistrictsWithInformation.addAll(allDistrictsWithInformationA));

					}
				} else if (status.equals("A")) {
					 model.addAttribute("type", "IGRS");
					 model.addAttribute("districtShow", "IGRS");
					model.addAttribute("statusTitle", "Pending");
					ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allApprovedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allApprovedDistricts", allApprovedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

					}
				}

				else if (status.equals("R")) {
					model.addAttribute("districtShow", "IGRS");
					model.addAttribute("type", "IGRS");
					model.addAttribute("statusTitle", "Reject");
					ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
							.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
									officeLevel, userName, fromDate, toDate);
					if (allRejectedDistricts.size() == 0)
						model.addAttribute("msg", "Records not found");
					else {
						model.addAttribute("allRejectedDistricts", allRejectedDistricts);
						request.getSession(false).setAttribute("fileInfoData", allRejectedDistricts);

					}
				}
			}
			
		}
		return "filesInfo";
	}

	@RequestMapping(value = "/softwareTracking", method = RequestMethod.GET)
	public String softwareTracking(ModelMap model, HttpServletRequest request, HttpServletResponse response,

			RedirectAttributes flasAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();

		if (userType.equals("Administrator")) {
			if (officeLevel.equals("Headquarters / Head Office")) {
				// For All District Filter Drop-down
				model.addAttribute("allDistrictsData", commonService
						.getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(officeLevel, userType, uId));
				// For All District Uploaded Filter Drop-down

			} else if (officeLevel.equals("District Registrar Office")
					|| officeLevel.equals("Deputy Registrar Office")) {
				// For All District Filter Drop-down
				model.addAttribute("allDistrictsData", commonService
						.getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(officeLevel, userType, uId));

			}
		}

		return "softwareTracking";
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method provide information of
	 * Uploaded Files Files ----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/uploadTracking", method = RequestMethod.GET)
	public String totalFileInfoForUploadStatus(ModelMap model, HttpServletRequest request, HttpServletResponse response)
			throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		model.addAttribute("DocumentUploadedForm", new DocumentUploaded());

		return "uploadTracking";
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method provide information of
	 * Upladed Files Files ----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/uploadTracking", method = RequestMethod.POST)
	public String totalFileInfoUploadStatus(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			RedirectAttributes flashAttributes) throws IOException {

		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		model.addAttribute("DocumentUploadedForm", new DocumentUploaded());

		String fromDate = request.getParameter("fromDate");
		String toDate = request.getParameter("toDate");
		String district = request.getParameter("district");
		String subDistrict = request.getParameter("subDistrict");

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

		if (fromDate.equals("") && toDate.equals("")) {
			model.addAttribute("msg", "Dates cannot be null");
			return "uploadTracking";
		}

		Date date1 = null;
		try {
			date1 = format.parse(fromDate);
		} catch (ParseException e1) {
			e1.printStackTrace();
		}
		Date date2 = null;
		try {
			date2 = format.parse(toDate);
		} catch (ParseException e) {
			e.printStackTrace();
		}

		if (fromDate.equals(""))
			model.addAttribute("msg", "From-Date cannot be null");
		else if (toDate.equals(""))
			model.addAttribute("msg", "To-Date cannot be null");
		else if (district.equals("") || district.equals("Select"))
			model.addAttribute("msg", "District cannot be null");
		else if (subDistrict.equals("") || subDistrict.equals("Select"))
			model.addAttribute("msg", "Sub-District cannot be null");
		else if (date1.compareTo(date2) == 1)
			model.addAttribute("msg", "To-Date is always greater than From-Date");
		else {
			ArrayList<String> params = utils.generateUploadedParams(fromDate, toDate, district, subDistrict);
			// For generate report
			request.getSession(false).setAttribute("params", params);

			model.addAttribute("uId", uId);

			ArrayList<DocumentUploaded> data = commonService.getUploadFileDataByFromDateAndToDate(district,
					subDistrict.substring(0, subDistrict.lastIndexOf("(")), fromDate, toDate);
			if (!data.isEmpty())
				model.addAttribute("uploadedData", data);
			else
				model.addAttribute("msg", "Records is not found");
		}
		return "uploadTracking";
	}
	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method generate report of Uploaded
	 * Files ----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/uploadedReport", method = RequestMethod.GET)
	public String uploadedReport(HttpServletRequest request, HttpServletResponse response) {
		String[] snos = request.getParameterValues("snos");
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		if (snos != null && snos.length > 0) {

			FileUtils.generateUploadedReport(districtService.retrieveUploadedRecords(snos), location, response);
		} else {
			ArrayList<String> params = (ArrayList<String>) request.getSession(false).getAttribute("params");
			String fromDate = params.get(0).substring(0, params.get(0).lastIndexOf("@"));
			String toDate = params.get(1).substring(0, params.get(1).lastIndexOf("@"));
			String district = params.get(2).substring(0, params.get(2).lastIndexOf("@"));
			String subDistrict = params.get(3).substring(0, params.get(3).lastIndexOf("("));
			FileUtils.generateUploadedReport(
					commonService.getUploadFileDataByFromDateAndToDate(district, subDistrict, fromDate, toDate),
					location, response);

		}
		// commonService.insertLogs(uId, "Generated Report of District: "+ district+",
		// SubDistrict:"+subDistrict+".", request);
		return null;
	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method view notifications
	 * page----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/notifications", method = RequestMethod.GET)
	public String getNotifications(ModelMap model, HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		return "notifications";
	}

	String getAllUplopadedDatesByDistrict(String stringDate) {
		Date date1 = null;
		try {
			date1 = new SimpleDateFormat("dd-MM-yyyy").parse(stringDate);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		long ltime = date1.getTime() + 8 * 24 * 60 * 60 * 1000;
		Date newdate = new Date(ltime);
		try {
			int result = newdate.compareTo(new SimpleDateFormat("dd-MM-yyyy").parse(Utils.getDate()));
			if (result == -1) {
				return stringDate;
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return null;

	}

	/*
	 * -----------------------------------------------------------------------------
	 * -- ----------------------------------This method view notifications page with
	 * data----------------------------------
	 * -------------------------------------------------------------------------
	 */

	@RequestMapping(value = "/notifications", method = RequestMethod.POST)
	public String setNotifications(ModelMap model, HttpServletRequest request, HttpServletResponse response,
			@ModelAttribute("district") String district, @ModelAttribute("subDistrict") String subDistrict,
			RedirectAttributes redirectAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		model.addAttribute("RegisterForm", new Register());

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");

		if (userDetails.getUserType().equals("Administrator") || userDetails.getVerify() == true) {
			model.addAttribute("notify", "1");
		}

		// update by ankush
		if (district.equals("Select") || subDistrict.equals("Select")) {
			redirectAttributes.addFlashAttribute("msg", "Please Select District And Sub-Registrar");
			return "redirect:/notifications";

		}
		// ArrayList<Map<String,String>>
		// data=userService.getAllNotificationDetails(uId,user.getOfficeLevel(),user.getUserType());
		ArrayList<Map<String, String>> data = commonService.getAllDistrictsWithInformation(uId, "P", district,
				subDistrict.substring(0, subDistrict.lastIndexOf("(")), userDetails.getOfficeLevel(),
				userDetails.getUserType());
		// For minus pending date to current date by 7
		ListIterator<Map<String, String>> map = data.listIterator();
		while (map.hasNext()) {
			Map<String, String> mapData = map.next();
			if (getAllUplopadedDatesByDistrict(mapData.get("pendingUploadData")) == null) {
				map.remove();
			}
		}
		model.addAttribute("data", data);
		model.addAttribute("notificationData", "1");

		return "notifications";
	}

	@RequestMapping(value = "/generateReturnReport", method = RequestMethod.POST)
	public String generateReturnReport(HttpServletRequest request, HttpServletResponse response, ModelMap model) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		String[] snos = request.getParameterValues("snos");
		String district = request.getParameter("district");
		String subDistrict = request.getParameter("subDistrict");

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";
		if (snos != null && snos.length > 0) {

			FileUtils.generateProReport(districtService.retrieveReturnFormData(snos), location, response);

		} else {
			FileUtils.generateProReport(commonService.retrieveAllFileRecords(district, subDistrict), location,
					response);

		}

		return null;

	}

	@RequestMapping(value = "/bulkReturnFiles", method = RequestMethod.POST)
	public String uploadBulk(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			RedirectAttributes flashAttributes, @RequestParam String district1, @RequestParam String subDistrict1)
			throws IOException {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		// update by ankush
		if (district1.equals("Select") || subDistrict1.equals("Select")) {
			flashAttributes.addFlashAttribute("msg", "Please Select District & Sub-Registrar");
			return "redirect:/returnFiles";
		}
		request.getSession(false).setAttribute("district", district1);
		request.getSession(false).setAttribute("subDistrict", subDistrict1);
		if (csv.getOriginalFilename().indexOf(".csv") == -1)
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
		else {

			String flage = bulkReturnFiles(request, csv, uId);

			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All files have been Return successfully.");
			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Files couldn't be returned!");
				else
					flashAttributes.addFlashAttribute("msg", "All files can't be return  successfully!");
			}
		}
		return "redirect:returnFile";
	}

	private String bulkReturnFiles(HttpServletRequest request, MultipartFile csv, String userId) throws IOException {

		String flage = "Success";

		String[] csvHeader = utils.getHeader2();

		BufferedReader csvReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csv.getBytes())));
		String line = "";
		// Date line1="";

		int countLine = 0;
		boolean invalidLine = false;

		StringBuffer errors = new StringBuffer("Errors: \n");
		List<Integer> lines = new ArrayList<Integer>();

		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				flage = "Failed";
				errors.append("\t It can't be instantiated!");
				break;
			}
			String[] data = line.split(",");

			invalidLine = false;
			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					flage = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				} else {
					flage = "";
					errors.append("\tInvalid Line No.:" + countLine + ".\n");
					lines.add(countLine);
					invalidLine = true;
				}
			} else {
				if (countLine == 0) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
							flage = "Failed";
							errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
									+ csvHeader[i].trim() + ".\n");
							invalidLine = true;
						}
					}
					if (invalidLine)
						break outer;
				} else {
					if (!invalidLine) {

						for (int i = 0; i < data.length; i++) {
							if (data[i].trim().length() == 0) {
								flage = "";
								errors.append("\tLine No.:" + countLine + " contain empty entries.\n");
								invalidLine = true;
								lines.add(countLine);
								break;
							}
						}

						if (!invalidLine) {

							invalidLine = districtDao.isAlreadyReturnFile(data[3].trim(), data[1].trim(),
									data[2].trim(), "VolumeNumber");

							if (invalidLine) {
								flage = "";
								lines.add(countLine);
								errors.append("\tFile has already Returned for Line No.:" + countLine + ".\n");
							} else {

								boolean isvalid = districtDao.isValidDistrictSubDistrictVolumeNo(data);

								if (isvalid == true) {

									if (data[3].equals("") || data[3].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append("\tKindly check VolumeNo  and VolumeNo. Can not blank and NA.:"
												+ countLine + ".\n");
									} else if (data[4].equals("") || data[4].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append("\tKindly check No Of Documents .:" + countLine + ".\n");
									} else if (!data[4].matches("[0-9]+")) {
										flage = "";
										lines.add(countLine);
										errors.append(
												"\tNo of Documents only contains Number only .:" + countLine + ".\n");

									} else if (data[5].equals("") || data[5].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append(
												"\tKindly check Document Number ,Docuemnt Number Can NOT Blank or NA.:"
														+ countLine + ".\n");
									} else if (data[6].equals("") || data[6].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append("\tKindly check Total Pages ,Total Page Can NOT Blank or NA.:"
												+ countLine + ".\n");
									} else if (!data[6].matches("[0-9]+")) {
										flage = "";
										lines.add(countLine);
										errors.append("\tKindly check Total Pages only contains Number only.:"
												+ countLine + ".\n");
									} else if (data[7].equals("") || data[7].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append("\tKindly check Page Size   ,Page Size Can NOT Blank or NA..:"
												+ countLine + ".\n");
									} else if (data[8].equals("") || data[8].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append(
												"\tKindly check Collected From, Collected From Can NOT Blank or NA.:"
														+ countLine + ".\n");
									} else if (data[9].equals("") || data[9].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append(
												"\tKindly check Officials Name Collector,  Officials Name Collector Can NOT Blank or NA..:"
														+ countLine + ".\n");
									} else if (data[10].equals("") || data[10].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append(
												"\tKindly check Designation Collector ,  Designation Collector  Can NOT Blank or NA.:"
														+ countLine + ".\n");
									} else if (data[11].equals("") || data[11].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append(
												"\tKindly check Collection Date ,Collection Date Can NOT Blank or NA..:"
														+ countLine + ".\n");
									} else if (data[12].equals("") || data[12].equals("NA")) {
										flage = "";
										lines.add(countLine);
										errors.append("\tKindly check Vendor Name , Vendor Name Can NOT Blank or NA...:"
												+ countLine + ".\n");
									} else if (data[13].equals("") || data[13].equals("NA")) {
										flage = "";
										errors.append(
												"\tKindly check Vendor Designation , Vendor Designation Can NOT Blank or NA...:"
														+ countLine + ".\n");
									} else if (data[14].equals("") || data[14].equals("NA")) {
										flage = "";
										errors.append("\tKindly check Comments , Comments Can Not Blank or NA.:"
												+ countLine + ".\n");
									} else if (data[15].equals("") || data[15].equals("NA")) {
										flage = "";
										errors.append("\tKindly check Return To , Retrun To Can Not Blank or NA.:"
												+ countLine + ".\n");
									} else if (data[16].equals("") || data[16].equals("NA")) {
										flage = "";
										errors.append(
												"\tKindly check Return Official Name , Return Official Name Can Not Blank or NA..:"
														+ countLine + ".\n");
									} else if (data[17].equals("") || data[17].equals("NA")) {
										flage = "";
										errors.append(
												"\tKindly check Return designation , Return designation Can Not Blank or NA..:"
														+ countLine + ".\n");
									} else if (data[18].equals("") || data[18].equals("NA")) {
										flage = "";
										errors.append("\tKindly check Return Date, Return Date Can Not Blank or NA.:"
												+ countLine + ".\n");
									} else {
										data[11] = filecontroller.modifyDateFormate(data[11]);
										data[18] = filecontroller.modifyDateFormate(data[18]);
										districtDao.updateReturnFileDetail(data);
									}
								}

								else {
									flage = "";
									lines.add(countLine);
									errors.append("\tKindly check District ,SubDistrict and VolumeNo. for Line No.:"
											+ countLine + ".\n");

								}

							}

						}
					}
				}
			}

			countLine++;
		}

		if (!flage.equals("Success"))
			FileUtils.createFailedFile(errors);

		return flage;

	}

	@RequestMapping(value = "/generateAllMissingPDF", method = RequestMethod.GET)
	public String generateAllMissingPDF(HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();
		
		ArrayList<String> district = userDetails.getDistrict();

		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		FileUtils.generateAllMissingPDFReport(
				commonService.getAllMissingPDFOneByOneSubDistricts(officeLevel, district), location, response,
				userType, "");
		//9 -> Generated Report of District Status
		commonService.insertLogs(uId, "9", request);

		return null;
	}

	@RequestMapping(value = "/generateReportSystemInfo", method = RequestMethod.GET)
	public String generateReportSystemInfo(HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		Users userDetails = (Users) request.getSession(false).getAttribute("userDetails");
		String userType = userDetails.getUserType();
		String officeLevel = userDetails.getOfficeLevel();
		String location = request.getServletContext().getRealPath("/") + "staticResources/pdfs/";

		FileUtils.generateSoftwareTrakingReport(
				commonService.getAllFilesStatusOneByOneSubDistrictsForSoftwareTracking(officeLevel, userType, uId),
				location, response, userType, "");

		//9 -> Generated Report of District Status
		commonService.insertLogs(uId, "9", request);

		return null;
	}

	// create by ankush on 02-12-2002
	@RequestMapping(value = "/registerFilesUpdate", method = RequestMethod.POST)
	public String registerFilesUpdate(HttpServletRequest request, @ModelAttribute("RegisterForm") Register register,
			RedirectAttributes flashAttributes) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		String[] splitVolume = register.getVolumeNumber().split(",");

		if (splitVolume.length == 2) {
			if (splitVolume[0].equals(splitVolume[1])) {
				register.setVolumeNumber(splitVolume[0]);
				registerFilesUpdateHelper(register, flashAttributes, uId, request);

			} else {
				register.setVolumeNumber(splitVolume[0]);
				if (!commonService.isVolumnNumberExists(register.getVolumeNumber(), register.getDistrict(),
						register.getSubDistrict().substring(0, register.getSubDistrict().lastIndexOf("(")))) {
					registerFilesUpdateHelper(register, flashAttributes, uId, request);

				} else {
					flashAttributes.addFlashAttribute("msg", "File Data with volumn is already exist.");
				}

			}
		} else {
			flashAttributes.addFlashAttribute("msg", "Something wrong try again !");
		}
		return "redirect:/searchFile";
	}

	// create by ankush for update volume No. on 02-12-2021
	private void registerFilesUpdateHelper(Register register, RedirectAttributes flashAttributes, String uId,
			HttpServletRequest request) {

		// Validation for important input field
		if (register.getNoOfDocuments().equals(""))
			flashAttributes.addFlashAttribute("msg", "No. of document cannot be null");
		else if (register.getVolumeNumber().equals(""))
			flashAttributes.addFlashAttribute("msg", "Volumn No. cannot be null");
		else if (register.getDistrict().equals("") || register.getDistrict().equals("Select"))
			flashAttributes.addFlashAttribute("msg", "District cannot be null");
		else if (register.getSubDistrict() == null || register.getSubDistrict().equals("Select"))
			flashAttributes.addFlashAttribute("msg", "Sub-District cannot be null");
		else if (register.getTotalPages().equals(""))
			flashAttributes.addFlashAttribute("msg", "Total Pages cannot be null");
		else if (register.getReturnedTo().equals(""))
			flashAttributes.addFlashAttribute("msg", "Returned To cannot be null");
		else if (register.getOfficialsNameReturner() == null)
			flashAttributes.addFlashAttribute("msg", "Officials Name Returner cannot be null");
		else if (register.getReturnDate() == "" || register.getReturnDate() == null)
			flashAttributes.addFlashAttribute("msg", "Return Date cannot be null");
		else if (register.getCollectedFrom().equals(""))
			flashAttributes.addFlashAttribute("msg", "Collected From cannot be null");
		else if (register.getOfficialsNameCollector().equals(""))
			flashAttributes.addFlashAttribute("msg", "Officials Name Collector cannot be null");
		else if (register.getVendorName().equals(""))
			flashAttributes.addFlashAttribute("msg", "Vendor Name cannot be null");
		else {
			if (register.getSubDistrict().indexOf("(") != -1) {
				register.setSubDistrict(
						register.getSubDistrict().substring(0, register.getSubDistrict().lastIndexOf("(")));
			} else {
				flashAttributes.addFlashAttribute("msg", "Document Number Invalid");
			}

			if (!register.getCollectionDate().equals("")) {
				// formatting Collection Date to dd/mm/yyyy format
				String date = register.getCollectionDate();

				String[] g = date.split("-");
				String formatedDate = String.join("-", g[2], g[1], g[0]);

				register.setCollectionDate(formatedDate);
			} else
				register.setCollectionDate("NA");

			commonService.saveRegisterFile(register);
			commonService.insertLogs(uId, "Upadate  File Data  with volumn No:" + register.getVolumeNumber() + ".",
					request);
			flashAttributes.addFlashAttribute("msg", "Update File Data have been updated successfully.");
		}

	}

	// create by ankush on 26-05-2022
	@GetMapping("/exportFileInfoAll")
	public String exportFileInfoAll(@RequestParam(name = "district", required = false) String district,
			@RequestParam(name = "subDistrict", required = false) String subDistrict,
			@RequestParam(name = "userName", required = false) String userName,
			@RequestParam(name = "status", required = true) String status, HttpServletRequest request,
			HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		ArrayList<Map<String, String>> allData;
		if (district == null || district.equals("Select") || district.equals(""))
			allData = (ArrayList<Map<String, String>>) request.getSession(false).getAttribute("allFileInfoData");
		else {
			allData = exportFileInfoAll(district, subDistrict, userName, status, request);
			allData = allData == null ? new ArrayList<Map<String, String>>() : allData;
		}

		allData = allData.isEmpty()
				? (ArrayList<Map<String, String>>) request.getSession(false).getAttribute("allFileInfoData")
				: allData;

		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet("All Export");

		// styling on workbook
		HSSFFont titleFont = workbook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		HSSFFont font = workbook.createFont();
		font.setBold(true);
		HSSFCellStyle titleStyle = workbook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style = workbook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style1 = workbook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(4);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("Software Generated Report ");

		HSSFRow createRow = sheet.createRow(2);
		//// create header dynamic
		int cellCount = 0;
		HSSFCell cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Sno");

		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("District");

		if (!allData.get(0).get("approvedSubDistrictName").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Sub-District");
		}
		if (!allData.get(0).get("approvedData").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Approved Data");
		}
		if (!allData.get(0).get("approvedBy").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Approved By");
		}

		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Approved Total PDFs");
		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Pending Total PDFs");
		// header end
		// create excel data

		int rowCount = 3;
		for (Iterator<Map<String, String>> data = allData.iterator(); data.hasNext();) {
			cellCount = 0;
			Map<String, String> map = (Map<String, String>) data.next();
			HSSFRow row = sheet.createRow(rowCount);
			rowCount++;
			// sno
			row.createCell(cellCount).setCellValue(rowCount - 3);
			cellCount++;

			// district
			row.createCell(cellCount).setCellValue(map.get("approvedDistrictName"));
			cellCount++;

			// for sub District
			if (!map.get("approvedSubDistrictName").equals("-")) {
				row.createCell(cellCount).setCellValue(map.get("approvedSubDistrictName"));
				cellCount++;
			}

			// for approved data
			if (!map.get("approvedData").equals("-")) {
				cell = row.createCell(cellCount);
				cellCount++;
				cell.setCellStyle(style);
				cell.setCellValue(map.get("approvedData"));
			}
			// for approved by
			if (!map.get("approvedBy").equals("-")) {
				cell = row.createCell(cellCount);
				cellCount++;
				cell.setCellStyle(style);
				cell.setCellValue(map.get("approvedBy"));
			}

			// total approved
			cell = row.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue(map.get("approvedFiles"));

			// for total pending
			cell = row.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue(map.get("pendingFiles"));

		}

		// send work book response
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			workbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=\"All Export.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			workbook.close();
		} catch (IOException e) {

			e.printStackTrace();
		}
		return null;
	}

	@GetMapping("/exportFileInfo")
	public String exportFileInfo(HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		ArrayList<Map<String, String>> allData = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("fileInfoData");

		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet("All Export");

		// styling on workbook
		HSSFFont titleFont = workbook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		HSSFFont font = workbook.createFont();
		font.setBold(true);
		HSSFCellStyle titleStyle = workbook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style = workbook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style1 = workbook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(4);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("Software Generated Report ");

		HSSFRow createRow = sheet.createRow(2);
		//// create header dynamic
		int cellCount = 0;
		HSSFCell cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Sno");

		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("District");

		if (!allData.get(0).get("approvedSubDistrictName").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Sub-District");
		}
		if (!allData.get(0).get("approvedData").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Approved Data");
		}
		if (!allData.get(0).get("approvedBy").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Approved By");
		}

		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Approved Total PDFs");
		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Pending Total PDFs");
		// header end
		// create excel data

		int rowCount = 3;
		for (Iterator<Map<String, String>> data = allData.iterator(); data.hasNext();) {
			cellCount = 0;
			Map<String, String> map = (Map<String, String>) data.next();
			HSSFRow row = sheet.createRow(rowCount);
			rowCount++;
			// sno
			row.createCell(cellCount).setCellValue(rowCount - 3);
			cellCount++;

			// district
			row.createCell(cellCount).setCellValue(map.get("approvedDistrictName"));
			cellCount++;

			// for sub District
			if (!map.get("approvedSubDistrictName").equals("-")) {
				row.createCell(cellCount).setCellValue(map.get("approvedSubDistrictName"));
				cellCount++;
			}

			// for approved data
			if (!map.get("approvedData").equals("-")) {
				cell = row.createCell(cellCount);
				cellCount++;
				cell.setCellStyle(style);
				cell.setCellValue(map.get("approvedData"));
			}
			// for approved by
			if (!map.get("approvedBy").equals("-")) {
				cell = row.createCell(cellCount);
				cellCount++;
				cell.setCellStyle(style);
				cell.setCellValue(map.get("approvedBy"));
			}

			// total approved
			cell = row.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue(map.get("approvedFiles"));

			// for total pending
			cell = row.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue(map.get("pendingFiles"));

		}

		// send work book response
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			workbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=\"Export.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			workbook.close();
		} catch (IOException e) {

			e.printStackTrace();
		}
		return null;
	}

	// create by ankush
	private ArrayList<Map<String, String>> exportFileInfoAll(String district, String subDistrict, String userName,
			String status, HttpServletRequest request) {

		String uId = modelInitializer.getId(request);
		if (uId == null) {
			return null;
		}
		String toDate = new SimpleDateFormat("dd-MM-yyyy").format(new Date());
		String fromDate = "01-01-2017";

		//
		if (subDistrict == null)
			subDistrict = "";
		if (userName == null)
			userName = "";

		if (subDistrict.contains("("))
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		if (userName.contains("("))
			userName = userName.substring(0, userName.lastIndexOf("("));

		String userType = commonService.getUserTypeByUserId(uId);
		String officeLevel = commonService.getOfficeLevelByUserId(uId);

		ArrayList<Map<String, String>> data = new ArrayList<Map<String, String>>();

		// Action For CHIPS, IGRS, Root

		// Start Select only district
		if (((subDistrict.equals("SELECT") || subDistrict.equals(""))
				&& (userName.equals("SELECT") || userName.equals(""))

		)) {
			if (status.equals("P")) {
				data = fileInfoService.getAllApprovedDistrictsWithInformationByNeel(district, toDate, fromDate);

			} else if (status.equals("A")) {
				data = fileInfoService.getAllApprovedDistrictsWithInformationDate(district, toDate, fromDate);
			}

			else if (status.equals("R")) {
				data = fileInfoService.getAllApprovedDistrictsWithInformationDate(district, toDate, fromDate);
			}
			return data;

		}
		// End Select only district

		// Start Select only district and subDistrict
		if (((userName.equals("SELECT") || userName.equals("")))) {

			if (status.equals("P")) {

				data = fileInfoService.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, toDate,
						fromDate);

			} else if (status.equals("A")) {

				data = fileInfoService.getAllApprovedDistrictsWithInformation(district, subDistrict, toDate, fromDate);

			}

			else if (status.equals("R")) {

				data = fileInfoService.getAllApprovedDistrictsWithInformation(district, subDistrict, toDate, fromDate);
			}
			return data;

		}
		// End Select only district and subDistrict

		// Action For CHIPS, IGRS, Root
		// Start Select only district and subDistrict and userName

		if (((fromDate.equals("SELECT") || fromDate.equals("")) && (toDate.equals("SELECT") || toDate.equals("")))) {

			if (status.equals("P")) {

				ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(district, subDistrict, userName, toDate,
								fromDate);
				if (allDistrictsWithInformation.size() == 0) {
					// model.addAttribute("msg", "Records not found");

				} else {
					// model.addAttribute("allApprovedDistricts", allDistrictsWithInformation);

				}
			} else if (status.equals("A")) {

				ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
						.getAllApprovedDistrictsWithInformation(district, subDistrict, userName, toDate, fromDate);
				if (allApprovedDistricts.size() == 0) {
					// model.addAttribute("msg", "Records not found");

				} else {
					// model.addAttribute("allApprovedDistricts", allApprovedDistricts);
					request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);

				}
			}

			else if (status.equals("R")) {

				ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
						.getAllApprovedDistrictsWithInformation(district, subDistrict, userName, toDate, fromDate);
				if (allRejectedDistricts.size() == 0) {
					// model.addAttribute("msg", "Records not found");

				} else {
					// model.addAttribute("allRejectedDistricts", allRejectedDistricts);

				}
			}
			return data;

		}
		// End Select only district and subDistrict and and userName

		// Action For CHIPS, IGRS, Root
		// Select district,subDistrict,userName,fromDate,toDate
		if (userType.equals("Administrator")) {
			if (status.equals("P")) {

				ArrayList<Map<String, String>> allDistrictsWithInformation = fileInfoService
						.getAllApprovedDistrictsWithInformationByNeel(uId, status, district, subDistrict, userType,
								officeLevel, userName, fromDate, toDate);
				/*
				 * ArrayList<Map<String, String>> allDistrictsWithInformationA = fileInfoService
				 * .getAllApprovedDistrictsWithInformationByNeel(uId, "A", district,
				 * subDistrict, userType, officeLevel, userName, fromDate, toDate);
				 */
				if (allDistrictsWithInformation.size() == 0) {
					// model.addAttribute("msg", "Records not found");

				} else {
					/*
					 * model.addAttribute("allApprovedDistricts",
					 * allDistrictsWithInformation.addAll(allDistrictsWithInformationA));
					 */
				}
			} else if (status.equals("A")) {

				ArrayList<Map<String, String>> allApprovedDistricts = fileInfoService
						.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
								officeLevel, userName, fromDate, toDate);
				if (allApprovedDistricts.size() == 0) {
					// model.addAttribute("msg", "Records not found");

				} else {
					/*
					 * model.addAttribute("allApprovedDistricts", allApprovedDistricts);
					 * request.getSession(false).setAttribute("fileInfoData", allApprovedDistricts);
					 */
				}
			}

			else if (status.equals("R")) {

				ArrayList<Map<String, String>> allRejectedDistricts = fileInfoService
						.getAllApprovedDistrictsWithInformation(uId, status, district, subDistrict, userType,
								officeLevel, userName, fromDate, toDate);
				if (allRejectedDistricts.size() == 0) {
					// model.addAttribute("msg", "Records not found");

				} else {
					// model.addAttribute("allRejectedDistricts", allRejectedDistricts);

				}
			}
		}
		return data;
	}

	@GetMapping("/exportFileInfoReject")
	public String exportFileInfoReject(HttpServletRequest request, HttpServletResponse response) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";

		ArrayList<Map<String, String>> allData = (ArrayList<Map<String, String>>) request.getSession(false)
				.getAttribute("fileInfoData");

		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet("All Export");

		// styling on workbook
		HSSFFont titleFont = workbook.createFont();
		titleFont.setBold(true);
		titleFont.setFontHeightInPoints((short) 16);
		HSSFFont font = workbook.createFont();
		font.setBold(true);
		HSSFCellStyle titleStyle = workbook.createCellStyle();
		titleStyle.setFont(titleFont);
		titleStyle.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style = workbook.createCellStyle();
		style.setFont(font);
		style.setLocked(true); //
		style.setAlignment(HorizontalAlignment.CENTER);
		HSSFCellStyle style1 = workbook.createCellStyle();
		style1.setAlignment(HorizontalAlignment.CENTER);
		HSSFRow titleRow = sheet.createRow(0);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 14));
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 4, 13));

		HSSFCell titleCell = titleRow.createCell(3);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("INSPECTOR GENERAL OF REGISTRATION AND SUPERINTENDENT OF STAMP");
		titleRow = sheet.createRow(1);
		titleCell = titleRow.createCell(4);
		titleFont.setFontHeightInPoints((short) 13);
		titleStyle.setFont(titleFont);
		titleCell.setCellStyle(titleStyle);
		titleCell.setCellValue("Software Generated Report ");

		HSSFRow createRow = sheet.createRow(2);
		//// create header dynamic
		int cellCount = 0;
		HSSFCell cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Sno");

		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("District");

		if (!allData.get(0).get("rejectedSubDistrictName").equals("-")) {
			cell = createRow.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue("Sub-District");
		}
		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Reject Date");

		cell = createRow.createCell(cellCount);
		cellCount++;
		cell.setCellStyle(style);
		cell.setCellValue("Reject Total PDFs");
		cell = createRow.createCell(cellCount);
		cellCount++;
		/*
		 * cell.setCellStyle(style); cell.setCellValue("Pending Total PDFs");
		 */
		// header end
		// create excel data

		int rowCount = 3;
		for (Iterator<Map<String, String>> data = allData.iterator(); data.hasNext();) {
			cellCount = 0;
			Map<String, String> map = (Map<String, String>) data.next();
			HSSFRow row = sheet.createRow(rowCount);
			rowCount++;
			// sno
			row.createCell(cellCount).setCellValue(rowCount - 3);
			cellCount++;

			// district
			row.createCell(cellCount).setCellValue(map.get("rejectedDistrictName"));
			cellCount++;

			// for sub District

			if (!map.get("rejectedSubDistrictName").equals("-")) {
				row.createCell(cellCount).setCellValue(map.get("rejectedSubDistrictName"));
				cellCount++;
			}
			// for reject date

			cell = row.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue(map.get("rejectedData"));

			// for reject file

			cell = row.createCell(cellCount);
			cellCount++;
			cell.setCellStyle(style);
			cell.setCellValue(map.get("rejectedFiles"));

		}

		// send work book response
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		try {
			workbook.write(arrayOutputStream);
			response.setContentType("application/excel");
			response.setHeader("Content-Disposition", "attachment; filename=\"Export.xls");
			response.getOutputStream().write(arrayOutputStream.toByteArray());
			workbook.close();
		} catch (IOException e) {

			e.printStackTrace();
		}
		return null;
	}

}

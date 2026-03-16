package com.ak.controllers;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ak.beans.Keys;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.VolumeSequenceData;
import com.ak.services.VolumeSequenceService;
import com.ak.utils.FileUtils;
import com.ak.volumeSequence.BalodaBazarVolumeSequence;
import com.ak.volumeSequence.RaipurVolumeSequence;

/**
*
* @updateAuthor Preeti Rani
* @since 21 Jun 2022
* @apiNote This controller used for volume sequence 
*
*/

@Controller
public class VolumeSequeceController {
	

	@Autowired
	private BalodaBazarVolumeSequence balodaBazar;
	
	@Autowired
	private RaipurVolumeSequence raipur;
	
	@Autowired
	private FileUtils fileUtils;
	
	@Autowired
	private Keys keys;
	
	@Autowired
	private VolumeSequenceService volumeSequenceService;
	
	@Autowired
	ModelInitializer modelInitializer;
	
	
	
	/**
	*
	* @author Preeti Rani
	* @apiNote This method used for generate volume CSV Template on
	* jsp
	*
	*
	*/
	
	@RequestMapping(value = "/volumeCSVTemplate", method = RequestMethod.GET)
	public String volumeCSVTemplate(HttpServletRequest request, @RequestParam("subDistrict") String subDistrict,
			@RequestParam("district") String district, HttpServletResponse response) throws IOException {
			if (subDistrict.equals(""))
				fileUtils.volumeCSVTemplate(district);
			else
				fileUtils.volumeCSVTemplate(subDistrict);
		String path = "C:/Resources/";
		File dir = new File(path);
		if (!dir.exists())
			dir.mkdir();
		fileUtils.downloadFile(path, subDistrict + "_Template.csv", response, false);
		return null;
	}

	/**
	*
	* @author Preeti Rani
	* @apiNote This method used for upload volume data by CSV 
	* 
	*
	*
	*/
	
	// create by ankush
		@RequestMapping(value = "/volumeCSVUpload", method = RequestMethod.GET)
		public String uploadBulk3(ModelMap model, HttpServletRequest request) {
			return "departments/volumeCSVUpload";
		}
	
	@RequestMapping(value = "/volumeCSVUpload", method = RequestMethod.POST)
	public String volumeCSVUpload(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district,
			@RequestParam("userId") String userId, RedirectAttributes flashAttributes) throws IOException,
			ClassNotFoundException, InstantiationException, IllegalAccessException, NoSuchMethodException,
			SecurityException, IllegalArgumentException, InvocationTargetException, NoSuchFieldException {
		
		String flage = null;

		if (csv.getOriginalFilename().indexOf(".csv") == -1) {
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
			flage = "Select a valid csv file.";
		} else {
			flage = uploadCSV(request, csv, subDistrict, district, userId);
			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All files have been uploaded successfully.");

			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Files couldn't be uploaded!");
				else {
					flashAttributes.addFlashAttribute("msg", "All files can't be uploaded successfully!");
				}
			}

		}
		return "redirect:/csvUpload";
	}

	private String uploadCSV(HttpServletRequest request, MultipartFile csv, String subDistrict, String district,
			String userId) throws UnsupportedEncodingException, IOException, ClassNotFoundException,
			InstantiationException, IllegalAccessException, NoSuchMethodException, SecurityException,
			IllegalArgumentException, InvocationTargetException, NoSuchFieldException {

		String flage1 = "Success";
		String errorFile = "Success";
		StringBuffer errors = new StringBuffer("");
		// District has no sub district condition
		String[] csvHeader = null;
		csvHeader =  keys.getVolumeCSVHeader();

		// For Hindi Support
		InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(csv.getBytes()), "UTF8");
		BufferedReader csvReader = new BufferedReader(isr);

		String line = "";
		int countLine = 0;
		boolean invalidLine = false;
		List<Integer> lines = new ArrayList<Integer>();
		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				errorFile = "Failed";
				flage1 = "Failed";
				errors.append("\tCSV Empty");
				break;
			}
			String[] data = line.split(",");
			invalidLine = false;
			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					errorFile = "Failed";
					flage1 = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				}

			}
			
			if (data.length == csvHeader.length) {
				if (countLine == 0) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
							flage1 = "Failed";
							errorFile = "Failed";
							errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
									+ csvHeader[i].trim() + ".\n");
							invalidLine = true;
						}
					}
					if (invalidLine)
						break outer;
				} else if (countLine > 0) {
					if (!invalidLine) {
						if(subDistrict.contains("(")) {
							subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
						}
						flage1 = uploadCSVFiles(userId, data, district, subDistrict,"root",request);
						int count =1;
						int n=1;
						if(flage1.equals("Success")) {
							String endVolumeNo,startVolumeNo;
							int endDocNo,startDocNo;
							
							startVolumeNo=data[5].trim();//3001
							endVolumeNo=data[6].trim();//3143
							startDocNo=Integer.parseInt(data[7].trim());//1
							endDocNo=Integer.parseInt(data[8].trim());//1114
							
							//con
							
					    	List<String> volumeList=new ArrayList<String>();
							List<String> documentList1=new ArrayList<String>();//By volumeList one by one(below)
							
							List<String> missingVolumeList=new ArrayList<String>();
							// For Volume contains A,B,C
							boolean con= false;
							//Except Bilaspur, Durg, Raipur
							if(subDistrict.equals("Bilaspur_Sr1-Sr2-Sr3") || subDistrict.equals("Durg") || subDistrict.equals("RAIPUR_SR1-SR2-SR3-SR4")) {
								con=true; // For Volume contains A,B,C
								//Note :- this three subDistrict have own main table. BilaspurMainLotsFile/DurgMainLotsFile/RaipurMainLotsFile
							}
									
									//Get Files from main table
									volumeList=	volumeSequenceService.getVolumeList(startVolumeNo,endVolumeNo,district,subDistrict,con);
									if(volumeList.size()>0) {
										List<String> newVolumeList=new ArrayList<String>();
										List<String> newMissingVolumeList = new ArrayList<String>();
										 if(con == true) {
											//Remove A,B,C in volume list
											  newVolumeList= volumeList.stream().map(volume -> volume.replaceAll("[^\\d.]", "")).distinct().sorted().collect(Collectors.toList());
									         System.out.println(newVolumeList);
										 }
										    //Calculate Volume is missing  and save in table
											 for(int l = Integer.parseInt(startVolumeNo); l <= Integer.parseInt(endVolumeNo) ; l++){
												 if(con == true) {
														if (!newVolumeList.contains(String.valueOf(l))) {
															toString();
															newMissingVolumeList.add(String.valueOf(l));
															System.out.println(newMissingVolumeList);
															newVolumeList.remove(String.valueOf(l));
															volumeList=newVolumeList;
														   }
													}
													else {
													   if (!volumeList.contains(String.valueOf(l))) {
														toString();
														missingVolumeList.add(String.valueOf(l));
													   }
													}
											  }
											 if(newMissingVolumeList.size()>0) {
												
												 missingVolumeList=	newMissingVolumeList.stream().distinct().collect(Collectors.toList());
												 System.out.println("missingVolumeList="+missingVolumeList);
												
												 
											 }
										//save missingVolmee list in database
										if(missingVolumeList.size()>0) {
											volumeSequenceService.saveMissingVolume(missingVolumeList,district,subDistrict);
										}
									    
									    String year=data[3].trim()+"-"+data[4].trim();//From Date and End Date
										//Get Files from main table
										for(String volume:volumeList) {//3001-3114
													documentList1 = volumeSequenceService.getDocumentListByVolume(volume,district,subDistrict,con); 
												
													if(documentList1.size()>0)	{
													List<String> sortedDocumentList1=sortData(documentList1);//For sorting
													
													   //Remove greater than and smaller than number of list
														for (int l = 0; l < sortedDocumentList1.size(); l++) {
															int m = Integer.parseInt(sortedDocumentList1.get(l));
															if (m < startDocNo || m > endDocNo) {
																MissingDocumentNo missingDocumentNo = new MissingDocumentNo();
																missingDocumentNo.setDistrict(district);
																missingDocumentNo.setSubDistrict(subDistrict);
																missingDocumentNo.setVolumeNo(volume);
																missingDocumentNo.setDocumentNo(String.valueOf(m));
																missingDocumentNo.setDateOfRegistration(year);
																volumeSequenceService.saveMissingDocumentNo(missingDocumentNo);
																sortedDocumentList1.remove(l);
																l--;
															}
													 } 
														if(sortedDocumentList1.size()>0)	{
													  int startDocumentList1= Integer.parseInt(sortedDocumentList1.get(0));
													  int endDocumentList1= Integer.parseInt(sortedDocumentList1.get(sortedDocumentList1.size()-1));
												
													  if(startDocumentList1 == 1) {
														  System.out.println("====");
													  }
													  //if document no size is so long -> wrong volume
														if((endDocumentList1-startDocumentList1)>50) {
															
															
															for(String docNo:sortedDocumentList1) {
															//new Lots Module ex SpecialCode+Year+count BB-20172016-1
																
		
																MissingDocumentNo missingDocumentNo=new MissingDocumentNo();
																missingDocumentNo.setDistrict(district);
																missingDocumentNo.setSubDistrict(subDistrict);
																missingDocumentNo.setVolumeNo(volume);
																missingDocumentNo.setDocumentNo(docNo);
																missingDocumentNo.setDateOfRegistration(year);
																volumeSequenceService.saveMissingDocumentNo(missingDocumentNo);
																
															 if(n>1000) {
																 count++;
																 n=1;
															 }//convert BB-20172016-1 to BB-20172016-2 after 1000
															 addInLots(district,subDistrict,volume.trim(),docNo.trim(),data[3].trim(),data[4].trim(),count,con);
															 n++;
															}
														}
														//if documentno size is ok
														else {
													  for(int l = startDocumentList1; l <= endDocumentList1 ; l++){
														
															 if (!sortedDocumentList1.contains(String.valueOf(l))) {
																	//save in db
																	MissingDocumentNo missingDocumentNo=new MissingDocumentNo();
																	missingDocumentNo.setDistrict(district);
																	missingDocumentNo.setSubDistrict(subDistrict);
																	missingDocumentNo.setVolumeNo(volume);
																	missingDocumentNo.setDocumentNo(String.valueOf(l));
																	missingDocumentNo.setDateOfRegistration(year);
																	volumeSequenceService.saveMissingDocumentNo(missingDocumentNo);
																}
															//new Lots Module ex SpecialCode+Year+count BB-20172016-1
															 if(n>1000) {
																 count++;
																 n=1;
															 }//convert BB-20172016-1 to BB-20172016-2 after 1000
															 addInLots(district,subDistrict,volume.trim(),String.valueOf(l).trim(),data[3].trim(),data[4].trim(),count,con);
															 n++;
													  } 
													 }
													}
										}
										 }
													 
								}
									else {
										List<String> unUploadedVolumeList = new ArrayList<String>(); ;
										for(int i=Integer.parseInt(startVolumeNo);i<=Integer.parseInt(endVolumeNo);i++) {
											unUploadedVolumeList.add(String.valueOf(i));
										}
										//Add Missing Volume List
										volumeSequenceService.saveMissingVolume(unUploadedVolumeList,district,subDistrict);
									}
							
						}
						
				}
			}
			else {
				errors.append("\tInvalid Line No.:" + countLine + " and File Id:-"+data[1].trim()+"\n");
				lines.add(countLine);
				invalidLine = true;
				errorFile = "Failed";
			}
			countLine++;
		}
		}
		if (!flage1.equals("Success")) {
			createFailedFileCSV(errors, request, invalidLine);
			errorFile = "Failed";
		}

		return errorFile;

	

	}
	

	private int addInLots(String district, String subDistrict, String volume, String document,
			String fromYear,String toYear, int count, boolean con) {
		//SpecialCode+Year+count BB-20172016-1
		String specialCode=getSpecialCode(district, subDistrict);
		String lotsFileId = specialCode + "-" + fromYear+toYear +"-" + count;
		String alphaRegex = ".*[A-Z].*";
		 //If volume is alpha numeric value
		 if(volume.matches(alphaRegex)) {
			 volume=volume.replaceAll("[^0-9]", "");
		 }
		String fileId=volume+specialCode+document;
		volumeSequenceService.addInLots(lotsFileId,district,subDistrict,fileId,fromYear,toYear,con);
		return 0;
	}


	private List<String> sortData(List<String> documentList1) {
		  List<BigInteger>convertedData=new ArrayList<BigInteger>();
	        for (String s : documentList1) 
	        {
	        	try {convertedData.add(new BigInteger(s));
	        	} catch (Exception exception) {
	        	}
	         
	        }
	        Collections.sort(convertedData);
	        List<String>sortedData=new ArrayList<String>();

	        for (BigInteger b : convertedData) 
	        {
	            sortedData.add(String.valueOf(b));

	        }
	        return sortedData;
	}

	private String uploadCSVFiles(String userId, String[] data, String district, String subDistrict, String string,
			HttpServletRequest request) {
			try {
					VolumeSequenceData balod = new VolumeSequenceData();
					balod.setDistrict(data[1].trim());
					balod.setSubDistrict(data[2].trim());
					balod.setFromYear(data[4].trim());
					balod.setToYear(data[3].trim());
					balod.setFromVolume(data[5].trim());
					balod.setToVolume(data[6].trim());
					balod.setFromDoc(data[7].trim());
					balod.setToDoc(data[8].trim());
					volumeSequenceService.insertOrUpdateVolumeRecord(balod);
					
					
					return "Success";
			}
			catch(Exception e) {
				return "Error With DB"+e;
}
	}

	private String getSpecialCode(String district,String subDistrict) {

		
		if (subDistrict.equalsIgnoreCase("RAIPUR_SR1-SR2-SR3-SR4")) {
			return "RA";

			} else if (subDistrict.equalsIgnoreCase("Tilda")) {
			return "TI";

			} else if (subDistrict.equalsIgnoreCase("Abhanpur")) {
		return "AB";
			} else if (subDistrict.equalsIgnoreCase("Arang")) {
			return "AR";

			}

			else if (subDistrict.equalsIgnoreCase("Balodabazar")) {
			return "BB";
			}

			else if (subDistrict.equalsIgnoreCase("Kasdol")) {
			return "KA";
			}

			else if (subDistrict.equalsIgnoreCase("Bilaigarh")) {
			return "BI";

			} else if (subDistrict.equalsIgnoreCase("Simga")) {
			return "SG";

			} else if (subDistrict.equalsIgnoreCase("Bhatapara")) {
			return "BH";

			} else if (subDistrict.equalsIgnoreCase("Mahasamund")) {
			return "MA";

			} else if (subDistrict.equalsIgnoreCase("Saraipali")) {
		return "SA";

			} else if (subDistrict.equalsIgnoreCase("Bilaspur_Sr1-Sr2-Sr3")) {
			return "BP";
			}

			else if (subDistrict.equalsIgnoreCase("Kota")) {
			return "KO";

			} else if (subDistrict.equalsIgnoreCase("Marwahi")) {
			return "MR";

			} else if (subDistrict.equalsIgnoreCase("Masturi")) {
			return "MS";

			} else if (subDistrict.equalsIgnoreCase("Mungeli")) {
			return "MU";
			} else if (subDistrict.equalsIgnoreCase("Lormi")) {
			return "LO";
			} else if (subDistrict.equalsIgnoreCase("Patharia") || subDistrict.equalsIgnoreCase("PATHRIYA")) {
			return "PA";

			} else if (subDistrict.equalsIgnoreCase("Durg")) {
			return "DU";

			} else if (subDistrict.equalsIgnoreCase("Dhamdha")) {
			return "DH";
			} else if (subDistrict.equalsIgnoreCase("Patan")) {
			return "PT";

			} else if (subDistrict.equalsIgnoreCase("Balod")) {
			return "BA";
			} else if (subDistrict.equalsIgnoreCase("Dondilohara")) {
			return "DO";

			} else if (subDistrict.equalsIgnoreCase("Dallirajhara")) {
			return "DA";

			} else if (subDistrict.equalsIgnoreCase("Gurur")) {
			return "GU";
			} else if (subDistrict.equalsIgnoreCase("Rajnandgaon")) {
			return "RG";
			} else if (subDistrict.equalsIgnoreCase("Khairagarh")) {
			return "KH";
			} else if (subDistrict.equalsIgnoreCase("Mohla")) {

			return "MO";
			} else if (subDistrict.equalsIgnoreCase("Dangargaon") || subDistrict.equalsIgnoreCase("DONGARGAON")) {
				return "DN";
			} else if (subDistrict.equalsIgnoreCase("Dongargarh")) {
			return "DG";

			} else if (subDistrict.equalsIgnoreCase("Chhuikhadan")) {
			return "CH";
			} else if (subDistrict.equalsIgnoreCase("Chhuriya")) {
			return "CR";
			} else if (subDistrict.equalsIgnoreCase("Chouki")) {
			return "CU";
			} else if (subDistrict.equalsIgnoreCase("Kawardha")) {
		return "KW";

			} else if (subDistrict.equalsIgnoreCase("Pandaria") || subDistrict.equalsIgnoreCase("PANDARIYA")) {
			return "PN";

			} else if (subDistrict.equalsIgnoreCase("Raigarh")) {
			return "RI";

			
			} else if (subDistrict.equalsIgnoreCase("Dharamjaigarh")) {
			return "DJ";

			}

			else if (subDistrict.equalsIgnoreCase("Kharsia")) {
			return "KS";
			} else if (subDistrict.equalsIgnoreCase("Jashpur")) {
		return "JA";

			} else if (subDistrict.equalsIgnoreCase("Bageecha")) {
			return "BG";

			} else if (subDistrict.equalsIgnoreCase("Kunkuri")) {
			return "KU";

			} else if (subDistrict.equalsIgnoreCase("Pathalgaon") || subDistrict.equalsIgnoreCase("PATTHALGAON")) {
			return "PG";

			} else if (subDistrict.equalsIgnoreCase("Ambikapur") || subDistrict.equalsIgnoreCase("Ambikar")) {
			return "AM";

			
			} else if (subDistrict.equalsIgnoreCase("Surajpur")) {
			return "SU";

			} else if (subDistrict.equalsIgnoreCase("Pratappur")) {
			return "PR";

			}

			else if (subDistrict.equalsIgnoreCase("Balrampur")) {
			return "BAL";

			} else if (subDistrict.equalsIgnoreCase("Sitapur")) {
			return "SI";

			} else if (subDistrict.equalsIgnoreCase("Kusmi")) {
			return "KM";

			} else if (subDistrict.equalsIgnoreCase("Ramanujganj")) {
			return "RM";

			} else if (subDistrict.equalsIgnoreCase("Manendragarh") || subDistrict.equalsIgnoreCase("Manedragarh")) {
			return "MN";
			} else if (subDistrict.equalsIgnoreCase("Baikunthpur")) {
			return "BK";

			} else if (subDistrict.equalsIgnoreCase("Bharatpur")) {
			return "BHT";

			} else if (subDistrict.equalsIgnoreCase("Malkharoda") || subDistrict.equalsIgnoreCase("MALKHAROUDA")) {
		return "ML";

			} else if (subDistrict.equalsIgnoreCase("Palmgarh") || subDistrict.equalsIgnoreCase("PAMGARH")) {
		return "PM";
			} else if (subDistrict.equalsIgnoreCase("Sakti")) {
			return "SK" ;

			} else if (subDistrict.equalsIgnoreCase("Dabhara") || subDistrict.equalsIgnoreCase("DABHRA")) {
			return "DB";

			} else if (subDistrict.equalsIgnoreCase("Champa")) {
			return "CA";

			} else if (subDistrict.equalsIgnoreCase("Janjgir")) {
			return "JN";

			} else if (subDistrict.equalsIgnoreCase("Jajaipur")) {
			return "JI";

			} else if (district.equalsIgnoreCase("JANJGIRCHAMPA") && subDistrict.equalsIgnoreCase("Nawagarh")) {
			return "NA";

			} else if (subDistrict.equalsIgnoreCase("Akaltara")) {
		return "AK";

			} else if (subDistrict.equalsIgnoreCase("Jagdalpur")) {
			return "JG";

			} else if (subDistrict.equalsIgnoreCase("Kondagaon")) {
			return "KN";

			} else if (subDistrict.equalsIgnoreCase("Kanker")) {
			return "KK";
			} else if (subDistrict.equalsIgnoreCase("Bhanupratapur")) {
			return "BN";

			} else if (subDistrict.equalsIgnoreCase("Pankhajur")) {
			return "PK";

			} else if (subDistrict.equalsIgnoreCase("Antagarh")) {
			return "AN";

			} else if (subDistrict.equalsIgnoreCase("Narayanpur")) {
			return "NR";

			} else if (subDistrict.equalsIgnoreCase("Dantewada")) {
			return "DW";

		} else if (subDistrict.equalsIgnoreCase("Bijapur")) {
			return "BJ";

		} else if (subDistrict.equalsIgnoreCase("Sukma")) {
		    return "SM";

		} else if (subDistrict.equalsIgnoreCase("konta")) {
			return "KT";

		} else if (subDistrict.equalsIgnoreCase("Korba")) {
			return "KR";

		} else if (subDistrict.equalsIgnoreCase("Pali")) {
				return "PL";
		} else if (subDistrict.equalsIgnoreCase("Hardibazar")) {
			return "HA";

		} else if (subDistrict.equalsIgnoreCase("Katghora")) {
			return "KG";
		} else if (subDistrict.equalsIgnoreCase("Dhamtari")) {
			return "DT";
		} else if (subDistrict.equalsIgnoreCase("Kurud")) {
			return "KD";

		} else if (subDistrict.equalsIgnoreCase("Nagri")) {
			return "NG";

		} else if (subDistrict.equalsIgnoreCase("Gariyaband")) {
			return "GA";
		}

		else if (subDistrict.equalsIgnoreCase("Devbhog")) {
			return "DE";

		} else if (subDistrict.equalsIgnoreCase("Rajim")) {
			return "RJ";

		} else if (subDistrict.equalsIgnoreCase("Bilha")) {
			return "BL";

		} else if (subDistrict.equalsIgnoreCase("Pendraroad")) {
			return "PE";
		} else if (subDistrict.equalsIgnoreCase("Takhatpur")) {
			return "TA";

		} else if (subDistrict.equalsIgnoreCase("Gundardehi")) {
			return "GN";

		} else if (subDistrict.equalsIgnoreCase("Bemetara")) {
		  return "BE";

		} else if (subDistrict.equalsIgnoreCase("Berla")) {
			return "BR";

		} else if (subDistrict.equalsIgnoreCase("Saja")) {
			return "SJ";
		} else if (district.equalsIgnoreCase("BEMETARA") && subDistrict.equalsIgnoreCase("Nawagarh")) {
			return "NW";

		} else if (subDistrict.equalsIgnoreCase("Dharmjaigarh")) {
			return "DJ";

		} else if (subDistrict.equalsIgnoreCase("Gharghora")) {
			return "GH";

		} else if (subDistrict.equalsIgnoreCase("Kharsiya")) {
			return "KS";

		} else if (subDistrict.equalsIgnoreCase("Saranggarh")) {
			return "SR";

		} else if (subDistrict.equalsIgnoreCase("Keshkal")) {
			return "KE";

		}

		else if (subDistrict.equalsIgnoreCase("Palari")) {
			return "PI";

		} else if (subDistrict.equalsIgnoreCase("Basna")) {
			return "BS";

		} else if (subDistrict.equalsIgnoreCase("Pithora")) {
			return "PH";

		} else if (subDistrict.equalsIgnoreCase("Gandi")) {
			return "GD";

		} else if (subDistrict.equalsIgnoreCase("Bodla")) {
			return "BO";

		}

		return "001";
	
	}

	void createFailedFileCSV(StringBuffer errors, HttpServletRequest request, boolean invalidLine) throws IOException {
		ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
		arrayOutputStream.write(errors.toString().getBytes());
		request.getSession(invalidLine).setAttribute("csvErrFile", arrayOutputStream);
	}
	
	public boolean checkBalodaBazarVolumeSequence(String date,String fileId) throws ClassNotFoundException, InstantiationException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException, NoSuchFieldException
	{	
		
		int year=0;	
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate d = LocalDate.parse(date, formatter);
		
		try {
			if (d.isAfter(LocalDate.parse("01-04-2013", formatter))
					&& d.isBefore(LocalDate.parse("31-03-2014", formatter))) {
				year = 20132014;
			} else if (d.isAfter(LocalDate.parse("01-04-2014", formatter))
					&& d.isBefore(LocalDate.parse("31-03-2015", formatter))) {
				year = 20142015;
			} else if (d.isAfter(LocalDate.parse("01-04-2015", formatter))
					&& d.isBefore(LocalDate.parse("31-03-2016", formatter))) {
				year = 20152016;
			} else if (d.isAfter(LocalDate.parse("01-04-2016", formatter))
					&& d.isBefore(LocalDate.parse("31-03-2017", formatter))) {
				year = 20162017;
			} else if (d.isAfter(LocalDate.parse("01-03-2017", formatter))
					&& d.isBefore(LocalDate.parse("31-04-2018", formatter))) {
				year = 20172018;
			} else
				return false;
		} catch (Exception e) {
			System.out.println(e);
		}
		
	/* String year = date.split("-")[2]; */
		
		int StartIndex = 0;
		int EndIndex = 0;
		int i = 0;
		String str = fileId;
		
		char[] ch = str.toCharArray();
		for (char c : ch) {
			int temp = (int) c;

			if ((temp <= 90 & temp >= 65))
				if (StartIndex == 0) {
					StartIndex = i;
				} else {

					EndIndex = i;
				}
			++i;
		}
		String matchWOrd = fileId.substring(StartIndex, EndIndex + 1);
		String volumeNo = fileId.split(matchWOrd)[0];
		/*
		 * String repl = volumeNo.replaceAll("..(?!$)", "$0 "); String[] volume =
		 * repl.split(" ");
		 */
		
		
		switch(matchWOrd) {
		
		case "BB":
			boolean BB =checkSequenceByDistrictCode(volumeNo,year,balodaBazar);
			if(BB==true)
				return true;
			else 
				return false;
		case "KA":
			boolean KA =true; checkSequenceByDistrictCode(volumeNo,year,balodaBazar);
			if(KA==true)
				return true;
			else
			return false;
		case "BI":
			return false;
		case "BH":
			return false;
		case "MA":
			return false;
		case "SA":
			return false;
		case "DE":
			return false;
		case "RJ":
			return false;
		case "GA":
			return false;
		case "BP":
			return false;
		case "KO":
			return false;
		case "MR":
			return false;
		case "MS":
			return false;
		case "BL":
			return false;
		case "PE":
			return false;
		case "TA":
			return false;
		case "RA":
			boolean RA = checkSequenceByDistrictCode(volumeNo,year,raipur);
			if(RA==true)
				return true;
			else 
			return false;
		case "MU":
			return false;
		case "PA":
			return false;
		case "LO":
			return false;
		case "DU":
			return false;
		case "DH":
			return false;
		case "PT":
			return false;
		case "BA":
			return false;
		case "DO":
			return false;
		case "DA":
			return false;
		case "GU":
			return false;
		case "GN":
			return false;
		case "BE":
			return false;
		case "BR":
			return false;
		case "SJ":
			return false;
		case "NA":
			return false;
		case "RG":
			return false;
		case "MO":
			return false;
		case "KH":
			return false;
		case "DN":
			return false;
		case "DG":
			return false;
		case "CH":
			return false;
		case "CR":
			return false;
		case "CU":
			return false;
		case "KW":
			return false;
		case "PN":
			return false;
		case "RI":
			return false;
		case "DJ":
			return false;
		case "GH":
			return false;
		case "KS":
			return false;
		case "SR":
			return false;
		case "JA":
			return false;
		case "BG":
			return false;
		case "KU":
			return false;
		case "PG":
			return false;
		case "AM":
			return false;
		case "SI":
			return false;
		case "BAL":
			return false;
		case "KM":
			return false;
		case "RM":
			return false;
		case "SU":
			return false;
		case "PR":
			return false;
		case "BK":
			return false;
		case "MN":
			return false;
		case "JN":
			return false;
		case "ML":
			return false;
		case "PM":
			return false;
		case "SK":
			return false;
		case "DB":
			return false;
		case "CA":
			return false;
		case "JI":
			return false;
		case "NW":
			return false;
		case "AK":
			return false;
		case "JG":
			return false;
		case "KN":
			return false;
		case "KE":
			return false;
		case "KK":
			return false;
		case "BN":
			return false;
		case "PK":
			return false;
		case "AN":
			return false;
		case "NR":
			return false;
		case "DW":
			return false;
		case "BJ":
			return false;
		case "KT":
			return false;
		case "SM":
			return false;
		case "KR":
			return false;
		case "KG":
			return false;
		case "HA":
			return false;
		case "PL":
			return false;
		case "DT":
			return false;
		case "KD":
			return false;
		case "NG":
			return false;
		default:
			return false;
		}
		
		
				
	}
	
	public <E> boolean checkSequenceByDistrictCode(String vol,int year,E data) throws ClassNotFoundException, InstantiationException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException, NoSuchFieldException
	{
		int volumeNO=0;
		int minRange=0;
		int maxRange=0;
		
		switch (year) {
		case 20132014:
			Field filed20132014 = data.getClass().getDeclaredField("seq20132014");
			filed20132014.setAccessible(true);
			String bb20132014 = (String) filed20132014.get(data);
			String[] sequence20132014 = bb20132014.split("-");
			
			 volumeNO=Integer.parseInt(vol);
			 minRange=Integer.parseInt(sequence20132014[0]);
			 maxRange=Integer.parseInt(sequence20132014[1]);
			
			if (volumeNO>=minRange && volumeNO<=maxRange )					
				return true;
			else
				return false;

		case 20142015:
			Field filed20142015 = data.getClass().getDeclaredField("seq20142015");
			filed20142015.setAccessible(true);
			String bb20142015 = (String) filed20142015.get(data);
			String[] sequence20142015 = bb20142015.split("-");
			
			 volumeNO=Integer.parseInt(vol);
			 minRange=Integer.parseInt(sequence20142015[0]);
			 maxRange=Integer.parseInt(sequence20142015[1]);
			
			if (volumeNO>=minRange && volumeNO<=maxRange )					
				return true;
			else
				return false;
		case 20152016:
			Field filed20152016 = data.getClass().getDeclaredField("seq20152016");
			filed20152016.setAccessible(true);
			String bb20152016 = (String) filed20152016.get(data);
			String[] sequence20152016 = bb20152016.split("-");
			
			 volumeNO=Integer.parseInt(vol);
			 minRange=Integer.parseInt(sequence20152016[0]);
			 maxRange=Integer.parseInt(sequence20152016[1]);
			
			if (volumeNO>=minRange && volumeNO<=maxRange )					
				return true;
			else
				return false;

		case 20162017:
			Field filed20162017 = data.getClass().getDeclaredField("seq20162017");
			filed20162017.setAccessible(true);
			String bb20162017 = (String) filed20162017.get(data);
			String[] sequence20162017 = bb20162017.split("-");
			
			 volumeNO=Integer.parseInt(vol);
			 minRange=Integer.parseInt(sequence20162017[0]);
			 maxRange=Integer.parseInt(sequence20162017[1]);
			
			if (volumeNO>=minRange && volumeNO<=maxRange )					
				return true;
			else
				return false;

		default:
			return false;
		}
       
	}
	
	
	@RequestMapping(value = "/getVolumeSequenceYearHelp", method = RequestMethod.GET)
	public String getVolumeSequenceYearHelp(HttpServletRequest request, HttpServletResponse response, @RequestParam("help") String help,
			@RequestParam("key") String key, @RequestParam("value") String value) throws IOException {
		String uId = modelInitializer.getId(request);
		if(value.contains("(")) {
			value = value.substring(0, value.indexOf("("));
		}
		PrintWriter out = response.getWriter();
		String helpBox = volumeSequenceService.getVolumeSequenceYearHelp(help, key, value, uId);
		out.println(helpBox);
		return null;
	}
	
	
	@RequestMapping(value = "/uploadVolumeSequence", method = RequestMethod.GET)
	public String uploadVolumeSequence(ModelMap model, HttpServletRequest request) {
		String uId = modelInitializer.getId(request);
		if (uId == null)
			return "error";
		return "uploadVolumeSequence";
	}
	
	

	
	


	@SuppressWarnings("unused")
	@RequestMapping(value = "/uploadVolumeSequence", method = RequestMethod.POST)
	public String uploadVolumeSequence(HttpServletRequest request, @RequestParam("csv") MultipartFile csv,
			@RequestParam("subDistrict") String subDistrict, @RequestParam("district") String district,
			@RequestParam("userId") String userId, RedirectAttributes flashAttributes) throws IOException,
			ClassNotFoundException, InstantiationException, IllegalAccessException, NoSuchMethodException,
			SecurityException, IllegalArgumentException, InvocationTargetException, NoSuchFieldException {
		String flage = null;

		if (csv.getOriginalFilename().indexOf(".csv") == -1) {
			flashAttributes.addFlashAttribute("msg", "Select a valid csv file.");
			flage = "Select a valid csv file.";
		} else {
			flage = uploadVolumeSequenceCSV(request, csv, subDistrict, district, userId);
			if (flage.equals("Success")) {
				flashAttributes.addFlashAttribute("msg", "All files have been uploaded successfully.");

			} else {
				flashAttributes.addFlashAttribute("err", "1");
				if (flage.equals("Failed"))
					flashAttributes.addFlashAttribute("msg", "Files couldn't be uploaded!");
				else {
					flashAttributes.addFlashAttribute("msg", "All files can't be uploaded successfully!");
				}
			}

		}
		return "redirect:/uploadVolumeSequence";
	}

	private String uploadVolumeSequenceCSV(HttpServletRequest request, MultipartFile csv, String subDistrict, String district,
			String userId) throws UnsupportedEncodingException, IOException, ClassNotFoundException,
			InstantiationException, IllegalAccessException, NoSuchMethodException, SecurityException,
			IllegalArgumentException, InvocationTargetException, NoSuchFieldException{


		String flage1 = "Success";
		String errorFile = "Success";
		StringBuffer errors = new StringBuffer("");
		// District has no sub district condition
		String[] csvHeader = null;
		csvHeader =  keys.getVolumeCSVHeader();

		// For Hindi Support
		InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(csv.getBytes()), "UTF8");
		BufferedReader csvReader = new BufferedReader(isr);

		String line = "";
		int countLine = 0;
		boolean invalidLine = false;
		List<Integer> lines = new ArrayList<Integer>();
		outer: while ((line = csvReader.readLine()) != null) {
			if (csvHeader == null) {
				errorFile = "Failed";
				flage1 = "Failed";
				errors.append("\tCSV Empty");
				break;
			}
			String[] data = line.split(",");
			invalidLine = false;
			if (data.length != csvHeader.length) {
				if (countLine == 0) {
					errorFile = "Failed";
					flage1 = "Failed";
					errors.append("\tInvalid Csv Header!\n");
					break outer;
				}

			}
			
			if (data.length == csvHeader.length) {
				if (countLine == 0) {
					for (int i = 0; i < csvHeader.length; i++) {
						if (!csvHeader[i].trim().equalsIgnoreCase(data[i].trim())) {
							flage1 = "Failed";
							errorFile = "Failed";
							errors.append("\tInvalid Header " + data[i].trim() + ". It should be as "
									+ csvHeader[i].trim() + ".\n");
							invalidLine = true;
						}
					}
					if (invalidLine)
						break outer;
				} else if (countLine > 0) {
					if (!invalidLine) {
						if(subDistrict.contains("(")) {
							subDistrict = subDistrict.substring(0, subDistrict.indexOf("("));
						}
						flage1 = uploadCSVFiles(userId, data, district, subDistrict,"root",request);
						if(!flage1.equals("Success")) {
							errors.append("\tInvalid Line No.:" + countLine + "");
							lines.add(countLine);
							invalidLine = true;
							errorFile = "Failed";
						}
						
				}
			}
			else {
				errors.append("\tInvalid Line No.:" + countLine + "");
				lines.add(countLine);
				invalidLine = true;
				errorFile = "Failed";
			}
			countLine++;
		}
		}
		if (!flage1.equals("Success")) {
			createFailedFileCSV(errors, request, invalidLine);
			errorFile = "Failed";
		}

		return errorFile;

	

	
	
	}
	
	
}

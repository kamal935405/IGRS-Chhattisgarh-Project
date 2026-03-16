package com.ak.daos;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;

import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.modals.Register;
import com.ak.services.CommonService;
import com.ak.services.LotsDataMainService;
import com.ak.services.UserService;
import com.ak.utils.Utils;

/*For Upload Data Form Module - 22-11-2021*/

@Repository("bulkUpdateVolumeDao")
public class BulkUpdateVolumeDaoImpl implements BulkUpdateVolumeDao {

	@Autowired
	private SessionFactory sessionFactory;
	@Autowired
	UserService userService;

	@Autowired
	CommonService commonService;

	@Autowired
	private Utils utils;
	
	@Autowired
    private LotsDataMainService lotsDataMainService;
	
		
		@Override
		public void UpdateVolume(String [] data, String district, String subDistrict,Register reg) {
			
			String data2=data[2];
			
			
			while(data2.startsWith(";") || data2.startsWith("-") || data2.startsWith("/")) {
				data2=data2.substring(1,data2.length());
				
			}
			
			
			
			while(data2.contains("--")) {
				data2=data2.replace("--", "-");
			}
			
			Register register = new Register();
			register.setSno(reg.getSno());
			register.setDistrict(reg.getDistrict());
			register.setSubDistrict(reg.getSubDistrict());
			
			
			register.setVolumeNumber(data[1]);
			register.setNoOfDocuments(data[3]);
			while(data[2].contains("--")) {
				data[2]=data[2].replaceAll("--","-");
				}
			while(data[2].contains(";;")) {
				data[2]=data[2].replaceAll(";;",";");
				}
			if(data[2].startsWith("-") ||  data[2].startsWith(";"))
				data[2]=data[2].substring(1, data[2].length());
				
			
			register.setDocumentNumber(data[2]);
			register.setTotalPages(data[4]);
			register.setPageSize(data[5]);
			register.setCollectedFrom(data[6]);
			register.setOfficialsNameCollector(data[7]);
			register.setDesignationCollector(data[8]);
			if (data[9].contains(";"))
				register.setCollectionDate(data[9].replaceAll(";", ""));
			else
				register.setCollectionDate(data[9]);
			register.setVendorName(data[10]);
			register.setVendorDesignation(data[11]);
			register.setComments(data[12]);

			register.setReturnedTo(data[13]);
			register.setOfficialsNameReturner(data[14]);
			register.setDesignationReturner(data[15]);
			if (data[15].contains(";"))
				register.setReturnDate(data[15].replaceAll(";", ""));
			else
				register.setReturnDate(data[15]);
			commonService.saveRegisterFile(register);
		}
		
		@Override
		public Register getAlldata(String [] data, String district, String subDistrict) {
			List list = sessionFactory.getCurrentSession()
					.createQuery(" FROM  Register r where r.volumeNumber='"+data[1]+"' and r.subDistrict='" + subDistrict +"'" ).list();
			for (Iterator it = list.iterator(); it.hasNext();)
				return (Register) it.next();
			return null;
		}
		
		@Override
		public boolean isContainAlphabetOrDash(String [] data) {
			
			String pattern = "^[0-9-;]+$";
			String pattern1 = "^[0-9]+$";
			
			
	boolean result=data[2].matches(pattern);
	boolean result1=data[3].matches(pattern1);
	if(!result || !result1) {
		return false;
	}

	else
		
		return true;		
		
			
		}
		
		@SuppressWarnings("unchecked")
		@Override
		public void changeStatus(String fileId, String sno, String status, String SubDistrict, String district) {

			// change file location by ankush on 10-03-2022
			List<String> location = sessionFactory.getCurrentSession()
					.createQuery("select d.location from " + district + " d where d.sno='" + sno + "'").list();

			String fileLocation = location.get(0);

			String newLocation = null;
			if (status.equals("NP"))
				newLocation = utils.generateFileLocationForDataEntry(district, SubDistrict);
			else
				newLocation = utils.generateFilePath(SubDistrict, status);

			File oldFile = new File(fileLocation + fileId + ".pdf");
			File newFile = new File(newLocation + fileId + ".pdf");

			// this condition stop to delete file automatic
			boolean flg = false;
			if (!newFile.exists()) {
				try {
					Path copy = Files.copy(oldFile.toPath(), newFile.toPath());
					if (copy.toFile().exists() && (!copy.equals(oldFile.toPath()))) {
						fileLocation = newLocation;
						flg = true;
					}
				} catch (IOException e) {
					e.printStackTrace();
				}
			} else {
				fileLocation = newLocation;
			}
			String query = "Update " + district + " set status='" + status + "' , location='" + fileLocation
					+ "' where sno='" + sno + "'";
			Query createQuery = sessionFactory.getCurrentSession().createQuery(query);
			int executeUpdate = createQuery.executeUpdate();
			
			if (flg && executeUpdate > 0) {
				// update status in lots table
	            lotsDataMainService.updateFileIdStatus(fileId, status, "NEEL", district);
				oldFile.delete();
			}
		}
}
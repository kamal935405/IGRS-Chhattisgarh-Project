package com.ak.daos;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.HibernateException;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;
import com.ak.services.CommonService;
import com.ak.services.VolumeSequenceService;
import com.upload.modals.DataEntry;
import com.verify.modals.MasterAndPercentagerAccessBean;
import com.verify.repository.MasterAndPercentagerFileRepo;

@Repository("CheckDao")
@SuppressWarnings({ "rawtypes", "unchecked" })
public class CheckDaoImpl implements CheckDao {
	
	@Autowired
	private SessionFactory sessionFactory;
	private Session session;
	
	@Autowired
	  private VolumeSequenceService volumeSequenceService;
	
	@Autowired
    private MasterAndPercentagerFileRepo masterRepo;
	
	@Autowired
	private CommonService commonService;


	@Override
	public List<CommonModal> getAllData(String district, String subDistrict) {
		
		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "'";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((CommonModal) it.next());
		return records;
	}


	@Override
	public List<CommonModal> getAllDataByYear(String district, String subDistrict, String year) {
	
		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict
				+ "' and d.dateOfRegistration like '%" + year + "'";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((CommonModal) it.next());
		return records;
	}


	@Override
	public List<Register> getAllRegisterData(String district, String subDistrict) {
	
		List<Register> records = new ArrayList<Register>();
		session = sessionFactory.getCurrentSession();

		for (Iterator it = session.createQuery(
				"From Register reg where reg.subDistrict='" + subDistrict + "' and reg.district='" + district + "'")
				.list().iterator(); it.hasNext();)
			records.add((Register) it.next());

		return records;
	}


	@Override
	public BigInteger getCountOfVolume(String volumeno, String district, String subDistrict) {
		String query = "SELECT count(*) FROM " + district + " where VolumeNo='" + volumeno + "' and subDistrict='"
				+ subDistrict + "' ";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(query).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}


	@Override
	public String getNoofDocumentRegister(String volumeno, String district, String subDistrict) {

		String query = "SELECT NoOfDocuments FROM register where VolumeNumber='" + volumeno + "' and district='"
				+ district + "' and SubDistrict='" + subDistrict + "';";
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(query).list().iterator(); it.hasNext();)
			return (String) it.next();
		
		return null;
	}


	@Override
	public List<String> getVolumeFromMain(String district, String subDistrict) {
		String query = "SELECT distinct(VolumeNo) FROM " + district + " where  district='" + district
				+ "' and SubDistrict='" + subDistrict + "';";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
	}


	@Override
	public List<String> getVolumeFromMainByYear(String district, String subDistrict, String year) {

		String query = "SELECT distinct(VolumeNo) FROM " + district + " where  district='" + district
				+ "' and SubDistrict='" + subDistrict + "' and dateOfRegistration like '%" + year + "';";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
	}


	@Override
	public List<DataEntry> getAllDataFromDataEntry(String district, String subDistrict) {
		List<DataEntry> records = new ArrayList<DataEntry>();
		String query = "select d from DataEntry d where d.districts='" + district + "' and  d.subDistrict='"
				+ subDistrict + "'";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((DataEntry) it.next());
		return records;
	}


	@Override
	public List<String> getFileLocationUsingFileId(String district, String subDistrict, String fileName1) {

		String query = "SELECT Location FROM dataentry where  Districts='" + district + "'and SubDistrict='"
				+ subDistrict + "' and FileId='" + fileName1 + "';";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
	}


	@Override
	public List<MissingDocumentNo> getMissingDocuments(String district, String subDistrict, String year) {
		
		List<MissingDocumentNo> records = new ArrayList<MissingDocumentNo>();
		String query = "select d from MissingDocumentNo d where d.district='" + district + "' and  d.subDistrict='"
				+ subDistrict + "' and d.dateOfRegistration = '" + year + "'";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((MissingDocumentNo) it.next());
	
		
		return records;
	}


	@Override
	public List<String> getCompareFileIdInMainTable(List<String> fileId,String district) {
		
		String allFileId = fileId.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));
		
		String query="select FileId from "+district.toLowerCase()+" where  fileId In("+allFileId+")";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
		
	}

	@Override
	public int deleteByFileIdInMissingDoucments(String volumeNo, String district, String subDistirct,
			String documentNO) {

		String query = "Delete from missingdocumentno where District='" + district + "' and SubDistrict='" + subDistirct
				+ "' and  VolumeNo='" + volumeNo + "' and documentNo='" + documentNO + "'";

		int executeUpdate = 0;
		try {
			executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();
		} catch (HibernateException hibernateException) {
			hibernateException.getStackTrace();
		}
		return executeUpdate;
	}


	@Override
	public List<String> getAllDataByDistrictSubDistrictAndYear(String district, String subDistrict, String year) {

		String query = "select FileId from " + district.toLowerCase() + " where district='" + district
				+ "' and  subDistrict='" + subDistrict + "' and dateOfRegistration Like '%" + year + "%'";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
		
	}


	@Override
	public List<VolumeSequenceData> getDataFromVolumeOfSequence(String district, String subDistrict, String year) {

		String[] split = year.split("-");
		String toYear = split[0];
		String fromYear = split[1];
		String query = "select d from VolumeSequenceData d where d.district='" + district.toUpperCase()
				+ "' and  d.subDistrict='" + subDistrict.toUpperCase() + "' and d.FromYear = '" + fromYear
				+ "' and d.ToYear='" + toYear + "'";

//		String query = "SELECT * FROM volumesequencedata where district='" + district.toUpperCase() + "' and  subDistrict='" + subDistrict.toUpperCase() + "' and FromYear='"+fromYear+"' and ToYear='"+toYear+"'";

		List<VolumeSequenceData> records = new ArrayList<VolumeSequenceData>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((VolumeSequenceData) it.next());
		return records;

	}

	@Override
	public List<String> getFileIdByVolumeNo(String district, String subDistrict, List<String> volumesList) {
		String volumeList = volumesList.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));

		String query = "select FileId from " + district.toLowerCase() + " where subDistrict='" + subDistrict
				+ "' and  VolumeNo In(" + volumeList + ")";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
	}

	@Override
	public List<String> getFileIdFromLotsTable(String district, String subDistrict, List<String> fileIds) {
		
		 
		
		String fileids = fileIds.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));

		String query = "select FileId from " + district.toLowerCase() + "lotsfile where subDistrict='" + subDistrict
				+ "' and   fileId In(" + fileids + ")";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
	}

	@Override
	public Map<String, Integer> getFilesStatusByDistrictSubDistrict(String district, String subDistrict) {

		Map<String, Integer> map = new HashMap<String, Integer>();
		
		String[] status =new String[] {"A", "P", "NP", "NR", "R"};
		List<Integer> Status = new ArrayList<Integer>();
		
		for(String file:status){
		String query1 = "select distinct(count(fileid)) from " + district.toLowerCase() + " where subDistrict='" + subDistrict +"'  and  status='" + file +"'";
		
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query1).list().iterator(); it.hasNext();)
			Status.add(((BigInteger) it.next()).intValue());
		}
		
		map.put("A", Status.get(0)); 
		map.put("P", Status.get(1));
		map.put("NP",Status.get(2));
		map.put("NR",Status.get(3));
		map.put("R", Status.get(4));

		return map;
	}
	

	@Override
	public List<String> getFileIdByStatus(String status, String district, String subDistrict) {
	
		String query="Select fileId  from " + district.toLowerCase() + " where subDistrict='" + subDistrict +"'  and  status='" + status +"'";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
		
	}

	@Override
	public void deleteDataInVolumeSequence(String snos) {
		String q = "Delete From VolumeSequenceData  where Sno='" + snos + "'";
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery(q);
		createSQLQuery.executeUpdate();
		
	}

	@Override
	public List<CommonModelLotsFile> getAllDataLotsFile(String district, String subDistrict,String year) {
		
		List<CommonModelLotsFile> records = new ArrayList<CommonModelLotsFile>();
		
		
		String[] split = year.split("-");
		String fromYear = split[0];
		String toYear = split[1];
		
		String query = "select d from " + district + "LotsFile d where d.subDistrict='" + subDistrict + "' and d.toYear='" + toYear + "' and d.fromYear='"+fromYear+"' ";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((CommonModelLotsFile) it.next());
		return records;
	}

	@Override
	public int deleteFromLotsFileId(String district, String subDistrict, Set<Integer> duplicates) {
		
		
		String allFileId = duplicates.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));
		String query = "Delete from " + district + "LotsFile where District='" + district + "' and SubDistrict='" + subDistrict
				+ "' and  LotNo In(" + allFileId + ")";
		int executeUpdate = 0;
		try {
			executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();
		} catch (HibernateException hibernateException) {
			hibernateException.getStackTrace();
		}
		return executeUpdate;
		
	}

	@Override
	public List<CommonModal> getDataByFileIds(String district, String subDistrict, String[] fileids) {
		
		 List<String> asList = Arrays.asList(fileids);
		
		String fileid = asList.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));
		
		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' AND d.fileId In(" + fileid + ")";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((CommonModal) it.next());
		return records;
	}


	@Override
    public String getLotsYearHelp(String help, String key, String value, String uId) {
        String collect = masterRepo.findByDistrictAndSubDistrictOrderByYearDesc(key, value).stream()
                .filter(p -> p != null && !p.getYear().equals("OTHER")).map(m -> m.getYear())
                .collect(Collectors.joining("<@>"));

        return collect;

    }


	@Override
	/**
	 * @Recreated By Mitesh Sharma
	 */	
	public Map<String, String> getLotFileIdsStatus(String district, String subDistrict, String lotsyear) {
		
        Map<String, String> map = new HashMap<>();
		String[] split = lotsyear.split("-");
		Integer fromYear = Integer.parseInt(split[0]);
		Integer ToYear = Integer.parseInt(split[1]);              
 
		String query1="select sum(if(status='A',1,0)),sum(if((status='P' and page='NL'),1,0)),sum(if(status='P' and page != 'NL' ,1,0)),sum(if(status='R',1,0)),sum(if(status='NR',1,0)),count(status),sum(if(status='NP',1,0))  from "+district+ " where subDistrict='"+ subDistrict+"' and   str_to_date(dateOfRegistration,'%d-%m-%Y') between '"+fromYear+"-03-31' and '"+ToYear+"-04-01'";
	    List<Object[]> list = sessionFactory.getCurrentSession().createSQLQuery(query1).list();
		
	    if(list.get(0)[0] != null) {
			
			map.put("Lots", lotsyear);
			map.put("NP",list.get(0)[6].toString());
			map.put("A",list.get(0)[0].toString()); 
			map.put("PNL", list.get(0)[1].toString());
			map.put("P" ,list.get(0)[2].toString());
			map.put("R",list.get(0)[3].toString());
			map.put("NR", list.get(0)[4].toString());
			map.put("totalFiles", String.valueOf(list.get(0)[5].toString()) );
		    
	    }

		return map;
	}

	@Override
	/**
	 * @Recreated By Mitesh Sharma
	 */
	public ArrayList<Map<String, String>> getAllLotFileIdsStatus(String district, String subDistrict) {


        List<MasterAndPercentagerAccessBean> years = masterRepo.findByDistrictAndSubDistrictOrderByYearDesc(district, subDistrict);
  		return  years.stream().filter(f-> !f.getYear().equalsIgnoreCase("other")).map(year-> getLotFileIdsStatus(district, subDistrict, year.getYear())).collect(Collectors.toCollection(ArrayList::new));
	
	}

	@Override
	public List<String> getlotsFileIdByStatus(String status, String district, String subDistrict,String lot) {
		
		String[] split = lot.split("-");
		Integer fromYear = Integer.parseInt(split[0]);
		Integer toYear = Integer.parseInt(split[1]);
    
	String query;
		if("null".equals(status)) {
			query="Select fileId  from " + district + "LotsFile where subDistrict='" + subDistrict +"'  and  status is " + status +" and FromYear='"+fromYear+"'  and ToYear='"+toYear+"'";
		}
		else {
			 query="Select fileId  from " + district + "LotsFile where subDistrict='" + subDistrict +"'  and  status='" + status +"' and FromYear='"+fromYear+"'  and ToYear='"+toYear+"'";	
		}
		
		
		
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());

		return records;
	}


	
	@Override
	public List<VolumeSequenceData> getVolumeOfSequenceData(String district, String subDistrict) {

		
		String query = "select d from VolumeSequenceData d where d.district='" + district.toUpperCase()
				+ "' and  d.subDistrict='" + subDistrict.toUpperCase() + "'";

//		String query = "SELECT * FROM volumesequencedata where district='" + district.toUpperCase() + "' and  subDistrict='" + subDistrict.toUpperCase() + "' and FromYear='"+fromYear+"' and ToYear='"+toYear+"'";

		List<VolumeSequenceData> records = new ArrayList<VolumeSequenceData>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((VolumeSequenceData) it.next());
		return records;

	}

	@Override
	public ArrayList<Map<String, String>> getVolumesByDistrictAndSubDistirct(String district, String subDistrict) {

		List<Integer> records = new ArrayList<Integer>();
		ArrayList<Map<String, String>> files = new ArrayList<>();

		String[] Years = new String[] { "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2009", "2008",
				"2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995",
				"1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984"};

		for (int i = 0; i < Years.length; i++) {
			String query = "select count(distinct(volumeNo))  from " + district + " where subDistrict='" + subDistrict
					+ "' and dateOfRegistration like'%" + Years[i] + "%'";

			session = sessionFactory.getCurrentSession();
			for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
				records.add(((BigInteger) it.next()).intValue());
		}

		try {
			int i = 0;
			for (Integer data : records) {
				Map<String, String> map = new HashMap<>();
				map.put("Volumes", data.toString());
				map.put("Years", Years[i]);
				files.add(map);
				i++;
			}
		} catch (Exception e) {
			System.out.println(e);
		}

		return files;
	}

	@Override
	public ArrayList<Map<String, String>> getBulkApprovedCount() {
		return null;
	}


	@Override
    public String getTodayRemainingFiles(String district, String subDistrict) {
        String query="Select count(*)  from " + district + " where subDistrict='" + subDistrict +"'  and  status='P' and page='NL'";
        Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();

        return singleResult.toString();
    }


	@Override
	public String getYesterdayApprovedFiles(String district, String subDistrict) {
		// In string format
		LocalDate today = LocalDate.now();
		String yesterdayDate = (today.minusDays(1)).format(DateTimeFormatter.ISO_DATE);
		String yesterday=yesterdayDate.split("-")[2]+"-"+yesterdayDate.split("-")[1]+"-"+yesterdayDate.split("-")[0];
		
		
		String query="Select count(*) from " + district + " where subDistrict='" + subDistrict +"' and status='A' and verifiedDate='"+yesterday+"' and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%' or verifiedBy like'%LotsApproved%')";

		Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();

		return singleResult.toString();
	}


	@Override
	public String getYesterdayRejectedFiles(String district, String subDistrict) {
		// In string format

		LocalDate today = LocalDate.now();
		String yesterdayDate = (today.minusDays(1)).format(DateTimeFormatter.ISO_DATE);
		String yesterday = yesterdayDate.split("-")[2] + "-" + yesterdayDate.split("-")[1] + "-"
				+ yesterdayDate.split("-")[0];

		String query = "Select count(*) from rejectfiles where subDistrict='" + subDistrict + "' and verifiedDate='"
				+ yesterday + "' and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')";
		Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();

		return singleResult.toString();
	}


	@Override
	public ArrayList<Map<String, String>> getDeedByDistrictAndSubDistrict(String district, String subDistrict) {

		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select volumeNo,fileId,documentNo from " + district + " where  subDistrict='" + subDistrict+ "' LIMIT 1000";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());
		
		try {
			for (Object data : records) {
				Object[] row = (Object[]) data;
				Map<String, String> map = new HashMap<>();
				map.put("VolumeNo", row[0].toString());
				map.put("FileId", row[1].toString());
				map.put("DocumentNo", row[2].toString());
				map.put("District", district);
				map.put("SubDistrict", subDistrict);
				files.add(map);
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		return files;
	}

	@Override
	public ArrayList<Map<String, String>> getDeedByDistrictAndSubDistrictWithOutLimit(String district,
			String subDistrict) {
		
		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select volumeNo,fileId,documentNo from " + district + " where  subDistrict='" + subDistrict+ "'";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());

		try {
			for (Object data : records) {
				Object[] row = (Object[]) data;
				Map<String, String> map = new HashMap<>();

				map.put("VolumeNo", row[0].toString());
				map.put("FileId", row[1].toString());
				map.put("DocumentNo", row[2].toString());
				map.put("District", district);
				map.put("SubDistrict", subDistrict);
				files.add(map);
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		return files;
	}



	@Override
	public ArrayList<Map<String, String>> getDateOfRegistrationByDistrictAndSubDistrict(String district,
			String subDistrict) {
		
		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select fileId,dateOfRegistration from " + district + " where  subDistrict='" + subDistrict+ "' limit 1000";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());
      try {
		for (Object data : records) {
			Object[] row = (Object[]) data;
			Map<String, String> map = new HashMap<>();

			
			map.put("FileId", row[0].toString());
			map.put("dateOfRegistration", row[1].toString());
			map.put("District", district);
			map.put("SubDistrict", subDistrict);
			files.add(map);
		}
      }
      catch(Exception e) {
    	  System.out.println(e);
      }
		return files;
	}

	@Override
	public ArrayList<Map<String, String>> getDateOfRegistrationByDistrictAndSubDistrictNoLimit(String district,
			String subDistrict) {
		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select fileId,dateOfRegistration from " + district + " where  subDistrict='" + subDistrict+ "'";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());

		try {
			for (Object data : records) {
				Object[] row = (Object[]) data;
				Map<String, String> map = new HashMap<>();

				map.put("FileId", row[0].toString());
				map.put("dateOfRegistration", row[1].toString());
				map.put("District", district);
				map.put("SubDistrict", subDistrict);
				files.add(map);
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		return files;
	}

	@Override
	public ArrayList<Map<String, String>> getVerifiedByDistrictAndSubDistrict(String district, String subDistrict) {
		
		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select fileId,status,verifiedBy,verifiedDate,uploadDate from " + district + " where  subDistrict='" + subDistrict+ "' and verifiedBy!='-'";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());

		
		try {
			for (Object data : records) {
				Object[] row = (Object[]) data;
				Map<String, String> map = new HashMap<>();

				map.put("FileId", row[0].toString());
				map.put("status", row[1].toString());
				map.put("verifiedBy", row[2].toString());
				map.put("verifiedDate", row[3].toString());
				map.put("uploadDate", row[4].toString());
				map.put("District", district);
				map.put("SubDistrict", subDistrict);
				files.add(map);
			}
		} catch (Exception e) {
			System.out.println(e);
		}
		return files;
	}

	@Override
	public ArrayList<Map<String, String>> getUploadedDataDistrictAndSubDistrict(String district, String subDistrict) {
		
		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select fileId,status,uploadedBy,uploadDate from " + district + " where  subDistrict='" + subDistrict+ "' Limit 1000";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());

		try {

			for (Object data : records) {
				Object[] row = (Object[]) data;
				Map<String, String> map = new HashMap<>();
				map.put("FileId", row[0].toString());
				map.put("status", row[1].toString());
				map.put("uploadBy", row[2].toString());
				map.put("uploadDate", row[3].toString());
				map.put("District", district);
				map.put("SubDistrict", subDistrict);
				files.add(map);
			}

		} catch (Exception e) {
          System.out.println(e);
		}
		return files;
	}

	@Override
	public ArrayList<Map<String, String>> getUploadedDataByDistrictAndSubDistrictNoLimit(String district,
			String subDistrict) {
		
		ArrayList<Map<String, String>> files = new ArrayList<>();

		List<Object> records = new ArrayList<Object>();
		String query = "select fileId,status,uploadedBy,uploadDate from " + district + " where  subDistrict='" + subDistrict+ "'";
				
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add(it.next());

		try {

			for (Object data : records) {
				Object[] row = (Object[]) data;
				Map<String, String> map = new HashMap<>();
				map.put("FileId", row[0].toString());
				map.put("status", row[1].toString());
				map.put("uploadBy", row[2].toString());
				map.put("uploadDate", row[3].toString());
				map.put("District", district);
				map.put("SubDistrict", subDistrict);
				files.add(map);
			}

		} catch (Exception e) {
          System.out.println(e);
		}
		return files;
	}
	@Override
	public List<String> getTotalVolumesByYear(String district, String subDistrict, String year) {
		

		String query = "select distinct(volumeNo)  from " + district + " where subDistrict='" + subDistrict
				+ "' and dateOfRegistration like'%" + year + "%'";
		List<String> records = new ArrayList<String>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createSQLQuery(query).list().iterator(); it.hasNext();)
			records.add((String) it.next());
		
		return records;
	}

	@Override
	public void deleteDataFormMainLotsTable(VolumeSequenceData data) {
		String query="Delete from "+ data.getDistrict().trim()+"LotsFile where (District='"+data.getDistrict()+"' and SubDistrict='"+data.getSubDistrict()+"') and (FromYear='"+data.getFromYear()+"' and ToYear='"+data.getToYear()+"')";
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery(query);
		createSQLQuery.executeUpdate();
	}


	@Override
	public void deleteMissingVolumeData(VolumeSequenceData data) {
		String query="Delete from missingvolume where District='"+data.getDistrict()+"' and subDistrict='"+data.getSubDistrict()+"' and VolumeNo between "+data.getFromVolume()+"  and "+data.getToVolume()+"";
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery(query);
		createSQLQuery.executeUpdate();
		
	}


	@Override
	public void deleteMissingDocumentData(VolumeSequenceData data) {
		String query="Delete from missingdocumentno where District='"+data.getDistrict()+"' and subDistrict='"+data.getSubDistrict()+"' and DocumentNo between "+data.getFromDoc()+"  and "+data.getToDoc()+"";
		SQLQuery createSQLQuery = sessionFactory.getCurrentSession().createSQLQuery(query);
		createSQLQuery.executeUpdate();
	}


	@Override
	public String getApprovedFilesBetweenDates(String district, String subDistrict, String toDate, String fromDate) {
		String query="Select count(*) from " + district + " where  status='A'  and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" +  fromDate+ "' AND '"+ toDate + "') and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%' or verifiedBy like'%LotsApproved%')";
		Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();
		return singleResult.toString();
	}


	@Override
	public String getRejectedFilesBetweenDates(String district, String subDistrict, String toDate, String fromDate) {
		String query="Select count(*) from " + district + " where subDistrict='" + subDistrict +"' and status='R'  and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" +  fromDate + "' AND '"+ toDate + "') and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%' or verifiedBy like'%LotsApproved%')";
		Object singleResult = sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult();
		return singleResult.toString();
	}


	@Override
	public List<Map<String, String>> getFileCountsBetweenDates(ArrayList<String> allDistricts, String toDate,
			String fromDate) {

		ArrayList<Map<String, String>> files = new ArrayList<>();

		for (String district : allDistricts) {
			String approveCountQuery = "select SubDistrict,sum(if(status='A',1,0)) from " + district
					+ " where (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + fromDate + "' AND '" + toDate
					+ "') and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%' or verifiedBy like'%LotsApproved%') group by SubDistrict";


			session = sessionFactory.getCurrentSession();
			List<Object[]> approveRecords = session.createSQLQuery(approveCountQuery).list();

			try {
				ArrayList<String> subDistricts = commonService.getAllSubDistrictByDistrict(district);
				for (String subDistrict : subDistricts) {
					Map<String, String> map = new HashMap<>();
					map.put("district", district);
					map.put("subDistrict", subDistrict);
					map.put("rejectCount", "0");
					map.put("approveCount", "0");
					
					for (Object[] data : approveRecords) {

						if (data[0].equals(subDistrict)) {
							map.put("approveCount", data[1].toString());
							break;
						}
					}
					files.add(map);
				}
				

			} catch (Exception e) {
				System.out.println(e);
			}
			
			
			
		}
		
		//putting reject count 
		String RejectCountQuery = "Select district,subdistrict,count(*) from rejectfiles where (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
				+ fromDate + "' AND '" + toDate
				+ "')  and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')"
				+ " group by district,subdistrict";
		
		
		List<Object[]> rejectRecords = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).list();
		
		for (int i = 0; i < files.size(); i++) {
			for (Object[] reject : rejectRecords) {
				String District = reject[0].toString();
				String SubDistrict = reject[1].toString();

				if (District.equals(files.get(i).get("district"))
						&& SubDistrict.equals(files.get(i).get("subDistrict"))) {
					files.get(i).put("rejectCount", reject[2].toString());
					break;
				}

			}

		}
		
		return files;

	}

}

package com.ak.daos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ak.modals.MissingDocumentNo;
import com.ak.modals.Register;
import com.ak.modals.VolumeSequenceData;

@Repository("MissingPdfDao")
@SuppressWarnings("rawtypes")
@Transactional
public class MissingPdfDaoImpl  implements MissingPdfDao{
	
	
	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Override
	public ArrayList<String> findDocumentNoFromDistrictandsubDistrict(String district, String subDistrict,String year) {
		ArrayList<String> volumeList=new ArrayList<String>();
		String q=null;
		 q="Select distinct(VolumeNo) from " + district + " where subDistrict='"+subDistrict+"' and DateOfRegistration like '%"+year+"' ORDER BY VolumeNo DESC;";
		 //q="From Register reg where reg.district='"+district+"' and  reg.subDistrict='"+subDistrict+"'"; 
				
		
		 List list = sessionFactory.getCurrentSession()
					.createSQLQuery(q).list();
			for (Iterator it = list.iterator(); it.hasNext();)
				volumeList.add((String) it.next());
			return volumeList;
			
	}


	
	
	@Override
	public ArrayList<Map<String, String>> getMissingDocumentFromVolumeNoDistrictSubDistrictwise(
			ArrayList<String> volumes,String district) {
		ArrayList<Map<String,String>> data=new ArrayList<Map<String,String>>();
		
		for (int i = 0; i < volumes.size(); i++) {
			
			String noOfDocument = getNoOfDocument(volumes.get(i),district);
			if(noOfDocument.contains("documentNotContains"))
				continue;
		    String q = "Select count(*) from "+district+" where VolumeNo='" + volumes.get(i) + "'";
		    List list = sessionFactory.getCurrentSession().createQuery(q).list();
		   
		    
		    long l=(Long)list.get(0);
		    String data1 = String.valueOf(l);
		   
			if (!noOfDocument.equals(data1)) {

				for (int i1 = 0;i1<volumes.size();) {
					
                      String documentnoRegister = getDocumentnoRegister(district,volumes.get(i));                                 	  
                      String missingdata = getMissingDataUsingdocumentNo(documentnoRegister,district,volumes.get(i));
					//String missingdata = getMissingDocumentFromVolumeNo1(register.get(i));
					if (missingdata != null) {
						Map<String, String> mapData = new HashMap<String, String>();
						/*mapData.put("sno", String.valueOf(register.get(i1).getSno()));
						mapData.put("district", register.get(i1).getDistrict());
						mapData.put("subDistrict", register.get(i1).getSubDistrict());
						mapData.put("volumeNumber", register.get(i1).getVolumeNumber());
						mapData.put("NoOfDocuments", register.get(0).getNoOfDocuments());
						mapData.put("vendorName", register.get(0).getVendorName());*/
						mapData.put("missingData", missingdata);
						data.add(mapData);
						break;
					}
					else
						break;

				}

			}

		}

    return data;

	}

	@Override
	public ArrayList<Register> findDocumentNoFromDistricSubDistrictVolumeNo(String district, String substring,
			String volumeNumber) {
		
		ArrayList<Register> records=new ArrayList<Register>();
		String q=null;
		
					q="From Register reg where reg.district='"+district+"' and  reg.subDistrict='"+substring+"' and reg.volumeNumber='"+volumeNumber+"'"; 
				
		
		List list=sessionFactory.getCurrentSession().createQuery(q).list();
		for(Iterator it=list.iterator();it.hasNext();)
			records.add((Register)it.next());
		return records;
	}



	@Override
	public String getMissingDocumentFromVolumeNo(ArrayList<Register> register) {
		
	String DocNum=	register.get(0).getDocumentNumber();
	
	String StartIndex=DocNum.substring(0, DocNum.lastIndexOf("-"));
	String LastIndex=DocNum.substring(DocNum.lastIndexOf("-")+1, DocNum.length());
		String missingFile=null;
				for( int i=Integer.parseInt(StartIndex); i<=Integer.parseInt(LastIndex) ;i++) {
					
					/*
					 * boolean missing=getMissingDocument(register,i); if(missing==false) {
					 * if(missingFile==null) missingFile=Integer.toString(i); else
					 * missingFile=missingFile+","+Integer.toString(i); }
					 */
					
					
					
				}
					
					
			return missingFile;
		
		
	}
	
	
	
	private boolean getMissingDocument(int i,String district,String volume ) {
		
		if (!sessionFactory.getCurrentSession()
				.createSQLQuery("select sno from "+district+" where VolumeNo='"+volume+"' and DocumentNo='"+i+"'" ).list().isEmpty())
				return true;
				return false;
						
		
		
	
	}


	public String getNoOfDocument(String volume, String district) {

		// String q="From Register reg where reg.district='"+district+"' and
		// reg.volumeNumber='"+volume+"'";
		ArrayList<String> records = new ArrayList<String>();
		String q = "Select distinct(noOfDocuments) FROM Register where volumenumber='" + volume + "' and district='"
				+ district + "'";

		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((String) it.next());
		if (records.isEmpty())
			return "documentNotContains";
		else
		return records.get(0);
		
		
	}
	
	
	public String getDocumentnoRegister(String district, String volume)
	{
		//String q="From Register reg where reg.district='"+district+"' and  reg.volumeNumber='"+volume+"'";
				ArrayList<String> records=new ArrayList<String>();
				String q="select distinct(documentNumber) FROM Register where volumeNumber='"+volume+"' and district='"+district+"'";
				
				List list=sessionFactory.getCurrentSession().createQuery(q).list();
				for(Iterator it=list.iterator();it.hasNext();)
					records.add((String)it.next());
				return records.get(0);
	}
	
	public String getMissingDataUsingdocumentNo(String DocNum,String district,String volume)
	{
		//DocNum="2159; 1-8";
		String missingFile=null;
		String StartIndex=null;
		String LastIndex=null;
		
		if(DocNum.contains("("))
		{
		String replace1 = DocNum.replace("(","");
		DocNum = replace1.replace(")","");

		}
		
        	if(DocNum.contains(";"))
			{
        		
				String[] split = DocNum.split(";");
				for(int i=0;i<split.length;i++)
				{
					if (!split[i].contains("-")) {
						DocNum = split[i].trim();
						int i2 = Integer.parseInt(DocNum);
						boolean missing = getMissingDocument(i2, district, volume);
						if (missing == false) {
							if (missingFile == null)
								missingFile = Integer.toString(i2);
							else
								missingFile = missingFile + "," + Integer.toString(i2);
						}
					}
					else
					{
					StartIndex=split[i].substring(0, split[i].lastIndexOf("-"));
					StartIndex=StartIndex.trim();
				    LastIndex=split[i].substring(split[i].lastIndexOf("-")+1, split[i].length());
				    LastIndex=LastIndex.trim();
					for( int i1=Integer.parseInt(StartIndex); i1<=Integer.parseInt(LastIndex) ;i1++) {
						
				boolean missing=getMissingDocument(i1,district,volume);
						if(missing==false) {
							if(missingFile==null)
							missingFile=Integer.toString(i1);
							else
								missingFile=missingFile+","+Integer.toString(i1);
						}
						
						
						
					}
					}
				}
			}
        	else
        	{
				if (!DocNum.contains("-")&&!(DocNum.contains("to")||DocNum.contains("TO"))) {
														
					DocNum = DocNum.trim();
					int i = Integer.parseInt(DocNum);
					boolean missing = getMissingDocument(i, district, volume);
					if (missing == false) {
						if (missingFile == null)
							missingFile = Integer.toString(i);
						else
							missingFile = missingFile + "," + Integer.toString(i);
					}
				}

				else if (!DocNum.equals("NA"))
				{
					if (DocNum.contains("to") || DocNum.contains("TO")) {
						DocNum = DocNum.replaceAll("to", "-");
						DocNum = DocNum.replaceAll("TO", "-");
						DocNum.trim();
					}
				StartIndex = DocNum.substring(0, DocNum.lastIndexOf("-"));
				StartIndex = StartIndex.trim();
				LastIndex = DocNum.substring(DocNum.lastIndexOf("-") + 1, DocNum.length());
				LastIndex = LastIndex.trim();

				for (int i = Integer.parseInt(StartIndex); i <= Integer.parseInt(LastIndex); i++) {

					boolean missing = getMissingDocument(i, district, volume);
					if (missing == false) {
						if (missingFile == null)
							missingFile = Integer.toString(i);
						else
							missingFile = missingFile + "," + Integer.toString(i);
					}

				}
				
				}
				
        	}
            missingFile=missingFile+"@"+volume;
				return missingFile;
	}


	@Override
	public ArrayList<Register> returnFileDataBySnoForPdfMissing(String[] snos) {
		ArrayList<Register> records = new ArrayList<Register>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From Register register where register.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((Register) it.next());
		}
		return records;
		
	}




	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<MissingDocumentNo> getMissingPdfByDistrictAndSubDistrictAndYear(String district, String subdistrict,
			String year) {

			String q="select u FROM MissingDocumentNo u where u.dateOfRegistration='"+year+"' and u.district='"+district+"' and u.subDistrict='"+subdistrict+"'";
			ArrayList<MissingDocumentNo> list = (ArrayList<MissingDocumentNo>) sessionFactory.getCurrentSession()
					.createQuery(q).list();
					return list;
	}




	@Override
	public VolumeSequenceData getVolumeListByDistrictAndSubDistrictAndYear(String district, String subDistrict,
			String fromYear, String toYear) {
		
		String q="Select * FROM volumesequencedata  v where v.fromYear='"+fromYear+"' and v.toYear='"+toYear+"' and v.district='"+district+"' and v.subdistrict='"+subDistrict+"'";
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery(q).list().iterator(); it.hasNext();)
			return (VolumeSequenceData) it.next();
		return null;
	}

	@Override
	public Integer deleteDocDao(Integer sno) {
	String query="Delete from missingdocumentno Where sno ='"+sno+"'";
	try {
	sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();
	}
	catch(HibernateException hibernateException){
		hibernateException.getStackTrace();
	}
	return sno;
	}
}

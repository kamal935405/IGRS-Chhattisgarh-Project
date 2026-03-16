package com.ak.daos;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/* 
KAMAL
Date:-12/01/2022
*/


@Repository("MoreTrackingDao")
@SuppressWarnings("rawtypes")
@Transactional
public class MoreTrackingDaoImpl implements MoreTrackingDao
{

	@Autowired
	private SessionFactory sessionFactory;

	
	/*
	 * KAMAL
	 * Date:-12-01-2022
	 * Api note:- this method is used to get all data of status="A",
	 *             according to district and subDistrict
	 */
	
	@Override
	public ArrayList<Map<String, String>> getApprovedDistrictsInformation(String status, String district,
			String subDistrict) {
		
		
		ArrayList<Map<String, String>> data = new ArrayList<>();
		
		String q = "Select distinct(VerifiedDate) from " + district + " Where subdistrict='"+subDistrict+"' and status='"+status+"'";		
		
		//getting all Verified Date By using District and subDistrict
		ArrayList<String> VerifiedDate = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			VerifiedDate.add((String) it.next());
		VerifiedDate.remove("-");
		
		BigInteger totalData = null;
		
		for(int i=0;i<VerifiedDate.size();i++)
		{
			ArrayList<String> verifiedBy = getVerifiedBy(status,district,subDistrict,VerifiedDate.get(i));
			for(int j=0;j<verifiedBy.size();j++)
			{
				if(verifiedBy.get(j)!=null)
				{
				totalData= getCountOfApproveFile(district,subDistrict,verifiedBy.get(j),VerifiedDate.get(i),status);
				
				Map<String, String> map = new HashMap<String, String>();
				map.put("approvedDistrictName", district);
				map.put("approvedSubDistrictName", subDistrict);
				map.put("approvedData",VerifiedDate.get(i));
				map.put("approvedBy", verifiedBy.get(j));
				map.put("approvedFiles", totalData.toString());
				data.add(map);
				
				}
				/* System.out.println(verifiedBy.get(j)); */
				
			}
			//System.out.println("************************************");			
		}		
		//System.out.println(VerifiedDate.size());						
		return data;
	}
	
	
	
	
	public ArrayList<String> getVerifiedBy(String status,String district,String subDistrict,String verifiedDate)
	{
		
		String q = "Select distinct(VerifiedBy) from " + district + " Where subdistrict='"+subDistrict+"' and status='"+status+"' and VerifiedDate='"+verifiedDate+"'";	
		
		ArrayList<String> VerifiedBy = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			VerifiedBy.add((String) it.next());
		
		
		return VerifiedBy;
	}

	
	
	private BigInteger getCountOfApproveFile(String district, String subDistrict,
			String VerifiedBy, String VerifiedDate, String status) {

		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + VerifiedDate
				+ "' and status='"+ status +"' and VerifiedBy='" + VerifiedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

	
	
/**************************************************************************************************************************************************************************/
	/*
	 * KAMAL
	 * Date:-12-01-2022
	 * Api note:- this method is used to get all data of status="P",
	 *             according to district and subDistrict
	 */

	@Override
	public ArrayList<Map<String, String>> getPandingDistrictsInformation(String status, String district,
			String subDistrict) {
        ArrayList<Map<String, String>> data = new ArrayList<>();
		
        String q = "Select distinct(VerifiedDate) from " + district + " Where subdistrict='"+subDistrict+"' and (status='"+status+"' or status='A')";		
		
		//getting all Upload Date By using District and subDistrict and status 
		ArrayList<String> verifiedDate = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			verifiedDate.add((String) it.next());
		verifiedDate.remove("-");
		
		BigInteger totalData = null;
		
		for(int i=0;i<verifiedDate.size();i++)
		{
			/* System.out.println(uploadDate.get(i)); */
			ArrayList<String> verifiedBy = getuploadBy(status,district,subDistrict,verifiedDate.get(i));
			/* System.out.println("************************************"); */
			for(int j=0;j<verifiedBy.size();j++)
			{
				if(verifiedBy.get(j)!=null)
				{
				totalData= getCountOfPandingFile(district,subDistrict,verifiedBy.get(j),verifiedDate.get(i),status);
				
				Map<String, String> map = new HashMap<String, String>();
				map.put("pendingDistrictName", district);
				map.put("pendingSubDistrictName", subDistrict);
				map.put("pendingUploadData",verifiedDate.get(i));
				map.put("pendingUploadedBy",verifiedBy.get(j) );
				map.put("pandingFiles", totalData.toString());
				data.add(map);
				
				}
				/* System.out.println(uploadBy.get(j)); */
				
			}
			/* System.out.println("************************************"); */
			
		}
		
		//System.out.println(VerifiedDate.size());
			
		return data;
				
	}
	
	
	
	public ArrayList<String> getuploadBy(String status,String district,String subDistrict,String verifiedDate)
	{
		
			
		String q = "Select distinct(VerifiedBy) from " + district + " Where subdistrict='"+subDistrict+"' and (status='"+status+"' or status='A')and VerifiedDate='"+verifiedDate+"' ";				
		ArrayList<String> uploadBy = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			uploadBy.add((String) it.next());
		uploadBy.remove("null");
		
		
		
		return uploadBy;
	}
	
	
	private BigInteger getCountOfPandingFile(String district, String subDistrict,
			String verifiedBy, String verifiedDate, String status) {

		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + verifiedDate
				+ "' and (status='"+ status +"' or status='A') and VerifiedBy='" + verifiedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

/****************************************************************************************/


	/*
	 * KAMAL
	 * Date:-12-01-2022
	 * Api note:- this method is used to get all data of status="R" and status="NR",
	 *             according to district and subDistrict
	 */
	@Override
	public ArrayList<Map<String, String>> getRejectedDistrictsInformation(String status, String district,
			String subDistrict) {
		
		
		ArrayList<Map<String, String>> data = new ArrayList<>();
		
		String q = "Select distinct(VerifiedDate) from " + district + " Where subdistrict='"+subDistrict+"' and status LIKE '%"+status+"%' ";		
		
		//getting all Verified Date By using District and subDistrict
		ArrayList<String> VerifiedDate = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			VerifiedDate.add((String) it.next());
		VerifiedDate.remove("-");
		
		BigInteger totalData = null;
		
		for(int i=0;i<VerifiedDate.size();i++)
		{
			//System.out.println(VerifiedDate.get(i));
			ArrayList<String> verifiedBy = getRejectedBy(status,district,subDistrict,VerifiedDate.get(i));
			//System.out.println("************************************");
			for(int j=0;j<verifiedBy.size();j++)
			{
				if(verifiedBy.get(j)!=null)
				{
				totalData= getCountOfRejectedFile(district,subDistrict,verifiedBy.get(j),VerifiedDate.get(i),status);
				
				Map<String, String> map = new HashMap<String, String>();
				map.put("rejectedDistrictName", district);
				map.put("rejectedSubDistrictName",subDistrict );
				map.put("rejectedData",VerifiedDate.get(i) );
				map.put("rejectedBy",verifiedBy.get(j) );
				map.put("rejectedFiles", totalData.toString());
				data.add(map);
				
				}
				/* System.out.println(verifiedBy.get(j)); */
				
			}
			//System.out.println("************************************");
			
		}
		
		//System.out.println(VerifiedDate.size());
		
		
		
		return data;
	}
	
	public ArrayList<String> getRejectedBy(String status,String district,String subDistrict,String verifiedDate)
	{
		
		String q = "Select distinct(VerifiedBy) from " + district + " Where subdistrict='"+subDistrict+"' and status LIKE '%"+status+"%' and VerifiedDate='"+verifiedDate+"'";	
		
		ArrayList<String> VerifiedBy = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			VerifiedBy.add((String) it.next());
		
		
		return VerifiedBy;
	}
	
	
	private BigInteger getCountOfRejectedFile(String district, String subDistrict,
			String VerifiedBy, String VerifiedDate, String status) {

		String q = null;

		q = "select count(*) from " + district + " where VerifiedDate='" + VerifiedDate
				+ "' and status LIKE '%"+ status +"%' and VerifiedBy='" + VerifiedBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

/****************************************************************************************/


	/*
	 * KAMAL
	 * Date:-12-01-2022
	 * Api note:- this method is used to get all data of status="NP",
	 *             according to district and subDistrict
	 */

	@Override
	public ArrayList<Map<String, String>> getPandingByNeelUploadUser(String status, String district,
			String subDistrict) {
		  ArrayList<Map<String, String>> data = new ArrayList<>();
			
			String q = "Select distinct(UploadDate) from " + district + " Where subdistrict='"+subDistrict+"' and status='"+status+"'";		
			
			//getting all Upload Date By using District and subDistrict and status 
			ArrayList<String> uploadDate = new ArrayList<String>();
			List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
			for (Iterator it = list.iterator(); it.hasNext();)
				uploadDate.add((String) it.next());
			uploadDate.remove("-");
			
			BigInteger totalData = null;
			
			for(int i=0;i<uploadDate.size();i++)
			{
				/* System.out.println(uploadDate.get(i)); */
				ArrayList<String> uploadBy = getuploadForNeel(status,district,subDistrict,uploadDate.get(i));
				/* System.out.println("************************************"); */
				for(int j=0;j<uploadBy.size();j++)
				{
					if(uploadBy.get(j)!=null)
					{	
					totalData= getCountOfPandingFileForNeel(district,subDistrict,uploadBy.get(j),uploadDate.get(i),status);
					
					Map<String, String> map = new HashMap<String, String>();
					map.put("pendingDistrictName", district);
					map.put("pendingSubDistrictName", subDistrict);
					map.put("pendingUploadData",uploadDate.get(i));
					map.put("pendingUploadedBy",uploadBy.get(j) );
					map.put("pandingFiles", totalData.toString());
					data.add(map);
					}
					/* System.out.println(uploadBy.get(j)); */
					
				}
				/* System.out.println("************************************"); */
				
			}
			
			//System.out.println(VerifiedDate.size());
				
			return data;
					
	}


	
	public ArrayList<String> getuploadForNeel(String status,String district,String subDistrict,String uploadDate)
	{
		
		String q = "Select distinct(UploadedBy) from " + district + " Where subdistrict='"+subDistrict+"' and status='"+status+"' and UploadDate='"+uploadDate+"'";	
		
		ArrayList<String> uploadBy = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			uploadBy.add((String) it.next());
		
		
		return uploadBy;
	}
	
	
	private BigInteger getCountOfPandingFileForNeel(String district, String subDistrict,
			String uploadBy, String uploadDate, String status) {

		String q = null;

		q = "select count(*) from " + district + " where UploadDate='" + uploadDate
				+ "' and status='"+ status +"' and UploadedBy='" + uploadBy + "' AND subdistrict='" + subDistrict + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return null;
	}

}

package com.ak.daos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.modals.CommonModal;
import com.ak.modals.CommonModelLotsFile;
import com.ak.modals.MissingDocumentNo;
import com.ak.modals.MissingVolume;
import com.ak.modals.VolumeSequenceData;
import com.itextpdf.text.log.SysoCounter;

@Repository("VolumeSequecnceDao")
@SuppressWarnings({ "rawtypes", "unchecked" })

public class VolumeSequenceDaoImpl implements VolumeSequecnceDao {
	
	@Autowired
	private SessionFactory sessionFactory;
	private Session session;


	@Override
	public void insertOrUpdateVolumeRecord(VolumeSequenceData balod) {
		sessionFactory.getCurrentSession().saveOrUpdate(balod);
	}


	@Override
	public List<String> getVolumeList(String startVolumeNo, String endVolumeNo, String district, String subDistrict,boolean con) {
		String query;
		int n=(Integer.parseInt(startVolumeNo)-1);
		// For Volume contains A,B,C
		if(con==true)
		   query = "select  distinct(volumeNo) from "+district+" log where log.subDistrict='" + subDistrict + "' and log.volumeNo BETWEEN '"
				+ n + "%' AND '" + endVolumeNo + "%'";
		else
			 query = "select  distinct(volumeNo) from "+district+" log where log.subDistrict='" + subDistrict + "' and log.volumeNo BETWEEN "
						+ startVolumeNo + " AND " + endVolumeNo + "";
		return sessionFactory.getCurrentSession().createSQLQuery(query).list();
	}


	@Override
	public void saveMissingVolume(List<String> missingVolumeList, String district, String subDistrict) {
         	for(String volume:missingVolumeList) {
         		MissingVolume missingVolume=new MissingVolume();
         		missingVolume.setDistrict(district);
         		missingVolume.setSubDistrict(subDistrict);
         		missingVolume.setVolumeNo(volume);
         		sessionFactory.getCurrentSession().saveOrUpdate(missingVolume);
         	}
	}


	@Override
	public List<String> getDocumentList(String startVolumeNo, String endVolumeNo, String district, String subDistrict) {
		String query = "select  distinct(documentNo) from "+district+" log where log.subDistrict='" + subDistrict + "' and log.volumeNo BETWEEN "
				+ startVolumeNo + " AND " + endVolumeNo + "";

		return sessionFactory.getCurrentSession().createSQLQuery(query).list();
	}


	@Override
	public List<String> getDocumentListByVolume(String volume, String district, String subDistrict,boolean con) {
		String query=null;
		if(con==true)
			 query = "select distinct(documentNo) from "+district+" log where log.subDistrict='" + subDistrict + "' and log.volumeNo like '" + volume + "%' ORDER BY documentNo ASC";
			else
		 query = "select distinct(documentNo) from "+district+" log where log.subDistrict='" + subDistrict + "' and log.volumeNo = '" + volume + "' ORDER BY documentNo ASC";

		return sessionFactory.getCurrentSession().createSQLQuery(query).list();
	}


	@Override
	public void saveMissingDocumentNo(MissingDocumentNo missingDocumentNo) {
		sessionFactory.getCurrentSession().saveOrUpdate(missingDocumentNo);
	}


	@Override
	public <S extends CommonModelLotsFile> void addInLots(String lotsFileId, String district, String subDistrict, String fileId, String fromYear,
			String toYear,boolean con) {
		List<CommonModal> recordss = new ArrayList<CommonModal>();
		session = sessionFactory.getCurrentSession();
		String query = null;
		if(con==true) {
			 query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.fileId  like '"+fileId+"%'";
		}
		else
			 query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.fileId='"+fileId+"'";
			
			for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();) {
				recordss.add((CommonModal) it.next());
				}
			
			
			for(int i = 0;i<recordss.size();i++) {
				
				S entity = null;
				try {
					if(con==true) {
						entity = (S) Class.forName("com.ak.modals." + district+"MainLotsFile").newInstance();
					}
					else
					  entity = (S) Class.forName("com.ak.modals." + district+"LotsFile").newInstance();
				} catch (InstantiationException e) {
					e.printStackTrace();
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				} catch (ClassNotFoundException e) {
					e.printStackTrace();
				}
				
				entity.setDistrict(district);
				entity.setSubDistrict(subDistrict);
				entity.setLotsFileId(lotsFileId);
				if(con ==true) {
					 entity.setFileId(recordss.get(i).getFileId());
					 entity.setFromYear(fromYear);
					 entity.setToYear(toYear);
					 if(!recordss.get(i).getVerifiedBy().equals(null)) {
						 entity.setVerifiedBy(recordss.get(i).getVerifiedBy());
						 entity.setStatus(recordss.get(i).getStatus());
						 sessionFactory.getCurrentSession().saveOrUpdate(entity);
					 }
						else {
							sessionFactory.getCurrentSession().saveOrUpdate(entity);
						}
				}
				else {
					entity.setFileId(fileId);
					entity.setFromYear(fromYear);
					entity.setToYear(toYear);
						if(recordss.size()>0) {
							String verifiedBy=recordss.get(0).getVerifiedBy();
							String status=recordss.get(0).getStatus();
							entity.setVerifiedBy(verifiedBy);
							entity.setStatus(status);
							sessionFactory.getCurrentSession().saveOrUpdate(entity);
						}
						else {
							sessionFactory.getCurrentSession().saveOrUpdate(entity);
						}
					}
			
			}
		
	}


	@Override
	public String getVolumeSequenceYearHelp(String help, String district, String subDistricts, String uId) {

		session = sessionFactory.getCurrentSession();
		String helpBox = "", q = null;
		if (help.equals("getVolumeSequeceYear")) {
				q = "Select CONCAT(toyear,'-', fromyear) from volumesequencedata where subDistrict='" + subDistricts + "' and district='"+district+"'";
					for (Iterator it1 = session.createSQLQuery(q).list().iterator(); it1.hasNext();) {
						helpBox = helpBox + (String) it1.next() + "<@>";
				}
				return helpBox;
		}
		return helpBox;

	}

	@Override
	public String getTotalDeedInSubDistrict(String district, String subDistrict) {

		String query = "select sum(v.ToDoc) from VolumeSequenceData v where v.district='" + district
				+ "' and v.subDistrict='" + subDistrict + "'";

		String totalDeed = (String) sessionFactory.getCurrentSession().createQuery(query).uniqueResult();

		if (totalDeed == null)
			totalDeed = "Not Provided.";

		return totalDeed.substring(0, totalDeed.lastIndexOf("."));
	}

	@Override
	public List<String> getVolumeByYearAndSubDistrict(String year, String district, String subDistrict) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String toYear = year.split("(?<=\\G.{4})")[0];

		String query = "select v from VolumeSequenceData v where v.district='" + district + "' and v.subDistrict='"
				+ subDistrict + "' and v.ToYear='" + toYear + "'";

		List<VolumeSequenceData> list = sessionFactory.getCurrentSession().createQuery(query).list();

		if (list != null && !list.isEmpty()) {

			List<String> result = new ArrayList<>();
			for (VolumeSequenceData data : list) {
				try {
					String fromVolume = data.getFromVolume();
					String toVolume = data.getToVolume();
					
					result.add(fromVolume);
					result.add(toVolume);
					
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
			return result;
		} else
			return null;
	}

	@Override
	public String getTotalVolumeInSubDistrict(String district, String subDistrict) {

		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = "select max(convert(v.ToVolume,unsigned))-min(convert(v.FromVolume,unsigned)) from VolumeSequenceData v where v.district='"
				+ district + "' and v.subDistrict='" + subDistrict + "'";

		Double result = (Double) sessionFactory.getCurrentSession().createQuery(query).uniqueResult();

		if (result == null || result.isNaN())
			return "Not Provided.";

		if (result.toString().contains("."))
			return result.toString().substring(0, result.toString().indexOf("."));
		return result.toString();
	}
	
	@Override
	public boolean isVolumeExistsInVolumeSequence(String district, String subDistrict, String volumeNo) {
		 subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.indexOf("(")) : subDistrict;

	        String checkIfVolumeSequencePresentOrNot="SELECT * FROM volumesequencedata  where District='"+district+"' and SubDistrict='"+subDistrict+"'" ;
	        List list = sessionFactory.getCurrentSession().createSQLQuery(checkIfVolumeSequencePresentOrNot).list();
	        if(!list.isEmpty()) {
	        
	        try {
	            String query="SELECT count(*) FROM volumesequencedata  where District='"+district+"' and SubDistrict='"+subDistrict+"' and convert( '"+volumeNo+"', unsigned) between convert(FromVolume ,unsigned) and convert(ToVolume, unsigned);";
	            String firstResult = String
	                    .valueOf(sessionFactory.getCurrentSession().createSQLQuery(query).getSingleResult());

	            if (firstResult.equals("0") || firstResult.isEmpty())
	                return true;

	            else
	                return false;

	        } catch (Exception e) {
	        	System.out.println("Exception"+e);
	            return true;
	        }
	        }
	        return false;

	}


	@Override
	public List<Object[]> getTotalVolumeAndDeedInSubDistrict(String district, String subDistrict) {
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = "select max(convert(v.ToVolume,unsigned))-min(convert(v.FromVolume,unsigned)),sum(v.ToDoc) from VolumeSequenceData v where v.district='"
				+ district + "' and v.subDistrict='" + subDistrict + "'";

		List<Object[]> result =  (List<Object[]>) sessionFactory.getCurrentSession().createQuery(query).list();

		return result;
	}


	@Override
	public List<VolumeSequenceData> getDataByVolumeNoFromVolumeSequence(String volumeNo, String district,
			String subDistrict) {
		
		String query = "select d from VolumeSequenceData d where d.district='" + district.toUpperCase()
				+ "' and  d.subDistrict='" + subDistrict.toUpperCase() + "' and '" + volumeNo
				+ "'  between convert(FromVolume, unsigned) and convert(ToVolume, unsigned)";

		List<VolumeSequenceData> records = new ArrayList<VolumeSequenceData>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)
			records.add((VolumeSequenceData) it.next());
		return records;
		
	}
	

}

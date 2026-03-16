package com.ak.daos;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.transaction.Transactional;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.modals.MasterDataTable;

@Repository("CounterDao")
@SuppressWarnings({ "rawtypes", "unchecked" })
@Transactional
public class CounterDaoImpl implements CounterDao {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public void saveAllDataInMasterDataTable() {
		ArrayList<String> allDistrict = getAllDistrict();
		// allDistrict.add("Raipur");

		for (String district : allDistrict) {
			ArrayList<String> allSubDistrict = getAllSubDistrictByDistrict(district);
			for (String subDistrict : allSubDistrict) {

				String q = "from MasterDataTable m where m.subDistrict='" + subDistrict + "' and m.district='"
						+ district + "'";
				MasterDataTable masterDataTable = (MasterDataTable) sessionFactory.getCurrentSession().createQuery(q)
						.uniqueResult();
				masterDataTable = masterDataTable == null ? new MasterDataTable() : masterDataTable;

				masterDataTable.setDistrict(district);
				masterDataTable.setSubDistrict(subDistrict);

				// find data from main table
				List<Object[]> countAllStatus = getCountAllTypeStatusOfSubDistrict(subDistrict, district);
				Object[] ob = countAllStatus.get(0);

				String aCount = ob[0].toString().equals("0") ? "0" : ob[1].toString();
				String pCount = ob[0].toString().equals("0") ? "0" : ob[2].toString();
				String rCount = ob[0].toString().equals("0") ? "0" : ob[3].toString();
				String npCount = ob[0].toString().equals("0") ? "0" : ob[4].toString();
				String nrCount = ob[0].toString().equals("0") ? "0" : ob[5].toString();
				String pdfCount = ob[0].toString().equals("0") ? "0" : ob[6].toString();
				String totalPages = ob[0].toString().equals("0") ? "0" : ob[7].toString();

				masterDataTable.setaCount(new BigInteger(aCount));
				masterDataTable.setnPCount(new BigInteger(npCount));
				masterDataTable.setnRCount(new BigInteger(nrCount));
				masterDataTable.setpCount(new BigInteger(pCount));
				masterDataTable.setrCount(new BigInteger(rCount));
				masterDataTable.setPdfCount(new BigInteger(pdfCount));
				masterDataTable.setTotalPages(new BigDecimal(totalPages));

				sessionFactory.getCurrentSession().saveOrUpdate(masterDataTable);

			}

		}

	}

	private List<Object[]> getCountAllTypeStatusOfSubDistrict(String subDistrict, String district) {
		if (district.equals("Janjgir-Champa")) {
			district = "JanjgirChampa";
		}
		String q = "select count(*),sum(if(status='A',1,0)),sum(if(status='P',1,0)),sum(if(status='R',1,0)),sum(if(status='NP',1,0)),sum(if(status='NR',1,0)),sum(if(location!='-',1,0)), sum(totalpage) from "
				+ district + " where subDistrict='" + subDistrict + "'";
		List<Object[]> result = sessionFactory.getCurrentSession().createSQLQuery(q).list();

		return result;
	}

	public ArrayList<String> getAllDistrict() {
		ArrayList<String> subdistrict = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession().createSQLQuery("Select dName From district").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subdistrict.add((String) it.next());
		return subdistrict;
	}

	public ArrayList<String> getAllSubDistrictByDistrict(String district) {
		ArrayList<String> subdistrict = new ArrayList<String>();
		List list = sessionFactory.getCurrentSession()
				.createSQLQuery("Select SubDistrict From subregistrar where district='" + district + "'").list();
		for (Iterator it = list.iterator(); it.hasNext();)
			subdistrict.add((String) it.next());
		return subdistrict;
	}

	@Override
	public BigDecimal getAllFilesDistricts(String officeLevel, String userType, String uId) {

		if (officeLevel.equals("Headquarters / Head Office")) {
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(pdfCount) from masterdatatable").list().iterator(); it.hasNext();)
				return (BigDecimal) it.next();
		} else if (officeLevel.equals("District Registrar Office")) {
			List list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {
				q = "select sum(pdfCount) from masterdatatable where district='" + it.next() + "'";
			}
			for (Iterator it2 = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it2.hasNext();)
				return (BigDecimal) it2.next();
		} else if (officeLevel.equals("Deputy Registrar Office")) {

			/**
			 * @author Ankush
			 * @API-Note -> add district in query for SR User get, data from master table
			 * @Date 27-10-2023
			 */

			List<Object[]> list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select subregistrar,district From usersubregistrar where userId='" + uId + "'")
					.list();

			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {
				Object[] next = (Object[]) it.next();
				q = "select sum(pdfCount) from masterdatatable where subdistrict='" + next[0].toString()
						+ "' and district='" + next[1].toString() + "'";
			}
			for (Iterator it2 = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it2.hasNext();)
				return (BigDecimal) it2.next();
		}
		return new BigDecimal(0);

	}

	@Override
	public BigDecimal getAllStatusFiles(String officeLevel, String userType, String uId, String status) {
		String str = "NPCount";
		if (status.equals("A"))
			str = "ACount";
		if (status.equals("P"))
			str = "PCount";
		if (status.equals("NP"))
			str = "NPCount";
		if (status.equals("R"))
			str = "RCount";
		if (status.equals("NR"))
			str = "NRCount";

		if (officeLevel.equals("Headquarters / Head Office")) {
			for (Iterator it = sessionFactory.getCurrentSession()
					.createSQLQuery("select sum(" + str + ") from masterdatatable").list().iterator(); it.hasNext();)
				return (BigDecimal) it.next();
		} else if (officeLevel.equals("District Registrar Office")) {
			List list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select district From userdistrict where userId='" + uId + "'").list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {
				q = "select sum(" + str + ") from masterdatatable where district='" + it.next() + "'";
			}
			for (Iterator it2 = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it2.hasNext();)
				return (BigDecimal) it2.next();
		} else if (officeLevel.equals("Deputy Registrar Office")) {

			/**
			 * @author Ankush
			 * @API-Note -> add district in query for SR User, get data from master table
			 * @Date 27-10-2023
			 */
			List<Object[]> list = sessionFactory.getCurrentSession()
					.createSQLQuery("Select subregistrar,district From usersubregistrar where userId='" + uId + "'")
					.list();
			String q = null;
			for (Iterator it = list.iterator(); it.hasNext();) {
				Object[] next = (Object[]) it.next();
				q = "select sum(" + str + ") from masterdatatable where subdistrict='" + next[0].toString()
						+ "' and district='" + next[1].toString() + "'";
			}
			for (Iterator it2 = sessionFactory.getCurrentSession().createSQLQuery(q).list().iterator(); it2.hasNext();)
				return (BigDecimal) it2.next();

		}
		return new BigDecimal(0);
	}

}

package com.ak.daos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ak.modals.Balod;
import com.ak.modals.BalodaBazar;
import com.ak.modals.Bastar;
import com.ak.modals.Bemetara;
import com.ak.modals.Bilaspur;
import com.ak.modals.CommonModal;
import com.ak.modals.Dantewada;
import com.ak.modals.Dhamtari;
import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.modals.DocumentUploaded;
import com.ak.modals.Durg;
import com.ak.modals.Gariyaband;
import com.ak.modals.JanjgirChampa;
import com.ak.modals.Jashpur;
import com.ak.modals.Kanker;
import com.ak.modals.Kawardha;
import com.ak.modals.Korba;
import com.ak.modals.Koriya;
import com.ak.modals.Mahasamund;
import com.ak.modals.Mungeli;
import com.ak.modals.Raigarh;
import com.ak.modals.Raipur;
import com.ak.modals.Rajnandgaon;
import com.ak.modals.Register;
import com.ak.modals.Sarguja;
import com.ak.modals.VolumeSequenceData;

@Repository("DistrictDao")
@SuppressWarnings("rawtypes")
@Transactional
public class DistrictDaoImp implements DistrictDao {
	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Override
	public boolean isFileIdExists(String column, String fileId, String district, String subDistrict) {
		if (!sessionFactory
				.getCurrentSession().createSQLQuery("Select " + column + " from " + district + " where " + column + "='"
						+ fileId +  "' and subdistrict='" + subDistrict + "';")
				.list().isEmpty())
			return true;
		return false;
	}

	@Override
	public void insertOrUpdateBalodRecord(Balod balod) {
		sessionFactory.getCurrentSession().saveOrUpdate(balod);
	}

	@Override
	public ArrayList<Balod> retrieveRecords(ArrayList<String> params, String subDistrict, String status) {
		ArrayList<Balod> records = new ArrayList<Balod>();
		String q = null;

		q = "From Balod Balod where Balod.subDistrict='" + subDistrict + "' and Balod.status='" + status + "'";
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			records.add((Balod) it.next());
		}
		return records;
	}

	@Override
	public String getFileLocationByFileNo(String fileNo, String subdistrict, String district) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("Select location from " + district
				+ " where fileId='" + fileNo + "' and subdistrict='" + subdistrict + "'").list().iterator(); it
						.hasNext();) {
			return (String) it.next();
		}
		return null;
	}

	@Override
	public void updateFileLocation(DocumentReject documentReject, String path) {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("Update " + documentReject.getDistrict() + " set location='" + path + "' ,comments='"
						+ documentReject.getComments() + "' ,reasons='" + documentReject.getReasons()
						+ "' ,verifiedBy='" + documentReject.getUserId() + "' where fileId='"
						+ documentReject.getFileNum() + "' and subdistrict='" + documentReject.getType() + "'");
		query.executeUpdate();
	}

	@Override
	public void updateFileLocation(DocumentApproved documentApproved, String path) {
		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("Update " + documentApproved.getDistrict() + " set location='" + path
						+ "' ,verifiedBy='" + documentApproved.getUserId() + "' where fileId='"
						+ documentApproved.getFileNum() + "' and subdistrict='" + documentApproved.getType() + "'");
		query.executeUpdate();
	}
	/*
	 * ======================= All Distict Records=================================
	 */

	@Override
	public ArrayList<Balod> retrieveBalodRecords(ArrayList<String> params, String status) {
		ArrayList<Balod> records = new ArrayList<Balod>();
		String q = null;

		if (!params.isEmpty()) {
			for (String param : params) {
				if (q == null && (status.equals("R") && params.contains("R@status"))) {
					q = "From Balod Balod where ((Balod." + param.substring(param.indexOf("@") + 1) + "='" + "R"
							+ "'))";
				} else if (q == null)
					q = "From Balod Balod where ((Balod." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or Balod."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "' or Balod."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%'))";
				else {
					q = q + " and ((Balod." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or Balod."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "' or Balod."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%'))";
				}
			}
			if (status == null || status == "") {
				q = q + " and  status != 'A'";
			}
		} else
			q = "From Balod Balod where  status != 'A'";
		List list = sessionFactory.getCurrentSession().createQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();) {
			records.add((Balod) it.next());
		}
		return records;
	}

	@Override
	public String getLocation(String autoFileNo, String district, String type) {

		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery("Select location from " + district
				+ " where FileId='" + autoFileNo + "' and subdistrict='" + type + "'").list().iterator(); it
						.hasNext();) {
			return (String) it.next();
		}

		return "";
	}

	@Override
	public ArrayList<Balod> retrieveBalodRecords(String[] snos) {
		ArrayList<Balod> records = new ArrayList<Balod>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Balod balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Balod) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Balod> retrieveBalodRecords(String sno, String district, String subDistrict) {
		ArrayList<Balod> records = new ArrayList<Balod>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Balod) it.next());
		return records;
	}

	@Override
	public Balod getFileLocationBySno(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Balod balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Balod) it.next();
		}
		return null;
	}

	@Override
	public void insertOrUpdateBalodRecord(BalodaBazar copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);
	}

	@Override
	public void insertOrUpdateBalodRecord(Bastar copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Bemetara copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Bilaspur copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Dantewada copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Dhamtari copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Durg copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Gariyaband copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(JanjgirChampa copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Jashpur copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Kanker copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Kawardha copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Korba copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Koriya copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Mahasamund copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Mungeli copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Raigarh copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Raipur copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Rajnandgaon copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public void insertOrUpdateBalodRecord(Sarguja copybean) {
		sessionFactory.getCurrentSession().saveOrUpdate(copybean);

	}

	@Override
	public ArrayList<Raigarh> retrieveRaigarhRecords(String sno, String district, String subDistrict) {
		ArrayList<Raigarh> records = new ArrayList<Raigarh>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Raigarh) it.next());
		return records;
	}

	@Override
	public ArrayList<BalodaBazar> retrieveBalodaBazarRecords(String sno, String district, String subDistrict) {
		ArrayList<BalodaBazar> records = new ArrayList<BalodaBazar>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((BalodaBazar) it.next());
		return records;
	}

	@Override
	public ArrayList<Bastar> retrieveBastarRecords(String sno, String district, String subDistrict) {
		ArrayList<Bastar> records = new ArrayList<Bastar>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Bastar) it.next());
		return records;
	}

	@Override
	public ArrayList<Bemetara> retrieveBemetaraRecords(String sno, String district, String subDistrict) {
		ArrayList<Bemetara> records = new ArrayList<Bemetara>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Bemetara) it.next());
		return records;
	}

	@Override
	public ArrayList<Bilaspur> retrieveBilaspurRecords(String sno, String district, String subDistrict) {
		ArrayList<Bilaspur> records = new ArrayList<Bilaspur>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Bilaspur) it.next());
		return records;
	}

	@Override
	public ArrayList<Dantewada> retrieveDantewadaRecords(String sno, String district, String subDistrict) {
		ArrayList<Dantewada> records = new ArrayList<Dantewada>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Dantewada) it.next());
		return records;
	}

	@Override
	public ArrayList<Dhamtari> retrieveDhamtariRecords(String sno, String district, String subDistrict) {
		ArrayList<Dhamtari> records = new ArrayList<Dhamtari>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Dhamtari) it.next());
		return records;
	}

	@Override
	public ArrayList<Durg> retrieveDurgRecords(String sno, String district, String subDistrict) {
		ArrayList<Durg> records = new ArrayList<Durg>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Durg) it.next());
		return records;
	}

	@Override
	public ArrayList<Gariyaband> retrieveGariyabandRecords(String sno, String district, String subDistrict) {
		ArrayList<Gariyaband> records = new ArrayList<Gariyaband>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Gariyaband) it.next());
		return records;
	}

	@Override
	public ArrayList<JanjgirChampa> retrieveJanjgirChampaRecords(String sno, String district, String subDistrict) {
		ArrayList<JanjgirChampa> records = new ArrayList<JanjgirChampa>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((JanjgirChampa) it.next());
		return records;
	}

	@Override
	public ArrayList<Jashpur> retrieveJashpurRecords(String sno, String district, String subDistrict) {
		ArrayList<Jashpur> records = new ArrayList<Jashpur>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Jashpur) it.next());
		return records;
	}

	@Override
	public ArrayList<Kanker> retrieveKankerRecords(String sno, String district, String subDistrict) {
		ArrayList<Kanker> records = new ArrayList<Kanker>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Kanker) it.next());
		return records;
	}

	@Override
	public ArrayList<Kawardha> retrieveKawardhaRecords(String sno, String district, String subDistrict) {
		ArrayList<Kawardha> records = new ArrayList<Kawardha>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Kawardha) it.next());
		return records;
	}

	@Override
	public ArrayList<Korba> retrieveKorbaRecords(String sno, String district, String subDistrict) {
		ArrayList<Korba> records = new ArrayList<Korba>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Korba) it.next());
		return records;
	}

	@Override
	public ArrayList<Koriya> retrieveKoriyaRecords(String sno, String district, String subDistrict) {
		ArrayList<Koriya> records = new ArrayList<Koriya>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Koriya) it.next());
		return records;
	}

	@Override
	public ArrayList<Mahasamund> retrieveMahasamundRecords(String sno, String district, String subDistrict) {
		ArrayList<Mahasamund> records = new ArrayList<Mahasamund>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Mahasamund) it.next());
		return records;
	}

	@Override
	public ArrayList<Mungeli> retrieveMungeliRecords(String sno, String district, String subDistrict) {
		ArrayList<Mungeli> records = new ArrayList<Mungeli>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Mungeli) it.next());
		return records;
	}

	@Override
	public ArrayList<Raipur> retrieveRaipurRecords(String sno, String district, String subDistrict) {
		ArrayList<Raipur> records = new ArrayList<Raipur>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Raipur) it.next());
		return records;
	}

	@Override
	public ArrayList<Rajnandgaon> retrieveRajnandgaonRecords(String sno, String district, String subDistrict) {
		ArrayList<Rajnandgaon> records = new ArrayList<Rajnandgaon>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Rajnandgaon) it.next());
		return records;
	}

	@Override
	public ArrayList<Sarguja> retrieveSargujaRecords(String sno, String district, String subDistrict) {
		ArrayList<Sarguja> records = new ArrayList<Sarguja>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((Sarguja) it.next());
		return records;
	}

	@Override
	public Sarguja getFileLocationBySnoOfSarguja(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Sarguja balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Sarguja) it.next();
		}
		return null;
	}

	@Override
	public Raipur getFileLocationBySnoOfRaipur(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Raipur balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Raipur) it.next();
		}
		return null;
	}

	@Override
	public Raigarh getFileLocationBySnoOfRaigarh(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Raigarh balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Raigarh) it.next();
		}
		return null;
	}

	@Override
	public Mungeli getFileLocationBySnoOfMungeli(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Mungeli balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Mungeli) it.next();
		}
		return null;
	}

	@Override
	public Mahasamund getFileLocationBySnoOfMahasamund(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Mahasamund balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Mahasamund) it.next();
		}
		return null;
	}

	@Override
	public Koriya getFileLocationBySnoOfKoriya(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Koriya balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Koriya) it.next();
		}
		return null;
	}

	@Override
	public Korba getFileLocationBySnoOfKorba(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Korba balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Korba) it.next();
		}
		return null;
	}

	@Override
	public Kawardha getFileLocationBySnoOfKawardha(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Kawardha balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Kawardha) it.next();
		}
		return null;
	}

	@Override
	public Kanker getFileLocationBySnoOfKanker(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Kanker balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Kanker) it.next();
		}
		return null;
	}

	@Override
	public Bemetara getFileLocationBySnoOfBemetara(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Bemetara balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Bemetara) it.next();
		}
		return null;
	}

	@Override
	public Jashpur getFileLocationBySnoOfJashpur(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Jashpur balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Jashpur) it.next();
		}
		return null;
	}

	@Override
	public Bilaspur getFileLocationBySnoOfBilaspur(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Bilaspur balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Bilaspur) it.next();
		}
		return null;
	}

	@Override
	public Dhamtari getFileLocationBySnoOfDhamtari(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Dhamtari balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Dhamtari) it.next();
		}
		return null;
	}

	@Override
	public Dantewada getFileLocationBySnoOfDantewada(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Dantewada balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Dantewada) it.next();
		}
		return null;
	}

	@Override
	public Durg getFileLocationBySnoOfDurg(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession().createQuery("From Durg balod where balod.sno=" + sno + "")
				.list().iterator(); it.hasNext();) {
			return (Durg) it.next();
		}
		return null;
	}

	@Override
	public Gariyaband getFileLocationBySnoOfGariyaband(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Gariyaband balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Gariyaband) it.next();
		}
		return null;
	}

	@Override
	public Bastar getFileLocationBySnoOfBastar(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Bastar balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Bastar) it.next();
		}
		return null;
	}

	@Override
	public BalodaBazar getFileLocationBySnoOfBalodaBazar(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From BalodaBazar balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (BalodaBazar) it.next();
		}
		return null;
	}

	@Override
	public JanjgirChampa getFileLocationBySnoOfJanjgirChampa(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From JanjgirChampa balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (JanjgirChampa) it.next();
		}
		return null;
	}

	@Override
	public Rajnandgaon getFileLocationBySnoOfRajnandgaon(int sno) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Rajnandgaon balod where balod.sno=" + sno + "").list().iterator(); it.hasNext();) {
			return (Rajnandgaon) it.next();
		}
		return null;
	}

	@Override
	public ArrayList<BalodaBazar> retrieveBalodaBazarRecords(String[] snos) {
		ArrayList<BalodaBazar> records = new ArrayList<BalodaBazar>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From BalodaBazar balod where balod.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((BalodaBazar) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Bastar> retrieveBastarRecords(String[] snos) {
		ArrayList<Bastar> records = new ArrayList<Bastar>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Bastar balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Bastar) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Bemetara> retrieveBemetaraRecords(String[] snos) {
		ArrayList<Bemetara> records = new ArrayList<Bemetara>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Bemetara balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Bemetara) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Bilaspur> retrieveBilaspurRecords(String[] snos) {
		ArrayList<Bilaspur> records = new ArrayList<Bilaspur>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Bilaspur balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Bilaspur) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Dantewada> retrieveDantewadaRecords(String[] snos) {
		ArrayList<Dantewada> records = new ArrayList<Dantewada>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Dantewada balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Dantewada) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Dhamtari> retrieveDhamtariRecords(String[] snos) {
		ArrayList<Dhamtari> records = new ArrayList<Dhamtari>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Dhamtari balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Dhamtari) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Durg> retrieveDurgRecords(String[] snos) {
		ArrayList<Durg> records = new ArrayList<Durg>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Durg balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Durg) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Gariyaband> retrieveGariyabandRecords(String[] snos) {
		ArrayList<Gariyaband> records = new ArrayList<Gariyaband>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From Gariyaband balod where balod.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((Gariyaband) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<JanjgirChampa> retrieveJanjgirChampaRecords(String[] snos) {
		ArrayList<JanjgirChampa> records = new ArrayList<JanjgirChampa>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From JanjgirChampa balod where balod.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((JanjgirChampa) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Jashpur> retrieveJashpurRecords(String[] snos) {
		ArrayList<Jashpur> records = new ArrayList<Jashpur>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Jashpur balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Jashpur) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Kanker> retrieveKankerRecords(String[] snos) {
		ArrayList<Kanker> records = new ArrayList<Kanker>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Kanker balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Kanker) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Kawardha> retrieveKawardhaRecords(String[] snos) {
		ArrayList<Kawardha> records = new ArrayList<Kawardha>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Kawardha balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Kawardha) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Korba> retrieveKorbaRecords(String[] snos) {
		ArrayList<Korba> records = new ArrayList<Korba>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Korba balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Korba) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Koriya> retrieveKoriyaRecords(String[] snos) {
		ArrayList<Koriya> records = new ArrayList<Koriya>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Koriya balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Koriya) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Mahasamund> retrieveMahasamundRecords(String[] snos) {
		ArrayList<Mahasamund> records = new ArrayList<Mahasamund>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From Mahasamund balod where balod.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((Mahasamund) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Mungeli> retrieveMungeliRecords(String[] snos) {
		ArrayList<Mungeli> records = new ArrayList<Mungeli>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Mungeli balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Mungeli) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Raigarh> retrieveRaigarhRecords(String[] snos) {
		ArrayList<Raigarh> records = new ArrayList<Raigarh>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Raigarh balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Raigarh) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Rajnandgaon> retrieveRajnandgaonRecords(String[] snos) {
		ArrayList<Rajnandgaon> records = new ArrayList<Rajnandgaon>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From Rajnandgaon balod where balod.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((Rajnandgaon) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Sarguja> retrieveSargujaRecords(String[] snos) {
		ArrayList<Sarguja> records = new ArrayList<Sarguja>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Sarguja balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Sarguja) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Raipur> retrieveRaipurRecords(String[] snos) {
		ArrayList<Raipur> records = new ArrayList<Raipur>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Raipur balod where balod.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Raipur) it.next());
		}
		return records;
	}

	@Override
	public void insertOrUpdateDocumentUploadedRecord(DocumentUploaded documentUploaded) {
		sessionFactory.getCurrentSession().saveOrUpdate(documentUploaded);
	}

	@Override
	public ArrayList<DocumentUploaded> retrieveUploadedRecords(String[] snos) {
		ArrayList<DocumentUploaded> records = new ArrayList<DocumentUploaded>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session
					.createQuery("From DocumentUploaded balod where balod.sno=" + Integer.parseInt(sno) + "").list()
					.iterator(); it.hasNext();)
				records.add((DocumentUploaded) it.next());
		}
		return records;
	}

	@Override
	public ArrayList<Register> retrieveReturnFormData(String[] snos) {

		ArrayList<Register> records = new ArrayList<Register>();
		session = sessionFactory.getCurrentSession();
		for (String sno : snos) {
			for (Iterator it = session.createQuery("From Register reg where reg.sno=" + Integer.parseInt(sno) + "")
					.list().iterator(); it.hasNext();)
				records.add((Register) it.next());
		}
		return records;

	}
	@Override
	public boolean isAlreadyReturnFile(String volumeNumber, String District, String subDistrict, String column) {

		for (Iterator it = sessionFactory
				.getCurrentSession().createQuery("  from Register reg where  reg.volumeNumber='" + volumeNumber
						+ "' and reg.district='" + District + "' and reg.subDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();) {

			Register reg = (Register) it.next();
			if (reg.getReturnDate() != null && reg.getCollectionDate() != null) {
				return true;
			}
		}

		return false;

	}

	@Override
	public void updateReturnFileDetail(String[] data) {

		SQLQuery query = sessionFactory.getCurrentSession()
				.createSQLQuery("Update register set ReturnedTo='" + data[15] + "', OfficialsNameReturner='" + data[16]
						+ "', ReturnDate='" + data[18] + "', DesignationReturner='" + data[17] + "' where District='"
						+ data[1] + "' and subDistrict='" + data[2] + "' and VolumeNumber='" + data[3] + "'");
		query.executeUpdate();

	}

	@Override
	public boolean isValidDistrictSubDistrictVolumeNo(String[] data) {
		if (!sessionFactory.getCurrentSession().createSQLQuery("Select sno from register where  District='" + data[1]
				+ "' and subdistrict='" + data[2] + "' and VolumeNumber='" + data[3] + "'").list().isEmpty())
			return true;
		return false;

	}

	@Override
	public void updateTotalPage(String district, String subDistrict, String autoFileNo, int count) {
		SQLQuery query = sessionFactory.getCurrentSession().createSQLQuery("Update " + district + " set totalPage='"
				+ count + "' where fileId='" + autoFileNo + "' and subDistrict='" + subDistrict + "'");
		query.executeUpdate();
	}


	// update by Ankush 30-11-2021
	@Override
	public void deleteDataEntryByFileId(String fileId, String district, String subDistrict) {

		if (subDistrict.contains("(")) {
			subDistrict = subDistrict.substring(0, subDistrict.lastIndexOf("("));
		}

		sessionFactory
				.getCurrentSession().createQuery("DELETE FROM DataEntry d WHERE d.fileId='" + fileId
						+ "' and  d.districts='" + district + "' and d.subDistrict='" + subDistrict + "'")
				.executeUpdate();
	}

	@Override
	public String getLocationForDataEntryFile(String sno, String fileId) {
		for (Iterator it = sessionFactory.getCurrentSession().createSQLQuery(
				"Select location from dataentry where FileId='" + fileId + "' and sno='" + Integer.parseInt(sno) + "'")
				.list().iterator(); it.hasNext();) {
			return (String) it.next();
		}
		return "";
	}

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<CommonModal> retrieveDistrictRecords(ArrayList<String> params, String subDistrict, String status,
			String district, String uId, boolean isLimit,String isFull) {
		ArrayList<CommonModal> records = new ArrayList<CommonModal>();
		String q = null;
		String fromDateOfReg = null;
		String toDateOfReg = null;
		
		ArrayList<CommonModal> allReport=null;
		
		if(!isFull.equals("@All")) {
		

		for (String param1 : params) {

			if (param1.substring(param1.indexOf("@") + 1).equals("dateOfRegistration")) {

				fromDateOfReg = param1.substring(0, param1.lastIndexOf("#"));
				toDateOfReg = param1.substring(param1.lastIndexOf("#") + 1, param1.lastIndexOf("@"));

			}
		}
		if (!params.isEmpty()) {
			for (String param : params) {

					// update by @Preeti on 17-01-2023
					if (q == null) {
						// update by @Ankush status is present only 1st index
						if (param.substring(param.indexOf("@") + 1).equals("status")
								&& param.substring(0, param.indexOf("@")).equals("P") && status.equals("P")) {

							q = "From " + district + " Balod where ((Balod.status='P'))  and ((Balod.page='NL')) ";

						} else if (param.substring(param.indexOf("@") + 1).equals("status") && status.equals("PNL")) {
							q = "From " + district
									+ " Balod where ((Balod.status='P'))  and ((Balod.page is null or Balod.page='NA')) ";

						} else {
							q = "From " + district + " Balod where ((Balod." + param.substring(param.indexOf("@") + 1)
									+ "='" + param.substring(0, param.indexOf("@")) + "'))";
						}
					} else if (param.substring(param.indexOf("@") + 1).equals("dateOfRegistration")) {

						q += " and STR_TO_DATE(Balod.dateOfRegistration ,'%d-%m-%Y') BETWEEN '" + fromDateOfReg
								+ "' AND '" + toDateOfReg + "'";
					} else {
						// update by @Ankush status is present only 1st index
						if (param.substring(param.indexOf("@") + 1).equals("status")
								&& param.substring(0, param.indexOf("@")).equals("P") && status.equals("P")) {
							q += " and ((Balod.page='NL')) ";
						} else if (param.substring(param.indexOf("@") + 1).equals("status") && status.equals("PNL")) {
							q += " and ((Balod.page is null or Balod.page='NA')) ";
						} else {
							q += " and ((Balod." + param.substring(param.indexOf("@") + 1) + " like '%"
									+ param.substring(0, param.indexOf("@")) + "%' ))";
						}
					}

			} // FOR LOOP END HEAR

			} else
				q = "From " + district;

			List<CommonModal> list;
			q += " ORDER BY VolumeNo DESC";

			// line no. 1167
			String countQuery = "Select count(*) " + q;

			if (isLimit)
				list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(500).list();
			else
				list = sessionFactory.getCurrentSession().createQuery(q).list();

			for (Iterator it = list.iterator(); it.hasNext();) {
				records.add((CommonModal) it.next());
			}

			// line no 1178
			// add by @Ankush for total count
			if (records.size() > 499 && uId.equalsIgnoreCase("root")) {
				Long uniqueResult = (Long) sessionFactory.getCurrentSession().createQuery(countQuery).uniqueResult();
				System.out.println(uniqueResult);
				// save the count in param list and param list is save in the user session.
				params.add(0, String.valueOf(uniqueResult));
			}
		} else {
			String query = "From " + district + " Balod where Balod.district ='" + district
					+ "' and Balod.subDistrict ='" + subDistrict + "'";
			allReport = (ArrayList<CommonModal>) sessionFactory.getCurrentSession().createQuery(query).list();
			return allReport;
		}
		return records;
	}

	@Override
	public ArrayList<CommonModal> retrieveRecords(String sno, String district, String subDistrict) {
		ArrayList<CommonModal> records = new ArrayList<CommonModal>();
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery("From " + district + " balod where balod.sno=" + Integer.parseInt(sno)
				+ " and balod.subDistrict='" + subDistrict + "'").list().iterator(); it.hasNext();)
			records.add((CommonModal) it.next());
		return records;
	}

	@Override
	public Register retrieveRegisterRecords(String sno) {
		for (Iterator it = sessionFactory.getCurrentSession().createQuery("From Register r where r.sno=" + sno + "")
				.list().iterator(); it.hasNext();) {
			return (Register) it.next();
		}
		return null;

	}

	@Override
	public ArrayList<CommonModal> retrieveDistrictRecords(String district, String subDistrict, String fileId) {

		ArrayList<CommonModal> records = new ArrayList<CommonModal>();
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery(
						"From " + district + " r where r.fileId=" + fileId + " and subDistrict='" + subDistrict + "'")
				.list().iterator(); it.hasNext();) {

			records.add((CommonModal) it.next());
		}

		return records;

	}

	// create by @Ankush on 14-07-2022
	@SuppressWarnings("unchecked")
	@Override
	public List<String> retrieveverifiedUserByDistrictAndSubDistrict(String district, String subDistrict) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String sql = "SELECT distinct(verifiedBy) FROM " + district + " where subDistrict='" + subDistrict + "'";
		List<String> list = sessionFactory.getCurrentSession().createQuery(sql).list();

		List<String> collect = list.stream().filter(e -> e.contains("sruser") || e.contains("Admin") || e.contains("IGRS") || e.contains("CHIPS")).distinct()
				.collect(Collectors.toList());
		return collect;
	}
	
		@Override
	public VolumeSequenceData retrieveVolumeSequenceDataRecords(String snos) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From VolumeSequenceData r where r.sno=" + snos + "").list().iterator(); it.hasNext();) {
			return (VolumeSequenceData) it.next();
		}
		return null;
	}

		@Override
	    public void bulkUpdateStatus(String checkedValue, String district, String subDistrict, String statusChange) {
	        String q = null;

	        String lotsQuery = null;

	        // find all file id
	        List<?> list = sessionFactory.getCurrentSession()
	                .createQuery("select c.fileId from " + district + " c where c.sno IN (" + checkedValue + ")").list();

	        if (!statusChange.equals("NPP")) {
	            // NPP -> Status="P" and page="NL"
	            q = "Update " + district + " set status='" + statusChange + "' where subDistrict='" + subDistrict
	                    + "' and sno IN (" + checkedValue + ")";

				/*
				 * lotsQuery = "update " + district.trim() + "LotsFile SET status='" +
				 * statusChange + "' WHERE subDistrict='" + subDistrict + "' and fileId IN (" +
				 * lotsFileIds + ")";
				 */
	        } else {
	            q = "Update " + district + " set status='P' and page='NL' where subDistrict='" + subDistrict
	                    + "' and sno IN (" + checkedValue + ")";

				/*
				 * lotsQuery = "update " + district.trim() +
				 * "LotsFile SET status='P' WHERE subDistrict='" + subDistrict +
				 * "' and fileId IN (" + lotsFileIds + ")";
				 */
	        }

	        sessionFactory.getCurrentSession().createSQLQuery(q).executeUpdate();

	        if (!list.isEmpty())
	            sessionFactory.getCurrentSession().createQuery(lotsQuery).executeUpdate();
	    }

	@Override
	public int TotalBulkApproveFile(String district, String subDistrict, List<String> fileIdList, String date,
			String uId) {

		String allFileId = fileIdList.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));

		String query = "Update " + district + " set status='A', verifiedDate='" + date + "', verifiedBy='" + uId
				+ "-VolumeApproved', comments=' ', reasons=' ' where subdistrict='" + subDistrict + "'and  fileId In("
				+ allFileId + ")";

		int executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();

		return executeUpdate;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CommonModal> getFileByVolumeNo(String volumeNo, String district, String subDistrict, String status) {

		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		String query = status == null || status.trim().equals("")
                ? "select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.volumeNo='"
                        + volumeNo + "'"
                : status.equals("PNL") ? "Select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.volumeNo='"
                        + volumeNo + "' and d.status='P' and d.page='NL'"
                        : "Select d from " + district + " d where d.subDistrict='" + subDistrict + "' and d.volumeNo='"
                                + volumeNo + "' and d.status='" + status + "'";
		return sessionFactory.getCurrentSession().createQuery(query).list();
	}

	@Override
	public List<CommonModal> getFileByVolumeNoWithoutStatus(String volumeNo, String district, String subDistrict) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		List<CommonModal> records = new ArrayList<CommonModal>();

		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict
				+ "' and d.volumeNo='" + volumeNo + "'";

		for (Iterator it = sessionFactory.getCurrentSession().createQuery(query).list().iterator(); it.hasNext();) {
			records.add((CommonModal) it.next());
			}

		return records; 
	}

	@Override
	public List<CommonModal> getFileByVolumeNos(String district, String subDistrict, List<String> volumeNo) {
		
		String volumeList = volumeNo.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));

		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "' AND d.volumeNo In(" + volumeList + ")";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((CommonModal) it.next());

		
		return records;
	}

	@Override
	public List<CommonModal> getAllDataByDistrictAndSubDistrict(String district, String subDistrict) {
		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "'";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((CommonModal) it.next());
		
		return records;
	}

	@Override
	public List<CommonModal> getFileByVolumeNoWithStausA(String volumeNo, String district, String subDistrict) {
		district = district.contains("(") ? district.substring(0, district.lastIndexOf("(")) : district;
		subDistrict = subDistrict.contains("(") ? subDistrict.substring(0, subDistrict.lastIndexOf("(")) : subDistrict;

		List<CommonModal> records = new ArrayList<CommonModal>();

		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict
				+ "' and d.status='A' and  d.volumeNo  like '" + volumeNo + "%'";

		for (Iterator it = sessionFactory.getCurrentSession().createQuery(query).list().iterator(); it.hasNext();) {
			records.add((CommonModal) it.next());
			}

		return records; 
	}

	@Override
	public List<CommonModal> getFileByVolumeNoWithStaus(String district, String subDistrict, List<String> volumeNo,
			String status) {
		
		String volumeList = volumeNo.stream().filter(e -> e != null).map(Object::toString).map(e -> "'" + e + "'")
				.distinct().collect(Collectors.joining(","));

		List<CommonModal> records = new ArrayList<CommonModal>();
		String query = "select d from " + district + " d where d.subDistrict='" + subDistrict + "'AND d.status='"+status+"' AND d.volumeNo In(" + volumeList + ")";
		session = sessionFactory.getCurrentSession();
		for (Iterator it = session.createQuery(query).list().iterator(); it.hasNext();)

			records.add((CommonModal) it.next());

		
		return records;
	}

}
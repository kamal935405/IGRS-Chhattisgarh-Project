package com.ak.daos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.hibernate.SQLQuery;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

import com.ak.modals.DocumentApproved;
import com.ak.modals.DocumentReject;
import com.ak.modals.RejectFiles;
import com.ak.services.RejectFileService;
import com.upload.modals.DataEntry;

@Repository("DaycareDao")
@SuppressWarnings("rawtypes")
@Transactional
@EnableTransactionManagement
public class DaycareDaoImp implements DaycareDao {
	@Autowired
	private SessionFactory sessionFactory;

	@Autowired
	private RejectFileService rejectFileService;

	@Override
	public void insertOrUpdateDocumentRejectRecord(DocumentReject documentReject) {
		sessionFactory.getCurrentSession().saveOrUpdate(documentReject);
	}

	@Override
	public void insertOrUpdateDocumentApprovedRecord(DocumentApproved documentApproved) {
		sessionFactory.getCurrentSession().saveOrUpdate(documentApproved);
	}

	@Override
	public String getUserDetailsByUID(String uId) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery("Select userType from Users where userId='" + uId + "'").list().iterator(); it
						.hasNext();) {
			return (String) it.next();
		}
		return null;
	}

	@Override
	public DocumentReject getRecordRBySno(String fileNo) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From DocumentReject hr where hr.fileNum='" + fileNo + "'").list().iterator(); it
						.hasNext();)
			return (DocumentReject) it.next();
		return null;
	}

	@Override
	public void setVerifiedBy(String VerifiedBy, String fileNum, String userId) {
		SQLQuery query = sessionFactory.getCurrentSession().createSQLQuery(
				"Update daycare set " + VerifiedBy + "='" + userId + "' where fileNo='" + fileNum + "'");
		query.executeUpdate();
	}

	@Override
	public ArrayList<DataEntry> retrieveDataRecords(ArrayList<String> params, String userId) {

		ArrayList<DataEntry> records = new ArrayList<DataEntry>();
		String q = null;
		if (params.isEmpty())
			if (userId.equals("root")) {
				q = "From DataEntry data ";
				List list = sessionFactory.getCurrentSession().createQuery(q).list();
				for (Iterator it = list.iterator(); it.hasNext();)
					records.add((DataEntry) it.next());
				return records;

			} else
				q = "From DataEntry data where data.userId='" + userId + "'";
		else {
			for (String param : params) {
				if (q == null)
					q = "From DataEntry data where (data." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "') and  data.userId='" + userId + "'";
				else
					q = q + "and (data." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "') and  data.userId='" + userId + "'";
			}
		}
		List list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(200).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((DataEntry) it.next());
		return records;
	}

	@Override
	public ArrayList<DataEntry> retrieveDataRecordsByUID(ArrayList<String> params, String assignUser) {
		ArrayList<DataEntry> records = new ArrayList<DataEntry>();
		String q = null;
		if (params.isEmpty())
			q = "From DataEntry data where data.assignUser='" + assignUser + "'";
		else {
			for (String param : params) {
				if (q == null)
					q = "From DataEntry data where (data." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "') and  data.assignUser='" + assignUser + "'";
				else
					q = q + "and (data." + param.substring(param.indexOf("@") + 1) + " like '"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "%' or data."
							+ param.substring(param.indexOf("@") + 1) + " like '%"
							+ param.substring(0, param.indexOf("@")) + "') and  data.assignUser='" + assignUser + "'";
			}
		}

		List list = sessionFactory.getCurrentSession().createQuery(q).setMaxResults(200).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((DataEntry) it.next());
		return records;
	}

	@Override
	public void setVerified(String fileNum, String ch, String subdistrict, String verifiedBy, String district, String date,String path2,String comment,String reason) {
		// update by @Ankush on 20-07-2022
		String query = "";
		if (ch.equalsIgnoreCase("R")) {
			query = "Update " + district + " set status='" + ch + "', location='" + path2 + "',  page='' where fileId='"
					+ fileNum + "' and subdistrict='" + subdistrict + "'";

			RejectFiles rejectFiles = new RejectFiles();
			rejectFiles.setDistrict(district);
			rejectFiles.setSubDistrict(subdistrict);
			rejectFiles.setVerifiedDate(date);
			rejectFiles.setVerifiedBy(verifiedBy);
			rejectFiles.setComments(comment);
			rejectFiles.setReasons(reason);
			rejectFiles.setFileId(fileNum);

			rejectFileService.saveRejectFile(rejectFiles);

		} else {
			query = "Update " + district + " set status='" + ch + "', verifiedDate='" + date + "', verifiedBy='"
					+ verifiedBy + "', location='" + path2 + "', comments='" + comment + "', reasons='" + reason
					+ "' where fileId='" + fileNum + "' and subdistrict='" + subdistrict + "'";
		}

		sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();

	}
	

	@Override
	public void setVerifiedByIncorrectDataEntry(String fileNum, String type, String uId, String district, String date) {
		// path variable have user id
				SQLQuery query = sessionFactory.getCurrentSession().createSQLQuery(
						"Update " + district + " set  verifiedDate='" + date + "', verifiedBy='" + type
								+ "' where fileId='" + fileNum + "' and subdistrict='" + district + "'");
				query.executeUpdate();
		
	}

}
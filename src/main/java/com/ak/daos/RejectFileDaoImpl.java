package com.ak.daos;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ak.modals.RejectFiles;

/**
 * @author @Ankush
 * @since 30-11-2022
 * @implSpec Client reject operation and handled the comment's
 */
@Component
@Transactional
public class RejectFileDaoImpl implements RejectFileDao {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public void saveRejectFile(RejectFiles rejectFiles) {
		sessionFactory.getCurrentSession().save(rejectFiles);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<RejectFiles> getAllRejectFilesByverifiedBy(String district, String subDistrict, List<String> fileIds) {// TODO

		String collect = fileIds.stream().map(Object::toString).map(e -> "'" + e + "'")
				.collect(Collectors.joining(","));

		String query = "select r from RejectFiles r where r.district='" + district + "' and r.subDistrict='"
                + subDistrict + "' and r.fileId IN(" + collect + ") order by str_to_date(r.verifiedDate,'%d-%m-%Y') desc";
		
		List<RejectFiles> rejectFiles = sessionFactory.getCurrentSession().createQuery(query).list();

		List<String> rejectDBFiles = rejectFiles.stream().filter(e -> e != null).map(e -> e.getFileId())
				.collect(Collectors.toList());

		List<RejectFiles> result = new ArrayList<>();

		fileIds.forEach(e -> {

			if (rejectDBFiles.contains(e)) {
				// find data and add to list
				RejectFiles rejectFile = findRejectFileByFileIdFromList(rejectFiles, e);
				rejectFile = rejectFile == null ? new RejectFiles(e) : rejectFile;
				result.add(rejectFile);
			} else {
				result.add(new RejectFiles(e));
			}

		});

		return result;
	}

	private RejectFiles findRejectFileByFileIdFromList(List<RejectFiles> rejectFiles, String fileId) {

		for (RejectFiles files : rejectFiles) {
			if (files.getFileId().equalsIgnoreCase(fileId)) {
				rejectFiles.remove(files);
				return files;
			}
		}
		return null;
	}

	@Override
	public Double getRejectFileCountByVerfiedByAndVerfiedDate(String firstDate, String secondDate, String district,
			String subDistrict) {

		
		secondDate = formatQueryDate(secondDate);
		firstDate=formatQueryDate(firstDate);
		
		
		String query = "Select count(*) from rejectfiles where district='" + district + "'and  subDistrict='"
				+ subDistrict + "' and (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '" + firstDate + "' AND '"
				+ secondDate
				+ "') and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')";
		BigInteger singleResult = (BigInteger) sessionFactory.getCurrentSession().createSQLQuery(query)
				.getSingleResult();
		singleResult.doubleValue();

		return singleResult.doubleValue();
	}
	
	
	
	public String formatQueryDate(String date) {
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

	@Override
	public List<Object[]> getRejectFileCount(String firstDate, String secondDate) {
		
		String RejectCountQuery = "Select district,subdistrict,count(*) from rejectfiles where (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
				+ firstDate + "' AND '" + secondDate
				+ "')  and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')"
				+ " group by district,subdistrict";

		@SuppressWarnings("unchecked")
		List<Object[]> rejectRecords = sessionFactory.getCurrentSession().createSQLQuery(RejectCountQuery).list();
		return rejectRecords;
	}

	@Override
	public Double getRejectFileCountBetweenDates(String firstDate, String secondDate) {

		secondDate = formatQueryDate(secondDate);
		firstDate = formatQueryDate(firstDate);

		String query = "Select count(*) from rejectfiles where   (STR_TO_DATE(VerifiedDate,'%d-%m-%Y') BETWEEN '"
				+ firstDate + "' AND '" + secondDate
				+ "') and (verifiedBy like'%sruser%' or verifiedBy like'%districtAdmin%')";

		BigInteger singleResult = (BigInteger) sessionFactory.getCurrentSession().createSQLQuery(query)
				.getSingleResult();
		singleResult.doubleValue();

		return singleResult.doubleValue();
	}
}

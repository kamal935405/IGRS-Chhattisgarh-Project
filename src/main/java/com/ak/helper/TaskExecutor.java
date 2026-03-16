package com.ak.helper;

import java.math.BigInteger;
import java.util.Iterator;
import java.util.concurrent.Callable;

import javax.transaction.Transactional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class TaskExecutor implements Callable<BigInteger> {

	private String district;
	private SessionFactory sessionFactory;
	private String status;

	public TaskExecutor() {

	}

	public TaskExecutor(String district, String status, SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
		this.district = district;
		this.status = status;
	}

	@SuppressWarnings("rawtypes")
	@Override
	@Transactional
	public BigInteger call() throws Exception {
		// process task
		BigInteger records = BigInteger.ZERO;

		Session currentSession = this.sessionFactory.getCurrentSession();
		for (Iterator it = currentSession
				.createSQLQuery(
						"Select count(*) from " + this.district + "  where status='" + this.status + "' and page='NL'")
				.list().iterator(); it.hasNext();)
			return (BigInteger) it.next();
		return records;
	}

}

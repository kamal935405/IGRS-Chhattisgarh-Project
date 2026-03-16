package com.ak.daos;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository("QueriesRunDao")
@SuppressWarnings({ "rawtypes", "unchecked" })
public class QueriesRunDaoImpl implements QueriesRunDao {
	
	@Autowired
	private SessionFactory sessionFactory;


	@Override
	public <T> List<T> runQuery(String tableName, String query) {
		try {
		 List<T> data=(List<T>) sessionFactory.getCurrentSession().createSQLQuery(query).list();
		return data;
		}catch(Exception e) {
			return (List<T>) e;
		}
	}


	@Override
	public List<String> getAllTablesName() {
		return sessionFactory.getCurrentSession().createSQLQuery("SELECT TABLE_NAME  FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_TYPE = 'BASE TABLE' AND TABLE_SCHEMA='IGRS'").list();
	}


	@Override
	public List<String>  runQueryForSingleValue(String tableName, String query) {
		try {
		List<String> data=(List<String>) sessionFactory.getCurrentSession().createSQLQuery(query).list();
		return data;
		}catch(Exception e) {
			return (List<String>) e;
		}
	}


	@Override
	public int runQueryForIntReturn(String tableName, String query) {
		try {
		int executeUpdate = sessionFactory.getCurrentSession().createSQLQuery(query).executeUpdate();
		return executeUpdate;
		}
		catch(Exception e) {
			return 0;
		}
	}




	
}

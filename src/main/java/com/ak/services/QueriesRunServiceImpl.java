package com.ak.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ak.daos.QueriesRunDao;
import com.ak.modals.CommonModal;

@Service("QueriesRunService")
@Transactional
public class QueriesRunServiceImpl implements QueriesRunService{

	@Autowired
	private QueriesRunDao queriesRunDao;
	
	@SuppressWarnings("unchecked")
	@Override
	public List<CommonModal> runQuery(String tableName, String query) {
	  return queriesRunDao.runQuery(tableName,query);
	}

	@Override
	public List<String> getAllTablesName() {
		return queriesRunDao.getAllTablesName();
	}

	@Override
	public List<String>  runQueryForSingleValue(String tableName, String query) {
		return queriesRunDao.runQueryForSingleValue(tableName,query);
	}

	@Override
	public int runQueryForIntReturn(String tableName, String query) {
		return queriesRunDao.runQueryForIntReturn(tableName,query);
	}
	

	
}

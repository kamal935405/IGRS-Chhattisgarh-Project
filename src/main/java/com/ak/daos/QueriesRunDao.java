package com.ak.daos;

import java.util.List;

public interface QueriesRunDao {

	<T> List<T> runQuery(String tableName, String query);

	List<String> getAllTablesName();

	List<String>  runQueryForSingleValue(String tableName, String query);

	int runQueryForIntReturn(String tableName, String query);

	

}

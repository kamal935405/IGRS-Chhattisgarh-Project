package com.ak.configuration;

import java.util.Properties;

import javax.sql.DataSource;

import org.apache.tomcat.dbcp.dbcp2.BasicDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.upload.*", entityManagerFactoryRef = "uploadEntityManagerFactory", transactionManagerRef = "uploadHibernateTransactionManager")
@PropertySource("classpath:database.properties")
public class HibernateConfUpload {

	@Value("${db2.datasource.url}")
	private String url;

	@Value("${db2.datasource.driver-class-name}")
	private String driverClass;

	@Value("${db2.datasource.username}")
	private String username;

	@Value("${db2.datasource.password}")
	private String password;

	@Value("${spring.jpa.hibernate.ddl-auto}")
	private String hbm2ddl_auto;

	@Value("${db2.jpa.database-platform}")
	private String hibernate_dialect;

	@Bean(name = "uploadEntityManagerFactory")
	public LocalSessionFactoryBean uploadSessionFactory() {
		LocalSessionFactoryBean sessionFactory = new LocalSessionFactoryBean();
		sessionFactory.setDataSource(uploadTransactionManager());
		sessionFactory.setPackagesToScan("com.upload.*");
		sessionFactory.setHibernateProperties(hibernateProperties());
		return sessionFactory;
	}

	@Bean(destroyMethod = "", name = "uploadTransactionManager")
	public DataSource uploadTransactionManager() {
		BasicDataSource dataSource = new BasicDataSource();
		dataSource.setDriverClassName(driverClass);
		dataSource.setUrl(url);
		dataSource.setUsername(username);
		dataSource.setPassword(password);
		return dataSource;
	}

	@Bean
	public PlatformTransactionManager uploadHibernateTransactionManager() {
		HibernateTransactionManager transactionManager = new HibernateTransactionManager();
		transactionManager.setSessionFactory(uploadSessionFactory().getObject());
		return transactionManager;
	}

	private final Properties hibernateProperties() {
		Properties hibernateProperties = new Properties();
		hibernateProperties.setProperty("hibernate.hbm2ddl.auto", hbm2ddl_auto);
		hibernateProperties.setProperty("hibernate.dialect", hibernate_dialect);
		return hibernateProperties;
	}
}

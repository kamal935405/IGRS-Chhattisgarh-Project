package com.ak.daos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ak.beans.UserBean;
import com.ak.modals.District;
import com.ak.modals.UserDistrict;
import com.ak.modals.UserSubRegistrar;
import com.ak.modals.Users;

/*
 *	@Author
 *	Preeti Rani
*/

@Repository("userDao")
@SuppressWarnings("rawtypes")
public class UserDaoImpl implements UserDao {
	
	@Autowired
	private SessionFactory sessionFactory;
	private Session session;

	@Override
	public String authUser(String userId, String password) {
		String flage = "Null";
		for (Iterator it = sessionFactory.getCurrentSession()
				.createSQLQuery(
						"Select disable from Users where userId='" + userId + "' and password='" + password + "'")
				.list().iterator(); it.hasNext();) {
			if ((Boolean) it.next())
				flage = "Disabled";
			else
				flage = "Success";
		}
		return flage;
	}

	@Override
	public UserBean getUserBean(String userId) {
		UserBean uBean = new UserBean();
		for (Iterator it = sessionFactory.getCurrentSession().createQuery("From Users user where user.userId='" + userId + "'").list().iterator(); it.hasNext();) {
			Users user = (Users) it.next();
			uBean.setUserId(user.getUserId());
			uBean.setUserType(user.getUserType());
			uBean.setUpload(user.getUpload());
			uBean.setView(user.getView());
			uBean.setDownload(user.getDownload());
			uBean.setPrint(user.getPrint());
			uBean.setUpdate(user.getUpdate());
			uBean.setVerify(user.getVerify());
			uBean.setReport(user.getReport());
			uBean.setAgenda(user.getAgenda());
			uBean.setLogs(user.getLogs());
			uBean.setRegisterFile(user.getRegisterFile());
		}
		return uBean;
	}

	@Override
	public boolean isUserIdExists(String userId) {
		if (!sessionFactory.getCurrentSession().createSQLQuery("Select sno from Users where userId='" + userId + "'")
				.list().isEmpty())
			return true;
		return false;
	}

	@Override
	public void insertOrUpdateUser(Users user) {
		sessionFactory.getCurrentSession().saveOrUpdate(user);
	}

	/*
	 * =============================================================================
	 */
	@Override
	public Users getUserDetails(String userId) {
		for (Iterator it = sessionFactory.getCurrentSession()
				.createQuery("From Users user where user.userId='" + userId + "'").list().iterator(); it.hasNext();)
			return (Users) it.next();
		return null;
	}

	/*
	 * =============================================================================
	 */
	@Override
	public void removeUser(String userId) {
		session = sessionFactory.getCurrentSession();
		session.createSQLQuery("Delete from Users where userId='" + userId + "'").executeUpdate();
		session.createSQLQuery("Delete from userDistrict where userId='" + userId + "'").executeUpdate();
		session.createSQLQuery("Delete from userSubregistrar where userId='" + userId + "'").executeUpdate();
	}

	@Override
	public boolean addNewLocation(District location) {
		if (sessionFactory.getCurrentSession().createSQLQuery(
				"SELECT EXISTS(SELECT * from District WHERE dName='" + location.getDname() + "') AS Result")
				.uniqueResult().toString().equals("1"))
			return false;
		else {
			sessionFactory.getCurrentSession().saveOrUpdate(location);
			return true;
		}

	}

	public ArrayList<String> getDistrict() {

		ArrayList<String> records = new ArrayList<String>();
		String q = null;

		q = " select dName From District  order by dname";
	

		List list = sessionFactory.getCurrentSession().createSQLQuery(q).list();
		for (Iterator it = list.iterator(); it.hasNext();)
			records.add((String) it.next());
		return records;
	}

	@Override
	public void insertOrUpdateUserDistricts(ArrayList<UserDistrict> userDistricts) {
		session = sessionFactory.getCurrentSession();
		session.createSQLQuery("Delete from UserDistrict where userId='" + userDistricts.get(0).getUserId() + "'")
				.executeUpdate();
		for (UserDistrict userDistrict : userDistricts)
			session.save(userDistrict);
	}

	@Override
	public void insertOrUpdateUserSubDistricts(ArrayList<UserSubRegistrar> userSubRegistrars) {
		session = sessionFactory.getCurrentSession();
		if(userSubRegistrars.size()!=0)
		session.createSQLQuery("Delete from UserSubRegistrar where userId='" + userSubRegistrars.get(0).getUserId() + "'")
				.executeUpdate();
		for (UserSubRegistrar userSubRegistrar : userSubRegistrars)
			session.save(userSubRegistrar);
	}
}
package com.ak.daos;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ak.modals.CommonModal;

@Component
@Transactional
public class MissingDataDaoImpl implements MissingDataDao {

	@Autowired
	private SessionFactory sessionFactory;

	@Override
	public void deleteMissingDocumentNo(CommonModal commonModal) {
		String query = "delete from MissingDocumentNo u where u.district='" + commonModal.getDistrict()
				+ "' and u.subDistrict='" + commonModal.getSubDistrict() + "' and u.volumeNo='"
				+ commonModal.getVolumeNo() + "' and u.documentNo='" + commonModal.getDocumentNo() + "'";

		sessionFactory.getCurrentSession().createQuery(query).setMaxResults(1).executeUpdate();
	}

	@Override
	public void deleteMissingVolumeNo(CommonModal commonModal) {
		String query = "delete from MissingVolume u where u.district='" + commonModal.getDistrict()
				+ "' and u.subDistrict='" + commonModal.getSubDistrict() + "' and u.volumeNo='"
				+ commonModal.getVolumeNo() + "'";

		sessionFactory.getCurrentSession().createQuery(query).setMaxResults(1).executeUpdate();

	}

}

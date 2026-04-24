package org.example.ss13_5.repository.impl;

import lombok.RequiredArgsConstructor;
import org.example.ss13_5.model.Medicine;
import org.example.ss13_5.model.Patient;
import org.example.ss13_5.model.Prescription;
import org.example.ss13_5.repository.PrescriptionRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
@RequiredArgsConstructor
public class PrescriptionRepositoryImpl implements PrescriptionRepository {
    private final SessionFactory sessionFactory;

    @Override
    public List<Prescription> findAll() {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("""
                SELECT DISTINCT p FROM Prescription p
                JOIN FETCH p.patient
                LEFT JOIN FETCH p.details d
                LEFT JOIN FETCH d.medicine
                ORDER BY p.id DESC
                """, Prescription.class).list();
    }

    @Override
    public List<Prescription> findByPatientCode(String patientCode) {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("""
                SELECT DISTINCT p FROM Prescription p
                JOIN FETCH p.patient pt
                LEFT JOIN FETCH p.details d
                LEFT JOIN FETCH d.medicine
                WHERE lower(pt.patientCode) LIKE lower(:patientCode)
                ORDER BY p.id DESC
                """, Prescription.class)
                .setParameter("patientCode", "%" + patientCode.trim() + "%")
                .list();
    }

    @Override
    public Prescription findById(Long id) {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("""
                SELECT DISTINCT p FROM Prescription p
                JOIN FETCH p.patient
                LEFT JOIN FETCH p.details d
                LEFT JOIN FETCH d.medicine
                WHERE p.id = :id
                """, Prescription.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    @Override
    public void save(Prescription prescription) {
        sessionFactory.getCurrentSession().persist(prescription);
    }

    @Override
    public List<Patient> findAllPatients() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Patient ORDER BY fullName", Patient.class)
                .list();
    }

    @Override
    public Patient findPatientById(Long id) {
        return sessionFactory.getCurrentSession().get(Patient.class, id);
    }

    @Override
    public List<Medicine> findAllMedicines() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Medicine ORDER BY medicineName", Medicine.class)
                .list();
    }

    @Override
    public Medicine findMedicineById(Long id) {
        return sessionFactory.getCurrentSession().get(Medicine.class, id);
    }

    @Override
    public void initSampleData() {
        Session session = sessionFactory.getCurrentSession();
        Long patientCount = session.createQuery("SELECT COUNT(p.id) FROM Patient p", Long.class).uniqueResult();
        Long medicineCount = session.createQuery("SELECT COUNT(m.id) FROM Medicine m", Long.class).uniqueResult();

        if (patientCount == 0) {
            session.persist(new Patient(null, "BN001", "Nguyen Van An", "0901000001"));
            session.persist(new Patient(null, "BN002", "Tran Thi Binh", "0901000002"));
            session.persist(new Patient(null, "BN003", "Le Minh Chau", "0901000003"));
        }

        if (medicineCount == 0) {
            session.persist(new Medicine(null, "T001", "Paracetamol 500mg", "vien"));
            session.persist(new Medicine(null, "T002", "Amoxicillin 500mg", "vien"));
            session.persist(new Medicine(null, "T003", "Vitamin C", "vien"));
        }
    }
}



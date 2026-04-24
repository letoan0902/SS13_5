package org.example.ss13_5.repository;

import org.example.ss13_5.model.Medicine;
import org.example.ss13_5.model.Patient;
import org.example.ss13_5.model.Prescription;

import java.util.List;

public interface PrescriptionRepository {
    List<Prescription> findAll();

    List<Prescription> findByPatientCode(String patientCode);

    Prescription findById(Long id);

    void save(Prescription prescription);

    List<Patient> findAllPatients();

    Patient findPatientById(Long id);

    List<Medicine> findAllMedicines();

    Medicine findMedicineById(Long id);

    void initSampleData();
}

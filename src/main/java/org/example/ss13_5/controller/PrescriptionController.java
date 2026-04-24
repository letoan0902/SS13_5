package org.example.ss13_5.controller;

import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ss13_5.dto.PrescriptionForm;
import org.example.ss13_5.model.Medicine;
import org.example.ss13_5.model.Patient;
import org.example.ss13_5.model.Prescription;
import org.example.ss13_5.model.PrescriptionDetail;
import org.example.ss13_5.repository.PrescriptionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

@Controller
@RequiredArgsConstructor
public class PrescriptionController {
    private final PrescriptionRepository prescriptionRepository;

    @PostConstruct
    public void initData() {
        prescriptionRepository.initSampleData();
    }

    @GetMapping({"/", "/prescriptions"})
    public String list(@RequestParam(name = "patientCode", required = false) String patientCode, Model model) {
        if (patientCode != null && !patientCode.isBlank()) {
            model.addAttribute("prescriptions", prescriptionRepository.findByPatientCode(patientCode));
        } else {
            model.addAttribute("prescriptions", prescriptionRepository.findAll());
        }
        model.addAttribute("patientCode", patientCode);
        return "prescription-list";
    }

    @GetMapping("/prescriptions/add")
    public String addForm(Model model) {
        model.addAttribute("prescriptionForm", new PrescriptionForm());
        addFormData(model);
        return "prescription-form";
    }

    @PostMapping("/prescriptions/save")
    public String save(@Valid @ModelAttribute("prescriptionForm") PrescriptionForm form,
                       BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            addFormData(model);
            return "prescription-form";
        }

        Patient patient = prescriptionRepository.findPatientById(form.getPatientId());
        Medicine medicine = prescriptionRepository.findMedicineById(form.getMedicineId());
        if (patient == null) {
            bindingResult.rejectValue("patientId", "patient.notFound", "Benh nhan khong ton tai");
        }
        if (medicine == null) {
            bindingResult.rejectValue("medicineId", "medicine.notFound", "Thuoc khong ton tai");
        }
        if (bindingResult.hasErrors()) {
            addFormData(model);
            return "prescription-form";
        }

        Prescription prescription = new Prescription();
        prescription.setPrescriptionCode(generatePrescriptionCode());
        prescription.setPatient(patient);
        prescription.setCreatedDate(LocalDate.now());
        prescription.setDiagnosis(form.getDiagnosis());
        prescription.setDetails(new ArrayList<>());

        PrescriptionDetail detail = new PrescriptionDetail();
        detail.setPrescription(prescription);
        detail.setMedicine(medicine);
        detail.setQuantity(form.getQuantity());
        detail.setUsageNote(form.getUsageNote());
        prescription.getDetails().add(detail);

        prescriptionRepository.save(prescription);
        return "redirect:/prescriptions";
    }

    @GetMapping("/prescriptions/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Prescription prescription = prescriptionRepository.findById(id);
        if (prescription == null) {
            return "redirect:/prescriptions";
        }
        model.addAttribute("prescription", prescription);
        return "prescription-detail";
    }

    @GetMapping("/lazy-error-note")
    public String lazyErrorNote() {
        return "lazy-error-note";
    }

    private void addFormData(Model model) {
        model.addAttribute("patients", prescriptionRepository.findAllPatients());
        model.addAttribute("medicines", prescriptionRepository.findAllMedicines());
    }

    private String generatePrescriptionCode() {
        return "DT" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + System.currentTimeMillis() % 100000;
    }
}



package org.example.ss13_5.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrescriptionForm {
    @NotNull(message = "Vui long chon benh nhan")
    private Long patientId;

    private String diagnosis;

    @NotNull(message = "Vui long chon thuoc")
    private Long medicineId;

    @NotNull(message = "Vui long nhap so luong")
    @Min(value = 0, message = "So luong thuoc khong duoc am")
    private Integer quantity;

    private String usageNote;
}



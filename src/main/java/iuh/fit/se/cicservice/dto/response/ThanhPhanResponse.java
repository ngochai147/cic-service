package iuh.fit.se.cicservice.dto.response;

import lombok.*;

/** Một nhóm yếu tố trong bảng phân rã. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ThanhPhanResponse {
    private double diem;
    private double trongSo;
    private double dongGop;
}

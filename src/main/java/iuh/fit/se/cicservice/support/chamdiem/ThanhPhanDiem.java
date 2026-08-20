package iuh.fit.se.cicservice.support.chamdiem;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Điểm của một nhóm yếu tố.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThanhPhanDiem {
    /** điểm thành phần, thang 0–100 */
    private double diem;
    /** trọng số của nhóm */
    private double trongSo;
    /** {@code diem × trongSo} — phần nhóm này góp vào tổng 0–100 */
    private double dongGop;

    public static ThanhPhanDiem cua(double diem, double trongSo) {
        return new ThanhPhanDiem(diem, trongSo, diem * trongSo);
    }
}

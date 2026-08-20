package iuh.fit.se.cicservice.support.chamdiem;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Kết quả chấm điểm đầy đủ, giữ nguyên giá trị chưa làm tròn.
 *
 * <p>Việc làm tròn để hiển thị là chuyện của tầng DTO, không phải của bộ tính điểm.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KetQuaChamDiem {
    private ThanhPhanDiem lichSuTraNo;
    private ThanhPhanDiem duNoHienTai;
    private ThanhPhanDiem thoiGianQuanHe;
    private ThanhPhanDiem tinDungMoi;
    private ThanhPhanDiem coCauTinDung;
    /** tổng có trọng số, thang 0–100 */
    private double tongDiem;
    /** điểm cuối cùng đã giãn sang thang CIC và clamp */
    private int diemCic;
}

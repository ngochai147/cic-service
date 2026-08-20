package iuh.fit.se.cicservice.dto.response;

import lombok.*;

/**
 * Bảng phân rã 5 nhóm yếu tố, trả kèm khi {@code ?chiTiet=true}.
 *
 * <p>Tổng {@code dongGop} của 5 nhóm bằng {@code tongDiem} (sai số làm tròn ≤ 0,05).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PhanRaResponse {
    private ThanhPhanResponse lichSuTraNo;
    private ThanhPhanResponse duNoHienTai;
    private ThanhPhanResponse thoiGianQuanHe;
    private ThanhPhanResponse tinDungMoi;
    private ThanhPhanResponse coCauTinDung;
    private double tongDiem;
}

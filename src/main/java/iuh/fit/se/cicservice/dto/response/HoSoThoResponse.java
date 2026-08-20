package iuh.fit.se.cicservice.dto.response;

import lombok.*;

/**
 * Dữ liệu tín dụng thô phục vụ ML — 10 trường chọn lọc từ {@code HoSoTinDung}.
 *
 * <p>Trả kèm trong {@link DiemTinDungResponse} khi {@code ?chiTiet=true}.
 * Không chứa PII (tên, CCCD) — chỉ chỉ số tài chính.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class HoSoThoResponse {
    private int soLanTreHan24Thang;
    private int soThangTuLanTreGanNhat;     // -1 = chưa từng trễ
    private int soNgayTreDaiNhat;
    private Integer nhomNoCaoNhat;          // null = chưa có quan hệ tín dụng
    private long tongDuNo;                  // VND
    private long duNoTheTinDung;            // VND
    private long hanMucThe;                 // VND
    private int soLanTraCuu6Thang;
    private int soHopDongDangCo;
    private Integer soThangQuanHe;          // null = chưa có quan hệ tín dụng
}

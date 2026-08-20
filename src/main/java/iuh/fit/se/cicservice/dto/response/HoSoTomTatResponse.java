package iuh.fit.se.cicservice.dto.response;

import iuh.fit.se.cicservice.domain.HoSoTinDung;
import lombok.*;
import java.time.LocalDate;

/**
 * Một dòng trong danh sách hồ sơ.
 *
 * <p>Có kèm {@code diemCic} cho tiện hiển thị, nhưng endpoint danh sách <b>không</b> ghi
 * nhật ký tra cứu — nhật ký chỉ dành cho endpoint tra điểm, nếu không thì mỗi lần mở
 * danh sách sẽ đẻ ra hàng trăm dòng nhật ký rác.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class HoSoTomTatResponse {
    private String soCccd;
    private String hoTen;
    private int phienBan;
    private LocalDate hieuLucTu;
    private String tenKichBan;
    private Integer nhomNoCaoNhat;
    private long tongDuNo;
    private long tongHanMuc;
    private int soLanTreHan12Thang;
    private int soLanTreHan24Thang;
    /** -1 = chưa từng trễ hạn. Cần cột này để phân biệt "chưa từng trễ" với
     * "có trễ nhưng đã hơn 24 tháng", hai chuyện rất khác nhau khi đọc hồ sơ. */
    private int soThangTuLanTreGanNhat;
    private int diemCic;

    public static HoSoTomTatResponse cua(HoSoTinDung h, int diemCic) {
        return new HoSoTomTatResponse(
                h.getSoCccd(), h.getHoTen(), h.getPhienBan(), h.getHieuLucTu(),
                h.getTenKichBan(), h.getNhomNoCaoNhat(),
                h.getTongDuNo(), h.getTongHanMuc(),
                h.getSoLanTreHan12Thang(), h.getSoLanTreHan24Thang(),
                h.getSoThangTuLanTreGanNhat(), diemCic);
    }
}

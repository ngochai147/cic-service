package iuh.fit.se.cicservice.dto.response;

import iuh.fit.se.cicservice.domain.HoSoTinDung;
import lombok.*;
import java.time.LocalDate;

/** Hồ sơ tín dụng thô. Không chứa điểm — điểm là việc của endpoint tra cứu. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class HoSoResponse {
    private String soCccd;
    private int phienBan;
    private LocalDate hieuLucTu;
    private String hoTen;
    private String tenKichBan;
    private String ghiChu;
    private Integer nhomNoCaoNhat;
    private int soLanTreHan12Thang;
    private int soLanTreHan24Thang;
    private int soNgayTreDaiNhat;
    private int soThangTuLanTreGanNhat;
    private long tongDuNo;
    private long tongHanMuc;
    private long duNoTheTinDung;
    private long hanMucThe;
    private LocalDate ngayMoQuanHeDauTien;
    private int soLanTraCuu6Thang;
    private int soHopDongMoMoi6Thang;
    private int soHopDongDangCo;
    private int soLoaiSanPham;

    public static HoSoResponse cua(HoSoTinDung h) {
        return new HoSoResponse(
                h.getSoCccd(), h.getPhienBan(), h.getHieuLucTu(), h.getHoTen(),
                h.getTenKichBan(), h.getGhiChu(), h.getNhomNoCaoNhat(),
                h.getSoLanTreHan12Thang(), h.getSoLanTreHan24Thang(),
                h.getSoNgayTreDaiNhat(), h.getSoThangTuLanTreGanNhat(),
                h.getTongDuNo(), h.getTongHanMuc(), h.getDuNoTheTinDung(), h.getHanMucThe(),
                h.getNgayMoQuanHeDauTien(), h.getSoLanTraCuu6Thang(),
                h.getSoHopDongMoMoi6Thang(), h.getSoHopDongDangCo(), h.getSoLoaiSanPham());
    }
}

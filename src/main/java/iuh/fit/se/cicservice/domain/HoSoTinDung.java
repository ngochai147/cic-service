package iuh.fit.se.cicservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Một ảnh chụp hồ sơ tín dụng tại thời điểm {@code hieuLucTu}.
 *
 * <p>Bảng chỉ ghi thêm: không bao giờ UPDATE một dòng đã tồn tại. Mỗi thay đổi
 * là một {@code phienBan} mới của cùng {@code soCccd}.
 *
 * <p>Điểm tín dụng <b>không</b> nằm trong entity này — điểm là hàm của hồ sơ,
 * tính lại mỗi lần tra cứu.
 */
@Entity
@Table(
        name = "ho_so_tin_dung",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_ho_so_cccd_phien_ban",
                columnNames = {"so_cccd", "phien_ban"}
        ),
        indexes = @Index(name = "idx_ho_so_so_cccd", columnList = "so_cccd")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class HoSoTinDung {

    /** Chưa từng trễ hạn. */
    public static final int CHUA_TUNG_TRE_HAN = -1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "so_cccd", nullable = false, length = 12)
    private String soCccd;

    @Column(name = "phien_ban", nullable = false)
    private Integer phienBan;

    /**
     * Ngày tham chiếu của bản ghi. Bộ tính điểm dùng cột này làm "hôm nay",
     * nhờ đó điểm của một phiên bản là bất biến theo thời gian thực.
     */
    @Column(name = "hieu_luc_tu", nullable = false)
    private LocalDate hieuLucTu;

    @Column(name = "ho_ten", nullable = false, length = 120)
    private String hoTen;

    @Column(name = "ten_kich_ban", length = 120)
    private String tenKichBan;

    @Column(name = "ghi_chu", columnDefinition = "text")
    private String ghiChu;

    // ── Nhóm 1: Lịch sử trả nợ ───────────────────────────────────────────────

    /** {@code null} = chưa từng có quan hệ tín dụng. 1..5 theo phân loại nợ CIC. */
    @Column(name = "nhom_no_cao_nhat")
    private Integer nhomNoCaoNhat;

    @Column(name = "so_lan_tre_han_12_thang", nullable = false)
    private int soLanTreHan12Thang;

    @Column(name = "so_lan_tre_han_24_thang", nullable = false)
    private int soLanTreHan24Thang;

    @Column(name = "so_ngay_tre_dai_nhat", nullable = false)
    private int soNgayTreDaiNhat;

    /** {@link #CHUA_TUNG_TRE_HAN} = chưa từng trễ hạn. */
    @Column(name = "so_thang_tu_lan_tre_gan_nhat", nullable = false)
    private int soThangTuLanTreGanNhat;

    // ── Nhóm 2: Dư nợ hiện tại (VND) ─────────────────────────────────────────

    @Column(name = "tong_du_no", nullable = false)
    private long tongDuNo;

    @Column(name = "tong_han_muc", nullable = false)
    private long tongHanMuc;

    @Column(name = "du_no_the_tin_dung", nullable = false)
    private long duNoTheTinDung;

    @Column(name = "han_muc_the", nullable = false)
    private long hanMucThe;

    // ── Nhóm 3: Thời gian quan hệ tín dụng ───────────────────────────────────

    /** {@code null} = chưa từng có quan hệ tín dụng. */
    @Column(name = "ngay_mo_quan_he_dau_tien")
    private LocalDate ngayMoQuanHeDauTien;

    // ── Nhóm 4: Tín dụng mới ─────────────────────────────────────────────────

    @Column(name = "so_lan_tra_cuu_6_thang", nullable = false)
    private int soLanTraCuu6Thang;

    @Column(name = "so_hop_dong_mo_moi_6_thang", nullable = false)
    private int soHopDongMoMoi6Thang;

    // ── Nhóm 5: Cơ cấu tín dụng ──────────────────────────────────────────────

    @Column(name = "so_hop_dong_dang_co", nullable = false)
    private int soHopDongDangCo;

    @Column(name = "so_loai_san_pham", nullable = false)
    private int soLoaiSanPham;

    /** Chưa từng trễ hạn lần nào. */
    public boolean chuaTungTreHan() {
        return soThangTuLanTreGanNhat < 0;
    }

    /** Chưa từng có quan hệ tín dụng với bất kỳ tổ chức tín dụng nào. */
    public boolean chuaCoQuanHeTinDung() {
        return ngayMoQuanHeDauTien == null;
    }
}

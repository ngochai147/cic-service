package iuh.fit.se.cicservice.service.impl;

import iuh.fit.se.cicservice.domain.HoSoTinDung;
import iuh.fit.se.cicservice.dto.request.TaoHoSoRequest;
import iuh.fit.se.cicservice.dto.response.HoSoResponse;
import iuh.fit.se.cicservice.dto.response.HoSoTomTatResponse;
import iuh.fit.se.cicservice.dto.response.LichSuHoSoResponse;
import iuh.fit.se.cicservice.dto.response.TrangResponse;
import iuh.fit.se.cicservice.exception.DuLieuKhongHopLeException;
import iuh.fit.se.cicservice.repository.HoSoTinDungRepository;
import iuh.fit.se.cicservice.service.HoSoService;
import iuh.fit.se.cicservice.support.KiemTraCccd;
import iuh.fit.se.cicservice.support.chamdiem.BoTinhDiem;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Đọc và thêm phiên bản hồ sơ tín dụng.
 *
 * <p>Bảng chỉ ghi thêm: lớp này không có phương thức nào sửa hay xoá bản ghi cũ.
 */
@Service
@RequiredArgsConstructor
public class HoSoServiceImpl implements HoSoService {

    /** Họ tên gán cho hồ sơ tự dựng khi tra một CCCD chưa có trong dữ liệu. */
    public static final String HO_TEN_CHUA_RO = "Chưa có thông tin";
    public static final String KICH_BAN_HO_SO_MOI = "Hồ sơ tín dụng mới";

    /** Trần kích thước trang, chặn một request kéo cả bảng về. */
    public static final int KICH_THUOC_TRANG_TOI_DA = 200;

    private final HoSoTinDungRepository hoSoRepo;
    private final BoTinhDiem boTinhDiem;
    private final Clock clock;

    /**
     * Danh sách phiên bản hiện hành của mọi CCCD, có lọc và phân trang.
     *
     * <p>Kèm điểm cho tiện hiển thị nhưng <b>không ghi nhật ký</b>: nhật ký dành cho lượt
     * tra cứu thật của một CCCD, nếu ghi ở đây thì mỗi lần mở danh sách sẽ đẻ ra hàng trăm
     * dòng rác.
     *
     * @param tuKhoa khớp một phần với số CCCD hoặc họ tên, không phân biệt hoa thường
     * @param nhomNo lọc theo nhóm nợ 1..5, {@code null} = mọi nhóm
     */
    @Override
    @Transactional(readOnly = true)
    public TrangResponse<HoSoTomTatResponse> timDanhSach(String tuKhoa, Integer nhomNo,
                                                         int trang, int kichThuoc) {
        if (nhomNo != null && (nhomNo < 1 || nhomNo > 5)) {
            throw new DuLieuKhongHopLeException(
                    "nhomNo phải nằm trong [1, 5], nhận được: " + nhomNo);
        }

        String mau = (tuKhoa == null || tuKhoa.isBlank())
                ? null
                : "%" + tuKhoa.trim().toLowerCase() + "%";

        Pageable phanTrang = PageRequest.of(
                Math.max(0, trang),
                Math.min(KICH_THUOC_TRANG_TOI_DA, Math.max(1, kichThuoc)),
                Sort.by(Sort.Direction.ASC, "soCccd"));

        return TrangResponse.cua(
                hoSoRepo.timPhienBanMoiNhat(mau, nhomNo, phanTrang),
                hoSo -> HoSoTomTatResponse.cua(hoSo, boTinhDiem.tinh(hoSo).getDiemCic()));
    }

    /**
     * Hồ sơ thô, phiên bản mới nhất.
     *
     * <p>CCCD chưa có trong dữ liệu vẫn trả kết quả — nhất quán với endpoint tra cứu.
     * Khi đó thân phản hồi là hồ sơ tín dụng mới mà hệ thống <b>sẽ</b> dùng, và ghi rõ
     * trong {@code ghiChu} rằng nó chưa được lưu.
     */
    @Override
    @Transactional(readOnly = true)
    public HoSoResponse xemHoSo(String soCccd) {
        String cccd = KiemTraCccd.chuanHoa(soCccd);
        HoSoTinDung hoSo = hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(cccd)
                .orElseGet(() -> {
                    HoSoTinDung moi = dungHoSoMoi(cccd);
                    moi.setGhiChu("CCCD chưa có trong dữ liệu. Đây là hồ sơ tín dụng mới "
                            + "mà hệ thống sẽ dùng, chưa được lưu");
                    return moi;
                });
        return HoSoResponse.cua(hoSo);
    }

    /** Toàn bộ phiên bản của một CCCD, cũ đến mới. CCCD chưa có thì trả danh sách rỗng. */
    @Override
    @Transactional(readOnly = true)
    public LichSuHoSoResponse xemLichSu(String soCccd) {
        String cccd = KiemTraCccd.chuanHoa(soCccd);
        List<HoSoResponse> phienBan = hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(cccd).stream()
                .map(HoSoResponse::cua)
                .toList();
        return new LichSuHoSoResponse(cccd, phienBan.size(), phienBan);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HoSoTinDung> layPhienBanMoiNhat(String soCccd) {
        return hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(KiemTraCccd.chuanHoa(soCccd));
    }

    /**
     * Thêm một phiên bản mới cho một CCCD: {@code phienBan = max + 1}; không dòng cũ nào
     * bị ghi đè.
     */
    @Override
    @Transactional
    public HoSoResponse taoPhienBanMoi(TaoHoSoRequest yeuCau) {
        String soCccd = KiemTraCccd.chuanHoa(yeuCau.getSoCccd());
        LocalDate hieuLucTu = yeuCau.getHieuLucTu() != null
                ? yeuCau.getHieuLucTu()
                : LocalDate.now(clock);

        HoSoTinDung hoSo = HoSoTinDung.builder()
                .soCccd(soCccd)
                .phienBan(hoSoRepo.findMaxPhienBanBySoCccd(soCccd).orElse(0) + 1)
                .hieuLucTu(hieuLucTu)
                .hoTen(yeuCau.getHoTen())
                .tenKichBan(yeuCau.getTenKichBan())
                .ghiChu(yeuCau.getGhiChu())
                .nhomNoCaoNhat(yeuCau.getNhomNoCaoNhat())
                .soLanTreHan12Thang(yeuCau.getSoLanTreHan12Thang())
                .soLanTreHan24Thang(yeuCau.getSoLanTreHan24Thang())
                .soNgayTreDaiNhat(yeuCau.getSoNgayTreDaiNhat())
                .soThangTuLanTreGanNhat(yeuCau.getSoThangTuLanTreGanNhat())
                .tongDuNo(yeuCau.getTongDuNo())
                .tongHanMuc(yeuCau.getTongHanMuc())
                .duNoTheTinDung(yeuCau.getDuNoTheTinDung())
                .hanMucThe(yeuCau.getHanMucThe())
                .ngayMoQuanHeDauTien(yeuCau.getNgayMoQuanHeDauTien())
                .soLanTraCuu6Thang(yeuCau.getSoLanTraCuu6Thang())
                .soHopDongMoMoi6Thang(yeuCau.getSoHopDongMoMoi6Thang())
                .soHopDongDangCo(yeuCau.getSoHopDongDangCo())
                .soLoaiSanPham(yeuCau.getSoLoaiSanPham())
                .build();

        kiemTraRangBuocNghiepVu(hoSo);
        return HoSoResponse.cua(hoSoRepo.save(hoSo));
    }

    /**
     * Dựng hồ sơ tín dụng mới cho một CCCD chưa có trong dữ liệu - nhánh "không tìm thấy"
     * của luồng tra cứu. Không đánh dấu gì đặc biệt: về sau nó là hồ sơ bình thường như
     * mọi hồ sơ khác, chỉ là mọi số đếm bằng 0 và hai cột nullable để trống.
     *
     * <p>Hai cột {@code null} chính là thứ phân biệt "chưa có quan hệ tín dụng" với
     * "nhóm 1, sạch nợ" - nên hồ sơ mới nhận điểm nền chứ không nhận điểm tuyệt đối.
     */
    @Override
    public HoSoTinDung dungHoSoMoi(String soCccd) {
        return HoSoTinDung.builder()
                .soCccd(soCccd)
                .phienBan(1)
                .hieuLucTu(LocalDate.now(clock))
                .hoTen(HO_TEN_CHUA_RO)
                .tenKichBan(KICH_BAN_HO_SO_MOI)
                .ghiChu("Tự dựng khi tra cứu lần đầu, CCCD chưa có trong dữ liệu")
                .nhomNoCaoNhat(null)
                .soLanTreHan12Thang(0)
                .soLanTreHan24Thang(0)
                .soNgayTreDaiNhat(0)
                .soThangTuLanTreGanNhat(HoSoTinDung.CHUA_TUNG_TRE_HAN)
                .tongDuNo(0)
                .tongHanMuc(0)
                .duNoTheTinDung(0)
                .hanMucThe(0)
                .ngayMoQuanHeDauTien(null)
                .soLanTraCuu6Thang(0)
                .soHopDongMoMoi6Thang(0)
                .soHopDongDangCo(0)
                .soLoaiSanPham(0)
                .build();
    }

    // -- Sáu ràng buộc nghiệp vụ ----------------------------------------------

    /**
     * Kiểm ở tầng service, song song với CHECK constraint ở tầng DB. Trùng lặp là có chủ ý:
     * DB chặn mọi đường ghi kể cả script nạp tay, còn tầng này cho được thông điệp nói rõ
     * trường nào mâu thuẫn với trường nào.
     */
    void kiemTraRangBuocNghiepVu(HoSoTinDung h) {
        if (h.getNhomNoCaoNhat() != null
                && (h.getNhomNoCaoNhat() < 1 || h.getNhomNoCaoNhat() > 5)) {
            throw new DuLieuKhongHopLeException(
                    "nhomNoCaoNhat phải nằm trong [1, 5] hoặc để null, nhận được: "
                            + h.getNhomNoCaoNhat());
        }
        if (h.getTongDuNo() > h.getTongHanMuc()) {
            throw new DuLieuKhongHopLeException("tongDuNo (" + h.getTongDuNo()
                    + ") không được vượt tongHanMuc (" + h.getTongHanMuc() + ")");
        }
        if (h.getDuNoTheTinDung() > h.getHanMucThe()) {
            throw new DuLieuKhongHopLeException("duNoTheTinDung (" + h.getDuNoTheTinDung()
                    + ") không được vượt hanMucThe (" + h.getHanMucThe() + ")");
        }
        if (h.getNgayMoQuanHeDauTien() != null
                && h.getNgayMoQuanHeDauTien().isAfter(h.getHieuLucTu())) {
            throw new DuLieuKhongHopLeException("ngayMoQuanHeDauTien ("
                    + h.getNgayMoQuanHeDauTien() + ") không được sau hieuLucTu ("
                    + h.getHieuLucTu() + ")");
        }
        if (h.getNhomNoCaoNhat() != null && h.getNhomNoCaoNhat() >= 2
                && h.getSoThangTuLanTreGanNhat() < 0) {
            throw new DuLieuKhongHopLeException("nhomNoCaoNhat = " + h.getNhomNoCaoNhat()
                    + " nhưng soThangTuLanTreGanNhat = -1: hồ sơ không thể vừa có nợ nhóm "
                    + h.getNhomNoCaoNhat() + " vừa chưa từng trễ hạn");
        }
        if (h.getSoLanTreHan12Thang() > h.getSoLanTreHan24Thang()) {
            throw new DuLieuKhongHopLeException("soLanTreHan12Thang ("
                    + h.getSoLanTreHan12Thang() + ") không được vượt soLanTreHan24Thang ("
                    + h.getSoLanTreHan24Thang() + ")");
        }
    }
}

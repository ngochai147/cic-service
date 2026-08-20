package iuh.fit.se.cicservice.hotro;

import iuh.fit.se.cicservice.entity.HoSoTinDung;

import java.time.LocalDate;

/**
 * Dựng hồ sơ mẫu cho test.
 *
 * <p>Mọi mẫu neo vào {@link #NGAY_THAM_CHIEU} cố định, không dùng {@code LocalDate.now()}
 * — test cũng phải tất định như bộ tính điểm.
 */
public final class MauHoSo {

    public static final LocalDate NGAY_THAM_CHIEU = LocalDate.of(2026, 8, 7);

    private MauHoSo() {
    }

    /** Hồ sơ sạch tuyệt đối: nhóm 1, chưa từng trễ, dùng 10% hạn mức, 10 năm lịch sử. */
    public static HoSoTinDung.HoSoTinDungBuilder sach() {
        return HoSoTinDung.builder()
                .soCccd("000000000001")
                .phienBan(1)
                .hieuLucTu(NGAY_THAM_CHIEU)
                .hoTen("Hồ Sơ Sạch")
                .nhomNoCaoNhat(1)
                .soLanTreHan12Thang(0)
                .soLanTreHan24Thang(0)
                .soNgayTreDaiNhat(0)
                .soThangTuLanTreGanNhat(HoSoTinDung.CHUA_TUNG_TRE_HAN)
                .tongDuNo(100_000_000L)
                .tongHanMuc(1_000_000_000L)
                .duNoTheTinDung(10_000_000L)
                .hanMucThe(100_000_000L)
                .ngayMoQuanHeDauTien(truocDay(10.0))
                .soLanTraCuu6Thang(0)
                .soHopDongMoMoi6Thang(0)
                .soHopDongDangCo(3)
                .soLoaiSanPham(3);
    }

    /** Hồ sơ tín dụng mới: hai cột nullable để trống, mọi số đếm bằng 0. */
    public static HoSoTinDung.HoSoTinDungBuilder moi() {
        return HoSoTinDung.builder()
                .soCccd("000000000002")
                .phienBan(1)
                .hieuLucTu(NGAY_THAM_CHIEU)
                .hoTen("Hồ Sơ Mới")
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
                .soLoaiSanPham(0);
    }

    /** Ngày cách {@link #NGAY_THAM_CHIEU} đúng {@code soNam} năm về trước. */
    public static LocalDate truocDay(double soNam) {
        return NGAY_THAM_CHIEU.minusDays(Math.round(soNam * 365.25));
    }

    /** Ngày cách {@link #NGAY_THAM_CHIEU} đúng {@code soThang} tháng về trước. */
    public static LocalDate truocDayThang(int soThang) {
        return NGAY_THAM_CHIEU.minusMonths(soThang);
    }
}

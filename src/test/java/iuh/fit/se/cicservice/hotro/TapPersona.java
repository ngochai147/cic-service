package iuh.fit.se.cicservice.hotro;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import iuh.fit.se.cicservice.entity.HoSoTinDung;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Đọc bộ persona từ {@code src/test/resources/persona.json}.
 *
 * <p>File đó do {@code tools/sinh_du_lieu_seed.py} sinh ra cùng lúc với
 * {@code V2__seed_ho_so_tin_dung.sql}. Nhờ vậy dữ liệu test và dữ liệu seed không thể lệch
 * nhau — sửa một persona rồi chạy lại script là cả hai phía cập nhật cùng lúc.
 */
public final class TapPersona {

    private static final String DUONG_DAN = "/persona.json";

    private TapPersona() {
    }

    public static List<Persona> doc() {
        return docTepTin().persona();
    }

    public static Persona hoSoDemo() {
        return docTepTin().hoSoDemo();
    }

    private static TepPersona docTepTin() {
        // Jackson 3 (tools.jackson) đi kèm Spring Boot 4 đã hỗ trợ java.time sẵn,
        // không cần đăng ký JavaTimeModule như Jackson 2.
        JsonMapper mapper = JsonMapper.builder().build();
        try (InputStream in = TapPersona.class.getResourceAsStream(DUONG_DAN)) {
            if (in == null) {
                throw new IllegalStateException("Không thấy " + DUONG_DAN
                        + " trên classpath. Chạy: python tools/sinh_du_lieu_seed.py");
            }
            return mapper.readValue(in, TepPersona.class);
        } catch (IOException ex) {
            throw new UncheckedIOException("Không đọc được " + DUONG_DAN, ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TepPersona(LocalDate ngayThamChieu, List<Persona> persona, Persona hoSoDemo) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Persona(
            String soCccd,
            int phienBan,
            LocalDate hieuLucTu,
            String hoTen,
            String tenKichBan,
            String ghiChu,
            Integer nhomNoCaoNhat,
            int soLanTreHan12Thang,
            int soLanTreHan24Thang,
            int soNgayTreDaiNhat,
            int soThangTuLanTreGanNhat,
            long tongDuNo,
            long tongHanMuc,
            long duNoTheTinDung,
            long hanMucThe,
            LocalDate ngayMoQuanHeDauTien,
            int soLanTraCuu6Thang,
            int soHopDongMoMoi6Thang,
            int soHopDongDangCo,
            int soLoaiSanPham,
            Integer diemToiThieuKyVong,
            Integer diemToiDaKyVong
    ) {

        public HoSoTinDung thanhHoSo() {
            return HoSoTinDung.builder()
                    .soCccd(soCccd)
                    .phienBan(phienBan)
                    .hieuLucTu(hieuLucTu)
                    .hoTen(hoTen)
                    .tenKichBan(tenKichBan)
                    .ghiChu(ghiChu)
                    .nhomNoCaoNhat(nhomNoCaoNhat)
                    .soLanTreHan12Thang(soLanTreHan12Thang)
                    .soLanTreHan24Thang(soLanTreHan24Thang)
                    .soNgayTreDaiNhat(soNgayTreDaiNhat)
                    .soThangTuLanTreGanNhat(soThangTuLanTreGanNhat)
                    .tongDuNo(tongDuNo)
                    .tongHanMuc(tongHanMuc)
                    .duNoTheTinDung(duNoTheTinDung)
                    .hanMucThe(hanMucThe)
                    .ngayMoQuanHeDauTien(ngayMoQuanHeDauTien)
                    .soLanTraCuu6Thang(soLanTraCuu6Thang)
                    .soHopDongMoMoi6Thang(soHopDongMoMoi6Thang)
                    .soHopDongDangCo(soHopDongDangCo)
                    .soLoaiSanPham(soLoaiSanPham)
                    .build();
        }

        /** Nhãn dùng cho tên test hiển thị trong báo cáo. */
        public String nhan() {
            return tenKichBan + " (" + soCccd + ")";
        }
    }
}

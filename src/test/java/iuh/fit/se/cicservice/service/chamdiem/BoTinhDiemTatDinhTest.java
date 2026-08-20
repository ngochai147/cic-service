package iuh.fit.se.cicservice.service.chamdiem;

import iuh.fit.se.cicservice.config.NapThamSo;
import iuh.fit.se.cicservice.config.ThamSoChamDiem;
import iuh.fit.se.cicservice.entity.HoSoTinDung;
import iuh.fit.se.cicservice.hotro.MauHoSo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bước 3.9 — tính tất định, chặn bằng kiểu dữ liệu chứ không bằng kỷ luật.
 *
 * <p>Ba tầng bảo vệ, từ chặt nhất đến mềm nhất:
 * <ol>
 *   <li>Constructor của {@link BoTinhDiem} không nhận tham số thời gian nào</li>
 *   <li>Mã nguồn cả package {@code service.chamdiem} không hề nhắc đến thời gian thực</li>
 *   <li>Gọi 100 lần cho ra 100 kết quả giống hệt</li>
 * </ol>
 */
class BoTinhDiemTatDinhTest {

    /** Những kiểu mà chỉ cần xuất hiện trong constructor là đủ phá tính tất định. */
    private static final List<Class<?>> KIEU_THOI_GIAN = List.of(
            Clock.class, LocalDate.class, LocalDateTime.class, OffsetDateTime.class,
            ZonedDateTime.class, Instant.class);

    private BoTinhDiem boTinhDiem;

    @BeforeEach
    void chuanBi() {
        boTinhDiem = new BoTinhDiem(NapThamSo.tuApplicationYml());
    }

    @Test
    @DisplayName("BoTinhDiem chỉ nhận đúng một tham số: ThamSoChamDiem")
    void constructorChiNhanThamSoChamDiem() {
        Constructor<?>[] constructor = BoTinhDiem.class.getDeclaredConstructors();

        assertThat(constructor)
                .as("Chỉ nên có một constructor, để không có đường nào lách vào")
                .hasSize(1);
        assertThat(constructor[0].getParameterTypes())
                .containsExactly(ThamSoChamDiem.class);
    }

    @Test
    @DisplayName("Constructor không nhận bất kỳ kiểu thời gian nào")
    void constructorKhongNhanKieuThoiGian() {
        for (Constructor<?> c : BoTinhDiem.class.getDeclaredConstructors()) {
            assertThat(List.of(c.getParameterTypes()))
                    .as("Constructor của BoTinhDiem")
                    .doesNotContainAnyElementsOf(KIEU_THOI_GIAN);
        }
    }

    @Test
    @DisplayName("Mã nguồn package service.chamdiem không nhắc đến thời gian thực")
    void maNguonKhongNhacDenThoiGianThuc() {
        Path gocPackage = Path.of("src/main/java/iuh/fit/se/cicservice/service/chamdiem");
        assertThat(gocPackage).exists();

        List<String> cumTuCam = List.of(
                "LocalDate.now", "LocalDateTime.now", "OffsetDateTime.now",
                "ZonedDateTime.now", "Instant.now", "System.currentTimeMillis",
                "java.time.Clock", "Clock ");

        try (Stream<Path> tep = Files.list(gocPackage)) {
            tep.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                String maLenh = boComment(docTep(p));
                for (String cumTu : cumTuCam) {
                    assertThat(maLenh)
                            .as("%s không được nhắc đến \"%s\" — xem bước 3.9",
                                    p.getFileName(), cumTu)
                            .doesNotContain(cumTu);
                }
            });
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /**
     * Bỏ javadoc và comment trước khi quét.
     *
     * <p>Cần thiết vì chính javadoc của {@code BoTinhDiem} có nhắc {@code LocalDate.now()}
     * để giải thích vì sao không được viết nó. Quét cả comment thì test sẽ đỏ vì tài liệu
     * của mình, chứ không vì mã lệnh.
     */
    private static String boComment(String nguon) {
        return nguon
                .replaceAll("(?s)/\\*.*?\\*/", "")
                .replaceAll("(?m)//.*$", "");
    }

    @Test
    @DisplayName("Gọi 100 lần trên cùng hồ sơ cho ra 100 kết quả giống hệt")
    void goi100LanRa100KetQuaGiongHet() {
        HoSoTinDung hoSo = MauHoSo.sach()
                .nhomNoCaoNhat(3)
                .soLanTreHan12Thang(1).soLanTreHan24Thang(2)
                .soNgayTreDaiNhat(95).soThangTuLanTreGanNhat(18)
                .build();

        KetQuaChamDiem dauTien = boTinhDiem.tinh(hoSo);

        for (int lan = 2; lan <= 100; lan++) {
            KetQuaChamDiem lanNay = boTinhDiem.tinh(hoSo);
            assertThat(lanNay)
                    .as("lần gọi thứ %d", lan)
                    .isEqualTo(dauTien);
        }
    }

    @Test
    @DisplayName("Hai instance BoTinhDiem độc lập cho cùng kết quả")
    void haiInstanceChoCungKetQua() {
        BoTinhDiem khac = new BoTinhDiem(NapThamSo.tuApplicationYml());
        HoSoTinDung hoSo = MauHoSo.sach().build();

        assertThat(khac.tinh(hoSo)).isEqualTo(boTinhDiem.tinh(hoSo));
    }

    @Test
    @DisplayName("Cùng hồ sơ nhưng hieuLucTu tiến lên thì điểm thay đổi — và CHỈ vì cột đó")
    void chiHieuLucTuMoiLamDoiDiem() {
        HoSoTinDung nam2026 = MauHoSo.sach().build();
        HoSoTinDung nam2031 = MauHoSo.sach()
                .hieuLucTu(MauHoSo.NGAY_THAM_CHIEU.plusYears(5))
                .build();

        // Lịch sử tín dụng đã bão hoà ở 7 năm mà mẫu sạch có 10 năm, nên cùng điểm.
        assertThat(boTinhDiem.tinh(nam2031).diemCic())
                .isEqualTo(boTinhDiem.tinh(nam2026).diemCic());

        // Còn hồ sơ chưa bão hoà thì hieuLucTu muộn hơn cho điểm cao hơn.
        HoSoTinDung ngan2026 = MauHoSo.sach()
                .ngayMoQuanHeDauTien(MauHoSo.truocDay(1.0)).build();
        HoSoTinDung ngan2031 = MauHoSo.sach()
                .hieuLucTu(MauHoSo.NGAY_THAM_CHIEU.plusYears(5))
                .ngayMoQuanHeDauTien(MauHoSo.truocDay(1.0)).build();

        assertThat(boTinhDiem.tinh(ngan2031).diemCic())
                .isGreaterThan(boTinhDiem.tinh(ngan2026).diemCic());
    }

    private static String docTep(Path p) {
        try {
            return Files.readString(p, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}

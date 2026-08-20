package iuh.fit.se.cicservice.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/** Bước 3.1 — cấu hình sai thì service phải chết lúc khởi động. */
class ThamSoChamDiemTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
            .withUserConfiguration(CauHinhChung.class);

    @Test
    @DisplayName("Nạp được cấu hình thật từ application.yml của main")
    void napDuocCauHinhThat() {
        ThamSoChamDiem thamSo = NapThamSo.tuApplicationYml();

        assertThat(thamSo.getTrongSo().tong()).isCloseTo(1.0, org.assertj.core.data.Offset.offset(1e-9));
        assertThat(thamSo.getTrongSo().getLichSuTraNo()).isEqualTo(0.35);
        assertThat(thamSo.getTrongSo().getDuNoHienTai()).isEqualTo(0.30);
        assertThat(thamSo.getTrongSo().getThoiGianQuanHe()).isEqualTo(0.15);
        assertThat(thamSo.getTrongSo().getTinDungMoi()).isEqualTo(0.10);
        assertThat(thamSo.getTrongSo().getCoCauTinDung()).isEqualTo(0.10);

        assertThat(thamSo.getThang().getDiemToiThieu()).isEqualTo(150);
        assertThat(thamSo.getThang().getDiemToiDa()).isEqualTo(750);
        assertThat(thamSo.getLichSuTraNo().getMocTheoNhomNo()).hasSize(5);
        assertThat(thamSo.getDuNo().getMoc()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(thamSo.getThoiGianQuanHe().getMoc()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("Cấu hình mặc định hợp lệ thì context khởi động được")
    void cauHinhMacDinhKhoiDongDuoc() {
        runner.run(ctx -> assertThat(ctx).hasNotFailed().hasSingleBean(ThamSoChamDiem.class));
    }

    @Test
    @DisplayName("Tổng trọng số khác 1.0 thì context KHÔNG khởi động được")
    void tongTrongSoKhacMotThiKhongKhoiDongDuoc() {
        runner.withPropertyValues("cic.cham-diem.trong-so.lich-su-tra-no=0.50")
                .run(ctx -> assertThat(ctx).hasFailed()
                        .getFailure()
                        .rootCause()
                        .hasMessageContaining("tổng 5 trọng số phải bằng 1.0"));
    }

    @Test
    @DisplayName("Thang điểm đảo ngược thì context KHÔNG khởi động được")
    void thangDiemDaoNguocThiKhongKhoiDongDuoc() {
        runner.withPropertyValues(
                        "cic.cham-diem.thang.diem-toi-thieu=750",
                        "cic.cham-diem.thang.diem-toi-da=150")
                .run(ctx -> assertThat(ctx).hasFailed()
                        .getFailure()
                        .rootCause()
                        .hasMessageContaining("diem-toi-thieu phải nhỏ hơn diem-toi-da"));
    }

    @Test
    @DisplayName("Mốc nội suy không tăng dần thì context KHÔNG khởi động được")
    void mocKhongTangDanThiKhongKhoiDongDuoc() {
        runner.withPropertyValues(
                        "cic.cham-diem.du-no.moc[0].x=0.5",
                        "cic.cham-diem.du-no.moc[0].y=100",
                        "cic.cham-diem.du-no.moc[1].x=0.2",
                        "cic.cham-diem.du-no.moc[1].y=0")
                .run(ctx -> assertThat(ctx).hasFailed()
                        .getFailure()
                        .rootCause()
                        .hasMessageContaining("trục x phải tăng dần"));
    }

    @Test
    @DisplayName("Thiếu mốc nhóm nợ thì context KHÔNG khởi động được")
    void thieuMocNhomNoThiKhongKhoiDongDuoc() {
        runner.withPropertyValues(
                        "cic.cham-diem.lich-su-tra-no.moc-theo-nhom-no[0]=100",
                        "cic.cham-diem.lich-su-tra-no.moc-theo-nhom-no[1]=50")
                .run(ctx -> assertThat(ctx).hasFailed()
                        .getFailure()
                        .rootCause()
                        .hasMessageContaining("phải có đúng 5 phần tử"));
    }
}

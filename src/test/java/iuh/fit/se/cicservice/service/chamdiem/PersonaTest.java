package iuh.fit.se.cicservice.service.chamdiem;

import iuh.fit.se.cicservice.config.NapThamSo;
import iuh.fit.se.cicservice.hotro.MauHoSo;
import iuh.fit.se.cicservice.hotro.TapPersona;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bước 4.2 và 4.4 — mỗi persona phải rơi đúng dải điểm kỳ vọng.
 *
 * <p>Dữ liệu và dải kỳ vọng đọc từ {@code persona.json}, cùng nguồn với
 * {@code V2__seed_ho_so_tin_dung.sql}. Tham số chấm điểm đọc từ {@code application.yml}
 * của main. Nghĩa là test này khẳng định đúng bộ ngưỡng production chấm đúng bộ dữ liệu
 * seed production.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PersonaTest {

    /** Ràng buộc cứng của giai đoạn 0: hồ sơ tín dụng mới không được dưới mốc này. */
    private static final int SAN_HO_SO_MOI = 431;

    private BoTinhDiem boTinhDiem;

    @BeforeEach
    void chuanBi() {
        boTinhDiem = new BoTinhDiem(NapThamSo.tuApplicationYml());
    }

    @TestFactory
    @DisplayName("Mỗi persona rơi đúng dải điểm kỳ vọng")
    Stream<DynamicTest> moiPersonaRoiDungDai() {
        BoTinhDiem bo = new BoTinhDiem(NapThamSo.tuApplicationYml());

        return TapPersona.doc().stream().map(p -> DynamicTest.dynamicTest(
                p.nhan(),
                () -> {
                    int diem = bo.tinh(p.thanhHoSo()).diemCic();
                    assertThat(diem)
                            .as("%s — kỳ vọng %d..%d", p.nhan(),
                                    p.diemToiThieuKyVong(), p.diemToiDaKyVong())
                            .isBetween(p.diemToiThieuKyVong(), p.diemToiDaKyVong());
                }));
    }

    @Test
    @DisplayName("Hồ sơ tín dụng mới đạt ràng buộc cứng >= 431")
    void hoSoMoiDatSan() {
        int diem = boTinhDiem.tinh(MauHoSo.moi().build()).diemCic();

        assertThat(diem)
                .as("Điểm hồ sơ tín dụng mới — ràng buộc cứng của giai đoạn 0")
                .isGreaterThanOrEqualTo(SAN_HO_SO_MOI);
    }

    @Test
    @DisplayName("Thứ tự điểm giữa các persona đúng như thứ tự chất lượng hồ sơ")
    void thuTuDiemDungThuTuChatLuong() {
        List<TapPersona.Persona> persona = TapPersona.doc();

        // Xuất sắc > tốt > đã hồi phục > khá > gần hết hạn mức > nợ nhóm 3 > nhóm 4 > nhóm 5
        assertGiam(persona, "079081000001", "001185000002");   // xuất sắc  > tốt
        assertGiam(persona, "001185000002", "064087000007");   // tốt       > đã hồi phục
        assertGiam(persona, "064087000007", "048092000003");   // hồi phục  > khá
        assertGiam(persona, "048092000003", "079188000004");   // khá       > gần hết hạn mức
        assertGiam(persona, "079188000004", "040190000008");   // gần hết HM > nợ nhóm 3
        assertGiam(persona, "040190000008", "038086000009");   // nhóm 3    > nhóm 4
        assertGiam(persona, "038086000009", "089182000010");   // nhóm 4    > nhóm 5
    }

    @Test
    @DisplayName("Bốn persona sạch nợ vẫn có thể điểm thấp — bằng chứng có mô hình thật")
    void nguoiSachNoVanCoTheDiemThap() {
        List<TapPersona.Persona> persona = TapPersona.doc();

        // Cả bốn đều nhóm 1, chưa từng trễ hạn, vậy mà không ai chạm 700.
        List<String> sachNoNhungKhongCao = List.of(
                "079188000004",   // dùng 95% hạn mức
                "074095000005",   // vay dồn dập
                "056100000006");  // lịch sử chỉ 8 tháng

        for (String cccd : sachNoNhungKhongCao) {
            TapPersona.Persona p = tim(persona, cccd);
            assertThat(p.nhomNoCaoNhat()).as("%s phải là nhóm 1", p.nhan()).isEqualTo(1);
            assertThat(p.soThangTuLanTreGanNhat()).as("%s chưa từng trễ", p.nhan()).isEqualTo(-1);
            assertThat(boTinhDiem.tinh(p.thanhHoSo()).diemCic())
                    .as("%s — sạch nợ nhưng vẫn dưới 700", p.nhan())
                    .isLessThan(700);
        }
    }

    @Test
    @DisplayName("Bảng điểm thực tế của toàn bộ persona — in ra để đưa vào báo cáo")
    void inBangDiem() {
        List<String> dong = new ArrayList<>();
        dong.add(String.format("%-34s %-14s %6s  %s",
                "Kịch bản", "CCCD", "Điểm", "Dải kỳ vọng"));

        for (TapPersona.Persona p : TapPersona.doc()) {
            KetQuaChamDiem k = boTinhDiem.tinh(p.thanhHoSo());
            dong.add(String.format("%-34s %-14s %6d  %d-%d",
                    p.tenKichBan(), p.soCccd(), k.diemCic(),
                    p.diemToiThieuKyVong(), p.diemToiDaKyVong()));
        }

        TapPersona.Persona demo = TapPersona.hoSoDemo();
        dong.add(String.format("%-34s %-14s %6d  %s", demo.tenKichBan(), demo.soCccd(),
                boTinhDiem.tinh(demo.thanhHoSo()).diemCic(), "(hồ sơ demo)"));
        dong.add(String.format("%-34s %-14s %6d  >= %d", "Hồ sơ tín dụng mới", "(CCCD lạ)",
                boTinhDiem.tinh(MauHoSo.moi().build()).diemCic(), SAN_HO_SO_MOI));

        System.out.println(String.join(System.lineSeparator(), dong));
        assertThat(dong).hasSize(13);
    }

    private void assertGiam(List<TapPersona.Persona> persona, String cccdCao, String cccdThap) {
        TapPersona.Persona cao = tim(persona, cccdCao);
        TapPersona.Persona thap = tim(persona, cccdThap);

        assertThat(boTinhDiem.tinh(cao.thanhHoSo()).diemCic())
                .as("%s phải cao điểm hơn %s", cao.nhan(), thap.nhan())
                .isGreaterThan(boTinhDiem.tinh(thap.thanhHoSo()).diemCic());
    }

    private static TapPersona.Persona tim(List<TapPersona.Persona> persona, String soCccd) {
        return persona.stream()
                .filter(p -> p.soCccd().equals(soCccd))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Không thấy persona " + soCccd));
    }
}

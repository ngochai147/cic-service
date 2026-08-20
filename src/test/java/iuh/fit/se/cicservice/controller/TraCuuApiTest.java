package iuh.fit.se.cicservice.controller;

import iuh.fit.se.cicservice.entity.HoSoTinDung;
import iuh.fit.se.cicservice.hotro.TapPersona;
import iuh.fit.se.cicservice.repository.HoSoTinDungRepository;
import iuh.fit.se.cicservice.repository.NhatKyTraCuuRepository;
import iuh.fit.se.cicservice.service.chamdiem.BoTinhDiem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiểm chứng giai đoạn 5 (API tra cứu) và giai đoạn 6 (hồ sơ mới và nhật ký).
 *
 * <p>Chạy trên context thật với H2 nên các bất biến về số dòng trong bảng là bất biến
 * thật, không phải mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TraCuuApiTest {

    private static final String CCCD_LA = "079203007777";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HoSoTinDungRepository hoSoRepo;

    @Autowired
    private NhatKyTraCuuRepository nhatKyRepo;

    @Autowired
    private BoTinhDiem boTinhDiem;

    @BeforeEach
    void napPersonaVaoDb() {
        nhatKyRepo.deleteAll();
        hoSoRepo.deleteAll();
        hoSoRepo.saveAll(TapPersona.doc().stream()
                .map(TapPersona.Persona::thanhHoSo)
                .toList());
        hoSoRepo.flush();
    }

    // ── Giai đoạn 5 ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("CCCD persona trả 200, đúng schema, điểm khớp giai đoạn 4")
    void personaTra200DungSchema() throws Exception {
        for (TapPersona.Persona p : TapPersona.doc()) {
            int diemKyVong = boTinhDiem.tinh(p.thanhHoSo()).diemCic();

            mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", p.soCccd()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.soCccd").value(p.soCccd()))
                    .andExpect(jsonPath("$.diemCic").value(diemKyVong))
                    .andExpect(jsonPath("$.thoiDiemTraCuu").exists())
                    .andExpect(jsonPath("$.phanRa").doesNotExist())
                    .andExpect(jsonPath("$.phienBanHoSo").doesNotExist());

            assertThat(diemKyVong)
                    .as("%s phải nằm trong dải kỳ vọng", p.nhan())
                    .isBetween(p.diemToiThieuKyVong(), p.diemToiDaKyVong());
        }
    }

    @Test
    @DisplayName("CCCD 11 chữ số trả 400 CCCD_KHONG_HOP_LE")
    void cccd11ChuSoTra400() throws Exception {
        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", "07920300777"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("CCCD_KHONG_HOP_LE"))
                .andExpect(jsonPath("$.thongDiep").isNotEmpty());
    }

    @Test
    @DisplayName("CCCD có chữ cái trả 400 CCCD_KHONG_HOP_LE")
    void cccdCoChuCaiTra400() throws Exception {
        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", "07920300ABCD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("CCCD_KHONG_HOP_LE"));
    }

    @Test
    @DisplayName("CCCD 13 chữ số trả 400 CCCD_KHONG_HOP_LE")
    void cccd13ChuSoTra400() throws Exception {
        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", "0792030077771"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("CCCD_KHONG_HOP_LE"));
    }

    @Test
    @DisplayName("CCCD không hợp lệ KHÔNG tạo hồ sơ và KHÔNG ghi nhật ký")
    void cccdKhongHopLeKhongDeLaiDauVet() throws Exception {
        long soHoSoTruoc = hoSoRepo.count();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", "abc"))
                .andExpect(status().isBadRequest());

        assertThat(hoSoRepo.count()).isEqualTo(soHoSoTruoc);
        assertThat(nhatKyRepo.count()).isZero();
    }

    @Test
    @DisplayName("chiTiet=true trả phanRa, tổng dongGop khớp tongDiem")
    void chiTietTraPhanRaKhopTongDiem() throws Exception {
        String cccd = TapPersona.doc().get(0).soCccd();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd).param("chiTiet", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phienBanHoSo").value(1))
                .andExpect(jsonPath("$.phanRa.lichSuTraNo.trongSo").value(0.35))
                .andExpect(jsonPath("$.phanRa.duNoHienTai.trongSo").value(0.30))
                .andExpect(jsonPath("$.phanRa.thoiGianQuanHe.trongSo").value(0.15))
                .andExpect(jsonPath("$.phanRa.tinDungMoi.trongSo").value(0.10))
                .andExpect(jsonPath("$.phanRa.coCauTinDung.trongSo").value(0.10))
                .andExpect(jsonPath("$.phanRa.tongDiem").exists());

        // Khẳng định số học trên chính đối tượng kết quả, không qua chuỗi JSON
        var ketQua = boTinhDiem.tinh(
                hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(cccd).orElseThrow());
        double tongDongGop = ketQua.lichSuTraNo().dongGop() + ketQua.duNoHienTai().dongGop()
                + ketQua.thoiGianQuanHe().dongGop() + ketQua.tinDungMoi().dongGop()
                + ketQua.coCauTinDung().dongGop();

        assertThat(tongDongGop).isCloseTo(ketQua.tongDiem(), org.assertj.core.data.Offset.offset(0.05));
    }

    // ── Giai đoạn 5b: hoSo trong chiTiet=true ──────────────────────────────

    @Test
    @DisplayName("chiTiet=true trả hoSo với đúng fields từ HoSoTinDung")
    void chiTietTraHoSoVoiDuFields() throws Exception {
        String cccd = TapPersona.doc().get(0).soCccd();
        HoSoTinDung hoSo = hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(cccd).orElseThrow();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd).param("chiTiet", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoSo").exists())
                .andExpect(jsonPath("$.hoSo.soLanTreHan24Thang").value(hoSo.getSoLanTreHan24Thang()))
                .andExpect(jsonPath("$.hoSo.soThangTuLanTreGanNhat").value(hoSo.getSoThangTuLanTreGanNhat()))
                .andExpect(jsonPath("$.hoSo.soNgayTreDaiNhat").value(hoSo.getSoNgayTreDaiNhat()))
                .andExpect(jsonPath("$.hoSo.tongDuNo").value(hoSo.getTongDuNo()))
                .andExpect(jsonPath("$.hoSo.duNoTheTinDung").value(hoSo.getDuNoTheTinDung()))
                .andExpect(jsonPath("$.hoSo.hanMucThe").value(hoSo.getHanMucThe()))
                .andExpect(jsonPath("$.hoSo.soLanTraCuu6Thang").value(hoSo.getSoLanTraCuu6Thang()))
                .andExpect(jsonPath("$.hoSo.soHopDongDangCo").value(hoSo.getSoHopDongDangCo()));
    }

    @Test
    @DisplayName("chiTiet=false KHÔNG trả hoSo")
    void khongChiTietKhongTraHoSo() throws Exception {
        String cccd = TapPersona.doc().get(0).soCccd();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoSo").doesNotExist());
    }

    @Test
    @DisplayName("soThangQuanHe tính đúng từ ngayMoQuanHeDauTien")
    void soThangQuanHeTinhDung() throws Exception {
        String cccd = TapPersona.doc().get(0).soCccd();
        HoSoTinDung hoSo = hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(cccd).orElseThrow();

        var result = mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd).param("chiTiet", "true"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        if (hoSo.getNgayMoQuanHeDauTien() != null) {
            long kyVong = java.time.temporal.ChronoUnit.MONTHS.between(
                    hoSo.getNgayMoQuanHeDauTien(), hoSo.getHieuLucTu());
            assertThat(json).contains("\"soThangQuanHe\":" + kyVong);
        } else {
            // nhomNoCaoNhat null → soThangQuanHe cũng null (Jackson non_null loại bỏ)
            assertThat(json).doesNotContain("\"soThangQuanHe\"");
        }
    }

    // ── Giai đoạn 6 ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Tra CCCD lạ trả 200 và điểm khớp hồ sơ tín dụng mới")
    void traCccdLaTra200() throws Exception {
        int diemHoSoMoi = boTinhDiem.tinh(
                TapPersona.doc().get(0).thanhHoSo().toBuilder()
                        .nhomNoCaoNhat(null)
                        .soLanTreHan12Thang(0).soLanTreHan24Thang(0)
                        .soNgayTreDaiNhat(0).soThangTuLanTreGanNhat(-1)
                        .tongDuNo(0).tongHanMuc(0).duNoTheTinDung(0).hanMucThe(0)
                        .ngayMoQuanHeDauTien(null)
                        .soLanTraCuu6Thang(0).soHopDongMoMoi6Thang(0)
                        .soHopDongDangCo(0).soLoaiSanPham(0)
                        .build())
                .diemCic();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", CCCD_LA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diemCic").value(diemHoSoMoi));

        assertThat(diemHoSoMoi)
                .as("Ràng buộc cứng của giai đoạn 0")
                .isGreaterThanOrEqualTo(431);
    }

    @Test
    @DisplayName("Sau lần tra đầu có ĐÚNG 1 dòng phien_ban = 1")
    void sauLanTraDauCoDungMotDong() throws Exception {
        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", CCCD_LA))
                .andExpect(status().isOk());

        List<HoSoTinDung> dong = hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(CCCD_LA);

        assertThat(dong).hasSize(1);
        assertThat(dong.get(0).getPhienBan()).isEqualTo(1);
        assertThat(dong.get(0).getNhomNoCaoNhat()).isNull();
        assertThat(dong.get(0).getNgayMoQuanHeDauTien()).isNull();
        assertThat(dong.get(0).getSoThangTuLanTreGanNhat()).isEqualTo(-1);
        assertThat(dong.get(0).getSoHopDongDangCo()).isZero();
    }

    @Test
    @DisplayName("Tra lần hai VẪN đúng 1 dòng — mỗi lượt tra không được sinh phiên bản rác")
    void traLanHaiVanDungMotDong() throws Exception {
        for (int lan = 1; lan <= 5; lan++) {
            mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", CCCD_LA))
                    .andExpect(status().isOk());
        }

        assertThat(hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(CCCD_LA)).hasSize(1);
    }

    @Test
    @DisplayName("Tra lần hai cho điểm GIỐNG HỆT lần đầu")
    void traLanHaiChoDiemGiongHet() throws Exception {
        String lanDau = mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", CCCD_LA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String lanHai = mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", CCCD_LA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        int diemLanDau = layDiem(lanDau);
        int diemLanHai = layDiem(lanHai);

        assertThat(diemLanHai).isEqualTo(diemLanDau);
    }

    @Test
    @DisplayName("Mỗi lượt tra thêm ĐÚNG 1 dòng nhat_ky_tra_cuu")
    void moiLuotTraThemDungMotDongNhatKy() throws Exception {
        String cccd = TapPersona.doc().get(0).soCccd();

        for (int lan = 1; lan <= 4; lan++) {
            mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd))
                    .andExpect(status().isOk());

            assertThat(nhatKyRepo.countBySoCccd(cccd))
                    .as("sau lượt tra thứ %d", lan)
                    .isEqualTo(lan);
        }
    }

    @Test
    @DisplayName("Nhật ký ghi đúng điểm và đúng phiên bản đã dùng")
    void nhatKyGhiDungDiemVaPhienBan() throws Exception {
        String cccd = TapPersona.doc().get(0).soCccd();
        int diemKyVong = boTinhDiem.tinh(
                hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(cccd).orElseThrow()).diemCic();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd)).andExpect(status().isOk());

        var nhatKy = nhatKyRepo.findAllBySoCccdOrderByThoiDiemDesc(cccd);

        assertThat(nhatKy).hasSize(1);
        assertThat(nhatKy.get(0).getDiemTraVe()).isEqualTo(diemKyVong);
        assertThat(nhatKy.get(0).getPhienBanSuDung()).isEqualTo(1);
        assertThat(nhatKy.get(0).getThoiDiem()).isNotNull();
    }

    @Test
    @DisplayName("GET /api/v1/nhat-ky lọc được theo CCCD")
    void nhatKyLocDuocTheoCccd() throws Exception {
        String cccdA = TapPersona.doc().get(0).soCccd();
        String cccdB = TapPersona.doc().get(1).soCccd();

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccdA)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccdA)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccdB)).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/nhat-ky"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        mockMvc.perform(get("/api/v1/nhat-ky").param("soCccd", cccdA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].soCccd").value(cccdA));
    }

    @Test
    @DisplayName("GET /actuator/health trả UP")
    void healthTraUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    private static int layDiem(String json) {
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("\"diemCic\"\\s*:\\s*(\\d+)").matcher(json);
        assertThat(m.find()).as("phản hồi phải có diemCic: %s", json).isTrue();
        return Integer.parseInt(m.group(1));
    }
}

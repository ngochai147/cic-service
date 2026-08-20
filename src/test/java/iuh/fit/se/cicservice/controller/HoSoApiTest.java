package iuh.fit.se.cicservice.controller;

import iuh.fit.se.cicservice.hotro.TapPersona;
import iuh.fit.se.cicservice.repository.HoSoTinDungRepository;
import iuh.fit.se.cicservice.repository.NhatKyTraCuuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Kiểm chứng giai đoạn 7 — endpoint phụ trợ và sáu ràng buộc dữ liệu. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HoSoApiTest {

    private static final String CCCD = "079203005555";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HoSoTinDungRepository hoSoRepo;

    @Autowired
    private NhatKyTraCuuRepository nhatKyRepo;

    @BeforeEach
    void donDb() {
        nhatKyRepo.deleteAll();
        hoSoRepo.deleteAll();
        hoSoRepo.flush();
    }

    // ── 7.1 và 7.3 ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST 3 lần cho 3 dòng phien_ban 1/2/3, tra cứu dùng phiên bản 3")
    void postBaLanChoBaPhienBan() throws Exception {
        for (int lan = 1; lan <= 3; lan++) {
            mockMvc.perform(post("/api/v1/ho-so")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(thanHopLe(CCCD, 100_000_000L * lan)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.phienBan").value(lan))
                    .andExpect(jsonPath("$.soCccd").value(CCCD));
        }

        assertThat(hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(CCCD)).hasSize(3);

        mockMvc.perform(get("/api/v1/ho-so/{cccd}", CCCD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phienBan").value(3))
                .andExpect(jsonPath("$.tongDuNo").value(300_000_000L));

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", CCCD).param("chiTiet", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phienBanHoSo").value(3));
    }

    @Test
    @DisplayName("POST không ghi đè dòng cũ — phiên bản 1 vẫn nguyên vẹn")
    void postKhongGhiDeDongCu() throws Exception {
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                .content(thanHopLe(CCCD, 400_000_000L))).andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                .content(thanHopLe(CCCD, 100_000_000L))).andExpect(status().isCreated());

        var lichSu = hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(CCCD);

        assertThat(lichSu).hasSize(2);
        assertThat(lichSu.get(0).getTongDuNo()).isEqualTo(400_000_000L);
        assertThat(lichSu.get(1).getTongDuNo()).isEqualTo(100_000_000L);
    }

    @Test
    @DisplayName("GET .../lich-su trả toàn bộ phiên bản, cũ đến mới")
    void lichSuTraToanBoPhienBan() throws Exception {
        for (int lan = 1; lan <= 3; lan++) {
            mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                    .content(thanHopLe(CCCD, 100_000_000L * lan))).andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/ho-so/{cccd}/lich-su", CCCD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soCccd").value(CCCD))
                .andExpect(jsonPath("$.soPhienBan").value(3))
                .andExpect(jsonPath("$.phienBan[0].phienBan").value(1))
                .andExpect(jsonPath("$.phienBan[2].phienBan").value(3));
    }

    @Test
    @DisplayName("CCCD chưa có: lich-su trả rỗng, ho-so trả 200 chứ KHÔNG 404")
    void cccdChuaCoKhongTra404() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so/{cccd}/lich-su", "000000000123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhienBan").value(0))
                .andExpect(jsonPath("$.phienBan").isEmpty());

        mockMvc.perform(get("/api/v1/ho-so/{cccd}", "000000000123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phienBan").value(1))
                .andExpect(jsonPath("$.nhomNoCaoNhat").doesNotExist());

        // GET không được ghi dữ liệu
        assertThat(hoSoRepo.count()).isZero();
    }

    @Test
    @DisplayName("CCCD sai định dạng ở mọi endpoint đều trả 400 CCCD_KHONG_HOP_LE")
    void cccdSaiDinhDangTra400OMoiEndpoint() throws Exception {
        for (String duongDan : new String[]{"/api/v1/ho-so/{cccd}",
                "/api/v1/ho-so/{cccd}/lich-su", "/api/v1/diem-tin-dung/{cccd}"}) {
            mockMvc.perform(get(duongDan, "12345"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.maLoi").value("CCCD_KHONG_HOP_LE"));
        }
    }

    // ── 7.2 — sáu ràng buộc ──────────────────────────────────────────────────

    @Test
    @DisplayName("Ràng buộc 1: nhomNoCaoNhat ngoài [1,5] trả 400")
    void rangBuoc1NhomNoNgoaiDai() throws Exception {
        postKyVong400(than(CCCD, 7, 0, 0, 0, -1, 0L, 0L, 0L, 0L, null, 0, 0, 0, 0));
    }

    @Test
    @DisplayName("Ràng buộc 2: tongDuNo vượt tongHanMuc trả 400")
    void rangBuoc2DuNoVuotHanMuc() throws Exception {
        postKyVong400(than(CCCD, 1, 0, 0, 0, -1,
                600_000_000L, 500_000_000L, 0L, 0L, null, 0, 0, 1, 1));
    }

    @Test
    @DisplayName("Ràng buộc 3: duNoTheTinDung vượt hanMucThe trả 400")
    void rangBuoc3DuNoTheVuotHanMucThe() throws Exception {
        postKyVong400(than(CCCD, 1, 0, 0, 0, -1,
                0L, 500_000_000L, 60_000_000L, 50_000_000L, null, 0, 0, 1, 1));
    }

    @Test
    @DisplayName("Ràng buộc 4: ngayMoQuanHeDauTien sau hieuLucTu trả 400")
    void rangBuoc4NgayMoSauHieuLuc() throws Exception {
        String than = """
                {
                  "soCccd": "%s", "hoTen": "Test", "hieuLucTu": "2026-01-01",
                  "nhomNoCaoNhat": 1,
                  "soLanTreHan12Thang": 0, "soLanTreHan24Thang": 0,
                  "soNgayTreDaiNhat": 0, "soThangTuLanTreGanNhat": -1,
                  "tongDuNo": 0, "tongHanMuc": 0,
                  "duNoTheTinDung": 0, "hanMucThe": 0,
                  "ngayMoQuanHeDauTien": "2026-06-01",
                  "soLanTraCuu6Thang": 0, "soHopDongMoMoi6Thang": 0,
                  "soHopDongDangCo": 1, "soLoaiSanPham": 1
                }
                """.formatted(CCCD);

        postKyVong400(than);
    }

    @Test
    @DisplayName("Ràng buộc 5: nợ nhóm >= 2 mà chưa từng trễ hạn trả 400")
    void rangBuoc5NoXauMaChuaTungTre() throws Exception {
        postKyVong400(than(CCCD, 4, 0, 0, 0, -1, 0L, 0L, 0L, 0L, null, 0, 0, 1, 1));
    }

    @Test
    @DisplayName("Ràng buộc 6: soLanTreHan12Thang vượt soLanTreHan24Thang trả 400")
    void rangBuoc6Tre12VuotTre24() throws Exception {
        postKyVong400(than(CCCD, 2, 5, 2, 30, 3, 0L, 0L, 0L, 0L, null, 0, 0, 1, 1));
    }

    @Test
    @DisplayName("Ràng buộc 5 cho phép nhóm 1 chưa từng trễ hạn")
    void rangBuoc5ChoPhepNhom1ChuaTungTre() throws Exception {
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                        .content(than(CCCD, 1, 0, 0, 0, -1,
                                0L, 0L, 0L, 0L, null, 0, 0, 1, 1)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("nhomNoCaoNhat = null được phép — hồ sơ chưa có quan hệ tín dụng")
    void nhomNoNullDuocPhep() throws Exception {
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                        .content(than(CCCD, null, 0, 0, 0, -1,
                                0L, 0L, 0L, 0L, null, 0, 0, 0, 0)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nhomNoCaoNhat").doesNotExist());
    }

    @Test
    @DisplayName("Thiếu trường bắt buộc trả 400 DU_LIEU_KHONG_HOP_LE")
    void thieuTruongBatBuocTra400() throws Exception {
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"soCccd\": \"" + CCCD + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));
    }

    @Test
    @DisplayName("POST với CCCD sai định dạng trả 400 DU_LIEU_KHONG_HOP_LE")
    void postCccdSaiDinhDangTra400() throws Exception {
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                        .content(than("123", 1, 0, 0, 0, -1, 0L, 0L, 0L, 0L, null, 0, 0, 1, 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));
    }

    // ── Kịch bản demo đầu-cuối ───────────────────────────────────────────────

    @Test
    @DisplayName("Kịch bản demo: trả bớt nợ thì điểm tăng, lịch sử giải thích được vì sao")
    void kichBanDemoDauCuoi() throws Exception {
        TapPersona.Persona demo = TapPersona.hoSoDemo();
        hoSoRepo.saveAndFlush(demo.thanhHoSo());

        String truoc = mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", demo.soCccd()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        // Phiên bản 2: khách trả bớt nợ, chỉ còn dùng 30% hạn mức.
        // Truyền hieuLucTu tường minh để hai con số dưới đây cố định theo thời gian —
        // đúng hai con số ghi trong README.
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                        .content(thanCoHieuLucTu(demo.soCccd(), demo.hieuLucTu().toString(),
                                150_000_000L, 500_000_000L, 30_000_000L, 100_000_000L,
                                demo.ngayMoQuanHeDauTien().toString())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phienBan").value(2));

        String sau = mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", demo.soCccd()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        int diemTruoc = layDiem(truoc);
        int diemSau = layDiem(sau);

        assertThat(diemSau)
                .as("Trả bớt nợ từ 92%% xuống 30%% hạn mức thì điểm phải tăng: %d -> %d",
                        diemTruoc, diemSau)
                .isGreaterThan(diemTruoc);
        assertThat(diemTruoc).as("con số ghi trong README").isEqualTo(539);
        assertThat(diemSau).as("con số ghi trong README").isEqualTo(666);

        mockMvc.perform(get("/api/v1/ho-so/{cccd}/lich-su", demo.soCccd()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhienBan").value(2))
                .andExpect(jsonPath("$.phienBan[0].tongDuNo").value(460_000_000L))
                .andExpect(jsonPath("$.phienBan[1].tongDuNo").value(150_000_000L));
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void postKyVong400(String than) throws Exception {
        mockMvc.perform(post("/api/v1/ho-so").contentType(MediaType.APPLICATION_JSON)
                        .content(than))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"))
                .andExpect(jsonPath("$.thongDiep").isNotEmpty());

        assertThat(hoSoRepo.count()).as("request lỗi không được ghi dòng nào").isZero();
    }

    private static String thanCoHieuLucTu(String soCccd, String hieuLucTu, long duNo,
                                          long hanMuc, long duNoThe, long hanMucThe,
                                          String ngayMo) {
        return """
                {
                  "soCccd": "%s", "hoTen": "Trịnh Hải Đăng", "hieuLucTu": "%s",
                  "tenKichBan": "Đã trả bớt nợ",
                  "nhomNoCaoNhat": 1,
                  "soLanTreHan12Thang": 0, "soLanTreHan24Thang": 0,
                  "soNgayTreDaiNhat": 0, "soThangTuLanTreGanNhat": -1,
                  "tongDuNo": %d, "tongHanMuc": %d,
                  "duNoTheTinDung": %d, "hanMucThe": %d,
                  "ngayMoQuanHeDauTien": "%s",
                  "soLanTraCuu6Thang": 2, "soHopDongMoMoi6Thang": 1,
                  "soHopDongDangCo": 3, "soLoaiSanPham": 2
                }
                """.formatted(soCccd, hieuLucTu, duNo, hanMuc, duNoThe, hanMucThe, ngayMo);
    }

    private static String thanHopLe(String soCccd, long tongDuNo) {
        return than(soCccd, 1, 0, 0, 0, -1,
                tongDuNo, 500_000_000L, 0L, 0L, "2020-01-01", 1, 0, 2, 2);
    }

    private static String than(String soCccd, Integer nhomNo, int tre12, int tre24,
                               int ngayTre, int thangTuTre, Long duNo, Long hanMuc,
                               Long duNoThe, Long hanMucThe, String ngayMo,
                               int traCuu, int hdMoi, int hopDong, int loaiSp) {
        return """
                {
                  "soCccd": "%s", "hoTen": "Nguyễn Test", "tenKichBan": "Test tự động",
                  "nhomNoCaoNhat": %s,
                  "soLanTreHan12Thang": %d, "soLanTreHan24Thang": %d,
                  "soNgayTreDaiNhat": %d, "soThangTuLanTreGanNhat": %d,
                  "tongDuNo": %d, "tongHanMuc": %d,
                  "duNoTheTinDung": %d, "hanMucThe": %d,
                  "ngayMoQuanHeDauTien": %s,
                  "soLanTraCuu6Thang": %d, "soHopDongMoMoi6Thang": %d,
                  "soHopDongDangCo": %d, "soLoaiSanPham": %d
                }
                """.formatted(soCccd, nhomNo == null ? "null" : nhomNo.toString(),
                tre12, tre24, ngayTre, thangTuTre, duNo, hanMuc, duNoThe, hanMucThe,
                ngayMo == null ? "null" : "\"" + ngayMo + "\"",
                traCuu, hdMoi, hopDong, loaiSp);
    }

    private static int layDiem(String json) {
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("\"diemCic\"\\s*:\\s*(\\d+)").matcher(json);
        assertThat(m.find()).as("phản hồi phải có diemCic: %s", json).isTrue();
        return Integer.parseInt(m.group(1));
    }
}

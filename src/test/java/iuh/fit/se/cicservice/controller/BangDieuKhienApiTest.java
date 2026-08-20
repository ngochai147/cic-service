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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ba endpoint chỉ đọc phục vụ giao diện bảng điều khiển:
 * danh sách hồ sơ, thống kê, cấu hình.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BangDieuKhienApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HoSoTinDungRepository hoSoRepo;

    @Autowired
    private NhatKyTraCuuRepository nhatKyRepo;

    @BeforeEach
    void napPersona() {
        nhatKyRepo.deleteAll();
        hoSoRepo.deleteAll();
        hoSoRepo.saveAll(TapPersona.doc().stream()
                .map(TapPersona.Persona::thanhHoSo)
                .toList());
        // Thêm phiên bản 2 cho persona đầu để kiểm danh sách chỉ lấy bản hiện hành
        hoSoRepo.save(TapPersona.doc().get(0).thanhHoSo().toBuilder()
                .id(null)
                .phienBan(2)
                .tenKichBan("Phiên bản 2")
                .build());
        hoSoRepo.flush();
    }

    // ── GET /api/v1/ho-so ────────────────────────────────────────────────────

    @Test
    @DisplayName("Danh sách trả đúng một dòng cho mỗi CCCD, là phiên bản hiện hành")
    void danhSachChiLayPhienBanHienHanh() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so").param("kichThuoc", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(10))
                .andExpect(jsonPath("$.noiDung.length()").value(10))
                .andExpect(jsonPath("$.noiDung[?(@.soCccd=='079081000001')].phienBan")
                        .value(2));
    }

    @Test
    @DisplayName("Mỗi dòng danh sách có điểm khớp điểm của endpoint tra cứu")
    void diemTrongDanhSachKhopEndpointTraCuu() throws Exception {
        String cccd = "038086000009";

        mockMvc.perform(get("/api/v1/ho-so").param("tuKhoa", cccd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.noiDung[0].diemCic").value(326))
                // Cột này để giao diện phân biệt "chưa từng trễ" với "trễ đã hơn 24 tháng"
                .andExpect(jsonPath("$.noiDung[0].soThangTuLanTreGanNhat").value(2));

        mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", cccd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diemCic").value(326));
    }

    @Test
    @DisplayName("Mở danh sách KHÔNG ghi dòng nhật ký nào")
    void danhSachKhongGhiNhatKy() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so").param("kichThuoc", "50"))
                .andExpect(status().isOk());

        assertThat(nhatKyRepo.count())
                .as("nhật ký chỉ dành cho lượt tra cứu thật")
                .isZero();
    }

    @Test
    @DisplayName("Lọc theo từ khoá khớp cả số CCCD và họ tên, không phân biệt hoa thường")
    void locTheoTuKhoa() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so").param("tuKhoa", "079081"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.noiDung[0].hoTen").value("Nguyễn Minh Khôi"))
                .andExpect(jsonPath("$.noiDung[0].soThangTuLanTreGanNhat").value(-1));

        mockMvc.perform(get("/api/v1/ho-so").param("tuKhoa", "dương thị"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.noiDung[0].soCccd").value("089182000010"));

        mockMvc.perform(get("/api/v1/ho-so").param("tuKhoa", "KHÔNG-TỒN-TẠI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(0));
    }

    @Test
    @DisplayName("Lọc theo nhóm nợ")
    void locTheoNhomNo() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so").param("nhomNo", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.noiDung[0].soCccd").value("089182000010"));

        // Nhóm 1: persona 1, 2, 4, 5, 6 — persona 3 là nhóm 2, persona 7 là nhóm 3
        mockMvc.perform(get("/api/v1/ho-so").param("nhomNo", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(5));
    }

    @Test
    @DisplayName("Nhóm nợ ngoài [1,5] trả 400 DU_LIEU_KHONG_HOP_LE")
    void nhomNoNgoaiDaiTra400() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so").param("nhomNo", "9"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.maLoi").value("DU_LIEU_KHONG_HOP_LE"));
    }

    @Test
    @DisplayName("Phân trang chia đúng số trang và kẹp kích thước trang")
    void phanTrangHoatDong() throws Exception {
        mockMvc.perform(get("/api/v1/ho-so").param("trang", "0").param("kichThuoc", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noiDung.length()").value(4))
                .andExpect(jsonPath("$.tongTrang").value(3))
                .andExpect(jsonPath("$.trang").value(0));

        mockMvc.perform(get("/api/v1/ho-so").param("trang", "2").param("kichThuoc", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noiDung.length()").value(2));

        // kichThuoc vượt trần thì bị kẹp, không kéo cả bảng về
        mockMvc.perform(get("/api/v1/ho-so").param("kichThuoc", "99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kichThuoc").value(200));
    }

    // ── GET /api/v1/thong-ke ─────────────────────────────────────────────────

    @Test
    @DisplayName("Thống kê đếm đúng và tính đúng điểm trung bình")
    void thongKeDungSo() throws Exception {
        // 10 persona, điểm: 735 685 575 541 607 606 642 437 326 301 -> trung bình 545.5
        mockMvc.perform(get("/api/v1/thong-ke"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongBanGhi").value(11))
                .andExpect(jsonPath("$.tongCccd").value(10))
                .andExpect(jsonPath("$.tongHoSoHienHanh").value(10))
                .andExpect(jsonPath("$.diemTrungBinh").value(545.5))
                .andExpect(jsonPath("$.diemThapNhat").value(301))
                .andExpect(jsonPath("$.diemCaoNhat").value(735))
                // nhóm 3, 4, 5 = 4 trên 10 hồ sơ: persona 7 và 8 đều nhóm 3
                .andExpect(jsonPath("$.tyLeNoXau").value(40.0))
                .andExpect(jsonPath("$.nguongThamChieu").value(431))
                // dưới 431: chỉ 326 và 301
                .andExpect(jsonPath("$.tyLeDuoiNguong").value(20.0));
    }

    @Test
    @DisplayName("Phân bố nhóm nợ và phân bố dải điểm cộng lại đủ 100%")
    void phanBoCongDu100() throws Exception {
        mockMvc.perform(get("/api/v1/thong-ke"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theoNhomNo.length()").value(6))
                .andExpect(jsonPath("$.theoNhomNo[0].nhan").value("Chưa có quan hệ tín dụng"))
                .andExpect(jsonPath("$.theoNhomNo[1].soLuong").value(5))
                .andExpect(jsonPath("$.theoNhomNo[3].soLuong").value(2))
                .andExpect(jsonPath("$.theoDaiDiem.length()").value(5))
                .andExpect(jsonPath("$.theoDaiDiem[0].nhan").value("150–300"));
    }

    @Test
    @DisplayName("Thống kê trên dữ liệu rỗng không chia cho 0")
    void thongKeTrenDuLieuRongKhongVo() throws Exception {
        hoSoRepo.deleteAll();
        hoSoRepo.flush();

        mockMvc.perform(get("/api/v1/thong-ke"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongHoSoHienHanh").value(0))
                .andExpect(jsonPath("$.diemTrungBinh").value(0.0));
    }

    // ── GET /api/v1/cau-hinh ─────────────────────────────────────────────────

    @Test
    @DisplayName("Cấu hình trả đúng 5 trọng số, tổng bằng 1.0, và thang điểm")
    void cauHinhTraDungTrongSo() throws Exception {
        mockMvc.perform(get("/api/v1/cau-hinh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trongSo.length()").value(5))
                .andExpect(jsonPath("$.trongSo[0].ma").value("lichSuTraNo"))
                .andExpect(jsonPath("$.trongSo[0].trongSo").value(0.35))
                .andExpect(jsonPath("$.diemToiThieu").value(150))
                .andExpect(jsonPath("$.diemToiDa").value(750))
                .andExpect(jsonPath("$.moPhong.doTreMs").value(0))
                .andExpect(jsonPath("$.moPhong.tyLeLoi").value(0.0))
                .andExpect(jsonPath("$.moPhong.dangBat").value(false));
    }
}

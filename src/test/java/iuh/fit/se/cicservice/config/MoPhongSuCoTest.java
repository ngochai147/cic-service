package iuh.fit.se.cicservice.config;

import iuh.fit.se.cicservice.hotro.TapPersona;
import iuh.fit.se.cicservice.repository.HoSoTinDungRepository;
import iuh.fit.se.cicservice.repository.NhatKyTraCuuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

/** Bước 8.4 — mô phỏng sự cố, mặc định tắt. */
class MoPhongSuCoTest {

    @Nested
    @SpringBootTest(properties = "cic.mo-phong.ty-le-loi=1.0")
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    @DisplayName("Khi bật ty-le-loi = 1.0")
    class KhiBat {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private NhatKyTraCuuRepository nhatKyRepo;

        @BeforeEach
        void donDb() {
            nhatKyRepo.deleteAll();
            nhatKyRepo.flush();
        }

        @Test
        @DisplayName("Mọi request /api đều trả 503 CIC_KHONG_KHA_DUNG")
        void moiRequestTra503() throws Exception {
            mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", "079081000001"))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.maLoi").value("CIC_KHONG_KHA_DUNG"))
                    .andExpect(jsonPath("$.thongDiep").isNotEmpty());
        }

        @Test
        @DisplayName("Request bị chặn ở interceptor thì KHÔNG ghi nhật ký")
        void requestBiChanThiKhongGhiNhatKy() throws Exception {
            mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", "079081000001"))
                    .andExpect(status().isServiceUnavailable());

            assertThat(nhatKyRepo.count()).isZero();
        }

        @Test
        @DisplayName("Actuator không bị mô phỏng — health vẫn UP để orchestrator tin được")
        void actuatorKhongBiMoPhong() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    @DisplayName("Khi tắt (mặc định)")
    class KhiTat {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ThamSoMoPhong thamSoMoPhong;

        @Autowired
        private HoSoTinDungRepository hoSoRepo;

        @Test
        @DisplayName("Mặc định cả hai tham số đều tắt")
        void macDinhTat() {
            assertThat(thamSoMoPhong.getDoTreMs()).isZero();
            assertThat(thamSoMoPhong.getTyLeLoi()).isZero();
            assertThat(thamSoMoPhong.dangBat()).isFalse();
        }

        @Test
        @DisplayName("Tra cứu chạy bình thường, không có ngẫu nhiên nào")
        void traCuuBinhThuong() throws Exception {
            TapPersona.Persona p = TapPersona.doc().get(0);
            hoSoRepo.save(p.thanhHoSo());
            hoSoRepo.flush();

            for (int lan = 1; lan <= 20; lan++) {
                mockMvc.perform(get("/api/v1/diem-tin-dung/{cccd}", p.soCccd()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.diemCic").value(735));
            }
        }
    }
}

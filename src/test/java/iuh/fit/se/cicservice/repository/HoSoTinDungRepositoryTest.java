package iuh.fit.se.cicservice.repository;

import iuh.fit.se.cicservice.entity.HoSoTinDung;
import iuh.fit.se.cicservice.hotro.MauHoSo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Kiểm chứng giai đoạn 2 — tầng dữ liệu. */
@DataJpaTest
@ActiveProfiles("test")
class HoSoTinDungRepositoryTest {

    private static final String CCCD = "079203009999";

    @Autowired
    private HoSoTinDungRepository hoSoRepo;

    @Test
    @DisplayName("Lưu 3 phiên bản cùng CCCD thì findTop... trả phiên bản 3")
    void baPhienBanThiLayPhienBanMoiNhat() {
        luuPhienBan(1);
        luuPhienBan(2);
        luuPhienBan(3);

        Optional<HoSoTinDung> moiNhat = hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(CCCD);

        assertThat(moiNhat).isPresent();
        assertThat(moiNhat.get().getPhienBan()).isEqualTo(3);
    }

    @Test
    @DisplayName("Lưu trùng (so_cccd, phien_ban) thì ném lỗi ràng buộc")
    void trungKhoaThiNemLoiRangBuoc() {
        luuPhienBan(1);

        assertThatThrownBy(() -> {
            hoSoRepo.save(MauHoSo.sach().soCccd(CCCD).phienBan(1).build());
            hoSoRepo.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("CCCD chưa có thì trả Optional.empty()")
    void chuaCoThiTraEmpty() {
        assertThat(hoSoRepo.findTopBySoCccdOrderByPhienBanDesc("000000000000")).isEmpty();
        assertThat(hoSoRepo.findMaxPhienBanBySoCccd("000000000000")).isEmpty();
        assertThat(hoSoRepo.findAllBySoCccdOrderByPhienBanAsc("000000000000")).isEmpty();
    }

    @Test
    @DisplayName("findAll... trả toàn bộ phiên bản theo thứ tự tăng dần")
    void layToanBoPhienBanTheoThuTuTang() {
        luuPhienBan(3);
        luuPhienBan(1);
        luuPhienBan(2);

        List<HoSoTinDung> lichSu = hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(CCCD);

        assertThat(lichSu).extracting(HoSoTinDung::getPhienBan).containsExactly(1, 2, 3);
    }

    @Test
    @DisplayName("findMaxPhienBan... trả số phiên bản lớn nhất")
    void layPhienBanLonNhat() {
        luuPhienBan(1);
        luuPhienBan(2);
        luuPhienBan(7);

        assertThat(hoSoRepo.findMaxPhienBanBySoCccd(CCCD)).contains(7);
    }

    @Test
    @DisplayName("so_cccd KHÔNG unique — một người có nhiều phiên bản")
    void soCccdKhongUnique() {
        luuPhienBan(1);
        luuPhienBan(2);

        assertThat(hoSoRepo.findAllBySoCccdOrderByPhienBanAsc(CCCD)).hasSize(2);
    }

    @Test
    @DisplayName("nhom_no_cao_nhat và ngay_mo_quan_he_dau_tien lưu được null")
    void haiCotNullableLuuDuocNull() {
        HoSoTinDung daLuu = hoSoRepo.saveAndFlush(
                MauHoSo.moi().soCccd(CCCD).phienBan(1).build());

        HoSoTinDung docLai = hoSoRepo.findById(daLuu.getId()).orElseThrow();

        assertThat(docLai.getNhomNoCaoNhat()).isNull();
        assertThat(docLai.getNgayMoQuanHeDauTien()).isNull();
        assertThat(docLai.chuaCoQuanHeTinDung()).isTrue();
        assertThat(docLai.chuaTungTreHan()).isTrue();
    }

    private void luuPhienBan(int phienBan) {
        hoSoRepo.saveAndFlush(MauHoSo.sach().soCccd(CCCD).phienBan(phienBan).build());
    }
}

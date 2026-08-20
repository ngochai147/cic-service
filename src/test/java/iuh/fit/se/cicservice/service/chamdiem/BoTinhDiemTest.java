package iuh.fit.se.cicservice.service.chamdiem;

import iuh.fit.se.cicservice.config.NapThamSo;
import iuh.fit.se.cicservice.config.ThamSoChamDiem;
import iuh.fit.se.cicservice.entity.HoSoTinDung;
import iuh.fit.se.cicservice.hotro.MauHoSo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bước 3.2 đến 3.7 — từng nhóm yếu tố một.
 *
 * <p>Không cần database, không cần chạy server.
 */
class BoTinhDiemTest {

    private ThamSoChamDiem thamSo;
    private BoTinhDiem boTinhDiem;

    @BeforeEach
    void chuanBi() {
        thamSo = NapThamSo.tuApplicationYml();
        boTinhDiem = new BoTinhDiem(thamSo);
    }

    // ── 3.2 ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("3.2 chamLichSuTraNo")
    class LichSuTraNo {

        @Test
        @DisplayName("Nhóm 1 sạch tuyệt đối thì 100 điểm")
        void nhom1SachThi100() {
            assertThat(boTinhDiem.chamLichSuTraNo(MauHoSo.sach().build())).isEqualTo(100.0);
        }

        @Test
        @DisplayName("Nhóm 5 trễ nặng thì gần 0")
        void nhom5TreNangThiGan0() {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(5)
                    .soLanTreHan12Thang(7)
                    .soLanTreHan24Thang(9)
                    .soNgayTreDaiNhat(400)
                    .soThangTuLanTreGanNhat(1)
                    .build();

            assertThat(boTinhDiem.chamLichSuTraNo(h)).isLessThan(5.0);
        }

        @Test
        @DisplayName("nhomNoCaoNhat = null thì trả điểm nền, không trả 0 cũng không trả 100")
        void nullThiTraDiemNen() {
            double diem = boTinhDiem.chamLichSuTraNo(MauHoSo.moi().build());

            assertThat(diem).isEqualTo(thamSo.getLichSuTraNo().getDiemNenChuaCoLichSu());
            assertThat(diem).isStrictlyBetween(0.0, 100.0);
        }

        @Test
        @DisplayName("Hồi phục theo soThangTuLanTreGanNhat: càng lâu càng cao")
        void hoiPhucTheoThoiGian() {
            double vuaTre = boTinhDiem.chamLichSuTraNo(noNhom3(1));
            double motNam = boTinhDiem.chamLichSuTraNo(noNhom3(12));
            double baNam = boTinhDiem.chamLichSuTraNo(noNhom3(36));
            double namNam = boTinhDiem.chamLichSuTraNo(noNhom3(60));

            assertThat(vuaTre).isLessThan(motNam);
            assertThat(motNam).isLessThan(baNam);
            assertThat(baNam).isLessThan(namNam);
        }

        @Test
        @DisplayName("Hồi phục không bao giờ đưa hồ sơ từng nợ nhóm 5 về 100 điểm")
        void hoiPhucKhongLapDayKhoangHut() {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(5)
                    .soLanTreHan12Thang(0)
                    .soLanTreHan24Thang(0)
                    .soNgayTreDaiNhat(400)
                    .soThangTuLanTreGanNhat(600)  // 50 năm
                    .build();

            assertThat(boTinhDiem.chamLichSuTraNo(h)).isLessThan(100.0);
        }

        private HoSoTinDung noNhom3(int soThangTuLanTre) {
            return MauHoSo.sach()
                    .nhomNoCaoNhat(3)
                    .soLanTreHan12Thang(0)
                    .soLanTreHan24Thang(1)
                    .soNgayTreDaiNhat(95)
                    .soThangTuLanTreGanNhat(soThangTuLanTre)
                    .build();
        }
    }

    // ── 3.3 ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("3.3 chamDuNo")
    class DuNo {

        @Test
        @DisplayName("Dùng 10% hạn mức thì gần 100")
        void dung10PhanTramThiGan100() {
            assertThat(boTinhDiem.chamDuNo(suDung(0.10))).isGreaterThanOrEqualTo(95.0);
        }

        @Test
        @DisplayName("Dùng 95% hạn mức thì gần 0")
        void dung95PhanTramThiGan0() {
            assertThat(boTinhDiem.chamDuNo(suDung(0.95))).isLessThan(10.0);
        }

        @Test
        @DisplayName("tongHanMuc = 0 thì trả điểm nền và KHÔNG chia cho 0")
        void hanMucBang0ThiTraDiemNen() {
            HoSoTinDung h = MauHoSo.sach()
                    .tongDuNo(0).tongHanMuc(0)
                    .duNoTheTinDung(0).hanMucThe(0)
                    .build();

            double diem = boTinhDiem.chamDuNo(h);

            assertThat(diem).isEqualTo(thamSo.getDuNo().getDiemNenKhongCoHanMuc());
            assertThat(diem).isNotNaN().isFinite();
        }

        @Test
        @DisplayName("Không có thẻ thì chấm hoàn toàn theo tổng hạn mức")
        void khongCoTheThiChamTheoTongHanMuc() {
            HoSoTinDung coThe = suDung(0.30);
            HoSoTinDung khongThe = MauHoSo.sach()
                    .tongDuNo(300_000_000L).tongHanMuc(1_000_000_000L)
                    .duNoTheTinDung(0).hanMucThe(0)
                    .build();

            assertThat(boTinhDiem.chamDuNo(khongThe))
                    .isCloseTo(boTinhDiem.chamDuNo(coThe), org.assertj.core.data.Offset.offset(1e-9));
        }

        private HoSoTinDung suDung(double tyLe) {
            long hanMuc = 1_000_000_000L;
            long hanMucThe = 100_000_000L;
            return MauHoSo.sach()
                    .tongDuNo((long) (hanMuc * tyLe)).tongHanMuc(hanMuc)
                    .duNoTheTinDung((long) (hanMucThe * tyLe)).hanMucThe(hanMucThe)
                    .build();
        }
    }

    // ── 3.4 ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("3.4 chamThoiGianQuanHe")
    class ThoiGianQuanHe {

        @Test
        @DisplayName("12 năm thì đã bão hoà, bằng đúng mốc 7 năm")
        void muoiHaiNamThiBaoHoa() {
            double bayNam = boTinhDiem.chamThoiGianQuanHe(moQuanHe(7.0));
            double muoiHaiNam = boTinhDiem.chamThoiGianQuanHe(moQuanHe(12.0));
            double haiMuoiNam = boTinhDiem.chamThoiGianQuanHe(moQuanHe(20.0));

            assertThat(muoiHaiNam).isEqualTo(bayNam).isEqualTo(100.0);
            assertThat(haiMuoiNam).isEqualTo(bayNam);
        }

        @Test
        @DisplayName("8 tháng thì điểm thấp")
        void tamThangThiThap() {
            HoSoTinDung h = MauHoSo.sach()
                    .ngayMoQuanHeDauTien(MauHoSo.truocDayThang(8))
                    .build();

            assertThat(boTinhDiem.chamThoiGianQuanHe(h)).isLessThan(30.0);
        }

        @Test
        @DisplayName("ngayMoQuanHeDauTien = null thì trả điểm nền")
        void nullThiTraDiemNen() {
            assertThat(boTinhDiem.chamThoiGianQuanHe(MauHoSo.moi().build()))
                    .isEqualTo(thamSo.getThoiGianQuanHe().getDiemNenChuaCoQuanHe());
        }

        @Test
        @DisplayName("Mốc thời gian đo từ hieuLucTu của bản ghi, không phải từ hôm nay")
        void doTuHieuLucTuChuKhongPhaiHomNay() {
            // Cùng ngày mở quan hệ, nhưng hieuLucTu cách nhau 5 năm
            HoSoTinDung anhChupSom = MauHoSo.sach()
                    .hieuLucTu(MauHoSo.NGAY_THAM_CHIEU)
                    .ngayMoQuanHeDauTien(MauHoSo.truocDay(2.0))
                    .build();
            HoSoTinDung anhChupMuon = MauHoSo.sach()
                    .hieuLucTu(MauHoSo.NGAY_THAM_CHIEU.plusYears(5))
                    .ngayMoQuanHeDauTien(MauHoSo.truocDay(2.0))
                    .build();

            assertThat(boTinhDiem.chamThoiGianQuanHe(anhChupSom))
                    .isLessThan(boTinhDiem.chamThoiGianQuanHe(anhChupMuon));
        }

        private HoSoTinDung moQuanHe(double soNam) {
            return MauHoSo.sach().ngayMoQuanHeDauTien(MauHoSo.truocDay(soNam)).build();
        }
    }

    // ── 3.5 ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("3.5 chamTinDungMoi")
    class TinDungMoi {

        @Test
        @DisplayName("0 tra cứu, 0 hợp đồng mới thì 100")
        void khongCoGiMoiThi100() {
            HoSoTinDung h = MauHoSo.sach()
                    .soLanTraCuu6Thang(0).soHopDongMoMoi6Thang(0)
                    .build();

            assertThat(boTinhDiem.chamTinDungMoi(h)).isEqualTo(100.0);
        }

        @Test
        @DisplayName("6 tra cứu + 4 hợp đồng mới thì điểm thấp")
        void vayDonDapThiThap() {
            HoSoTinDung h = MauHoSo.sach()
                    .soLanTraCuu6Thang(6).soHopDongMoMoi6Thang(4)
                    .build();

            assertThat(boTinhDiem.chamTinDungMoi(h)).isLessThan(20.0);
        }

        @Test
        @DisplayName("Vay cực dồn dập thì kẹp ở 0, không xuống âm")
        void kepO0KhongXuongAm() {
            HoSoTinDung h = MauHoSo.sach()
                    .soLanTraCuu6Thang(50).soHopDongMoMoi6Thang(50)
                    .build();

            assertThat(boTinhDiem.chamTinDungMoi(h)).isEqualTo(0.0);
        }
    }

    // ── 3.6 ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("3.6 chamCoCauTinDung")
    class CoCauTinDung {

        @Test
        @DisplayName("3 loại sản phẩm thì điểm cao")
        void baLoaiSanPhamThiCao() {
            HoSoTinDung h = MauHoSo.sach().soHopDongDangCo(3).soLoaiSanPham(3).build();

            assertThat(boTinhDiem.chamCoCauTinDung(h)).isGreaterThanOrEqualTo(85.0);
        }

        @Test
        @DisplayName("0 hợp đồng thì trả điểm nền")
        void khongHopDongThiTraDiemNen() {
            HoSoTinDung h = MauHoSo.sach().soHopDongDangCo(0).soLoaiSanPham(0).build();

            assertThat(boTinhDiem.chamCoCauTinDung(h))
                    .isEqualTo(thamSo.getCoCauTinDung().getDiemNenKhongCoHopDong());
        }

        @Test
        @DisplayName("Số loại sản phẩm vượt bảng mốc thì lấy mốc cuối, không tràn chỉ số")
        void vuotBangMocThiLayMocCuoi() {
            HoSoTinDung h = MauHoSo.sach().soHopDongDangCo(20).soLoaiSanPham(20).build();

            assertThat(boTinhDiem.chamCoCauTinDung(h)).isEqualTo(100.0);
        }
    }

    // ── 3.7 ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("3.7 BoTinhDiem.tinh")
    class Tong {

        @Test
        @DisplayName("Tổng dongGop của 5 nhóm bằng tongDiem")
        void tongDongGopBangTongDiem() {
            KetQuaChamDiem k = boTinhDiem.tinh(MauHoSo.sach().build());

            double tong = k.lichSuTraNo().dongGop() + k.duNoHienTai().dongGop()
                    + k.thoiGianQuanHe().dongGop() + k.tinDungMoi().dongGop()
                    + k.coCauTinDung().dongGop();

            assertThat(tong).isCloseTo(k.tongDiem(), org.assertj.core.data.Offset.offset(1e-9));
        }

        @Test
        @DisplayName("Mỗi dongGop bằng diem nhân trongSo")
        void dongGopBangDiemNhanTrongSo() {
            KetQuaChamDiem k = boTinhDiem.tinh(MauHoSo.sach().build());

            for (ThanhPhanDiem t : java.util.List.of(k.lichSuTraNo(), k.duNoHienTai(),
                    k.thoiGianQuanHe(), k.tinDungMoi(), k.coCauTinDung())) {
                assertThat(t.dongGop())
                        .isCloseTo(t.diem() * t.trongSo(), org.assertj.core.data.Offset.offset(1e-9));
                assertThat(t.diem()).isBetween(0.0, 100.0);
            }
        }

        @Test
        @DisplayName("Điểm luôn nằm trong [150, 750] với mọi tổ hợp đầu vào biên")
        void diemLuonTrongThang() {
            for (Integer nhomNo : new Integer[]{null, 1, 2, 3, 4, 5}) {
                for (int tre : new int[]{0, 3, 30}) {
                    for (long hanMuc : new long[]{0, 1, 1_000_000_000L}) {
                        for (int thangTuTre : new int[]{-1, 0, 12, 600}) {
                            for (double namQuanHe : new double[]{0.0, 1.0, 50.0}) {
                                HoSoTinDung h = MauHoSo.sach()
                                        .nhomNoCaoNhat(nhomNo)
                                        .soLanTreHan12Thang(tre)
                                        .soLanTreHan24Thang(tre)
                                        .soNgayTreDaiNhat(tre * 40)
                                        .soThangTuLanTreGanNhat(thangTuTre)
                                        .tongDuNo(hanMuc).tongHanMuc(hanMuc)
                                        .duNoTheTinDung(0).hanMucThe(0)
                                        .ngayMoQuanHeDauTien(MauHoSo.truocDay(namQuanHe))
                                        .soLanTraCuu6Thang(tre)
                                        .soHopDongMoMoi6Thang(tre)
                                        .soHopDongDangCo(tre)
                                        .soLoaiSanPham(tre)
                                        .build();

                                assertThat(boTinhDiem.tinh(h).diemCic())
                                        .as("nhomNo=%s tre=%d hanMuc=%d thangTuTre=%d nam=%.1f",
                                                nhomNo, tre, hanMuc, thangTuTre, namQuanHe)
                                        .isBetween(150, 750);
                            }
                        }
                    }
                }
            }
        }

        @Test
        @DisplayName("Hồ sơ hoàn hảo tuyệt đối chạm gần trần thang điểm")
        void hoSoHoanHaoChamTran() {
            HoSoTinDung h = MauHoSo.sach()
                    .tongDuNo(0).tongHanMuc(1_000_000_000L)
                    .duNoTheTinDung(0).hanMucThe(100_000_000L)
                    .ngayMoQuanHeDauTien(MauHoSo.truocDay(20.0))
                    .soLoaiSanPham(4).soHopDongDangCo(4)
                    .build();

            assertThat(boTinhDiem.tinh(h).diemCic()).isEqualTo(750);
        }

        @Test
        @DisplayName("Hồ sơ tệ tuyệt đối chạm sàn thang điểm")
        void hoSoTeChamSan() {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(5)
                    .soLanTreHan12Thang(20).soLanTreHan24Thang(20)
                    .soNgayTreDaiNhat(900).soThangTuLanTreGanNhat(0)
                    .tongDuNo(1_000_000_000L).tongHanMuc(1_000_000_000L)
                    .duNoTheTinDung(100_000_000L).hanMucThe(100_000_000L)
                    .ngayMoQuanHeDauTien(MauHoSo.NGAY_THAM_CHIEU)
                    .soLanTraCuu6Thang(20).soHopDongMoMoi6Thang(20)
                    .soHopDongDangCo(0).soLoaiSanPham(0)
                    .build();

            assertThat(boTinhDiem.tinh(h).diemCic()).isLessThan(250);
        }
    }
}

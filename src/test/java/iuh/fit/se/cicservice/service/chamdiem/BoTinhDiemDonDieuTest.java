package iuh.fit.se.cicservice.service.chamdiem;

import iuh.fit.se.cicservice.config.NapThamSo;
import iuh.fit.se.cicservice.entity.HoSoTinDung;
import iuh.fit.se.cicservice.hotro.MauHoSo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bước 3.8 — test đơn điệu. Bước quan trọng nhất của cả dự án.
 *
 * <p>Test giá trị đơn lẻ chỉ bắt lỗi tại đúng điểm đó. Test đơn điệu bắt được <b>lỗi dấu
 * và lỗi đảo ngưỡng</b> — loại lỗi khiến hồ sơ càng xấu điểm càng cao, mà đọc code thì
 * không thấy.
 *
 * <p>Nếu một test ở đây đỏ sau khi hiệu chuẩn ngưỡng ở bước 4.3 thì ngưỡng bị đặt ngược.
 * <b>Sửa ngưỡng, đừng sửa test.</b>
 */
class BoTinhDiemDonDieuTest {

    private BoTinhDiem boTinhDiem;

    @BeforeEach
    void chuanBi() {
        boTinhDiem = new BoTinhDiem(NapThamSo.tuApplicationYml());
    }

    private int diem(HoSoTinDung h) {
        return boTinhDiem.tinh(h).diemCic();
    }

    // ── Lịch sử trả nợ ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Thêm một lần trễ hạn thì điểm KHÔNG tăng")
    void themLanTreThiDiemKhongTang() {
        int truoc = Integer.MAX_VALUE;
        for (int soLanTre = 0; soLanTre <= 12; soLanTre++) {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(2)
                    .soLanTreHan12Thang(soLanTre)
                    .soLanTreHan24Thang(soLanTre)
                    .soNgayTreDaiNhat(30)
                    .soThangTuLanTreGanNhat(2)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai)
                    .as("soLanTreHan12Thang = %d", soLanTre)
                    .isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    @Test
    @DisplayName("Nhóm nợ càng cao thì điểm KHÔNG tăng")
    void nhomNoCaoHonThiDiemKhongTang() {
        int truoc = Integer.MAX_VALUE;
        for (int nhomNo = 1; nhomNo <= 5; nhomNo++) {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(nhomNo)
                    .soLanTreHan12Thang(1)
                    .soLanTreHan24Thang(1)
                    .soNgayTreDaiNhat(30)
                    .soThangTuLanTreGanNhat(6)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai).as("nhomNoCaoNhat = %d", nhomNo).isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    @Test
    @DisplayName("Quá hạn dài hơn thì điểm KHÔNG tăng")
    void quaHanDaiHonThiDiemKhongTang() {
        int truoc = Integer.MAX_VALUE;
        for (int soNgay = 0; soNgay <= 720; soNgay += 30) {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(3)
                    .soLanTreHan12Thang(1)
                    .soLanTreHan24Thang(1)
                    .soNgayTreDaiNhat(soNgay)
                    .soThangTuLanTreGanNhat(6)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai).as("soNgayTreDaiNhat = %d", soNgay).isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    @Test
    @DisplayName("Càng lâu kể từ lần trễ gần nhất thì điểm KHÔNG giảm")
    void hoiPhucCangLauThiDiemKhongGiam() {
        int truoc = Integer.MIN_VALUE;
        for (int soThang = 0; soThang <= 120; soThang += 6) {
            HoSoTinDung h = MauHoSo.sach()
                    .nhomNoCaoNhat(3)
                    .soLanTreHan12Thang(0)
                    .soLanTreHan24Thang(1)
                    .soNgayTreDaiNhat(95)
                    .soThangTuLanTreGanNhat(soThang)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai)
                    .as("soThangTuLanTreGanNhat = %d", soThang)
                    .isGreaterThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    // ── Dư nợ ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Tăng dư nợ trên cùng hạn mức thì điểm KHÔNG tăng")
    void tangDuNoThiDiemKhongTang() {
        long hanMuc = 1_000_000_000L;
        int truoc = Integer.MAX_VALUE;
        for (int phanTram = 0; phanTram <= 100; phanTram += 5) {
            HoSoTinDung h = MauHoSo.sach()
                    .tongDuNo(hanMuc / 100 * phanTram).tongHanMuc(hanMuc)
                    .duNoTheTinDung(0).hanMucThe(0)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai).as("dùng %d%% hạn mức", phanTram).isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    @Test
    @DisplayName("Tăng dư nợ thẻ trên cùng hạn mức thẻ thì điểm KHÔNG tăng")
    void tangDuNoTheThiDiemKhongTang() {
        long hanMucThe = 100_000_000L;
        int truoc = Integer.MAX_VALUE;
        for (int phanTram = 0; phanTram <= 100; phanTram += 5) {
            HoSoTinDung h = MauHoSo.sach()
                    .duNoTheTinDung(hanMucThe / 100 * phanTram).hanMucThe(hanMucThe)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai).as("dùng %d%% hạn mức thẻ", phanTram).isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    // ── Thời gian quan hệ tín dụng ───────────────────────────────────────────

    @Test
    @DisplayName("Tăng số năm lịch sử tín dụng thì điểm KHÔNG giảm")
    void tangSoNamLichSuThiDiemKhongGiam() {
        int truoc = Integer.MIN_VALUE;
        for (double soNam = 0.0; soNam <= 25.0; soNam += 0.5) {
            HoSoTinDung h = MauHoSo.sach()
                    .ngayMoQuanHeDauTien(MauHoSo.truocDay(soNam))
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai).as("số năm = %.1f", soNam).isGreaterThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    // ── Tín dụng mới ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Tăng số lượt tra cứu thì điểm KHÔNG tăng")
    void tangSoLuotTraCuuThiDiemKhongTang() {
        int truoc = Integer.MAX_VALUE;
        for (int soLuot = 0; soLuot <= 15; soLuot++) {
            HoSoTinDung h = MauHoSo.sach().soLanTraCuu6Thang(soLuot).build();

            int hienTai = diem(h);
            assertThat(hienTai).as("soLanTraCuu6Thang = %d", soLuot).isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    @Test
    @DisplayName("Tăng số hợp đồng mở mới thì điểm KHÔNG tăng")
    void tangSoHopDongMoMoiThiDiemKhongTang() {
        int truoc = Integer.MAX_VALUE;
        for (int soHopDong = 0; soHopDong <= 10; soHopDong++) {
            HoSoTinDung h = MauHoSo.sach().soHopDongMoMoi6Thang(soHopDong).build();

            int hienTai = diem(h);
            assertThat(hienTai)
                    .as("soHopDongMoMoi6Thang = %d", soHopDong)
                    .isLessThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    // ── Cơ cấu tín dụng ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Đa dạng thêm loại sản phẩm thì điểm KHÔNG giảm")
    void themLoaiSanPhamThiDiemKhongGiam() {
        int truoc = Integer.MIN_VALUE;
        for (int soLoai = 1; soLoai <= 6; soLoai++) {
            HoSoTinDung h = MauHoSo.sach()
                    .soHopDongDangCo(Math.max(soLoai, 3))
                    .soLoaiSanPham(soLoai)
                    .build();

            int hienTai = diem(h);
            assertThat(hienTai).as("soLoaiSanPham = %d", soLoai).isGreaterThanOrEqualTo(truoc);
            truoc = hienTai;
        }
    }

    // ── Bất biến xuyên nhóm ──────────────────────────────────────────────────

    @Test
    @DisplayName("Hồ sơ tín dụng mới luôn thấp hơn hồ sơ sạch có lịch sử dài")
    void hoSoMoiThapHonHoSoSachCoLichSu() {
        assertThat(diem(MauHoSo.moi().build()))
                .isLessThan(diem(MauHoSo.sach().build()));
    }

    @Test
    @DisplayName("Hồ sơ tín dụng mới cao hơn hồ sơ nợ xấu điển hình")
    void hoSoMoiCaoHonHoSoNoXauDienHinh() {
        // Nợ xấu thực tế đi kèm dùng gần hết hạn mức, không phải nợ xấu mà mọi thứ khác
        // hoàn hảo — xem ghi chú bên dưới về giới hạn của bộ trọng số FICO.
        HoSoTinDung noXau = MauHoSo.sach()
                .nhomNoCaoNhat(4)
                .soLanTreHan12Thang(4).soLanTreHan24Thang(5)
                .soNgayTreDaiNhat(200).soThangTuLanTreGanNhat(1)
                .tongDuNo(880_000_000L).tongHanMuc(1_000_000_000L)
                .duNoTheTinDung(88_000_000L).hanMucThe(100_000_000L)
                .ngayMoQuanHeDauTien(MauHoSo.truocDay(5.0))
                .soLanTraCuu6Thang(4).soHopDongMoMoi6Thang(2)
                .soHopDongDangCo(4).soLoaiSanPham(2)
                .build();

        assertThat(diem(MauHoSo.moi().build())).isGreaterThan(diem(noXau));
    }

    @Test
    @DisplayName("Nợ xấu mà 65% trọng số còn lại hoàn hảo thì vẫn trên hồ sơ mới — hệ quả "
            + "của bộ trọng số FICO, không phải lỗi")
    void noXauNhungPhanConLaiHoanHaoThiVanTrenHoSoMoi() {
        // Ghi lại hành vi này thành test để nó là một quyết định thiết kế được kiểm chứng,
        // chứ không phải một điều bất ngờ phát hiện lúc demo. Nhóm "lịch sử trả nợ" chiếm
        // 35%; nếu 65% còn lại đạt tối đa thì điểm sàn của hồ sơ đó vẫn quanh 530-540.
        // Muốn loại thẳng nhóm nợ xấu thì phải chặn ở tầng Rule Engine của VENTO bằng cổng
        // nhóm nợ, không phải bằng cách vặn trọng số ở đây.
        HoSoTinDung noXauNhungSachMoiThu = MauHoSo.sach()
                .nhomNoCaoNhat(4)
                .soLanTreHan12Thang(4).soLanTreHan24Thang(5)
                .soNgayTreDaiNhat(200).soThangTuLanTreGanNhat(1)
                .tongDuNo(0)
                .duNoTheTinDung(0)
                .build();

        assertThat(diem(noXauNhungSachMoiThu)).isGreaterThan(diem(MauHoSo.moi().build()));
    }
}

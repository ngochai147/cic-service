package iuh.fit.se.cicservice.support.chamdiem;

import iuh.fit.se.cicservice.config.ThamSoChamDiem;
import iuh.fit.se.cicservice.domain.HoSoTinDung;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Bộ tính điểm tín dụng CIC: 5 nhóm yếu tố → tổng có trọng số → thang 150–750.
 *
 * <h2>Tính tất định được chặn bằng kiểu dữ liệu, không bằng kỷ luật</h2>
 *
 * Constructor nhận đúng <b>một</b> thứ: {@link ThamSoChamDiem}. Không {@code Clock},
 * không {@code LocalDate}, không {@code Instant}. Muốn viết {@code LocalDate.now()}
 * trong lớp này thì phải cố tình thêm import — không phải sơ suất mà lọt được.
 *
 * <p>Ngày tham chiếu là {@code hieuLucTu} của chính bản ghi hồ sơ, nên
 * {@code diem = f(hồ sơ)} tuyệt đối: cùng một phiên bản hồ sơ, tra hôm nay hay
 * tra sang năm cũng ra đúng một con số.
 */
@Component
public class BoTinhDiem {

    private static final double NGAY_MOT_NAM = 365.25;
    private static final double DIEM_THANH_PHAN_TOI_DA = 100.0;

    private final ThamSoChamDiem thamSo;

    public BoTinhDiem(ThamSoChamDiem thamSo) {
        this.thamSo = thamSo;
    }

    // ── Điểm tổng ────────────────────────────────────────────────────────────

    public KetQuaChamDiem tinh(HoSoTinDung hoSo) {
        ThamSoChamDiem.TrongSo w = thamSo.getTrongSo();

        ThanhPhanDiem n1 = ThanhPhanDiem.cua(chamLichSuTraNo(hoSo), w.getLichSuTraNo());
        ThanhPhanDiem n2 = ThanhPhanDiem.cua(chamDuNo(hoSo), w.getDuNoHienTai());
        ThanhPhanDiem n3 = ThanhPhanDiem.cua(chamThoiGianQuanHe(hoSo), w.getThoiGianQuanHe());
        ThanhPhanDiem n4 = ThanhPhanDiem.cua(chamTinDungMoi(hoSo), w.getTinDungMoi());
        ThanhPhanDiem n5 = ThanhPhanDiem.cua(chamCoCauTinDung(hoSo), w.getCoCauTinDung());

        double tongDiem = n1.getDongGop() + n2.getDongGop() + n3.getDongGop()
                + n4.getDongGop() + n5.getDongGop();

        return new KetQuaChamDiem(n1, n2, n3, n4, n5, tongDiem, giangSangThangCic(tongDiem));
    }

    /** {@code 150 + tong/100 × 600}, làm tròn rồi clamp về [150, 750]. */
    int giangSangThangCic(double tongDiem) {
        ThamSoChamDiem.Thang thang = thamSo.getThang();
        int min = thang.getDiemToiThieu();
        int max = thang.getDiemToiDa();
        long diem = Math.round(min + tongDiem / DIEM_THANH_PHAN_TOI_DA * (max - min));
        return (int) Math.min(max, Math.max(min, diem));
    }

    // ── Nhóm 1: Lịch sử trả nợ (35%) ─────────────────────────────────────────

    /**
     * Điểm nền theo nhóm nợ, trừ phạt theo số lần trễ và mức độ trễ, rồi cộng lại một
     * phần theo thời gian đã trôi qua kể từ lần trễ gần nhất.
     *
     * <p>Hồi phục chỉ lấp được tối đa {@code tyLeHoiPhucToiDa} của khoảng hụt — một hồ sơ
     * từng nợ nhóm 5 không bao giờ trở lại 100 điểm dù đã sạch bao lâu.
     */
    public double chamLichSuTraNo(HoSoTinDung h) {
        ThamSoChamDiem.LichSuTraNo ts = thamSo.getLichSuTraNo();

        if (h.getNhomNoCaoNhat() == null) {
            return ts.getDiemNenChuaCoLichSu();
        }

        int nhomNo = Math.min(5, Math.max(1, h.getNhomNoCaoNhat()));
        double diemGoc = ts.getMocTheoNhomNo().get(nhomNo - 1);

        int tre12 = Math.max(0, h.getSoLanTreHan12Thang());
        int treCu = Math.max(0, h.getSoLanTreHan24Thang() - tre12);
        double phatTheoNgay = Math.min(
                ts.getPhatToiDaTheoNgayTre(),
                Math.max(0, h.getSoNgayTreDaiNhat()) * ts.getPhatMoiNgayTre());

        double phat = tre12 * ts.getPhatMoiLanTre12Thang()
                + treCu * ts.getPhatMoiLanTre24Thang()
                + phatTheoNgay;

        double truocHoiPhuc = clamp0100(diemGoc - phat);

        if (h.chuaTungTreHan()) {
            return truocHoiPhuc;
        }

        double tienDo = Math.min(1.0,
                (double) h.getSoThangTuLanTreGanNhat() / ts.getSoThangHoiPhucDayDu());
        double khoangHut = DIEM_THANH_PHAN_TOI_DA - truocHoiPhuc;

        return clamp0100(truocHoiPhuc + khoangHut * tienDo * ts.getTyLeHoiPhucToiDa());
    }

    // ── Nhóm 2: Dư nợ hiện tại (30%) ─────────────────────────────────────────

    /**
     * Trung bình có trọng số của tỉ lệ sử dụng tổng hạn mức và tỉ lệ sử dụng hạn mức thẻ.
     *
     * <p>Hạn mức bằng 0 nghĩa là <b>không có thông tin</b>, không phải "dùng 0%" — nên trả
     * điểm nền chứ không trả 100, và không có phép chia cho 0 nào xảy ra.
     */
    public double chamDuNo(HoSoTinDung h) {
        ThamSoChamDiem.DuNo ts = thamSo.getDuNo();
        List<ThamSoChamDiem.Moc> moc = ts.getMoc();

        Double diemTong = h.getTongHanMuc() > 0
                ? NoiSuyTuyenTinh.tai(moc, (double) h.getTongDuNo() / h.getTongHanMuc())
                : null;
        Double diemThe = h.getHanMucThe() > 0
                ? NoiSuyTuyenTinh.tai(moc, (double) h.getDuNoTheTinDung() / h.getHanMucThe())
                : null;

        if (diemTong == null && diemThe == null) {
            return ts.getDiemNenKhongCoHanMuc();
        }
        if (diemThe == null) {
            return clamp0100(diemTong);
        }
        if (diemTong == null) {
            return clamp0100(diemThe);
        }

        double tongTrongSo = ts.getTrongSoTong() + ts.getTrongSoThe();
        return clamp0100(
                (diemTong * ts.getTrongSoTong() + diemThe * ts.getTrongSoThe()) / tongTrongSo);
    }

    // ── Nhóm 3: Thời gian quan hệ tín dụng (15%) ─────────────────────────────

    /**
     * Số năm tính từ {@code ngayMoQuanHeDauTien} đến {@code hieuLucTu} của <b>chính bản
     * ghi</b> — không phải đến hôm nay. Cả bản ghi vốn đã là một ảnh chụp tại
     * {@code hieuLucTu}; đem riêng cột này so với hôm nay thì điểm sẽ tự trôi theo thời
     * gian dù không ai sửa dữ liệu.
     */
    public double chamThoiGianQuanHe(HoSoTinDung h) {
        ThamSoChamDiem.ThoiGianQuanHe ts = thamSo.getThoiGianQuanHe();

        if (h.chuaCoQuanHeTinDung()) {
            return ts.getDiemNenChuaCoQuanHe();
        }

        long soNgay = ChronoUnit.DAYS.between(h.getNgayMoQuanHeDauTien(), h.getHieuLucTu());
        double soNam = Math.max(0.0, soNgay / NGAY_MOT_NAM);

        return clamp0100(NoiSuyTuyenTinh.tai(ts.getMoc(), soNam));
    }

    // ── Nhóm 4: Tín dụng mới (10%) ───────────────────────────────────────────

    public double chamTinDungMoi(HoSoTinDung h) {
        ThamSoChamDiem.TinDungMoi ts = thamSo.getTinDungMoi();

        double diem = ts.getDiemGoc()
                - Math.max(0, h.getSoLanTraCuu6Thang()) * ts.getPhatMoiLanTraCuu()
                - Math.max(0, h.getSoHopDongMoMoi6Thang()) * ts.getPhatMoiHopDongMoi();

        return clamp0100(diem);
    }

    // ── Nhóm 5: Cơ cấu tín dụng (10%) ────────────────────────────────────────

    /**
     * Không có hợp đồng nào thì không có cơ cấu nào để đánh giá → điểm nền. Đây là một
     * trong hai chỗ duy nhất phân biệt "chưa có gì xấu" với "đã chứng minh là tốt".
     */
    public double chamCoCauTinDung(HoSoTinDung h) {
        ThamSoChamDiem.CoCauTinDung ts = thamSo.getCoCauTinDung();

        if (h.getSoHopDongDangCo() <= 0) {
            return ts.getDiemNenKhongCoHopDong();
        }

        List<Double> moc = ts.getMocTheoSoLoaiSanPham();
        int soLoai = Math.max(1, h.getSoLoaiSanPham());
        return clamp0100(moc.get(Math.min(soLoai, moc.size()) - 1));
    }

    // ─────────────────────────────────────────────────────────────────────────

    private static double clamp0100(double x) {
        return Math.min(DIEM_THANH_PHAN_TOI_DA, Math.max(0.0, x));
    }
}

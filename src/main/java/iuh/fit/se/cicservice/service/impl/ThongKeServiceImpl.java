package iuh.fit.se.cicservice.service.impl;

import iuh.fit.se.cicservice.config.ThamSoChamDiem;
import iuh.fit.se.cicservice.config.ThamSoMoPhong;
import iuh.fit.se.cicservice.domain.HoSoTinDung;
import iuh.fit.se.cicservice.dto.response.CauHinhResponse;
import iuh.fit.se.cicservice.dto.response.ThongKeResponse;
import iuh.fit.se.cicservice.dto.response.ThongKeResponse.MucPhanBo;
import iuh.fit.se.cicservice.repository.HoSoTinDungRepository;
import iuh.fit.se.cicservice.service.ThongKeService;
import iuh.fit.se.cicservice.support.chamdiem.BoTinhDiem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thống kê tổng quan và cấu hình đang chạy — phục vụ bảng điều khiển.
 *
 * <p>Điểm được tính lại tại đây chứ không đọc từ đâu cả, đúng như mọi chỗ khác. Nhưng
 * <b>không</b> ghi nhật ký: nhật ký chỉ dành cho lượt tra cứu thật của một CCCD cụ thể.
 */
@Service
@RequiredArgsConstructor
public class ThongKeServiceImpl implements ThongKeService {

    /** Mốc từ giai đoạn hiệu chuẩn, dùng làm số liệu tham khảo. */
    public static final int NGUONG_THAM_CHIEU = 431;

    private static final int NHOM_NO_XAU_TU = 3;

    private final HoSoTinDungRepository hoSoRepo;
    private final BoTinhDiem boTinhDiem;
    private final ThamSoChamDiem thamSoChamDiem;
    private final ThamSoMoPhong thamSoMoPhong;

    @Override
    @Transactional(readOnly = true)
    public ThongKeResponse thongKe() {
        List<HoSoTinDung> hienHanh = hoSoRepo.layToanBoPhienBanMoiNhat();
        long tongBanGhi = hoSoRepo.count();
        long tongCccd = hoSoRepo.demSoCccd();

        if (hienHanh.isEmpty()) {
            return new ThongKeResponse(tongBanGhi, tongCccd, 0, 0, 0, 0, 0, 0,
                    NGUONG_THAM_CHIEU, phanBoNhomNo(Map.of(), 0), List.of());
        }

        Map<Integer, Long> demNhomNo = new LinkedHashMap<>();
        long[] demDaiDiem = new long[DAI_DIEM.size()];
        long soNoXau = 0;
        long soDuoiNguong = 0;
        long tongDiem = 0;
        int thapNhat = Integer.MAX_VALUE;
        int caoNhat = Integer.MIN_VALUE;

        for (HoSoTinDung hoSo : hienHanh) {
            int diem = boTinhDiem.tinh(hoSo).getDiemCic();

            tongDiem += diem;
            thapNhat = Math.min(thapNhat, diem);
            caoNhat = Math.max(caoNhat, diem);
            if (diem < NGUONG_THAM_CHIEU) {
                soDuoiNguong++;
            }
            demDaiDiem[chiSoDaiDiem(diem)]++;

            // khoá 0 gom nhóm "chưa có quan hệ tín dụng" (nhomNoCaoNhat = null)
            int khoa = hoSo.getNhomNoCaoNhat() == null ? 0 : hoSo.getNhomNoCaoNhat();
            demNhomNo.merge(khoa, 1L, Long::sum);
            if (khoa >= NHOM_NO_XAU_TU) {
                soNoXau++;
            }
        }

        int soHoSo = hienHanh.size();
        return new ThongKeResponse(
                tongBanGhi,
                tongCccd,
                soHoSo,
                lamTron((double) tongDiem / soHoSo, 1),
                thapNhat,
                caoNhat,
                lamTron(100.0 * soNoXau / soHoSo, 1),
                lamTron(100.0 * soDuoiNguong / soHoSo, 1),
                NGUONG_THAM_CHIEU,
                phanBoNhomNo(demNhomNo, soHoSo),
                phanBoDaiDiem(demDaiDiem, soHoSo));
    }

    @Override
    @Transactional(readOnly = true)
    public CauHinhResponse cauHinh() {
        ThamSoChamDiem.TrongSo w = thamSoChamDiem.getTrongSo();

        return new CauHinhResponse(
                List.of(
                        new CauHinhResponse.TrongSoNhom(
                                "lichSuTraNo", "Lịch sử trả nợ", w.getLichSuTraNo()),
                        new CauHinhResponse.TrongSoNhom(
                                "duNoHienTai", "Dư nợ hiện tại", w.getDuNoHienTai()),
                        new CauHinhResponse.TrongSoNhom(
                                "thoiGianQuanHe", "Thời gian quan hệ tín dụng",
                                w.getThoiGianQuanHe()),
                        new CauHinhResponse.TrongSoNhom(
                                "tinDungMoi", "Tín dụng mới", w.getTinDungMoi()),
                        new CauHinhResponse.TrongSoNhom(
                                "coCauTinDung", "Cơ cấu tín dụng", w.getCoCauTinDung())),
                thamSoChamDiem.getThang().getDiemToiThieu(),
                thamSoChamDiem.getThang().getDiemToiDa(),
                new CauHinhResponse.MoPhong(
                        thamSoMoPhong.getDoTreMs(),
                        thamSoMoPhong.getTyLeLoi(),
                        thamSoMoPhong.dangBat()));
    }

    // -- Phân bố ---------------------------------------------------------------

    private static final List<String> TEN_NHOM_NO = List.of(
            "Chưa có quan hệ tín dụng",
            "Nhóm 1 — Tiêu chuẩn",
            "Nhóm 2 — Cần chú ý",
            "Nhóm 3 — Dưới tiêu chuẩn",
            "Nhóm 4 — Nghi ngờ",
            "Nhóm 5 — Mất vốn");

    @Getter
    @AllArgsConstructor
    private static class DaiDiem {
        private final String nhan;
        private final int tu;
        private final int den;
    }

    private static final List<DaiDiem> DAI_DIEM = List.of(
            new DaiDiem("150–300", 150, 300),
            new DaiDiem("301–430", 301, 430),
            new DaiDiem("431–550", 431, 550),
            new DaiDiem("551–650", 551, 650),
            new DaiDiem("651–750", 651, 750));

    private static int chiSoDaiDiem(int diem) {
        for (int i = 0; i < DAI_DIEM.size(); i++) {
            if (diem <= DAI_DIEM.get(i).getDen()) {
                return i;
            }
        }
        return DAI_DIEM.size() - 1;
    }

    private static List<MucPhanBo> phanBoNhomNo(Map<Integer, Long> dem, int tong) {
        List<MucPhanBo> ketQua = new ArrayList<>();
        for (int khoa = 0; khoa < TEN_NHOM_NO.size(); khoa++) {
            long soLuong = dem.getOrDefault(khoa, 0L);
            ketQua.add(new MucPhanBo(TEN_NHOM_NO.get(khoa), soLuong,
                    tong == 0 ? 0 : lamTron(100.0 * soLuong / tong, 1)));
        }
        return ketQua;
    }

    private static List<MucPhanBo> phanBoDaiDiem(long[] dem, int tong) {
        List<MucPhanBo> ketQua = new ArrayList<>();
        for (int i = 0; i < DAI_DIEM.size(); i++) {
            ketQua.add(new MucPhanBo(DAI_DIEM.get(i).getNhan(), dem[i],
                    tong == 0 ? 0 : lamTron(100.0 * dem[i] / tong, 1)));
        }
        return ketQua;
    }

    private static double lamTron(double x, int soChuSo) {
        double heSo = Math.pow(10, soChuSo);
        return Math.round(x * heSo) / heSo;
    }
}

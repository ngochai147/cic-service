package iuh.fit.se.cicservice.service.impl;

import iuh.fit.se.cicservice.domain.HoSoTinDung;
import iuh.fit.se.cicservice.domain.NhatKyTraCuu;
import iuh.fit.se.cicservice.dto.response.DiemTinDungResponse;
import iuh.fit.se.cicservice.dto.response.HoSoThoResponse;
import iuh.fit.se.cicservice.dto.response.PhanRaResponse;
import iuh.fit.se.cicservice.dto.response.ThanhPhanResponse;
import iuh.fit.se.cicservice.repository.HoSoTinDungRepository;
import iuh.fit.se.cicservice.repository.NhatKyTraCuuRepository;
import iuh.fit.se.cicservice.service.HoSoService;
import iuh.fit.se.cicservice.service.TraCuuService;
import iuh.fit.se.cicservice.support.KiemTraCccd;
import iuh.fit.se.cicservice.support.chamdiem.BoTinhDiem;
import iuh.fit.se.cicservice.support.chamdiem.KetQuaChamDiem;
import iuh.fit.se.cicservice.support.chamdiem.ThanhPhanDiem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Luồng tra cứu điểm tín dụng.
 *
 * <pre>
 * validate CCCD
 *   -> tìm phiên bản mới nhất
 *        tìm thấy     -> dùng luôn
 *        không thấy   -> dựng hồ sơ tín dụng mới, LƯU vào DB
 *   -> BoTinhDiem.tinh(hoSo)
 *   -> ghi nhat_ky_tra_cuu
 *   -> 200 OK
 * </pre>
 *
 * <p>Không có nhánh nào trả 404. CCCD chưa tồn tại không phải lỗi.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TraCuuServiceImpl implements TraCuuService {

    private final HoSoTinDungRepository hoSoRepo;
    private final NhatKyTraCuuRepository nhatKyRepo;
    private final HoSoService hoSoService;
    private final BoTinhDiem boTinhDiem;
    private final Clock clock;

    @Override
    @Transactional
    public DiemTinDungResponse traCuu(String soCccdThoTuc, boolean chiTiet) {
        String soCccd = KiemTraCccd.chuanHoa(soCccdThoTuc);

        HoSoTinDung hoSo = layHoacDungHoSo(soCccd);
        KetQuaChamDiem ketQua = boTinhDiem.tinh(hoSo);

        OffsetDateTime thoiDiem = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        nhatKyRepo.save(NhatKyTraCuu.builder()
                .soCccd(soCccd)
                .diemTraVe(ketQua.getDiemCic())
                .phienBanSuDung(hoSo.getPhienBan())
                .thoiDiem(thoiDiem)
                .build());

        if (!chiTiet) {
            return DiemTinDungResponse.gon(soCccd, ketQua.getDiemCic(), thoiDiem);
        }
        return new DiemTinDungResponse(soCccd, ketQua.getDiemCic(), hoSo.getPhienBan(),
                thoiDiem, phanRa(ketQua), hoSoTho(hoSo));
    }

    /**
     * Trả phiên bản mới nhất, hoặc dựng và lưu hồ sơ tín dụng mới nếu CCCD chưa có.
     *
     * <p>Chỉ lưu khi <b>chưa</b> có dòng nào cho CCCD đó. Lượt tra thứ hai đọc lại đúng
     * dòng vừa lưu chứ không sinh phiên bản mới — nếu sai chỗ này thì mỗi lượt tra cứu
     * đẻ ra một phiên bản rác.
     */
    private HoSoTinDung layHoacDungHoSo(String soCccd) {
        return hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(soCccd)
                .orElseGet(() -> luuHoSoMoi(soCccd));
    }

    private HoSoTinDung luuHoSoMoi(String soCccd) {
        try {
            HoSoTinDung daLuu = hoSoRepo.saveAndFlush(hoSoService.dungHoSoMoi(soCccd));
            log.info("CCCD {} chưa có trong dữ liệu, đã dựng hồ sơ tín dụng mới phiên bản 1",
                    soCccd);
            return daLuu;
        } catch (DataIntegrityViolationException ex) {
            // Hai lượt tra song song cùng một CCCD lạ: một lượt thắng, lượt kia đọc lại.
            return hoSoRepo.findTopBySoCccdOrderByPhienBanDesc(soCccd).orElseThrow(() -> ex);
        }
    }

    // -- Ánh xạ sang DTO ------------------------------------------------------

    private static HoSoThoResponse hoSoTho(HoSoTinDung h) {
        Integer soThangQuanHe = null;
        if (h.getNgayMoQuanHeDauTien() != null) {
            soThangQuanHe = (int) ChronoUnit.MONTHS.between(
                    h.getNgayMoQuanHeDauTien(), h.getHieuLucTu());
        }
        return new HoSoThoResponse(
                h.getSoLanTreHan24Thang(),
                h.getSoThangTuLanTreGanNhat(),
                h.getSoNgayTreDaiNhat(),
                h.getNhomNoCaoNhat(),
                h.getTongDuNo(),
                h.getDuNoTheTinDung(),
                h.getHanMucThe(),
                h.getSoLanTraCuu6Thang(),
                h.getSoHopDongDangCo(),
                soThangQuanHe);
    }

    private static PhanRaResponse phanRa(KetQuaChamDiem k) {
        return new PhanRaResponse(
                thanhPhan(k.getLichSuTraNo()),
                thanhPhan(k.getDuNoHienTai()),
                thanhPhan(k.getThoiGianQuanHe()),
                thanhPhan(k.getTinDungMoi()),
                thanhPhan(k.getCoCauTinDung()),
                lamTron(k.getTongDiem(), 2));
    }

    private static ThanhPhanResponse thanhPhan(ThanhPhanDiem t) {
        return new ThanhPhanResponse(
                lamTron(t.getDiem(), 1), t.getTrongSo(), lamTron(t.getDongGop(), 2));
    }

    /** Làm tròn chỉ để hiển thị. Bộ tính điểm bên trong luôn dùng giá trị đầy đủ. */
    private static double lamTron(double x, int soChuSo) {
        double heSo = Math.pow(10, soChuSo);
        return Math.round(x * heSo) / heSo;
    }
}

package iuh.fit.se.cicservice.service.impl;

import iuh.fit.se.cicservice.dto.response.NhatKyResponse;
import iuh.fit.se.cicservice.repository.NhatKyTraCuuRepository;
import iuh.fit.se.cicservice.service.NhatKyService;
import iuh.fit.se.cicservice.support.KiemTraCccd;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

/** Truy vấn nhật ký tra cứu. Cả ba tham số lọc đều tuỳ chọn. */
@Service
@RequiredArgsConstructor
public class NhatKyServiceImpl implements NhatKyService {

    /** Hai mốc bao trọn mọi dữ liệu có thể có, dùng khi người gọi không chặn đầu nào. */
    private static final OffsetDateTime MOC_XA_NHAT_TRUOC =
            OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime MOC_XA_NHAT_SAU =
            OffsetDateTime.of(9999, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);

    private final NhatKyTraCuuRepository nhatKyRepo;
    private final Clock clock;

    /**
     * @param soCccd lọc theo CCCD, {@code null} = mọi CCCD
     * @param tu     tính từ 00:00 của ngày này, {@code null} = không chặn dưới
     * @param den    tính đến hết 23:59:59 của ngày này, {@code null} = không chặn trên
     */
    @Override
    @Transactional(readOnly = true)
    public List<NhatKyResponse> timNhatKy(String soCccd, LocalDate tu, LocalDate den) {
        // "Không lọc" được diễn đạt bằng giá trị bao trọn dải, không bằng null — xem ghi chú
        // ở NhatKyTraCuuRepository.timTheoDieuKien về kiểu tham số trên PostgreSQL.
        String mauCccd = (soCccd == null || soCccd.isBlank())
                ? "%"
                : KiemTraCccd.chuanHoa(soCccd);

        ZoneId muiGio = clock.getZone();
        OffsetDateTime moc0 = tu == null
                ? MOC_XA_NHAT_TRUOC
                : tu.atStartOfDay(muiGio).toOffsetDateTime();
        OffsetDateTime moc1 = den == null
                ? MOC_XA_NHAT_SAU
                : den.plusDays(1).atStartOfDay(muiGio).minusNanos(1).toOffsetDateTime();

        return nhatKyRepo.timTheoDieuKien(mauCccd, moc0, moc1).stream()
                .map(NhatKyResponse::cua)
                .toList();
    }
}

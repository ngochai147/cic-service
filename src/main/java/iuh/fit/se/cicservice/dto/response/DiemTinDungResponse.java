package iuh.fit.se.cicservice.dto.response;

import lombok.*;
import java.time.OffsetDateTime;

/**
 * Phản hồi của endpoint chính.
 *
 * <p>Bản gọn để {@code phienBanHoSo}, {@code phanRa} và {@code hoSo} là {@code null};
 * cấu hình Jackson {@code non_null} lược chúng khỏi JSON.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DiemTinDungResponse {
    private String soCccd;
    private int diemCic;
    private Integer phienBanHoSo;
    private OffsetDateTime thoiDiemTraCuu;
    private PhanRaResponse phanRa;
    private HoSoThoResponse hoSo;

    public static DiemTinDungResponse gon(String soCccd, int diemCic, OffsetDateTime thoiDiem) {
        return new DiemTinDungResponse(soCccd, diemCic, null, thoiDiem, null, null);
    }
}

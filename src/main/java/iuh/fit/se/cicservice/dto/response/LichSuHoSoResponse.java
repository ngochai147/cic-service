package iuh.fit.se.cicservice.dto.response;

import lombok.*;
import java.util.List;

/** Toàn bộ phiên bản của một CCCD, cũ → mới. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LichSuHoSoResponse {
    private String soCccd;
    private int soPhienBan;
    private List<HoSoResponse> phienBan;
}

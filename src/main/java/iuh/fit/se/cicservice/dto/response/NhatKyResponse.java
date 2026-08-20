package iuh.fit.se.cicservice.dto.response;

import iuh.fit.se.cicservice.domain.NhatKyTraCuu;
import lombok.*;
import java.time.OffsetDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class NhatKyResponse {
    private Long id;
    private String soCccd;
    private int diemTraVe;
    private int phienBanSuDung;
    private OffsetDateTime thoiDiem;

    public static NhatKyResponse cua(NhatKyTraCuu n) {
        return new NhatKyResponse(n.getId(), n.getSoCccd(), n.getDiemTraVe(),
                n.getPhienBanSuDung(), n.getThoiDiem());
    }
}

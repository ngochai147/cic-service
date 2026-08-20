package iuh.fit.se.cicservice.dto.response;

import lombok.*;
import java.util.List;

/**
 * Cấu hình đang chạy của bộ tính điểm, chỉ đọc.
 *
 * <p>Không có endpoint sửa: mọi ngưỡng nằm trong application.yml và chỉ đổi bằng cách sửa
 * cấu hình rồi khởi động lại. Đó là chủ ý — điểm phải là hàm của hồ sơ, không phải hàm của
 * trạng thái runtime mà ai cũng vặn được.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CauHinhResponse {
    private List<TrongSoNhom> trongSo;
    private int diemToiThieu;
    private int diemToiDa;
    private MoPhong moPhong;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class TrongSoNhom {
        private String ma;
        private String ten;
        private double trongSo;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class MoPhong {
        private long doTreMs;
        private double tyLeLoi;
        private boolean dangBat;
    }
}

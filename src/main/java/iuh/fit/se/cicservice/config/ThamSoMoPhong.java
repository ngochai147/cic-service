package iuh.fit.se.cicservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mô phỏng sự cố hạ tầng của CIC thật (độ trễ, lỗi 503).
 *
 * <p>Số ngẫu nhiên chỉ tồn tại ở đây — tầng interceptor, hoàn toàn ngoài bộ tính
 * điểm. Mặc định tắt cả hai, khi đó toàn hệ thống không có ngẫu nhiên nào.
 */
@ConfigurationProperties(prefix = "cic.mo-phong")
@Getter
@Setter
public class ThamSoMoPhong {

    /** Độ trễ nhân tạo chèn vào mỗi request, đơn vị ms. 0 = tắt. */
    private long doTreMs = 0;

    /** Tỉ lệ request trả 503, trong [0, 1]. 0 = tắt. */
    private double tyLeLoi = 0.0;

    public boolean dangBat() {
        return doTreMs > 0 || tyLeLoi > 0;
    }
}

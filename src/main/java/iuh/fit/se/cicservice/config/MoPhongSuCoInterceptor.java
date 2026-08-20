package iuh.fit.se.cicservice.config;

import iuh.fit.se.cicservice.exception.CicKhongKhaDungException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Mô phỏng độ trễ và sự cố của CIC thật, để bên tiêu thụ tập xử lý timeout / retry /
 * fallback.
 *
 * <p><b>Đây là nơi duy nhất trong toàn hệ thống có số ngẫu nhiên.</b> Nó nằm ở tầng
 * interceptor, hoàn toàn ngoài {@code BoTinhDiem}, nên không phá tính tất định của điểm:
 * request nào đi qua được thì vẫn nhận đúng con số như khi tắt mô phỏng. Mặc định tắt cả
 * hai tham số, khi đó hệ thống không có ngẫu nhiên nào.
 */
public class MoPhongSuCoInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(MoPhongSuCoInterceptor.class);

    private final ThamSoMoPhong thamSo;

    public MoPhongSuCoInterceptor(ThamSoMoPhong thamSo) {
        this.thamSo = thamSo;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        if (thamSo.getDoTreMs() > 0) {
            try {
                Thread.sleep(thamSo.getDoTreMs());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        if (thamSo.getTyLeLoi() > 0
                && ThreadLocalRandom.current().nextDouble() < thamSo.getTyLeLoi()) {
            log.warn("Mô phỏng sự cố: trả 503 cho {} {}",
                    request.getMethod(), request.getRequestURI());
            throw new CicKhongKhaDungException(
                    "Hệ thống CIC tạm thời không khả dụng, vui lòng thử lại sau");
        }
        return true;
    }
}

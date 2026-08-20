package iuh.fit.se.cicservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CauHinhWeb implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(CauHinhWeb.class);

    private final ThamSoMoPhong thamSoMoPhong;

    public CauHinhWeb(ThamSoMoPhong thamSoMoPhong) {
        this.thamSoMoPhong = thamSoMoPhong;
    }

    /** Chỉ gắn interceptor mô phỏng khi có ít nhất một tham số được bật. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        if (!thamSoMoPhong.dangBat()) {
            return;
        }
        log.warn("Chế độ mô phỏng sự cố ĐANG BẬT: do-tre-ms={} ty-le-loi={}",
                thamSoMoPhong.getDoTreMs(), thamSoMoPhong.getTyLeLoi());
        registry.addInterceptor(new MoPhongSuCoInterceptor(thamSoMoPhong))
                .addPathPatterns("/api/**");
    }
}

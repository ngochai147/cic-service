package iuh.fit.se.cicservice.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableConfigurationProperties({ThamSoChamDiem.class, ThamSoMoPhong.class})
public class CauHinhChung {

    public static final ZoneId MUI_GIO = ZoneId.of("Asia/Ho_Chi_Minh");

    /**
     * Đồng hồ duy nhất của hệ thống.
     *
     * <p><b>Chỉ được dùng ở hai chỗ:</b> đóng dấu {@code hieuLucTu} khi tạo phiên bản
     * hồ sơ, và đóng dấu {@code thoiDiem} của nhật ký tra cứu.
     *
     * <p>Tuyệt đối <b>không</b> truyền bean này vào package {@code service.chamdiem}.
     * Ranh giới đó là thứ bảo đảm điểm của một phiên bản hồ sơ không tự trôi theo
     * thời gian thực.
     */
    @Bean
    public Clock clock() {
        return Clock.system(MUI_GIO);
    }
}

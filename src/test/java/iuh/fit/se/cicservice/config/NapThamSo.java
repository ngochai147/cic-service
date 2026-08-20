package iuh.fit.se.cicservice.config;

import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Nạp {@link ThamSoChamDiem} trực tiếp từ {@code application.yml} của main, không cần
 * dựng Spring context.
 *
 * <p>Điểm quan trọng: test đơn vị của bộ tính điểm chấm bằng <b>đúng bộ ngưỡng đang chạy
 * production</b>. Nếu vòng hiệu chuẩn ở giai đoạn 4 sửa một con số trong yml mà làm vỡ
 * tính đơn điệu, test đơn điệu ở bước 3.8 đỏ ngay — chứ không âm thầm xanh vì test dùng
 * một bộ tham số riêng.
 *
 * <p>Lớp này nằm trong package {@code config} để gọi được {@code kiemTraCauHinh()}.
 */
public final class NapThamSo {

    private NapThamSo() {
    }

    public static ThamSoChamDiem tuApplicationYml() {
        StandardEnvironment moiTruong = new StandardEnvironment();
        try {
            List<PropertySource<?>> nguon = new YamlPropertySourceLoader()
                    .load("application.yml", new ClassPathResource("application.yml"));
            nguon.forEach(moiTruong.getPropertySources()::addLast);
        } catch (IOException ex) {
            throw new UncheckedIOException("Không đọc được application.yml của main", ex);
        }

        ThamSoChamDiem thamSo = Binder.get(moiTruong)
                .bind("cic.cham-diem", ThamSoChamDiem.class)
                .orElseThrow(() -> new IllegalStateException(
                        "application.yml không có khối cic.cham-diem"));

        thamSo.kiemTraCauHinh();
        return thamSo;
    }
}

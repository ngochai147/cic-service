package iuh.fit.se.cicservice.controller;

import iuh.fit.se.cicservice.dto.response.CauHinhResponse;
import iuh.fit.se.cicservice.dto.response.ThongKeResponse;
import iuh.fit.se.cicservice.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Hai endpoint chỉ đọc phục vụ bảng điều khiển. */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HeThongController {

    private final ThongKeService thongKeService;

    /** Thống kê trên phiên bản hiện hành của mọi CCCD. */
    @GetMapping("/thong-ke")
    public ResponseEntity<ThongKeResponse> thongKe() {
        return ResponseEntity.ok(thongKeService.thongKe());
    }

    /**
     * Cấu hình đang chạy của bộ tính điểm.
     *
     * <p>Chỉ đọc, không có endpoint sửa. Mọi ngưỡng nằm trong {@code application.yml};
     * đổi cấu hình rồi khởi động lại là cách duy nhất.
     */
    @GetMapping("/cau-hinh")
    public ResponseEntity<CauHinhResponse> cauHinh() {
        return ResponseEntity.ok(thongKeService.cauHinh());
    }
}

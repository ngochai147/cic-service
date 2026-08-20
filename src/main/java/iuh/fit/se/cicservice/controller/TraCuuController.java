package iuh.fit.se.cicservice.controller;

import iuh.fit.se.cicservice.dto.response.DiemTinDungResponse;
import iuh.fit.se.cicservice.service.TraCuuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Endpoint chính của service. */
@RestController
@RequestMapping("/api/v1/diem-tin-dung")
@RequiredArgsConstructor
public class TraCuuController {

    private final TraCuuService traCuuService;

    /**
     * Tra điểm tín dụng CIC theo số CCCD.
     *
     * <p>Luôn trả 200 với một CCCD hợp lệ, kể cả khi CCCD chưa có trong dữ liệu — khi đó
     * hệ thống dựng hồ sơ tín dụng mới và chấm điểm nền.
     *
     * @param chiTiet {@code true} thì trả kèm bảng phân rã 5 nhóm yếu tố
     */
    @GetMapping("/{soCccd}")
    public ResponseEntity<DiemTinDungResponse> traCuu(
            @PathVariable String soCccd,
            @RequestParam(defaultValue = "false") boolean chiTiet) {
        return ResponseEntity.ok(traCuuService.traCuu(soCccd, chiTiet));
    }
}

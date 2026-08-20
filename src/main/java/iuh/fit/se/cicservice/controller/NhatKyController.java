package iuh.fit.se.cicservice.controller;

import iuh.fit.se.cicservice.dto.response.NhatKyResponse;
import iuh.fit.se.cicservice.service.NhatKyService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/nhat-ky")
@RequiredArgsConstructor
public class NhatKyController {

    private final NhatKyService nhatKyService;

    /**
     * Nhật ký tra cứu, mới nhất trước.
     *
     * @param tu  ngày bắt đầu, dạng {@code yyyy-MM-dd}, tính từ 00:00
     * @param den ngày kết thúc, dạng {@code yyyy-MM-dd}, tính đến hết ngày
     */
    @GetMapping
    public ResponseEntity<List<NhatKyResponse>> tim(
            @RequestParam(required = false) String soCccd,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tu,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate den) {
        return ResponseEntity.ok(nhatKyService.timNhatKy(soCccd, tu, den));
    }
}

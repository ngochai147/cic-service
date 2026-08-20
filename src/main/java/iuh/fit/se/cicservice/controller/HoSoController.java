package iuh.fit.se.cicservice.controller;

import iuh.fit.se.cicservice.dto.request.TaoHoSoRequest;
import iuh.fit.se.cicservice.dto.response.HoSoResponse;
import iuh.fit.se.cicservice.dto.response.HoSoTomTatResponse;
import iuh.fit.se.cicservice.dto.response.LichSuHoSoResponse;
import iuh.fit.se.cicservice.dto.response.TrangResponse;
import iuh.fit.se.cicservice.service.HoSoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Endpoint phụ trợ: xem hồ sơ thô và thêm phiên bản mới. */
@RestController
@RequestMapping("/api/v1/ho-so")
@RequiredArgsConstructor
public class HoSoController {

    private final HoSoService hoSoService;

    /**
     * Danh sách phiên bản hiện hành của mọi CCCD, kèm điểm.
     *
     * <p>Endpoint này phục vụ bảng điều khiển. Nó <b>không</b> ghi nhật ký tra cứu.
     *
     * @param tuKhoa   khớp một phần số CCCD hoặc họ tên
     * @param nhomNo   lọc theo nhóm nợ 1..5
     */
    @GetMapping
    public ResponseEntity<TrangResponse<HoSoTomTatResponse>> danhSach(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) Integer nhomNo,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "25") int kichThuoc) {
        return ResponseEntity.ok(hoSoService.timDanhSach(tuKhoa, nhomNo, trang, kichThuoc));
    }

    /**
     * Hồ sơ thô, phiên bản mới nhất.
     *
     * <p>CCCD chưa có trong dữ liệu vẫn trả 200 — nhất quán với endpoint tra cứu, không
     * có 404 ở đâu trong service này. Khi đó thân phản hồi là hồ sơ tín dụng mới mà hệ
     * thống <b>sẽ</b> dùng, và ghi rõ trong {@code ghiChu} rằng nó chưa được lưu. GET
     * không ghi dữ liệu; dòng thật chỉ được tạo khi có người tra điểm.
     */
    @GetMapping("/{soCccd}")
    public ResponseEntity<HoSoResponse> xemHoSo(@PathVariable String soCccd) {
        return ResponseEntity.ok(hoSoService.xemHoSo(soCccd));
    }

    /** Toàn bộ phiên bản của một CCCD, cũ đến mới. CCCD chưa có thì trả danh sách rỗng. */
    @GetMapping("/{soCccd}/lich-su")
    public ResponseEntity<LichSuHoSoResponse> xemLichSu(@PathVariable String soCccd) {
        return ResponseEntity.ok(hoSoService.xemLichSu(soCccd));
    }

    /**
     * Tạo phiên bản mới cho một CCCD: {@code phienBan = max + 1}, không dòng cũ nào bị
     * ghi đè.
     */
    @PostMapping
    public ResponseEntity<HoSoResponse> taoPhienBanMoi(@Valid @RequestBody TaoHoSoRequest yeuCau) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hoSoService.taoPhienBanMoi(yeuCau));
    }
}

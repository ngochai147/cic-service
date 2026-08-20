package iuh.fit.se.cicservice.exception;

import iuh.fit.se.cicservice.dto.response.LoiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Mọi lỗi ra khỏi service đều mang đúng một hình dạng: {@code {maLoi, thongDiep}}.
 *
 * <p>Cố ý <b>không</b> có handler nào trả 404: một CCCD chưa tồn tại không phải lỗi,
 * hệ thống dựng hồ sơ tín dụng mới và trả 200.
 */
@RestControllerAdvice
public class XuLyLoiToanCuc {

    private static final Logger log = LoggerFactory.getLogger(XuLyLoiToanCuc.class);

    @ExceptionHandler(CccdKhongHopLeException.class)
    public ResponseEntity<LoiResponse> cccdKhongHopLe(CccdKhongHopLeException ex) {
        return ResponseEntity.badRequest()
                .body(new LoiResponse(MaLoi.CCCD_KHONG_HOP_LE, ex.getMessage()));
    }

    @ExceptionHandler(DuLieuKhongHopLeException.class)
    public ResponseEntity<LoiResponse> duLieuKhongHopLe(DuLieuKhongHopLeException ex) {
        return ResponseEntity.badRequest()
                .body(new LoiResponse(MaLoi.DU_LIEU_KHONG_HOP_LE, ex.getMessage()));
    }

    /** Bean validation của {@code TaoHoSoRequest} trượt. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<LoiResponse> beanValidation(MethodArgumentNotValidException ex) {
        String thongDiep = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining("; "));
        if (thongDiep.isBlank()) {
            thongDiep = "Dữ liệu gửi lên không hợp lệ";
        }
        return ResponseEntity.badRequest()
                .body(new LoiResponse(MaLoi.DU_LIEU_KHONG_HOP_LE, thongDiep));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public ResponseEntity<LoiResponse> khongDocDuoc(Exception ex) {
        return ResponseEntity.badRequest().body(new LoiResponse(
                MaLoi.DU_LIEU_KHONG_HOP_LE, "Không đọc được dữ liệu gửi lên: " + ex.getMessage()));
    }

    @ExceptionHandler(CicKhongKhaDungException.class)
    public ResponseEntity<LoiResponse> cicKhongKhaDung(CicKhongKhaDungException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new LoiResponse(MaLoi.CIC_KHONG_KHA_DUNG, ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<LoiResponse> loiHeThong(Exception ex) {
        log.error("Lỗi hệ thống ngoài dự kiến", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new LoiResponse(MaLoi.LOI_HE_THONG,
                        "Lỗi hệ thống, vui lòng thử lại sau"));
    }
}

package iuh.fit.se.cicservice.exception;

/** Chế độ mô phỏng sự cố đang bật và lượt request này bị chọn để trả 503. */
public class CicKhongKhaDungException extends RuntimeException {

    public CicKhongKhaDungException(String thongDiep) {
        super(thongDiep);
    }
}

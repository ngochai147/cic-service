package iuh.fit.se.cicservice.exception;

/** Dữ liệu hồ sơ vi phạm một trong sáu ràng buộc nghiệp vụ. */
public class DuLieuKhongHopLeException extends RuntimeException {

    public DuLieuKhongHopLeException(String thongDiep) {
        super(thongDiep);
    }
}

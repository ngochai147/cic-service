package iuh.fit.se.cicservice.exception;

/** Số CCCD không đúng dạng 12 chữ số. */
public class CccdKhongHopLeException extends RuntimeException {

    public CccdKhongHopLeException(String thongDiep) {
        super(thongDiep);
    }
}

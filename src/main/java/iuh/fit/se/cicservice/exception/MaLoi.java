package iuh.fit.se.cicservice.exception;

/** Tập mã lỗi đóng. Bên tiêu thụ khớp theo mã, không khớp theo thông điệp. */
public final class MaLoi {

    public static final String CCCD_KHONG_HOP_LE = "CCCD_KHONG_HOP_LE";
    public static final String DU_LIEU_KHONG_HOP_LE = "DU_LIEU_KHONG_HOP_LE";
    public static final String CIC_KHONG_KHA_DUNG = "CIC_KHONG_KHA_DUNG";
    public static final String LOI_HE_THONG = "LOI_HE_THONG";

    private MaLoi() {
    }
}

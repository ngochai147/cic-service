package iuh.fit.se.cicservice.dto.response;

import lombok.*;
import java.util.List;

/**
 * Thống kê trên phiên bản mới nhất của mọi CCCD.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ThongKeResponse {
    private long tongBanGhi;
    private long tongCccd;
    private long tongHoSoHienHanh;
    private double diemTrungBinh;
    private int diemThapNhat;
    private int diemCaoNhat;
    private double tyLeNoXau;
    private double tyLeDuoiNguong;
    /** mốc 431 từ giai đoạn hiệu chuẩn. Đây là số liệu tham khảo, KHÔNG
     * phải ngưỡng duyệt vay — áp ngưỡng là việc của bên tiêu thụ */
    private int nguongThamChieu;
    private List<MucPhanBo> theoNhomNo;
    private List<MucPhanBo> theoDaiDiem;

    /** Một cột của biểu đồ phân bố. */
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class MucPhanBo {
        private String nhan;
        private long soLuong;
        private double tyLe;
    }
}

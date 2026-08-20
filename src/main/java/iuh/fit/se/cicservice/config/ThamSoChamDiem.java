package iuh.fit.se.cicservice.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Toàn bộ trọng số và ngưỡng của bộ tính điểm, nạp từ {@code application.yml}.
 *
 * <p>Vòng hiệu chuẩn ở giai đoạn 4 chỉ sửa file yml — không biên dịch lại.
 *
 * <p>Lớp này <b>không</b> chứa bất kỳ khái niệm thời gian thực nào. Đó là chủ ý:
 * nó là tham số duy nhất mà bộ tính điểm nhận qua constructor.
 */
@ConfigurationProperties(prefix = "cic.cham-diem")
@Getter
@Setter
public class ThamSoChamDiem {

    private static final double SAI_SO_TRONG_SO = 1e-9;

    private TrongSo trongSo = new TrongSo();
    private Thang thang = new Thang();
    private LichSuTraNo lichSuTraNo = new LichSuTraNo();
    private DuNo duNo = new DuNo();
    private ThoiGianQuanHe thoiGianQuanHe = new ThoiGianQuanHe();
    private TinDungMoi tinDungMoi = new TinDungMoi();
    private CoCauTinDung coCauTinDung = new CoCauTinDung();

    /**
     * Cấu hình sai thì service phải chết ngay lúc khởi động, chứ không trả điểm sai
     * suốt vòng đời tiến trình.
     */
    @PostConstruct
    void kiemTraCauHinh() {
        double tong = trongSo.tong();
        if (Math.abs(tong - 1.0) > SAI_SO_TRONG_SO) {
            throw new IllegalStateException(
                    "cic.cham-diem.trong-so: tổng 5 trọng số phải bằng 1.0 nhưng đang là " + tong);
        }
        if (thang.diemToiThieu >= thang.diemToiDa) {
            throw new IllegalStateException(
                    "cic.cham-diem.thang: diem-toi-thieu phải nhỏ hơn diem-toi-da");
        }
        if (lichSuTraNo.mocTheoNhomNo.size() != 5) {
            throw new IllegalStateException(
                    "cic.cham-diem.lich-su-tra-no.moc-theo-nhom-no phải có đúng 5 phần tử (nhóm 1..5)");
        }
        if (coCauTinDung.mocTheoSoLoaiSanPham.isEmpty()) {
            throw new IllegalStateException(
                    "cic.cham-diem.co-cau-tin-dung.moc-theo-so-loai-san-pham không được rỗng");
        }
        kiemTraMoc("cic.cham-diem.du-no.moc", duNo.moc);
        kiemTraMoc("cic.cham-diem.thoi-gian-quan-he.moc", thoiGianQuanHe.moc);
    }

    private static void kiemTraMoc(String duongDan, List<Moc> moc) {
        if (moc.size() < 2) {
            throw new IllegalStateException(duongDan + " phải có ít nhất 2 mốc");
        }
        for (int i = 1; i < moc.size(); i++) {
            if (moc.get(i).getX() <= moc.get(i - 1).getX()) {
                throw new IllegalStateException(duongDan + ": trục x phải tăng dần nghiêm ngặt");
            }
        }
    }

    /** Một mốc của đường gấp khúc dùng để nội suy điểm thành phần. */
    @Getter
    @Setter
    public static class Moc {
        private double x;
        private double y;

        public static Moc cua(double x, double y) {
            Moc moc = new Moc();
            moc.x = x;
            moc.y = y;
            return moc;
        }

        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }

    @Getter
    @Setter
    public static class TrongSo {
        private double lichSuTraNo = 0.35;
        private double duNoHienTai = 0.30;
        private double thoiGianQuanHe = 0.15;
        private double tinDungMoi = 0.10;
        private double coCauTinDung = 0.10;

        public double tong() {
            return lichSuTraNo + duNoHienTai + thoiGianQuanHe + tinDungMoi + coCauTinDung;
        }
    }

    @Getter
    @Setter
    public static class Thang {
        private int diemToiThieu = 150;
        private int diemToiDa = 750;
    }

    @Getter
    @Setter
    public static class LichSuTraNo {
        /** index 0..4 ứng với nhóm nợ 1..5. */
        private List<Double> mocTheoNhomNo = new ArrayList<>(List.of(100.0, 72.0, 45.0, 25.0, 8.0));
        private double diemNenChuaCoLichSu = 52.0;
        private double phatMoiLanTre12Thang = 8.0;
        private double phatMoiLanTre24Thang = 6.0;
        private double phatMoiNgayTre = 0.05;
        private double phatToiDaTheoNgayTre = 20.0;
        private int soThangHoiPhucDayDu = 48;
        private double tyLeHoiPhucToiDa = 0.6;
    }

    @Getter
    @Setter
    public static class DuNo {
        private double trongSoTong = 0.6;
        private double trongSoThe = 0.4;
        private double diemNenKhongCoHanMuc = 52.0;
        /** Mặc định trùng với application.yml để lớp này hợp lệ cả khi đứng một mình. */
        private List<Moc> moc = new ArrayList<>(List.of(
                Moc.cua(0.00, 100.0), Moc.cua(0.10, 100.0), Moc.cua(0.30, 80.0),
                Moc.cua(0.50, 60.0), Moc.cua(0.75, 30.0), Moc.cua(1.00, 0.0)));
    }

    @Getter
    @Setter
    public static class ThoiGianQuanHe {
        private double diemNenChuaCoQuanHe = 32.0;
        /** Mặc định trùng với application.yml để lớp này hợp lệ cả khi đứng một mình. */
        private List<Moc> moc = new ArrayList<>(List.of(
                Moc.cua(0.0, 10.0), Moc.cua(1.0, 30.0), Moc.cua(2.0, 45.0),
                Moc.cua(3.0, 60.0), Moc.cua(5.0, 82.0), Moc.cua(7.0, 100.0)));
    }

    @Getter
    @Setter
    public static class TinDungMoi {
        private double diemGoc = 100.0;
        private double phatMoiLanTraCuu = 8.0;
        private double phatMoiHopDongMoi = 12.0;
    }

    @Getter
    @Setter
    public static class CoCauTinDung {
        private double diemNenKhongCoHopDong = 38.0;
        /** index 0..n ứng với số loại sản phẩm 1..n+1; vượt quá thì lấy phần tử cuối. */
        private List<Double> mocTheoSoLoaiSanPham =
                new ArrayList<>(List.of(55.0, 75.0, 90.0, 100.0));
    }
}

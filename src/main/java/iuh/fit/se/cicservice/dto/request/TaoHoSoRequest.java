package iuh.fit.se.cicservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Thân request tạo phiên bản mới cho một CCCD.
 *
 * <p>Không có {@code phienBan}: số phiên bản do service quyết định
 * ({@code max + 1}), người gọi không được tự đặt.
 *
 * <p>Không có {@code hieuLucTu} theo mặc định: nếu bỏ trống thì lấy ngày hôm nay từ
 * bean {@code Clock}. Cho phép truyền vào để nạp dữ liệu quá khứ.
 *
 * <p>Sáu ràng buộc liên trường được kiểm ở {@code HoSoService}, không ở đây, vì cần
 * thông điệp lỗi nói rõ trường nào mâu thuẫn với trường nào.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaoHoSoRequest {

    @NotBlank(message = "soCccd không được để trống")
    @Pattern(regexp = "\\d{12}", message = "soCccd phải gồm đúng 12 chữ số")
    private String soCccd;

    @NotBlank(message = "hoTen không được để trống")
    @Size(max = 120, message = "hoTen tối đa 120 ký tự")
    private String hoTen;

    private LocalDate hieuLucTu;

    @Size(max = 120, message = "tenKichBan tối đa 120 ký tự")
    private String tenKichBan;

    private String ghiChu;

    @Min(value = 1, message = "nhomNoCaoNhat phải trong [1, 5] hoặc null")
    @Max(value = 5, message = "nhomNoCaoNhat phải trong [1, 5] hoặc null")
    private Integer nhomNoCaoNhat;

    @NotNull @PositiveOrZero(message = "soLanTreHan12Thang không được âm")
    private Integer soLanTreHan12Thang;

    @NotNull @PositiveOrZero(message = "soLanTreHan24Thang không được âm")
    private Integer soLanTreHan24Thang;

    @NotNull @PositiveOrZero(message = "soNgayTreDaiNhat không được âm")
    private Integer soNgayTreDaiNhat;

    @NotNull @Min(value = -1, message = "soThangTuLanTreGanNhat tối thiểu là -1 (chưa từng trễ)")
    private Integer soThangTuLanTreGanNhat;

    @NotNull @PositiveOrZero(message = "tongDuNo không được âm")
    private Long tongDuNo;

    @NotNull @PositiveOrZero(message = "tongHanMuc không được âm")
    private Long tongHanMuc;

    @NotNull @PositiveOrZero(message = "duNoTheTinDung không được âm")
    private Long duNoTheTinDung;

    @NotNull @PositiveOrZero(message = "hanMucThe không được âm")
    private Long hanMucThe;

    private LocalDate ngayMoQuanHeDauTien;

    @NotNull @PositiveOrZero(message = "soLanTraCuu6Thang không được âm")
    private Integer soLanTraCuu6Thang;

    @NotNull @PositiveOrZero(message = "soHopDongMoMoi6Thang không được âm")
    private Integer soHopDongMoMoi6Thang;

    @NotNull @PositiveOrZero(message = "soHopDongDangCo không được âm")
    private Integer soHopDongDangCo;

    @NotNull @PositiveOrZero(message = "soLoaiSanPham không được âm")
    private Integer soLoaiSanPham;
}

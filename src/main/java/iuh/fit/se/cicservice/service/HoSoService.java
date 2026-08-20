package iuh.fit.se.cicservice.service;

import iuh.fit.se.cicservice.domain.HoSoTinDung;
import iuh.fit.se.cicservice.dto.request.TaoHoSoRequest;
import iuh.fit.se.cicservice.dto.response.HoSoResponse;
import iuh.fit.se.cicservice.dto.response.HoSoTomTatResponse;
import iuh.fit.se.cicservice.dto.response.LichSuHoSoResponse;
import iuh.fit.se.cicservice.dto.response.TrangResponse;

import java.util.Optional;

/** Dịch vụ quản lý hồ sơ tín dụng — đọc, thêm phiên bản, tra cứu. */
public interface HoSoService {

    TrangResponse<HoSoTomTatResponse> timDanhSach(String tuKhoa, Integer nhomNo,
                                                   int trang, int kichThuoc);

    HoSoResponse xemHoSo(String soCccd);

    LichSuHoSoResponse xemLichSu(String soCccd);

    HoSoResponse taoPhienBanMoi(TaoHoSoRequest yeuCau);

    Optional<HoSoTinDung> layPhienBanMoiNhat(String soCccd);

    HoSoTinDung dungHoSoMoi(String soCccd);
}

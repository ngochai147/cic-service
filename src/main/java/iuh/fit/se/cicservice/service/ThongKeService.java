package iuh.fit.se.cicservice.service;

import iuh.fit.se.cicservice.dto.response.CauHinhResponse;
import iuh.fit.se.cicservice.dto.response.ThongKeResponse;

/** Dịch vụ thống kê tổng quan và cấu hình bộ tính điểm. */
public interface ThongKeService {

    ThongKeResponse thongKe();

    CauHinhResponse cauHinh();
}

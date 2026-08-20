package iuh.fit.se.cicservice.service;

import iuh.fit.se.cicservice.dto.response.DiemTinDungResponse;

/** Dịch vụ tra cứu điểm tín dụng CIC. */
public interface TraCuuService {

    DiemTinDungResponse traCuu(String soCccdThoTuc, boolean chiTiet);
}

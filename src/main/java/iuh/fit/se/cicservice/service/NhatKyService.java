package iuh.fit.se.cicservice.service;

import iuh.fit.se.cicservice.dto.response.NhatKyResponse;

import java.time.LocalDate;
import java.util.List;

/** Dịch vụ truy vấn nhật ký tra cứu. */
public interface NhatKyService {

    List<NhatKyResponse> timNhatKy(String soCccd, LocalDate tu, LocalDate den);
}

package iuh.fit.se.cicservice.repository;

import iuh.fit.se.cicservice.domain.HoSoTinDung;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HoSoTinDungRepository extends JpaRepository<HoSoTinDung, Long> {

    /** Phiên bản mới nhất của một CCCD — nguồn duy nhất để tính điểm. */
    Optional<HoSoTinDung> findTopBySoCccdOrderByPhienBanDesc(String soCccd);

    /** Toàn bộ lịch sử phiên bản của một CCCD, cũ → mới. */
    List<HoSoTinDung> findAllBySoCccdOrderByPhienBanAsc(String soCccd);

    @Query("select max(h.phienBan) from HoSoTinDung h where h.soCccd = :soCccd")
    Optional<Integer> findMaxPhienBanBySoCccd(@Param("soCccd") String soCccd);

    /**
     * Phiên bản mới nhất của mọi CCCD, có lọc và phân trang.
     *
     * <p>Điều kiện {@code phienBan = (select max ...)} là cách diễn đạt "chỉ lấy ảnh chụp
     * hiện hành của mỗi người" trên một bảng chỉ ghi thêm.
     */
    @Query("""
            select h from HoSoTinDung h
            where h.phienBan = (
                    select max(x.phienBan) from HoSoTinDung x where x.soCccd = h.soCccd)
              and (:tuKhoa is null
                   or h.soCccd like :tuKhoa
                   or lower(h.hoTen) like :tuKhoa)
              and (:nhomNo is null or h.nhomNoCaoNhat = :nhomNo)
            """)
    Page<HoSoTinDung> timPhienBanMoiNhat(@Param("tuKhoa") String tuKhoa,
                                         @Param("nhomNo") Integer nhomNo,
                                         Pageable phanTrang);

    /** Phiên bản mới nhất của mọi CCCD, không phân trang — dùng cho thống kê. */
    @Query("""
            select h from HoSoTinDung h
            where h.phienBan = (
                    select max(x.phienBan) from HoSoTinDung x where x.soCccd = h.soCccd)
            """)
    List<HoSoTinDung> layToanBoPhienBanMoiNhat();

    /** Số CCCD phân biệt, khác với tổng số dòng vì mỗi người có nhiều phiên bản. */
    @Query("select count(distinct h.soCccd) from HoSoTinDung h")
    long demSoCccd();
}

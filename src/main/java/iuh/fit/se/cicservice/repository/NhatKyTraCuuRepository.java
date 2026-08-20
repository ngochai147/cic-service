package iuh.fit.se.cicservice.repository;

import iuh.fit.se.cicservice.domain.NhatKyTraCuu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface NhatKyTraCuuRepository extends JpaRepository<NhatKyTraCuu, Long> {

    List<NhatKyTraCuu> findAllBySoCccdOrderByThoiDiemDesc(String soCccd);

    long countBySoCccd(String soCccd);

    /**
     * Mọi tham số đều phải khác {@code null}: bên gọi thay "không lọc" bằng giá trị bao
     * trọn dải ({@code "%"} cho CCCD, mốc thời gian rất xa cho hai đầu).
     *
     * <p>Cố ý <b>không</b> viết {@code (:tu is null or ...)}. PostgreSQL không suy được kiểu
     * của một tham số chỉ xuất hiện trong {@code ? is null} và trả
     * {@code could not determine data type of parameter}. H2 thì bỏ qua, nên lỗi đó chỉ lộ
     * ra khi chạy thật — xem {@code tools/kiem_tra_postgres.sh}.
     */
    @Query("""
            select n from NhatKyTraCuu n
            where n.soCccd like :mauCccd
              and n.thoiDiem >= :tu
              and n.thoiDiem <= :den
            order by n.thoiDiem desc
            """)
    List<NhatKyTraCuu> timTheoDieuKien(@Param("mauCccd") String mauCccd,
                                       @Param("tu") OffsetDateTime tu,
                                       @Param("den") OffsetDateTime den);
}

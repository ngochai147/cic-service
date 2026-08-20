package iuh.fit.se.cicservice.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.function.Function;

/** Vỏ phân trang, không trả nguyên đối tượng Page của Spring Data ra ngoài API. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TrangResponse<T> {
    private List<T> noiDung;
    private int trang;
    private int kichThuoc;
    private long tongSo;
    private int tongTrang;

    public static <E, T> TrangResponse<T> cua(Page<E> trangPage, Function<E, T> anhXa) {
        return new TrangResponse<>(
                trangPage.getContent().stream().map(anhXa).toList(),
                trangPage.getNumber(),
                trangPage.getSize(),
                trangPage.getTotalElements(),
                trangPage.getTotalPages());
    }
}

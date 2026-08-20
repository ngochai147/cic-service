package iuh.fit.se.cicservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/** Một dòng nhật ký cho mỗi lượt tra cứu điểm tín dụng. */
@Entity
@Table(
        name = "nhat_ky_tra_cuu",
        indexes = {
                @Index(name = "idx_nhat_ky_so_cccd", columnList = "so_cccd"),
                @Index(name = "idx_nhat_ky_thoi_diem", columnList = "thoi_diem")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhatKyTraCuu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "so_cccd", nullable = false, length = 12)
    private String soCccd;

    @Column(name = "diem_tra_ve", nullable = false)
    private int diemTraVe;

    @Column(name = "phien_ban_su_dung", nullable = false)
    private int phienBanSuDung;

    @Column(name = "thoi_diem", nullable = false)
    private OffsetDateTime thoiDiem;
}

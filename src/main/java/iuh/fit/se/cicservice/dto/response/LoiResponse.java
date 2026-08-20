package iuh.fit.se.cicservice.dto.response;

import lombok.*;

/** Thân phản hồi chung cho mọi lỗi: chỉ hai trường, không stack trace. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LoiResponse {
    private String maLoi;
    private String thongDiep;
}

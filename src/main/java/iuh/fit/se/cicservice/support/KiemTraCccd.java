package iuh.fit.se.cicservice.support;

import iuh.fit.se.cicservice.exception.CccdKhongHopLeException;

import java.util.regex.Pattern;

/** Cổng kiểm tra số CCCD, đặt trước mọi truy cập dữ liệu. */
public final class KiemTraCccd {

    private static final Pattern DUNG_DANG = Pattern.compile("\\d{12}");

    private KiemTraCccd() {
    }

    /**
     * @return chính số CCCD nếu hợp lệ
     * @throws CccdKhongHopLeException nếu null, rỗng, không đủ 12 ký tự, hoặc lẫn ký tự
     *                                 không phải chữ số
     */
    public static String chuanHoa(String soCccd) {
        if (soCccd == null || soCccd.isBlank()) {
            throw new CccdKhongHopLeException("Số CCCD không được để trống");
        }
        String rutGon = soCccd.trim();
        if (!DUNG_DANG.matcher(rutGon).matches()) {
            throw new CccdKhongHopLeException(
                    "Số CCCD phải gồm đúng 12 chữ số, nhận được: " + soCccd);
        }
        return rutGon;
    }
}

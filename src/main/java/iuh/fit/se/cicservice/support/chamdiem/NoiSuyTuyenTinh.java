package iuh.fit.se.cicservice.support.chamdiem;

import iuh.fit.se.cicservice.config.ThamSoChamDiem.Moc;

import java.util.List;

/**
 * Nội suy tuyến tính trên một đường gấp khúc cho trước.
 *
 * <p>Ngoài hai đầu thì bão hoà: {@code x} nhỏ hơn mốc đầu trả {@code y} của mốc đầu,
 * lớn hơn mốc cuối trả {@code y} của mốc cuối. Nhờ vậy "bão hoà ở 7 năm" là một dòng
 * cấu hình chứ không phải một nhánh {@code if} trong code.
 *
 * <p>Hàm này đơn điệu theo {@code x} nếu dãy {@code y} của các mốc đơn điệu — tính chất
 * mà các test đơn điệu ở bước 3.8 dựa vào.
 */
final class NoiSuyTuyenTinh {

    private NoiSuyTuyenTinh() {
    }

    static double tai(List<Moc> moc, double x) {
        Moc dau = moc.get(0);
        if (x <= dau.getX()) {
            return dau.getY();
        }
        Moc cuoi = moc.get(moc.size() - 1);
        if (x >= cuoi.getX()) {
            return cuoi.getY();
        }
        for (int i = 1; i < moc.size(); i++) {
            Moc phai = moc.get(i);
            if (x <= phai.getX()) {
                Moc trai = moc.get(i - 1);
                double tyLe = (x - trai.getX()) / (phai.getX() - trai.getX());
                return trai.getY() + tyLe * (phai.getY() - trai.getY());
            }
        }
        return cuoi.getY();
    }
}

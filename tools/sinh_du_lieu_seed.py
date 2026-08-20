#!/usr/bin/env python3
"""Sinh dữ liệu seed cho CIC Mock Service.

Đây là NGUỒN SỰ THẬT DUY NHẤT cho bộ persona. Script phát sinh hai file:

  1. src/main/resources/db/migration/V2__seed_ho_so_tin_dung.sql   (1000 bản ghi)
  2. src/test/resources/persona.json                               (test đọc file này)

Nhờ vậy dữ liệu seed và dữ liệu test không thể lệch nhau — sửa persona ở đây rồi
chạy lại script là cả hai phía cập nhật cùng lúc.

    python tools/sinh_du_lieu_seed.py

Dữ liệu tất định: random dùng hạt giống cố định, ngày tham chiếu cố định. Chạy lại
cho ra đúng file cũ, nên checksum Flyway không đổi.
"""
from __future__ import annotations

import json
import random
from datetime import date, timedelta
from pathlib import Path

HAT_GIONG = 20260807
NGAY_THAM_CHIEU = date(2026, 8, 7)
TONG_BAN_GHI = 1000
SO_PHIEN_BAN_2 = 30
TR = 1_000_000  # triệu đồng

GOC = Path(__file__).resolve().parent.parent
DUONG_DAN_SQL = GOC / "src/main/resources/db/migration/V2__seed_ho_so_tin_dung.sql"
DUONG_DAN_JSON = GOC / "src/test/resources/persona.json"

# Mã tỉnh trong CCCD 12 số (3 chữ số đầu)
MA_TINH = ["001", "024", "031", "036", "038", "040", "042", "048", "051", "054",
           "056", "064", "068", "074", "075", "079", "082", "086", "089", "092"]

HO = ["Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ", "Võ", "Đặng",
      "Bùi", "Đỗ", "Hồ", "Ngô", "Dương", "Lý", "Đinh", "Trương", "Cao", "Mai"]
TEN_DEM = ["Văn", "Thị", "Minh", "Ngọc", "Quốc", "Thanh", "Hữu", "Đức", "Thu", "Anh"]
TEN = ["An", "Bảo", "Chi", "Dũng", "Giang", "Hà", "Hùng", "Khôi", "Lan", "Linh",
       "Mai", "Nam", "Ngân", "Phúc", "Quân", "Sơn", "Thảo", "Trang", "Tuấn", "Vy"]


def ngay_mo(nam):
    """Ngày mở quan hệ tín dụng, suy ra từ số năm mong muốn tại NGAY_THAM_CHIEU."""
    if nam is None:
        return None
    return NGAY_THAM_CHIEU - timedelta(days=round(nam * 365.25))


def ho_so(so_cccd, ho_ten, ten_kich_ban, nhom_no, tre12, tre24, ngay_tre, thang_tu_tre,
          du_no, han_muc, du_no_the, han_muc_the, nam_quan_he, tra_cuu, hd_moi,
          hop_dong, loai_sp, phien_ban=1, hieu_luc_tu=None, ghi_chu=None):
    ngay = ngay_mo(nam_quan_he)
    return {
        "soCccd": so_cccd,
        "phienBan": phien_ban,
        "hieuLucTu": (hieu_luc_tu or NGAY_THAM_CHIEU).isoformat(),
        "hoTen": ho_ten,
        "tenKichBan": ten_kich_ban,
        "ghiChu": ghi_chu,
        "nhomNoCaoNhat": nhom_no,
        "soLanTreHan12Thang": tre12,
        "soLanTreHan24Thang": tre24,
        "soNgayTreDaiNhat": ngay_tre,
        "soThangTuLanTreGanNhat": thang_tu_tre,
        "tongDuNo": du_no,
        "tongHanMuc": han_muc,
        "duNoTheTinDung": du_no_the,
        "hanMucThe": han_muc_the,
        "ngayMoQuanHeDauTien": (ngay.isoformat() if ngay else None),
        "soLanTraCuu6Thang": tra_cuu,
        "soHopDongMoMoi6Thang": hd_moi,
        "soHopDongDangCo": hop_dong,
        "soLoaiSanPham": loai_sp,
    }


# ─────────────────────────────────────────────────────────────────────────────
# 10 persona cố định + dải điểm kỳ vọng (test giai đoạn 4 khẳng định dải này)
# ─────────────────────────────────────────────────────────────────────────────
PERSONA = [
    (ho_so("079081000001", "Nguyễn Minh Khôi", "Khách hàng xuất sắc",
           1, 0, 0, 0, -1, 150 * TR, 1000 * TR, 15 * TR, 100 * TR, 12.0, 0, 0, 3, 3,
           ghi_chu="Nhóm 1, chưa từng trễ, dùng 15% hạn mức, 12 năm lịch sử, 3 loại sản phẩm"),
     700, 750),

    (ho_so("001185000002", "Trần Thị Ngọc Hà", "Khách hàng tốt",
           1, 0, 0, 0, -1, 350 * TR, 1000 * TR, 35 * TR, 100 * TR, 7.0, 1, 0, 2, 2,
           ghi_chu="Nhóm 1, chưa từng trễ, dùng 35% hạn mức, 7 năm lịch sử"),
     660, 710),

    (ho_so("048092000003", "Lê Văn Thành", "Khách hàng khá",
           2, 0, 1, 12, 20, 250 * TR, 500 * TR, 25 * TR, 50 * TR, 5.0, 2, 1, 2, 2,
           ghi_chu="Trễ 1 lần cách đây 20 tháng nên nhóm nợ cao nhất là 2, dùng 50% hạn mức"),
     560, 630),

    (ho_so("079188000004", "Phạm Thị Thu Trang", "Dùng gần hết hạn mức",
           1, 0, 0, 0, -1, 475 * TR, 500 * TR, 47_500_000, 50 * TR, 6.0, 2, 1, 3, 2,
           ghi_chu="Sạch nợ tuyệt đối nhưng dùng 95% hạn mức"),
     520, 590),

    (ho_so("074095000005", "Hoàng Đức Trung", "Vay dồn dập",
           1, 0, 0, 0, -1, 270 * TR, 600 * TR, 45 * TR, 100 * TR, 5.0, 6, 4, 6, 3,
           ghi_chu="Sạch nợ nhưng 6 lượt tra cứu và 4 hợp đồng mới trong 6 tháng"),
     590, 650),

    (ho_so("056100000006", "Vũ Thị Mai Anh", "Lịch sử tín dụng ngắn",
           1, 0, 0, 0, -1, 60 * TR, 200 * TR, 0, 0, 8 / 12, 1, 1, 1, 1,
           ghi_chu="Sạch nợ, mới mở quan hệ tín dụng 8 tháng, 1 hợp đồng, chưa có thẻ"),
     570, 630),

    (ho_so("064087000007", "Đặng Quốc Bảo", "Đã hồi phục",
           3, 0, 0, 60, 40, 200 * TR, 800 * TR, 25 * TR, 100 * TR, 9.0, 1, 0, 2, 2,
           ghi_chu="Từng nợ nhóm 3 cách đây 40 tháng, nay sạch, 9 năm lịch sử"),
     610, 670),

    (ho_so("040190000008", "Bùi Thị Lan", "Nợ nhóm 3 (nợ xấu)",
           3, 2, 2, 95, 3, 350 * TR, 500 * TR, 70 * TR, 100 * TR, 6.0, 3, 1, 3, 2,
           ghi_chu="Trễ 2 lần trong 12 tháng, quá hạn dài nhất 95 ngày"),
     420, 480),

    (ho_so("038086000009", "Ngô Văn Hùng", "Nợ nhóm 4 (nợ xấu)",
           4, 4, 5, 150, 2, 440 * TR, 500 * TR, 88 * TR, 100 * TR, 5.0, 4, 2, 4, 2,
           ghi_chu="Trễ 4 lần trong 12 tháng, dùng 88% hạn mức"),
     300, 370),

    (ho_so("089182000010", "Dương Thị Phượng", "Nợ nhóm 5 (mất vốn)",
           5, 7, 9, 400, 1, 495 * TR, 500 * TR, 99 * TR, 100 * TR, 4.0, 5, 1, 5, 3,
           ghi_chu="Trễ 7 lần, quá hạn trên 360 ngày"),
     280, 340),
]

# Hồ sơ cho kịch bản demo đầu-cuối ở giai đoạn 7 — chỉ có phiên bản 1 trong seed,
# phiên bản 2 do người demo tự POST lên để thấy điểm thay đổi.
HO_SO_DEMO = ho_so("079203001234", "Trịnh Hải Đăng", "Kịch bản demo đầu-cuối",
                   1, 0, 0, 0, -1, 460 * TR, 500 * TR, 92 * TR, 100 * TR, 5.0, 2, 1, 3, 2,
                   ghi_chu="Đang dùng 92% hạn mức. POST phiên bản 2 với dư nợ thấp hơn "
                           "để thấy điểm tăng")


# ─────────────────────────────────────────────────────────────────────────────
# Sinh phần còn lại
# ─────────────────────────────────────────────────────────────────────────────
def sinh_ngau_nhien(rnd, cccd_da_dung):
    while True:
        cccd = rnd.choice(MA_TINH) + "%09d" % rnd.randint(0, 999999999)
        if cccd not in cccd_da_dung:
            cccd_da_dung.add(cccd)
            break

    ho_ten = "%s %s %s" % (rnd.choice(HO), rnd.choice(TEN_DEM), rnd.choice(TEN))

    # 3% hồ sơ chưa từng có quan hệ tín dụng — nguồn dữ liệu thật cũng có nhóm này
    nhom_no = rnd.choices([None, 1, 2, 3, 4, 5],
                          weights=[3, 69, 20, 4, 2.5, 1.5])[0]

    if nhom_no is None:
        return ho_so(cccd, ho_ten, "Chưa có quan hệ tín dụng",
                     None, 0, 0, 0, -1, 0, 0, 0, 0, None, 0, 0, 0, 0)

    if nhom_no == 1:
        # Nhóm 1 hoặc chưa từng trễ, hoặc đã trễ rất lâu rồi và nay sạch
        if rnd.random() < 0.75:
            tre12 = tre24 = ngay_tre = 0
            thang_tu_tre = -1
        else:
            tre12 = 0
            tre24 = rnd.randint(0, 1)
            ngay_tre = rnd.randint(1, 9)
            thang_tu_tre = rnd.randint(13, 60)
    elif nhom_no == 2:
        tre12 = rnd.randint(0, 2)
        tre24 = tre12 + rnd.randint(0, 2)
        ngay_tre = rnd.randint(10, 89)
        thang_tu_tre = rnd.randint(1, 24)
    elif nhom_no == 3:
        tre12 = rnd.randint(1, 3)
        tre24 = tre12 + rnd.randint(0, 2)
        ngay_tre = rnd.randint(90, 179)
        thang_tu_tre = rnd.randint(0, 12)
    elif nhom_no == 4:
        tre12 = rnd.randint(3, 6)
        tre24 = tre12 + rnd.randint(0, 3)
        ngay_tre = rnd.randint(180, 360)
        thang_tu_tre = rnd.randint(0, 8)
    else:
        tre12 = rnd.randint(5, 10)
        tre24 = tre12 + rnd.randint(0, 4)
        ngay_tre = rnd.randint(361, 900)
        thang_tu_tre = rnd.randint(0, 6)

    han_muc = rnd.choice([50, 100, 200, 300, 500, 800, 1000, 1500]) * TR
    # Nhóm nợ càng cao thì tỉ lệ sử dụng hạn mức càng có xu hướng cao
    tran_su_dung = {1: 0.80, 2: 0.90, 3: 0.95, 4: 0.99, 5: 1.00}[nhom_no]
    san_su_dung = {1: 0.02, 2: 0.25, 3: 0.45, 4: 0.60, 5: 0.75}[nhom_no]
    du_no = int(han_muc * rnd.uniform(san_su_dung, tran_su_dung))

    co_the = rnd.random() < 0.7
    han_muc_the = rnd.choice([20, 30, 50, 80, 100, 200]) * TR if co_the else 0
    du_no_the = int(han_muc_the * rnd.uniform(san_su_dung, tran_su_dung)) if co_the else 0

    nam_quan_he = round(rnd.uniform(0.3, 22.0), 2)
    tra_cuu = rnd.choices([0, 1, 2, 3, 4, 5, 6, 7], weights=[25, 25, 18, 12, 8, 6, 4, 2])[0]
    hd_moi = rnd.choices([0, 1, 2, 3, 4], weights=[45, 28, 15, 8, 4])[0]
    hop_dong = rnd.randint(1, 8)
    loai_sp = min(hop_dong, rnd.choices([1, 2, 3, 4], weights=[30, 40, 22, 8])[0])

    return ho_so(cccd, ho_ten, None, nhom_no, tre12, tre24, ngay_tre, thang_tu_tre,
                 du_no, han_muc, du_no_the, han_muc_the, nam_quan_he,
                 tra_cuu, hd_moi, hop_dong, loai_sp)


def sinh_phien_ban_2(rnd, goc):
    """Phiên bản 2: khách trả bớt nợ sau vài tháng. hieu_luc_tu tiến lên, dư nợ giảm."""
    so_thang = rnd.randint(2, 9)
    ban_moi = dict(goc)
    ban_moi["phienBan"] = 2
    ban_moi["hieuLucTu"] = (NGAY_THAM_CHIEU + timedelta(days=30 * so_thang)).isoformat()
    ban_moi["tongDuNo"] = int(goc["tongDuNo"] * rnd.uniform(0.3, 0.8))
    ban_moi["duNoTheTinDung"] = int(goc["duNoTheTinDung"] * rnd.uniform(0.2, 0.8))
    if goc["soThangTuLanTreGanNhat"] >= 0:
        ban_moi["soThangTuLanTreGanNhat"] = goc["soThangTuLanTreGanNhat"] + so_thang
    ban_moi["soLanTreHan12Thang"] = 0
    ban_moi["soLanTreHan24Thang"] = goc["soLanTreHan24Thang"]
    ban_moi["soLanTraCuu6Thang"] = rnd.randint(0, 2)
    ban_moi["soHopDongMoMoi6Thang"] = rnd.randint(0, 1)
    ban_moi["tenKichBan"] = "Phiên bản 2 — khách đã trả bớt nợ"
    ban_moi["ghiChu"] = "Cập nhật sau %d tháng so với phiên bản 1" % so_thang
    return ban_moi


def kiem_tra_rang_buoc(h):
    """Chặn tại chỗ mọi bản ghi vi phạm 13 CHECK của V1 — vỡ ở đây tốt hơn vỡ ở Flyway."""
    c = h["soCccd"]
    assert len(c) == 12 and c.isdigit(), "CCCD không hợp lệ: " + c
    assert h["phienBan"] >= 1
    assert h["nhomNoCaoNhat"] is None or 1 <= h["nhomNoCaoNhat"] <= 5
    assert h["soLanTreHan12Thang"] >= 0 and h["soLanTreHan24Thang"] >= 0
    assert h["soLanTreHan12Thang"] <= h["soLanTreHan24Thang"], c + ": tre12 > tre24"
    assert h["soNgayTreDaiNhat"] >= 0
    assert h["soThangTuLanTreGanNhat"] >= -1
    assert h["tongDuNo"] >= 0 and h["tongHanMuc"] >= 0
    assert h["tongDuNo"] <= h["tongHanMuc"], c + ": dư nợ vượt hạn mức"
    assert h["duNoTheTinDung"] <= h["hanMucThe"], c + ": dư nợ thẻ vượt hạn mức thẻ"
    if h["ngayMoQuanHeDauTien"]:
        assert h["ngayMoQuanHeDauTien"] <= h["hieuLucTu"], c + ": ngày mở sau hiệu lực"
    if h["nhomNoCaoNhat"] and h["nhomNoCaoNhat"] >= 2:
        assert h["soThangTuLanTreGanNhat"] >= 0, c + ": nợ nhóm >=2 mà chưa từng trễ"
    for k in ("soLanTraCuu6Thang", "soHopDongMoMoi6Thang", "soHopDongDangCo", "soLoaiSanPham"):
        assert h[k] >= 0


COT = ["so_cccd", "phien_ban", "hieu_luc_tu", "ho_ten", "ten_kich_ban", "ghi_chu",
       "nhom_no_cao_nhat", "so_lan_tre_han_12_thang", "so_lan_tre_han_24_thang",
       "so_ngay_tre_dai_nhat", "so_thang_tu_lan_tre_gan_nhat",
       "tong_du_no", "tong_han_muc", "du_no_the_tin_dung", "han_muc_the",
       "ngay_mo_quan_he_dau_tien", "so_lan_tra_cuu_6_thang", "so_hop_dong_mo_moi_6_thang",
       "so_hop_dong_dang_co", "so_loai_san_pham"]

KHOA = ["soCccd", "phienBan", "hieuLucTu", "hoTen", "tenKichBan", "ghiChu",
        "nhomNoCaoNhat", "soLanTreHan12Thang", "soLanTreHan24Thang",
        "soNgayTreDaiNhat", "soThangTuLanTreGanNhat",
        "tongDuNo", "tongHanMuc", "duNoTheTinDung", "hanMucThe",
        "ngayMoQuanHeDauTien", "soLanTraCuu6Thang", "soHopDongMoMoi6Thang",
        "soHopDongDangCo", "soLoaiSanPham"]

CHUOI = {"hieuLucTu", "hoTen", "tenKichBan", "ghiChu", "ngayMoQuanHeDauTien", "soCccd"}


def sql_gia_tri(khoa, gia_tri):
    if gia_tri is None:
        return "NULL"
    if khoa in CHUOI:
        return "'" + str(gia_tri).replace("'", "''") + "'"
    return str(gia_tri)


def main():
    rnd = random.Random(HAT_GIONG)

    co_dinh = [p[0] for p in PERSONA] + [HO_SO_DEMO]
    cccd_da_dung = set(h["soCccd"] for h in co_dinh)

    so_ngau_nhien = TONG_BAN_GHI - len(co_dinh) - SO_PHIEN_BAN_2
    ngau_nhien = [sinh_ngau_nhien(rnd, cccd_da_dung) for _ in range(so_ngau_nhien)]

    # 30 phiên bản 2, lấy từ nhóm sinh tự động có quan hệ tín dụng
    ung_vien = [h for h in ngau_nhien if h["nhomNoCaoNhat"] is not None]
    phien_ban_2 = [sinh_phien_ban_2(rnd, g) for g in rnd.sample(ung_vien, SO_PHIEN_BAN_2)]

    tat_ca = co_dinh + ngau_nhien + phien_ban_2
    assert len(tat_ca) == TONG_BAN_GHI, "Kỳ vọng %d bản ghi, có %d" % (TONG_BAN_GHI, len(tat_ca))
    for h in tat_ca:
        kiem_tra_rang_buoc(h)

    dong = ["  (" + ", ".join(sql_gia_tri(k, h[k]) for k in KHOA) + ")" for h in tat_ca]

    tieu_de = (
        "-- " + "═" * 74 + "\n"
        "-- CIC Mock Service — Giai đoạn 4: dữ liệu seed\n"
        "--\n"
        "-- FILE NÀY ĐƯỢC SINH TỰ ĐỘNG. Đừng sửa tay.\n"
        "--   Nguồn:     tools/sinh_du_lieu_seed.py\n"
        "--   Sinh lại:  python tools/sinh_du_lieu_seed.py\n"
        "--\n"
        "-- %d bản ghi = %d persona CCCD cố định + 1 hồ sơ demo\n"
        "--              + %d bản sinh tự động + %d phiên bản 2\n"
        "--\n"
        "-- Hạt giống random cố định (%d) và ngày tham chiếu cố định (%s)\n"
        "-- → chạy lại script cho ra đúng file này, nên checksum Flyway không đổi.\n"
        "--\n"
        "-- 10 persona đầu là bộ hiệu chuẩn của giai đoạn 4. Dải điểm kỳ vọng của chúng\n"
        "-- nằm trong src/test/resources/persona.json, cũng do script này sinh ra.\n"
        "-- " + "═" * 74 + "\n\n"
    ) % (TONG_BAN_GHI, len(PERSONA), so_ngau_nhien, SO_PHIEN_BAN_2,
         HAT_GIONG, NGAY_THAM_CHIEU.isoformat())

    sql = (tieu_de
           + "INSERT INTO ho_so_tin_dung (" + ", ".join(COT) + ") VALUES\n"
           + ",\n".join(dong) + ";\n")
    DUONG_DAN_SQL.write_text(sql, encoding="utf-8")

    json_persona = {
        "ngayThamChieu": NGAY_THAM_CHIEU.isoformat(),
        "persona": [dict(p[0], diemToiThieuKyVong=p[1], diemToiDaKyVong=p[2]) for p in PERSONA],
        "hoSoDemo": HO_SO_DEMO,
    }
    DUONG_DAN_JSON.write_text(
        json.dumps(json_persona, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print("OK %s  - %d ban ghi" % (DUONG_DAN_SQL.relative_to(GOC), len(tat_ca)))
    print("OK %s - %d persona + 1 ho so demo" % (DUONG_DAN_JSON.relative_to(GOC), len(PERSONA)))
    print("   phien ban 1: %d - phien ban 2: %d"
          % (len(co_dinh) + len(ngau_nhien), len(phien_ban_2)))


if __name__ == "__main__":
    main()

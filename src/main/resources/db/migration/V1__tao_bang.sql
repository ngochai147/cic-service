-- ═══════════════════════════════════════════════════════════════════════════
-- CIC Mock Service — Giai đoạn 2: tầng dữ liệu
--
-- ho_so_tin_dung là bảng CHỈ GHI THÊM (append-only): mỗi thay đổi của một CCCD
-- là một dòng mới với phien_ban = max + 1. Không UPDATE, không DELETE.
-- so_cccd KHÔNG unique — một người có nhiều phiên bản.
--
-- ĐIỂM TÍN DỤNG KHÔNG ĐƯỢC LƯU Ở ĐÂY. Điểm được tính lại mỗi lần tra cứu từ
-- phiên bản mới nhất, nên không thể có chuyện dữ liệu và điểm lệch nhau.
-- ═══════════════════════════════════════════════════════════════════════════

CREATE TABLE ho_so_tin_dung (
    -- ── Định danh & siêu dữ liệu ──
    id                            BIGSERIAL    PRIMARY KEY,
    so_cccd                       VARCHAR(12)  NOT NULL,
    phien_ban                     INTEGER      NOT NULL,
    hieu_luc_tu                   DATE         NOT NULL,
    ho_ten                        VARCHAR(120) NOT NULL,
    ten_kich_ban                  VARCHAR(120),
    ghi_chu                       TEXT,

    -- ── Nhóm 1: Lịch sử trả nợ ──
    -- nullable = chưa từng có quan hệ tín dụng (KHÁC với "nhóm 1, sạch nợ")
    -- INTEGER chứ không SMALLINT: entity dùng Integer, và hibernate ddl-auto=validate
    -- coi int2 khác integer nên service sẽ không khởi động được nếu để SMALLINT
    nhom_no_cao_nhat              INTEGER,
    so_lan_tre_han_12_thang       INTEGER      NOT NULL DEFAULT 0,
    so_lan_tre_han_24_thang       INTEGER      NOT NULL DEFAULT 0,
    so_ngay_tre_dai_nhat          INTEGER      NOT NULL DEFAULT 0,
    -- -1 = chưa từng trễ hạn
    so_thang_tu_lan_tre_gan_nhat  INTEGER      NOT NULL DEFAULT -1,

    -- ── Nhóm 2: Dư nợ hiện tại (VND) ──
    tong_du_no                    BIGINT       NOT NULL DEFAULT 0,
    tong_han_muc                  BIGINT       NOT NULL DEFAULT 0,
    du_no_the_tin_dung            BIGINT       NOT NULL DEFAULT 0,
    han_muc_the                   BIGINT       NOT NULL DEFAULT 0,

    -- ── Nhóm 3: Thời gian quan hệ tín dụng ──
    -- nullable = chưa từng có quan hệ tín dụng
    ngay_mo_quan_he_dau_tien      DATE,

    -- ── Nhóm 4: Tín dụng mới ──
    so_lan_tra_cuu_6_thang        INTEGER      NOT NULL DEFAULT 0,
    so_hop_dong_mo_moi_6_thang    INTEGER      NOT NULL DEFAULT 0,

    -- ── Nhóm 5: Cơ cấu tín dụng ──
    so_hop_dong_dang_co           INTEGER      NOT NULL DEFAULT 0,
    so_loai_san_pham              INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT uq_ho_so_cccd_phien_ban UNIQUE (so_cccd, phien_ban),

    -- ── 13 ràng buộc dữ liệu ──
    CONSTRAINT ck_hs_01_cccd_12_chu_so
        CHECK (so_cccd ~ '^[0-9]{12}$'),
    CONSTRAINT ck_hs_02_phien_ban_duong
        CHECK (phien_ban >= 1),
    CONSTRAINT ck_hs_03_nhom_no_trong_1_5
        CHECK (nhom_no_cao_nhat IS NULL OR nhom_no_cao_nhat BETWEEN 1 AND 5),
    CONSTRAINT ck_hs_04_so_lan_tre_khong_am
        CHECK (so_lan_tre_han_12_thang >= 0 AND so_lan_tre_han_24_thang >= 0),
    CONSTRAINT ck_hs_05_tre_12_khong_vuot_tre_24
        CHECK (so_lan_tre_han_12_thang <= so_lan_tre_han_24_thang),
    CONSTRAINT ck_hs_06_so_ngay_tre_khong_am
        CHECK (so_ngay_tre_dai_nhat >= 0),
    CONSTRAINT ck_hs_07_thang_tu_lan_tre_toi_thieu_am_1
        CHECK (so_thang_tu_lan_tre_gan_nhat >= -1),
    CONSTRAINT ck_hs_08_tien_khong_am
        CHECK (tong_du_no >= 0 AND tong_han_muc >= 0
               AND du_no_the_tin_dung >= 0 AND han_muc_the >= 0),
    CONSTRAINT ck_hs_09_du_no_khong_vuot_han_muc
        CHECK (tong_du_no <= tong_han_muc),
    CONSTRAINT ck_hs_10_du_no_the_khong_vuot_han_muc_the
        CHECK (du_no_the_tin_dung <= han_muc_the),
    -- so với hieu_luc_tu của CHÍNH bản ghi, không phải "hôm nay"
    CONSTRAINT ck_hs_11_ngay_mo_khong_sau_hieu_luc
        CHECK (ngay_mo_quan_he_dau_tien IS NULL
               OR ngay_mo_quan_he_dau_tien <= hieu_luc_tu),
    -- chặn dữ liệu tự mâu thuẫn: không thể vừa "nợ nhóm 4" vừa "chưa từng trễ"
    CONSTRAINT ck_hs_12_no_xau_phai_co_lan_tre
        CHECK (nhom_no_cao_nhat IS NULL OR nhom_no_cao_nhat < 2
               OR so_thang_tu_lan_tre_gan_nhat >= 0),
    CONSTRAINT ck_hs_13_so_dem_khong_am
        CHECK (so_lan_tra_cuu_6_thang >= 0 AND so_hop_dong_mo_moi_6_thang >= 0
               AND so_hop_dong_dang_co >= 0 AND so_loai_san_pham >= 0)
);

COMMENT ON TABLE  ho_so_tin_dung IS 'Hồ sơ tín dụng mô phỏng, chỉ ghi thêm — mỗi thay đổi là một phiên bản mới';
COMMENT ON COLUMN ho_so_tin_dung.hieu_luc_tu IS 'Ngày tham chiếu của bản ghi. Bộ tính điểm dùng cột này, KHÔNG dùng ngày hôm nay';
COMMENT ON COLUMN ho_so_tin_dung.so_thang_tu_lan_tre_gan_nhat IS '-1 = chưa từng trễ hạn';
COMMENT ON COLUMN ho_so_tin_dung.nhom_no_cao_nhat IS 'NULL = chưa từng có quan hệ tín dụng. 1..5 theo phân loại nợ CIC';


CREATE TABLE nhat_ky_tra_cuu (
    id                 BIGSERIAL   PRIMARY KEY,
    so_cccd            VARCHAR(12) NOT NULL,
    diem_tra_ve        INTEGER     NOT NULL,
    phien_ban_su_dung  INTEGER     NOT NULL,
    thoi_diem          TIMESTAMPTZ NOT NULL,

    CONSTRAINT ck_nk_cccd_12_chu_so CHECK (so_cccd ~ '^[0-9]{12}$'),
    CONSTRAINT ck_nk_diem_trong_thang CHECK (diem_tra_ve BETWEEN 150 AND 750)
);

COMMENT ON TABLE nhat_ky_tra_cuu IS 'Nhật ký mỗi lượt tra cứu điểm tín dụng';


-- ── 3 index ──
CREATE INDEX idx_ho_so_so_cccd        ON ho_so_tin_dung (so_cccd);
CREATE INDEX idx_nhat_ky_so_cccd      ON nhat_ky_tra_cuu (so_cccd);
CREATE INDEX idx_nhat_ky_thoi_diem    ON nhat_ky_tra_cuu (thoi_diem);

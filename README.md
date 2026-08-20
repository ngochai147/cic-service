# CIC Mock Service

Nguồn dữ liệu tín dụng mô phỏng cho hệ thống VENTO. Nhận số CCCD, trả điểm tín dụng CIC
thang 150–750.

Service này lấp khoảng trống: hệ thống chấm điểm của VENTO chú thích 13 đặc trưng là "từ
CIC" nhưng thực tế cả 13 đều do người vay tự khai. Ranh giới kiến trúc ở đây được đặt sao
cho khi có API CIC thật thì bên tiêu thụ chỉ phải đổi URL.

**Trạng thái:** backend hoàn chỉnh, có bảng điều khiển web trong
[`cic-web/vite-project`](../cic-web/vite-project). Chưa tích hợp vào `ai-service`.

---

## Nguyên tắc: service chỉ là nguồn dữ liệu

| Service làm | Bên tiêu thụ làm |
|---|---|
| Trả điểm tín dụng CIC (thang 150–750) | Ánh xạ sang thang FICO |
| Ghi nhật ký tra cứu | Quyết định duyệt / từ chối |
| Lưu lịch sử phiên bản hồ sơ | Áp ngưỡng, chính sách hạn mức, lãi suất |

Không có logic nghiệp vụ cho vay nào trong service này.

---

## Chạy

### Cách 1 — Docker Compose (khuyến nghị)

```bash
docker compose up --build
curl http://localhost:8082/actuator/health
curl http://localhost:8082/api/v1/diem-tin-dung/079081000001
```

### Cách 2 — Chạy local, PostgreSQL riêng

```bash
docker run -d --name cic-db \
  -e POSTGRES_DB=cic_mock -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_INITDB_ARGS="--encoding=UTF8 --locale=C" \
  -p 5432:5432 postgres:16-alpine

./gradlew bootRun
```

Flyway tự áp `V1__tao_bang.sql` (2 bảng, 13 CHECK constraint, 3 index) và
`V2__seed_ho_so_tin_dung.sql` (1000 bản ghi) khi khởi động lần đầu.

Biến môi trường: `CIC_DB_URL` · `CIC_DB_USER` · `CIC_DB_PASSWORD` · `CIC_PORT` (mặc định 8082).

### Chạy test

```bash
./gradlew test
```

117 test, không cần database ngoài (dùng H2 in-memory) và không cần chạy server.

---

## API

| Method | Đường dẫn | Mục đích |
|---|---|---|
| `GET` | `/api/v1/diem-tin-dung/{soCccd}` | **Endpoint chính** — tra điểm tín dụng |
| `GET` | `/api/v1/diem-tin-dung/{soCccd}?chiTiet=true` | Kèm bảng phân rã 5 nhóm yếu tố |
| `GET` | `/api/v1/ho-so/{soCccd}` | Hồ sơ thô, phiên bản mới nhất |
| `GET` | `/api/v1/ho-so/{soCccd}/lich-su` | Toàn bộ phiên bản của một CCCD |
| `POST` | `/api/v1/ho-so` | Tạo phiên bản mới cho một CCCD |
| `GET` | `/api/v1/nhat-ky?soCccd=&tu=&den=` | Nhật ký tra cứu |
| `GET` | `/api/v1/ho-so?tuKhoa=&nhomNo=&trang=&kichThuoc=` | Danh sách phiên bản hiện hành, có phân trang |
| `GET` | `/api/v1/thong-ke` | Thống kê trên toàn bộ hồ sơ hiện hành |
| `GET` | `/api/v1/cau-hinh` | Trọng số, thang điểm, trạng thái mô phỏng |
| `GET` | `/actuator/health` | Health check |

Ba endpoint `/ho-so` (danh sách), `/thong-ke` và `/cau-hinh` được thêm để phục vụ giao diện
trong [`cic-web/vite-project`](../cic-web/vite-project). Cả ba đều **chỉ đọc** và **không ghi
nhật ký tra cứu** — nhật ký chỉ dành cho lượt tra điểm thật của một CCCD, nếu ghi ở đó thì
mỗi lần mở danh sách sẽ đẻ ra hàng trăm dòng rác.

### Phản hồi mặc định

```json
{
  "soCccd": "079081000001",
  "diemCic": 735,
  "thoiDiemTraCuu": "2026-08-10T17:30:41+07:00"
}
```

### Phản hồi với `?chiTiet=true`

```json
{
  "soCccd": "079081000001",
  "diemCic": 735,
  "phienBanHoSo": 1,
  "thoiDiemTraCuu": "2026-08-10T17:30:41+07:00",
  "phanRa": {
    "lichSuTraNo":    { "diem": 100.0, "trongSo": 0.35, "dongGop": 35.0 },
    "duNoHienTai":    { "diem": 95.0,  "trongSo": 0.30, "dongGop": 28.5 },
    "thoiGianQuanHe": { "diem": 100.0, "trongSo": 0.15, "dongGop": 15.0 },
    "tinDungMoi":     { "diem": 100.0, "trongSo": 0.10, "dongGop": 10.0 },
    "coCauTinDung":   { "diem": 90.0,  "trongSo": 0.10, "dongGop": 9.0 },
    "tongDiem": 97.5
  }
}
```

### Mã lỗi

| Mã | Khi nào | Body |
|---|---|---|
| `400` | CCCD không đủ 12 chữ số hoặc chứa ký tự lạ | `{ "maLoi": "CCCD_KHONG_HOP_LE", "thongDiep": "..." }` |
| `400` | `POST /ho-so` vi phạm ràng buộc dữ liệu | `{ "maLoi": "DU_LIEU_KHONG_HOP_LE", "thongDiep": "..." }` |
| `503` | Bật chế độ mô phỏng sự cố | `{ "maLoi": "CIC_KHONG_KHA_DUNG", "thongDiep": "..." }` |
| `500` | Lỗi hệ thống | `{ "maLoi": "LOI_HE_THONG", "thongDiep": "..." }` |

**Không có `404` ở bất kỳ endpoint nào.** CCCD chưa tồn tại không phải lỗi: hệ thống dựng
hồ sơ tín dụng mới, lưu vào DB, và trả `200` với điểm nền 464.

---

## 10 CCCD demo

| CCCD | Kịch bản | Điểm |
|---|---|---|
| `079081000001` | Khách hàng xuất sắc — sạch nợ, dùng 15% hạn mức, 12 năm lịch sử | **735** |
| `001185000002` | Khách hàng tốt — sạch nợ, dùng 35% hạn mức, 7 năm | **685** |
| `048092000003` | Khách hàng khá — trễ 1 lần cách 20 tháng, dùng 50% hạn mức | **575** |
| `079188000004` | Dùng gần hết hạn mức — sạch nợ nhưng 95% hạn mức | **541** |
| `074095000005` | Vay dồn dập — sạch nợ, 6 tra cứu + 4 hợp đồng mới / 6 tháng | **607** |
| `056100000006` | Lịch sử ngắn — sạch nợ, mới mở quan hệ 8 tháng | **606** |
| `064087000007` | Đã hồi phục — từng nợ nhóm 3 cách 40 tháng, nay sạch | **642** |
| `040190000008` | Nợ nhóm 3 — trễ 2 lần / 12 tháng | **437** |
| `038086000009` | Nợ nhóm 4 — trễ 4 lần / 12 tháng, 88% hạn mức | **326** |
| `089182000010` | Nợ nhóm 5 — trễ 7 lần, quá hạn trên 360 ngày | **301** |
| `079203001234` | Hồ sơ cho kịch bản demo đầu-cuối, đang dùng 92% hạn mức | **539** |
| *bất kỳ CCCD khác* | Hồ sơ tín dụng mới | **464** |

Bốn kịch bản `079188000004`, `074095000005`, `056100000006`, `064087000007` là bằng chứng
bộ tính điểm có mô hình thật chứ không đọc số từ bảng: người **sạch nợ hoàn toàn** vẫn có
thể điểm thấp vì dùng hết hạn mức, vay dồn dập, hoặc lịch sử quá ngắn.

### Kịch bản demo đầu-cuối

```bash
# 1. Tra điểm — đang dùng 92% hạn mức
curl "http://localhost:8082/api/v1/diem-tin-dung/079203001234"
# -> 539

# 2. Khách trả bớt nợ: POST phiên bản 2, chỉ còn dùng 30% hạn mức
curl -X POST "http://localhost:8082/api/v1/ho-so" \
  -H "Content-Type: application/json" \
  -d '{
    "soCccd": "079203001234", "hoTen": "Trịnh Hải Đăng",
    "hieuLucTu": "2026-08-07",
    "tenKichBan": "Đã trả bớt nợ",
    "nhomNoCaoNhat": 1,
    "soLanTreHan12Thang": 0, "soLanTreHan24Thang": 0,
    "soNgayTreDaiNhat": 0, "soThangTuLanTreGanNhat": -1,
    "tongDuNo": 150000000, "tongHanMuc": 500000000,
    "duNoTheTinDung": 30000000, "hanMucThe": 100000000,
    "ngayMoQuanHeDauTien": "2021-08-07",
    "soLanTraCuu6Thang": 2, "soHopDongMoMoi6Thang": 1,
    "soHopDongDangCo": 3, "soLoaiSanPham": 2
  }'

# 3. Tra lại cùng CCCD — điểm tăng
curl "http://localhost:8082/api/v1/diem-tin-dung/079203001234?chiTiet=true"
# -> 666, phienBanHoSo = 2

# 4. Lịch sử giải thích được vì sao tăng
curl "http://localhost:8082/api/v1/ho-so/079203001234/lich-su"
# -> 2 phiên bản, tongDuNo 460tr -> 150tr
```

Hai con số 539 và 666 được khẳng định bằng test
(`HoSoApiTest.kichBanDemoDauCuoi`). Bỏ `hieuLucTu` khỏi thân request thì service lấy ngày
hôm nay, và điểm sẽ nhích lên theo thời gian vì lịch sử tín dụng dài thêm — đúng như thiết
kế, nhưng khi đó con số không còn khớp README.

Đây là bằng chứng bộ tính điểm thật sự chạy, không phải đọc số từ bảng.

---

## Bộ tính điểm

Mỗi nhóm yếu tố cho ra điểm thành phần 0–100. Tổng có trọng số ra 0–100, giãn tuyến tính
sang thang CIC:

```
diem_cic = round(150 + tong_diem / 100 × 600),  clamp về [150, 750]
```

| Nhóm yếu tố | Trọng số | Đầu vào |
|---|---|---|
| Lịch sử trả nợ | 35% | nhóm nợ cao nhất, số lần trễ 12/24 tháng, số ngày quá hạn dài nhất, số tháng từ lần trễ gần nhất |
| Dư nợ hiện tại | 30% | tỉ lệ dùng tổng hạn mức (60%) và tỉ lệ dùng hạn mức thẻ (40%) |
| Thời gian quan hệ tín dụng | 15% | số năm từ ngày mở quan hệ đầu tiên, bão hoà ở 7 năm |
| Tín dụng mới | 10% | số lượt tra cứu và số hợp đồng mở mới trong 6 tháng |
| Cơ cấu tín dụng | 10% | số loại sản phẩm tín dụng đang có |

Mọi trọng số và ngưỡng nằm trong khối `cic.cham-diem` của
[`application.yml`](src/main/resources/application.yml). Hiệu chuẩn lại chỉ cần sửa yml,
không biên dịch lại. Nếu tổng 5 trọng số khác 1.0 thì **service không khởi động được**.

### Hai quyết định thiết kế đáng chú ý

**Điểm không được lưu trong DB.** Bảng `ho_so_tin_dung` chỉ chứa dữ liệu tín dụng thô.
Điểm tính lại mỗi lần tra cứu, nên không thể có chuyện dữ liệu và điểm lệch nhau.

**Ngày tham chiếu là `hieu_luc_tu` của chính bản ghi, không phải hôm nay.** Năm cột thời
gian khác đều lưu số đếm đã chốt tại thời điểm chụp; cả bản ghi vốn đã là một ảnh chụp tại
`hieu_luc_tu`. Nếu đem riêng `ngay_mo_quan_he_dau_tien` so với "hôm nay" thì điểm sẽ tự
trôi theo thời gian dù không ai sửa dữ liệu — demo hôm nay 612 điểm, tập dượt tháng sau
613 điểm, không giải thích được. Cách làm này cũng khớp thực tế: một báo cáo CIC ghi ngày
07/08/2026 nói "12 năm lịch sử tín dụng"; mở lại file đó năm sau vẫn ghi 12 năm. Muốn số
mới thì xin báo cáo mới — trong hệ thống này là `POST` thêm một phiên bản.

Tính tất định được chặn bằng kiểu dữ liệu chứ không bằng kỷ luật:
`BoTinhDiem` nhận đúng một thứ qua constructor — `ThamSoChamDiem`. Không `Clock`, không
`LocalDate`. Có test dùng reflection kiểm constructor và test quét mã nguồn cả package
`service.chamdiem` để chặn mọi cách gọi thời gian thực.

---

## Mô hình dữ liệu

`ho_so_tin_dung` là bảng **chỉ ghi thêm**: mỗi thay đổi của một CCCD là một dòng mới với
`phien_ban = max + 1`. Không UPDATE, không DELETE. `so_cccd` **không** unique;
`UNIQUE(so_cccd, phien_ban)` mới là khoá tự nhiên. Tra cứu luôn lấy phiên bản mới nhất.

Hai cột bắt buộc nullable: `nhom_no_cao_nhat` và `ngay_mo_quan_he_dau_tien`. Đó là cách
biểu diễn hồ sơ **chưa từng có quan hệ tín dụng** — khác hẳn "nhóm 1, sạch nợ". Nhờ đó hồ
sơ mới nhận điểm nền (464) chứ không nhận điểm tuyệt đối.

### Sáu ràng buộc nghiệp vụ khi `POST /api/v1/ho-so`

```
nhomNoCaoNhat trong [1,5] hoặc null
tongDuNo <= tongHanMuc
duNoTheTinDung <= hanMucThe
ngayMoQuanHeDauTien <= hieuLucTu          (không phải "<= hôm nay")
nhomNoCaoNhat >= 2  =>  soThangTuLanTreGanNhat >= 0
soLanTreHan12Thang <= soLanTreHan24Thang
```

Ràng buộc thứ 5 chặn dữ liệu tự mâu thuẫn: không thể tạo hồ sơ vừa "nợ nhóm 4" vừa "chưa
từng trễ hạn". Cả sáu được kiểm ở tầng service (để có thông điệp lỗi rõ ràng) **và** ở
tầng DB bằng CHECK constraint (để chặn cả script nạp tay).

---

## Sinh lại dữ liệu seed

```bash
python tools/sinh_du_lieu_seed.py
```

Script là **nguồn sự thật duy nhất** cho bộ persona. Nó sinh ra cả
`V2__seed_ho_so_tin_dung.sql` và `src/test/resources/persona.json`, nên dữ liệu seed và
dữ liệu test không thể lệch nhau. Hạt giống random cố định và ngày tham chiếu cố định
(2026-08-07) nên chạy lại cho ra đúng file cũ — checksum Flyway không đổi.

---

## Mô phỏng sự cố

```yaml
cic:
  mo-phong:
    do-tre-ms: 0        # >0 → chèn độ trễ nhân tạo
    ty-le-loi: 0.0      # 0.15 → 15% request trả 503 CIC_KHONG_KHA_DUNG
```

Mặc định tắt cả hai. Số ngẫu nhiên chỉ tồn tại ở tầng interceptor, hoàn toàn ngoài
`BoTinhDiem` — request nào đi qua được thì vẫn nhận đúng con số như khi tắt mô phỏng. Khi
tắt thì toàn hệ thống không có ngẫu nhiên nào.

---

## Kiểm chứng

| Phạm vi | Cách kiểm | Lệnh |
|---|---|---|
| Bộ tính điểm, 10 persona, tính đơn điệu, tính tất định, API, 6 ràng buộc | 117 test đơn vị và tích hợp, H2 in-memory | `./gradlew test` |
| Hai migration Flyway, 13 CHECK constraint, 1000 bản ghi seed trên PostgreSQL thật | Script tự động, cần Docker | `bash tools/kiem_tra_postgres.sh` |
| Toàn bộ đóng gói | Docker Compose | `docker compose up --build` |
| Mọi endpoint trả đúng mã trạng thái trên PostgreSQL | Bước 7 của script trên | `bash tools/kiem_tra_postgres.sh` |

Test trong dự án dùng H2 với schema do Hibernate sinh, vì H2 không hiểu toán tử regex `~`
của PostgreSQL trong các CHECK constraint ở V1. `tools/kiem_tra_postgres.sh` lấp đúng
khoảng trống đó: nó dựng PostgreSQL 16, cho Flyway áp V1 + V2, đếm lại 13 CHECK và 1000
bản ghi, thử ghi hai bản ghi bẩn để chắc ràng buộc thật sự chặn, so điểm của cả 11 CCCD demo
qua HTTP với điểm khi chạy test, rồi gọi **mọi** endpoint và kiểm mã trạng thái.

Bước cuối không phải cho đủ bộ. Ba lỗi thật đã lọt qua toàn bộ test H2 và chỉ lộ ra ở đây:

1. Spring Boot 4 tách autoconfiguration ra từng module — chỉ có `flyway-core` trên classpath
   thì Flyway **im lặng** không chạy migration nào. Cần `spring-boot-starter-flyway`.
2. `nhom_no_cao_nhat SMALLINT` lệch kiểu với `Integer` của entity, `ddl-auto=validate` chặn
   khởi động. Test dùng schema do Hibernate sinh nên không thể thấy.
3. PostgreSQL từ chối `? is null` khi không suy được kiểu tham số →
   `GET /api/v1/nhat-ky` trả 500 dù mọi test vẫn xanh. Xem ghi chú trong
   `NhatKyTraCuuRepository.timTheoDieuKien`.

---

## Ba hạn chế phải nêu trong báo cáo

1. **Dữ liệu mô phỏng, không phải CIC thật.** Service không làm mô hình PD của VENTO chính
   xác hơn về mặt thống kê. Giá trị nằm ở chỗ khác: loại bỏ khâu tự khai, bảo đảm dữ liệu
   nhất quán nội tại, tạo sẵn ranh giới tích hợp để thay bằng API thật.
2. **Trọng số 5 nhóm yếu tố là giả định** lấy theo mô hình FICO — mô hình mà CIC tham chiếu
   khi xây thang điểm, và là bộ trọng số duy nhất được công bố công khai. CIC không công bố
   trọng số chính thức. Đây là giả định có căn cứ, không phải số liệu chính thức.
3. **Ánh xạ CIC → FICO là xấp xỉ.** Hai thang do hai tổ chức xây trên hai tập dân số khác
   nhau; không có bảng quy đổi chuẩn nào giữa chúng.

### Một phát hiện của quá trình hiệu chuẩn

Với bộ trọng số FICO, **một yếu tố xấu đơn lẻ ở nhóm 10–15% không thể kéo điểm xuống sâu.**
`074095000005` (vay dồn dập) và `056100000006` (lịch sử ngắn) đều sạch nợ hoàn toàn nên vẫn
đạt trên 600 dù có một yếu tố rất xấu. Đây là hành vi đúng của mô hình chứ không phải lỗi —
nhưng nó cho thấy nhóm "thời gian quan hệ tín dụng" 15% và "cơ cấu tín dụng" 10% chỉ đủ để
hạ hồ sơ mỏng xuống mức trung bình, không đủ để loại.

Hệ quả mạnh hơn: một hồ sơ **nợ nhóm 4** mà 65% trọng số còn lại hoàn hảo vẫn đạt quanh
530–540. Hành vi này được ghi thành test
(`BoTinhDiemDonDieuTest.noXauNhungPhanConLaiHoanHaoThiVanTrenHoSoMoi`) để nó là một quyết
định thiết kế được kiểm chứng chứ không phải điều bất ngờ lúc demo. Muốn chính sách chặt
hơn với nhóm thin-file hoặc loại thẳng nhóm nợ xấu thì phải xử lý ở tầng Rule Engine của
VENTO bằng cổng chặn nhóm nợ, không phải bằng cách vặn trọng số ở bộ tính điểm CIC.

---

## Ngoài phạm vi đợt này

- Tích hợp `ai-service` gọi sang service này qua HTTP, kèm xử lý timeout / retry / fallback
- Trả về `cic_debt_group` và các đặc trưng khác ngoài `cic_score`
- Báo cáo tín dụng đầy đủ: danh sách hợp đồng, lịch sử trả nợ 24 tháng, lịch sử tra cứu
- Lưu snapshot báo cáo tại thời điểm thẩm định + hash lên Hyperledger Fabric
- Xác thực giữa các service (API key / mTLS)

Kiến trúc hiện tại không cản đường bất kỳ mục nào ở trên: dữ liệu thô đã có sẵn trong bảng,
thêm trường vào response là việc của tầng DTO.

#!/usr/bin/env bash
# Kiểm chứng phần mà test đơn vị KHÔNG bao phủ được: hai migration Flyway chạy thật trên
# PostgreSQL, gồm 13 CHECK constraint và 1000 bản ghi seed.
#
# Test trong dự án dùng H2 với schema do Hibernate sinh, vì H2 không hiểu toán tử regex ~
# của PostgreSQL trong V1. Script này lấp đúng khoảng trống đó.
#
# Cần: Docker đang chạy. Dùng:  bash tools/kiem_tra_postgres.sh
set -euo pipefail

TEN_DB=cic-db-kiemtra
CONG_DB=55432
CONG_APP=18082
GOC="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

don_dep() {
  echo "--- Dọn dẹp ---"
  [[ -n "${PID_APP:-}" ]] && kill "$PID_APP" 2>/dev/null || true
  docker rm -f "$TEN_DB" >/dev/null 2>&1 || true
}
trap don_dep EXIT

echo "--- 1/7 Khởi động PostgreSQL 16 ---"
docker rm -f "$TEN_DB" >/dev/null 2>&1 || true
docker run -d --name "$TEN_DB" \
  -e POSTGRES_DB=cic_mock -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_INITDB_ARGS="--encoding=UTF8 --locale=C" \
  -p "$CONG_DB:5432" postgres:16-alpine >/dev/null

for _ in $(seq 1 40); do
  if docker exec "$TEN_DB" pg_isready -U postgres -d cic_mock >/dev/null 2>&1; then break; fi
  sleep 1
done
echo "PostgreSQL sẵn sàng."

echo "--- 2/7 Build jar ---"
(cd "$GOC" && ./gradlew bootJar -x test --console=plain -q)
# Loại -plain.jar: task `jar` của Gradle cũng sinh ra nó nhưng nó không chạy được
JAR="$(ls "$GOC"/build/libs/*.jar | grep -v -- '-plain\.jar$' | head -1)"

echo "--- 3/7 Chạy service, Flyway áp V1 + V2 ---"
CIC_DB_URL="jdbc:postgresql://localhost:$CONG_DB/cic_mock" \
CIC_DB_USER=postgres CIC_DB_PASSWORD=postgres CIC_PORT="$CONG_APP" \
  java -jar "$JAR" > "$GOC/build/kiem_tra_postgres.log" 2>&1 &
PID_APP=$!

for _ in $(seq 1 60); do
  if curl -sf "http://localhost:$CONG_APP/actuator/health" >/dev/null 2>&1; then break; fi
  if ! kill -0 "$PID_APP" 2>/dev/null; then
    echo "SERVICE CHET. 40 dòng log cuối:"; tail -40 "$GOC/build/kiem_tra_postgres.log"; exit 1
  fi
  sleep 2
done

echo "health: $(curl -s "http://localhost:$CONG_APP/actuator/health")"

echo "--- 4/7 Kiểm tra schema và seed ---"
psql() { docker exec -e PGPASSWORD=postgres "$TEN_DB" psql -U postgres -d cic_mock -tAc "$1"; }
echo "migration đã áp:   $(psql "select string_agg(version, ',' order by version) from flyway_schema_history where success")"
echo "số bản ghi hồ sơ:  $(psql 'select count(*) from ho_so_tin_dung')  (kỳ vọng 1000)"
echo "số CHECK trên bảng: $(psql "select count(*) from pg_constraint where conrelid = 'ho_so_tin_dung'::regclass and contype = 'c'")  (kỳ vọng 13)"
echo "số index:          $(psql "select count(*) from pg_indexes where tablename in ('ho_so_tin_dung','nhat_ky_tra_cuu')")"

echo "--- 5/7 CHECK constraint thực sự chặn dữ liệu bẩn ---"
if docker exec -e PGPASSWORD=postgres "$TEN_DB" psql -U postgres -d cic_mock -c \
  "insert into ho_so_tin_dung (so_cccd, phien_ban, hieu_luc_tu, ho_ten, nhom_no_cao_nhat, so_thang_tu_lan_tre_gan_nhat) values ('079203009991', 1, '2026-08-07', 'Bẩn', 4, -1)" \
  >/dev/null 2>&1; then
  echo "LỖI: DB nhận được hồ sơ vừa nợ nhóm 4 vừa chưa từng trễ hạn"; exit 1
else
  echo "OK: ràng buộc 5 chặn được hồ sơ tự mâu thuẫn"
fi

if docker exec -e PGPASSWORD=postgres "$TEN_DB" psql -U postgres -d cic_mock -c \
  "insert into ho_so_tin_dung (so_cccd, phien_ban, hieu_luc_tu, ho_ten, tong_du_no, tong_han_muc) values ('079203009992', 1, '2026-08-07', 'Bẩn', 600, 500)" \
  >/dev/null 2>&1; then
  echo "LỖI: DB nhận được dư nợ vượt hạn mức"; exit 1
else
  echo "OK: ràng buộc 2 chặn được dư nợ vượt hạn mức"
fi

echo "--- 6/7 Điểm qua API phải khớp điểm khi chạy test ---"
declare -A KY_VONG=(
  [079081000001]=735 [001185000002]=685 [048092000003]=575 [079188000004]=541
  [074095000005]=607 [056100000006]=606 [064087000007]=642 [040190000008]=437
  [038086000009]=326 [089182000010]=301 [079203001234]=539
)
LOI=0
for cccd in "${!KY_VONG[@]}"; do
  diem=$(curl -s "http://localhost:$CONG_APP/api/v1/diem-tin-dung/$cccd" \
         | grep -oE '"diemCic":[0-9]+' | grep -oE '[0-9]+')
  if [[ "$diem" == "${KY_VONG[$cccd]}" ]]; then
    echo "  OK   $cccd -> $diem"
  else
    echo "  SAI  $cccd -> $diem (kỳ vọng ${KY_VONG[$cccd]})"; LOI=1
  fi
done

diem_la=$(curl -s "http://localhost:$CONG_APP/api/v1/diem-tin-dung/079203000000" \
          | grep -oE '"diemCic":[0-9]+' | grep -oE '[0-9]+')
echo "  CCCD lạ -> $diem_la (kỳ vọng 464, ràng buộc cứng >= 431)"
[[ "$diem_la" -ge 431 ]] || LOI=1

echo "  400 với CCCD 11 số: $(curl -s -o /dev/null -w '%{http_code}' "http://localhost:$CONG_APP/api/v1/diem-tin-dung/07920300777")"
echo "  bản ghi sau khi tra CCCD lạ: $(psql "select count(*) from ho_so_tin_dung where so_cccd = '079203000000'") (kỳ vọng 1)"
echo "  dòng nhật ký:                $(psql 'select count(*) from nhat_ky_tra_cuu')"

echo "--- 7/7 Mọi endpoint phải trả đúng mã trạng thái ---"
# Bước này tồn tại vì test đơn vị chạy trên H2 không bắt được lỗi phương ngữ SQL.
# Ví dụ thật: PostgreSQL từ chối "? is null" khi không suy được kiểu tham số, còn H2 thì
# chấp nhận — /api/v1/nhat-ky đã từng trả 500 dù toàn bộ test vẫn xanh.
kiem_ma() {
  local mong_doi="$1" duong_dan="$2" phuong_thuc="${3:-GET}" than="${4:-}"
  local ma
  if [[ "$phuong_thuc" == "POST" ]]; then
    ma=$(curl -s -o /dev/null -w '%{http_code}' -X POST "http://localhost:$CONG_APP$duong_dan" \
         -H "Content-Type: application/json" -d "$than")
  else
    ma=$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:$CONG_APP$duong_dan")
  fi
  if [[ "$ma" == "$mong_doi" ]]; then
    echo "  OK   $mong_doi  $phuong_thuc $duong_dan"
  else
    echo "  SAI  $ma (chờ $mong_doi)  $phuong_thuc $duong_dan"; LOI=1
  fi
}

THAN_HOP_LE='{"soCccd":"079203009900","hoTen":"Kiểm chứng","nhomNoCaoNhat":1,
 "soLanTreHan12Thang":0,"soLanTreHan24Thang":0,"soNgayTreDaiNhat":0,
 "soThangTuLanTreGanNhat":-1,"tongDuNo":100000000,"tongHanMuc":500000000,
 "duNoTheTinDung":0,"hanMucThe":0,"ngayMoQuanHeDauTien":"2020-01-01",
 "soLanTraCuu6Thang":1,"soHopDongMoMoi6Thang":0,"soHopDongDangCo":2,"soLoaiSanPham":2}'
THAN_SAI='{"soCccd":"079203009901","hoTen":"Sai","nhomNoCaoNhat":4,
 "soLanTreHan12Thang":0,"soLanTreHan24Thang":0,"soNgayTreDaiNhat":0,
 "soThangTuLanTreGanNhat":-1,"tongDuNo":0,"tongHanMuc":0,
 "duNoTheTinDung":0,"hanMucThe":0,"soLanTraCuu6Thang":0,"soHopDongMoMoi6Thang":0,
 "soHopDongDangCo":1,"soLoaiSanPham":1}'

kiem_ma 200 "/actuator/health"
kiem_ma 200 "/api/v1/diem-tin-dung/079081000001"
kiem_ma 200 "/api/v1/diem-tin-dung/079081000001?chiTiet=true"
kiem_ma 400 "/api/v1/diem-tin-dung/abc"
kiem_ma 200 "/api/v1/ho-so"
kiem_ma 200 "/api/v1/ho-so?tuKhoa=nguy%E1%BB%85n&nhomNo=1&trang=1&kichThuoc=5"
kiem_ma 400 "/api/v1/ho-so?nhomNo=9"
kiem_ma 200 "/api/v1/ho-so/079081000001"
kiem_ma 200 "/api/v1/ho-so/079081000001/lich-su"
kiem_ma 200 "/api/v1/nhat-ky"
kiem_ma 200 "/api/v1/nhat-ky?soCccd=079081000001"
kiem_ma 200 "/api/v1/nhat-ky?tu=2020-01-01"
kiem_ma 200 "/api/v1/nhat-ky?den=2099-12-31"
kiem_ma 200 "/api/v1/nhat-ky?soCccd=079081000001&tu=2020-01-01&den=2099-12-31"
kiem_ma 200 "/api/v1/thong-ke"
kiem_ma 200 "/api/v1/cau-hinh"
kiem_ma 201 "/api/v1/ho-so" POST "$THAN_HOP_LE"
kiem_ma 400 "/api/v1/ho-so" POST "$THAN_SAI"

# Thân phản hồi phải có nội dung thật, không phải mảng rỗng vì lỗi bị nuốt
SO_DONG_NHAT_KY=$(curl -s "http://localhost:$CONG_APP/api/v1/nhat-ky" \
                  | grep -o '"id"' | wc -l | tr -d ' ')
echo "  nhật ký trả về $SO_DONG_NHAT_KY dòng"
[[ "$SO_DONG_NHAT_KY" -gt 0 ]] || { echo "  SAI: nhật ký rỗng dù đã tra cứu nhiều lượt"; LOI=1; }

if [[ "$LOI" -ne 0 ]]; then echo "=== CÓ SAI LỆCH ==="; exit 1; fi
echo "=== TẤT CẢ ĐÚNG ==="

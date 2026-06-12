# Humanitarian Logistics Social Sentiment

Ung dung Java desktop phan tich thay doi tam ly cong chung theo thoi gian tu du lieu mang xa hoi trong tham hoa.

Project hien thuc phien ban cho **De tai 1 - Bai toan 1**:

- Doc du lieu bai viet/binh luan tu CSV.
- Quan ly du lieu tren giao dien: them, sua, xoa, luu CSV, tai lai CSV.
- Tien xu ly van ban.
- Phan loai cam xuc tich cuc, tieu cuc, trung lap bang mo hinh keyword co the thay the.
- Gom nhom thong ke theo ngay.
- Hien thi bang du lieu va bieu do tren Java Swing.

## Yeu cau

- Java JDK 17 tro len.
- Khong can Maven/Gradle.

## Chay ung dung

Tren PowerShell:

```powershell
.\scripts\run.ps1
```

Hoac bien dich/chay thu cong:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp out app.Main
```

## Su dung giao dien

- Nhap tu khoa cach nhau bang dau phay, vi du: `bao Yagi, cuu tro, thiet hai`.
- Nhap khoang ngay theo dinh dang `yyyy-MM-dd`.
- Bam `Phan tich` de cap nhat bang va bieu do.
- Tick `Hien tat ca` de xem toan bo du lieu, bo qua bo loc tu khoa va khoang ngay.
- Bam `Them` de them post/comment moi.
- Chon mot dong trong bang roi bam `Sua` de cap nhat du lieu.
- Chon mot dong trong bang roi bam `Xoa` de xoa du lieu khoi danh sach hien tai.
- Bam `Luu CSV` de ghi cac thay doi vao `data/sample_posts.csv`.
- Bam `Tai lai` de doc lai du lieu tu file CSV.

Luu y: neu them/sua/xoa ma chua bam `Luu CSV`, thay doi chi ton tai trong phien chay hien tai.
Sau khi bam `Them`, ung dung tu bat `Hien tat ca` de ban thay ngay ban ghi vua them.

## Cau truc

```text
src/main/java/app
  Main.java
  analysis/        Cac bai toan phan tich
  collector/       Bo thu thap du lieu
  config/          Cau hinh tu khoa, khoang thoi gian
  model/           Lop du lieu mien nghiep vu
  preprocessing/   Bo tien xu ly van ban
  repository/      Doc/luu du lieu
  sentiment/       Mo hinh danh gia cam xuc
  ui/              Giao dien Swing
data/
  sample_posts.csv Du lieu mau
scripts/
  run.ps1          Script bien dich va chay
```

## Mo rong

- Them nguon du lieu moi: tao class implement `DataCollector`.
- Doi cach tien xu ly: tao class implement `TextPreprocessor`.
- Doi mo hinh sentiment: tao class implement `SentimentAnalyzer`.
- Them bai toan 2, 3, 4: tao class implement `AnalysisTask`.

Vi du co the thay `KeywordSentimentAnalyzer` bang `PythonApiSentimentAnalyzer` de goi API Python ma khong anh huong GUI va cac lop phan tich.

## Tieu chi cam xuc hien tai

Project dang dung phan tich cam xuc theo tu khoa thu cong.

- Tich cuc: co nhieu cum tu nhu `cam on`, `cuu tro`, `ho tro`, `khoi phuc`, `on dinh`.
- Tieu cuc: co nhieu cum tu nhu `thiet hai`, `mat dien`, `ngap`, `lut`, `cuu toi`, `cuu voi`, `mac ket`, `nguy hiem`.
- Trung lap: khong co tu khoa ro rang hoac diem tich cuc bang diem tieu cuc.

Van ban duoc chuyen ve chu thuong, bo dau tieng Viet va xoa ky tu dac biet truoc khi dem tu khoa.

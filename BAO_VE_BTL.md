# 👨‍🏫 Thầy hỏi – Trò trả lời: Bảo vệ BTL "Quản lý cửa hàng phụ kiện Laptop"

---

## 🔵 PHẦN 1: Tổng quan dự án

**Thầy:** Em hãy giới thiệu tổng quan về bài tập lớn của em?

> **Trả lời:** Dạ em làm ứng dụng **"Quản lý cửa hàng phụ kiện Laptop"** trên nền tảng Android. Ứng dụng quản lý 2 thực thể chính là **Loại phụ kiện** và **Phụ kiện**. Người dùng có thể thêm, sửa, xóa dữ liệu và thực hiện 2 truy vấn báo cáo: liệt kê phụ kiện theo loại và tìm phụ kiện tương thích MacBook giá dưới 500.000đ.

---

**Thầy:** Ứng dụng này giải quyết vấn đề thực tế gì?

> **Trả lời:** Dạ trong thực tế các cửa hàng phụ kiện laptop thường quản lý hàng hóa bằng giấy tờ hoặc Excel, rất mất thời gian tìm kiếm. Ứng dụng này giúp nhân viên **tra cứu nhanh** phụ kiện theo loại, hoặc ngay lập tức tìm được sản phẩm phù hợp với MacBook trong tầm giá, nâng cao hiệu quả bán hàng.

---

**Thầy:** Ứng dụng có mấy màn hình? Mỗi màn hình làm gì?

> **Trả lời:** Dạ có **4 màn hình**:
> 1. `MainActivity` — Menu chính, điều hướng sang các màn hình khác
> 2. `LoaiPhuKienActivity` — CRUD loại phụ kiện (chuột, bàn phím, ốp lưng...)
> 3. `PhuKienActivity` — CRUD phụ kiện chi tiết
> 4. `BaoCaoActivity` — 2 chức năng truy vấn báo cáo

---

**Thầy:** Em dùng công nghệ gì để xây dựng ứng dụng này?

> **Trả lời:** Dạ em dùng **Java** làm ngôn ngữ chính, nền tảng **Android SDK** với compileSdk 34, minSdk 21. Em dùng **SQLite** tích hợp sẵn trong Android để lưu trữ dữ liệu thông qua lớp `SQLiteOpenHelper`, và **AndroidX AppCompat** để tương thích ngược với các phiên bản Android cũ.

---

**Thầy:** Em thiết kế ứng dụng theo mô hình nào?

> **Trả lời:** Dạ em áp dụng mô hình **3 lớp**:
> - **Model** (`LoaiPhuKien`, `PhuKien`): chứa dữ liệu
> - **DAO** (`LoaiPhuKienDAO`, `PhuKienDAO`): xử lý truy vấn SQLite
> - **View** (các Activity + Adapter): hiển thị giao diện cho người dùng
>
> Cách này giúp tách biệt logic và giao diện, dễ bảo trì.

---

## 🔵 PHẦN 2: Cơ sở dữ liệu

**Thầy:** Em thiết kế CSDL như thế nào? Vẽ sơ đồ các bảng?

> **Trả lời:** Dạ em có 2 bảng:
> ```
> LoaiPhuKien (maLoai PK, tenLoai)
>       │
>       │ 1 ──── n
>       ▼
> PhuKien (maPK PK, tenPK, maLoai FK, hangTuongThich, gia)
> ```
> Quan hệ **1 - nhiều**: 1 loại có nhiều phụ kiện, liên kết qua `maLoai`.

---

**Thầy:** Khóa chính (Primary Key) là gì? Em dùng loại khóa chính nào?

> **Trả lời:** Dạ khóa chính là trường **định danh duy nhất** mỗi bản ghi, không được trùng và không được NULL. Em dùng **TEXT làm khóa chính** (vd: "L001", "PK001") thay vì INTEGER tự tăng để dễ nhận biết hơn khi xem dữ liệu.

---

**Thầy:** Khóa ngoại (Foreign Key) là gì? Nếu không có khóa ngoại thì sao?

> **Trả lời:** Dạ khóa ngoại là trường tham chiếu sang khóa chính của bảng khác, đảm bảo **tính toàn vẹn dữ liệu**. Nếu không có khóa ngoại, có thể xảy ra tình trạng phụ kiện tham chiếu đến một loại không tồn tại — gọi là **dữ liệu mồ côi (orphan data)** — gây lỗi khi truy vấn.

---

**Thầy:** `onCreate()` và `onUpgrade()` được gọi khi nào? Khác nhau thế nào?

> **Trả lời:**
> - `onCreate()`: chỉ gọi **đúng 1 lần** khi app cài lần đầu tiên (khi file DB chưa tồn tại) — dùng để tạo bảng
> - `onUpgrade()`: gọi khi **tăng `DB_VERSION`** — dùng để nâng cấp cấu trúc DB (thêm cột, đổi bảng...). Em xử lý bằng cách drop bảng cũ rồi tạo lại

---

**Thầy:** Tại sao em phải đóng database (`db.close()`) sau khi dùng?

> **Trả lời:** Dạ vì SQLite là **tài nguyên hệ thống**. Nếu không đóng, lâu dài sẽ gây **memory leak** (rò rỉ bộ nhớ), làm chậm ứng dụng, thậm chí crash. Đóng DB sau mỗi thao tác là best practice để giải phóng tài nguyên kịp thời.

---

**Thầy:** Sự khác nhau giữa `db.query()` và `db.rawQuery()`?

> **Trả lời:**
> - `db.query()`: phương thức **an toàn**, truyền tham số riêng biệt (tên bảng, cột, điều kiện...), Android tự build SQL → tránh SQL Injection
> - `db.rawQuery()`: viết **SQL thô** trực tiếp, linh hoạt hơn với câu truy vấn phức tạp
>
> Em dùng `rawQuery` cho truy vấn MacBook vì có `LOWER()` và `LIKE` phức tạp, còn lại dùng `db.query()` cho an toàn.

---

**Thầy:** `Cursor` là gì? Em dùng nó như thế nào?

> **Trả lời:** Dạ `Cursor` là **con trỏ** trỏ vào kết quả truy vấn từ SQLite — giống như con trỏ trong Excel di chuyển từng dòng. Em dùng vòng lặp `while(c.moveToNext())` để duyệt từng dòng, rồi dùng `c.getString(index)`, `c.getDouble(index)` để lấy giá trị. Sau khi xong phải gọi `c.close()` để giải phóng bộ nhớ.

---

**Thầy:** Tại sao em dùng `ContentValues` thay vì nối chuỗi SQL trực tiếp?

> **Trả lời:** Dạ vì `ContentValues` giúp **tránh SQL Injection** và code dễ đọc hơn. Android khuyến nghị dùng `ContentValues` thay vì nối chuỗi thủ công để đảm bảo an toàn và tránh lỗi ký tự đặc biệt.

---

**Thầy:** `DatabaseHelper` kế thừa từ lớp nào? Hai phương thức bắt buộc phải override là gì?

> **Trả lời:** Dạ kế thừa từ **`SQLiteOpenHelper`**. Hai phương thức bắt buộc là:
> - `onCreate()`: chạy **một lần** khi app cài lần đầu, tạo bảng
> - `onUpgrade()`: chạy khi **tăng version** DB, dùng để drop và tạo lại bảng

---

**Thầy:** Sự khác nhau giữa `getReadableDatabase()` và `getWritableDatabase()`?

> **Trả lời:**
> - `getReadableDatabase()`: mở DB ở chế độ **chỉ đọc** — dùng cho `SELECT`
> - `getWritableDatabase()`: mở DB ở chế độ **đọc/ghi** — dùng cho `INSERT`, `UPDATE`, `DELETE`
>
> Trong thực tế cả hai đều trả về writable DB trừ khi disk đầy, nhưng dùng đúng mục đích là best practice.

---

## 🔵 PHẦN 3: Lập trình Android

**Thầy:** Activity là gì?

> **Trả lời:** Dạ `Activity` là **một màn hình** trong ứng dụng Android. Mỗi Activity có vòng đời riêng (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`). Trong BTL em có 4 Activity tương ứng 4 màn hình.

---

**Thầy:** Vòng đời Activity (Activity Lifecycle) gồm những giai đoạn nào?

> **Trả lời:** Dạ gồm 6 giai đoạn chính:
> ```
> onCreate()  → khởi tạo UI, kết nối DB
> onStart()   → Activity hiển thị nhưng chưa tương tác được
> onResume()  → đang chạy, người dùng tương tác được
> onPause()   → bị che một phần (vd: dialog)
> onStop()    → không còn hiển thị
> onDestroy() → bị hủy hoàn toàn
> ```
> Em chủ yếu dùng `onCreate()` để khởi tạo giao diện và load dữ liệu.

---

**Thầy:** `setContentView()` dùng để làm gì?

> **Trả lời:** Dạ `setContentView(R.layout.activity_main)` dùng để **gắn file XML layout** vào Activity — tức là chỉ định màn hình này hiển thị giao diện nào. Phải gọi trong `onCreate()` trước khi dùng `findViewById()`.

---

**Thầy:** `findViewById()` trả về cái gì? Tại sao phải ép kiểu?

> **Trả lời:** Dạ `findViewById()` trả về kiểu **`View`** — là lớp cha của tất cả UI component. Vì trả về `View` chung chung nên phải ép kiểu (cast) về đúng loại như `Button`, `EditText`, `RecyclerView`... để dùng được các phương thức đặc trưng của từng loại.

---

**Thầy:** `Intent` là gì? Có mấy loại Intent?

> **Trả lời:** Dạ `Intent` là **"thông điệp"** dùng để điều hướng giữa các Activity hoặc truyền dữ liệu. Có 2 loại:
> - **Explicit Intent** (tường minh): chỉ rõ Activity đích — `new Intent(this, PhuKienActivity.class)` — em dùng loại này
> - **Implicit Intent** (ngầm định): không chỉ rõ Activity, hệ thống tự tìm app phù hợp — vd: mở trình duyệt, gọi điện

---

**Thầy:** Truyền dữ liệu giữa 2 Activity bằng cách nào?

> **Trả lời:** Dạ dùng **`putExtra()`** khi gửi và **`getIntent().getStringExtra()`** khi nhận. Ví dụ:
> ```java
> // Activity A - Gửi
> Intent intent = new Intent(this, DetailActivity.class);
> intent.putExtra("maPK", "PK001");
> startActivity(intent);
>
> // Activity B - Nhận
> String maPK = getIntent().getStringExtra("maPK");
> ```

---

**Thầy:** `RecyclerView` khác `ListView` như thế nào? Tại sao nên dùng RecyclerView?

> **Trả lời:** Dạ:
>
> |  | ListView | RecyclerView |
> |---|---|---|
> | ViewHolder | Tùy chọn | **Bắt buộc** |
> | Animation | Hạn chế | Linh hoạt |
> | Layout | Chỉ dọc | Dọc/Ngang/Grid |
> | Hiệu năng | Thấp hơn | **Cao hơn** |
>
> RecyclerView **tái sử dụng** các View đã tạo (thay vì tạo mới), nên cuộn mượt hơn khi có nhiều item.

---

**Thầy:** ViewHolder Pattern là gì? Tại sao phải dùng?

> **Trả lời:** Dạ `ViewHolder` là class lưu **tham chiếu** đến các View con của một item (tvMa, tvTen...). Nếu không có, mỗi lần scroll phải gọi `findViewById()` lại — rất tốn tài nguyên vì phải duyệt cây View. ViewHolder chỉ gọi `findViewById()` **1 lần** rồi lưu vào object, lần sau dùng lại → tăng hiệu năng đáng kể.

---

**Thầy:** `Adapter` trong RecyclerView gồm những phương thức nào em phải override?

> **Trả lời:** Dạ 3 phương thức bắt buộc:
> - `onCreateViewHolder()`: **inflate** (tạo) layout cho từng item
> - `onBindViewHolder()`: **gán dữ liệu** vào view của item tại vị trí `position`
> - `getItemCount()`: trả về **số lượng** phần tử trong danh sách

---

**Thầy:** `notifyDataSetChanged()` dùng để làm gì?

> **Trả lời:** Dạ sau khi thêm/sửa/xóa dữ liệu trong List, RecyclerView **không tự biết** data đã thay đổi. Phải gọi `adapter.notifyDataSetChanged()` để báo cho Adapter biết cần **vẽ lại toàn bộ danh sách** theo dữ liệu mới.

---

**Thầy:** Khi người dùng nhấn vào một item trong danh sách, em xử lý thế nào?

> **Trả lời:** Dạ em dùng **Interface callback** `OnItemClick` định nghĩa trong Adapter. Activity implement interface này, khi user click thì Adapter gọi `listener.onClick(item)`, Activity nhận dữ liệu rồi điền vào các `EditText` để sửa.

---

**Thầy:** `Spinner` là gì? Em dùng ở đâu?

> **Trả lời:** Dạ `Spinner` là **dropdown list** — cho người dùng chọn 1 trong nhiều lựa chọn. Em dùng trong `PhuKienActivity` để chọn loại phụ kiện khi thêm/sửa, và trong `BaoCaoActivity` để chọn loại cần xem báo cáo. Gắn dữ liệu qua `ArrayAdapter`.

---

**Thầy:** `Toast` là gì? Em dùng ở đâu trong project?

> **Trả lời:** Dạ `Toast` là **thông báo ngắn** hiện ở góc màn hình rồi tự biến mất, không cần người dùng tương tác. Em dùng để thông báo khi người dùng quên nhập dữ liệu ("Nhập đầy đủ!"), hoặc khi thêm/xóa/sửa thành công.

---

**Thầy:** `ArrayAdapter` là gì? Khác `RecyclerView.Adapter` như thế nào?

> **Trả lời:** Dạ `ArrayAdapter` là adapter **đơn giản** có sẵn trong Android, phù hợp với `ListView` hoặc `Spinner` khi chỉ cần hiển thị text đơn giản. `RecyclerView.Adapter` phải tự viết nhưng **linh hoạt hơn** — có thể tùy chỉnh layout phức tạp, hỗ trợ animation. Em dùng `ArrayAdapter` cho Spinner (danh sách loại), còn `RecyclerView.Adapter` cho bảng dữ liệu chính.

---

## 🔵 PHẦN 4: Nghiệp vụ & Xử lý lỗi

**Thầy:** Nêu 2 chức năng báo cáo của em và câu SQL tương ứng?

> **Trả lời:**
> 1. **Liệt kê theo loại:**
> ```sql
> SELECT * FROM PhuKien WHERE maLoai = ?
> ```
> 2. **Tìm phụ kiện tương thích MacBook giá dưới 500k:**
> ```sql
> SELECT * FROM PhuKien
> WHERE LOWER(hangTuongThich) LIKE '%macbook%'
> AND gia < 500000
> ```
> Dùng `LOWER()` để tìm không phân biệt hoa thường.

---

**Thầy:** Nếu người dùng bấm "Thêm" mà không nhập gì, em xử lý thế nào?

> **Trả lời:** Dạ em kiểm tra `isEmpty()` trước khi thực hiện:
> ```java
> if (etMa.getText().toString().trim().isEmpty()) {
>     Toast.makeText(this, "Vui lòng nhập mã!", Toast.LENGTH_SHORT).show();
>     return; // dừng lại, không thêm
> }
> ```
> Dùng `.trim()` để loại bỏ khoảng trắng thừa trước khi kiểm tra.

---

**Thầy:** Nếu nhập giá không phải số, ứng dụng có bị crash không?

> **Trả lời:** Dạ nếu không xử lý thì `Double.parseDouble()` sẽ throw `NumberFormatException` và crash. Em xử lý bằng cách **set `inputType="numberDecimal"`** trong XML để bàn phím chỉ cho nhập số, và thêm kiểm tra trước khi parse để đảm bảo an toàn.

---

**Thầy:** Nếu mã phụ kiện đã tồn tại mà thêm lại thì sao?

> **Trả lời:** Dạ vì `maPK` là **PRIMARY KEY**, SQLite sẽ báo lỗi `UNIQUE constraint failed`. Phương thức `db.insert()` trả về `-1` khi thất bại. Em kiểm tra kết quả trả về:
> ```java
> long result = dao.insert(pk);
> if (result == -1)
>     Toast.makeText(this, "Mã đã tồn tại!", Toast.LENGTH_SHORT).show();
> ```

---

**Thầy:** Nếu xóa một Loại phụ kiện đang có phụ kiện con, điều gì xảy ra?

> **Trả lời:** Dạ do em có khai báo **FOREIGN KEY** nên SQLite sẽ báo lỗi ràng buộc. Để xử lý đúng, em cần kiểm tra trước khi xóa — nếu loại đó còn phụ kiện thì hiển thị thông báo cho người dùng thay vì cho phép xóa, tránh dữ liệu mồ côi.

---

**Thầy:** `try-catch` trong DAO dùng để làm gì?

> **Trả lời:** Dạ dùng để **bắt ngoại lệ** (Exception) có thể xảy ra khi thao tác với DB — vd: DB bị khóa, lỗi ràng buộc dữ liệu, disk đầy... Nếu không có `try-catch`, exception sẽ lan ra ngoài và crash app. Bắt exception cho phép xử lý lỗi **có kiểm soát** — hiển thị thông báo thay vì crash.

---

**Thầy:** Làm sao em biết câu SQL của mình đúng không khi test?

> **Trả lời:** Dạ em dùng **`Log.d()`** để in câu SQL và kết quả ra Logcat của Android Studio trong quá trình debug. Ngoài ra em cũng dùng **DB Browser for SQLite** — phần mềm xem file `.db` trực tiếp — để kiểm tra dữ liệu trong bảng có đúng không sau mỗi thao tác.

---

**Thầy:** `String.trim()` dùng để làm gì? Tại sao cần dùng?

> **Trả lời:** Dạ `.trim()` **loại bỏ khoảng trắng** ở đầu và cuối chuỗi. Nếu không trim, người dùng nhập `" PK001 "` (có dấu cách) sẽ lưu thành `" PK001 "` khác với `"PK001"` → khi tìm kiếm sẽ không khớp, gây lỗi nghiệp vụ. `.trim()` là thói quen tốt khi xử lý input từ người dùng.

---

## 🔵 PHẦN 5: AndroidManifest & Cấu hình

**Thầy:** `AndroidManifest.xml` có những thông tin gì quan trọng?

> **Trả lời:** Dạ gồm:
> - **`package`**: tên package duy nhất của app (com.example.phukilaptop)
> - **`<activity>`**: khai báo tất cả Activity — nếu thiếu sẽ crash khi mở
> - **`<intent-filter>`**: Activity nào là màn hình khởi động (LAUNCHER)
> - **`<uses-permission>`**: khai báo quyền (Internet, Camera, Storage...)
> - **`android:label`**: tên hiển thị của app

---

**Thầy:** Nếu quên khai báo Activity trong Manifest thì sao?

> **Trả lời:** Dạ app sẽ **crash ngay lập tức** với lỗi `ActivityNotFoundException` khi cố mở Activity đó. Android yêu cầu **tất cả** Activity phải được đăng ký trong Manifest mới hoạt động được.

---

**Thầy:** `minSdk 21` có nghĩa là gì?

> **Trả lời:** Dạ nghĩa là app chỉ cài được trên máy **Android 5.0 (Lollipop) trở lên**. Máy Android thấp hơn phiên bản 5.0 sẽ không cài được. Chọn minSdk 21 giúp hỗ trợ khoảng **99%** thiết bị Android hiện đang dùng.

---

**Thầy:** `compileSdk` và `targetSdk` khác nhau gì?

> **Trả lời:**
> - **`compileSdk 34`**: phiên bản Android SDK dùng để **biên dịch** code — dùng API mới nhất khi viết code
> - **`targetSdk 34`**: phiên bản Android mà app được **tối ưu hóa và test** cho — ảnh hưởng đến hành vi runtime của app
>
> Thường đặt cả hai bằng nhau để dùng behavior mới nhất.

---

## 🔵 PHẦN 6: Câu hỏi mở rộng / Nâng cao

**Thầy:** Nếu muốn thêm chức năng **tìm kiếm theo tên** phụ kiện, em làm thế nào?

> **Trả lời:** Dạ em sẽ thêm câu SQL trong DAO:
> ```java
> public List<PhuKien> searchByName(String keyword) {
>     Cursor c = db.rawQuery(
>         "SELECT * FROM PhuKien WHERE LOWER(tenPK) LIKE ?",
>         new String[]{"%" + keyword.toLowerCase() + "%"});
>     // ...
> }
> ```
> Rồi thêm `SearchView` hoặc `EditText` + Button "Tìm" trên giao diện, gọi hàm này khi người dùng nhập keyword.

---

**Thầy:** Nếu muốn thêm **chức năng sắp xếp** phụ kiện theo giá, em làm thế nào?

> **Trả lời:** Dạ thêm tham số `ORDER BY` vào câu SQL:
> ```java
> // Tăng dần
> "SELECT * FROM PhuKien ORDER BY gia ASC"
> // Giảm dần
> "SELECT * FROM PhuKien ORDER BY gia DESC"
> ```
> Hoặc dùng `Collections.sort()` trên List Java sau khi đã load dữ liệu về.

---

**Thầy:** Nếu lọc theo nhiều điều kiện cùng lúc (loại VÀ giá < X), em viết SQL thế nào?

> **Trả lời:** Dạ dùng `AND` ghép điều kiện:
> ```sql
> SELECT * FROM PhuKien
> WHERE maLoai = ?
> AND gia < ?
> ORDER BY gia ASC
> ```
> Trong Java truyền tham số: `new String[]{maLoai, String.valueOf(giaMax)}`

---

**Thầy:** App của em có thể bị mất dữ liệu không? Khi nào?

> **Trả lời:** Dạ có thể mất khi:
> 1. **Gỡ cài đặt app** — file DB bị xóa theo
> 2. **Xóa dữ liệu app** trong Cài đặt → Quản lý ứng dụng
> 3. **Factory reset** điện thoại
>
> Để tránh mất dữ liệu, có thể thêm tính năng **backup/export** ra file CSV hoặc đồng bộ lên server. Trong phạm vi BTL thì em chưa làm tính năng này.

---

**Thầy:** Em có biết `SharedPreferences` là gì không?

> **Trả lời:** Dạ `SharedPreferences` là cách lưu **dữ liệu nhỏ dạng key-value** (như cài đặt, token đăng nhập...) vào bộ nhớ máy. Khác với SQLite dùng cho dữ liệu có cấu trúc phức tạp và số lượng lớn, `SharedPreferences` chỉ phù hợp lưu các giá trị đơn giản như `boolean`, `String`, `int` — ví dụ: lưu trạng thái "đã đăng nhập" hay chưa.

---

**Thầy:** DAO là viết tắt của gì? Giải thích vai trò?

> **Trả lời:** Dạ DAO là **Data Access Object** — Đối tượng truy cập dữ liệu. Vai trò là làm **"người trung gian"** giữa giao diện (Activity) và database (SQLite). Activity chỉ gọi DAO, DAO tự xử lý SQL, trả kết quả về cho Activity. Activity không cần biết SQL là gì — giúp code **tách biệt, dễ bảo trì và tái sử dụng**.

---

**Thầy:** Interface trong Java là gì? Em dùng Interface ở đâu trong project?

> **Trả lời:** Dạ Interface là **"hợp đồng"** — định nghĩa các phương thức mà class implement phải cài đặt. Em dùng trong Adapter:
> ```java
> public interface OnItemClick {
>     void onClick(PhuKien item);
> }
> ```
> Activity truyền implementation của Interface này vào Adapter, khi user click item thì Adapter gọi lại Activity — gọi là **callback pattern**, giúp Adapter không phụ thuộc trực tiếp vào Activity.

---

**Thầy:** Lambda expression `v -> ...` trong code Android là gì?

> **Trả lời:** Dạ Lambda là cú pháp **rút gọn** của Anonymous Class trong Java 8+. Thay vì viết:
> ```java
> button.setOnClickListener(new View.OnClickListener() {
>     @Override
>     public void onClick(View v) {
>         // xử lý
>     }
> });
> ```
> Viết gọn thành:
> ```java
> button.setOnClickListener(v -> {
>     // xử lý
> });
> ```
> Android Studio hỗ trợ Lambda từ minSdk 21 trở lên — đúng với cấu hình BTL của em.

---

**Thầy:** `R.layout`, `R.id`, `R.string` là gì?

> **Trả lời:** Dạ `R` là class được **Android tự động sinh ra** (auto-generated) từ các file trong thư mục `res/`. Khi build:
> - `R.layout.activity_main` → tham chiếu đến file `res/layout/activity_main.xml`
> - `R.id.btnThem` → tham chiếu đến View có `android:id="@+id/btnThem"` trong XML
> - `R.string.app_name` → tham chiếu đến string trong `res/values/strings.xml`

---

## 📊 Bảng tóm tắt toàn bộ câu hỏi

| # | Chủ đề | Từ khóa trả lời |
|---|---|---|
| 1 | Tổng quan | 4 màn hình, 2 thực thể, 2 báo cáo |
| 2 | Kiến trúc | Model – DAO – View (3 lớp) |
| 3 | Quan hệ DB | 1-nhiều, FK, toàn vẹn dữ liệu |
| 4 | DatabaseHelper | SQLiteOpenHelper, onCreate, onUpgrade |
| 5 | Truy vấn | Cursor, moveToNext, close |
| 6 | ContentValues | Tránh SQL Injection, an toàn |
| 7 | Activity | Màn hình, Lifecycle, onCreate |
| 8 | Intent | Chuyển màn hình, putExtra, 2 loại |
| 9 | RecyclerView | ViewHolder, Adapter, 3 phương thức |
| 10 | Spinner | Dropdown, ArrayAdapter |
| 11 | Xử lý lỗi | isEmpty, trim, parseDouble, try-catch |
| 12 | Manifest | Khai báo Activity, LAUNCHER, minSdk |
| 13 | SQL báo cáo | LOWER, LIKE, AND, ORDER BY |
| 14 | Mất dữ liệu | Gỡ app, xóa data, factory reset |
| 15 | DAO | Data Access Object, tách biệt logic |
| 16 | Interface | Callback pattern, OnItemClick |
| 17 | Lambda | Rút gọn Anonymous Class, Java 8+ |
| 18 | R class | Auto-generated, tham chiếu resource |
| 19 | compileSdk vs targetSdk | Biên dịch vs tối ưu runtime |
| 20 | SharedPreferences | Key-value, nhỏ gọn, khác SQLite |

---

> 💡 **Mẹo bảo vệ:** Nếu không chắc câu trả lời, hãy nói **"Dạ theo em hiểu thì..."** và giải thích logic — thầy đánh giá cao sự trung thực và tư duy hơn là học thuộc lòng! 🎓


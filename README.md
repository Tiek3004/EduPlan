# EduPlan – Hệ thống quản lý kế hoạch học tập cá nhân

Bài thực hành môn Công nghệ phần mềm: coding conventions, project structure, Git/GitHub (branch, commit, pull request, code review).

## Chức năng chính
- Quản lý tài khoản (đăng ký, đăng nhập)
- Quản lý môn học
- Quản lý lịch học
- Quản lý công việc và deadline
- Theo dõi tiến độ học tập
- Thống kê công việc đã hoàn thành / chưa hoàn thành

## Công nghệ
| Thành phần | Công nghệ |
|---|---|
| Frontend | HTML, CSS, Bootstrap, JavaScript, Thymeleaf |
| Backend | Java 21, Spring Boot 4.1.3, Maven |
| Database | MySQL 8 |
| IDE | Eclipse |
| Source control | Git, GitHub |

## Cấu trúc thư mục
```
EduPlan/
├── pom.xml     Cấu hình Maven (trỏ tới backend/ và frontend/)
├── backend/    Mã nguồn Spring Boot (src/main/java, resources, test)
├── frontend/   templates (Thymeleaf) và static (CSS, JS, ảnh)
├── database/   eduplan_db.sql, sample_data.sql
├── docs/       architecture.md, coding-conventions.md
├── README.md
└── .gitignore
```
`frontend/` được Maven copy vào classpath khi build/chạy (cấu hình trong `pom.xml` ở thư mục gốc).

## Cách chạy (Windows)
1. Cài JDK 21, MySQL 8, Eclipse (có m2e).
2. Mở MySQL Workbench, chạy lần lượt `database/eduplan_db.sql` rồi `database/sample_data.sql`.
3. Trong `backend/src/main/resources/`, copy `application-local.properties.example` thành `application-local.properties` và điền mật khẩu MySQL.
4. Eclipse: `File → Import → Maven → Existing Maven Projects` → chọn thư mục gốc `EduPlan` (nơi có `pom.xml`).
5. Chuột phải `EduPlanApplication.java` → `Run As → Java Application`.
6. Mở http://localhost:8080

Tài khoản mẫu: `demo@eduplan.vn` / `123456`

## Quy trình Git
Xem `docs/coding-conventions.md`.

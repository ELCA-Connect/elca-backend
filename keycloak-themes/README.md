# ELCA Connect Keycloak theme

Theme đăng nhập dành cho Keycloak 26.x, realm `elca`. Theme chỉ thay giao diện; toàn bộ xác thực, Google Identity Provider, reset password, TOTP và email OTP vẫn do Keycloak cùng extension hiện có xử lý.

## Cấu trúc

```text
keycloak-themes/
├── README.md
├── tests/
│   └── validate_theme.py
└── elca-connect/
    └── login/
        ├── theme.properties
        ├── template.ftl
        ├── login.ftl
        ├── register.ftl
        ├── login-reset-password.ftl
        ├── login-update-password.ftl
        ├── login-verify-email.ftl
        ├── login-otp.ftl
        ├── login-config-totp.ftl
        ├── email-otp.ftl
        ├── error.ftl
        ├── info.ftl
        ├── login-page-expired.ftl
        ├── messages/
        │   ├── messages_vi.properties
        │   └── messages_en.properties
        └── resources/
            ├── css/elca-auth.css
            ├── js/elca-auth.js
            ├── img/favicon.svg
            └── fonts/
                ├── Lexend-Regular.ttf
                ├── Lexend-Medium.ttf
                ├── Lexend-Bold.ttf
                └── OFL.txt
```

## Tích hợp vào repository ELCA Connect

Đặt nguyên folder `keycloak-themes` tại root repository, cùng cấp với `keycloak-extensions` và `infra`.

Trong stage Keycloak cuối của `infra/keycloak/Dockerfile`, thêm dòng này trước lệnh build Keycloak:

```dockerfile
COPY keycloak-themes/elca-connect /opt/keycloak/themes/elca-connect
```

Nếu Dockerfile đang chạy `/opt/keycloak/bin/kc.sh build`, thứ tự phải là:

```dockerfile
COPY --from=extension-build /build/target/keycloak-email-otp-*.jar /opt/keycloak/providers/keycloak-email-otp.jar
COPY keycloak-themes/elca-connect /opt/keycloak/themes/elca-connect
RUN /opt/keycloak/bin/kc.sh build
```

Không đặt `Root Directory` của Railway vào `infra/keycloak`; để trống để Docker build context nhìn thấy cả `keycloak-themes` và `keycloak-extensions`.

## Bật theme trong realm production

1. Đăng nhập Keycloak Admin Console.
2. Chọn realm `elca`.
3. Mở **Realm settings → Themes**.
4. Chọn **Login theme = elca-connect**.
5. Chọn **Default locale = vi** và bật Internationalization nếu muốn cho phép đổi ngôn ngữ.
6. Nhấn **Save**.

Ở local development, nên tắt cache để thấy thay đổi ngay:

```text
KC_SPI_THEME_CACHE_THEMES=false
KC_SPI_THEME_CACHE_TEMPLATES=false
KC_SPI_THEME_STATIC_MAX_AGE=-1
```

Không dùng ba biến này ở production; production nên giữ cache mặc định.

## Kiểm tra tĩnh

Chạy từ root folder `keycloak-themes`:

```bash
python tests/validate_theme.py
```

Sau khi deploy, kiểm thử thật trên Keycloak:

- đăng nhập đúng/sai mật khẩu;
- đăng nhập Google và quay lại deep link của app;
- đăng ký, lỗi trùng email và chính sách mật khẩu;
- quên mật khẩu và đặt mật khẩu mới;
- email verification OTP, gửi lại OTP và OTP sai/hết hạn;
- TOTP MFA của admin;
- giao diện sáng/tối ở 390px và desktop từ 576px;
- thao tác bàn phím: tab, focus, Enter và trình đọc màn hình cơ bản.

## Lưu ý email OTP

`email-otp.ftl` gửi cả `otp` và bản sao `code` để tương thích với hai tên field phổ biến. Extension hiện tại cần đọc ít nhất một trong hai field này. Nút gửi lại mã gửi `resend=true`. Nếu source extension dùng tên tham số khác, sửa đúng ba tên này theo `authenticate()`/`action()` của extension trước khi deploy.

## Font và giấy phép

Lexend 400, 500 và 700 được lưu cục bộ trong theme. `OFL.txt` là giấy phép SIL Open Font License đi kèm font. Không cần mở CSP đến Google Fonts.

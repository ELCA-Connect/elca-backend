from __future__ import annotations

import re
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
LOGIN = ROOT / "elca-connect" / "login"

REQUIRED_FILES = [
    LOGIN / "theme.properties",
    LOGIN / "template.ftl",
    LOGIN / "login.ftl",
    LOGIN / "register.ftl",
    LOGIN / "login-reset-password.ftl",
    LOGIN / "login-update-password.ftl",
    LOGIN / "login-verify-email.ftl",
    LOGIN / "login-otp.ftl",
    LOGIN / "login-config-totp.ftl",
    LOGIN / "email-otp.ftl",
    LOGIN / "error.ftl",
    LOGIN / "info.ftl",
    LOGIN / "login-page-expired.ftl",
    LOGIN / "messages" / "messages_vi.properties",
    LOGIN / "messages" / "messages_en.properties",
    LOGIN / "resources" / "css" / "elca-auth.css",
    LOGIN / "resources" / "js" / "elca-auth.js",
    LOGIN / "resources" / "img" / "favicon.svg",
    LOGIN / "resources" / "fonts" / "Lexend-Regular.ttf",
    LOGIN / "resources" / "fonts" / "Lexend-Medium.ttf",
    LOGIN / "resources" / "fonts" / "Lexend-Bold.ttf",
    LOGIN / "resources" / "fonts" / "OFL.txt",
]


def fail(message: str) -> None:
    print(f"FAIL: {message}")
    raise SystemExit(1)


for path in REQUIRED_FILES:
    if not path.is_file():
        fail(f"missing file: {path.relative_to(ROOT)}")
    if path.stat().st_size == 0:
        fail(f"empty file: {path.relative_to(ROOT)}")

for path in LOGIN.rglob("*"):
    if not path.is_file() or path.suffix in {".ttf", ".woff", ".woff2"}:
        continue
    try:
        text = path.read_text(encoding="utf-8")
    except UnicodeDecodeError as exc:
        fail(f"not UTF-8: {path.relative_to(ROOT)} ({exc})")
    if "�" in text:
        fail(f"contains replacement characters: {path.relative_to(ROOT)}")

theme_properties = (LOGIN / "theme.properties").read_text(encoding="utf-8")
for setting in [
    "parent=keycloak.v2",
    "styles=css/elca-auth.css",
    "scripts=js/elca-auth.js",
    "locales=vi,en",
]:
    if setting not in theme_properties:
        fail(f"theme.properties missing {setting}")

css = (LOGIN / "resources" / "css" / "elca-auth.css").read_text(encoding="utf-8")
for token in [
    "#f4faf9",
    "#0b213f",
    "#00685d",
    "#6fd8c8",
    "@media (prefers-color-scheme: dark)",
    "@media (min-width: 576px)",
    "min-height: 52px",
    'font-family: "Lexend"',
]:
    if token not in css:
        fail(f"CSS missing required design token/rule: {token}")

for form_file in [
    "login.ftl",
    "register.ftl",
    "login-reset-password.ftl",
    "login-update-password.ftl",
    "login-verify-email.ftl",
    "login-otp.ftl",
    "email-otp.ftl",
]:
    source = (LOGIN / form_file).read_text(encoding="utf-8")
    for form_tag in re.findall(r"<form\b[^>]*>", source, flags=re.IGNORECASE | re.DOTALL):
        if 'method="post"' not in form_tag.lower():
            fail(f"non-POST form in {form_file}: {form_tag[:100]}")
        if "${url." not in form_tag:
            fail(f"form does not submit to a Keycloak URL in {form_file}")

for font_name in ["Lexend-Regular.ttf", "Lexend-Medium.ttf", "Lexend-Bold.ttf"]:
    data = (LOGIN / "resources" / "fonts" / font_name).read_bytes()
    if data[:4] not in {b"\x00\x01\x00\x00", b"OTTO"}:
        fail(f"invalid font signature: {font_name}")
    if len(data) < 20_000:
        fail(f"font unexpectedly small: {font_name}")

vi = (LOGIN / "messages" / "messages_vi.properties").read_text(encoding="utf-8")
for expected in ["Đăng nhập", "Đăng ký", "Quên mật khẩu?", "Tiếp tục với Google"]:
    if expected not in vi:
        fail(f"Vietnamese messages missing: {expected}")

print(f"PASS: validated {len(REQUIRED_FILES)} required files in {LOGIN}")

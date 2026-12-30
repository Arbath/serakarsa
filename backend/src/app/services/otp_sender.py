import asyncio
import html
import logging
import smtplib
import ssl
from email.message import EmailMessage

from app.config import Settings
from app.models.enums import EventOtp

logger = logging.getLogger(__name__)


class SmtpOtpSender:
    """Delivers OTP codes via SMTP when configured, falling back to structured logging."""

    def __init__(self, settings: Settings) -> None:
        self._settings = settings

    def _build_message(self, email: str, otp: str, event: EventOtp) -> EmailMessage:
        expire_minutes = max(1, self._settings.otp_expire_seconds // 60)
        app_name = self._settings.app_name

        if event == EventOtp.REGISTRATION_NEW_USER:
            subject = f"[{app_name}] Kode Verifikasi Pendaftaran"
            badge = "VERIFIKASI PENDAFTARAN"
            headline = "Selamat Datang di AgroAgent"
            intro = (
                "Terima kasih telah mendaftar. Masukkan kode OTP berikut untuk mengaktifkan "
                "akun Anda:"
            )
            ignore_note = (
                "Jika Anda tidak merasa melakukan pendaftaran ini, silakan abaikan email ini."
            )
        else:
            subject = f"[{app_name}] Kode Reset Password"
            badge = "RESET PASSWORD"
            headline = "Permintaan Reset Password"
            intro = (
                "Kami menerima permintaan untuk mengatur ulang password akun Anda. "
                "Masukkan kode OTP berikut untuk melanjutkan:"
            )
            ignore_note = (
                "Jika Anda tidak merasa meminta reset password, segera abaikan email ini "
                "dan pastikan akun Anda tetap aman."
            )

        plain_body = (
            f"{headline}\n"
            f"{'=' * len(headline)}\n\n"
            f"{intro}\n\n"
            f"Kode OTP Anda: {otp}\n\n"
            f"Kode ini hanya berlaku selama {expire_minutes} menit.\n"
            f"Demi keamanan, jangan pernah membagikan kode ini kepada siapa pun.\n\n"
            f"{ignore_note}\n\n"
            f"Salam hangat,\n"
            f"Tim {app_name}\n"
        )

        safe_app_name = html.escape(app_name)
        safe_badge = html.escape(badge)
        safe_headline = html.escape(headline)
        safe_intro = html.escape(intro)
        safe_otp = html.escape(otp)
        safe_ignore = html.escape(ignore_note)

        body_style = (
            "margin:0;padding:0;background-color:#f3f6f4;"
            "font-family:'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#1f2937;"
        )
        card_style = (
            "max-width:520px;background-color:#ffffff;border-radius:16px;"
            "overflow:hidden;border:1px solid #e5e7eb;"
            "box-shadow:0 4px 20px rgba(15,23,42,0.06);"
        )
        header_style = (
            "background:linear-gradient(135deg,#15803d,#166534);"
            "padding:28px 32px;text-align:center;"
        )
        badge_style = (
            "display:inline-block;padding:4px 12px;border-radius:999px;"
            "background-color:rgba(255,255,255,0.16);color:#dcfce7;"
            "font-size:11px;font-weight:700;letter-spacing:1.2px;"
        )
        otp_box_style = (
            "background-color:#f0fdf4;border:1.5px dashed #16a34a;"
            "border-radius:12px;padding:22px 16px;"
        )
        otp_label_style = (
            "font-size:11px;font-weight:600;letter-spacing:1px;color:#15803d;"
            "text-transform:uppercase;margin-bottom:8px;"
        )
        otp_code_style = (
            "font-family:'SFMono-Regular',Consolas,'Liberation Mono',Menlo,monospace;"
            "font-size:34px;font-weight:800;letter-spacing:10px;"
            "color:#14532d;padding-left:10px;"
        )
        warning_style = (
            "background-color:#fffbeb;border-left:4px solid #f59e0b;border-radius:6px;"
            "padding:12px 14px;font-size:12.5px;line-height:1.6;color:#92400e;"
        )
        footer_style = (
            "background-color:#f9fafb;border-top:1px solid #e5e7eb;"
            "padding:18px 32px;text-align:center;font-size:12px;"
            "color:#9ca3af;line-height:1.5;"
        )

        html_body = f"""\
<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>{html.escape(subject)}</title>
</head>
<body style="{body_style}">
  <table role="presentation" width="100%" cellspacing="0" cellpadding="0"
         style="background-color:#f3f6f4;padding:32px 16px;">
    <tr>
      <td align="center">
        <table role="presentation" width="100%" cellspacing="0" cellpadding="0"
               style="{card_style}">
          <tr>
            <td style="{header_style}">
              <div style="{badge_style}">
                {safe_badge}
              </div>
              <h1 style="margin:12px 0 0;font-size:22px;font-weight:700;color:#ffffff;">
                {safe_app_name}
              </h1>
            </td>
          </tr>
          <tr>
            <td style="padding:32px;">
              <h2 style="margin:0 0 12px;font-size:19px;font-weight:700;color:#111827;">
                {safe_headline}
              </h2>
              <p style="margin:0 0 24px;font-size:14px;line-height:1.65;color:#4b5563;">
                {safe_intro}
              </p>
              <table role="presentation" width="100%" cellspacing="0" cellpadding="0">
                <tr>
                  <td align="center" style="{otp_box_style}">
                    <div style="{otp_label_style}">
                      Kode Verifikasi (OTP)
                    </div>
                    <div style="{otp_code_style}">
                      {safe_otp}
                    </div>
                    <div style="margin-top:10px;font-size:12px;color:#166534;">
                      Berlaku selama <strong>{expire_minutes} menit</strong>
                    </div>
                  </td>
                </tr>
              </table>
              <table role="presentation" width="100%" cellspacing="0" cellpadding="0"
                     style="margin-top:24px;">
                <tr>
                  <td style="{warning_style}">
                    <strong>Peringatan Keamanan:</strong> Jangan pernah membagikan kode OTP
                    ini kepada siapa pun, termasuk pihak yang mengaku dari tim {safe_app_name}.
                  </td>
                </tr>
              </table>
              <p style="margin:22px 0 0;font-size:13px;line-height:1.6;color:#6b7280;">
                {safe_ignore}
              </p>
            </td>
          </tr>
          <tr>
            <td style="{footer_style}">
              Email ini dikirim secara otomatis oleh <strong>{safe_app_name}</strong>.<br>
              Mohon tidak membalas email ini.
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>
"""

        msg = EmailMessage()
        msg["Subject"] = subject
        msg["From"] = f"{app_name} <{self._settings.smtp_from_email}>"
        msg["To"] = email
        msg.set_content(plain_body)
        msg.add_alternative(html_body, subtype="html")
        return msg

    def _send_sync(self, email: str, otp: str, event: EventOtp) -> None:
        msg = self._build_message(email, otp, event)
        tls_context = ssl.create_default_context()

        if self._settings.smtp_port == 465:
            with smtplib.SMTP_SSL(
                self._settings.smtp_host,
                self._settings.smtp_port,
                timeout=10,
                context=tls_context,
            ) as smtp:
                if self._settings.smtp_username:
                    smtp.login(self._settings.smtp_username, self._settings.smtp_password)
                smtp.send_message(msg)
            return

        with smtplib.SMTP(self._settings.smtp_host, self._settings.smtp_port, timeout=10) as smtp:
            if self._settings.smtp_use_tls:
                smtp.starttls(context=tls_context)
            if self._settings.smtp_username:
                smtp.login(self._settings.smtp_username, self._settings.smtp_password)
            smtp.send_message(msg)

    async def send_otp(self, email: str, otp: str, event: EventOtp) -> None:
        if not self._settings.smtp_host:
            logger.info(
                "SMTP_HOST not configured; OTP generated for %s (%s): %s",
                email,
                event.value,
                otp,
            )
            return
        await asyncio.to_thread(self._send_sync, email, otp, event)

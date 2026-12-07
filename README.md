# MPN Mail for Android

MPN Mail is the Android email client for [Mini Panel](https://mpanel.biz/). It is based on [Thunderbird for Android](https://github.com/thunderbird/thunderbird-android), which builds on K-9 Mail.

[Download the latest signed APK](https://github.com/marixdev/mpn-mail-android/releases/latest/download/mpn-mail-android.apk) · [Release notes](https://github.com/marixdev/mpn-mail-android/releases)

## Connect to Mini Panel

1. In MPN Mail, open **Add account** and choose **Connect to Mini Panel**.
2. Enter the HTTPS hostname of your Mini Panel mail server, or enter the VPS IP if the certificate covers that IP.
3. Select a Webmail domain, enter your mailbox name, then enter its password when prompted.

The app uses IMAP over TLS on port 993 and SMTP submission with STARTTLS on port 587. The Mini Panel connection screen is available in 14 languages. See the [connection details](MPN-MAIL.md) for discovery and certificate requirements.

## Verify an APK

The production package is `biz.mpanel.mail`. Each release includes a `SHA256SUMS` file alongside its APK. Use the Android SDK's `apksigner` to check the signing certificate.

```sh
sha256sum -c SHA256SUMS
apksigner verify --print-certs mpn-mail-android.apk
```

The expected signing certificate SHA-256 fingerprint is:

```text
0C:7D:9B:1A:31:C3:53:5D:90:CB:1C:B7:B3:36:06:4E:33:2B:E2:7D:A0:8F:0A:C5:C8:CF:80:E4:7D:26:43:D1
```

## Build from source

Use JDK 21 and the Android SDK specified by the Gradle project.

```sh
./gradlew :app-thunderbird:assembleFossDebug -Pminify=false
```

The debug build has a separate package ID. See the [upstream contributor documentation](https://github.com/thunderbird/thunderbird-android/tree/main/docs) for the inherited build system.

## Help and license

Report MPN Mail issues in the [MPN Mail Android issue tracker](https://github.com/marixdev/mpn-mail-android/issues). The source retains the upstream licenses and notices. See [LICENSE](LICENSE) and the notices in individual source files.

# MPN Mail for Android

MPN Mail is a Mini Panel client based on Thunderbird for Android. The original
project and license are described in README.md and LICENSE.

## Connect an account

Open MPN Mail and enter your mail server’s HTTPS hostname or VPS IP. If
the server has multiple Webmail domains, select one. Enter the mailbox name
and password, then tap **Sign in**. An input such as `sales` for
`example.com` becomes `sales@example.com`.

The app fetches `/.well-known/mpn-mail/v1.json` directly from the chosen
HTTPS server. It uses the platform trust store and refuses redirects during
discovery. A bare IP requires a certificate valid for that IP. For IPv6 use
brackets, and include the port if the HTTPS endpoint is not on 443.
Discovery carries no mailbox credentials.

The app uses IMAP on port 993 over TLS and authenticated SMTP submission on
port 587 with STARTTLS. Thunderbird handles the password, server validation,
message synchronization and sending.

## Build for QA

Use JDK 21 and the Android compile SDK selected by the Gradle project.

```sh
./gradlew :app-thunderbird:assembleFossDebug -Pminify=false
```

Debug builds use a separate application ID and are intended for QA.
The production package ID is `biz.mpanel.mail`. When publishing a signed
release, attach its production APK as `mpn-mail-android.apk`. The Mini Panel
download points directly to that asset in the latest GitHub Release.

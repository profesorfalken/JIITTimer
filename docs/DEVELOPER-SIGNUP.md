# Create a Google Play developer account

This is the account-level setup that happens before an app can be uploaded. It is separate from building the APK/AAB and separate from the in-app Google account (the app has none).

Official starting points:

- [Play Console sign-up](https://play.google.com/console/signup)
- [Get started with Play Console](https://support.google.com/googleplay/android-developer/answer/6112435)
- [Required information for a developer account](https://support.google.com/googleplay/android-developer/answer/13628312)
- [Testing requirements for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Developer Program Policies](https://play.google.com/about/developer-content-policy/)

## 1. What you need

- A Google account that you will keep long term. Use an account with recovery options and 2-Step Verification.
- A one-time **US$25 registration fee** (charged in local currency where applicable). This is a developer registration fee, not a subscription.
- Your legal name, address and a contact phone number.
- A government-issued ID for identity verification. Google may also ask for proof of address.
- A public developer name and a support email. These are shown on your Play Store developer page, so do not use a disposable address.
- If registering as an organization: a **D-U-N-S number** and the legal organization details. Registering as an organization takes longer than a personal account.
- A payment profile only if you plan to sell the app or use paid features. A free app does not need a merchant payment profile.

## 2. Choose personal or organization

| | Personal | Organization |
|---|---|---|
| Best for | An individual developer | A company, studio or legal entity |
| Extra requirement | None beyond identity verification | D-U-N-S number and organization verification |
| New-account testing rule | Closed test with 12 testers for 14 continuous days before production, for accounts created after November 13, 2023 | The personal-account testing rule does not apply |
| Developer name | Your public developer name | The organization's legal or trading name |

Choose carefully: changing the account type later is not a normal self-service action. If the app will belong to a company, register the organization account from the start.

## 3. Registration steps

1. Sign in at [play.google.com/console/signup](https://play.google.com/console/signup).
2. Accept the Developer Program Policies and the US export declarations.
3. Select **Personal** or **Organization**.
4. Enter the developer name, contact name, contact email, phone number and address.
5. Pay the one-time registration fee.
6. Verify your identity when Google asks for it. Upload clear, unedited documents and make sure the name and address match the account.
7. Enable 2-Step Verification on the Google account.
8. Wait for account verification. Google may ask for more information; respond from the same account.
9. After approval, open Play Console and choose **Create app**.

## 4. The 12-tester / 14-day rule

For **new personal developer accounts** created after November 13, 2023, Google requires a closed test before you can apply for production access:

- At least **12 testers** must be opted in.
- They must stay opted in **continuously for 14 days**.
- The test must use a closed testing track.
- After the 14 days, apply for production access from Play Console.
- Testers should be real people who can install and use the app. Do not use fake or duplicate accounts.

Organization accounts are not subject to this specific personal-account rule, but the app still has to pass normal policy and review checks.

## 5. What to prepare for the app itself

Have these ready before the first upload:

- Signed AAB: `app/build/outputs/bundle/release/app-release.aab`.
- App icon 512×512, feature graphic 1024×500 and phone screenshots.
- A public privacy policy URL. For this project, GitHub Pages can serve `docs/privacy-policy.html`.
- Store listing text: see `store/listing-en-US.md` and the localized files in the same folder.
- App content answers: no ads, no account, no restricted access, no health data, no data collection.
- A support email and, optionally, a website.
- A short description of the foreground-service use for the Play review declaration: the app uses a foreground service to keep the workout timer and notification controls running while the screen is off.

## 6. After the account is approved

1. Create the app and set the default language and app name.
2. Complete **App content** in Play Console.
3. Upload the AAB to an internal or closed testing track first.
4. Enroll in Play App Signing on the first upload.
5. Test the release build through Play, not only the debug APK.
6. Promote to production when the testing requirement and content declarations are complete.

The full project-specific checklist is in [PUBLISHING.md](PUBLISHING.md).

# Exodus Community Connect (Android)

A Kotlin and Jetpack Compose app that keeps community members informed about live and upcoming events.

- **Happening Now**: a featured live card with a photo, LIVE and Active Now badges, Add to Calendar & Set Reminder, and Get Directions & Details.
- **Upcoming Events**: events in date order, each with a category pill and an Add to Calendar & Set Reminder button.
- **Notification Preferences bar**: New Events, Event Reminders and Instant Alerts toggles.
- **Staff screen**: staff sign in, then add, edit, delete and mark events live. Everyone's app updates straight away.

## 1. Try it right now (demo mode)

1. Install Android Studio (Ladybug or newer).
2. Choose File > Open and select this folder. Let Gradle sync finish.
3. Run on a phone or emulator.

With no Firebase file present, the app runs with sample events held in memory. The staff screen opens without a password so you can try the flow. Push notifications are off in this mode. Local reminders and the calendar still work.

## Get an installable APK

**In Android Studio:** Build > Build Bundle(s) / APK(s) > Build APK(s). When it finishes, choose "locate". The file is `app/build/outputs/apk/debug/app-debug.apk`.

**Without Android Studio (GitHub):**
1. Create a new GitHub repository and upload everything in this folder, including the hidden `.github` folder.
2. Open the repository's **Actions** tab, choose **Build APK**, then **Run workflow**.
3. When it turns green (about 5 minutes), open the run and download **ExodusCommunityConnect-apk** under Artifacts. Unzip it to get `app-debug.apk`.

**Installing on a phone:** send the APK to the phone (email, Drive or USB), open it, and allow "Install unknown apps" for that app when Android asks. Works on Android 7.0 and newer.

This is a debug-signed APK, fine for your own community and testing. To list it on Google Play you would build a signed release bundle instead.

## 2. Add your logo

The header uses your Exodus Disability Services wordmark (`res/drawable/exodus_wordmark.png`). The home-screen app icon is a simple placeholder mark (`res/drawable/ic_launcher.xml`). The wordmark is too wide for an icon, so supply a square icon when you have one.

## 3. Go live with real data and push notifications

1. Create a project at https://console.firebase.google.com and add an Android app with package name `org.exodus.connect`.
2. Download `google-services.json` and put it in the `app/` folder. The build detects it and switches Firebase on.
3. In the console, turn on **Firestore Database** and **Authentication > Email/Password**.
4. Create a staff account under Authentication > Users. Copy its **User UID**.
5. In Firestore, create a collection `admins` with a document whose ID is that UID. Any field will do. This marks that user as staff.
6. Deploy the rules and notification functions (needs the Firebase CLI, Blaze plan for functions):
   ```
   cd backend
   firebase deploy --only firestore:rules,functions
   ```
7. Open the app > Staff sign-in > add your first event. Phones subscribed to New Events get a push.

### How notifications work

| Toggle | What it controls |
|---|---|
| New Events | Phone joins the `new_events` topic. The function sends a push when staff add an upcoming event. |
| Instant Alerts | Phone joins the `live_alerts` topic. The function sends a push when an event is marked live. |
| Event Reminders | The phone schedules its own alarm when someone taps Add to Calendar & Set Reminder (15 minutes, 1 hour or 1 day before). The toggle is checked when the alarm fires. |

Turning a toggle off stops that kind of notification on that phone.

## Known limits

- Reminders use the phone's alarm clock and do not survive a restart of the phone. The calendar entry itself does, because it is saved in the calendar app.
- The calendar button opens the calendar app with the event filled in. The person taps Save there.
- Event photos come from a web link entered by staff. Photo upload would need Firebase Storage, which is a natural next step.
- The code has not been compiled in this environment. Expect to fix a small import or version issue on first sync.

## What is in this folder

- `app/` the Android app (Kotlin and Jetpack Compose), with your logo (`res/drawable/exodus_wordmark.png`), app icon (`res/mipmap-*`) and sample event photo
- `backend/` Firebase rules and the notification function
- `.github/workflows/build-apk.yml` one-click APK build on GitHub
- `design-assets/` your logo, the event photo and the icon source, for reuse

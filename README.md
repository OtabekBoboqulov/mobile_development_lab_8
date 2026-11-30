# Mobile application development - permissions
## Part A
### Question 1
1. Can you provide functionality without declaring permissions? - No. If app needs photo capture feature directly on app as written on question it needs a permission.
2. Declare permissions in your app's manifest file - So adding it to manifest was a right choice.
3. Is the permission a runtime permission? - Yes, camera needs to be accessed on a runtime.
4. Request user to grant permission at runtime
If in app only photo from camera was needed and there was no need for accessing camera hardware it would be possible to handle it without permissions. It would be better, because there would be less code and better security as there was no permissions.
### Question 2
1. Install-time permissions - granted on installation of the app, no need to ask user. It includes two types - normal and signature.
2. Runtime permissions - granted on app runs. User needs to allow on dialog window.
3. Special permissions - needs to be granted on the settings by user. This type is powerful
The category decides how much code is needed. Install-time needs only one line in manifest. Runtime needs manifest line, check, rationale and request code. Special needs manifest line, intent to settings screen and re-check when user comes back. So writing same code for every permission is wrong.
### Question 3
Normal permission is install-time permission, so system grants it automatically when app is installed. User can't turn it off later, so there is no dialog and `checkSelfPermission` before every request is useless code. But line in the manifest is still needed. If it is forgotten app throws `SecurityException` (for network: "Permission denied (missing INTERNET permission?)"). Examples from lecture - `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`.
### Question 4
Signature permission is granted only to apps signed with the same certificate as the app which declared the permission. In manifest it is declared with `android:protectionLevel="signature"`.
1. Wallet - signed with same key as Bank, so permission is granted and it can bind to `AccountsService`.
2. Stranger app - different certificate, so permission is denied.
No dialog is shown to user in both cases, system decides it by itself.
### Question 5
Install-time permissions are not asked in dialog. They are shown to user in app store as a notice on the app details page, before installation. System grants them automatically when app is installed. Two kinds belong here - normal and signature permissions.
### Question 6
Runtime permissions were introduced in Android 6.0 (API 23). On API 22 and lower runtime permissions don't exist, so `CAMERA` is granted at install time like normal permission, no dialog. On Android 14 (API 34) user must allow it in dialog. In lecture model `granted(kind, sdk)` this is the line `Kind.RUNTIME -> if (sdk >= 23) "ask the user at runtime" else "at install time"`, so same permission gives different result depending on sdk.
### Question 7
1. Not asked yet - `shouldShowRationale = false`. Code just shows request button and launches request.
2. Denied once - `shouldShowRationale = true`. Code explains why camera is needed and asks again.
3. Denied twice - `shouldShowRationale = false` again and on Android 11+ system dialog is not shown anymore, `launch()` returns denied immediately.
After two denials user should be sent to app settings screen (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`), where permission can be enabled manually.
### Question 8
1. `isGranted` - permission is granted, screen shows "Camera permission granted!" and camera can be used.
2. `shouldShowRationale` - user denied once, screen shows "Camera access is needed to take photos." and "Grant Permission" button.
3. else - not asked yet or denied for good, screen shows "Camera permission not granted." and "Request Permission" button.
`rememberPermissionState` uses `remember` inside, so the state object is not recreated on every recomposition and keeps tracking permission status. `ExperimentalPermissionsApi` means Accompanist API is experimental, it can change later, so we need to agree with it with `@OptIn`.
### Question 9
Without library it is done with AndroidX only. `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())` gives launcher, `launcher.launch(Manifest.permission.CAMERA)` shows system dialog and result comes as `Boolean` to callback. Current state is read with `ContextCompat.checkSelfPermission(context, permission) == PERMISSION_GRANTED`. Whether to show rationale is told by `ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)`.
Comparing with Accompanist - Accompanist is shorter and gives ready state (`isGranted`, `shouldShowRationale`) which updates itself, but it is extra experimental dependency. Activity Result API has no extra dependency and is stable, but state, rationale and re-check must be written by hand. In this lab I used Activity Result API.
### Question 10
`RequestMultiplePermissions` returns `Map<String, Boolean>` - key is permission name, value is granted or not. It is read like `result[ACCESS_FINE_LOCATION] == true` and `result[ACCESS_COARSE_LOCATION] == true`. On Android 12+ user can give only approximate location, so fine can be false while coarse is true. User sees single interface because both permissions are in same LOCATION group. If user denies both, app must still work - for example ask city manually, and not ask again and again (after second denial only settings).
### Question 11
Special permissions have no dialog. `launch()` does nothing for them. User must enable them by himself in system settings, so app opens settings screen with intent and checks again after return.

| Permission | What it allows | Check call |
|---|---|---|
| SYSTEM_ALERT_WINDOW | drawing over other apps (chat bubbles) | `Settings.canDrawOverlays(context)` |
| WRITE_SETTINGS | changing system settings (brightness, ringtone) | `Settings.System.canWrite(context)` |
| MANAGE_EXTERNAL_STORAGE | full file access to device | `Environment.isExternalStorageManager()` |
| REQUEST_INSTALL_PACKAGES | installing apps from outside Play Store | `packageManager.canRequestPackageInstalls()` |
| ACCESS_BACKGROUND_LOCATION | location access even when app is closed | `checkSelfPermission(...)` |
### Question 12
Pattern - check permission, if not granted open settings screen for your package, check again when user comes back. Settings is another app, it doesn't return any result to our code, user just presses back. So `remember { Settings.canDrawOverlays(context) }` is read only once and becomes old. Place to find out is `ON_RESUME`:
```kotlin
@Composable
fun OverlayScreen() {
    val context = LocalContext.current
    var canDraw by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canDraw = Settings.canDrawOverlays(context)
    }
    Switch(
        checked = canDraw,
        onCheckedChange = { openOverlaySettings(context) }
    )
}
```
### Question 13
1. Step 1 - foreground location `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` with dialog.
2. Step 2 - `ACCESS_BACKGROUND_LOCATION`, only after step 1 is granted. Background location is added on top of foreground one, system doesn't give it without foreground. If both are in one launch call, background request is ignored/denied. On Android 11+ user picks "Allow all the time" in settings.
Second request is wrapped in `SDK_INT >= Build.VERSION_CODES.Q` because `ACCESS_BACKGROUND_LOCATION` appeared in Android 10 (API 29). Below it foreground location already works in background, so there is nothing to request.
### Question 14
Permission group is set of logically related permissions. When app asks several permissions from same group together, system shows them in one interface, so there are less dialogs. Five permissions in three groups gives three dialogs. Examples from lecture - LOCATION (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`), CONTACTS (`READ_CONTACTS`, `WRITE_CONTACTS`), SMS (`SEND_SMS`, `RECEIVE_SMS`). Code should not rely on groups, because permissions can change groups between Android versions without notice. Each permission must be checked and requested by its own name.
### Question 15
If runtime permission is not declared in manifest, request is denied automatically - no dialog appears, result is false. For install-time permissions declaration is enough, system grants them at install. For runtime and special permissions declaration is needed too, and then on API 23+ app must request them by itself. `android:maxSdkVersion` limits permission to old versions, when new ones don't need it. `WRITE_EXTERNAL_STORAGE` with `maxSdkVersion="28"` is needed only until Android 9, on newer versions scoped storage works without it.
### Question 16
1. `required="true"` - store hides app on devices which don't have camera (Android TV).
2. `required="false"` - app is installed everywhere, but code must check hardware at runtime with `packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)` and hide camera button if there is no camera.
Results of `visibleOn`:
1. `required=true on phone: true` - phone has camera, app is visible.
2. `required=true on tv: false` - TV has no camera, store hides app.
3. `required=false on tv: true` - optional feature, app is visible on TV.
4. `tv has camera at runtime: false` - app is installed but camera doesn't exist, so app must check it and not crash.
### Question 17
One-time permission came in Android 11 (API 30). When user chooses "Only this time" permission is valid only while app is in use. When app leaves foreground (short time later) it is revoked and next time dialog appears again. So `remember { context.hasCamera() }` shows old "granted" which is not true anymore. Permission must be read again every time screen comes back:
```kotlin
@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var hasCamera by remember { mutableStateOf(context.hasCamera()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasCamera = context.hasCamera()
    }
    if (hasCamera) CameraPreview() else RequestCameraButton()
}
```
### Question 18
1. Auto-reset - if app targets Android 11+ and is not used for few months, system resets its sensitive runtime permissions. App must check permission again before every use and never trust old "granted". User can turn auto-reset off for app in settings, app can open that screen with `Intent(Intent.ACTION_AUTO_REVOKE_PERMISSIONS, Uri.fromParts("package", packageName, null))` and check it with `packageManager.isAutoRevokeWhitelisted`.
2. On Android 13 (API 33) `revokeSelfPermissionOnKill(READ_CONTACTS)` removes permission which app doesn't need anymore (`revokeSelfPermissionsOnKill(list)` for several). It is asynchronous and app process is killed. It is good for user because app doesn't keep access it doesn't use, so user understands better why app asks other permissions and trusts the app more.
### Question 19
1. API 23 (Android 6.0) - runtime permissions, user decides dangerous permissions in dialog while app runs.
2. API 30 (Android 11) - one-time permissions ("Only this time") and auto-reset of permissions of unused apps.
3. API 33 (Android 13) - app can remove its own unneeded permissions with `revokeSelfPermissionOnKill()`.
In Android 13 `POST_NOTIFICATIONS` became runtime permission, so app must declare it and ask it with same dialog code as camera. Below API 33 this permission doesn't exist and notifications are allowed by default, so asking it is useless - there is nothing to request. So request is wrapped in `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`.

## Part B
Project is in this repository (`PermissionsLab`, package `com.example.composearchlab`). Every task is a separate commit. Screenshots are in [screenshots/](screenshots/).

Tested on: emulator Medium Phone, **Android API 37** (only system image installed).

### Task 1 - Kotlin model: denial states
Code is in [task1-kotlin-model/PermissionModel.kt](task1-kotlin-model/PermissionModel.kt), it runs in Kotlin Playground. Output:
```
start   : granted=false rationale=false dialogShows=true
step 1  : dialog shown, DENY -> granted=false rationale=true dialogShows=true
step 2  : dialog shown, DENY -> granted=false rationale=false dialogShows=false
step 3  : no dialog, denied immediately -> granted=false rationale=false dialogShows=false
step 4  : no dialog, denied immediately -> granted=false rationale=false dialogShows=false
```
It is same as slide 13 - `rationale` is true only after one denial, after two denials dialog isn't shown even if user would allow.
### Task 2 - Normal permissions
`INTERNET` and `ACCESS_NETWORK_STATE` in manifest, home screen shows "Online"/"Offline" with `ConnectivityManager` network callback. No runtime code. Airplane mode changes label to "Offline" (`23_home_airplane_offline.png`). Without `INTERNET` line "Test network call" gives `SecurityException: Permission denied (missing INTERNET permission?)` (`24_no_internet_security_exception.png`), after restoring it gives HTTP 204 (`22_home_online_call_ok.png`).
### Task 3 - Camera: three states
Activity Result API (`RequestPermission`), no extra library. States: not granted -> Deny -> rationale -> Deny -> "Open Settings" -> granted in settings -> back -> "Camera permission granted!" (screenshots `02`-`08`). Denials count is saved in SharedPreferences, state is re-checked in `ON_RESUME`. minSdk is 24, but request code is still guarded by `SDK_INT >= M`.
### Task 4 - Overlay
Switch opens `ACTION_MANAGE_OVERLAY_PERMISSION`, `Settings.canDrawOverlays` is re-read in `ON_RESUME`. Enabled in settings -> Switch turned on by itself, disabled -> turned off (`09`-`13`). On API 37 this intent opens list of all apps, not app page directly (since Android 11 package uri is ignored), so user has to choose PermissionsLab in the list.
### Task 5 - One-time location
`RequestMultiplePermissions` with fine and coarse, result map is shown as "precise"/"approximate"/"none", state is re-checked on every `ON_RESUME`.

Observation: I chose "Only this time" and screen showed "precise" (`16_location_precise_one_time.png`). `dumpsys package` showed both location permissions with `ONE_TIME` flag. Then I sent app to background with Home. Permission stayed granted for about 1 minute, between 60 and 75 seconds after leaving it was revoked and system also killed app process. When I came back the screen was restored on location page and showed "Location access: none" with request button again (`17_location_after_background.png`). So caching "granted" would be wrong - without `ON_RESUME` check UI would show permission which app doesn't have anymore.
### Task 6 - Notifications (bonus)
On API 37 "Request and send" showed system dialog, after Allow test notification appeared in notification shade (`18`-`21`). On versions below API 33 code doesn't call request (`SDK_INT >= TIRAMISU` check) and uses `areNotificationsEnabled()`, so notification is sent directly without dialog. I could not compare on API 32 and API 34 emulators - only API 37 system image is installed. On API 34 behavior should be same as API 37 (dialog), on API 32 there should be no dialog.

# Run NexMeet on Windows, Chrome, and Edge

## 1) From project folder

```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\nexmeet_flutter
```

## 2) Quick launch scripts

```powershell
.\run_windows.bat
.\run_chrome.bat
.\run_edge.bat
```

Each script passes admin email config:

- `ADMIN_EMAILS=admin@nexmeet.com`
- Chrome script also passes: `API_BASE_URL=http://localhost:5000`

Update admin emails inside each `.bat` file if needed.

## 3) Manual commands (optional)

```powershell
flutter run -d windows --dart-define=ADMIN_EMAILS=admin@nexmeet.com
flutter run -d chrome --dart-define=ADMIN_EMAILS=admin@nexmeet.com --dart-define=API_BASE_URL=http://localhost:5000
flutter run -d edge --dart-define=ADMIN_EMAILS=admin@nexmeet.com
```

## Notes

- Keep backend running in a separate terminal:

```powershell
cd C:\Users\13jas\StudioProjects\NexMeet3\app
npm start
```

- If you use multiple admin emails:

```powershell
flutter run -d chrome --dart-define=ADMIN_EMAILS=admin1@nexmeet.com,admin2@nexmeet.com
```


# Code Master – Setup Guide

Follow these steps to run **Code Master** on your machine.

---

## 1. Create a Supabase Project
1. Go to [supabase.com](https://supabase.com/) and sign in (or create a free account).
2. Click **New Project**, choose your organization, give it a name (e.g., `codemaster`), set a database password, and wait for the project to finish provisioning.
3. In the left sidebar, go to **Project Settings → API** (or **Data API** / **API Keys**):
   - Copy your **Project URL** (looks like `https://your-project-id.supabase.co`).
   - Copy your **anon / public** key.
   - **Important:** Never use or share the `service_role` key in the Android app.

## 2. Run the Database Script
1. In Supabase, open **SQL Editor** from the left sidebar.
2. Open the file `supabase/001_profiles.sql` from this repository, copy its full contents, paste it into the SQL Editor, and click **Run**.
3. Verify under **Table Editor** that `public.profiles` exists with Row Level Security (RLS) enabled.

## 3. Add Your Keys to `local.properties`
`local.properties` is listed in `.gitignore` so your keys are never committed to Git.

1. Open `local.properties` in the project root (Android Studio creates it automatically with `sdk.dir=...`).
2. Add these two lines at the bottom (no extra spaces, replace with your own values):
   ```properties
   SUPABASE_URL=https://your-project-id.supabase.co
   SUPABASE_ANON_KEY=your-anon-public-key-here
   ```
3. Save the file.

## 4. Sync & Run in Android Studio
1. Open the project in Android Studio.
2. Click **File → Sync Project with Gradle Files** (or the elephant Sync icon) so `BuildConfig.SUPABASE_URL` and `BuildConfig.SUPABASE_ANON_KEY` are generated.
3. Start an Android Emulator (API 26 or higher) or connect a physical Android device with USB debugging.
4. Click **Run ▶** to launch the app.

## 5. Optional: Email Confirmation Setting in Supabase
- Under **Authentication → Providers → Email** in Supabase:
  - If **Confirm email** is **OFF**, signing up logs the user in right away and opens the Home screen.
  - If **Confirm email** is **ON**, signing up creates the user and profile row, and the app displays `"Check your email to confirm your account"`.

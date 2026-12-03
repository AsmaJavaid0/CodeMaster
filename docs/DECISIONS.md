# Code Master – Technical Decisions

This document explains the key technical choices made for the Sign Up feature, what alternatives were considered, and why each choice was selected.

---

## 1. UI Toolkit: Jetpack Compose (Material 3) vs XML Views
- **Detected in project:** Jetpack Compose (Material 3) in `app/build.gradle.kts` (`compose = true`, `compose-bom`), `MainActivity.kt` (`setContent`), and `ui/theme/`.
- **Options considered:**
  1. Jetpack Compose (Material 3) — matches the existing project.
  2. XML layouts with ViewBinding — would require adding ViewBinding and mixing two UI systems.
- **Decision:** Use **Jetpack Compose (Material 3)** only. Do not mix Compose and XML views.

## 2. Package Name: Keep `com.example.codemaster`
- **Options considered:**
  1. Keep `com.example.codemaster` (existing `namespace` and `applicationId`).
  2. Rename everything to `com.codemaster.game`.
- **Decision:** Keep **`com.example.codemaster`** as instructed, to preserve the existing project configuration without unnecessary churn.

## 3. Minimum SDK: Update `minSdk` from 24 to 26
- **Options considered:**
  1. Keep `minSdk = 24` and enable core library desugaring for `supabase-kt`.
  2. Set `minSdk = 26` (Android 8.0).
- **Decision:** Set **`minSdk = 26`**, which matches the app's planned stack and satisfies `supabase-kt` 3.x requirements natively without extra desugaring setup.

## 4. Architecture: Simple MVVM + Repository Layer
- **Options considered:**
  1. Put Supabase calls directly inside `SignUpActivity` or `SignUpViewModel`.
  2. Use MVVM (`SignUpActivity` + `SignUpScreen`, `SignUpViewModel`, `SignUpUiState`) backed by `AuthRepository` and `SupabaseClientProvider`, plus pure `Validators`.
- **Decision:** Use **MVVM + Repository**.
  - `SignUpViewModel` keeps UI state across screen rotations.
  - `AuthRepository` isolates Supabase API calls and error mapping, allowing unit tests to swap in a fake repository.
  - `Validators` holds pure Kotlin functions with zero Android dependencies, making them fast and easy to unit test.

## 5. Profile Creation: Database Trigger vs Client-Side Insert
- **Options considered:**
  1. Insert a row into `public.profiles` from the Android app right after `signUp`.
  2. Use a PostgreSQL `AFTER INSERT` trigger on `auth.users` (`SECURITY DEFINER`, `SET search_path = ''`) that reads `display_name` from `raw_user_meta_data`.
- **Decision:** Use the **database trigger**.
  - When email confirmation is enabled in Supabase, `signUp` creates the user in `auth.users` but returns **no active session**. Without a session, Row Level Security (RLS) would block a client-side `INSERT` into `public.profiles`.
  - The trigger runs automatically on the server when the user row is created, guaranteeing the `profiles` row always exists.

## 6. Secrets & Keys: `local.properties` + `BuildConfig` (Anon Key Only)
- **Options considered:**
  1. Hardcode `SUPABASE_URL` and `SUPABASE_ANON_KEY` in Kotlin files.
  2. Store `SUPABASE_URL` and `SUPABASE_ANON_KEY` in `local.properties` (git-ignored) and expose them via `BuildConfig`.
- **Decision:** Use **`local.properties` + `BuildConfig` with the `anon` key only**.
  - Keeps secrets out of Git history.
  - Never use the `service_role` key in an Android app because it bypasses RLS and can be extracted from a compiled APK.

## 7. Supabase Client Library: `supabase-kt` (`3.9.0` BOM)
- **Options considered:**
  1. Write raw REST HTTP calls with Ktor/Retrofit.
  2. Use the official `supabase-kt` BOM (`3.9.0`) with `auth-kt`, `postgrest-kt`, `ktor-client-android`, and `kotlinx-serialization-json`.
- **Decision:** Use **`supabase-kt` BOM `3.9.0`** managed through `gradle/libs.versions.toml` for official auth/session handling, type safety, and clean Kotlin coroutines support.

## 8. Navigation & Temporary Launcher
- **Decision:**
  - Set `SignUpActivity` as the temporary `LAUNCHER` (`exported="true"`) and `MainActivity` as `exported="false"` (placeholder Home screen).
  - On successful sign up **with an active session**, navigate to `MainActivity` via an explicit `Intent` with `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK` so pressing Back does not return to Sign Up.
  - On successful sign up **without a session** (email confirmation ON), display `"Check your email to confirm your account"` and stay on `SignUpActivity`.

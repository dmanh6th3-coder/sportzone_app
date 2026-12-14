# Codebase Context — SportZone

*Last Updated: 2026-10-22*
*_codegraph: enabled_*

---

## TECH

- **Language:** Kotlin 2.1.10 (Java compatibility 11)
- **Framework / UI:** XML ViewBinding, Material Design 3, Jetpack Navigation, MPAndroidChart (v3.1.0), Google Maps SDK (v19.0.0), Google Places SDK (v4.1.0), FusedLocationProviderClient (v21.3.0)
- **Architecture:** Clean Architecture + MVVM + Feature-First
- **Runtime:** Android (JVM 11, compileSdk 35, minSdk 24, targetSdk 35)
- **Build Tool:** Gradle 8.7.3 with KSP 2.1.10-1.0.29
- **DI:** Hilt 2.55
- **Database / Cache:** Room 2.6.1, DataStore 1.1.1, Cloud Firestore (Firebase BOM 33.9.0)
- **Authentication:** Firebase Auth & Firestore Roles (`admin` / `user`)
- **Storage / Networking:** Cloudinary API, Retrofit 2.11.0, OkHttp 4.12.0, Glide 4.16.0, Coil 2.6.0, UCrop 2.2.8
- **Payment:** ZaloPay SDK & COD
- **Test Command:** `./gradlew test` (or `./gradlew testDebugUnitTest`)
- **Build Command:** `./gradlew assembleDebug`

---

## ARCH & PACKAGES

- **Pattern:** Clean Architecture (data, domain, presentation) + MVVM + Feature-First modular organization
- **Source Root:** `app/src/main/java/com/devpro/sportzone/`
- **Entry Points:** `SportZoneApplication.kt`, `MainActivity.kt`, `SplashFragment.kt`

| Folder / Package | Role / Description |
|------------------|--------------------|
| `app/` | `MainActivity.kt` host activity and navigation graphs |
| `core/common/` | `Resource.kt` state wrapper (`Success`, `Error`, `Loading`) |
| `core/data/repository/` | Core repository implementations (`OrderRepositoryImpl`, `ProductRepositoryImpl`) |
| `core/database/` | Room database (`AppDatabase`), DAO (`CartDao`), and entities (`CartItemEntity`) |
| `core/datastore/` | DataStore preferences (`TokenManager`) |
| `core/domain/` | Domain layer models (`ChatMessage`, `ChatRoom`), repository interfaces, and core use cases (`AddProductUseCase`, `PlaceOrderUseCase`, `GetProductsUseCase`, `CancelOrderUseCase`...) |
| `core/network/` | Retrofit REST client (`CloudinaryApi`, `RetrofitInstance`, `CloudinaryResponse`) |
| `core/payment/zalopay/` | ZaloPay SDK integration, HMAC helpers, order creation |
| `core/repository/` | Media repository (`CloudinaryRepository`) |
| `core/ui/adapter/` | Common UI adapters (`AddressPredictionAdapter` with pass-through filter) |
| `core/ui/dialog/` | Reusable dialogs (`ConfirmDialog`, `SuccessDialog`, `AccountSettingsDialog`, `EditAddressDialog` with Google Maps & Places) |
| `core/utils/` | Formatting and helper utilities (`AddressAutocompleteHelper`, `PriceUtils.kt`) |
| `di/` | Hilt dependency injection modules (`AuthModule`, `DatabaseModule`, `RepositoryModule`) |
| `feature/splash/` | Branded splash screen and auth redirection |
| `feature/authentication/` | Login, Register, Firebase Auth, and User Role retrieval (`AuthRepository`, `LoginUseCase`, `RegisterUseCase`, `GetUserRoleUseCase`) |
| `feature/customer/` | Customer-facing features: Home, Product, Cart, Checkout, Order, Messages, Notification, Profile |
| `feature/admin/` | Admin dashboard: Banner, Product CRUD, Order management, User role management, Revenue analytics (MPAndroidChart) |

---

## QUALITY & CONVENTIONS

- **Naming:** `PascalCase` for Classes/Fragments/ViewModels/Adapters, `camelCase` for functions and variables, `snake_case` for layout XML files.
- **Error Handling:** Sealed `Resource<T>` class for state management across Domain/Data/Presentation layers (`Loading`, `Success`, `Error`).
- **Async Pattern:** Kotlin Coroutines & Flow (`viewModelScope`, `lifecycleScope`, `suspend` functions).
- **Comment Style:** Inline comments for complex business logic (e.g. ZaloPay HMAC hash generation, Cloudinary uploads, Geocoder fallback).
- **Test Setup:** JUnit 4 + Espresso (`app/src/test`, `app/src/androidTest`).

---

## CORE LOGIC RULES

1. **Role-Based Navigation:**
   - Login checks Firestore `users/{uid}` role field via `GetUserRoleUseCase`.
   - Admin user -> `AdminDashboardFragment`.
   - Customer user -> `HomeFragment`.

2. **Product & Media Storage:**
   - Image assets uploaded via `CloudinaryRepository`.
   - Image cropper (UCrop) enforces 1:1 ratio for product images and circular avatars.

3. **User Profile & Address Synchronization:**
   - Profile fragment displays user's personal info (Email, Phone, Date of Birth, Address) with "Chỉnh sửa >" option (`AccountSettingsDialog`).
   - Profile and Checkout observe real-time Firestore `users/{uid}.address` snapshot updates.

4. **Map-Based Address & Places Autocomplete:**
   - `EditAddressDialog` integrates interactive Google Maps (`MapView`).
   - `AddressAutocompleteHelper` debounces keystrokes (threshold=2), searches Google Places with Vietnam constraint (`VN`), and falls back to Android `Geocoder` if Places API fails.
   - Reverse Geocoding translates map clicks into readable street addresses.

5. **Order & Checkout:**
   - Payment choices: ZaloPay (SDK callback) or Cash on Delivery (COD).
   - Address validation prevents order placement if address is blank/missing ("Vui lòng nhập địa chỉ").
   - Placing order decrements/updates inventory and increments `soldCount`.
   - Admin can view revenue stats rendered with MPAndroidChart and reject orders with `RejectOrderDialog`.

6. **In-App Messaging & Notifications:**
   - Direct customer-support messaging using Firestore chat rooms (`ChatDetailFragment`, `MessagesFragment`).
   - Push/In-app notifications for order updates.

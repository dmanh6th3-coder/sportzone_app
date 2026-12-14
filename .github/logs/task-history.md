# Task History

## 2026-10-21 — Fix Firestore Product mapping
- Added `createdAt` to the Firestore-mapped `Product` model to match stored documents.
- Validation: `:app:testDebugUnitTest` passed.
- Logcat had no fatal app exception; Google Play services emitted separate `DEVELOPER_ERROR` warnings.

## 2026-10-22 — Synchronize profile and checkout addresses
- Updated personal profile and checkout to listen to the signed-in user's Firestore document while their screens are active.
- Changes to the shared `users/{uid}.address` field now appear in both screens; existing order address snapshots are unchanged.
- Validation: `:app:testDebugUnitTest` passed; `git diff --check` passed.

## 2026-10-22 — Add map address selection to personal information
- Reused the checkout address-map dialog from the personal information address field.
- Selecting an address fills the profile form; saving the form persists the address to the shared Firestore profile.
- Validation: `:app:testDebugUnitTest` passed; `git diff --check` passed.

## 2026-10-22 — Suggest places while entering addresses
- Added debounced Google Places autocomplete suggestions to the shared address map dialog used by profile and checkout.
- Selecting a suggestion fills the address and centers the map on that place.
- Validation: `:app:testDebugUnitTest` passed; `git diff --check` passed.
- The configured Google Maps API key must also have Places API enabled for suggestions to load.

## 2026-10-22 — Resolve Android lint warnings
- task-20261022-lint-warnings: Localized the supplied dialog and checkout UI strings, improved account date-field accessibility, replaced deprecated checkout permission callbacks with Activity Result API, and addressed the listed Kotlin warnings while preserving Hilt bindings.
- Validation: `:app:lintDebug` and `:app:testDebugUnitTest` passed.

## 2026-10-22 — Address autocomplete in account settings and map dialog
- task-20261022-4: Display address suggestions when typing in delivery address and account settings → DONE 2026-10-22 | type: feat | files: app/src/main/res/layout/dialog_account_settings.xml, app/src/main/java/com/devpro/sportzone/core/ui/dialog/AccountSettingsDialog.kt, app/src/main/java/com/devpro/sportzone/core/ui/dialog/EditAddressDialog.kt, app/src/main/java/com/devpro/sportzone/core/ui/adapter/AddressPredictionAdapter.kt, app/src/main/java/com/devpro/sportzone/core/utils/AddressAutocompleteHelper.kt, app/src/test/java/com/devpro/sportzone/AddressSuggestionItemTest.kt | review: 1 | note: "Extracted AddressAutocompleteHelper with pass-through AddressPredictionAdapter, debounced query (threshold=2), Google Places prediction with Vietnam constraint, and seamless Geocoder fallback."

## 2026-10-22 — Address autocomplete in account settings and map dialog
- task-20261022-4: Display address suggestions when typing in delivery address and account settings → DONE 2026-10-22 | type: feat | files: app/src/main/res/layout/dialog_account_settings.xml, app/src/main/java/com/devpro/sportzone/core/ui/dialog/AccountSettingsDialog.kt, app/src/main/java/com/devpro/sportzone/core/ui/dialog/EditAddressDialog.kt, app/src/main/java/com/devpro/sportzone/core/ui/adapter/AddressPredictionAdapter.kt, app/src/main/java/com/devpro/sportzone/core/utils/AddressAutocompleteHelper.kt, app/src/test/java/com/devpro/sportzone/AddressSuggestionItemTest.kt | review: 1 | note: "Extracted AddressAutocompleteHelper with pass-through AddressPredictionAdapter, debounced query (threshold=2), Google Places prediction with Vietnam constraint, and seamless Geocoder fallback."


## 2026-10-22 — Refactor customer core modules to strict Clean Architecture and MVVM
- task-20261022-5: Refactor customer core modules to strict Clean Architecture and MVVM → DONE 2026-10-22 | type: refactor | files: core/domain/model/UserProfile.kt, core/domain/repository/UserRepository.kt, core/data/repository/UserRepositoryImpl.kt, core/domain/usecase/user/GetUserProfileUseCase.kt, core/domain/usecase/user/UpdateUserProfileUseCase.kt, core/domain/usecase/user/UpdateUserAddressUseCase.kt, core/domain/usecase/user/UpdateUserAvatarUseCase.kt, core/domain/repository/BannerRepository.kt, core/data/repository/BannerRepositoryImpl.kt, core/domain/usecase/banner/GetBannerUseCase.kt, feature/customer/notification/domain/repository/NotificationRepository.kt, feature/customer/notification/data/repository/NotificationRepositoryImpl.kt, feature/customer/notification/domain/usecase/GetNotificationsUseCase.kt, feature/customer/notification/domain/usecase/MarkNotificationReadUseCase.kt, feature/customer/notification/domain/usecase/GetOrderByIdUseCase.kt, di/RepositoryModule.kt, feature/customer/profile/presentation/ProfileViewModel.kt, feature/customer/profile/presentation/ProfileFragment.kt, feature/customer/checkout/presentation/CheckoutViewModel.kt, feature/customer/checkout/presentation/CheckoutFragment.kt, feature/customer/home/presentation/HomeViewModel.kt, feature/customer/notification/presentation/NotificationsViewModel.kt, app/src/test/java/com/devpro/sportzone/UserProfileUseCaseTest.kt | review: 1 | note: "Eliminated all direct FirebaseFirestore and Cloudinary calls from Customer Fragments and ViewModels. Created UserRepository, BannerRepository, and NotificationRepository with strict Domain UseCases and Hilt DI bindings."

## 2026-10-22 — Refactor customer core modules to strict Clean Architecture and MVVM
- task-20261022-5: Refactor customer core modules to strict Clean Architecture and MVVM → DONE 2026-10-22 | type: refactor | files: core/domain/model/UserProfile.kt, core/domain/repository/UserRepository.kt, core/data/repository/UserRepositoryImpl.kt, core/domain/usecase/user/GetUserProfileUseCase.kt, core/domain/usecase/user/UpdateUserProfileUseCase.kt, core/domain/usecase/user/UpdateUserAddressUseCase.kt, core/domain/usecase/user/UpdateUserAvatarUseCase.kt, core/domain/repository/BannerRepository.kt, core/data/repository/BannerRepositoryImpl.kt, core/domain/usecase/banner/GetBannerUseCase.kt, feature/customer/notification/domain/repository/NotificationRepository.kt, feature/customer/notification/data/repository/NotificationRepositoryImpl.kt, feature/customer/notification/domain/usecase/GetNotificationsUseCase.kt, feature/customer/notification/domain/usecase/MarkNotificationReadUseCase.kt, feature/customer/notification/domain/usecase/GetOrderByIdUseCase.kt, di/RepositoryModule.kt, feature/customer/profile/presentation/ProfileViewModel.kt, feature/customer/profile/presentation/ProfileFragment.kt, feature/customer/checkout/presentation/CheckoutViewModel.kt, feature/customer/checkout/presentation/CheckoutFragment.kt, feature/customer/home/presentation/HomeViewModel.kt, feature/customer/notification/presentation/NotificationsViewModel.kt, app/src/test/java/com/devpro/sportzone/UserProfileUseCaseTest.kt | review: 1 | note: "Eliminated all direct FirebaseFirestore and Cloudinary calls from Customer Fragments and ViewModels. Created UserRepository, BannerRepository, and NotificationRepository with strict Domain UseCases and Hilt DI bindings."

# Release notes

## v1.0.0 - Mobile app release
Updates since the prototype (the Task 1 website/wireframes):

**New**
* Native Android app (Kotlin, Jetpack Compose).
* Email/password registration and login with server-side password hashing.
* Google single sign-on.
* Volunteer registration, assistance requests and donation pledges saved to Cloud Firestore.
* News feed on the home screen.
* Settings: edit display name, dark mode, notifications, low-data mode.
* Input validation with friendly inline errors.
* GitHub Actions pipeline: unit tests + debug APK build on every push.

**Innovative features added in this version**
1. **Skill-based volunteer matching** - suggests volunteers for open needs by skill and suburb (admin dashboard).
2. **Low-data mode setting** - supports Aurorah's low-bandwidth users (Task 1 accessibility requirement).
3. **Role-based impact dashboard** - live counts of volunteers, open needs and donations for the founder.

**Security / privacy**
* Firestore rules enforce POPIA-minded access: users write only their own records, only admins read personal data.

**Not yet included**
* Payment gateway, PDF tax receipts, push notifications.

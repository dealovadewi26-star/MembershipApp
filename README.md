# Coffee Membership App

Android app built with Java, Firebase Authentication, and Cloud Firestore.

## Features
**Admin**
- Register and login
- Add membership (type, benefit, discount)

**Customer**
- Register as member or non-member
- Login and view profile
- View coffee list with normal price and member price

## Database (Cloud Firestore)
| Collection | Data |
|---|---|
| users | name, email, role, membership |
| memberships | type, benefit, discount |
| products | name, price |

## Project Structure
- `MainActivity` - login
- `RegisterActivity` - admin and customer registration
- `AdminActivity` - add and list memberships
- `CustomerActivity` - profile and product prices

## How to Run
1. Create a Firebase Android app with package `com.mobappdev.membershipapp`.
2. Put `google-services.json` in the `app/` folder (not included in this repository).
3. Enable Email/Password authentication and create a Firestore database.
4. Sync Gradle and run the app.

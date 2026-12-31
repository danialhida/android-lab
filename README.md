# Android Lab

Two Kotlin apps from a university mobile programming course, later reviewed and fixed.

- **moon-phase**: sign up, log in, enter a date and see the phase of the moon.
- **restaurant-reservation**: log in, see your reservations and book a table.

![The moon app and the reservation app](docs/screens.png)

## Run it

Open either folder in Android Studio, or run `gradlew testDebugUnitTest assembleDebug` inside it. Both need Android 10 or newer.

The reservation app comes with a sample account: ID `skku`, password `1234`.

Facebook login in the moon app is hidden unless you add `facebookAppId` and `facebookClientToken` to `moon-phase/local.properties`.

## What I fixed after submitting

The first commit is the work as handed in, except for the food and moon pictures: they were replaced with new drawings in every version, because the source of the old ones was unknown. Later commits fix these problems:

| App | Problem | Fix |
|---|---|---|
| Moon | The phase was wrong for most dates, because the year was ignored | It counts from a known new moon, and is tested against five eclipses |
| Moon | Sign up continued with empty fields, and new users could not log in until the app restarted | Every field is checked and new accounts work at once |
| Moon | Passwords were saved as plain text, and Facebook accounts had an empty password | Only salted hashes are saved, and Facebook accounts cannot use the password form |
| Moon | Six libraries were included but never used | Removed |
| Reservation | Only the login worked: the list was empty and the button did nothing | Reservations are listed, and booking works and is saved |
| Reservation | The saved reservations could not be read | The data model matches the file |
| Reservation | After 18:00 the suggested time had already passed, so the clock kept coming back | Evening bookings start with tomorrow |
| Both | Passwords were visible while typing | They are hidden |
| Both | Fields and buttons were uneven, and the moon was a small off-centre picture | New screens with one style per app, and today's moon shows at the start |

## Limits

- The moon phase uses the average cycle, so it can be about half a day off.
- Facebook login has not been tested since the changes.
- The reservation app is a demo: its sample passwords are in the app, and it does not check whether a table is free.

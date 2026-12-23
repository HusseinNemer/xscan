# XScan

A desktop app for a radiology center. Patients book scans, technicians upload the images, and radiologists write the reports.

![XScan home screen](assets/home.png)

> My summer training project at the Islamic University of Lebanon. All data in this repository is made up or empty.

## What it does

- Patients sign up, book a scan and see their images and reports
- Technicians see the schedule and upload images for each scan
- Radiologists open the images, then write and update reports
- Covers four scan types: X-ray, CT, ultrasound and echo
- Each role has its own menu and screens
- Blocks a patient from booking the same scan twice at the same time
- Locks the patient login for 3 minutes after too many wrong passwords

| Booking a scan | Scans and prices |
|:--|:--|
| ![Booking form with a warning about a repeated booking](assets/booking.png) | ![List of scans with duration and price](assets/prices.png) |

## How it works

```mermaid
flowchart LR
    P[Patient] -->|books a scan| S[(Database)]
    T[Technician] -->|uploads images| S
    S -->|images to read| R[Radiologist]
    R -->|writes the report| S
    S -->|images and report| P
```

The app is written in Java with Swing. It talks to a MariaDB database through JDBC, using prepared statements.

## How to run

You need Java 17, Maven, MySQL or MariaDB, and VLC (it plays the home page videos).

1. Create the database:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
2. Set your own values (PowerShell):
   ```powershell
   $env:XSCAN_DB_USER = "root"
   $env:XSCAN_DB_PASSWORD = "your database password"
   $env:XSCAN_KEY = "a long random text"
   ```
3. Add three short videos to `video/`. The names are in `video/README.txt`.
4. Build the project with `mvn package`, then run `raven.main.Main` from your IDE.
5. Sign up in the app to get a patient account. To get a technician, sign up again and change the role:
   ```sql
   UPDATE users SET role = 'technician' WHERE username = 'your_technician';
   INSERT INTO technicians (user_id, full_name, shift)
   SELECT id, 'Test Technician', 'morning' FROM users WHERE username = 'your_technician';
   ```
   For a radiologist, use the role `radiologist` and the table `radiologists`, which has no `shift`.

I rebuilt `database/schema.sql` from the code and my report, because the original database was not saved.

## Tech

Java 17 · Swing · FlatLaf · MigLayout · JDBC · MariaDB · Maven

The home screen starts from [login-video-background](https://github.com/DJ-Raven/login-video-background) and the menus from [swing-blur-background](https://github.com/DJ-Raven/swing-blur-background), both by Raven (MIT license, see `THIRD-PARTY-LICENSE.txt`).

## What I would do better today

- **Passwords:** hash them with bcrypt. Encrypting them is weaker, because anyone with the key can read them.
- **Bookings:** check the time slot for all patients, not only for the same one.
- **Structure:** the four scan types have very similar screens, so one shared screen could replace them.

---

Built by [Hussein Al Nemer](https://github.com/HusseinNemer) · [heliocastle.com](https://heliocastle.com)

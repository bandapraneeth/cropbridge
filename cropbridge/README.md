# CropBridge - Smart Harvest Selling Assistant

**Two kinds of account:** *sellers* (farmers) compare markets, pick a buyer and send a sale request; *buyers* (traders, mills) set their own rates at a market and accept or reject requests.

Helps farmers choose the best nearby market by comparing **net profit** (sale value minus transport,
market fee and loading) instead of price alone. Built with Java 17, Spring Boot 3.2, Spring MVC,
Spring Data JPA / Hibernate, Spring Security, Thymeleaf, Bootstrap 5 and MySQL 8. No React/Angular/Vue/Node.

## Run it
1. Install JDK 17+, Maven 3.9+ and MySQL 8.
2. Set your MySQL login (defaults: user `root`, password `root`; the `cropbridge` database is created automatically):
   ```
   export DB_USERNAME=root
   export DB_PASSWORD=your_password
   ```
   (Windows: `set DB_USERNAME=root` and `set DB_PASSWORD=your_password`.) Or edit `src/main/resources/application.properties`.
3. Start (no Maven install needed, the wrapper downloads it):
   - Windows: `mvnw.cmd spring-boot:run`
   - Mac/Linux: `./mvnw spring-boot:run`
   Then open http://localhost:8080

Demo accounts (created on first start, along with 14 Telangana markets, 10 crops, 14 days of **sample** prices and 16 sample buyers):

| Role   | Email                    | Password   |
|--------|--------------------------|------------|
| Admin  | admin@cropbridge.com     | Admin@123  |
| Seller | seller@cropbridge.com    | Seller@123 |
| Buyer  | buyer@cropbridge.com     | Buyer@123  |

Other sample buyers: `buyer2@cropbridge.com` ... `buyer16@cropbridge.com` (all `Buyer@123`).

### Trying it with a friend (seller on one device, buyer on another)
Both devices must be on the same Wi-Fi. On the PC running the app, run `ipconfig` and note the IPv4 address (e.g. 192.168.1.20).
Your friend opens `http://192.168.1.20:8080` (use your port), registers as a **Buyer** (or uses buyer@cropbridge.com), picks the market and sets a rate under *My buying rates*.
You log in as a **Seller**, open *Market venues*, choose that market, enter a crop and quantity, and press *Sell to this buyer*. The buyer sees the request under *Requests* and accepts it.
If Windows asks about the firewall the first time, allow access on private networks.

Set `cropbridge.seed-demo-data=false` to disable seeding. Run tests with `mvn test`.

## Architecture (matches the diagram)
- **Presentation**: Thymeleaf templates in `templates/` (farmer portal, admin dashboard), Bootstrap 5 + `static/css/style.css`.
- **Controller layer**: `AuthController`, `SellerController`, `BuyerController`, `AdminController`.
- **Service layer**: `ComparisonService` (price comparison, net profit, recommendation), `ProfitCalculatorService`,
  `SaleService` (quotes, requests, accept / reject / cancel), `BuyerOfferService`, `PriceService`, `UserService`, `ReportService`, `WeatherService` (Open-Meteo, optional), `NotificationService`, etc.
- **Repository layer**: Spring Data JPA repositories. **Entity layer**: User (roles SELLER / BUYER / ADMIN), Market, Crop, CropPrice, BuyerOffer, Sale, Feedback, Notification.
- **Security**: Spring Security form login, BCrypt, roles `SELLER` / `BUYER` / `ADMIN`, CSRF on all forms.
- **Offline support**: `static/sw.js` service worker caches visited pages and assets; recent searches live in localStorage.
- **Languages**: English and Telugu (`messages.properties`, `messages_te.properties`), switch with `?lang=te`.

## How net profit is calculated
`net = price x quintals - transport - market fee - loading`
- Transport = trips x max(minimum charge, distance x 2 x vehicle rate per km); trips = ceil(quintals / vehicle capacity).
- Distance = straight-line distance x 1.3 road factor (see `LocationService`; swap in Google Maps Distance Matrix for real roads).
- Recommended market = highest net profit, with demand (HIGH +2%, LOW -2%) used only to break near-ties.
- Rates, loading charge and road factor are in `application.properties` / `VehicleType`.

## Notes
- Seed prices are illustrative, not live mandi data. Admins update prices from **Admin > Prices**.
- The diagram mentions JWT; this build uses session-based Spring Security, which suits server-rendered Thymeleaf pages.
- Bootstrap, Chart.js and Google Fonts load from CDNs, so the first visit needs internet (the service worker caches them afterwards).

## Upgrading from the first version
Stop the app, then either drop the database (`DROP DATABASE cropbridge;` - cleanest, demo data is recreated) or just start the new version:
`SchemaMigration` converts old FARMER accounts to SELLER and widens the role column. The old `selling_records` table is no longer used.

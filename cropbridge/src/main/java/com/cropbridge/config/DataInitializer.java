package com.cropbridge.config;

import com.cropbridge.entity.*;
import com.cropbridge.repository.BuyerOfferRepository;
import com.cropbridge.repository.CropPriceRepository;
import com.cropbridge.repository.CropRepository;
import com.cropbridge.repository.MarketRepository;
import com.cropbridge.repository.UserRepository;
import com.cropbridge.service.NotificationService;
import com.cropbridge.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Random;

/**
 * Seeds an admin, a demo farmer, Telangana markets, crops and 14 days of ILLUSTRATIVE prices so the
 * app is usable straight after start-up. Replace with real mandi data (Agmarknet / APMC) in production.
 */
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final UserService userService;
    private final MarketRepository marketRepository;
    private final CropRepository cropRepository;
    private final CropPriceRepository priceRepository;
    private final NotificationService notificationService;
    private final BuyerOfferRepository offerRepository;

    @Value("${cropbridge.seed-demo-data:true}")
    private boolean seedDemoData;

    public DataInitializer(UserRepository userRepository, UserService userService,
                           MarketRepository marketRepository, CropRepository cropRepository,
                           CropPriceRepository priceRepository, NotificationService notificationService,
                           BuyerOfferRepository offerRepository) {
        this.offerRepository = offerRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.marketRepository = marketRepository;
        this.cropRepository = cropRepository;
        this.priceRepository = priceRepository;
        this.notificationService = notificationService;
    }

    @Override
    public void run(String... args) {
        if (!seedDemoData) {
            return;
        }
        if (userRepository.findByEmail("admin@cropbridge.com").isEmpty()) {
            userService.createWithRole("CropBridge Admin", "admin@cropbridge.com", "Admin@123", Role.ADMIN, "Hyderabad");
        }
        if (userRepository.findByEmail("seller@cropbridge.com").isEmpty()
                && userRepository.findByEmail("farmer@cropbridge.com").isEmpty()) {
            User seller = userService.createWithRole("Ramesh Reddy", "seller@cropbridge.com", "Seller@123",
                    Role.SELLER, "Karimnagar");
            seller.setPhone("9876543210");
            userRepository.save(seller);
        }
        if (marketRepository.count() == 0) {
            List<Market> markets = seedMarkets();
            List<Crop> crops = seedCrops();
            seedPrices(markets, crops);
            notificationService.broadcast("Welcome to CropBridge",
                    "Sellers compare markets by what they keep after costs, then sell to a buyer at the market.", "INFO");
            notificationService.broadcast("Demo data loaded",
                    "Prices and buyers shown are sample values for testing. Admins can update prices from the Admin area.", "ALERT");
        }
        if (userRepository.countByRole(Role.BUYER) == 0) {
            seedBuyers();
        }
        log.info("CropBridge demo logins: admin@cropbridge.com / Admin@123, seller@cropbridge.com / Seller@123, "
                + "buyer@cropbridge.com / Buyer@123");
    }

    /** Two buyers in each of the first eight markets, each with their own price for most crops. */
    private void seedBuyers() {
        List<Market> markets = marketRepository.findAllByOrderByNameAsc();
        List<Crop> crops = cropRepository.findAllByOrderByNameAsc();
        Map<String, BigDecimal> mandi = new HashMap<>();
        for (CropPrice p : priceRepository.findAllLatest()) {
            mandi.put(p.getMarket().getId() + ":" + p.getCrop().getId(), p.getPricePerQuintal());
        }
        String[] businesses = {
                "Sri Lakshmi Traders", "Venkateswara Agro Traders", "Rythu Mitra Commission Agents",
                "Balaji Cotton Mills", "Annapurna Rice Mills", "Sai Krishna Spice Exports",
                "Godavari Agro Foods", "Telangana Oilseeds Co", "Hanuman Grain Merchants",
                "Kakatiya Traders", "Sri Ram Pulses", "Bharat Agro Buyers",
                "Mahalaxmi Mandi Agency", "Nandi Agro Exports", "Vijaya Grain Traders", "Lakshmi Narasimha Traders"};
        String[] owners = {"Suresh Rao", "Anil Kumar", "Prakash Goud", "Srinivas Chary", "Madhavi Devi",
                "Naresh Yadav", "Ravi Teja", "Kiran Patel", "Venu Gopal", "Ramya Sri",
                "Harish Babu", "Lavanya Reddy", "Ganesh Naik", "Sandhya Rani", "Mohan Rao", "Bhaskar Reddy"};

        Random random = new Random(7);
        // Keep market order stable for the demo: Karimnagar first, so buyer@cropbridge.com trades there.
        markets.sort((a, b) -> a.getName().equals("Karimnagar Agricultural Market") ? -1
                : b.getName().equals("Karimnagar Agricultural Market") ? 1 : a.getName().compareTo(b.getName()));

        int n = 0;
        for (int m = 0; m < Math.min(8, markets.size()); m++) {
            for (int k = 0; k < 2; k++) {
                Market market = markets.get(m);
                String email = (n == 0) ? "buyer@cropbridge.com" : "buyer" + (n + 1) + "@cropbridge.com";
                User buyer = userService.createBuyer(owners[n % owners.length], businesses[n % businesses.length],
                        email, "Buyer@123", "98" + (48000000 + n * 1111), market);
                for (Crop crop : crops) {
                    BigDecimal base = mandi.get(market.getId() + ":" + crop.getId());
                    if (base == null || (n != 0 && random.nextInt(100) < 30)) {
                        continue;
                    }
                    double price = Math.round(base.doubleValue() * (0.97 + random.nextDouble() * 0.06) / 10.0) * 10.0;
                    BuyerOffer offer = new BuyerOffer();
                    offer.setBuyer(buyer);
                    offer.setCrop(crop);
                    offer.setPricePerQuintal(BigDecimal.valueOf(price));
                    offer.setMaxQuantityQuintals(n == 0 ? null : (double) (100 + random.nextInt(9) * 50));
                    offerRepository.save(offer);
                }
                n++;
            }
        }
    }

    private List<Market> seedMarkets() {
        Object[][] data = {
                {"Karimnagar Agricultural Market", "Karimnagar", 18.4386, 79.1288, 1.0},
                {"Warangal Enumamula Market", "Warangal", 17.9784, 79.6070, 1.0},
                {"Nizamabad Market Yard", "Nizamabad", 18.6725, 78.0941, 1.0},
                {"Hyderabad Bowenpally Market", "Hyderabad", 17.4710, 78.4730, 1.5},
                {"Khammam Market Yard", "Khammam", 17.2473, 80.1514, 1.0},
                {"Adilabad Market Yard", "Adilabad", 19.6641, 78.5320, 1.0},
                {"Siddipet Market Yard", "Siddipet", 18.1018, 78.8520, 1.0},
                {"Jagtial Market Yard", "Jagtial", 18.7947, 78.9120, 1.0},
                {"Mahabubnagar Market Yard", "Mahabubnagar", 16.7488, 77.9855, 1.0},
                {"Nalgonda Market Yard", "Nalgonda", 17.0575, 79.2684, 1.0},
                {"Sircilla Market Yard", "Rajanna Sircilla", 18.3860, 78.8310, 1.0},
                {"Peddapalli Market Yard", "Peddapalli", 18.6140, 79.3740, 1.0},
                {"Mancherial Market Yard", "Mancherial", 18.8710, 79.4590, 1.0},
                {"Suryapet Market Yard", "Suryapet", 17.1405, 79.6200, 1.0}
        };
        List<Market> markets = new ArrayList<>();
        for (Object[] d : data) {
            Market m = new Market();
            m.setName((String) d[0]);
            m.setDistrict((String) d[1]);
            m.setLatitude((Double) d[2]);
            m.setLongitude((Double) d[3]);
            m.setMarketFeePercent((Double) d[4]);
            m.setAddress("APMC market, " + d[1] + " district");
            markets.add(marketRepository.save(m));
        }
        return markets;
    }

    private List<Crop> seedCrops() {
        String[][] data = {
                {"Paddy (Common)", "వరి", "Cereal"},
                {"Maize", "మొక్కజొన్న", "Cereal"},
                {"Jowar", "జొన్న", "Cereal"},
                {"Cotton", "పత్తి", "Fibre"},
                {"Red Gram (Tur)", "కందులు", "Pulse"},
                {"Bengal Gram", "శనగలు", "Pulse"},
                {"Turmeric", "పసుపు", "Spice"},
                {"Dry Chilli", "ఎండు మిరప", "Spice"},
                {"Soybean", "సోయాబీన్", "Oilseed"},
                {"Groundnut", "వేరుశనగ", "Oilseed"}
        };
        List<Crop> crops = new ArrayList<>();
        for (String[] d : data) {
            Crop c = new Crop();
            c.setName(d[0]);
            c.setTeluguName(d[1]);
            c.setCategory(d[2]);
            crops.add(cropRepository.save(c));
        }
        return crops;
    }

    private void seedPrices(List<Market> markets, List<Crop> crops) {
        double[] basePrice = {2300, 2250, 3400, 7300, 7500, 5800, 13500, 15000, 4600, 6200};
        Random random = new Random(42);
        LocalDate today = LocalDate.now();
        List<CropPrice> batch = new ArrayList<>();

        for (int c = 0; c < crops.size(); c++) {
            for (int m = 0; m < markets.size(); m++) {
                if (m > 0 && random.nextInt(8) == 0) {
                    continue; // not every market trades every crop
                }
                double marketFactor = 0.95 + random.nextDouble() * 0.11;
                double phase = random.nextDouble() * 6.28;
                DemandLevel demand = DemandLevel.values()[random.nextInt(3)];
                for (int daysAgo = 13; daysAgo >= 0; daysAgo--) {
                    double wave = 1 + 0.035 * Math.sin(phase + (13 - daysAgo) * 0.5);
                    double price = Math.round(basePrice[c] * marketFactor * wave / 10.0) * 10.0;
                    CropPrice p = new CropPrice();
                    p.setMarket(markets.get(m));
                    p.setCrop(crops.get(c));
                    p.setPriceDate(today.minusDays(daysAgo));
                    p.setPricePerQuintal(BigDecimal.valueOf(price));
                    p.setDemandLevel(demand);
                    batch.add(p);
                }
            }
        }
        priceRepository.saveAll(batch);
    }
}

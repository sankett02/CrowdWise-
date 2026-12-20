package com.pune.crowdprediction.config;

import com.pune.crowdprediction.model.*;
import com.pune.crowdprediction.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TouristPlaceRepository placeRepository;
    private final HolidayCalendarRepository holidayRepository;
    private final PlannedVisitRepository plannedVisitRepository;
    private final LiveCrowdReportRepository liveReportRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      TouristPlaceRepository placeRepository,
                      HolidayCalendarRepository holidayRepository,
                      PlannedVisitRepository plannedVisitRepository,
                      LiveCrowdReportRepository liveReportRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.holidayRepository = holidayRepository;
        this.plannedVisitRepository = plannedVisitRepository;
        this.liveReportRepository = liveReportRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        seedPlaces();
        seedHolidays();
        seedSamplePlansAndLiveReports();
    }

    private void seedUsers() {
        createUserIfMissing("Aarav Deshmukh", "tourist@pune.travel", "Tourist@123", Role.ROLE_TOURIST);
        createUserIfMissing("Priya Kulkarni", "priya@pune.travel", "Tourist@123", Role.ROLE_TOURIST);
        createUserIfMissing("Rohan Joshi", "rohan@pune.travel", "Tourist@123", Role.ROLE_TOURIST);
        createUserIfMissing("Sahyadri Trek Club", "trekclub@pune.travel", "Tourist@123", Role.ROLE_TOURIST);
        createUserIfMissing("Heritage Admin", "admin@pune.travel", "Admin@123", Role.ROLE_ADMIN);
    }

    private User createUserIfMissing(String fullName, String email, String rawPassword, Role role) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> userRepository.save(
                        new User(fullName, email, passwordEncoder.encode(rawPassword), role)));
    }

    private void seedPlaces() {
        if (placeRepository.count() > 0) {
            return;
        }

        List<TouristPlace> places = List.of(
                buildPlace("Shaniwar Wada", "Historical & Fort", "Heritage / Historical", "Pune City",
                        "Bajirao Road, Shaniwar Peth", 18.5195, 73.8553, 120,
                        "2 km from Pune Stn • PMPML Bus / Auto (~10 mins)",
                        "8:00 AM – 6:30 PM", "₹25 (Indians), ₹300 (Foreigners)", 25.0,
                        "18th-century seat of Peshwa rulers; light & sound show, grand fortification & historic courtyards",
                        "Oct – Feb (Evenings)", "Sundays & Public Holidays",
                        "1.5 - 2 Hours", 1.5, 2.0, "History Buffs, Families, Solo",
                        true, "Winter / Pleasant Season"),

                buildPlace("Aga Khan Palace", "Historical & Monument", "Heritage / Historical", "Pune City",
                        "Kalyani Nagar / Nagar Road", 18.5525, 73.9015, 90,
                        "7 km from Pune Stn • PMPML Bus / Auto / Metro (~20 mins)",
                        "9:00 AM – 5:30 PM", "₹25 (Indians), ₹300 (Foreigners)", 25.0,
                        "Memorial of Mahatma Gandhi & Kasturba Gandhi; Italian arches, sprawling manicured lawns & museum",
                        "Oct – Mar", "Weekends (Sat - Sun)",
                        "1.5 - 2 Hours", 1.5, 2.0, "Couples, Families, History Enthusiasts",
                        true, "Winter / Pleasant Season"),

                buildPlace("Sinhagad Fort", "Fort & Trekking", "Heritage / Historical", "Pune City",
                        "Thoptewadi, Sinhagad Ghat", 18.3663, 73.7559, 140,
                        "32 km from Swargate • PMPML Bus to Donje + Shared Jeep / Cab (~1.5 hrs)",
                        "5:00 AM – 6:00 PM", "₹50 (Vehicle Entry ₹50-100)", 50.0,
                        "Iconic Maratha fortress, Tanaji Malusare history, panoramic views, authentic Kanda Bhaji & Pithla Bhakri",
                        "Monsoon (Jun-Sep) & Winter (Oct-Feb)", "Saturdays & Sundays (Heavy Traffic)",
                        "3 - 4 Hours", 3.0, 4.0, "Trekkers, Foodies, Nature Lovers, Groups",
                        true, "Monsoon / Post-Monsoon"),

                buildPlace("Lal Mahal", "Historical & Monument", "Heritage / Historical", "Pune City",
                        "Near Shaniwar Wada, Budhwar Peth", 18.5186, 73.8567, 50,
                        "2 km from Pune Stn • PMPML Bus / Auto to Budhwar Peth (~10 mins)",
                        "9:00 AM – 1:00 PM, 4:00 PM – 8:00 PM", "₹10", 10.0,
                        "Reconstructed red palace where Chhatrapati Shivaji Maharaj spent his childhood; oil paintings & statues",
                        "Oct – Feb", "Sundays",
                        "45 mins - 1 Hour", 0.75, 1.0, "Families, Students, History Lovers",
                        true, "Winter / Pleasant Season"),

                buildPlace("Vishrambaug Wada", "Historical & Architecture", "Heritage / Historical", "Pune City",
                        "Sadashiv Peth", 18.5137, 73.8535, 50,
                        "3 km from Pune Stn • PMPML Bus / Auto to Sadashiv Peth (~15 mins)",
                        "10:00 AM – 5:00 PM", "₹10 (Museum)", 10.0,
                        "Grand 19th-century mansion of Peshwa Bajirao II featuring majestic teakwood pillars & intricate balconies",
                        "Oct – Feb", "Sundays",
                        "1 Hour", 1.0, 1.0, "Architects, Culture Explorers",
                        true, "Winter / Pleasant Season"),

                buildPlace("Shinde Chhatri", "Historical & Memorial", "Heritage / Historical", "Pune City",
                        "Wanowrie", 18.4914, 73.8968, 60,
                        "6 km from Pune Stn • PMPML Bus / Auto to Wanowrie (~20 mins)",
                        "8:00 AM – 7:00 PM", "₹10 (Indians), ₹50 (Foreigners)", 10.0,
                        "Magnificent Anglo-Rajasthani memorial dedicated to Maratha military commander Mahadji Shinde; intricate carvings",
                        "All Year Round (Oct-Mar best)", "Sundays",
                        "1 Hour", 1.0, 1.0, "Photographers, Architecture Enthusiasts",
                        true, "Winter / Pleasant Season"),

                buildPlace("Torna Fort (Prachandagad)", "Fort & Trekking", "Heritage / Historical", "Pune City",
                        "Velhe", 18.2768, 73.6215, 70,
                        "52 km from Swargate • MSRTC Bus to Velhe (~2 hrs) / Private Bike-Car",
                        "Open 24 Hours (Day recommended)", "Free", 0.0,
                        "First fort captured by Chhatrapati Shivaji Maharaj at age 16; thrilling ridge treks and sweeping Sahyadri vistas",
                        "Monsoon & Winter (Jul-Feb)", "Weekends",
                        "Full Day (4-6 Hours)", 4.0, 6.0, "Adventure Seekers, Serious Trekkers",
                        true, "Monsoon / Post-Monsoon"),

                buildPlace("Rajgad Fort", "Fort & Trekking", "Heritage / Historical", "Pune City",
                        "Gunjavane / Bhor", 18.2464, 73.6822, 80,
                        "58 km from Swargate • MSRTC Bus to Gunjavane (~2.5 hrs) / Bike-Car",
                        "Open 24 Hours", "Free", 0.0,
                        "Capital of Maratha Empire for 26+ years; spectacular Balekilla, Padmavati Machi, and Suvela Machi",
                        "Monsoon (lush) & Winter (Jul-Feb)", "Saturdays & Sundays",
                        "Full Day / Overnight", 8.0, 24.0, "Trekkers, Campers, History Buffs",
                        true, "Monsoon / Post-Monsoon"),

                buildPlace("Purandar Fort", "Fort & Trekking", "Heritage / Historical", "Pune City",
                        "Saswad / Purandar", 18.2806, 73.9737, 65,
                        "48 km from Swargate • MSRTC Bus to Saswad + Auto (~2 hrs)",
                        "9:00 AM – 5:00 PM", "Free (ID required at military checkpost)", 0.0,
                        "Birthplace of Chhatrapati Sambhaji Maharaj; historic dual-level fort with panoramic countryside views",
                        "Monsoon & Winter (Jul-Feb)", "Sundays",
                        "3 - 4 Hours", 3.0, 4.0, "Trekkers, Families, Photographers",
                        true, "Monsoon / Post-Monsoon"),

                buildPlace("Shivneri Fort", "Fort & Heritage", "Heritage / Historical", "Pune City",
                        "Junnar", 19.1982, 73.8586, 95,
                        "94 km from Shivajinagar • MSRTC Bus to Junnar (~3 hrs) / Cab",
                        "6:00 AM – 6:00 PM", "₹25", 25.0,
                        "Sacred birthplace of Chhatrapati Shivaji Maharaj; ancient water cisterns (Ganga-Jamuna) and Shivai Devi temple",
                        "Monsoon & Winter (Jul-Feb)", "Sundays & Shiv Jayanti",
                        "4 - 5 Hours", 4.0, 5.0, "Pilgrims, History Lovers, Trekkers",
                        true, "Monsoon / Post-Monsoon"),

                buildPlace("Tikona Fort (Vitandgad)", "Fort & Trekking", "Heritage / Historical", "Pune City",
                        "Near Kamshet / Pawna", 18.6305, 73.5126, 65,
                        "50 km from Pune • Local Train to Kamshet + Shared Jeep/Auto (~1.5 hrs)",
                        "6:00 AM – 6:00 PM", "Free", 0.0,
                        "Pyramidal hill fort offering top-down views of Pawna Dam reservoir, Trimbakeshwar Mahadev temple & caves",
                        "Monsoon & Winter (Jul-Feb)", "Weekends",
                        "3 - 4 Hours", 3.0, 4.0, "Beginner Trekkers, Photographers",
                        true, "Monsoon / Post-Monsoon"),

                buildPlace("Tung Fort (Kathingad)", "Fort & Trekking", "Heritage / Historical", "Pune City",
                        "Near Pawna Lake", 18.6594, 73.4578, 55,
                        "58 km from Pune • Local Train to Lonavala/Kamshet + Cab/Jeep (~2 hrs)",
                        "6:00 AM – 6:00 PM", "Free", 0.0,
                        "Conical, steep fortress overlooking Pawna backwaters; adventurous climb with 360-degree water views",
                        "Monsoon & Winter (Jul-Feb)", "Weekends",
                        "3 - 4 Hours", 3.0, 4.0, "Thrill Seekers, Photographers",
                        true, "Monsoon / Post-Monsoon")
        );

        placeRepository.saveAll(places);
    }

    private void seedHolidays() {
        if (holidayRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int nextYear = year + 1;

        List<HolidayCalendar> holidays = List.of(
                new HolidayCalendar(null, LocalDate.of(year, 12, 25), "Christmas Day", 0.90),
                new HolidayCalendar(null, LocalDate.of(nextYear, 1, 1), "New Year's Day", 0.90),
                new HolidayCalendar(null, LocalDate.of(nextYear, 1, 26), "Republic Day", 0.90),
                new HolidayCalendar(null, LocalDate.of(nextYear, 2, 19), "Chhatrapati Shivaji Maharaj Jayanti", 0.95),
                new HolidayCalendar(null, LocalDate.of(nextYear, 8, 15), "Independence Day", 0.90),
                new HolidayCalendar(null, LocalDate.of(nextYear, 10, 2), "Gandhi Jayanti", 0.90)
        );
        holidayRepository.saveAll(holidays);
    }

    private void seedSamplePlansAndLiveReports() {
        if (plannedVisitRepository.count() == 0) {
            User priya = userRepository.findByEmailIgnoreCase("priya@pune.travel").orElse(null);
            User rohan = userRepository.findByEmailIgnoreCase("rohan@pune.travel").orElse(null);
            User club = userRepository.findByEmailIgnoreCase("trekclub@pune.travel").orElse(null);

            TouristPlace sinhagad = placeRepository.findByNameIgnoreCase("Sinhagad Fort").orElse(null);
            TouristPlace shaniwar = placeRepository.findByNameIgnoreCase("Shaniwar Wada").orElse(null);
            TouristPlace agaKhan = placeRepository.findByNameIgnoreCase("Aga Khan Palace").orElse(null);
            TouristPlace purandar = placeRepository.findByNameIgnoreCase("Purandar Fort").orElse(null);

            LocalDate tomorrow = LocalDate.now().plusDays(1);
            LocalDate dayAfter = LocalDate.now().plusDays(2);

            if (priya != null && rohan != null && club != null) {
                if (sinhagad != null) {
                    savePlan(club, sinhagad, tomorrow, TimeSlot.MORNING, 65);
                    savePlan(priya, sinhagad, tomorrow, TimeSlot.MORNING, 25);
                    savePlan(rohan, sinhagad, tomorrow, TimeSlot.AFTERNOON, 30);
                    savePlan(club, sinhagad, dayAfter, TimeSlot.MORNING, 55);
                }
                if (shaniwar != null) {
                    savePlan(club, shaniwar, tomorrow, TimeSlot.EVENING, 60);
                    savePlan(priya, shaniwar, tomorrow, TimeSlot.MORNING, 25);
                }
                if (agaKhan != null) {
                    savePlan(rohan, agaKhan, tomorrow, TimeSlot.MORNING, 8);
                }
                if (purandar != null) {
                    savePlan(priya, purandar, tomorrow, TimeSlot.MORNING, 6);
                }
            }
        }

        if (liveReportRepository.count() == 0) {
            User priya = userRepository.findByEmailIgnoreCase("priya@pune.travel").orElse(null);
            User rohan = userRepository.findByEmailIgnoreCase("rohan@pune.travel").orElse(null);
            TouristPlace sinhagad = placeRepository.findByNameIgnoreCase("Sinhagad Fort").orElse(null);
            TouristPlace shaniwar = placeRepository.findByNameIgnoreCase("Shaniwar Wada").orElse(null);
            TouristPlace agaKhan = placeRepository.findByNameIgnoreCase("Aga Khan Palace").orElse(null);

            if (priya != null && rohan != null) {
                if (sinhagad != null) {
                    LiveCrowdReport r1 = new LiveCrowdReport();
                    r1.setUser(priya);
                    r1.setPlace(sinhagad);
                    r1.setCrowdLevel(CrowdLevel.HIGH);
                    r1.setParkingStatus(ParkingStatus.FULL);
                    r1.setWaitTimeMinutes(25);
                    r1.setComment("Ghat road near Pune Darwaza parking is packed; shared jeeps queuing near Donje.");
                    r1.setIsVerifiedOnSite(true);
                    r1.setReportedAt(LocalDateTime.now().minusMinutes(32));
                    liveReportRepository.save(r1);
                }
                if (shaniwar != null) {
                    LiveCrowdReport r2 = new LiveCrowdReport();
                    r2.setUser(rohan);
                    r2.setPlace(shaniwar);
                    r2.setCrowdLevel(CrowdLevel.MODERATE);
                    r2.setParkingStatus(ParkingStatus.FILLING_FAST);
                    r2.setWaitTimeMinutes(10);
                    r2.setComment("Ticket counter moving steadily; evening light & sound queue starting to form.");
                    r2.setIsVerifiedOnSite(true);
                    r2.setReportedAt(LocalDateTime.now().minusMinutes(50));
                    liveReportRepository.save(r2);
                }
                if (agaKhan != null) {
                    LiveCrowdReport r3 = new LiveCrowdReport();
                    r3.setUser(priya);
                    r3.setPlace(agaKhan);
                    r3.setCrowdLevel(CrowdLevel.LOW);
                    r3.setParkingStatus(ParkingStatus.AVAILABLE);
                    r3.setWaitTimeMinutes(2);
                    r3.setComment("Peaceful lawns and shaded walkways with plenty of parking inside the gate.");
                    r3.setIsVerifiedOnSite(false);
                    r3.setReportedAt(LocalDateTime.now().minusMinutes(75));
                    liveReportRepository.save(r3);
                }
            }
        }
    }

    private void savePlan(User user, TouristPlace place, LocalDate date, TimeSlot slot, int groupSize) {
        PlannedVisit plan = new PlannedVisit();
        plan.setUser(user);
        plan.setPlace(place);
        plan.setVisitDate(date);
        plan.setTimeSlot(slot);
        plan.setGroupSize(groupSize);
        plannedVisitRepository.save(plan);
    }

    private TouristPlace buildPlace(String name, String category, String broadCategory, String datasetRegion,
                                    String location, double lat, double lng, int thresholdCapacity,
                                    String transportDistance, String openingTimings, String entryFeeCost,
                                    double minimumFeeInr, String highlights, String bestSeason,
                                    String peakCrowdInfo, String idealDuration, double minHours, double maxHours,
                                    String suitableFor, boolean weekendPeak, String seasonGroup) {
        TouristPlace p = new TouristPlace();
        p.setName(name);
        p.setCategory(category);
        p.setBroadCategory(broadCategory);
        p.setDatasetRegion(datasetRegion);
        p.setLocation(location);
        p.setLatitude(lat);
        p.setLongitude(lng);
        p.setAppThresholdCapacity(thresholdCapacity);
        p.setTransportDistance(transportDistance);
        p.setOpeningTimings(openingTimings);
        p.setEntryFeeCost(entryFeeCost);
        p.setMinimumFeeInr(minimumFeeInr);
        p.setHighlights(highlights);
        p.setBestSeason(bestSeason);
        p.setPeakCrowdInfo(peakCrowdInfo);
        p.setIdealDuration(idealDuration);
        p.setDurationMinHours(minHours);
        p.setDurationMaxHours(maxHours);
        p.setSuitableFor(suitableFor);
        p.setWeekendPeak(weekendPeak);
        p.setSeasonGroup(seasonGroup);
        return p;
    }
}

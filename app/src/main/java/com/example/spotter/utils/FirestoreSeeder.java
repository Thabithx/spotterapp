package com.example.spotter.utils;

import com.example.spotter.models.Place;
import com.example.spotter.models.Review;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class to seed sample data into Firestore for development and testing.
 * Call FirestoreSeeder.seed() once to populate the 'places' and 'reviews' collections.
 * After seeding, comment out or remove the call to avoid duplicate data.
 */
public class FirestoreSeeder {

    public static void seed() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        List<Place> places = createSamplePlaces();

        for (Place place : places) {
            String docId = place.getPlaceId();
            db.collection("places").document(docId)
                    .set(place)
                    .addOnSuccessListener(aVoid -> {
                        // Seed reviews for this place
                        seedReviewsForPlace(db, docId);
                    });
        }
    }

    private static List<Place> createSamplePlaces() {
        List<Place> places = new ArrayList<>();

        // --- BEACHES ---
        places.add(new Place(
                "place_001", "Maldives Paradise Beach",
                "Crystal clear turquoise waters with pristine white sand beaches. The Maldives offers unparalleled luxury overwater bungalows, vibrant coral reefs for snorkeling, and breathtaking sunset views that define tropical paradise.",
                "Beaches", 4.9, 2340,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1514282401047-d79a71a590e8?w=800",
                        "https://images.unsplash.com/photo-1573843981267-be1999ff37cd?w=800",
                        "https://images.unsplash.com/photo-1540202404-a2f29016b523?w=800"
                ),
                "Malé", "Maldives", 4.1750, 73.5093
        ));

        places.add(new Place(
                "place_002", "Bora Bora Lagoon",
                "An enchanting island in French Polynesia surrounded by a turquoise lagoon and barrier reef. Famous for its stunning overwater bungalows, Mount Otemanu views, and world-class diving experiences.",
                "Beaches", 4.8, 1876,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1589197331516-4d84b72ebde3?w=800",
                        "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=800"
                ),
                "Bora Bora", "French Polynesia", -16.5004, -151.7415
        ));

        places.add(new Place(
                "place_003", "Phi Phi Islands",
                "Thailand's jewel of the Andaman Sea, featuring dramatic limestone cliffs rising from emerald waters. Maya Bay gained worldwide fame and offers incredible snorkeling among colorful marine life.",
                "Beaches", 4.7, 3120,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1552465011-b4e21bf6e79a?w=800",
                        "https://images.unsplash.com/photo-1537956965359-7573183d1f57?w=800"
                ),
                "Krabi", "Thailand", 7.7407, 98.7784
        ));

        // --- MOUNTAINS ---
        places.add(new Place(
                "place_004", "Swiss Alps — Zermatt",
                "Home to the iconic Matterhorn, Zermatt is a car-free village surrounded by towering peaks, world-class skiing, and charming Swiss chalets. The Gornergrat railway offers one of the most scenic train rides in the world.",
                "Mountains", 4.9, 1950,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1531366936337-7c912a4589a7?w=800",
                        "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800",
                        "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800"
                ),
                "Zermatt", "Switzerland", 46.0207, 7.7491
        ));

        places.add(new Place(
                "place_005", "Banff National Park",
                "Canada's first national park, featuring turquoise glacier-fed lakes, dense evergreen forests, and dramatic Rocky Mountain peaks. Lake Louise and Moraine Lake are among the most photographed landscapes on Earth.",
                "Mountains", 4.8, 2780,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1502085671122-2d218cd434e6?w=800",
                        "https://images.unsplash.com/photo-1609825488888-3a766db05542?w=800"
                ),
                "Banff", "Canada", 51.1784, -115.5708
        ));

        // --- HISTORIC ---
        places.add(new Place(
                "place_006", "Machu Picchu",
                "The legendary 15th-century Inca citadel perched high in the Andes Mountains. This UNESCO World Heritage Site offers awe-inspiring stone architecture, terraced hillsides, and panoramic mountain views shrouded in mystical clouds.",
                "Historic", 4.9, 4210,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1587595431973-160d0d94add1?w=800",
                        "https://images.unsplash.com/photo-1526392060635-9d6019884377?w=800"
                ),
                "Cusco", "Peru", -13.1631, -72.5450
        ));

        places.add(new Place(
                "place_007", "Colosseum",
                "Rome's iconic amphitheatre, built in 70-80 AD, once hosted gladiatorial contests for 50,000 spectators. This engineering marvel of the ancient world remains one of Italy's most visited landmarks and a symbol of imperial Rome.",
                "Historic", 4.7, 5630,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1552832230-c0197dd311b5?w=800",
                        "https://images.unsplash.com/photo-1555992828-ca4dbe41d294?w=800"
                ),
                "Rome", "Italy", 41.8902, 12.4922
        ));

        places.add(new Place(
                "place_008", "Petra — The Rose City",
                "An ancient Nabataean city carved into rose-red sandstone cliffs in the Jordanian desert. The Treasury facade is one of the New Seven Wonders of the World, with a vast archaeological complex spanning royal tombs and a Roman theatre.",
                "Historic", 4.8, 1890,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1579606032821-4e6161c81571?w=800",
                        "https://images.unsplash.com/photo-1563804951830-5e9e2c2e12f8?w=800"
                ),
                "Ma'an", "Jordan", 30.3285, 35.4444
        ));

        // --- DINING ---
        places.add(new Place(
                "place_009", "Tsukiji Outer Market",
                "Tokyo's legendary food market offering the freshest sushi, sashimi, and Japanese street food. Wander through narrow alleys lined with vendors serving tamagoyaki, grilled seafood skewers, and matcha treats.",
                "Dining", 4.7, 3450,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1553621042-f6e147245754?w=800",
                        "https://images.unsplash.com/photo-1540648639573-8c848de23f0a?w=800"
                ),
                "Tokyo", "Japan", 35.6654, 139.7707
        ));

        places.add(new Place(
                "place_010", "La Boqueria Market",
                "Barcelona's most famous food market on La Rambla, bursting with colorful fresh produce, Iberian ham, artisan cheeses, and freshly squeezed juices. A feast for all senses and a must-visit culinary destination.",
                "Dining", 4.6, 2100,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1559925393-8be0ec4767c8?w=800",
                        "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=800"
                ),
                "Barcelona", "Spain", 41.3818, 2.1715
        ));

        // --- ADVENTURE ---
        places.add(new Place(
                "place_011", "Queenstown Bungee",
                "The adventure capital of the world in New Zealand's South Island. Home to the original commercial bungee jump, jet boating through narrow canyons, skydiving over Lake Wakatipu, and some of the best hiking trails on Earth.",
                "Adventure", 4.8, 1670,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1507699622108-4be3abd695ad?w=800",
                        "https://images.unsplash.com/photo-1469521669194-babb45599def?w=800"
                ),
                "Queenstown", "New Zealand", -45.0312, 168.6626
        ));

        places.add(new Place(
                "place_012", "Iceland Ring Road",
                "A 1,322 km route circling Iceland through volcanic landscapes, cascading waterfalls, glaciers, and geothermal hot springs. Drive past Seljalandsfoss, Jökulsárlón glacier lagoon, and witness the Northern Lights in winter.",
                "Adventure", 4.9, 1340,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1504829857797-ddff29c27927?w=800",
                        "https://images.unsplash.com/photo-1520769945061-0a448c463865?w=800",
                        "https://images.unsplash.com/photo-1476610182048-b716b8518aae?w=800"
                ),
                "Reykjavik", "Iceland", 64.1466, -21.9426
        ));

        // --- HOTELS ---
        places.add(new Place(
                "place_013", "Burj Al Arab",
                "Dubai's iconic sail-shaped luxury hotel standing on its own artificial island. Featuring opulent suites with gold leaf interiors, a helipad on the 28th floor, underwater restaurant, and panoramic views of the Arabian Gulf.",
                "Hotels", 4.8, 980,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=800",
                        "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800"
                ),
                "Dubai", "UAE", 25.1412, 55.1853
        ));

        places.add(new Place(
                "place_014", "Santorini Cave Hotels",
                "Whitewashed cave hotels carved into the volcanic caldera cliffs of Oia, offering infinity pools overlooking the Aegean Sea. Watch the world-famous Santorini sunset paint the sky in shades of gold and crimson.",
                "Hotels", 4.9, 1560,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1570077188670-e3a8d69ac5ff?w=800",
                        "https://images.unsplash.com/photo-1613395877344-13d4a8e0d49e?w=800",
                        "https://images.unsplash.com/photo-1602002418082-a4443e081dd1?w=800"
                ),
                "Oia", "Greece", 36.4618, 25.3753
        ));

        return places;
    }

    private static void seedReviewsForPlace(FirebaseFirestore db, String placeId) {
        List<Review> reviews = new ArrayList<>();

        reviews.add(new Review(
                null, "seed_user_1", "Sarah Mitchell", "",
                placeId, 5.0, "Absolutely breathtaking! One of the most beautiful places I've ever visited. The views are stunning and the atmosphere is magical. Would highly recommend to anyone.",
                new ArrayList<>(), System.currentTimeMillis() - 86400000L * 3
        ));

        reviews.add(new Review(
                null, "seed_user_2", "James Chen", "",
                placeId, 4.5, "Had an amazing experience here. The scenery exceeded my expectations. Only minor downside was it was quite crowded during peak hours, but still absolutely worth the visit.",
                new ArrayList<>(), System.currentTimeMillis() - 86400000L * 7
        ));

        reviews.add(new Review(
                null, "seed_user_3", "Emma Rodriguez", "",
                placeId, 4.0, "A wonderful destination with so much to offer. Great for photography and relaxation. The local food options nearby were delicious too. Will definitely come back!",
                new ArrayList<>(), System.currentTimeMillis() - 86400000L * 14
        ));

        for (Review review : reviews) {
            db.collection("reviews").add(review);
        }
    }
}

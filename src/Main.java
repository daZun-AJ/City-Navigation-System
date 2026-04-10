public class Main {

    static void main(String[] args) {
        testBasic();
        testShortestPath();
        testAllPaths();
        testOptional();
    }







    // Part 1 – Basic Graph (mirrors TestNavigationBasic)
    static void testBasic() {

        System.out.println("  PART 1: Basic Graph Test\n");

        NavigationSystem nav = new NavigationSystem(5, false);

        nav.addCity("CityA", 0);
        nav.addCity("CityB", 1);
        nav.addCity("CityC", 2);
        nav.addCity("CityD", 3);
        nav.addCity("CityE", 4);

        nav.addRoad("CityA", "CityB", 10);
        nav.addRoad("CityA", "CityC", 15);
        nav.addRoad("CityB", "CityD", 12);
        nav.addRoad("CityC", "CityD", 8);
        nav.addRoad("CityD", "CityE", 5);

        nav.display();

        System.out.println("\nNeighbors of CityA: " + nav.getNeighbors("CityA"));
        System.out.println("Neighbors of CityD: " + nav.getNeighbors("CityD"));
    }




    // Part 2 – Shortest Path
    static void testShortestPath() {
        System.out.println("\n\n\nPART 2: Shortest Path Test\n");

        NavigationSystem nav = new NavigationSystem(6, false);

        String[] cities = {"Home", "Mall", "School", "Hospital", "Library", "Park"};
        for (int i = 0; i < cities.length; i++) {
            nav.addCity(cities[i], i);
        }

        nav.addRoad("Home",     "Mall",     4);
        nav.addRoad("Home",     "School",   2);
        nav.addRoad("Mall",     "School",   1);
        nav.addRoad("Mall",     "Hospital", 5);
        nav.addRoad("School",   "Hospital", 8);
        nav.addRoad("School",   "Library",  3);
        nav.addRoad("Hospital", "Park",     2);
        nav.addRoad("Library",  "Park",     4);

        System.out.println();
        nav.findShortestPath("Home",   "Park");
        System.out.println();
        nav.findShortestPath("Home",   "Hospital");
        System.out.println();
        nav.findShortestPath("School", "Park");
    }




    // Part 3 – All Paths
    static void testAllPaths() {
        System.out.println("\n\n\nPART 3: All Paths Test\n");

        NavigationSystem nav = new NavigationSystem(4, false);

        nav.addCity("A", 0);
        nav.addCity("B", 1);
        nav.addCity("C", 2);
        nav.addCity("D", 3);

        nav.addRoad("A", "B", 5);
        nav.addRoad("A", "C", 3);
        nav.addRoad("B", "D", 2);
        nav.addRoad("C", "D", 4);
        nav.addRoad("B", "C", 1);

        System.out.println();
        nav.findAllPaths("A", "D");
    }




    // Part 4 - Advanced Features
    static void testOptional() {
        System.out.println("\n\n\nPART 4: ADVANCED FEATURES\n");

        NavigationSystem nav = new NavigationSystem(5, false);
        nav.addCity("CityA", 0);
        nav.addCity("CityB", 1);
        nav.addCity("CityC", 2);
        nav.addCity("CityD", 3);
        nav.addCity("CityE", 4);

        nav.addRoad("CityA", "CityB", 10);
        nav.addRoad("CityA", "CityC", 15);
        nav.addRoad("CityB", "CityD", 12);
        nav.addRoad("CityC", "CityD", 8);
        nav.addRoad("CityD", "CityE", 5);

        nav.findPathWithMinStops("CityA", "CityE");
        nav.findCitiesWithinDistance("CityA", 20);
        System.out.println("Trip cost: $" + nav.calculateTripCost("CityA", "CityE", 2.5));
    }

}
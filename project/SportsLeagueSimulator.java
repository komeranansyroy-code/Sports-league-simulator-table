package project;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

import project.Match;
import project.Team;
class Team {
    String name;
    int points, goalsFor, goalsAgainst, matches, wins, draws, losses;

    Team(String n) {
        name = n;
        points = 0;
        goalsFor = 0;
        goalsAgainst = 0;
        matches = 0;
        wins = 0;
        draws = 0;
        losses = 0;
    }

    double goalDiff() {
        return goalsFor - goalsAgainst;
    }
}

class Match {
    Team home;
    Team away;
    String status; // "Scheduled", "Played", "Cancelled", "Postponed"
    String date;   // "Match-1" or real date
    String reason; // reason text

    Match(Team home, Team away, String date) {
        this.home = home;
        this.away = away;
        this.date = date;
        this.status = "Scheduled";
        this.reason = "";
    }
}
public class SportsLeagueSimulator {
	 static Scanner sc = new Scanner(System.in);
	    static ArrayList<Team> teams = new ArrayList<>();
	    static ArrayList<Match> matches = new ArrayList<>();

	    public static void main(String[] args) {
	        setupTeams();
	        showMenu();
	    }

	    static void setupTeams() {
	        String[] teamNames = {
	                "Hyderabad FC", "Mumbai City", "Chennai Blasters", "Bengaluru United",
	                "Delhi Dynamos", "Kolkata Warriors", "Goa Strikers", "Punjab Kings"
	        };

	        for (String name : teamNames) {
	            teams.add(new Team(name));
	        }
	        System.out.println("League setup with 8 teams!");

	        int matchNo = 1;
	        for (int i = 0; i < teams.size(); i++) {
	            for (int j = i + 1; j < teams.size(); j++) {
	                matches.add(new Match(teams.get(i), teams.get(j), "Match-" + matchNo));
	                matchNo++;
	            }
	        }
	    }

	    static void showMenu() {
	        while (true) {
	            System.out.println("\n=== SPORTS LEAGUE SIMULATOR ===");
	            System.out.println("1. View League Table");
	            System.out.println("2. Simulate One Match (manual)");
	            System.out.println("3. Simulate Full Season (scheduled)");
	            System.out.println("4. Cancel/Postpone a Scheduled Match (show status)");
	            System.out.println("5. Exit");
	            System.out.print("Choose: ");

	            int choice = sc.nextInt();
	            switch (choice) {
	                case 1: showTable(); break;
	                case 2: simulateMatchManual(); break;
	                case 3: simulateSeason(); break;
	                case 4: manageMatchStatus(); break;
	                case 5: return;
	                default: System.out.println("Invalid choice!");
	            }
	        }
	    }

	    static void showTable() {
	        Collections.sort(teams, (a, b) -> {
	            if (b.points != a.points) return b.points - a.points;
	            return Double.compare(b.goalDiff(), a.goalDiff());
	        });

	        System.out.println("\n=== LEAGUE TABLE ===");
	        System.out.printf("%-3s %-18s %4s %4s %4s %4s %7s %7s %4s\n",
	                "POS", "TEAM", "P", "W", "D", "L", "GF", "GA", "PTS");

	        for (int i = 0; i < teams.size(); i++) {
	            Team t = teams.get(i);
	            System.out.printf("%-3d %-18s %4d %4d %4d %4d %7d %7d %4d\n",
	                    i + 1, t.name, t.matches, t.wins, t.draws, t.losses,
	                    t.goalsFor, t.goalsAgainst, t.points);
	        }
	    }

	    static void simulateMatchManual() {
	        System.out.println("\nAvailable teams:");
	        for (int i = 0; i < teams.size(); i++) {
	            System.out.println((i + 1) + ". " + teams.get(i).name);
	        }
	        System.out.print("Home team (1-" + teams.size() + "): ");
	        int homeIdx = sc.nextInt() - 1;
	        System.out.print("Away team (1-" + teams.size() + "): ");
	        int awayIdx = sc.nextInt() - 1;

	        if (homeIdx == awayIdx || homeIdx < 0 || awayIdx >= teams.size()) {
	            System.out.println("Invalid teams!");
	            return;
	        }

	        Team home = teams.get(homeIdx);
	        Team away = teams.get(awayIdx);

	        System.out.print("Is this match cancelled/postponed? (y/n): ");
	        String ans = sc.next();
	        if (ans.toLowerCase().startsWith("y")) {
	            System.out.println("Match not played (cancelled/postponed).");
	            return;
	        }

	        playSingleMatch(home, away);
	        showTable();
	    }

	    static void playSingleMatch(Team home, Team away) {
	        int homeGoals = (int) (Math.random() * 4) + 1;
	        int awayGoals = (int) (Math.random() * 4) + 1;

	        home.matches++;
	        away.matches++;
	        home.goalsFor += homeGoals;
	        home.goalsAgainst += awayGoals;
	        away.goalsFor += awayGoals;
	        away.goalsAgainst += homeGoals;

	        if (homeGoals > awayGoals) {
	            home.wins++;
	            home.points += 3;
	            away.losses++;
	        } else if (awayGoals > homeGoals) {
	            away.wins++;
	            away.points += 3;
	            home.losses++;
	        } else {
	            home.draws++;
	            home.points++;
	            away.draws++;
	            away.points++;
	        }

	        System.out.printf("%s %d-%d %s\n", home.name, homeGoals, awayGoals, away.name);
	    }

	    static void simulateSeason() {
	        System.out.print("Simulate full season? (y/n): ");
	        if (sc.next().toLowerCase().startsWith("y")) {
	            for (Match m : matches) {
	                if (m.status.equals("Scheduled")) {
	                    playSingleMatch(m.home, m.away);
	                    m.status = "Played";
	                }
	            }
	            System.out.println("\nFull season completed! (Scheduled matches only; cancelled/postponed skipped)");
	            showTable();
	        }
	    }

	    static void manageMatchStatus() {
	        System.out.println("\n=== SCHEDULED MATCHES (CAN BE UPDATED) ===");
	        ArrayList<Integer> scheduledIndexes = new ArrayList<>();
	        int showIndex = 1;

	        System.out.printf("%-5s %-18s %-3s %-18s %-12s %-10s\n",
	                "NO", "HOME", "vs", "AWAY", "DATE", "STATUS");

	        for (int i = 0; i < matches.size(); i++) {
	            Match m = matches.get(i);
	            if (m.status.equals("Scheduled")) {
	                System.out.printf("%-5d %-18s %-3s %-18s %-12s %-10s\n",
	                        showIndex, m.home.name, "vs", m.away.name, m.date, m.status);
	                scheduledIndexes.add(i);
	                showIndex++;
	            }
	        }

	        if (scheduledIndexes.isEmpty()) {
	            System.out.println("No scheduled matches.");
	            printMatchStatusTable();
	            return;
	        }

	        System.out.print("Select match (1-" + (showIndex - 1) + "): ");
	        int choice = sc.nextInt();
	        if (choice < 1 || choice >= showIndex) {
	            System.out.println("Invalid choice.");
	            printMatchStatusTable();
	            return;
	        }

	        Match selected = matches.get(scheduledIndexes.get(choice - 1));
	        System.out.println("1. Cancel  2. Postpone");
	        System.out.print("Choose: ");
	        int action = sc.nextInt();
	        sc.nextLine();

	        if (action == 1) {
	            selected.status = "Cancelled";
	            System.out.print("Enter reason for cancellation: ");
	            selected.reason = sc.nextLine();
	            if (selected.reason.trim().isEmpty()) {
	                selected.reason = "Match cancelled due to some reasons.";
	            }
	            System.out.println("Match CANCELLED.");
	        } else if (action == 2) {
	            System.out.print("New date (e.g., 2025-12-20): ");
	            selected.date = sc.nextLine();
	            selected.status = "Postponed";
	            System.out.print("Enter reason for postponement: ");
	            selected.reason = sc.nextLine();
	            if (selected.reason.trim().isEmpty()) {
	                selected.reason = "Match postponed due to some reasons.";
	            }
	            System.out.println("Match POSTPONED to " + selected.date);
	        } else {
	            System.out.println("Invalid action.");
	        }

	        printMatchStatusTable();
	    }

	    static void printMatchStatusTable() {
	        System.out.println("\n=== MATCH STATUS TABLE ===");
	        System.out.printf("%-5s %-18s %-3s %-18s %-12s %-40s\n",
	                "ID", "HOME", "vs", "AWAY", "STATUS", "INFO");

	        for (int i = 0; i < matches.size(); i++) {
	            Match m = matches.get(i);
	            String infoText;
	            if (m.status.equals("Cancelled")) {
	                infoText = (m.reason.isEmpty())
	                        ? "Match is cancelled due to some reasons."
	                        : m.reason;
	            } else if (m.status.equals("Postponed")) {
	                infoText = (m.reason.isEmpty())
	                        ? "Match is postponed to " + m.date + " due to some reasons."
	                        : m.reason + " (New date: " + m.date + ")";
	            } else if (m.status.equals("Played")) {
	                infoText = "Match completed.";
	            } else {
	                infoText = "Match scheduled on " + m.date + ".";
	            }

	            System.out.printf("%-5d %-18s %-3s %-18s %-12s %-40s\n",
	                    (i + 1), m.home.name, "vs", m.away.name, m.status, infoText);
	        }
	    }
}

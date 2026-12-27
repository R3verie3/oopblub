package Utils;

import Models.GymData;
import Models.Member;
import Models.Session;
import Models.Workout;
import java.util.ArrayList;

public class DisplayData {
    public static void displaySessionDetail(Session session) {
        System.out.println(session);
        for (Workout w : session.getWorkouts()) {
            System.out.println("    - " + w);
        }
        System.out.println("    Catatan: " + session.getNote() + " | Poin: " + session.getEarnedPoints());
    }

    public static void displaySessions(ArrayList<Session> sessions) {
        if (sessions.isEmpty()) {
            System.out.println("(belum ada sesi)");
        }
        for (Session s : sessions) {
            displaySessionDetail(s);
        }
    }

    // Dipakai PT untuk memantau 1 member dan Admin untuk laporan semua member
    public static void displayProgress(GymData data, ArrayList<Member> members) {
        if (members.isEmpty()) {
            System.out.println("(belum ada member)");
            return;
        }
        System.out.printf("%-15s %8s %8s %8s %14s %8s\n", "Member", "Selesai", "Ditolak", "Streak", "Beban (kg)", "Poin");
        for (Member m : members) {
            ArrayList<Session> sessions = SessionManagement.getByMember(data, m);
            double totalWeight = 0;
            for (Session s : sessions) {
                if (s.getStatus().equals(Session.COMPLETED)) {
                    totalWeight += s.getTotalWeight();
                }
            }
            System.out.printf("%-15s %8d %8d %8d %14.1f %8d\n", m.getName(),
                    SessionManagement.countByStatus(sessions, Session.COMPLETED),
                    SessionManagement.countByStatus(sessions, Session.REJECTED),
                    m.getStreak(), totalWeight, m.getPoints());
        }
    }
}

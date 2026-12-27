package Menus;

import Models.GymData;
import Models.Member;
import Utils.DisplayData;
import Utils.SessionManagement;

// SEMENTARA: bagian Member dan pet dikerjakan anggota lain.
// Contoh membuat sesi mandiri:
//   Session s = new SelfSession(data.nextId(), member, date);
//   s.getWorkouts().add(TrainerMenu.inputWorkout(sc));
//   SessionManagement.addSession(data, s);
public class MemberMenu {
    public static void show(GymData data, Member member) {
        System.out.println("\n===== MEMBER: " + member.getName() + " =====");
        System.out.println(member);
        DisplayData.displaySessions(SessionManagement.getByMember(data, member));
        System.out.println("(Menu member belum dibuat)");
    }
}

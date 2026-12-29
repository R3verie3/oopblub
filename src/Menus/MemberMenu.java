package Menus;

import Models.GymData;
import Models.Member;
import Utils.DisplayData;
import Utils.SessionManagement;
import Utils.InputHelper;
import java.util.Scanner;


public class MemberMenu {
    public static void show(GymData data, Member member, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== MEMBER: " + member.getName() + " =====");
            System.out.println("1. Lihat Profil");
            System.out.println("2. Lihat Sesi");
            System.out.println("3. Buat Sesi");
            System.out.println("4. Lihat Pet");
            System.out.println("0. Logout");
            choice = InputHelper.readInt(sc, "masukan pilihan: ", 0, 4);
            switch (choice) {
                case 1:
                    System.out.println(member);
                    break;
                case 2:
                    DisplayData.displaySessions(SessionManagement.getByMember(data, member));
                    break;
                case 3:
                    // Implementation for creating session
                    break;
                case 4:
                    System.out.println(member.getPet());
                    break;
                case 0:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

    }
}

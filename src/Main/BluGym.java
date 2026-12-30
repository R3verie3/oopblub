package Main;

import Menus.AdminMenu;
import Menus.MemberMenu;
import Menus.TrainerMenu;
import Models.Accessory;
import Models.Admin;
import Models.GymData;
import Models.Member;
import Models.PersonalTrainer;
import Models.SelfSession;
import Models.Session;
import Models.User;
import Models.Workout;
import Utils.InputHelper;
import Utils.SessionManagement;
import Utils.UserManagement;
import java.util.Scanner;

public class BluGym {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GymData data = new GymData();
        addSampleData(data);

        int choice;
        do {
            System.out.println("\n===== BLUGYM =====");
            System.out.println("1. Login\n0. Keluar");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 1);
            if (choice == 1) {
                login(data, sc);
            }
        } while (choice != 0);
        System.out.println("Sampai jumpa!");
    }

    private static void login(GymData data, Scanner sc) {
        String username = InputHelper.readText(sc, "Username: ");
        String password = InputHelper.readText(sc, "Password: ");
        User user = UserManagement.login(data, username, password);

        // Menu yang terbuka tergantung role user (downcasting)
        if (user == null) {
            System.out.println("Login gagal: username atau password salah.");
        } else if (user instanceof Admin) {
            AdminMenu.show(data, (Admin) user, sc);
        } else if (user instanceof PersonalTrainer) {
            TrainerMenu.show(data, (PersonalTrainer) user, sc);
        } else {
            MemberMenu.show(data, (Member) user, sc);
        }
    }

    // Data contoh supaya program bisa langsung dicoba
    private static void addSampleData(GymData data) {
        Admin admin = new Admin(data.nextId(), "Kasir", "admin", "admin123");
        data.getUsers().put(admin.getId(), admin);

        PersonalTrainer budi = UserManagement.addTrainer(data, "Budi", "budi", "budi123", "Strength");
        PersonalTrainer sinta = UserManagement.addTrainer(data, "Sinta", "sinta", "sinta123", "Cardio");
        Member andi = UserManagement.addMember(data, "Andi", "andi", "andi123", budi);
        UserManagement.addMember(data, "Rina", "rina", "rina123", sinta);

        Session session = new SelfSession(data.nextId(), andi, "04-01-2027");
        session.getWorkouts().add(new Workout("Bench Press", 2, 8, 3));
        session.getWorkouts().add(new Workout("Squat", 3, 10, 20));
        SessionManagement.addSession(data, session);

        int hatId = data.nextId();
        data.getAccessories().put(hatId, new Accessory(hatId, "Topi", 50, false));
        int crownId = data.nextId();
        data.getAccessories().put(crownId, new Accessory(crownId, "Mahkota", 200, true));
    }
}

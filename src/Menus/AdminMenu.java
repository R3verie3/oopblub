package Menus;

import Models.Accessory;
import Models.Admin;
import Models.GymData;
import Models.Member;
import Models.PersonalTrainer;
import Models.PointRule;
import Models.Session;
import Models.User;
import Utils.DisplayData;
import Utils.InputHelper;
import Utils.SessionManagement;
import Utils.UserManagement;
import java.util.ArrayList;
import java.util.Scanner;

public class AdminMenu {
    public static void show(GymData data, Admin admin, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== MENU ADMIN: " + admin.getName() + " =====");
            System.out.println("1. Dashboard");
            System.out.println("2. Setujui / tolak sesi");
            System.out.println("3. Cek target sesi mandiri");
            System.out.println("4. Kelola akun member & PT");
            System.out.println("5. Kelola aksesori");
            System.out.println("6. Aturan poin");
            System.out.println("7. Laporan");
            System.out.println("0. Logout");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 7);
            switch (choice) {
                case 1: showDashboard(data, admin); break;
                case 2: ApprovalMenu.approveSession(data, admin, sc); break;
                case 3: ApprovalMenu.checkTarget(data, admin, sc); break;
                case 4: manageUsers(data, sc); break;
                case 5: manageAccessories(data, sc); break;
                case 6: managePointRule(data.getPointRule(), sc); break;
                case 7: showReport(data); break;
            }
        } while (choice != 0);
    }

    private static void showDashboard(GymData data, Admin admin) {
        ArrayList<Session> sessions = SessionManagement.getAll(data);
        System.out.println("\n--- Dashboard ---");
        System.out.println("Jumlah member          : " + UserManagement.getMembers(data).size());
        System.out.println("Jumlah PT              : " + UserManagement.getTrainers(data).size());
        System.out.println("Jumlah aksesori        : " + data.getAccessories().size());
        System.out.println("Sesi pending           : " + SessionManagement.countByStatus(sessions, Session.PENDING));
        System.out.println("Sesi aktif             : " + SessionManagement.countByStatus(sessions, Session.ACTIVE));
        System.out.println("Sesi selesai           : " + SessionManagement.countByStatus(sessions, Session.COMPLETED));
        System.out.println("Sesi ditolak           : " + SessionManagement.countByStatus(sessions, Session.REJECTED));
        System.out.println("Perlu persetujuan Anda : " + SessionManagement.getNeedApproval(data, admin).size());
        System.out.println("Perlu dicek Anda       : " + SessionManagement.getNeedCheck(data, admin).size());
    }

    private static void showReport(GymData data) {
        System.out.println("\n--- Laporan Sesi ---");
        DisplayData.displaySessions(SessionManagement.getAll(data));
        System.out.println("\n--- Laporan Member ---");
        DisplayData.displayProgress(data, UserManagement.getMembers(data));
    }

    // ===== KELOLA AKUN =====
    private static void manageUsers(GymData data, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- Kelola Akun ---");
            System.out.println("1. Lihat akun\n2. Tambah member\n3. Tambah PT\n4. Ubah akun\n5. Hapus akun\n0. Kembali");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 5);
            switch (choice) {
                case 1: InputHelper.printList(getManagedUsers(data)); break;
                case 2: addMember(data, sc); break;
                case 3: addTrainer(data, sc); break;
                case 4: editUser(data, sc); break;
                case 5: deleteUser(data, sc); break;
            }
        } while (choice != 0);
    }

    // Semua akun kecuali Admin, karena Admin hanya 1 dan tidak boleh dihapus
    private static ArrayList<User> getManagedUsers(GymData data) {
        ArrayList<User> result = new ArrayList<>();
        for (User u : data.getUsers().values()) {
            if (!(u instanceof Admin)) {
                result.add(u);
            }
        }
        return result;
    }

    private static String inputNewUsername(GymData data, Scanner sc) {
        String username = InputHelper.readText(sc, "Username: ");
        while (UserManagement.findByUsername(data, username) != null) {
            System.out.println("Username sudah dipakai.");
            username = InputHelper.readText(sc, "Username: ");
        }
        return username;
    }

    private static void addMember(GymData data, Scanner sc) {
        System.out.println("Pilih PT pembimbing:");
        PersonalTrainer trainer = InputHelper.choose(sc, UserManagement.getTrainers(data));
        if (trainer == null) {
            System.out.println("Batal: member harus punya PT pembimbing.");
            return;
        }
        String name = InputHelper.readText(sc, "Nama: ");
        String username = inputNewUsername(data, sc);
        String password = InputHelper.readText(sc, "Password: ");
        UserManagement.addMember(data, name, username, password, trainer);
        System.out.println("Member ditambahkan.");
    }

    private static void addTrainer(GymData data, Scanner sc) {
        String name = InputHelper.readText(sc, "Nama: ");
        String username = inputNewUsername(data, sc);
        String password = InputHelper.readText(sc, "Password: ");
        String specialization = InputHelper.readText(sc, "Spesialisasi: ");
        UserManagement.addTrainer(data, name, username, password, specialization);
        System.out.println("PT ditambahkan.");
    }

    private static void editUser(GymData data, Scanner sc) {
        User user = InputHelper.choose(sc, getManagedUsers(data));
        if (user == null) {
            return;
        }
        String thirdOption = "Ubah spesialisasi";
        if (user instanceof Member) {
            thirdOption = "Ganti PT pembimbing";
        }
        System.out.println("1. Ubah nama\n2. Ubah password\n3. " + thirdOption + "\n0. Kembali");
        int choice = InputHelper.readInt(sc, "Pilih: ", 0, 3);
        if (choice == 0) {
            return;
        }
        if (choice == 1) {
            user.setName(InputHelper.readText(sc, "Nama baru: "));
        } else if (choice == 2) {
            user.setPassword(InputHelper.readText(sc, "Password baru: "));
        } else if (user instanceof Member) {
            PersonalTrainer trainer = InputHelper.choose(sc, UserManagement.getTrainers(data));
            if (trainer == null) {
                return;
            }
            ((Member) user).setTrainer(trainer);
        } else {
            ((PersonalTrainer) user).setSpecialization(InputHelper.readText(sc, "Spesialisasi baru: "));
        }
        System.out.println("Akun diubah: " + user);
    }

    private static void deleteUser(GymData data, Scanner sc) {
        User user = InputHelper.choose(sc, getManagedUsers(data));
        if (user != null && InputHelper.readYesNo(sc, "Yakin hapus akun ini?")
                && UserManagement.deleteUser(data, user)) {
            System.out.println("Akun dihapus.");
        }
    }

    // ===== KELOLA AKSESORI =====
    private static void manageAccessories(GymData data, Scanner sc) {
        int choice;
        do {
            ArrayList<Accessory> accessories = new ArrayList<>(data.getAccessories().values());
            System.out.println("\n--- Kelola Aksesori ---");
            System.out.println("1. Lihat aksesori\n2. Tambah aksesori\n3. Ubah aksesori\n4. Hapus aksesori\n0. Kembali");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 4);
            if (choice == 1) {
                InputHelper.printList(accessories);
            } else if (choice == 2) {
                String name = InputHelper.readText(sc, "Nama aksesori: ");
                int price = InputHelper.readInt(sc, "Harga (poin): ", 1, 1000000);
                boolean exclusive = InputHelper.readYesNo(sc, "Eksklusif untuk sesi PT?");
                int id = data.nextId();
                data.getAccessories().put(id, new Accessory(id, name, price, exclusive));
                System.out.println("Aksesori ditambahkan.");
            } else if (choice == 3) {
                Accessory accessory = InputHelper.choose(sc, accessories);
                if (accessory != null) {
                    accessory.setName(InputHelper.readText(sc, "Nama baru: "));
                    accessory.setPrice(InputHelper.readInt(sc, "Harga baru (poin): ", 1, 1000000));
                    accessory.setExclusive(InputHelper.readYesNo(sc, "Eksklusif untuk sesi PT?"));
                    System.out.println("Aksesori diubah.");
                }
            } else if (choice == 4) {
                Accessory accessory = InputHelper.choose(sc, accessories);
                if (accessory != null && InputHelper.readYesNo(sc, "Yakin hapus aksesori ini?")) {
                    data.getAccessories().remove(accessory.getId());
                    System.out.println("Aksesori dihapus.");
                }
            }
        } while (choice != 0);
    }

    // ===== ATURAN POIN =====
    private static void managePointRule(PointRule rule, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- Aturan Poin ---");
            System.out.println("1. Poin sesi PT           : " + rule.getPtPoints());
            System.out.println("2. Bonus target (sesi PT) : " + rule.getTargetBonus());
            System.out.println("3. Poin sesi mandiri      : " + rule.getSelfPoints());
            System.out.println("4. Bonus streak (mandiri) : " + rule.getStreakBonus());
            System.out.println("5. Bonus streak setiap    : " + rule.getStreakTarget() + " sesi");
            choice = InputHelper.readInt(sc, "Pilih yang diubah (0: kembali): ", 0, 5);
            if (choice != 0) {
                int value = InputHelper.readInt(sc, "Nilai baru: ", 1, 10000);
                switch (choice) {
                    case 1: rule.setPtPoints(value); break;
                    case 2: rule.setTargetBonus(value); break;
                    case 3: rule.setSelfPoints(value); break;
                    case 4: rule.setStreakBonus(value); break;
                    case 5: rule.setStreakTarget(value); break;
                }
            }
        } while (choice != 0);
    }
}

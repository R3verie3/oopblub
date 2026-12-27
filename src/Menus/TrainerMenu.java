package Menus;

import Models.GymData;
import Models.Member;
import Models.PTSession;
import Models.PersonalTrainer;
import Models.Session;
import Models.Workout;
import Utils.DisplayData;
import Utils.InputHelper;
import Utils.SessionManagement;
import Utils.UserManagement;
import java.util.ArrayList;
import java.util.Scanner;

public class TrainerMenu {
    public static void show(GymData data, PersonalTrainer trainer, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== MENU PT: " + trainer.getName() + " =====");
            System.out.println("1. Daftar member bimbingan");
            System.out.println("2. Buat sesi latihan");
            System.out.println("3. Lihat semua sesi");
            System.out.println("4. Ubah / ajukan ulang sesi");
            System.out.println("5. Hapus sesi");
            System.out.println("6. Setujui / tolak sesi mandiri");
            System.out.println("7. Cek target sesi PT");
            System.out.println("8. Pantau progres member");
            System.out.println("0. Logout");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 8);
            switch (choice) {
                case 1: InputHelper.printList(UserManagement.getMembers(data, trainer)); break;
                case 2: createSession(data, trainer, sc); break;
                case 3: DisplayData.displaySessions(SessionManagement.getByTrainer(data, trainer)); break;
                case 4: editSession(data, trainer, sc); break;
                case 5: deleteSession(data, trainer, sc); break;
                case 6: ApprovalMenu.approveSession(data, trainer, sc); break;
                case 7: ApprovalMenu.checkTarget(data, trainer, sc); break;
                case 8: showProgress(data, trainer, sc); break;
            }
        } while (choice != 0);
    }

    private static void createSession(GymData data, PersonalTrainer trainer, Scanner sc) {
        System.out.println("\n--- Buat Sesi Latihan ---");
        Member member = InputHelper.choose(sc, UserManagement.getMembers(data, trainer));
        if (member == null) {
            return;
        }
        String date = InputHelper.readDate(sc);
        if (SessionManagement.hasSessionOnDate(data, member, date)) {
            System.out.println("Gagal: member sudah punya sesi di tanggal itu.");
            return;
        }
        Session session = new PTSession(data.nextId(), member, date);
        do {
            session.getWorkouts().add(inputWorkout(sc));
        } while (InputHelper.readYesNo(sc, "Tambah workout lagi?"));
        SessionManagement.addSession(data, session);
        System.out.println("Sesi dibuat, menunggu persetujuan Admin.");
    }

    // public supaya bisa dipakai juga di menu Member untuk sesi mandiri
    public static Workout inputWorkout(Scanner sc) {
        String name = InputHelper.readText(sc, "Nama workout: ");
        int sets = InputHelper.readInt(sc, "Jumlah set: ", 1, 100);
        int reps = InputHelper.readInt(sc, "Jumlah reps: ", 1, 1000);
        double weight = InputHelper.readDouble(sc, "Beban (kg, 0 jika tanpa beban): ", 0, 1000);
        return new Workout(name, sets, reps, weight);
    }

    private static void editSession(GymData data, PersonalTrainer trainer, Scanner sc) {
        System.out.println("\n--- Ubah Sesi (PENDING / REJECTED) ---");
        Session session = InputHelper.choose(sc, SessionManagement.getEditable(data, trainer));
        if (session == null) {
            return;
        }
        ArrayList<Workout> workouts = session.getWorkouts();
        int choice;
        do {
            System.out.println();
            DisplayData.displaySessionDetail(session);
            System.out.println("1. Tambah workout\n2. Ubah workout\n3. Hapus workout\n4. Ajukan ulang\n0. Kembali");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 4);
            if (choice == 1) {
                workouts.add(inputWorkout(sc));
            } else if (choice == 2) {
                Workout old = InputHelper.choose(sc, workouts);
                if (old != null) {
                    workouts.set(workouts.indexOf(old), inputWorkout(sc));
                }
            } else if (choice == 3) {
                if (workouts.size() == 1) {
                    System.out.println("Gagal: sesi minimal punya 1 workout.");
                } else {
                    workouts.remove(InputHelper.choose(sc, workouts));
                }
            } else if (choice == 4) {
                if (!session.getStatus().equals(Session.REJECTED)) {
                    System.out.println("Hanya sesi yang ditolak yang bisa diajukan ulang.");
                } else if (SessionManagement.resubmit(data, session)) {
                    System.out.println("Sesi diajukan ulang.");
                }
            }
        } while (choice != 0);
    }

    private static void deleteSession(GymData data, PersonalTrainer trainer, Scanner sc) {
        System.out.println("\n--- Hapus Sesi (PENDING / REJECTED) ---");
        Session session = InputHelper.choose(sc, SessionManagement.getEditable(data, trainer));
        if (session != null && InputHelper.readYesNo(sc, "Yakin hapus sesi ini?")) {
            SessionManagement.deleteSession(data, session);
            System.out.println("Sesi dihapus.");
        }
    }

    private static void showProgress(GymData data, PersonalTrainer trainer, Scanner sc) {
        System.out.println("\n--- Progres Member Bimbingan ---");
        ArrayList<Member> members = UserManagement.getMembers(data, trainer);
        DisplayData.displayProgress(data, members);
        System.out.println("\nPilih member untuk melihat riwayat sesinya:");
        Member member = InputHelper.choose(sc, members);
        if (member != null) {
            DisplayData.displaySessions(SessionManagement.getByMember(data, member));
        }
    }
}

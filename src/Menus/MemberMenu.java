package Menus;

import Models.GymData;
import Models.Pet;
import Models.Member;
import Pet.PetPagePanel;
import Utils.DisplayData;
import Utils.SessionManagement;
import Utils.InputHelper;
import java.util.Scanner;
import Models.DuplicateCheckInException;
import Models.Session;
import Utils.MemberManagement;
import java.util.ArrayList;

public class MemberMenu {
    public static void show(GymData data, Member member, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== MEMBER: " + member.getName() + " =====");
            System.out.println("1. Lihat Profil");
            System.out.println("2. Lihat Sesi");
            System.out.println("3. Buat Sesi");
            System.out.println("4. Lihat Pet");
            System.out.println("5. Ajukan Banding Sesi");
            System.out.println("0. Logout");
            choice = InputHelper.readInt(sc, "masukan pilihan: ", 0, 5);
            switch (choice) {
                case 1:
                    System.out.println(member);
                    break;
                case 2:
                    DisplayData.displaySessions(SessionManagement.getByMember(data, member));
                    break;
                case 3: {
                    String date = InputHelper.readDate(sc);
                    try {
                        Session session = MemberManagement.checkInSelf(data, member, date);
                        do {
                            session.getWorkouts().add(TrainerMenu.inputWorkout(sc));
                        } while (InputHelper.readYesNo(sc, "Tambah workout lagi?"));
                        System.out.println(
                                "Sesi berhasil dibuat pada tanggal " + date + ". Menunggu persetujuan Admin dan PT.");
                    } catch (DuplicateCheckInException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }
                case 4:
                    Pet pet = member.getPet();
                    System.out.println(pet);
                    if (InputHelper.readYesNo(sc, "Ganti nama pet?")) {
                        pet.setName(InputHelper.readText(sc, "Nama baru pet: "));
                        System.out.println("Nama pet diganti. " + pet);
                    }
                    if (InputHelper.readYesNo(sc, "Buka tampilan GUI pet?")) {
                        PetPagePanel.openWindow(member);
                    }
                    break;
                case 0:
                    System.out.println("Logging out...");
                    break;
                case 5:
                    ArrayList<Session> rejected = new ArrayList<>();
                    for (Session s : SessionManagement.getByMember(data, member)) {
                        if (s.getStatus().equals(Session.REJECTED)) {
                            rejected.add(s);
                        }
                    }
                    Session chosen = InputHelper.choose(sc, rejected);
                    if (chosen != null && SessionManagement.resubmit(data, chosen)) {
                        System.out.println("Sesi berhasil diajukan ulang, menunggu persetujuan.");
                    }
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

    }
}

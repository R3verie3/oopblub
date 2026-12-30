package Menus;

import Models.Accessory;
import Models.DuplicateCheckInException;
import Models.GymData;
import Models.InsufficientPointsException;
import Models.Member;
import Models.Pet;
import Models.Session;
import Pet.PetPagePanel;
import Utils.DisplayData;
import Utils.InputHelper;
import Utils.MemberManagement;
import Utils.SessionManagement;
import java.util.ArrayList;
import java.util.Scanner;

public class MemberMenu {
    public static void show(GymData data, Member member, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== MEMBER: " + member.getName() + " =====");
            System.out.println("1. Lihat Profil");
            System.out.println("2. Lihat Sesi");
            System.out.println("3. Check-in Sesi Mandiri");
            System.out.println("4. Lihat Pet");
            System.out.println("5. Ajukan Ulang Sesi Ditolak");
            System.out.println("6. Batalkan Sesi Pending");
            System.out.println("7. Riwayat Sesi Selesai");
            System.out.println("8. Toko Aksesori");
            System.out.println("9. Inventori");
            System.out.println("10. Target Aktif");
            System.out.println("11. Leaderboard");
            System.out.println("0. Logout");
            choice = InputHelper.readInt(sc, "Pilih: ", 0, 11);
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
                case 4: {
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
                }
                case 5: {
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
                }
                case 6: {
                    ArrayList<Session> pending = new ArrayList<>();
                    for (Session s : SessionManagement.getByMember(data, member)) {
                        if (s.getStatus().equals(Session.PENDING)) {
                            pending.add(s);
                        }
                    }
                    Session chosenPending = InputHelper.choose(sc, pending);
                    if (chosenPending != null) {
                        System.out.println("Sesi yang dipilih: " + chosenPending);
                        if (InputHelper.readYesNo(sc, "Apakah ingin membatalkan sesi ini?")) {
                            SessionManagement.deleteSession(data, chosenPending);
                            System.out.println("Sesi dibatalkan.");
                        }
                    }
                    break;
                }
                case 7: {
                    ArrayList<Session> completed = new ArrayList<>();
                    int totalEarned = 0;
                    for (Session s : SessionManagement.getByMember(data, member)) {
                        if (s.getStatus().equals(Session.COMPLETED)) {
                            completed.add(s);
                            totalEarned += s.getEarnedPoints();
                        }
                    }
                    DisplayData.displaySessions(completed);
                    System.out.println("Total poin dari sesi selesai: " + totalEarned
                            + " | Saldo poin: " + member.getPoints()
                            + " | Streak: " + member.getStreak());
                    break;
                }
                case 8: {
                    System.out.println("Poinmu: " + member.getPoints());
                    ArrayList<Accessory> shop = new ArrayList<>(data.getAccessories().values());
                    Accessory selected = InputHelper.choose(sc, shop);
                    if (selected != null) {
                        try {
                            if (MemberManagement.buyAccessory(data, member, selected)) {
                                System.out.println("Berhasil membeli " + selected.getName()
                                        + ". Sisa poin: " + member.getPoints());
                            }
                        } catch (InsufficientPointsException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    break;
                }
                case 9: {
                    ArrayList<Accessory> inventory = member.getInventory();
                    if (inventory.isEmpty()) {
                        System.out.println("Inventori kosong.");
                    } else {
                        System.out.println("Inventori:");
                        for (int i = 0; i < inventory.size(); i++) {
                            System.out.println((i + 1) + ". " + inventory.get(i));
                        }
                    }
                    break;
                }
                case 10: {
                    DisplayData.displaySessions(MemberManagement.getActiveSessions(data, member));
                    break;
                }
                case 11: {
                    ArrayList<Member> board = MemberManagement.getLeaderboard(data);
                    System.out.println("===== LEADERBOARD =====");
                    for (int i = 0; i < board.size(); i++) {
                        Member m = board.get(i);
                        String mark = (m == member) ? "  <- kamu" : "";
                        System.out.println((i + 1) + ". " + m.getName() + " | Lv." + m.getPet().getLevel()
                                + " (" + m.getPet().getStage() + ") | XP " + m.getPet().getXp() + mark);
                    }
                    break;
                }
                case 0:
                    System.out.println("Keluar dari akun...");
                    break;
            }
        } while (choice != 0);
    }
}
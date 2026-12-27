package Menus;

import Models.GymData;
import Models.Session;
import Models.User;
import Utils.DisplayData;
import Utils.InputHelper;
import Utils.SessionManagement;
import java.util.Scanner;

// Dipakai bersama oleh Admin dan PT. Sesi yang muncul berbeda tergantung user yang login.
public class ApprovalMenu {
    public static void approveSession(GymData data, User user, Scanner sc) {
        System.out.println("\n--- Sesi Menunggu Persetujuan ---");
        Session session = InputHelper.choose(sc, SessionManagement.getNeedApproval(data, user));
        if (session == null) {
            return;
        }
        DisplayData.displaySessionDetail(session);
        int choice = InputHelper.readInt(sc, "1. Setujui  2. Tolak  0. Kembali\nPilih: ", 0, 2);
        if (choice == 1) {
            session.approve(user);
            System.out.println("Disetujui. " + session);
        } else if (choice == 2) {
            session.reject(user, InputHelper.readText(sc, "Alasan ditolak: "));
            System.out.println("Sesi ditolak.");
        }
    }

    public static void checkTarget(GymData data, User user, Scanner sc) {
        System.out.println("\n--- Cek Target Sesi Aktif ---");
        Session session = InputHelper.choose(sc, SessionManagement.getNeedCheck(data, user));
        if (session == null) {
            return;
        }
        DisplayData.displaySessionDetail(session);
        int choice = InputHelper.readInt(sc, "1. Target selesai  2. Target tidak tercapai  0. Kembali\nPilih: ", 0, 2);
        if (choice == 0) {
            return;
        }
        String note = InputHelper.readText(sc, "Catatan untuk member: ");
        if (choice == 1) {
            session.complete(data.getPointRule(), note);
            System.out.println(session.getMember().getName() + " mendapat " + session.getEarnedPoints() + " poin.");
        } else {
            session.fail(note);
            System.out.println("Target tidak tercapai, poin tidak diberikan.");
        }
    }
}

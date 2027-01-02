package Utils;

import Models.DuplicateCheckInException;
import Models.GymData;
import Models.Member;
import Models.SelfSession;
import Models.Session;
import Models.PersonalTrainer;
import java.util.ArrayList;
import java.util.Comparator;
import Models.PTSession;
import Models.Accessory;
import Models.InsufficientPointsException;

public class MemberManagement {
    public static Session checkInSelf(GymData data, Member member, String date)
            throws DuplicateCheckInException {

        if (SessionManagement.hasSessionOnDate(data, member, date)) {
            throw new DuplicateCheckInException("Member sudah punya sesi di tanggal " + date);
        }

        SelfSession newSession = new SelfSession(data.nextId(), member, date);
        SessionManagement.addSession(data, newSession);
        return newSession;
    }

    public static boolean buyAccessory(GymData data, Member member, Accessory accessory)
            throws InsufficientPointsException {
        if (member.hasAccessory(accessory)) { System.out.println("Kamu sudah memiliki " + accessory.getName() + "."); return false; }
        if (accessory.isExclusive() && !hasCompletedPTSession(data, member)) { System.out.println(accessory.getName() + " khusus member yang sudah menyelesaikan sesi PT."); return false; }
        if (!member.spendPoints(accessory.getPrice())) throw new InsufficientPointsException("Poin tidak cukup. Harga " + accessory.getPrice() + ", poinmu " + member.getPoints() + ".");
        member.addAccessory(accessory);
        return true;
    }
    private static boolean hasCompletedPTSession(GymData data, Member member) {
        for (Session s : SessionManagement.getByMember(data, member)) {
            if (s instanceof PTSession && s.getStatus().equals(Session.COMPLETED)) return true;
        }
        return false;
    }

    // Leaderboard: level pet tertinggi dulu, lalu XP, lalu nama.
    // Level dan XP tidak berkurang saat belanja, jadi peringkat tidak dihukum karena membeli aksesori.
    public static ArrayList<Member> getLeaderboard(GymData data) {
        ArrayList<Member> members = UserManagement.getMembers(data);
        members.sort(Comparator
                .comparingInt((Member m) -> m.getPet().getLevel()).reversed()
                .thenComparing(Comparator.comparingInt((Member m) -> m.getPet().getXp()).reversed())
                .thenComparing(Member::getName));
        return members;
    }

    // Sesi yang sudah disetujui dan sedang dikerjakan (target aktif)
    public static ArrayList<Session> getActiveSessions(GymData data, Member member) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : SessionManagement.getByMember(data, member)) {
            if (s.getStatus().equals(Session.ACTIVE)) {
                result.add(s);
            }
        }
        return result;
    }

    // Daftar member baru. Mengembalikan null kalau username sudah dipakai.
    public static Member register(GymData data, String name, String username, String password,
            PersonalTrainer trainer) {
        if (UserManagement.findByUsername(data, username) != null) {
            return null;
        }
        return UserManagement.addMember(data, name, username, password, trainer);
    }
}
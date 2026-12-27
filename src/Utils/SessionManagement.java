package Utils;

import Models.GymData;
import Models.Member;
import Models.PTSession;
import Models.PersonalTrainer;
import Models.Session;
import Models.User;
import java.util.ArrayList;

public class SessionManagement {
    public static void addSession(GymData data, Session session) {
        data.getSessions().put(session.getId(), session);
    }

    public static void deleteSession(GymData data, Session session) {
        data.getSessions().remove(session.getId());
    }

    // Mencegah check-in dua kali: 1 member hanya boleh punya 1 sesi per tanggal.
    // Sesi yang ditolak tidak dihitung.
    public static boolean hasSessionOnDate(GymData data, Member member, String date) {
        for (Session s : data.getSessions().values()) {
            if (s.getMember() == member && s.getDate().equals(date) && !s.getStatus().equals(Session.REJECTED)) {
                return true;
            }
        }
        return false;
    }

    // Mengajukan ulang sesi yang ditolak, false kalau tidak bisa
    public static boolean resubmit(GymData data, Session session) {
        Member member = session.getMember();
        if (!data.getUsers().containsValue(member) || member.getTrainer() != session.getTrainer()) {
            System.out.println("Gagal: member sudah tidak dibimbing PT pada sesi ini.");
            return false;
        }
        if (hasSessionOnDate(data, member, session.getDate())) {
            System.out.println("Gagal: member sudah punya sesi lain di tanggal itu.");
            return false;
        }
        session.resubmit();
        return true;
    }

    public static ArrayList<Session> getAll(GymData data) {
        return new ArrayList<>(data.getSessions().values());
    }

    public static ArrayList<Session> getByMember(GymData data, Member member) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : data.getSessions().values()) {
            if (s.getMember() == member) {
                result.add(s);
            }
        }
        return result;
    }

    public static ArrayList<Session> getByTrainer(GymData data, PersonalTrainer trainer) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : data.getSessions().values()) {
            if (s.getTrainer() == trainer) {
                result.add(s);
            }
        }
        return result;
    }

    // Sesi buatan PT yang masih boleh diubah atau dihapus
    public static ArrayList<Session> getEditable(GymData data, PersonalTrainer trainer) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : getByTrainer(data, trainer)) {
            if (s instanceof PTSession && s.isEditable()) {
                result.add(s);
            }
        }
        return result;
    }

    // Sesi yang menunggu persetujuan dari user ini (Admin atau PT)
    public static ArrayList<Session> getNeedApproval(GymData data, User user) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : data.getSessions().values()) {
            if (s.needApprovalFrom(user)) {
                result.add(s);
            }
        }
        return result;
    }

    // Sesi aktif yang targetnya harus dicek oleh user ini (Admin atau PT)
    public static ArrayList<Session> getNeedCheck(GymData data, User user) {
        ArrayList<Session> result = new ArrayList<>();
        for (Session s : data.getSessions().values()) {
            if (s.canBeCheckedBy(user)) {
                result.add(s);
            }
        }
        return result;
    }

    public static int countByStatus(ArrayList<Session> sessions, String status) {
        int count = 0;
        for (Session s : sessions) {
            if (s.getStatus().equals(status)) {
                count++;
            }
        }
        return count;
    }
}

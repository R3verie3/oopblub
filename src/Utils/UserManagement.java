package Utils;

import Models.GymData;
import Models.Member;
import Models.PersonalTrainer;
import Models.Session;
import Models.User;
import java.util.ArrayList;

public class UserManagement {
    // Mengembalikan user kalau username dan password cocok, null kalau gagal
    public static User login(GymData data, String username, String password) {
        User user = findByUsername(data, username);
        if (user != null && user.checkPassword(password)) {
            return user;
        }
        return null;
    }

    public static User findByUsername(GymData data, String username) {
        for (User u : data.getUsers().values()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public static Member addMember(GymData data, String name, String username, String password, PersonalTrainer trainer) {
        Member member = new Member(data.nextId(), name, username, password, trainer);
        data.getUsers().put(member.getId(), member);
        return member;
    }

    public static PersonalTrainer addTrainer(GymData data, String name, String username, String password, String specialization) {
        PersonalTrainer trainer = new PersonalTrainer(data.nextId(), name, username, password, specialization);
        data.getUsers().put(trainer.getId(), trainer);
        return trainer;
    }

    public static ArrayList<PersonalTrainer> getTrainers(GymData data) {
        ArrayList<PersonalTrainer> result = new ArrayList<>();
        for (User u : data.getUsers().values()) {
            if (u instanceof PersonalTrainer) {
                result.add((PersonalTrainer) u);
            }
        }
        return result;
    }

    public static ArrayList<Member> getMembers(GymData data) {
        ArrayList<Member> result = new ArrayList<>();
        for (User u : data.getUsers().values()) {
            if (u instanceof Member) {
                result.add((Member) u);
            }
        }
        return result;
    }

    // Overloading: hanya member bimbingan PT tertentu
    public static ArrayList<Member> getMembers(GymData data, PersonalTrainer trainer) {
        ArrayList<Member> result = new ArrayList<>();
        for (Member m : getMembers(data)) {
            if (m.getTrainer() == trainer) {
                result.add(m);
            }
        }
        return result;
    }

    // Akun tidak boleh dihapus kalau masih dipakai data lain
    public static boolean deleteUser(GymData data, User user) {
        if (user instanceof PersonalTrainer && !getMembers(data, (PersonalTrainer) user).isEmpty()) {
            System.out.println("Gagal: PT masih punya member bimbingan. Pindahkan member dulu.");
            return false;
        }
        for (Session s : data.getSessions().values()) {
            if (s.isOpen() && (s.getMember() == user || s.getTrainer() == user)) {
                System.out.println("Gagal: akun masih punya sesi yang berjalan.");
                return false;
            }
        }
        data.getUsers().remove(user.getId());
        return true;
    }
}

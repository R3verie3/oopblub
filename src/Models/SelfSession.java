package Models;

// Sesi mandiri: workout diisi member, harus disetujui Admin DAN PT pembimbing
public class SelfSession extends Session {
    private boolean adminApproved;
    private boolean trainerApproved;

    public SelfSession(int id, Member member, String date) {
        super(id, member, date);
        adminApproved = false;
        trainerApproved = false;
    }

    @Override
    public String getType() {
        return "Mandiri";
    }

    @Override
    public boolean needApprovalFrom(User user) {
        if (!getStatus().equals(PENDING)) {
            return false;
        }
        if (user instanceof Admin) {
            return !adminApproved;
        }
        return user == getTrainer() && !trainerApproved;
    }

    @Override
    public void approve(User user) {
        if (needApprovalFrom(user)) {
            if (user instanceof Admin) {
                adminApproved = true;
            } else {
                trainerApproved = true;
            }
            // Sesi baru aktif kalau keduanya sudah setuju
            if (adminApproved && trainerApproved) {
                setStatus(ACTIVE);
            }
        }
    }

    // Saat diajukan ulang, persetujuan dimulai dari awal
    @Override
    public void resubmit() {
        super.resubmit();
        adminApproved = false;
        trainerApproved = false;
    }

    @Override
    public boolean canBeCheckedBy(User user) {
        return getStatus().equals(ACTIVE) && user instanceof Admin;
    }

    // Poin standar + bonus setiap kali streak mencapai kelipatan target
    @Override
    public int calculatePoints(PointRule rule) {
        int points = rule.getSelfPoints();
        if (getMember().getStreak() % rule.getStreakTarget() == 0) {
            points += rule.getStreakBonus();
        }
        return points;
    }

    @Override
    public String toString() {
        String text = super.toString();
        if (getStatus().equals(PENDING)) {
            if (adminApproved) {
                text += " (menunggu PT)";
            } else if (trainerApproved) {
                text += " (menunggu Admin)";
            } else {
                text += " (menunggu Admin dan PT)";
            }
        }
        return text;
    }
}

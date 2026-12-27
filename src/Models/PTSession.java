package Models;

// Sesi dengan PT: workout diisi PT, cukup disetujui Admin
public class PTSession extends Session {
    public PTSession(int id, Member member, String date) {
        super(id, member, date);
    }

    @Override
    public String getType() {
        return "Dengan PT";
    }

    @Override
    public boolean needApprovalFrom(User user) {
        return getStatus().equals(PENDING) && user instanceof Admin;
    }

    @Override
    public void approve(User user) {
        if (needApprovalFrom(user)) {
            setStatus(ACTIVE);
        }
    }

    @Override
    public boolean canBeCheckedBy(User user) {
        return getStatus().equals(ACTIVE) && user == getTrainer();
    }

    // Poin lebih besar + bonus target tercapai
    @Override
    public int calculatePoints(PointRule rule) {
        return rule.getPtPoints() + rule.getTargetBonus();
    }
}

package Models;

// Kontrak untuk semua hal yang butuh persetujuan
public interface Approvable {
    public boolean needApprovalFrom(User user);

    public void approve(User user);

    public void reject(User user, String note);
}

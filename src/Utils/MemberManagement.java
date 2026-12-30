package Utils;

import Models.DuplicateCheckInException;
import Models.GymData;
import Models.Member;
import Models.SelfSession;
import Models.Session;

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
}

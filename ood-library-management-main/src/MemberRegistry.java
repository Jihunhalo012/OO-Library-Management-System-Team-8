import java.util.LinkedHashMap;
import java.util.Map;

/** Keeps all members and finds a member by ID. */
final class MemberRegistry {
    private final Map<String, Member> members = new LinkedHashMap<>();

    void addMember(Member member) {
        if (members.putIfAbsent(member.getMemberId(), member) != null) {
            throw new IllegalArgumentException("Duplicate member ID: " + member.getMemberId());
        }
    }

    Member findMember(String memberId) {
        Member member = members.get(memberId);
        if (member == null) throw new LibraryException("Unknown member: " + memberId);
        return member;
    }
}

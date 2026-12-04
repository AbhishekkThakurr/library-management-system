public class Member {
    private final String memberId;
    private final String name;
    private final String course;

    public Member(String memberId, String name, String course) {
        this.memberId = memberId;
        this.name = name;
        this.course = course;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s", memberId, name, course);
    }
}

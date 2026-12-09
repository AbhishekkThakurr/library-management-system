public class Member {
    private final String memberId;
    private String name;
    private String course;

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

    /** Edits the name; blank names are rejected. Day 6. */
    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        this.name = name.trim();
        return true;
    }

    /** Edits the course; blank courses are rejected. Day 6. */
    public boolean setCourse(String course) {
        if (course == null || course.isBlank()) {
            return false;
        }
        this.course = course.trim();
        return true;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s", memberId, name, course);
    }
}

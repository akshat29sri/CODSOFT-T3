public class Student {
    private String name;
    private String rollNumber;
    private String grade;
    private String email;
    private String phone;
    private String course;

    public Student(String name, String rollNumber, String grade, String email, String phone, String course) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.grade = grade;
        this.email = email;
        this.phone = phone;
        this.course = course;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String toFileRecord() {
        return escape(name) + "," + escape(rollNumber) + "," + escape(grade) + ","
                + escape(email) + "," + escape(phone) + "," + escape(course);
    }

    public static Student fromFileRecord(String record) {
        String[] fields = splitRecord(record);
        if (fields.length != 6) {
            return null;
        }

        return new Student(
                unescape(fields[0]),
                unescape(fields[1]),
                unescape(fields[2]),
                unescape(fields[3]),
                unescape(fields[4]),
                unescape(fields[5]));
    }

    private static String[] splitRecord(String record) {
        String[] fields = new String[6];
        StringBuilder currentField = new StringBuilder();
        boolean escaping = false;
        int fieldIndex = 0;

        for (int i = 0; i < record.length(); i++) {
            char current = record.charAt(i);

            if (escaping) {
                currentField.append('\\').append(current);
                escaping = false;
            } else if (current == '\\') {
                escaping = true;
            } else if (current == ',' && fieldIndex < fields.length - 1) {
                fields[fieldIndex] = currentField.toString();
                currentField.setLength(0);
                fieldIndex++;
            } else {
                currentField.append(current);
            }
        }

        if (escaping) {
            currentField.append('\\');
        }

        fields[fieldIndex] = currentField.toString();

        if (fieldIndex != fields.length - 1) {
            return new String[0];
        }

        return fields;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace(",", "\\,");
    }

    private static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (escaping) {
                result.append(current);
                escaping = false;
            } else if (current == '\\') {
                escaping = true;
            } else {
                result.append(current);
            }
        }

        if (escaping) {
            result.append('\\');
        }

        return result.toString();
    }

    @Override
    public String toString() {
        return String.format(
                "Roll No: %s | Name: %s | Grade: %s | Course: %s | Email: %s | Phone: %s",
                rollNumber, name, grade, course, email, phone);
    }
}

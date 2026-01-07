
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author arant
 */
public class StudentDAO {

    public boolean insert(Student s) {
        String sql = "INSERT INTO students (name, age, course, yearLevel, schoolId, photo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = databaseConnection.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
            pst.setString(1, s.getFullName());
            pst.setInt(2, s.getAge());
            pst.setString(3, s.getCourse());
            pst.setInt(4, s.getYearLevel());
            pst.setString(5, s.getSchoolId());
            pst.setBytes(6, s.getPhoto());
            return pst.executeUpdate() == 1;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean update(Student s) {
        String sql = "UPDATE students SET name=?, age=?, course=?, yearLevel=?, schoolId=?, photo=? WHERE id=?";
        try (Connection c = databaseConnection.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
            pst.setString(1, s.getFullName());
            pst.setInt(2, s.getAge());
            pst.setString(3, s.getCourse());
            pst.setInt(4, s.getYearLevel());
            pst.setString(5, s.getSchoolId());
            pst.setBytes(6, s.getPhoto()); // allow null to keep previous? You can handle conditionally
            pst.setInt(7, s.getId());
            return pst.executeUpdate() == 1;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection c = databaseConnection.getConnection(); PreparedStatement pst = c.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() == 1;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public List<Student> findAll(String nameLike, Integer year, String course) {
    StringBuilder sb = new StringBuilder("SELECT * FROM students WHERE 1=1");
    List<Object> params = new ArrayList<>();

    if (nameLike != null && !nameLike.isEmpty()) {
        sb.append(" AND name LIKE ?");
        params.add("%" + nameLike + "%");
    }
    if (year != null) {
        sb.append(" AND yearLevel = ?");
        params.add(year);
    }
    if (course != null && !"All".equalsIgnoreCase(course)) {
        sb.append(" AND course = ?");
        params.add(course);
    }

    try (Connection c = databaseConnection.getConnection();
         PreparedStatement pst = c.prepareStatement(sb.toString())) {

        for (int i = 0; i < params.size(); i++) {
            pst.setObject(i + 1, params.get(i));
        }

        try (ResultSet rs = pst.executeQuery()) {
            List<Student> list = new ArrayList<>();
            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setFullName(rs.getString("name"));
                s.setAge(rs.getInt("age"));
                s.setCourse(rs.getString("course"));
                s.setYearLevel(rs.getInt("yearLevel"));
                s.setSchoolId(rs.getString("schoolId"));
                s.setPhoto(rs.getBytes("photo"));
                list.add(s);
            }
            return list;
        }
    } catch (Exception e) {
        e.printStackTrace();   // <-- fixed
        return new ArrayList<>(); // safe fallback
    }
}

    public int countAll() { return countWhere(null); }
    public int countByYear(int y) { return countWhere("WHERE yearLevel=" + y); }
    private int countWhere(String where) {
        String sql = "SELECT COUNT(*) c FROM students " + (where == null ? "" : where);
        try (Connection c = databaseConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt("c") : 0;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }
}

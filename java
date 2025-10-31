// File: HibernateStudentCRUD.java
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.service.ServiceRegistry;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "department")
    private String department;

    @Column(name = "marks")
    private double marks;

    public Student() {}
    public Student(String name, String department, double marks) {
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "Student [id=" + id + ", name=" + name + ", department=" + department + ", marks=" + marks + "]";
    }
}

public class HibernateStudentCRUD {

    // Utility method to create SessionFactory (Java-based config)
    private static SessionFactory getSessionFactory() {
        Configuration configuration = new Configuration();

        // Database connection settings
        configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
        configuration.setProperty("hibernate.connection.url", "jdbc:mysql://localhost:3306/studentdb");
        configuration.setProperty("hibernate.connection.username", "root");
        configuration.setProperty("hibernate.connection.password", "your_password");

        // Hibernate settings
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty("hibernate.hbm2ddl.auto", "update");  // auto table creation
        configuration.setProperty("hibernate.show_sql", "true");

        // Register annotated class
        configuration.addAnnotatedClass(Student.class);

        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties()).build();
        return configuration.buildSessionFactory(serviceRegistry);
    }

    public static void main(String[] args) {
        SessionFactory factory = getSessionFactory();

        // CREATE
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        Student s1 = new Student("Karanbir Singh", "Computer Science", 89.5);
        session.persist(s1);
        tx.commit();
        session.close();
        System.out.println("✅ Student created: " + s1);

        // READ
        session = factory.openSession();
        Student fetched = session.get(Student.class, s1.getId());
        System.out.println("📘 Student fetched: " + fetched);
        session.close();

        // UPDATE
        session = factory.openSession();
        tx = session.beginTransaction();
        fetched.setMarks(93.2);
        session.merge(fetched);
        tx.commit();
        session.close();
        System.out.println("✏️ Updated student: " + fetched);

        // DELETE
        session = factory.openSession();
        tx = session.beginTransaction();
        Student toDelete = session.get(Student.class, fetched.getId());
        if (toDelete != null) {
            session.remove(toDelete);
            tx.commit();
            System.out.println("🗑️ Deleted student with ID: " + toDelete.getId());
        } else {
            System.out.println("⚠️ Student not found for deletion!");
            tx.rollback();
        }
        session.close();

        factory.close();
    }
}

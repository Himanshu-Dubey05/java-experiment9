
// HibernateCRUDExample.java
package com.example.hibernatedemo;

import javax.persistence.*;
import org.hibernate.*;
import org.hibernate.cfg.Configuration;

@Entity
@Table(name = "student")
class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "marks")
    private float marks;

    public Student() {}

    public Student(String name, float marks) {
        this.name = name;
        this.marks = marks;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public float getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setMarks(float marks) { this.marks = marks; }
}

public class HibernateCRUDExample {

    private static SessionFactory factory = new Configuration().configure().buildSessionFactory();

    public static void main(String[] args) {
        HibernateCRUDExample example = new HibernateCRUDExample();

        // CREATE
        Student s1 = new Student("Amit Sharma", 88.5f);
        example.addStudent(s1);

        // READ
        Student student = example.getStudent(1);
        System.out.println("Retrieved: " + student.getName() + " - " + student.getMarks());

        // UPDATE
        student.setMarks(92.0f);
        example.updateStudent(student);

        // DELETE
        example.deleteStudent(1);

        factory.close();
    }

    public void addStudent(Student student) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        session.save(student);
        tx.commit();
        session.close();
    }

    public Student getStudent(int id) {
        Session session = factory.openSession();
        Student student = session.get(Student.class, id);
        session.close();
        return student;
    }

    public void updateStudent(Student student) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        session.update(student);
        tx.commit();
        session.close();
    }

    public void deleteStudent(int id) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        Student student = session.get(Student.class, id);
        if (student != null) {
            session.delete(student);
        }
        tx.commit();
        session.close();
    }
}


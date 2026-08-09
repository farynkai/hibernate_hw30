package org.example;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hillel-persistence-unit");
        StudentDaoImpl studentDao = new StudentDaoImpl(emf);

        Student student = new Student();
        student.setFirstName("Iryna");
        student.setLastName("Faryna");
        student.setEmail("farynka13@gmail.com");

        studentDao.save(student);
        System.out.println("Saved student: " + student);

        Student foundById = studentDao.findById(student.getId());
        System.out.println("Found by id: " + foundById);

        Student foundByEmail = studentDao.findByEmail(student.getEmail());
        System.out.println("Found by email: " + foundByEmail);

        Homework homework = new Homework();
        homework.setDescription("Hibernate homework");
        homework.setDeadline(LocalDate.now().plusDays(7));
        homework.setMark(0);
        student.addHomework(homework);
        Student updatedStudent = studentDao.update(student);
        System.out.println("Updated student with homework: " + updatedStudent);
        System.out.println("Homeworks: " + updatedStudent.getHomeworks());

        Student secondStudent = new Student();
        secondStudent.setFirstName("Pavlo");
        secondStudent.setLastName("Faryna");
        secondStudent.setEmail("pavlo.faryna@gmail.com");
        studentDao.save(secondStudent);
        System.out.println("Saved second student: " + secondStudent);

        System.out.println("All students: " + studentDao.findAll());

        boolean deleted = studentDao.deleteById(student.getId());
        System.out.println("Deleted: " + deleted);

        boolean deletedAgain = studentDao.deleteById(student.getId());
        System.out.println("Deleted again (should be false): " + deletedAgain);

        emf.close();
    }
}

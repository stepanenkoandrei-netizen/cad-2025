package ru.bsuedu.cad.lab;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Spring Data JPA автоматически создаст все нужные методы (findAll, save, deleteById)
}
package vn.edu.it3120.registration.domain.repositories;

import vn.edu.it3120.registration.domain.entities.Course;

import java.util.List;
import java.util.Optional;

public interface ICourseRepository {
    List<Course> findAll();

    Optional<Course> findById(String courseId);
}

package vn.edu.it3120.registration.domain.repositories;

import vn.edu.it3120.registration.domain.entities.ClassSection;

import java.util.List;
import java.util.Optional;

public interface ISectionRepository {
    Optional<ClassSection> findById(String sectionId);

    List<ClassSection> searchOpenSections(String periodId, String keyword, boolean onlyAvailable);

    List<ClassSection> findAllByPeriod(String periodId);

    List<ClassSection> findUnderEnrolledByPeriod(String periodId);

    boolean atomicIncrementEnrollment(String sectionId);

    boolean atomicDecrementEnrollment(String sectionId);

    ClassSection save(ClassSection section);
}

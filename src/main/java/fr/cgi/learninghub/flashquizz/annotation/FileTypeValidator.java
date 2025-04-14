package fr.cgi.learninghub.flashquizz.annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class FileTypeValidator implements ConstraintValidator<ValidFileType, Optional<FileUpload>> {

    private List<String> acceptedTypes;

    @Override
    public void initialize(ValidFileType constraintAnnotation) {
        acceptedTypes = Arrays.asList(constraintAnnotation.acceptedTypes());
    }

    @Override
    public boolean isValid(Optional<FileUpload> file, ConstraintValidatorContext context) {
        // If file is null, let @NotNull handle it if necessary
        if (file.isEmpty()) {
            return true;
        }
        String fileContentType = file.get().contentType();
        return acceptedTypes.contains(fileContentType);
    }
}

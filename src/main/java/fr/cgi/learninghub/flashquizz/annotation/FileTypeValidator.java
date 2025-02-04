package fr.cgi.learninghub.flashquizz.annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.Arrays;
import java.util.List;

public class FileTypeValidator implements ConstraintValidator<ValidFileType, FileUpload> {

    private List<String> acceptedTypes;

    @Override
    public void initialize(ValidFileType constraintAnnotation) {
        acceptedTypes = Arrays.asList(constraintAnnotation.acceptedTypes());
    }

    @Override
    public boolean isValid(FileUpload file, ConstraintValidatorContext context) {
        // If file is null, let @NotNull handle it if necessary
        if (file == null) {
            return true;
        }
        String fileContentType = file.contentType();
        return acceptedTypes.contains(fileContentType);
    }
}

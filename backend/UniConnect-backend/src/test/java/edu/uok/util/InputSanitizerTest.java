package edu.uok.util;

import edu.uok.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputSanitizerTest {

    @Test
    void cleanListTrimsDropsBlanksAndDeduplicatesCaseInsensitively() {
        List<String> cleaned = InputSanitizer.cleanList(
                Arrays.asList("  Java ", "", null, "java", "Excel", "EXCEL"),
                "skills",
                15,
                50);

        assertEquals(List.of("Java", "Excel"), cleaned);
    }

    @Test
    void cleanListRejectsTooManyItemsAndOversizedItems() {
        ApiException tooMany = assertThrows(ApiException.class,
                () -> InputSanitizer.cleanList(List.of("A", "B", "C"), "skills", 2, 50));
        assertEquals(HttpStatus.BAD_REQUEST, tooMany.getStatus());

        ApiException tooLong = assertThrows(ApiException.class,
                () -> InputSanitizer.cleanList(List.of("123456"), "skills", 5, 5));
        assertEquals(HttpStatus.BAD_REQUEST, tooLong.getStatus());
    }

    @Test
    void cleanWorkModesNormalizesAndRejectsUnknownValues() {
        assertEquals(List.of("ONSITE", "HYBRID"),
                InputSanitizer.cleanWorkModes(List.of(" onsite ", "HYBRID", "Onsite")));

        ApiException invalid = assertThrows(ApiException.class,
                () -> InputSanitizer.cleanWorkModes(List.of("FREELANCE")));
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatus());
    }
}

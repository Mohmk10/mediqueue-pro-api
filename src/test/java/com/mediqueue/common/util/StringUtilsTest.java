package com.mediqueue.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StringUtilsTest {

    @Nested
    @DisplayName("isBlank")
    class IsBlankTests {

        @Test
        @DisplayName("should return true for null")
        void shouldReturnTrueForNull() {
            assertThat(StringUtils.isBlank(null)).isTrue();
        }

        @Test
        @DisplayName("should return true for empty string")
        void shouldReturnTrueForEmptyString() {
            assertThat(StringUtils.isBlank("")).isTrue();
        }

        @Test
        @DisplayName("should return true for whitespace only")
        void shouldReturnTrueForWhitespaceOnly() {
            assertThat(StringUtils.isBlank("   ")).isTrue();
        }

        @Test
        @DisplayName("should return false for non-empty string")
        void shouldReturnFalseForNonEmptyString() {
            assertThat(StringUtils.isBlank("hello")).isFalse();
        }
    }

    @Nested
    @DisplayName("isNotBlank")
    class IsNotBlankTests {

        @Test
        @DisplayName("should return false for null")
        void shouldReturnFalseForNull() {
            assertThat(StringUtils.isNotBlank(null)).isFalse();
        }

        @Test
        @DisplayName("should return true for non-empty string")
        void shouldReturnTrueForNonEmptyString() {
            assertThat(StringUtils.isNotBlank("hello")).isTrue();
        }
    }

    @Nested
    @DisplayName("trimToNull")
    class TrimToNullTests {

        @Test
        @DisplayName("should return null for null input")
        void shouldReturnNullForNullInput() {
            assertThat(StringUtils.trimToNull(null)).isNull();
        }

        @Test
        @DisplayName("should return null for empty string")
        void shouldReturnNullForEmptyString() {
            assertThat(StringUtils.trimToNull("")).isNull();
        }

        @Test
        @DisplayName("should return null for whitespace only")
        void shouldReturnNullForWhitespaceOnly() {
            assertThat(StringUtils.trimToNull("   ")).isNull();
        }

        @Test
        @DisplayName("should return trimmed string")
        void shouldReturnTrimmedString() {
            assertThat(StringUtils.trimToNull("  hello  ")).isEqualTo("hello");
        }
    }

    @Nested
    @DisplayName("capitalize")
    class CapitalizeTests {

        @Test
        @DisplayName("should capitalize first letter")
        void shouldCapitalizeFirstLetter() {
            assertThat(StringUtils.capitalize("hello")).isEqualTo("Hello");
        }

        @Test
        @DisplayName("should lowercase rest of string")
        void shouldLowercaseRestOfString() {
            assertThat(StringUtils.capitalize("HELLO")).isEqualTo("Hello");
        }

        @Test
        @DisplayName("should return blank for blank input")
        void shouldReturnBlankForBlankInput() {
            assertThat(StringUtils.capitalize("")).isEqualTo("");
        }
    }

    @Nested
    @DisplayName("capitalizeWords")
    class CapitalizeWordsTests {

        @Test
        @DisplayName("should capitalize all words")
        void shouldCapitalizeAllWords() {
            assertThat(StringUtils.capitalizeWords("hello world")).isEqualTo("Hello World");
        }

        @Test
        @DisplayName("should handle multiple spaces")
        void shouldHandleMultipleSpaces() {
            assertThat(StringUtils.capitalizeWords("hello   world")).isEqualTo("Hello World");
        }
    }

    @Nested
    @DisplayName("isValidEmail")
    class IsValidEmailTests {

        @Test
        @DisplayName("should return true for valid email")
        void shouldReturnTrueForValidEmail() {
            assertThat(StringUtils.isValidEmail("test@example.com")).isTrue();
        }

        @Test
        @DisplayName("should return true for email with subdomain")
        void shouldReturnTrueForEmailWithSubdomain() {
            assertThat(StringUtils.isValidEmail("test@mail.example.com")).isTrue();
        }

        @Test
        @DisplayName("should return false for invalid email")
        void shouldReturnFalseForInvalidEmail() {
            assertThat(StringUtils.isValidEmail("invalid-email")).isFalse();
        }

        @Test
        @DisplayName("should return false for null")
        void shouldReturnFalseForNull() {
            assertThat(StringUtils.isValidEmail(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("isValidPhone")
    class IsValidPhoneTests {

        @Test
        @DisplayName("should return true for valid phone")
        void shouldReturnTrueForValidPhone() {
            assertThat(StringUtils.isValidPhone("+221771234567")).isTrue();
        }

        @Test
        @DisplayName("should return true for phone with spaces")
        void shouldReturnTrueForPhoneWithSpaces() {
            assertThat(StringUtils.isValidPhone("+221 77 123 4567")).isTrue();
        }

        @Test
        @DisplayName("should return false for too short phone")
        void shouldReturnFalseForTooShortPhone() {
            assertThat(StringUtils.isValidPhone("123")).isFalse();
        }

        @Test
        @DisplayName("should return false for null")
        void shouldReturnFalseForNull() {
            assertThat(StringUtils.isValidPhone(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("normalizePhone")
    class NormalizePhoneTests {

        @Test
        @DisplayName("should remove spaces and dashes")
        void shouldRemoveSpacesAndDashes() {
            assertThat(StringUtils.normalizePhone("+221 77-123-4567")).isEqualTo("+221771234567");
        }

        @Test
        @DisplayName("should return null for null input")
        void shouldReturnNullForNullInput() {
            assertThat(StringUtils.normalizePhone(null)).isNull();
        }
    }

    @Nested
    @DisplayName("maskEmail")
    class MaskEmailTests {

        @Test
        @DisplayName("should mask email correctly")
        void shouldMaskEmailCorrectly() {
            assertThat(StringUtils.maskEmail("test@example.com")).isEqualTo("te***@example.com");
        }

        @Test
        @DisplayName("should not mask short local part")
        void shouldNotMaskShortLocalPart() {
            assertThat(StringUtils.maskEmail("ab@example.com")).isEqualTo("ab@example.com");
        }
    }

    @Nested
    @DisplayName("maskPhone")
    class MaskPhoneTests {

        @Test
        @DisplayName("should mask phone correctly")
        void shouldMaskPhoneCorrectly() {
            assertThat(StringUtils.maskPhone("+221771234567")).isEqualTo("+2****67");
        }

        @Test
        @DisplayName("should return short phone as is")
        void shouldReturnShortPhoneAsIs() {
            assertThat(StringUtils.maskPhone("123")).isEqualTo("123");
        }
    }

    @Nested
    @DisplayName("removeDiacritics")
    class RemoveDiacriticsTests {

        @Test
        @DisplayName("should remove French accents")
        void shouldRemoveFrenchAccents() {
            assertThat(StringUtils.removeDiacritics("éàüç")).isEqualTo("eauc");
        }

        @Test
        @DisplayName("should preserve non-accented characters")
        void shouldPreserveNonAccentedCharacters() {
            assertThat(StringUtils.removeDiacritics("hello")).isEqualTo("hello");
        }
    }

    @Nested
    @DisplayName("generateSlug")
    class GenerateSlugTests {

        @Test
        @DisplayName("should generate slug from text")
        void shouldGenerateSlugFromText() {
            assertThat(StringUtils.generateSlug("Hello World")).isEqualTo("hello-world");
        }

        @Test
        @DisplayName("should handle accented characters")
        void shouldHandleAccentedCharacters() {
            assertThat(StringUtils.generateSlug("Café Résumé")).isEqualTo("cafe-resume");
        }

        @Test
        @DisplayName("should handle special characters")
        void shouldHandleSpecialCharacters() {
            assertThat(StringUtils.generateSlug("Hello! World?")).isEqualTo("hello-world");
        }
    }

    @Nested
    @DisplayName("truncate")
    class TruncateTests {

        @Test
        @DisplayName("should truncate long string")
        void shouldTruncateLongString() {
            assertThat(StringUtils.truncate("Hello World", 8)).isEqualTo("Hello...");
        }

        @Test
        @DisplayName("should not truncate short string")
        void shouldNotTruncateShortString() {
            assertThat(StringUtils.truncate("Hello", 10)).isEqualTo("Hello");
        }
    }

    @Nested
    @DisplayName("getInitials")
    class GetInitialsTests {

        @Test
        @DisplayName("should return initials")
        void shouldReturnInitials() {
            assertThat(StringUtils.getInitials("John", "Doe")).isEqualTo("JD");
        }

        @Test
        @DisplayName("should handle null first name")
        void shouldHandleNullFirstName() {
            assertThat(StringUtils.getInitials(null, "Doe")).isEqualTo("D");
        }
    }

    @Nested
    @DisplayName("formatFullName")
    class FormatFullNameTests {

        @Test
        @DisplayName("should format full name correctly")
        void shouldFormatFullNameCorrectly() {
            assertThat(StringUtils.formatFullName("john", "doe")).isEqualTo("John DOE");
        }

        @Test
        @DisplayName("should handle only first name")
        void shouldHandleOnlyFirstName() {
            assertThat(StringUtils.formatFullName("john", null)).isEqualTo("John");
        }
    }

}

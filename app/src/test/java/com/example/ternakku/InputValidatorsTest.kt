package com.example.ternakku

import com.example.ternakku.domain.validation.InputValidators
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class InputValidatorsTest {

    @Test
    fun validateUsername_enforcesLengthAndNoSpaces() {
        assertNotNull(InputValidators.validateUsername(""))
        assertNotNull(InputValidators.validateUsername("ab"))
        assertNotNull(InputValidators.validateUsername("user name"))
        assertNull(InputValidators.validateUsername("peternak01"))
    }

    @Test
    fun validateEmail_enforcesValidFormat() {
        assertNotNull(InputValidators.validateEmail(""))
        assertNotNull(InputValidators.validateEmail("not-an-email"))
        assertNotNull(InputValidators.validateEmail("user@domain"))
        assertNull(InputValidators.validateEmail("peternak@ternakku.id"))
    }

    @Test
    fun validatePasswords_enforceMinimumLengthAndMatch() {
        assertNotNull(InputValidators.validateLoginPassword(""))
        assertNull(InputValidators.validateLoginPassword("any"))

        assertNotNull(InputValidators.validateRegisterPassword("short7"))
        assertNull(InputValidators.validateRegisterPassword("strongpass8"))

        assertNotNull(InputValidators.validateConfirmPassword("strongpass8", "different"))
        assertNull(InputValidators.validateConfirmPassword("strongpass8", "strongpass8"))
    }

    @Test
    fun validateHewanFields_enforceRequiredAndFormatRules() {
        assertNotNull(InputValidators.validateHewanName(""))
        assertNotNull(InputValidators.validateHewanName("A"))
        assertNull(InputValidators.validateHewanName("Sapi Limosin"))

        assertNotNull(InputValidators.validateHewanJenis("   "))
        assertNull(InputValidators.validateHewanJenis("Sapi"))

        assertNotNull(InputValidators.validateHewanHarga(""))
        assertNotNull(InputValidators.validateHewanHarga("0"))
        assertNotNull(InputValidators.validateHewanHarga("-5000"))
        assertNotNull(InputValidators.validateHewanHarga("12abc"))
        assertNull(InputValidators.validateHewanHarga("18500000"))

        assertNull(InputValidators.validateOptionalBirthDate(""))
        assertNull(InputValidators.validateOptionalBirthDate("2024-02-29"))
        assertNotNull(InputValidators.validateOptionalBirthDate("2024-02-30"))
        assertNotNull(InputValidators.validateOptionalBirthDate("29-02-2024"))
        assertNotNull(InputValidators.validateOptionalBirthDate("2099-01-01"))
    }
}

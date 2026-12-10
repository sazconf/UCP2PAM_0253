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
    fun validateEmail_enforcesValidFormatAndAllowedDomains() {
        assertNotNull(InputValidators.validateEmail(""))
        assertNotNull(InputValidators.validateEmail("not-an-email"))
        assertNotNull(InputValidators.validateEmail("user@domain"))
        assertNotNull(InputValidators.validateEmail("user@randomdomain.xyz"))
        assertNull(InputValidators.validateEmail("peternak@gmail.com"))
        assertNull(InputValidators.validateEmail("peternak@YAHOO.COM"))
        assertNull(InputValidators.validateEmail("peternak@outlook.com"))
        assertNull(InputValidators.validateEmail("peternak@icloud.com"))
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
        assertNotNull(InputValidators.validateHewanName("@#$"))
        assertNotNull(InputValidators.validateHewanName("Sapi @1"))
        assertNotNull(InputValidators.validateHewanName("Sapi_Limosin"))
        assertNotNull(InputValidators.validateHewanName("Sapi!"))
        assertNull(InputValidators.validateHewanName("Sapi Limosin"))
        assertNull(InputValidators.validateHewanName("Sapi Limosin A1"))

        assertNotNull(InputValidators.validateHewanJenis("   "))
        assertNull(InputValidators.validateHewanJenis("Sapi"))

        assertNotNull(InputValidators.validateHewanHarga(""))
        assertNotNull(InputValidators.validateHewanHarga("0"))
        assertNotNull(InputValidators.validateHewanHarga("-5000"))
        assertNotNull(InputValidators.validateHewanHarga("12abc"))
        assertNull(InputValidators.validateHewanHarga("18500000"))

        assertNull(InputValidators.validateOptionalBirthDate(""))
        assertNull(InputValidators.validateOptionalBirthDate("1950-01-01"))
        assertNull(InputValidators.validateOptionalBirthDate("2024-02-29"))
        assertNotNull(InputValidators.validateOptionalBirthDate("1949-12-31"))
        assertNotNull(InputValidators.validateOptionalBirthDate("2024-02-30"))
        assertNotNull(InputValidators.validateOptionalBirthDate("29-02-2024"))
        assertNotNull(InputValidators.validateOptionalBirthDate("2099-01-01"))
    }
}

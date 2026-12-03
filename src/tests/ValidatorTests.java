package tests;

import org.junit.Test;
import controller.Validators;
import org.junit.jupiter.api.Assertions;

public class ValidatorTests {

    Validators validators = new Validators();

    @Test
    public void testValidateNull() {
        Assertions.assertTrue(validators.validate(null, ""));
    }

    @Test
    public void testListValidator() {
        Assertions.assertTrue(validators.validate(new String[]{}, "/api/list/"));
    }

    @Test
    public void testTaskValidatorValidValues() {
        Assertions.assertTrue(validators.validate(new String[] {"id=0"}, "/api/task/"));
    }

    @Test
    public void testTaskValidatorNoArguments() {
        Assertions.assertFalse(validators.validate(new String[] {}, "/api/task/"));
    }

    @Test
    public void testTaskValidatorTooManyArguments() {
        Assertions.assertFalse(validators.validate(new String[] {"id=0", "name=1"}, "/api/task/"));
        Assertions.assertFalse(validators.validate(new String[] {"id=0", "name=1", "age=2"}, "/api/task/"));
        Assertions.assertFalse(validators.validate(new String[] {"id=0", "name=1", "age=2", "location=3"}, "/api/task/"));
    }

    @Test
    public void testTaskValidatorArgumentsBadFormatting() {
        Assertions.assertFalse(validators.validate(new String[] {"id = 0"}, "/api/task/"));
    }

    @Test
    public void testTaskValidatorArgumentsWrongAttribute() {
        Assertions.assertFalse(validators.validate(new String[] {"name=0"}, "/api/task/"));
    }

    @Test
    public void testTaskValidatorArgumentsFormattingMultipleEquals() {
        Assertions.assertFalse(validators.validate(new String[] {"id=0="}, "/api/task/"));
    }

    @Test
    public void testTaskValidatorArgumentsFormattingNoAttributeValue() {
        Assertions.assertFalse(validators.validate(new String[] {"id="}, "/api/task/"));
    }
}

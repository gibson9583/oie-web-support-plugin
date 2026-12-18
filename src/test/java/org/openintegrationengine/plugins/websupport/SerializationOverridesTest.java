package org.openintegrationengine.plugins.websupport;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.mirth.connect.donkey.util.DonkeyElement;
import com.mirth.connect.model.datatype.DataTypePropertyDescriptor;
import com.mirth.connect.model.datatype.PropertyEditorType;
import com.mirth.connect.model.datatype.SerializationProperties;

class SerializationOverridesTest {
    @Test
    void appliesEnumAndBooleanOverridesTogether() {
        var properties = new TestProperties();
        SerializationOverrides.apply(properties, "lineEnding=LF\nstrict=true");
        assertSame(LineEnding.LF, properties.lineEnding);
        assertTrue(properties.strict);
    }

    @Test
    void ignoresUnknownEnumNamesWithoutDroppingOtherOverrides() {
        var properties = new TestProperties();
        SerializationOverrides.apply(properties, "lineEnding=invalid\nstrict=true");
        assertSame(LineEnding.CRLF, properties.lineEnding);
        assertTrue(properties.strict);
    }

    private enum LineEnding { CRLF, LF }

    private static final class TestProperties extends SerializationProperties {
        private LineEnding lineEnding = LineEnding.CRLF;
        private boolean strict;

        @Override
        public Map<String, DataTypePropertyDescriptor> getPropertyDescriptors() {
            return Map.of(
                    "lineEnding", new DataTypePropertyDescriptor(lineEnding, "Line Ending", "", PropertyEditorType.OPTION, LineEnding.values()),
                    "strict", new DataTypePropertyDescriptor(strict, "Strict", "", PropertyEditorType.BOOLEAN));
        }

        @Override
        public void setProperties(Map<String, Object> properties) {
            lineEnding = (LineEnding) properties.get("lineEnding");
            strict = (Boolean) properties.get("strict");
        }

        @Override public Map<String, Object> getPurgedProperties() { return Map.of(); }
        @Override public void migrate3_0_1(DonkeyElement element) {}
        @Override public void migrate3_0_2(DonkeyElement element) {}
        @Override public void migrate3_1_0(DonkeyElement element) {}
    }
}

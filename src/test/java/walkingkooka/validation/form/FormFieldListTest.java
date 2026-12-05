/*
 * Copyright 2025 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.validation.form;

import org.junit.jupiter.api.Test;
import walkingkooka.Cast;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.net.AbsoluteUrl;
import walkingkooka.net.Url;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;
import walkingkooka.validation.HasOptionalValueTypeTesting;
import walkingkooka.validation.TestValidationReference;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.provider.HasOptionalValidatorSelectorTesting;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class FormFieldListTest implements ImmutableListTesting<FormFieldList<TestValidationReference>, FormField<TestValidationReference>>,
    TreePrintableTesting,
    PublicClassTesting<FormFieldList<TestValidationReference>>,
    HasOptionalValueTypeTesting,
    HasOptionalValidatorSelectorTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<FormFieldList<TestValidationReference>, JsonNodeMarshallContext>, FormFieldList<TestValidationReference>, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<FormFieldList<TestValidationReference>>,
    JsonNodeMarshallerUnmarshallerTesting<FormFieldList<TestValidationReference>, JsonNodeMarshallUnmarshallContext>,
    ThrowableTesting {

    private final static FormField<TestValidationReference> FIELD1 = FormField.with(
        new TestValidationReference("Reference111")
    ).setLabel("Label111")
        .setType(OPTIONAL_VALUE_TYPE)
        .setValidator(OPTIONAL_VALIDATOR_SELECTOR)
        .setValue(
            Optional.of("Value111")
        );

    private final static FormField<TestValidationReference> FIELD2 = FormField.with(
        new TestValidationReference("Hello222")
    ).setLabel("Label222");

    private final static FormField<TestValidationReference> FIELD3 = FormField.with(
        new TestValidationReference("Hello333")
    ).setLabel("Label333");

    private final static FormField<TestValidationReference> FIELD4 = FormField.with(
        new TestValidationReference("Hello444")
    ).setLabel("Label444");

    private final static FormField<TestValidationReference> FIELD5 = FormField.with(
        new TestValidationReference("Hello555")
    ).setLabel("Label555");
    
    @Test
    public void testSetElementsWithListIncludesNullFails() {
        this.getMessageAndCheck(
            assertThrows(
                NullPointerException.class,
                () -> FormFieldList.<TestValidationReference>empty()
                    .setElements(
                        Lists.of(
                            FIELD1,
                            null
                        )
                    )
            ),
            "FormFieldList includes null field"
        );
    }

    @Test
    public void testSetElementsWithFieldsSharingValidationReference() {
        final TestValidationReference duplicate = new TestValidationReference("DuplicateFieldReference");

        final List<FormField<TestValidationReference>> list = Lists.of(
            FormField.with(duplicate)
                .setLabel("Label1"),
            FormField.with(duplicate)
                .setLabel("Label2"),
            FormField.with(
                new TestValidationReference("Field3")
            ).setLabel("Label3")
        );

        this.setElementsAndCheck(
            FormFieldList.<TestValidationReference>empty()
                .concat(
                    FormField.with(
                        new TestValidationReference("Field3")
                    )
                ),
            list,
            new FormFieldList<>(list)
        );
    }

    // subList..........................................................................................................

    private final static List<FormField<TestValidationReference>> ELEMENTS = Lists.of(
        FIELD1,
        FIELD2,
        FIELD3,
        FIELD4,
        FIELD5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            new FormFieldList<>(ELEMENTS),
            0,
            2,
            new FormFieldList<>(
                Lists.of(
                    FIELD1,
                    FIELD2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            new FormFieldList<>(ELEMENTS),
            2,
            4,
            new FormFieldList<>(
                Lists.of(
                    FIELD3,
                    FIELD4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            new FormFieldList<>(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new FormFieldList<>(
                Lists.of(
                    FIELD3,
                    FIELD4
                )
            )
        );
    }

    @Override
    public FormFieldList<TestValidationReference> createList() {
        return FormFieldList.<TestValidationReference>empty()
            .concat(FIELD1);
    }

    // Json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "[\n" +
                "  {\n" +
                "    \"reference\": {\n" +
                "      \"type\": \"test-validation-reference\",\n" +
                "      \"value\": \"Reference111\"\n" +
                "    },\n" +
                "    \"label\": \"Label111\",\n" +
                "    \"type\": \"Text\",\n" +
                "    \"value\": \"Value111\",\n" +
                "    \"validator\": \"absolute-url\"\n" +
                "  }\n" +
                "]"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "[\n" +
                "  {\n" +
                "    \"reference\": {\n" +
                "      \"type\": \"test-validation-reference\",\n" +
                "      \"value\": \"Reference111\"\n" +
                "    },\n" +
                "    \"label\": \"Label111\",\n" +
                "    \"type\": \"Text\",\n" +
                "    \"value\": \"Value111\",\n" +
                "    \"validator\": \"absolute-url\"\n" +
                "  }\n" +
                "]",
            this.createJsonNodeMarshallingValue()
        );
    }

    @Test
    public void testMarshallMixedFormFields() {
        this.marshallAndCheck(
            FormFieldList.<TestValidationReference>empty()
                .concat(
                    FormField.with(
                        new TestValidationReference("Hello1")
                    ).setValue(
                        Optional.of(
                            EmailAddress.parse("hello1@example.com")
                        )
                    )
                ).concat(
                    FormField.with(
                        new TestValidationReference("Hello2")
                    ).setLabel("Label2"
                    ).setType(
                        ValueType.fromClass(AbsoluteUrl.class)
                    ).setValue(
                        Optional.of(
                            Url.parse("https://example.com/2")
                        )
                    )
                ),
            "[\n" +
                "  {\n" +
                "    \"reference\": {\n" +
                "      \"type\": \"test-validation-reference\",\n" +
                "      \"value\": \"Hello1\"\n" +
                "    },\n" +
                "    \"value\": {\n" +
                "      \"type\": \"email-address\",\n" +
                "      \"value\": \"hello1@example.com\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"reference\": {\n" +
                "      \"type\": \"test-validation-reference\",\n" +
                "      \"value\": \"Hello2\"\n" +
                "    },\n" +
                "    \"label\": \"Label2\",\n" +
                "    \"type\": \"AbsoluteUrl\",\n" +
                "    \"value\": {\n" +
                "      \"type\": \"absolute-url\",\n" +
                "      \"value\": \"https://example.com/2\"\n" +
                "    }\n" +
                "  }\n" +
                "]"
        );
    }

    @Override
    public JsonNodeMarshaller<FormFieldList<TestValidationReference>, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final FormFieldList<TestValidationReference> formFieldList,
                final JsonNodeMarshallContext context) -> context.marshall(formFieldList);
    }

    @Override
    public FormFieldList<TestValidationReference> unmarshall(final JsonNode json,
                                                             final JsonNodeUnmarshallContext context) {
        return FormFieldList.unmarshall(
            json,
            context
        );
    }

    @Override
    public FormFieldList<TestValidationReference> createJsonNodeMarshallingValue() {
        return this.createList();
    }

    @Override
    public Class<FormFieldList<TestValidationReference>> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // firstOrEmpty.....................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            FormFieldList.empty()
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final FormField<TestValidationReference> first = FormField.with(
            new TestValidationReference("111")
        );

        this.firstOrEmptyAndCheck(
            FormFieldList.<TestValidationReference>empty()
                .concat(
                    first
                ).concat(
                    FormField.with(
                        new TestValidationReference("222")
                    )
                ),
            first
        );
    }

    // Class............................................................................................................

    @Override
    public Class<FormFieldList<TestValidationReference>> type() {
        return Cast.to(FormFieldList.class);
    }
}

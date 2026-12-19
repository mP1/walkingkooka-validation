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

package walkingkooka.validation.provider;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringList;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallableTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class ValidatorSelectorListTest implements ImmutableListTesting<ValidatorSelectorList, ValidatorSelector>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<ValidatorSelectorList>,
    HasOptionalValidatorSelectorTesting,
    JsonNodeMarshallableTesting2<ValidatorSelectorList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<ValidatorSelectorList, JsonNodeUnmarshallContext>, ValidatorSelectorList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<ValidatorSelectorList, JsonNodeMarshallUnmarshallContext>,
    HasTextTesting {

    // fromStringLikeList................................................................................................

    @Test
    public void testFromStringLikeListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> ValidatorSelectorList.fromStringLikeList(null)
        );
    }

    @Test
    public void testFromStringLikeListWithNullString() {
        this.fromStringLikeListAndCheck(
            StringList.EMPTY.concat(VALIDATOR_SELECTOR.text())
                .concat(null)
                .csvStringList(),
            new ValidatorSelectorList(
                Lists.of(
                    VALIDATOR_SELECTOR,
                    null
                )
            )
        );
    }

    @Test
    public void testFromStringLikeListWithEmptyString() {
        this.fromStringLikeListAndCheck(
            StringList.EMPTY.concat(VALIDATOR_SELECTOR.text())
                .concat("")
                .csvStringList(),
            new ValidatorSelectorList(
                Lists.of(
                    VALIDATOR_SELECTOR,
                    null
                )
            )
        );
    }

    @Test
    public void testFromStringLikeListWithEmpty() {
        this.fromStringLikeListAndCheck(
            CsvStringList.EMPTY,
            ValidatorSelectorList.EMPTY
        );
    }

    @Test
    public void testFromStringLikeListWithNotEmpty() {
        this.fromStringLikeListAndCheck(
            CsvStringList.EMPTY.concat(VALIDATOR_SELECTOR.text())
                .concat(DIFFERENT_VALIDATOR_SELECTOR.text()),
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(DIFFERENT_VALIDATOR_SELECTOR)
        );
    }

    @Test
    public void testFromStringLikeListWithIncludesEmpty() {
        this.fromStringLikeListAndCheck(
            CsvStringList.EMPTY.concat(VALIDATOR_SELECTOR.text())
                .concat("")
                .concat(DIFFERENT_VALIDATOR_SELECTOR.text()),
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_VALIDATOR_SELECTOR)
        );
    }

    private void fromStringLikeListAndCheck(final CsvStringList csvStringList,
                                            final ValidatorSelectorList expected) {
        this.checkEquals(
            expected,
            ValidatorSelectorList.fromStringLikeList(csvStringList)
        );
    }

    // concat...........................................................................................................

    @Test
    public void testConcatWithNull() {
        concatAndCheck(
            ValidatorSelectorList.EMPTY,
            null,
            new ValidatorSelectorList(
                Lists.of((ValidatorSelector) null)
            )
        );
    }

    // setElements......................................................................................................

    @Test
    public void testSetElementsWithListIncludesNullElement() {
        final List<ValidatorSelector> list = Lists.of(
            VALIDATOR_SELECTOR,
            null,
            DIFFERENT_VALIDATOR_SELECTOR
        );

        this.setElementsAndCheck(
            ValidatorSelectorList.EMPTY,
            list,
            ValidatorSelectorList.EMPTY.setElements(list)
        );
    }

    @Test
    public void testSetElementsWithDifferent() {
        this.setElementsAndCheck(
            new ValidatorSelectorList(
                Lists.of(VALIDATOR_SELECTOR)
            ),
            Lists.of(DIFFERENT_VALIDATOR_SELECTOR),
            new ValidatorSelectorList(
                Lists.of(DIFFERENT_VALIDATOR_SELECTOR)
            )
        );
    }

    @Test
    public void testSetElementsWithDifferentEmpty() {
        this.setElementsAndCheck(
            new ValidatorSelectorList(
                Lists.of(VALIDATOR_SELECTOR)
            ),
            Lists.empty(),
            ValidatorSelectorList.EMPTY
        );
    }

    // subList..........................................................................................................

    private final static ValidatorSelector VALIDATOR_SELECTOR1 = VALIDATOR_SELECTOR;
    private final static ValidatorSelector VALIDATOR_SELECTOR2 = DIFFERENT_VALIDATOR_SELECTOR;
    private final static ValidatorSelector VALIDATOR_SELECTOR3 = ValidatorSelector.parse("test-validator-333");
    private final static ValidatorSelector VALIDATOR_SELECTOR4 = ValidatorSelector.parse("test-validator-444");
    private final static ValidatorSelector VALIDATOR_SELECTOR5 = ValidatorSelector.parse("test-validator-555");

    private final static List<ValidatorSelector> ELEMENTS = Lists.of(
        VALIDATOR_SELECTOR1,
        VALIDATOR_SELECTOR2,
        VALIDATOR_SELECTOR3,
        VALIDATOR_SELECTOR4,
        VALIDATOR_SELECTOR5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            new ValidatorSelectorList(ELEMENTS),
            0,
            2,
            new ValidatorSelectorList(
                Lists.of(
                    VALIDATOR_SELECTOR1,
                    VALIDATOR_SELECTOR2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            new ValidatorSelectorList(ELEMENTS),
            2,
            4,
            new ValidatorSelectorList(
                Lists.of(
                    VALIDATOR_SELECTOR3,
                    VALIDATOR_SELECTOR4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            new ValidatorSelectorList(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new ValidatorSelectorList(
                Lists.of(
                    VALIDATOR_SELECTOR3,
                    VALIDATOR_SELECTOR4
                )
            )
        );
    }

    @Override
    public ValidatorSelectorList createList() {
        return ValidatorSelectorList.EMPTY;
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringListWithEmpty() {
        this.csvStringListAndCheck(
            ValidatorSelectorList.EMPTY,
            ""
        );
    }

    @Test
    public void testCsvStringListWithNotEmpty() {
        this.csvStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\"\n" +
                "\"email-address\""
        );
    }

    @Test
    public void testCsvStringListWithNotEmptyListIncludesNull() {
        this.csvStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\"\n" +
                "\n" +
                "\"email-address\""
        );
    }

    // HasPipeStringList...............................................................................................

    @Test
    public void testPipeStringListWithEmpty() {
        this.pipeStringListAndCheck(
            ValidatorSelectorList.EMPTY,
            ""
        );
    }

    @Test
    public void testPipeStringListWithNotEmpty() {
        this.pipeStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\"|" +
                "\"email-address\""
        );
    }

    @Test
    public void testPipeStringListWithNotEmptyListIncludesNull() {
        this.pipeStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\"|" +
                "|" +
                "\"email-address\""
        );
    }

    // HasSemiColonStringList...........................................................................................

    @Test
    public void testSemiColonStringListWithEmpty() {
        this.semiColonStringListAndCheck(
            ValidatorSelectorList.EMPTY,
            ""
        );
    }

    @Test
    public void testSemiColonStringListWithNotEmpty() {
        this.semiColonStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\";" +
                "\"email-address\""
        );
    }

    @Test
    public void testSemiColonStringListWithNotEmptyListIncludesNull() {
        this.semiColonStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\";" +
                ";" +
                "\"email-address\""
        );
    }
    
    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringListWithEmpty() {
        this.tsvStringListAndCheck(
            ValidatorSelectorList.EMPTY,
            ""
        );
    }

    @Test
    public void testTsvStringListWithNotEmpty() {
        this.tsvStringListAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url\"\n" +
                "\"email-address\""
        );
    }

    @Override
    public ValidatorSelectorList createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return this.createList();
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            ValidatorSelectorList.EMPTY.concat(VALIDATOR_SELECTOR)
                .concat(DIFFERENT_VALIDATOR_SELECTOR),
            "\"absolute-url,email-address\""
        );
    }

    @Override
    public ValidatorSelectorList createJsonNodeMarshallable() {
        return this.createJsonNodeMarshallingValue();
    }

    @Override
    public JsonNodeUnmarshaller<ValidatorSelectorList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return ValidatorSelectorList::unmarshall;
    }

    @Override
    public ValidatorSelectorList createJsonNodeMarshallingValue() {
        return this.createList();
    }

    @Override
    public Class<ValidatorSelectorList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<ValidatorSelectorList> type() {
        return ValidatorSelectorList.class;
    }
}
